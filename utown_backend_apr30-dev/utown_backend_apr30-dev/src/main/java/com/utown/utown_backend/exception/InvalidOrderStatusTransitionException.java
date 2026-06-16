package com.utown.utown_backend.exception;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(String oldStatus, String newStatus) {
        super("Invalid order status transition from "
                + oldStatus + " to " + newStatus);
    }
}