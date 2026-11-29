package com.bluedev.occurrence_service.messaging;

/** Mensagem publicada quando uma ocorrência é registrada. */
public record OcorrenciaRegistradaEvent(
        Integer id,
        Integer usuarioId,
        Integer maquinaId,
        String titulo,
        String tipo,
        String status
) {}
