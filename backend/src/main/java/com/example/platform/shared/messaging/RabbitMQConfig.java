package com.example.platform.shared.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DeadLetterExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "platform.events";
    public static final String DLX = "platform.events.dlx";

    public static final String QUEUE_USERS = "q.users";
    public static final String QUEUE_SCHEDULES = "q.schedules";
    public static final String QUEUE_ECOMMERCE = "q.ecommerce";
    public static final String QUEUE_ETL = "q.etl";
    public static final String QUEUE_NOTIFICATIONS = "q.notifications";
    public static final String QUEUE_AUDIT = "q.audit";

    public static final String QUEUE_USERS_DLQ = "q.users.dlq";
    public static final String QUEUE_SCHEDULES_DLQ = "q.schedules.dlq";
    public static final String QUEUE_ECOMMERCE_DLQ = "q.ecommerce.dlq";
    public static final String QUEUE_ETL_DLQ = "q.etl.dlq";
    public static final String QUEUE_NOTIFICATIONS_DLQ = "q.notifications.dlq";
    public static final String QUEUE_AUDIT_DLQ = "q.audit.dlq";

    @Bean
    public TopicExchange platformEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public TopicExchange platformEventsDlx() {
        return new TopicExchange(DLX);
    }

    @Bean
    public Queue usersQueue() {
        return QueueBuilder.durable(QUEUE_USERS)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(QUEUE_USERS_DLQ)
                .build();
    }

    @Bean
    public Queue schedulesQueue() {
        return QueueBuilder.durable(QUEUE_SCHEDULES)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(QUEUE_SCHEDULES_DLQ)
                .build();
    }

    @Bean
    public Queue ecommerceQueue() {
        return QueueBuilder.durable(QUEUE_ECOMMERCE)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(QUEUE_ECOMMERCE_DLQ)
                .build();
    }

    @Bean
    public Queue etlQueue() {
        return QueueBuilder.durable(QUEUE_ETL)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(QUEUE_ETL_DLQ)
                .build();
    }

    @Bean
    public Queue notificationsQueue() {
        return QueueBuilder.durable(QUEUE_NOTIFICATIONS)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(QUEUE_NOTIFICATIONS_DLQ)
                .build();
    }

    @Bean
    public Queue auditQueue() {
        return QueueBuilder.durable(QUEUE_AUDIT)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(QUEUE_AUDIT_DLQ)
                .build();
    }

    @Bean
    public Queue usersDlq() {
        return QueueBuilder.durable(QUEUE_USERS_DLQ).build();
    }

    @Bean
    public Queue schedulesDlq() {
        return QueueBuilder.durable(QUEUE_SCHEDULES_DLQ).build();
    }

    @Bean
    public Queue ecommerceDlq() {
        return QueueBuilder.durable(QUEUE_ECOMMERCE_DLQ).build();
    }

    @Bean
    public Queue etlDlq() {
        return QueueBuilder.durable(QUEUE_ETL_DLQ).build();
    }

    @Bean
    public Queue notificationsDlq() {
        return QueueBuilder.durable(QUEUE_NOTIFICATIONS_DLQ).build();
    }

    @Bean
    public Queue auditDlq() {
        return QueueBuilder.durable(QUEUE_AUDIT_DLQ).build();
    }

    @Bean
    public Binding usersBinding() {
        return BindingBuilder.bind(usersQueue()).to(platformEventsExchange()).with("user.*");
    }

    @Bean
    public Binding schedulesBinding() {
        return BindingBuilder.bind(schedulesQueue()).to(platformEventsExchange()).with("schedule.*");
    }

    @Bean
    public Binding ecommerceBinding() {
        return BindingBuilder.bind(ecommerceQueue()).to(platformEventsExchange()).with("ecommerce.*");
    }

    @Bean
    public Binding etlBinding() {
        return BindingBuilder.bind(etlQueue()).to(platformEventsExchange()).with("etl.*");
    }

    @Bean
    public Binding notificationsBinding() {
        return BindingBuilder.bind(notificationsQueue()).to(platformEventsExchange()).with("notification.*");
    }

    @Bean
    public Binding auditBinding() {
        return BindingBuilder.bind(auditQueue()).to(platformEventsExchange()).with("audit.*");
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory,
                                          Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
