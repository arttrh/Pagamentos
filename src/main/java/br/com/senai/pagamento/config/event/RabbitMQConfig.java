package br.com.senai.pagamento.config.event;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(
                "payment.events",
                true,
                false
        );
    }

    @Bean
    public Queue paymentRequestQueue() {
        return new Queue(
                "payment-request",
                true
        );
    }

    @Bean
    public Queue refundRequestQueue() {
        return new Queue(
                "refund-request"
        );
    }

    @Bean
    public Queue paymentCreatedQueue() {
        return new Queue(
                "payment-created",
                true
        );
    }

    @Bean
    public Queue paymentApprovedQueue() {
        return new Queue(
                "payment-approved",
                true
        );
    }

    @Bean
    public Queue paymentRejectedQueue() {
        return new Queue(
                "payment-rejected",
                true
        );
    }

    @Bean
    public Queue paymentCancelledQueue() {
        return new Queue(
                "payment-cancelled",
                true
        );
    }

    @Bean
    public Queue paymentRefundedQueue() {
        return new Queue(
                "payment-refunded",
                true
        );
    }

    @Bean
    public Binding paymentRequestBinding(
            Queue paymentRequestQueue,
            TopicExchange paymentExchange) {
        return BindingBuilder
                .bind(paymentRequestQueue)
                .to(paymentExchange)
                .with("payment.request");
    }

    @Bean
    public Binding refundRequestBinding(
            Queue refundRequestQueue,
            TopicExchange paymentExchange) {
        return BindingBuilder
                .bind(refundRequestQueue)
                .to(paymentExchange)
                .with("refund.request");
    }

    @Bean
    public Binding paymentCreatedBinding(
            Queue paymentCreatedQueue,
            TopicExchange paymentExchange) {
        return BindingBuilder
                .bind(paymentCreatedQueue)
                .to(paymentExchange)
                .with("payment.created");
    }

    @Bean
    public Binding paymentApprovedBinding(
            Queue paymentApprovedQueue,
            TopicExchange paymentExchange) {
        return BindingBuilder
                .bind(paymentApprovedQueue)
                .to(paymentExchange)
                .with("payment.approved");
    }


    @Bean
    public Binding paymentRejectedBinding(
            Queue paymentRejectedQueue,
            TopicExchange paymentExchange) {
        return BindingBuilder
                .bind(paymentRejectedQueue)
                .to(paymentExchange)
                .with("payment.rejected");
    }


    @Bean
    public Binding paymentCancelledBinding(
            Queue paymentCancelledQueue,
            TopicExchange paymentExchange) {
        return BindingBuilder
                .bind(paymentCancelledQueue)
                .to(paymentExchange)
                .with("payment.cancelled");
    }


    @Bean
    public Binding paymentRefundedBinding(
            Queue paymentRefundedQueue,
            TopicExchange paymentExchange) {
        return BindingBuilder
                .bind(paymentRefundedQueue)
                .to(paymentExchange)
                .with("payment.refunded");
    }

    @Bean
    public JacksonJsonMessageConverter converter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            JacksonJsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            JacksonJsonMessageConverter converter
            ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        return factory;
    }
}