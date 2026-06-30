package api.empik.coupon.application.port.out;

import api.empik.coupon.domain.model.CountryCode;

public interface GeoIpProvider {

    /** Resolves the country for the given IP address. */
    CountryCode resolveCountry(String ipAddress);
}
