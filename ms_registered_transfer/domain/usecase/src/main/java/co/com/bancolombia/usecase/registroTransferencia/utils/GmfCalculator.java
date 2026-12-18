package co.com.bancolombia.usecase.registroTransferencia.utils;

public class GmfCalculator {

    static final long UVT = 52_374L;
    static final long TOPE_EXENCION = 350 * UVT; // 18.330.900
    private static final long TASA_POR_MIL = 4;

    /**
     * @param valor               monto a transferir
     * @param exenta              si la cuenta está exenta de GMF
     * @param acumuladoMesPrevio  suma de valores del mes (Colombia) antes de esta transferencia
     */
    public long calcular(long valor, boolean exenta, long acumuladoMesPrevio) {
        long exento = exenta
                ? Math.max(0, Math.min(valor, TOPE_EXENCION - acumuladoMesPrevio))
                : 0;
        return aPesoMasCercano((valor - exento) * TASA_POR_MIL);
    }

    private static long aPesoMasCercano(long cuatroPorMil) {
        return (cuatroPorMil + 500) / 1000;
    }
}