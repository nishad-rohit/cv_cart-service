package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.AddCartDto;
import org.canivora.dto.CartRuleDto;
import org.canivora.dto.CouponCodeDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.service.CartRuleService;

import java.time.LocalDateTime;
import java.util.List;
@ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Success response",
                content = {@Content(mediaType = "application/json",
                        schema = @Schema(implementation = CartRuleDto.class))})})
@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RestController
@RequestMapping(value = "/api/v1/cart-rule")
@RequiredArgsConstructor
public class CartRuleController {
    private final CartRuleService cartRuleService;


    @PostMapping
    @Operation(summary = "Add cart Rule", description = "Add cart Rule")
    public ResponseEntity<RequestWrapperDTO<CartRuleDto, CartRuleDto>> addCartRule(@RequestBody CartRuleDto cartRuleDto) {
        return new ResponseEntity<>(cartRuleService.addCartRule(cartRuleDto), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get All cart Rule", description = "Get All cart Rule")
    public ResponseEntity<RequestWrapperDTO<Object, List<CartRuleDto>>> getAllCartRule(@RequestParam Integer page,
            @RequestParam Integer size) {
        return new ResponseEntity<>(cartRuleService.getAllCartRule(page, size), HttpStatus.OK);
    }

    @GetMapping("/{cartRuleId}")
    @Operation(summary = "Get cart Rule by id", description = "Get cart Rule by id")
    public ResponseEntity<RequestWrapperDTO<Object, CartRuleDto> > getCartRuleById(@PathVariable("cartRuleId") String cartRuleId) {
        return new ResponseEntity<>(cartRuleService.getCartRuleById(cartRuleId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update cart Rule", description = "update cart Rule")
    public ResponseEntity<RequestWrapperDTO<Object, CartRuleDto>> updateCartRule(@RequestBody CartRuleDto cartRuleDto) {
        return new ResponseEntity<>(cartRuleService.updateCartRule(cartRuleDto), HttpStatus.OK);
    }

    @DeleteMapping("/{cartRuleId}")
    @Operation(summary = "Delete cart Rule By Id", description = "Delete cart Rule By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCartRuleById(@PathVariable("cartRuleId") String cartRuleId) {
        return new ResponseEntity<>(cartRuleService.deleteCartRuleById(cartRuleId), HttpStatus.OK);
    }
    
    @PostMapping("/autoGenerateCoupons")
    @Operation(summary = "Autogenerate coupon", description = "Autogenerate coupon")
    public ResponseEntity<RequestWrapperDTO<CartRuleDto, CartRuleDto>> autoGenerateCoupon(@RequestBody CartRuleDto cartRuleDto) {
        return new ResponseEntity<>(cartRuleService.autoGenerateCoupon(cartRuleDto), HttpStatus.OK);
    }
    
    @DeleteMapping("/deleteCoupon")
    @Operation(summary = "Delete coupons Rule By Id", description = "Delete coupons Rule By Id")
    public ResponseEntity<RequestWrapperDTO<CartRuleDto, Object>> deleteCouponById(@RequestBody CartRuleDto cartRuleDto) {
        return new ResponseEntity<>(cartRuleService.deleteCouponById(cartRuleDto), HttpStatus.OK);
    }
    
    @PostMapping("/getAllCartRuleBetweenCurrentDate")
    @Operation(summary = "Get All cart Rule", description = "Get All cart Rule")
    public ResponseEntity<RequestWrapperDTO<Object, List<CartRuleDto>>> 
    getAllCartRuleBetweenCurrentDate(@RequestBody LocalDateTime currentDate) {
        return new ResponseEntity<>(cartRuleService.getAllCartRuleBetweenCurrentDate(currentDate), HttpStatus.OK);
    }
    
    @GetMapping("getCouponById/{couponCode}")
    @Operation(summary = "Get coupon  by id", description = "Get coupon  by id")
    public ResponseEntity<RequestWrapperDTO<String, CouponCodeDto> > getCouponById(@PathVariable("couponCode") String couponCode) {
        return new ResponseEntity<>(cartRuleService.getCouponById(couponCode), HttpStatus.OK);
    }
    
    @GetMapping("getDiscountedPriceByCoupon/{couponCode}/{currencyCode}/{locale}")
    @Operation(summary = "Get coupon  by id", description = "Get coupon  by id")
    public ResponseEntity<RequestWrapperDTO<String, AddCartDto> > getDiscountedPriceByCoupon(@PathVariable("couponCode") String couponCode,
    		@RequestHeader("Authorization") String token,
            @PathVariable("currencyCode") String currencyCode,
            @PathVariable("locale") String locale) {
        return new ResponseEntity<>(cartRuleService.getDiscountedPriceByCoupon(couponCode, token, currencyCode, locale), HttpStatus.OK);
    }
}
