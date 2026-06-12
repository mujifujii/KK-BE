package kkbe.kkbe.directive;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import kkbe.kkbe.shared.location.Location;

/**
 * Hält ALLE aktuell aktiven Direktiven. Mehrere gleichzeitig möglich –
 * jede mit eigener id, einzeln entfernbar.
 */
@Service
public class DirectiveService {

    private final List<Directive> directives = new CopyOnWriteArrayList<>();
    private final AtomicLong counter = new AtomicLong();

    public Directive add(DirectiveType type, List<Location> points, List<String> watcherIds) {
        Directive directive = new Directive(
                "d" + counter.incrementAndGet(),
                type,
                points == null ? List.of() : List.copyOf(points),
                watcherIds == null ? List.of() : List.copyOf(watcherIds));
        directives.add(directive);
        return directive;
    }

    public List<Directive> getActive() {
        return directives;
    }

    public boolean remove(String id) {
        return directives.removeIf(d -> d.id().equals(id));
    }

    public void clearAll() {
        directives.clear();
    }
}
