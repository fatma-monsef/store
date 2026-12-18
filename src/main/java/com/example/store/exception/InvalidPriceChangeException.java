package com.example.store.exception;

public class InvalidPriceChangeException extends RuntimeException {

    public InvalidPriceChangeException(int currentPrice, int newPrice) {
        super("price cannot change by more than half of the current price: current "
                + currentPrice + ", new " + newPrice);
    }
}