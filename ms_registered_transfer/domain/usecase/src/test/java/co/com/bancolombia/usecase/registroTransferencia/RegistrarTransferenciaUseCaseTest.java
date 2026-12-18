package co.com.bancolombia.usecase.registroTransferencia;

import co.com.bancolombia.model.cuenta.Cuenta;
import co.com.bancolombia.model.cuenta.EstadoCuenta;
import co.com.bancolombia.model.cuenta.TipoCuenta;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarTransferenciaUseCaseTest {

    private static final String DOC_TITULAR = "1094881234";
    private static final String CUENTA_NO_EXENTA = "0012-3345-9021";
    private static final String CUENTA_EXENTA = "0012-7781-0045";
    private static final String CUENTA_BLOQUEADA = "0012-5502-3317";
    private static final String CUENTA_LIMITE = "0012-9001-4471";
    private static final String CUENTA_POCO_SALDO = "0012-6620-1188";

    // Inicio de día y mes en America/Bogota (UTC-5)
    private static final Instant INICIO_DIA = Instant.parse("2026-11-19T05:00:00Z");
    private static final Instant INICIO_MES = Instant.parse("2026-11-01T05:00:00Z");

    @Mock private CuentaRepository cuentas;
    @Mock private CuentaInscritaRepository inscripciones;
    @Mock private TransferenciaRepository transferencias;

    private RegistrarTransferenciaUseCase useCase;
    private Clock clock;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(Instant.parse("2026-11-19T15:00:00Z"), ZoneOffset.UTC);
        useCase = new RegistrarTransferenciaUseCase(cuentas, inscripciones, transferencias,
                new GmfCalculator(), clock);
    }

    @Test
    void registraTransferenciaPendienteConGmfYRetencion() {
        Cuenta cuenta = cuenta(CUENTA_NO_EXENTA, DOC_TITULAR, EstadoCuenta.ACTIVA, 31_200_000L, false);
        stubCuenta(cuenta);
        stubInscripcion(inscripcion("INS-02", CUENTA_NO_EXENTA, EstadoInscripcion.ACTIVA));
        when(transferencias.sumarValorActivo(eq(CUENTA_NO_EXENTA), any(), any())).thenReturn(Mono.just(0L));
        when(cuentas.guardar(any())).thenAnswer(inv -> Mono.just(inv.<Cuenta>getArgument(0)));
        when(transferencias.guardar(any())).thenAnswer(inv -> Mono.just(inv.<Transferencia>getArgument(0)));

        UUID idem = UUID.randomUUID();
        RegistrarTransferenciaCommand cmd = comando(idem, DOC_TITULAR, CUENTA_NO_EXENTA, "INS-02", 1_000_000L);

        StepVerifier.create(useCase.ejecutar(cmd))
                .assertNext(t -> {
                    assertEquals(EstadoTransferencia.PENDIENTE, t.getEstado());
                    assertEquals(1_000_000L, t.getValor());
                    assertEquals(4_000L, t.getGmf());
                    assertEquals(idem, t.getIdempotencyKey());
                    assertEquals(CUENTA_NO_EXENTA, t.getCuentaOrigen());
                })
                .verifyComplete();

        ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);
        verify(cuentas).guardar(captor.capture());
        assertEquals(31_200_000L - 1_004_000L, captor.getValue().getSaldoDisponible());
    }

    @Test
    void cuentaExentaCalculaGmfSoloSobreElExcesoDelTope() {
        Cuenta cuenta = cuenta(CUENTA_EXENTA, DOC_TITULAR, EstadoCuenta.ACTIVA, 18_950_000L, true);
        stubCuenta(cuenta);
        stubInscripcion(inscripcion("INS-03", CUENTA_EXENTA, EstadoInscripcion.ACTIVA));
        when(transferencias.sumarValorActivo(eq(CUENTA_EXENTA), any(), any())).thenAnswer(inv ->
                Mono.just(INICIO_MES.equals(inv.getArgument(1)) ? 17_900_000L : 0L));
        when(cuentas.guardar(any())).thenAnswer(inv -> Mono.just(inv.<Cuenta>getArgument(0)));
        when(transferencias.guardar(any())).thenAnswer(inv -> Mono.just(inv.<Transferencia>getArgument(0)));

        RegistrarTransferenciaCommand cmd = comando(UUID.randomUUID(), DOC_TITULAR, CUENTA_EXENTA, "INS-03", 1_000_000L);

        StepVerifier.create(useCase.ejecutar(cmd))
                .assertNext(t -> assertEquals(2_276L, t.getGmf()))
                .verifyComplete();
    }

    @Test
    void documentoNoTitularRechazaConAccesoDenegado() {
        stubCuenta(cuenta(CUENTA_NO_EXENTA, DOC_TITULAR, EstadoCuenta.ACTIVA, 31_200_000L, false));

        StepVerifier.create(useCase.ejecutar(comando(UUID.randomUUID(), "999", CUENTA_NO_EXENTA, "INS-02", 1_000L)))
                .expectError(AccesoDenegadoException.class)
                .verify();
    }

    @Test
    void cuentaBloqueadaNoPermiteTransferir() {
        stubCuenta(cuenta(CUENTA_BLOQUEADA, DOC_TITULAR, EstadoCuenta.BLOQUEADA, 900_000L, true));

        StepVerifier.create(useCase.ejecutar(comando(UUID.randomUUID(), DOC_TITULAR, CUENTA_BLOQUEADA, "INS-01", 1_000L)))
                .expectErrorMatches(e -> codigoEs(e, Codigo.CUENTA_NO_ACTIVA))
                .verify();
    }

    @Test
    void inscripcionPendienteNoPermiteTransferir() {
        stubCuenta(cuenta(CUENTA_POCO_SALDO, DOC_TITULAR, EstadoCuenta.ACTIVA, 95_000L, false));
        stubInscripcion(inscripcion("INS-05", CUENTA_POCO_SALDO, EstadoInscripcion.PENDIENTE));

        StepVerifier.create(useCase.ejecutar(comando(UUID.randomUUID(), DOC_TITULAR, CUENTA_POCO_SALDO, "INS-05", 1_000L)))
                .expectErrorMatches(e -> codigoEs(e, Codigo.INSCRIPCION_NO_ACTIVA))
                .verify();
    }

    @Test
    void inscripcionDeOtraCuentaNoSeEncuentra() {
        stubCuenta(cuenta(CUENTA_NO_EXENTA, DOC_TITULAR, EstadoCuenta.ACTIVA, 31_200_000L, false));
        stubInscripcion(inscripcion("INS-01", "0012-3345-8810", EstadoInscripcion.ACTIVA));

        StepVerifier.create(useCase.ejecutar(comando(UUID.randomUUID(), DOC_TITULAR, CUENTA_NO_EXENTA, "INS-01", 1_000L)))
                .expectError(RecursoNoEncontradoException.class)
                .verify();
    }

    @Test
    void saldoInsuficienteConsideraGmf() {
        Cuenta cuenta = cuenta(CUENTA_POCO_SALDO, "52733901", EstadoCuenta.ACTIVA, 95_000L, false);
        stubCuenta(cuenta);
        stubInscripcion(inscripcion("INS-X", CUENTA_POCO_SALDO, EstadoInscripcion.ACTIVA));
        when(transferencias.sumarValorActivo(eq(CUENTA_POCO_SALDO), any(), any())).thenReturn(Mono.just(0L));

        // 100.000 + 400 de GMF = 100.400 > 95.000
        StepVerifier.create(useCase.ejecutar(comando(UUID.randomUUID(), "52733901", CUENTA_POCO_SALDO, "INS-X", 100_000L)))
                .expectErrorMatches(e -> codigoEs(e, Codigo.SALDO_INSUFICIENTE))
                .verify();
    }

    @Test
    void superarLimiteDiarioRechaza() {
        stubCuenta(cuenta(CUENTA_LIMITE, "900456321", EstadoCuenta.ACTIVA, 1_250_000_000L, false));
        stubInscripcion(inscripcion("INS-02", CUENTA_LIMITE, EstadoInscripcion.ACTIVA));
        when(transferencias.sumarValorActivo(eq(CUENTA_LIMITE), any(), any())).thenReturn(Mono.just(19_500_000L));

        StepVerifier.create(useCase.ejecutar(comando(UUID.randomUUID(), "900456321", CUENTA_LIMITE, "INS-02", 1_000_000L)))
                .expectErrorMatches(e -> codigoEs(e, Codigo.LIMITE_DIARIO))
                .verify();
    }

    private void stubCuenta(Cuenta cuenta) {
        when(cuentas.buscarPorNumero(cuenta.getNumero())).thenReturn(Mono.just(cuenta));
    }

    private void stubInscripcion(CuentaInscrita inscripcion) {
        when(inscripciones.buscarPorId(inscripcion.getId())).thenReturn(Mono.just(inscripcion));
    }

    private static Cuenta cuenta(String numero, String documento, EstadoCuenta estado, long saldo, boolean exenta) {
        return Cuenta.builder()
                .numero(numero)
                .titularDocumento(documento)
                .tipo(TipoCuenta.AHORROS)
                .estado(estado)
                .saldoDisponible(saldo)
                .exentaGmf(exenta)
                .build();
    }

    private static CuentaInscrita inscripcion(String id, String cuentaOrigen, EstadoInscripcion estado) {
        return CuentaInscrita.builder()
                .id(id)
                .cuentaOrigen(cuentaOrigen)
                .bancoDestino("0051")
                .numeroDestino("4402187733")
                .tipoDestino(TipoCuenta.AHORROS)
                .documentoBeneficiario("80123456")
                .estado(estado)
                .inscritaUtc(Instant.parse("2026-10-01T00:00:00Z"))
                .build();
    }

    private static RegistrarTransferenciaCommand comando(UUID idem, String doc, String cuenta, String insc, long valor) {
        return new RegistrarTransferenciaCommand(idem, doc, cuenta, insc, valor, "Prueba");
    }

    private static boolean codigoEs(Throwable e, Codigo codigo) {
        return e instanceof ReglaNegocioException r && r.getCodigo() == codigo;
    }
}