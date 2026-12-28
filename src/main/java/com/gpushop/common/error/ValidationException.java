package com.gpushop.common.error;

/** Dữ liệu người dùng gửi không hợp lệ (400). Thông báo được hiển thị cho người dùng. */
public final class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
