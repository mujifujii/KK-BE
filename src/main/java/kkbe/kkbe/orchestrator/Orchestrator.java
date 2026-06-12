package kkbe.kkbe.orchestrator;

/**
 * Zentrale Koordinationsinstanz (Identität der Leitstelle).
 *
 * Hinweis: Der Orchestrator hält bewusst KEINE eigene Watcher-Liste mehr.
 * Der lebende Watcher-Bestand liegt allein im WatcherService (eine Quelle
 * der Wahrheit). So gibt es keinen doppelten, auseinanderlaufenden Speicher.
 */
public class Orchestrator {

    private final String id;
    private final String name;

    public Orchestrator(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
