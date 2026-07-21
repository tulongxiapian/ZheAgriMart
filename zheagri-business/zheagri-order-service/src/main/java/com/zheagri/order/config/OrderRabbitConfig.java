package com.zheagri.order.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderRabbitConfig
{
    public static final String EXCHANGE = "zheagri.order.exchange";
    public static final String QUEUE = "zheagri.order.created.queue";
    public static final String ROUTING_KEY = "order.created";

    @Bean
    public DirectExchange orderExchange()
    {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue orderCreatedQueue()
    {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding orderCreatedBinding(DirectExchange orderExchange, Queue orderCreatedQueue)
    {
        return BindingBuilder.bind(orderCreatedQueue).to(orderExchange).with(ROUTING_KEY);
    }
}
