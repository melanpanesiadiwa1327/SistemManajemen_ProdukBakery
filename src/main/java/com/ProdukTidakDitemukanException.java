package com;

// Class Custom Exception turunan dari Exception
public class ProdukTidakDitemukanException extends Exception {
    public ProdukTidakDitemukanException(String message) {
        super(message);
    }
}