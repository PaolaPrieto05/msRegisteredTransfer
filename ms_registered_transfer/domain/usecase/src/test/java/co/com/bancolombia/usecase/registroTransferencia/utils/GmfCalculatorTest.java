package co.com.bancolombia.usecase.registroTransferencia.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GmfCalculatorTest {

    private final GmfCalculator calculator = new GmfCalculator();

    @Test
    void noExentaCobraCuatroPorMil() {
        // T-1006: 1.000.000 -> 4.000
        assertEquals(4_000, calculator.calcular(1_000_000, false, 0));
        // T-1003: 12.000.000 -> 48.000
        assertEquals(48_000, calculator.calcular(12_000_000, false, 0));
    }

    @Test
    void exentaDentroDelTopeNoCobra() {
        // T-1001 y T-1002: acumulado 9.000.000 + 8.900.000 < 18.330.900
        assertEquals(0, calculator.calcular(9_000_000, true, 0));
        assertEquals(0, calculator.calcular(8_900_000, true, 9_000_000));
    }

    @Test
    void exentaCobraSoloElExcedente() {
        // 18.330.900 exentos; 1.669.100 gravados -> 6.676,4 redondeado a 6.676
        assertEquals(6_676, calculator.calcular(20_000_000, true, 0));
    }

    @Test
    void exentaConTopeYaSuperadoCobraTodo() {
        assertEquals(4_000, calculator.calcular(1_000_000, true, GmfCalculator.TOPE_EXENCION));
    }

    @Test
    void redondeaAlPesoMasCercano() {
        // 1 * 4 / 1000 = 0,004 -> 0
        assertEquals(0, calculator.calcular(1, false, 0));
        // 125 * 4 / 1000 = 0,5 -> 1 (medio hacia arriba)
        assertEquals(1, calculator.calcular(125, false, 0));
    }
}