package ma.enset.analytics;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.annotation.KafkaStreamsDefaultConfiguration;
import org.springframework.kafka.config.KafkaStreamsConfiguration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Real-time analytics with Kafka Streams:
 * orders topic -> tumbling window of 5 seconds -> (count, total) per window,
 * materialized in a queryable window store.
 */
@Configuration
@EnableKafkaStreams
public class KafkaStreamsConfig {

    public static final String TOPIC = "orders";
    public static final String STORE = "orders-stats-store";
    public static final String KEY = "ALL";
    public static final Duration WINDOW = Duration.ofSeconds(5);

    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean(name = KafkaStreamsDefaultConfiguration.DEFAULT_STREAMS_CONFIG_BEAN_NAME)
    public KafkaStreamsConfiguration streamsConfig() {
        Map<String, Object> props = new HashMap<>();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "orders-analytics");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.StringSerde.class);
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.StringSerde.class);
        props.put(StreamsConfig.COMMIT_INTERVAL_MS_CONFIG, 1000);
        props.put(StreamsConfig.STATESTORE_CACHE_MAX_BYTES_CONFIG, 0);
        return new KafkaStreamsConfiguration(props);
    }

    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public KStream<String, String> ordersStream(StreamsBuilder builder) {
        JsonSerde<OrderStats> statsSerde = new JsonSerde<>(OrderStats.class);
        statsSerde.noTypeInfo();

        KStream<String, String> stream = builder.stream(TOPIC, Consumed.with(Serdes.String(), Serdes.String()));
        stream
                .mapValues(this::extractTotal)
                .groupBy((k, total) -> KEY, Grouped.with(Serdes.String(), Serdes.Double()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(WINDOW))
                .aggregate(OrderStats::new,
                        (key, total, stats) -> stats.add(total),
                        Materialized.<String, OrderStats, WindowStore<Bytes, byte[]>>as(STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(statsSerde)
                                .withRetention(Duration.ofHours(1))) // keep 1h of windows queryable
                .toStream()
                .foreach((w, s) -> System.out.printf("Window [%s - %s] count=%d total=%.2f%n",
                        w.window().startTime(), w.window().endTime(), s.getCount(), s.getTotal()));
        return stream;
    }

    private double extractTotal(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            return node.path("total").asDouble(0);
        } catch (Exception e) {
            return 0;
        }
    }
}
