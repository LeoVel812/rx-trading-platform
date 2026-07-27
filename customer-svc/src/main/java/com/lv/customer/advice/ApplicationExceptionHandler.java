package com.lv.customer.advice;

import com.lv.customer.exceptions.CustomerNotFoundException;
import com.lv.customer.exceptions.InsufficientBalanceException;
import com.lv.customer.exceptions.InsufficientSharesException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.net.URI;
import java.util.function.Consumer;

@ControllerAdvice
public class ApplicationExceptionHandler {

    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleException(CustomerNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex, problemDetail -> {
            problemDetail.setType(URI.create("http://leovel.mx/problems/customer-not-found"));
            problemDetail.setTitle("Customer Not Found");
        });
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ProblemDetail handleException(InsufficientBalanceException ex) {
        return build(HttpStatus.BAD_REQUEST, ex, problemDetail -> {
            problemDetail.setType(URI.create("http://leovel.mx/problems/insufficient-balance"));
            problemDetail.setTitle("Insufficient Balance");
        });
    }

    @ExceptionHandler(InsufficientSharesException.class)
    public ProblemDetail handleException(InsufficientSharesException ex) {
        return build(HttpStatus.BAD_REQUEST, ex, problemDetail -> {
            problemDetail.setType(URI.create("http://leovel.mx/problems/insufficient-shares"));
            problemDetail.setTitle("Insufficient Shares");
        });
    }

    private ProblemDetail build(HttpStatus status, Exception ex, Consumer<ProblemDetail> consumer) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        consumer.accept(problemDetail);
        return problemDetail;
    }
}
