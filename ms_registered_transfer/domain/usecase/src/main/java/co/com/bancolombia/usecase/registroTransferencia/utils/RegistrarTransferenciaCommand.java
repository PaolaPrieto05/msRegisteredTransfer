package co.com.bancolombia.usecase.registroTransferencia.utils;

import java.util.UUID;

public record RegistrarTransferenciaCommand(
        UUID idempotencyKey,
        String documentoCliente,
        String cuentaOrigen,
        String inscripcionId,
        long valor,
        String descripcion) {
}