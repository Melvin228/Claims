package com.melvin.claims.claim.controller;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ClaimController.class)
public class ClaimExceptionHandler {
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail staleClaim() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "This claim changed. Refresh and try again.");
    }
}
