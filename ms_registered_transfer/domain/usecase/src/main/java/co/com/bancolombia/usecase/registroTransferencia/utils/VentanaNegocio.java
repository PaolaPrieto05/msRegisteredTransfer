package co.com.bancolombia.usecase.registroTransferencia.utils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

public record VentanaNegocio(Instant inicioDia, Instant finDia, Instant inicioMes, Instant finMes) {

    public static final ZoneId ZONA_NEGOCIO = ZoneId.of("America/Bogota");

    public static VentanaNegocio desde(Clock clock) {
        LocalDate hoy = LocalDate.now(clock.withZone(ZONA_NEGOCIO));
        YearMonth mes = YearMonth.from(hoy);
        return new VentanaNegocio(
                inicioDe(hoy),
                inicioDe(hoy.plusDays(1)),
                inicioDe(mes.atDay(1)),
                inicioDe(mes.plusMonths(1).atDay(1)));
    }

    private static Instant inicioDe(LocalDate fecha) {
        return fecha.atStartOfDay(ZONA_NEGOCIO).toInstant();
    }
}