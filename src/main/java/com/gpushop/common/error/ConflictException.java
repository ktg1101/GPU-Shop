package com.gpushop.common.error;

/** Dữ liệu đã bị người khác thay đổi (409). */
public final class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
