package kkbe.kkbe.chaperone;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import kkbe.kkbe.shared.location.Location;

class ChaperoneTest {

    @Test
    void autoModeOperatesEverywhere() {
        Chaperone c = new Chaperone("c1", new Location(0, 0));
        assertThat(c.operatesAt(new Location(50, 50))).isTrue();
    }

    @Test
    void offModeOperatesNowhere() {
        Chaperone c = new Chaperone("c1", new Location(0, 0));
        c.setMode(ChaperoneMode.OFF);
        assertThat(c.operatesAt(new Location(0, 0))).isFalse();
    }

    @Test
    void areaModeOnlyInsidePolygon() {
        Chaperone c = new Chaperone("c1", new Location(0, 0));
        c.setArea(List.of(
                new Location(0, 0), new Location(0, 10),
                new Location(10, 10), new Location(10, 0)));

        assertThat(c.getMode()).isEqualTo(ChaperoneMode.AREA);
        assertThat(c.operatesAt(new Location(5, 5))).isTrue();
        assertThat(c.operatesAt(new Location(50, 50))).isFalse();
    }

    @Test
    void recordRescueIncrementsCounter() {
        Chaperone c = new Chaperone("c1", new Location(0, 0));
        c.recordRescue();
        c.recordRescue();
        assertThat(c.getRescues()).isEqualTo(2);
    }
}
