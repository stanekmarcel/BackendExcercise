package api.empik.coupon.adapter.out.geoip;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.Duration;

@ConfigurationProperties(prefix = "coupon.geoip")
public record GeoIpProperties(String baseUrl, Duration connectTimeout, Duration readTimeout) {
}
