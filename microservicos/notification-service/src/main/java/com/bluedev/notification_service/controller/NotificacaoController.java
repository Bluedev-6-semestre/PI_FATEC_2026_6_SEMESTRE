package com.bluedev.notification_service.controller;

import com.bluedev.notification_service.sse.ConexoesSse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    private final ConexoesSse conexoes;

    public NotificacaoController(ConexoesSse conexoes) {
        this.conexoes = conexoes;
    }

    /** O app fica conectado aqui e recebe cada ocorrência registrada. */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return conexoes.conectar();
    }
}
