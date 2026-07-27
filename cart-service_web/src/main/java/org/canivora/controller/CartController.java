package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.dto.AddCartDto;
import org.canivora.dto.AddressDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.CustomGlobalException;
import org.canivora.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Success response",
                content = {@Content(mediaType = "application/json",
                        schema = @Schema(implementation = AddCartDto.class))})})
@Slf4j
@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/carts")
@RestController
@RequiredArgsConstructor
public class CartController {
 private final CartService cartService;

    @Operation(summary = "Add new cart", description = "Add new cart")
    @PostMapping
    public ResponseEntity<Object> addProduct(@RequestBody AddCartDto cartDto) {
    	RequestWrapperDTO<AddCartDto, AddCartDto> response = null;
    	try {
    		response = cartService.addCart(cartDto);
    		return new ResponseEntity<>(response, HttpStatus.OK);
    	}
    	catch(Exception e)
    	{
    		e.printStackTrace();
    		CustomGlobalException exception = new CustomGlobalException(e.getMessage(), e.getMessage());
    		return new ResponseEntity<>(exception, HttpStatus.CONFLICT);
    	}
        
    }

    @GetMapping(value = "/{userId}/{currencyCode}/{locale}")
    @Operation(summary = "Checking  Cart By categoryId", description = "Checking cart By userId")
    public ResponseEntity<RequestWrapperDTO<String, AddCartDto>> findCarts(@PathVariable("userId") String userId,
                                                                           @PathVariable("currencyCode") String currencyCode,
                                                                           @PathVariable("locale") String locale) {
        return new ResponseEntity<>(cartService.getCartsByUserIdAndCurrency(userId, currencyCode, locale), HttpStatus.OK);
    }

    @GetMapping(value = "/getCartByCartId/{cartId}/{currencyCode}")
    @Operation(summary = "Checking  Cart By categoryId", description = "Checking cart By userId")
    public ResponseEntity<RequestWrapperDTO<String, AddCartDto>> getCartByCartId(@PathVariable("cartId") String cartId,
                                                                                 @PathVariable("currencyCode") String currencyCode) {
        return new ResponseEntity<>(cartService.getCartByCartId(cartId, currencyCode), HttpStatus.OK);
    }

    @GetMapping(value = "/getCartByCartIdAndCityId/{cartId}/{cityId}/{currencyCode}/{coreConfigId}")
    @Operation(summary = "Checking  Cart By categoryId", description = "Checking cart By userId")
    public ResponseEntity<RequestWrapperDTO<String, AddCartDto>> getCartByCartIdAndCityId(@PathVariable("cartId") String cartId,
                                                                                  @PathVariable("cityId") String cityId,
                                                                                  @PathVariable("currencyCode") String currencyCode,
                                                                                  @PathVariable("coreConfigId") String coreConfigId) {
        return new ResponseEntity<>(cartService.getCartByCartIdAndCityId(cartId, cityId, currencyCode, coreConfigId), HttpStatus.OK);
    }

    @DeleteMapping("/{cartId}")
    @Operation(summary = "Delete Cart By Id", description = "Delete Cart By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCartById(@PathVariable("cartId") String cartId) {
        return new ResponseEntity<>(cartService.deleteCartById(cartId), HttpStatus.OK);
    }

    @DeleteMapping("/deleteCartByCartIdAndProductId/{cartId}/{productId}")
    @Operation(summary = "Delete Cart By Id", description = "Delete Cart By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCartByCartIdAndProductId(@PathVariable("cartId") String cartId,
                                                                                           @PathVariable("productId") String productId) {
        return new ResponseEntity<>(cartService.deleteCartByCartIdAndProductId(cartId, productId), HttpStatus.OK);
    }

    @Operation(summary = "update existing cart", description = "update existing cart")
    @PutMapping
    public ResponseEntity<Object> updateCart(@RequestBody AddCartDto cartDto) {
    	RequestWrapperDTO<AddCartDto, AddCartDto> response = null;
    	try {
    		response = cartService.updateCart(cartDto);
    		return new ResponseEntity<>(response, HttpStatus.OK);
    	}
    	catch(Exception e)
    	{
     		CustomGlobalException exception = new CustomGlobalException(e.getMessage(), e.getMessage());
    		return new ResponseEntity<>(exception, HttpStatus.CONFLICT);
    	}
    }

    @Operation(summary = "update existing cart", description = "update existing cart")
    @PostMapping("/fedexShipmentAmount")
    public ResponseEntity<RequestWrapperDTO<AddressDto, AddCartDto>> fedexShipmentAmount(@RequestBody AddressDto addressDto) {
        return new ResponseEntity<>(cartService.fedexShipmentAmount(addressDto), HttpStatus.OK);
    }
    
    @GetMapping(value = "validateProductQuantity/{productId}/{productQty}/{quantity}")
    @Operation(summary = "Checking  Cart By categoryId", description = "Checking cart By userId")
    public ResponseEntity<RequestWrapperDTO<String, String>> validateProductQuantity(@PathVariable("productId") String productId,
                                                                           @PathVariable("productQty") int productQty,
                                                                           @PathVariable("quantity") int quantity) {
        return new ResponseEntity<>(cartService.validateProductQuantity(productId, productQty, quantity), HttpStatus.OK);
    }
    
}