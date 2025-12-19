package com.bank.exception;

import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class AccountNotFoundException extends RuntimeException{

    private String resourceName;
    private String fieldName;
    private String fieldValue;

    public AccountNotFoundException(String resoureceName, String fieldName,String fieldValue){
        super(String.format("%s not found with %s:'%s'",resoureceName,fieldName,fieldValue));
        this.resourceName = resoureceName;
        this.fieldName=fieldName;
        this.fieldValue=fieldValue;
    }
}
