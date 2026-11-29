package com.bluedev.notification_service.messaging;

/** Mesmo formato JSON publicado pelo occurrence-service. */
public record OcorrenciaRegistradaEvent(
        Integer id,
        Integer usuarioId,
        Integer maquinaId,
        String titulo,
        String tipo,
        String status
) {}
