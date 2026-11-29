package com.bluedev.occurrence_service.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Lado produtor: declara apenas o exchange. As filas pertencem a quem consome,
 * então novos consumidores podem ser ligados sem alterar este serviço.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "bluedev.ocorrencias";
    public static final String ROUTING_KEY_REGISTRADA = "ocorrencia.registrada";

    @Bean
    public TopicExchange ocorrenciasExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
