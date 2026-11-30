package com.ormplatform.exception;

public class DuplicateCourseReviewException extends RuntimeException {

    public DuplicateCourseReviewException(String message) {
        super(message);
    }
}