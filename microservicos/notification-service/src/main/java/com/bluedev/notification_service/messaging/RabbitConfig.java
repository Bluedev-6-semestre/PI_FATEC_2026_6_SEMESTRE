package com.bluedev.notification_service.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "bluedev.ocorrencias";
    public static final String ROUTING_KEY_REGISTRADA = "ocorrencia.registrada";
    public static final String FILA = "notificacoes.ocorrencia-registrada";
    public static final String FILA_ERROS = FILA + ".dlq";

    @Bean
    public TopicExchange ocorrenciasExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue filaNotificacoes() {
        // Exchange "" é o padrão do RabbitMQ: entrega direto na fila de erros.
        return QueueBuilder.durable(FILA)
                .deadLetterExchange("")
                .deadLetterRoutingKey(FILA_ERROS)
                .build();
    }

    @Bean
    public Queue filaErros() {
        return QueueBuilder.durable(FILA_ERROS).build();
    }

    @Bean
    public Binding bindingNotificacoes(Queue filaNotificacoes, TopicExchange ocorrenciasExchange) {
        return BindingBuilder.bind(filaNotificacoes)
                .to(ocorrenciasExchange)
                .with(ROUTING_KEY_REGISTRADA);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
