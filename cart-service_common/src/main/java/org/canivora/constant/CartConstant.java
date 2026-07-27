package org.canivora.constant;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class CartConstant {
    public static final String ERROR_OCCURRED = "Error occurred while ";
    public static final String PLACE_HOLDER = "%s";
    public static final String DTO_FIELD = PLACE_HOLDER + " is required. ";
    public static final String SUCCESS = "Success";
    public static final String CREATE_ERROR = ERROR_OCCURRED + "adding " + PLACE_HOLDER;
    public static final String UPDATE_ERROR = ERROR_OCCURRED + "updating " + PLACE_HOLDER;
    public static final String DELETE_ERROR = ERROR_OCCURRED + "removing " + PLACE_HOLDER;
    public static final String RECORD_DOES_NOT_EXIST = "Record does not exist";
    public static final String RECORD_ALREADY_EXISTS = "Record already exists";
    public static final String DUPLICATE_RECORDS_IN_REQUEST = "Duplicate records in request";
    public static final String NO_RECORDS_FOUND = "No records found";
    public static final String INVALID_REFERENCE = "Invalid reference Id for " + PLACE_HOLDER;
    public static final String INVALID_PRODUCT_COUNT = "Product quantity unavailable.";
    public static final String INVALID_REQUEST = "Invalid request";
    public static final String INVALID_JSON = "Unable to Parse JSON please provide a valid JSON";
    public static final String GENERAL_ERROR = "Something went wrong. Please try again.";
    public static final String UNIQUE_CONSTRAINT = PLACE_HOLDER + " must be unique";
    public static final String CREATE_ERROR_CODE = "ERR_AR_MS_01";
    public static final String UPDATE_ERROR_CODE = "ERR_AR_MS_02";
    public static final String DELETE_ERROR_CODE = "ERR_AR_MS_03";
    public static final String RECORD_DOES_NOT_EXIST_CODE = "ERR_AR_MS_04";
    public static final String RECORD_ALREADY_EXISTS_CODE = "ERR_AR_MS_05";
    public static final String NO_RECORDS_FOUND_CODE = "ERR_AR_MS_06";
    public static final String INVALID_REQUEST_CODE = "ERR_AR_MS_07";
    public static final String GENERAL_ERROR_CODE = "ERR_AR_MS_08";
    public static final String INVALID_JSON_CODE = "ERR_AR_MS_09";
    public static final String DUPLICATE_RECORDS_IN_REQUEST_CODE = "ERR_AR_MS_10";
    public static final String FOP_SUPPLIER_CODE = "ERR_AR_MS_11";
    public static final String EXCEED_UPLOAD_CODE = "ERR_AR_MS_12";
    public static final String INVALID_BILLING_ADDRESS = "ERR_AR_MS_13";
    public static final String INVALID_PRODUCT_QTY = "ERR_AR_MS_15";
    public static final String INVALID_PRODUCT_TYPE = "ERR_AR_MS_16";
    public static final String SUCCESS_CODE = "200";
    public static final String SUCCESS_CODE_DESC = "OK";
    public static final String NAME = "name";
    public static final String CODE = "code";
    public static final String ADDED_CART_SUCCESS_MSG = "Item added to cart.";
    public static final String ADDED_CART_FAILED_MSG ="Failed to add product to cart. Please try again later";
    public static final String  UPDATED_CART_SUCCESS_MSG= "Cart updated successfully";
    public static final String  UPDATED_CART_FAILED_MSG= "Cart update failed";
    public static final String  DELETED_CART_SUCCESS_MSG= "Cart deleted successfully";
    public static final String  DELETED_CART_ITEM_SUCCESS_MSG= "Cart item deleted successfully";
    public static final String FAILED_CODE = "404";
    public static final String PRODUCT_TYPE = "Please select a product variant.";
    public static final String DELIVEREY_NOT_AVAILABLE = "Delivery is not available in this city.";
    public static final String FEDEX_DELIVEREY_NOT_AVAILABLE = "FedEx delivery is currently unavailable for this region." +
            " Please choose an alternative shipping method.";
    public static final String CREATED_AT = "createdAt";
    public static final Integer DEFAULT_PAGE_SIZE = 50;
    public static final Integer DEFAULT_PAGE = 0;
    
    public static final String SUCCESS_CART_DELETE = "Cart deleted successfylly!!";
    public static final String SUCCESS_COUPON_DELETE = "Coupon deleted successfylly!!";
	public static final String COUPON_NOT_FOUND = "Coupon not found";
	public static final String COUPON_ALREADY_USED = "Coupon already used!!";
	public static final String COUPON_EXPIRED = "Coupon expired";
	public static final String COUPON_LIMIT_REACHED = "Coupon Limit Reached";
	public static final String COUPON_MAX_QTY_EXCEEDED = "Coupon max quantity excedded";
	public static final String COUPON_MIN_QTY_REQUIRED = "Coupon min quantity required";
}
