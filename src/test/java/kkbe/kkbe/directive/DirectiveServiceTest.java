package kkbe.kkbe.directive;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import kkbe.kkbe.shared.location.Location;

class DirectiveServiceTest {

    @Test
    void addAssignsIdAndStores() {
        DirectiveService service = new DirectiveService();
        Directive d = service.add(DirectiveType.GATHER, List.of(new Location(1, 1)), List.of());

        assertThat(d.id()).isNotBlank();
        assertThat(service.getActive()).hasSize(1);
    }

    @Test
    void removeById() {
        DirectiveService service = new DirectiveService();
        Directive d = service.add(DirectiveType.GATHER, List.of(new Location(1, 1)), List.of());

        assertThat(service.remove(d.id())).isTrue();
        assertThat(service.getActive()).isEmpty();
    }

    @Test
    void clearAllRemovesEverything() {
        DirectiveService service = new DirectiveService();
        service.add(DirectiveType.AVOID, List.of(), List.of());
        service.add(DirectiveType.BLOCK, List.of(), List.of());

        service.clearAll();

        assertThat(service.getActive()).isEmpty();
    }

    @Test
    void appliesToGlobalVersusSelection() {
        Directive global = new Directive("d1", DirectiveType.GATHER, List.of(), List.of());
        Directive selective = new Directive("d2", DirectiveType.GATHER, List.of(), List.of("w1"));

        assertThat(global.appliesTo("irgendwer")).isTrue();
        assertThat(selective.appliesTo("w1")).isTrue();
        assertThat(selective.appliesTo("w2")).isFalse();
    }
}
