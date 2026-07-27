package org.canivora.enums;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.canivora.constant.CartConstant;
@Getter
@RequiredArgsConstructor
public enum Error {
    ERROR_CREATE(CartConstant.CREATE_ERROR_CODE, CartConstant.CREATE_ERROR),
    ERROR_UPDATE(CartConstant.UPDATE_ERROR_CODE, CartConstant.UPDATE_ERROR),
    ERROR_DELETE(CartConstant.DELETE_ERROR_CODE, CartConstant.DELETE_ERROR),
    ERROR_NOT_EXIST(CartConstant.RECORD_DOES_NOT_EXIST_CODE, CartConstant.RECORD_DOES_NOT_EXIST),
    ERROR_EXIST(CartConstant.RECORD_ALREADY_EXISTS_CODE, CartConstant.RECORD_ALREADY_EXISTS),
    ERROR_DUPLICATE_REQUEST(CartConstant.DUPLICATE_RECORDS_IN_REQUEST_CODE, CartConstant.DUPLICATE_RECORDS_IN_REQUEST),
    ERROR_NO_RECORD(CartConstant.NO_RECORDS_FOUND_CODE, CartConstant.NO_RECORDS_FOUND),
    ERROR_INVALID_REQ(CartConstant.INVALID_REQUEST_CODE, CartConstant.INVALID_REQUEST),
    ERROR_INVALID_JSON(CartConstant.INVALID_JSON_CODE, CartConstant.INVALID_JSON),
    ERROR_GENERAL_MSG(CartConstant.GENERAL_ERROR_CODE, CartConstant.GENERAL_ERROR),
    ERROR_CREATE_ADDRESS(CartConstant.INVALID_BILLING_ADDRESS, CartConstant.CREATE_ERROR),
    ERROR_EXCEED_UPLOAD(CartConstant.EXCEED_UPLOAD_CODE, CartConstant.INVALID_REFERENCE),
    ERROR_INVALID_TYPE(CartConstant.INVALID_PRODUCT_TYPE, CartConstant.PRODUCT_TYPE),
    ERROR_INVALID_PRODUCT_QTY(CartConstant.INVALID_PRODUCT_QTY, CartConstant.INVALID_PRODUCT_COUNT),
	ERROR_DELIVEREY_NOT_AVAILABLE(CartConstant.DELIVEREY_NOT_AVAILABLE, CartConstant.DELIVEREY_NOT_AVAILABLE),
	COUPON_NOT_FOUND(CartConstant.COUPON_NOT_FOUND, CartConstant.COUPON_NOT_FOUND);
    private final String code;
    private final String description;
    @Override
    public String toString() {
        return code + ": " + description;
    }

}