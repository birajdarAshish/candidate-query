package com.candidate.command.CandidateQuery.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class CandidateEventsRabbitConfig {

    @Bean
    CachingConnectionFactory rabbitConnectionFactory(
        @Value("${spring.rabbitmq.host}") String host,
        @Value("${spring.rabbitmq.port}") int port,
        @Value("${spring.rabbitmq.username}") String username,
        @Value("${spring.rabbitmq.password}") String password
    ) {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(host, port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        return connectionFactory;
    }

    @Bean
    RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        return factory;
    }

    @Bean
    DirectExchange candidateEventsExchange(
        @Value("${candidate.events.exchange}") String exchangeName
    ) {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    Queue candidateQueryEventsQueue(
        @Value("${candidate.events.query-queue}") String queueName
    ) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Binding candidateCreatedBinding(Queue candidateQueryEventsQueue, DirectExchange candidateEventsExchange) {
        return BindingBuilder.bind(candidateQueryEventsQueue)
            .to(candidateEventsExchange)
            .with("candidate.created");
    }

    @Bean
    Binding candidateUpdatedBinding(Queue candidateQueryEventsQueue, DirectExchange candidateEventsExchange) {
        return BindingBuilder.bind(candidateQueryEventsQueue)
            .to(candidateEventsExchange)
            .with("candidate.updated");
    }

    @Bean
    Binding candidateDeletedBinding(Queue candidateQueryEventsQueue, DirectExchange candidateEventsExchange) {
        return BindingBuilder.bind(candidateQueryEventsQueue)
            .to(candidateEventsExchange)
            .with("candidate.deleted");
    }
}
