package api.empik.coupon.adapter.in.web;

import api.empik.coupon.application.port.in.command.CreateCouponUseCase;
import api.empik.coupon.application.port.in.command.CreateCouponUseCase.CouponView;
import api.empik.coupon.application.port.in.command.RedeemCouponUseCase;
import api.empik.coupon.application.port.in.command.RedeemCouponUseCase.RedemptionResult;
import api.empik.coupon.application.port.in.query.CouponSummary;
import api.empik.coupon.application.port.in.query.GetCouponUseCase;
import api.empik.coupon.domain.exception.CountryNotAllowedException;
import api.empik.coupon.domain.exception.CouponAlreadyExistsException;
import api.empik.coupon.domain.exception.CouponExhaustedException;
import api.empik.coupon.domain.exception.CouponNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CouponController.class)
@Import(ClientIpResolver.class)
class CouponControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean CreateCouponUseCase createCouponUseCase;
    @MockitoBean RedeemCouponUseCase redeemCouponUseCase;
    @MockitoBean GetCouponUseCase getCouponUseCase;

    @Test
    void createReturns201() throws Exception {
        when(createCouponUseCase.create(any())).thenReturn(
                new CouponView(1L, "wiosna", Instant.parse("2026-06-30T10:00:00Z"), 100, 0, "PL"));

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"WIOSNA","maxUses":100,"country":"PL"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.code").value("wiosna"))
                .andExpect(jsonPath("$.country").value("PL"));
    }

    @Test
    void createRejectsInvalidBody() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"","maxUses":0,"country":"POL"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("VALIDATION_ERROR"));
    }

    @Test
    void redeemReturns200() throws Exception {
        when(redeemCouponUseCase.redeem(any())).thenReturn(
                new RedemptionResult("wiosna", "u1", "PL", Instant.parse("2026-06-30T10:00:00Z"), 3));

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .header("X-Forwarded-For", "203.0.113.7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"WIOSNA","userId":"u1"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remainingUses").value(3));
    }

    @Test
    void redeemNotFoundMapsTo404Problem() throws Exception {
        when(redeemCouponUseCase.redeem(any())).thenThrow(new CouponNotFoundException("nope"));

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"nope","userId":"u1"}"""))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.reason").value("COUPON_NOT_FOUND"));
    }

    @Test
    void redeemExhaustedMapsTo409Problem() throws Exception {
        when(redeemCouponUseCase.redeem(any())).thenThrow(new CouponExhaustedException("wiosna"));

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"wiosna","userId":"u1"}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.reason").value("COUPON_EXHAUSTED"));
    }

    @Test
    void redeemCountryNotAllowedMapsTo403Problem() throws Exception {
        when(redeemCouponUseCase.redeem(any())).thenThrow(new CountryNotAllowedException("wiosna", "DE"));

        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"wiosna","userId":"u1"}"""))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.reason").value("COUNTRY_NOT_ALLOWED"));
    }

    @Test
    void createAlreadyExistsMapsTo409Problem() throws Exception {
        when(createCouponUseCase.create(any())).thenThrow(new CouponAlreadyExistsException("wiosna"));

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"WIOSNA","maxUses":100,"country":"PL"}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.reason").value("COUPON_ALREADY_EXISTS"));
    }

    @Test
    void getReturns200() throws Exception {
        when(getCouponUseCase.getByCode("WIOSNA")).thenReturn(
                new CouponSummary("wiosna", Instant.parse("2026-06-30T10:00:00Z"), 100, 40, 60, "PL"));

        mockMvc.perform(get("/api/v1/coupons/WIOSNA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("wiosna"))
                .andExpect(jsonPath("$.remainingUses").value(60));
    }

    @Test
    void getNotFoundMapsTo404Problem() throws Exception {
        when(getCouponUseCase.getByCode("ghost")).thenThrow(new CouponNotFoundException("ghost"));

        mockMvc.perform(get("/api/v1/coupons/ghost"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.reason").value("COUPON_NOT_FOUND"));
    }
}
