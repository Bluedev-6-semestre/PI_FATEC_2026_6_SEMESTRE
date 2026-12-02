package com.bluedev.occurrence_service.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OcorrenciaEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OcorrenciaEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public OcorrenciaEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publica só depois do commit, para nunca avisar sobre uma ocorrência que
     * não foi salva. Falha no RabbitMQ não desfaz nem quebra o cadastro.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publicar(OcorrenciaRegistradaEvent evento) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE,
                    RabbitConfig.ROUTING_KEY_REGISTRADA,
                    evento);
            log.info("Evento publicado: ocorrência {}", evento.id());
        } catch (AmqpException exception) {
            log.error("Não foi possível publicar o evento da ocorrência {}", evento.id(), exception);
        }
    }
}
