package com.ormplatform.exception;

public class DuplicateQuizException extends RuntimeException {

    public DuplicateQuizException(String message) {
        super(message);
    }
}