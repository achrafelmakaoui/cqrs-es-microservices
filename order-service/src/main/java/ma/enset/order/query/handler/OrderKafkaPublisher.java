package ma.enset.order.query.handler;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

import static ma.enset.order.coreapi.OrderApi.*;

/**
 * Bridges the Axon event store and Kafka: every new order is published on the
 * "orders" topic so that analytics-service can compute real-time statistics.
 * Only events younger than one minute are forwarded, so a replay of the event
 * store does not flood the analytics with old orders.
 */
@Component
@ProcessingGroup("kafka-publisher")
@Slf4j
public class OrderKafkaPublisher {

    public static final String TOPIC = "orders";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderKafkaPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @EventHandler
    public void on(OrderCreatedEvent e, @Timestamp Instant timestamp) {
        if (timestamp.isBefore(Instant.now().minus(Duration.ofMinutes(1)))) return;
        double total = e.lines().stream().mapToDouble(OrderLine::amount).sum();
        int items = e.lines().stream().mapToInt(OrderLine::quantity).sum();
        OrderKafkaEvent msg = new OrderKafkaEvent(e.id(), e.customerId(), Math.round(total * 100) / 100.0, items,
                timestamp.toEpochMilli());
        kafkaTemplate.send(TOPIC, e.customerId(), msg);
        log.info("Kafka -> {} : {}", TOPIC, msg);
    }

    @Configuration
    static class TopicConfig {
        @Bean
        NewTopic ordersTopic() {
            return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
        }
    }
}
