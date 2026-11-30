package ma.enset.analytics;

import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Interactive queries on the Kafka Streams window store. */
@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final StreamsBuilderFactoryBean factoryBean;

    public AnalyticsController(StreamsBuilderFactoryBean factoryBean) {
        this.factoryBean = factoryBean;
    }

    public record WindowStat(long windowStart, long windowEnd, long count, double total) {}

    /** Statistics of every 5-second window of the last {@code seconds} seconds (gaps filled with 0). */
    @GetMapping("/windows")
    public List<WindowStat> windows(@RequestParam(defaultValue = "60") long seconds) {
        long size = KafkaStreamsConfig.WINDOW.toMillis();
        long now = Instant.now().toEpochMilli();
        long lastStart = now - (now % size);
        long firstStart = lastStart - (seconds * 1000 / size - 1) * size;

        Map<Long, WindowStat> found = new java.util.HashMap<>();
        ReadOnlyWindowStore<String, OrderStats> store = store();
        if (store != null) {
            try (WindowStoreIterator<OrderStats> it = store.fetch(KafkaStreamsConfig.KEY,
                    Instant.ofEpochMilli(firstStart), Instant.ofEpochMilli(lastStart))) {
                it.forEachRemaining(kv -> found.put(kv.key, new WindowStat(kv.key, kv.key + size,
                        kv.value.getCount(), Math.round(kv.value.getTotal() * 100) / 100.0)));
            }
        }
        List<WindowStat> result = new ArrayList<>();
        for (long start = firstStart; start <= lastStart; start += size) {
            result.add(found.getOrDefault(start, new WindowStat(start, start + size, 0, 0)));
        }
        return result;
    }

    @GetMapping("/state")
    public Map<String, String> state() {
        KafkaStreams ks = factoryBean.getKafkaStreams();
        return Map.of("state", ks == null ? "NOT_STARTED" : ks.state().name());
    }

    private ReadOnlyWindowStore<String, OrderStats> store() {
        KafkaStreams ks = factoryBean.getKafkaStreams();
        if (ks == null || ks.state() != KafkaStreams.State.RUNNING) return null;
        return ks.store(StoreQueryParameters.fromNameAndType(KafkaStreamsConfig.STORE,
                QueryableStoreTypes.windowStore()));
    }
}
