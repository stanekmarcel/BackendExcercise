package api.empik.coupon.adapter.in.web;

import api.empik.coupon.adapter.in.web.dto.*;
import api.empik.coupon.application.port.in.command.CreateCouponUseCase;
import api.empik.coupon.application.port.in.command.CreateCouponUseCase.CouponView;
import api.empik.coupon.application.port.in.command.RedeemCouponUseCase;
import api.empik.coupon.application.port.in.command.RedeemCouponUseCase.RedemptionResult;
import api.empik.coupon.application.port.in.query.GetCouponUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/coupons")
public class CouponController {

    private final CreateCouponUseCase createCouponUseCase;
    private final RedeemCouponUseCase redeemCouponUseCase;
    private final ClientIpResolver clientIpResolver;
    private final GetCouponUseCase getCouponUseCase;

    public CouponController(CreateCouponUseCase createCouponUseCase,
                            RedeemCouponUseCase redeemCouponUseCase,
                            ClientIpResolver clientIpResolver,
                            GetCouponUseCase getCouponUseCase) {
        this.createCouponUseCase = createCouponUseCase;
        this.redeemCouponUseCase = redeemCouponUseCase;
        this.clientIpResolver = clientIpResolver;
        this.getCouponUseCase = getCouponUseCase;
    }

    @PostMapping
    ResponseEntity<CouponResponse> create(@Valid @RequestBody CreateCouponRequest request,
                                          UriComponentsBuilder uriBuilder) {
        CouponView view = createCouponUseCase.create(
                new CreateCouponUseCase.CreateCouponCommand(request.code(), request.maxUses(), request.country()));
        URI location = uriBuilder.path("/api/v1/coupons/{id}").buildAndExpand(view.id()).toUri();
        return ResponseEntity.created(location).body(CouponResponse.from(view));
    }

    @PostMapping("/redeem")
    RedemptionResponse redeem(@Valid @RequestBody RedeemCouponRequest request, HttpServletRequest httpRequest) {
        String ip = clientIpResolver.resolve(httpRequest);
        RedemptionResult result = redeemCouponUseCase.redeem(
                new RedeemCouponUseCase.RedeemCouponCommand(request.code(), request.userId(), ip));
        return RedemptionResponse.from(result);
    }

    @GetMapping("/{code}")
    CouponSummaryResponse get(@PathVariable String code) {
        return CouponSummaryResponse.from(getCouponUseCase.getByCode(code));
    }
}
