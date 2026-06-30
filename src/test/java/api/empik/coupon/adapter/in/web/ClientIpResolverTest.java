package api.empik.coupon.adapter.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.assertj.core.api.Assertions.assertThat;

class ClientIpResolverTest {

    private final ClientIpResolver resolver = new ClientIpResolver();

    @Test
    void prefersFirstXForwardedForHop() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("X-Forwarded-For", "203.0.113.7, 70.41.3.18, 150.172.238.178");
        req.setRemoteAddr("10.0.0.1");
        assertThat(resolver.resolve(req)).isEqualTo("203.0.113.7");
    }

    @Test
    void fallsBackToRemoteAddr() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("198.51.100.23");
        assertThat(resolver.resolve(req)).isEqualTo("198.51.100.23");
    }
}
