package com.gpushop.identity;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Luồng A. */
public interface IdentityService {
    record Registration(String username, String email, char[] password) {
    }

    record AuthenticatedUser(long id, String username, String role) {
    }

    record Address(long id, String recipientName, String phone, String addressLine) {
    }

    long register(Registration registration) throws SQLException;

    /** Rỗng khi sai thông tin, tài khoản bị khoá hoặc đang bị giới hạn; không nói rõ lý do. */
    Optional<AuthenticatedUser> authenticate(String login, char[] password, String clientIp) throws SQLException;

    /** Dùng để kiểm lại quyền của phiên đang sống ở /admin/*. */
    Optional<AuthenticatedUser> findActive(long userId) throws SQLException;

    List<Address> addresses(long userId) throws SQLException;

    long addAddress(long userId, Address address) throws SQLException;

    void setActive(long userId, boolean active) throws SQLException;
}
