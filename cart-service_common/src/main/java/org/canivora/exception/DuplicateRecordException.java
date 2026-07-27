package org.canivora.exception;


import lombok.Getter;
import org.canivora.constant.CartConstant;
import org.canivora.enums.Error;

@Getter
public class DuplicateRecordException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final String code;

	public DuplicateRecordException() {
		super(Error.ERROR_EXIST.getDescription());
		this.code = Error.ERROR_EXIST.getCode();
	}

	public DuplicateRecordException(String violatedColumn) {
		super(Error.ERROR_EXIST.getDescription()+ ", " + String.format(CartConstant.UNIQUE_CONSTRAINT, violatedColumn));
		this.code = Error.ERROR_EXIST.getCode();
	}

}