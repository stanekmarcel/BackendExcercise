package api.empik.coupon.adapter.out.geoip;

import api.empik.coupon.application.port.out.GeoIpProvider;
import api.empik.coupon.application.port.out.GeoIpResolutionException;
import api.empik.coupon.domain.model.CountryCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class IpApiGeoIpAdapter implements GeoIpProvider {

    private final RestClient geoIpRestClient;

    public IpApiGeoIpAdapter(RestClient geoIpRestClient) {
        this.geoIpRestClient = geoIpRestClient;
    }

    public record IpApiResponse(String status, String countryCode) { }

    @Override
    public CountryCode resolveCountry(String ipAddress) {
        IpApiResponse response;
        try {
            response = geoIpRestClient.get()
                    .uri("/json/{ip}?fields=status,countryCode", ipAddress)
                    .retrieve()
                    .body(IpApiResponse.class);
        } catch (RuntimeException ex) {
            throw new GeoIpResolutionException("GeoIP lookup failed for " + ipAddress, ex);
        }
        if (response == null || !"success".equals(response.status()) || response.countryCode() == null) {
            throw new GeoIpResolutionException("Could not resolve country for " + ipAddress);
        }
        try {
            return CountryCode.of(response.countryCode());
        } catch (IllegalArgumentException ex) {
            throw new GeoIpResolutionException("Malformed country code in GeoIP response for " + ipAddress, ex);
        }
    }
}
