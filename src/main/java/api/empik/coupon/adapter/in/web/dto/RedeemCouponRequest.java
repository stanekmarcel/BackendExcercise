package api.empik.coupon.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RedeemCouponRequest(
        @NotBlank String code,
        @NotBlank String userId) {
}
