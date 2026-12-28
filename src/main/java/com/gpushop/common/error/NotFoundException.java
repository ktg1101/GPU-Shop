package com.gpushop.common.error;

/** Không có, hoặc không thuộc về người đang yêu cầu (404). */
public final class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
