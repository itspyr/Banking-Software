package com.revature.bank.exception;

// Wraps SQLException / MongoException so services never see driver classes.
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}