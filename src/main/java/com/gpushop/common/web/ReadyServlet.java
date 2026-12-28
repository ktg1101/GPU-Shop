package com.gpushop.common.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Ứng dụng phục vụ được hay chưa (có kiểm tra database). */
public final class ReadyServlet extends HttpServlet {
    private static final Logger LOG = LoggerFactory.getLogger(ReadyServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        DataSource dataSource = (DataSource) getServletContext().getAttribute(AppContextListener.DATA_SOURCE);
        boolean ready = false;
        try (Connection connection = dataSource.getConnection()) {
            ready = connection.isValid(2);
        } catch (SQLException e) {
            LOG.warn("Database not ready: {}", e.getMessage());
        }
        response.setStatus(ready ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        response.setContentType("text/plain");
        response.getWriter().write(ready ? "OK" : "UNAVAILABLE");
    }
}
