package kkbe.kkbe.chaperone;

import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.stereotype.Component;

/**
 * Begrenztes Einsatz-Log (neueste zuerst).
 */
@Component
public class HelpLog {

    private static final int MAX = 100;
    private final Deque<HelpEvent> events = new ConcurrentLinkedDeque<>();

    public void record(String chaperoneId, String watcherId, long timestamp) {
        events.addFirst(new HelpEvent(chaperoneId, watcherId, timestamp));
        while (events.size() > MAX) {
            events.removeLast();
        }
    }

    public List<HelpEvent> recent(int n) {
        return events.stream().limit(n).toList();
    }
}
