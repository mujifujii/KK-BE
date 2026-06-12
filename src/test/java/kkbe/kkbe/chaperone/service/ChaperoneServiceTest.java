package kkbe.kkbe.chaperone.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import kkbe.kkbe.chaperone.Chaperone;
import kkbe.kkbe.chaperone.ChaperoneMode;
import kkbe.kkbe.shared.location.Location;

class ChaperoneServiceTest {

    @Test
    void setModeAndAreaWork() {
        ChaperoneService service = new ChaperoneService();
        service.add(new Chaperone("c1", new Location(0, 0)));

        service.setMode("c1", ChaperoneMode.OFF);
        assertThat(service.getAll().get(0).getMode()).isEqualTo(ChaperoneMode.OFF);

        service.setArea("c1", List.of(new Location(0, 0), new Location(0, 1), new Location(1, 1)));
        assertThat(service.getAll().get(0).getMode()).isEqualTo(ChaperoneMode.AREA);
    }

    @Test
    void updateSettingsForAll() {
        ChaperoneService service = new ChaperoneService();
        service.add(new Chaperone("c1", new Location(0, 0)));
        service.add(new Chaperone("c2", new Location(0, 0)));

        service.updateSettings(List.of(), false, null);

        assertThat(service.getAll()).allMatch(c -> !c.isIgnoreBlockers());
    }
}
