package com.bluedev.notification_service.messaging;

import com.bluedev.notification_service.sse.ConexoesSse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OcorrenciaRegistradaListener {

    private static final Logger log = LoggerFactory.getLogger(OcorrenciaRegistradaListener.class);

    private final ConexoesSse conexoes;

    public OcorrenciaRegistradaListener(ConexoesSse conexoes) {
        this.conexoes = conexoes;
    }

    @RabbitListener(queues = RabbitConfig.FILA)
    public void receber(OcorrenciaRegistradaEvent evento) {
        log.info("Ocorrência {} recebida da fila", evento.id());
        conexoes.enviar("ocorrencia-registrada", evento);
    }
}
