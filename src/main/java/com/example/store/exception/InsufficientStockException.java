package com.example.store.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(int available, int requested) {
        super("not enough stock: available " + available + ", requested " + requested);
    }
}