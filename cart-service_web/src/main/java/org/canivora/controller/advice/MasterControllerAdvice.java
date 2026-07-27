package org.canivora.controller.advice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.canivora.constant.CartConstant;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.StatusResponse;
import org.canivora.enums.Error;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestControllerAdvice
public class MasterControllerAdvice extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(MasterControllerAdvice.class);

    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<RequestWrapperDTO> handleUserRecordNotFoundException(RecordNotFoundException ex) {
        RequestWrapperDTO reqWDTO = new RequestWrapperDTO();
List<StatusResponse> errors = Stream.of(new StatusResponse(CartConstant.FAILED_CODE, Error.ERROR_NOT_EXIST.getDescription()))
                .collect(Collectors.toList());
        reqWDTO.setErrors(errors);

        //   StatusResponse errors = new StatusResponse(ex.getCode(), ex.getMessage());
        reqWDTO.setErrors(Collections.singletonList(errors));
        reqWDTO.setTimeStamp(LocalDateTime.now());
        reqWDTO.setStatus(Stream.of(new StatusResponse(CartConstant.FAILED_CODE, Error.ERROR_NOT_EXIST.getDescription()))
                .collect(Collectors.toList()));
        if (LOG.isErrorEnabled()) {
            LOG.error(ex.getCode(), ex.getMessage(), ex.getStackTrace());
        }

        return new ResponseEntity<>(reqWDTO, HttpStatus.OK);
    }
    @ExceptionHandler(DuplicateRecordException.class)
    public ResponseEntity<RequestWrapperDTO> handleDuplicateRecordException(DuplicateRecordException ex) {
        RequestWrapperDTO reqWDTO = new RequestWrapperDTO();
        List<StatusResponse> errors = Stream.of(new StatusResponse(CartConstant.FAILED_CODE, Error.ERROR_DUPLICATE_REQUEST.getDescription()))
                .collect(Collectors.toList());
        reqWDTO.setErrors(errors);
        reqWDTO.setTimeStamp(LocalDateTime.now());
        reqWDTO.setStatus(Stream.of(new StatusResponse(CartConstant.FAILED_CODE, Error.ERROR_DUPLICATE_REQUEST.getDescription()))
                .collect(Collectors.toList()));

        if (LOG.isErrorEnabled()) {
            LOG.error(ex.getCode(), ex.getMessage(), ex.getStackTrace());
        }

        return new ResponseEntity<>(reqWDTO, HttpStatus.OK);
    }

    @ExceptionHandler(SQLException.class)
    public ResponseEntity<RequestWrapperDTO> handleSQLException(SQLException ex) {
        RequestWrapperDTO reqWDTO = new RequestWrapperDTO();
        List<StatusResponse> errors = Stream
                .of(new StatusResponse(Error.ERROR_GENERAL_MSG.getCode(), Error.ERROR_GENERAL_MSG.getDescription()))
                .collect(Collectors.toList());
        reqWDTO.setErrors(errors);
        reqWDTO.setStatus(Stream.of(new StatusResponse(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())).collect(Collectors.toList()));
        reqWDTO.setTimeStamp(LocalDateTime.now());

        if (LOG.isErrorEnabled()) {
            LOG.error(ex.getMessage(), ex.getCause());
        }

        return new ResponseEntity<>(reqWDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(CustomGlobalException.class)
    public ResponseEntity<RequestWrapperDTO> handleSQLException(CustomGlobalException ex) {
        RequestWrapperDTO reqWDTO = new RequestWrapperDTO();
 List<StatusResponse> errors = Stream
                .of(new StatusResponse(Error.ERROR_GENERAL_MSG.getCode(), Error.ERROR_GENERAL_MSG.getDescription()))
                .collect(Collectors.toList());
        reqWDTO.setErrors(errors);

    //    StatusResponse errors = new StatusResponse(ex.getCode(), ex.getMessage());
        reqWDTO.setErrors(Collections.singletonList(errors));
        reqWDTO.setStatus(Stream.of(new StatusResponse(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())).collect(Collectors.toList()));
        reqWDTO.setTimeStamp(LocalDateTime.now());

        if (LOG.isErrorEnabled()) {
            LOG.error(ex.getMessage(), ex.getCause());
        }
        return new ResponseEntity<>(reqWDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @Override
    public ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers,
                                                               HttpStatus status, WebRequest request) {
        RequestWrapperDTO reqWDTO = new RequestWrapperDTO();
        List<StatusResponse> errors = Stream
                .of(new StatusResponse(Error.ERROR_GENERAL_MSG.getCode(), Error.ERROR_GENERAL_MSG.getDescription()))
                .collect(Collectors.toList());
        reqWDTO.setErrors(errors);
        reqWDTO.setStatus(Stream.of(new StatusResponse(CartConstant.SUCCESS_CODE, CartConstant.SUCCESS_CODE_DESC))
                .collect(Collectors.toList()));
        reqWDTO.setTimeStamp(LocalDateTime.now());

        if (LOG.isErrorEnabled()) {
            LOG.error(ex.getMessage(), ex.getCause());
        }

        return new ResponseEntity<>(reqWDTO, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
                                                                  HttpHeaders headers, HttpStatus status, WebRequest request) {
        RequestWrapperDTO reqWDTO = new RequestWrapperDTO();
        List<StatusResponse> errors = Stream
                .of(new StatusResponse(Error.ERROR_GENERAL_MSG.getCode(), Error.ERROR_GENERAL_MSG.getDescription()))
                .collect(Collectors.toList());
        reqWDTO.setErrors(errors);
        reqWDTO.setStatus(Stream.of(new StatusResponse(CartConstant.SUCCESS_CODE, CartConstant.SUCCESS_CODE_DESC))
                .collect(Collectors.toList()));
        reqWDTO.setTimeStamp(LocalDateTime.now());

        if (LOG.isErrorEnabled()) {
            LOG.error(ex.getMessage(), ex.getCause());
        }

        return new ResponseEntity<>(reqWDTO, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                      HttpHeaders headers, HttpStatus status, WebRequest request) {
        RequestWrapperDTO reqWDTO = new RequestWrapperDTO();
        List<StatusResponse> errors = Stream
                .of(new StatusResponse(Error.ERROR_GENERAL_MSG.getCode(), Error.ERROR_GENERAL_MSG.getDescription()))
                .collect(Collectors.toList());
        reqWDTO.setErrors(errors);
        reqWDTO.setStatus(Stream.of(new StatusResponse(CartConstant.SUCCESS_CODE, CartConstant.SUCCESS_CODE_DESC))
                .collect(Collectors.toList()));
        reqWDTO.setTimeStamp(LocalDateTime.now());

        if (LOG.isErrorEnabled()) {
            LOG.error(ex.getMessage(), ex.getCause());
        }

        return new ResponseEntity<>(reqWDTO, new HttpHeaders(), HttpStatus.OK);
    }
}
