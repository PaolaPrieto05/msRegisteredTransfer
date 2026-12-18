package co.com.bancolombia.usecase.consultartransferencias;

import co.com.bancolombia.model.cuenta.Cuenta;
import co.com.bancolombia.model.cuenta.EstadoCuenta;
import co.com.bancolombia.model.cuenta.TipoCuenta;
import co.com.bancolombia.model.cuenta.gateways.CuentaRepository;
import co.com.bancolombia.model.exception.AccesoDenegadoException;
import co.com.bancolombia.model.exception.RecursoNoEncontradoException;
import co.com.bancolombia.model.transferencia.EstadoTransferencia;
import co.com.bancolombia.model.transferencia.Transferencia;
import co.com.bancolombia.model.transferencia.gateways.TransferenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarTransferenciasUseCaseTest {

    private static final String CUENTA = "0012-3345-9021";
    private static final String DOC = "1094881234";

    @Mock private CuentaRepository cuentas;
    @Mock private TransferenciaRepository transferencias;

    private ConsultarTransferenciasUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ConsultarTransferenciasUseCase(cuentas, transferencias);
    }

    @Test
    void consultaTransferenciaDelTitular() {
        when(transferencias.buscarPorId("T-1006")).thenReturn(Mono.just(transferencia("T-1006", CUENTA)));
        when(cuentas.buscarPorNumero(CUENTA)).thenReturn(Mono.just(cuenta(CUENTA, DOC)));

        StepVerifier.create(useCase.consultar("T-1006", DOC))
                .assertNext(t -> assertEquals("T-1006", t.getId()))
                .verifyComplete();
    }

    @Test
    void transferenciaInexistenteLanzaNoEncontrado() {
        when(transferencias.buscarPorId("T-9999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.consultar("T-9999", DOC))
                .expectError(RecursoNoEncontradoException.class)
                .verify();
    }

    @Test
    void consultaDeOtroTitularDeniega() {
        when(transferencias.buscarPorId("T-1006")).thenReturn(Mono.just(transferencia("T-1006", CUENTA)));
        when(cuentas.buscarPorNumero(CUENTA)).thenReturn(Mono.just(cuenta(CUENTA, "999")));

        StepVerifier.create(useCase.consultar("T-1006", DOC))
                .expectError(AccesoDenegadoException.class)
                .verify();
    }

    @Test
    void listaPaginadaAcotaElTamanio() {
        when(cuentas.buscarPorNumero(CUENTA)).thenReturn(Mono.just(cuenta(CUENTA, DOC)));
        when(transferencias.buscarPorCuenta(CUENTA, 0, 100))
                .thenReturn(Flux.just(transferencia("T-1006", CUENTA)));

        StepVerifier.create(useCase.listar(CUENTA, DOC, 0, 500))
                .expectNextCount(1)
                .verifyComplete();
    }

    private static Cuenta cuenta(String numero, String documento) {
        return Cuenta.builder()
                .numero(numero)
                .titularDocumento(documento)
                .tipo(TipoCuenta.CORRIENTE)
                .estado(EstadoCuenta.ACTIVA)
                .saldoDisponible(31_200_000L)
                .exentaGmf(false)
                .build();
    }

    private static Transferencia transferencia(String id, String cuentaOrigen) {
        return Transferencia.builder()
                .id(id)
                .cuentaOrigen(cuentaOrigen)
                .inscripcionId("INS-02")
                .valor(1_000_000L)
                .gmf(4_000L)
                .estado(EstadoTransferencia.APROBADA)
                .build();
    }
}