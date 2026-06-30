package api.empik.coupon;

import api.empik.coupon.adapter.in.web.dto.CouponResponse;
import api.empik.coupon.domain.model.CountryCode;
import api.empik.coupon.support.PostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

// Overrides the base's default (MOCK) web environment so a real servlet container + TestRestTemplate are available.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CouponApiIntegrationTest extends PostgresIntegrationTest {

    @Autowired TestRestTemplate rest;

    @BeforeEach
    void stubGeoIp() {
        when(geoIpProvider.resolveCountry(anyString())).thenReturn(CountryCode.of("PL"));
    }

    @Test
    void createThenRedeemHappyPath() {
        HttpHeaders json = new HttpHeaders();
        json.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<CouponResponse> created = rest.postForEntity(
                "/api/v1/coupons",
                new HttpEntity<>("{\"code\":\"E2E\",\"maxUses\":2,\"country\":\"PL\"}", json),
                CouponResponse.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody().code()).isEqualTo("e2e");

        ResponseEntity<String> redeem = rest.postForEntity(
                "/api/v1/coupons/redeem",
                new HttpEntity<>("{\"code\":\"E2E\",\"userId\":\"u1\"}", json),
                String.class);
        assertThat(redeem.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(redeem.getBody()).contains("\"remainingUses\":1");
    }

    @Test
    void createThenQueryByMixedCasePath() {
        HttpHeaders json = new HttpHeaders();
        json.setContentType(MediaType.APPLICATION_JSON);

        rest.postForEntity(
                "/api/v1/coupons",
                new HttpEntity<>("{\"code\":\"Verano\",\"maxUses\":5,\"country\":\"PL\"}", json),
                CouponResponse.class);

        // Query with a different casing than was created — proves controller->service normalization end to end.
        ResponseEntity<String> summary = rest.getForEntity("/api/v1/coupons/VERANO", String.class);
        assertThat(summary.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(summary.getBody()).contains("\"code\":\"verano\"");
        assertThat(summary.getBody()).contains("\"remainingUses\":5");
    }

    @Test
    void redeemUnknownCouponReturns404Problem() {
        HttpHeaders json = new HttpHeaders();
        json.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> resp = rest.postForEntity(
                "/api/v1/coupons/redeem",
                new HttpEntity<>("{\"code\":\"GHOST\",\"userId\":\"u1\"}", json),
                String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(resp.getBody()).contains("\"reason\":\"COUPON_NOT_FOUND\"");
    }
}
