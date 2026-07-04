package com.psychological.pmpmessageinbottles.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String BOTTLE_EXCHANGE = "bottle-exchange";
    public static final String BOTTLE_AUDIT_QUEUE = "bottle-audit-queue";
    public static final String BOTTLE_AUDIT_ROUTING_KEY = "bottle.audit";

    public static final String BOTTLE_DELAYED_EXCHANGE = "bottle-delayed-exchange";
    public static final String BOTTLE_TIMEOUT_QUEUE = "bottle-timeout-queue";
    public static final String BOTTLE_TIMEOUT_ROUTING_KEY = "bottle.timeout";

    @Bean
    public Exchange bottleExchange() {
        return ExchangeBuilder.topicExchange(BOTTLE_EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue bottleAuditQueue() {
        return QueueBuilder.durable(BOTTLE_AUDIT_QUEUE).build();
    }

    @Bean
    public Binding bottleAuditBinding(Exchange bottleExchange, Queue bottleAuditQueue) {
        return BindingBuilder.bind(bottleAuditQueue).to(bottleExchange).with(BOTTLE_AUDIT_ROUTING_KEY).noargs();
    }

    @Bean
    public Exchange bottleDelayedExchange() {
        return ExchangeBuilder.directExchange(BOTTLE_DELAYED_EXCHANGE)
            .durable(true)
            .withArgument("x-delayed-type", "direct")
            .build();
    }

    @Bean
    public Queue bottleTimeoutQueue() {
        return QueueBuilder.durable(BOTTLE_TIMEOUT_QUEUE).build();
    }

    @Bean
    public Binding bottleTimeoutBinding(Exchange bottleDelayedExchange, Queue bottleTimeoutQueue) {
        return BindingBuilder.bind(bottleTimeoutQueue).to(bottleDelayedExchange).with(BOTTLE_TIMEOUT_ROUTING_KEY).noargs();
    }
}
