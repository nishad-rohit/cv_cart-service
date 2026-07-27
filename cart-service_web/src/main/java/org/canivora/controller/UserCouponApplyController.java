package org.canivora.controller;

import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.UserCouponDto;
import org.canivora.service.UserCouponService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;

@ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Success response",
                content = {@Content(mediaType = "application/json",
                        schema = @Schema(implementation = UserCouponDto.class))})})
@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RestController
@RequestMapping(value = "/api/v1/user-coupon-usage")
@RequiredArgsConstructor
public class UserCouponApplyController {

	private final UserCouponService userCouponService;
	
	@PostMapping
    @Operation(summary = "Add user coupon", description = "Add user coupon")
    public ResponseEntity<RequestWrapperDTO<UserCouponDto, UserCouponDto>> addUserCoupon(@RequestBody UserCouponDto userCouponDto) {
        return new ResponseEntity<>(userCouponService.addUserCoupon(userCouponDto), HttpStatus.OK);
    }
}
