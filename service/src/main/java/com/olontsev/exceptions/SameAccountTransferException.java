package com.olontsev.exceptions;

public class SameAccountTransferException extends RuntimeException {
    public SameAccountTransferException() {
        super("Same account transfer");
    }
}
