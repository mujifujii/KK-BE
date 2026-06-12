package kkbe.kkbe.chaperone;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HelpLogTest {

    @Test
    void recordsNewestFirstAndLimitsCount() {
        HelpLog log = new HelpLog();
        log.record("c1", "w1", 1000);
        log.record("c2", "w2", 2000);

        assertThat(log.recent(10)).hasSize(2);
        assertThat(log.recent(10).get(0).chaperoneId()).isEqualTo("c2"); // neueste zuerst
        assertThat(log.recent(1)).hasSize(1);
    }
}
