package co.com.bancolombia.usecase.registroTransferencia;

import co.com.bancolombia.model.cuenta.Cuenta;
import co.com.bancolombia.model.cuenta.EstadoCuenta;
import co.com.bancolombia.model.cuenta.gateways.CuentaRepository;
import co.com.bancolombia.model.cuentainscrita.CuentaInscrita;
import co.com.bancolombia.model.cuentainscrita.EstadoInscripcion;
import co.com.bancolombia.model.cuentainscrita.gateways.CuentaInscritaRepository;
import co.com.bancolombia.model.exception.AccesoDenegadoException;
import co.com.bancolombia.model.exception.RecursoNoEncontradoException;
import co.com.bancolombia.model.exception.ReglaNegocioException;
import co.com.bancolombia.model.exception.ReglaNegocioException.Codigo;
import co.com.bancolombia.model.transferencia.EstadoTransferencia;
import co.com.bancolombia.model.transferencia.Transferencia;
import co.com.bancolombia.model.transferencia.gateways.TransferenciaRepository;
import co.com.bancolombia.usecase.registroTransferencia.utils.GmfCalculator;
import co.com.bancolombia.usecase.registroTransferencia.utils.RegistrarTransferenciaCommand;
import co.com.bancolombia.usecase.registroTransferencia.utils.VentanaNegocio;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public class RegistrarTransferenciaUseCase {

    static final long LIMITE_DIARIO = 20_000_000L;

    private final CuentaRepository cuentas;
    private final CuentaInscritaRepository inscripciones;
    private final TransferenciaRepository transferencias;
    private final GmfCalculator gmfCalculator;
    private final Clock clock;

    public RegistrarTransferenciaUseCase(CuentaRepository cuentas,
                                         CuentaInscritaRepository inscripciones,
                                         TransferenciaRepository transferencias,
                                         GmfCalculator gmfCalculator,
                                         Clock clock) {
        this.cuentas = cuentas;
        this.inscripciones = inscripciones;
        this.transferencias = transferencias;
        this.gmfCalculator = gmfCalculator;
        this.clock = clock;
    }

    public Mono<Transferencia> ejecutar(RegistrarTransferenciaCommand cmd) {
        return cuentas.buscarPorNumero(cmd.cuentaOrigen())
                .switchIfEmpty(Mono.error(() -> new RecursoNoEncontradoException("Cuenta")))
                .flatMap(cuenta -> validarCuenta(cuenta, cmd.documentoCliente()))
                .flatMap(cuenta -> validarInscripcion(cuenta, cmd.inscripcionId())
                        .flatMap(inscripcion -> acumulados(cuenta)
                                .flatMap(acumulados -> registrar(cuenta, inscripcion, cmd, acumulados))));
    }

    private static Mono<Cuenta> validarCuenta(Cuenta cuenta, String documento) {
        if (!cuenta.getTitularDocumento().equals(documento)) {
            return Mono.error(new AccesoDenegadoException());
        }
        if (cuenta.getEstado() != EstadoCuenta.ACTIVA) {
            return Mono.error(new ReglaNegocioException(Codigo.CUENTA_NO_ACTIVA));
        }
        return Mono.just(cuenta);
    }

    private Mono<CuentaInscrita> validarInscripcion(Cuenta cuenta, String inscripcionId) {
        return inscripciones.buscarPorId(inscripcionId)
                .filter(i -> cuenta.getNumero().equals(i.getCuentaOrigen()))
                .switchIfEmpty(Mono.error(() -> new RecursoNoEncontradoException("Inscripción")))
                .flatMap(i -> i.getEstado() == EstadoInscripcion.ACTIVA
                        ? Mono.just(i)
                        : Mono.error(new ReglaNegocioException(Codigo.INSCRIPCION_NO_ACTIVA)));
    }

    private Mono<Acumulados> acumulados(Cuenta cuenta) {
        VentanaNegocio ventana = VentanaNegocio.desde(clock);
        Mono<Long> mesPrevio = cuenta.isExentaGmf()
                ? transferencias.sumarValorActivo(cuenta.getNumero(), ventana.inicioMes(), ventana.finMes())
                : Mono.just(0L);
        Mono<Long> dia = transferencias.sumarValorActivo(cuenta.getNumero(), ventana.inicioDia(), ventana.finDia());
        return Mono.zip(mesPrevio, dia, Acumulados::new);
    }

    private Mono<Transferencia> registrar(Cuenta cuenta, CuentaInscrita inscripcion,
                                          RegistrarTransferenciaCommand cmd, Acumulados acumulados) {
        long gmf = gmfCalculator.calcular(cmd.valor(), cuenta.isExentaGmf(), acumulados.mesPrevio());
        long debitoTotal = cmd.valor() + gmf;

        if (cuenta.getSaldoDisponible() < debitoTotal) {
            return Mono.error(new ReglaNegocioException(Codigo.SALDO_INSUFICIENTE));
        }
        if (acumulados.dia() + cmd.valor() > LIMITE_DIARIO) {
            return Mono.error(new ReglaNegocioException(Codigo.LIMITE_DIARIO));
        }

        Transferencia transferencia = Transferencia.builder()
                .id(UUID.randomUUID().toString())
                .cuentaOrigen(cuenta.getNumero())
                .inscripcionId(inscripcion.getId())
                .valor(cmd.valor())
                .gmf(gmf)
                .estado(EstadoTransferencia.PENDIENTE)
                .referenciaRci(null)
                .creadaUtc(Instant.now(clock))
                .descripcion(cmd.descripcion())
                .idempotencyKey(cmd.idempotencyKey())
                .build();

        Cuenta retenida = cuenta.toBuilder()
                .saldoDisponible(cuenta.getSaldoDisponible() - debitoTotal)
                .build();

        return cuentas.guardar(retenida)
                .then(Mono.defer(() -> transferencias.guardar(transferencia)));
    }

    private record Acumulados(long mesPrevio, long dia) {
    }
}