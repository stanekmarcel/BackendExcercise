package api.empik.coupon.adapter.out.geoip;

import api.empik.coupon.application.port.out.GeoIpResolutionException;
import api.empik.coupon.domain.model.CountryCode;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.web.client.RestClient;

import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.*;

class IpApiGeoIpAdapterTest {

    private WireMockServer wireMock;
    private IpApiGeoIpAdapter adapter;

    @BeforeEach
    void setUp() {
        wireMock = new WireMockServer(options().dynamicPort());
        wireMock.start();
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(1))
                .withReadTimeout(Duration.ofSeconds(1));
        RestClient client = RestClient.builder()
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings))
                .baseUrl(wireMock.baseUrl())
                .build();
        adapter = new IpApiGeoIpAdapter(client);
    }

    @AfterEach
    void tearDown() {
        wireMock.stop();
    }

    @Test
    void resolvesCountryFromSuccessfulResponse() {
        wireMock.stubFor(get(urlPathEqualTo("/json/8.8.8.8"))
                .withQueryParam("fields", equalTo("status,countryCode"))
                .willReturn(okJson("{\"status\":\"success\",\"countryCode\":\"US\"}")));

        assertThat(adapter.resolveCountry("8.8.8.8")).isEqualTo(CountryCode.of("US"));
    }

    @Test
    void throwsOnFailStatus() {
        wireMock.stubFor(get(urlPathEqualTo("/json/0.0.0.0"))
                .withQueryParam("fields", equalTo("status,countryCode"))
                .willReturn(okJson("{\"status\":\"fail\"}")));

        assertThatThrownBy(() -> adapter.resolveCountry("0.0.0.0"))
                .isInstanceOf(GeoIpResolutionException.class);
    }

    @Test
    void throwsOnServerError() {
        wireMock.stubFor(get(urlPathEqualTo("/json/1.1.1.1"))
                .withQueryParam("fields", equalTo("status,countryCode"))
                .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> adapter.resolveCountry("1.1.1.1"))
                .isInstanceOf(GeoIpResolutionException.class);
    }

    @Test
    void throwsOnMalformedCountryCode() {
        wireMock.stubFor(get(urlPathEqualTo("/json/2.2.2.2"))
                .withQueryParam("fields", equalTo("status,countryCode"))
                .willReturn(okJson("{\"status\":\"success\",\"countryCode\":\"ZZZ\"}")));

        assertThatThrownBy(() -> adapter.resolveCountry("2.2.2.2"))
                .isInstanceOf(GeoIpResolutionException.class);
    }
}
