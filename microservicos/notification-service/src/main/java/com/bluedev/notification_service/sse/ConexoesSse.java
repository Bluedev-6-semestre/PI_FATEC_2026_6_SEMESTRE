package com.bluedev.notification_service.sse;

import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Aparelhos conectados agora (Server-Sent Events). Fica só em memória. */
@Component
public class ConexoesSse {

    private final Set<SseEmitter> conexoes = ConcurrentHashMap.newKeySet();

    public SseEmitter conectar() {
        // 0 = sem prazo; conexões mortas são removidas quando um envio falha.
        SseEmitter emitter = new SseEmitter(0L);
        emitter.onCompletion(() -> conexoes.remove(emitter));
        emitter.onTimeout(() -> conexoes.remove(emitter));
        emitter.onError(erro -> conexoes.remove(emitter));
        conexoes.add(emitter);
        // Primeiro envio imediato para o cliente receber os cabeçalhos.
        enviarPara(emitter, SseEmitter.event().comment("conectado"));
        return emitter;
    }

    public void enviar(String nome, Object dados) {
        for (SseEmitter emitter : conexoes) {
            enviarPara(emitter, SseEmitter.event()
                    .name(nome)
                    .data(dados, MediaType.APPLICATION_JSON));
        }
    }

    /** Mantém a conexão viva e descobre quem já desconectou. */
    @Scheduled(fixedRate = 20_000)
    public void manterVivas() {
        for (SseEmitter emitter : conexoes) {
            enviarPara(emitter, SseEmitter.event().comment("ping"));
        }
    }

    private void enviarPara(SseEmitter emitter, SseEmitter.SseEventBuilder evento) {
        try {
            emitter.send(evento);
        } catch (IOException | IllegalStateException exception) {
            conexoes.remove(emitter);
        }
    }
}
