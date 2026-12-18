package com.example.store.exception;

public class SupplierNotFoundException extends RuntimeException{
    public SupplierNotFoundException(Long id){
        super("SupplierNotFoundException:" + id);
    }
}
