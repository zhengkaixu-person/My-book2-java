package com.zkxproject.my_book2.common;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler
{

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handle(
            ResponseStatusException exception
    ){
        int code = exception.getStatusCode().value();
        String message = exception.getReason();

        ApiResponse<Void> response =ApiResponse.fail(code,message);
        return ResponseEntity.status(code).body(response);
    }
}
