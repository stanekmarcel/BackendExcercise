package api.empik.coupon.domain.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class CountryCodeTest {
    @Test
    void normalizesToUpperCase() {
        assertThat(CountryCode.of("pl").value()).isEqualTo("PL");
    }

    @Test
    void rejectsNonTwoLetter() {
        assertThatThrownBy(() -> CountryCode.of("POL")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CountryCode.of("1")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CountryCode.of(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void equalByValue() {
        assertThat(CountryCode.of("PL")).isEqualTo(CountryCode.of("pl"));
    }
}
