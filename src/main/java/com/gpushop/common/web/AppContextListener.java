package com.gpushop.common.web;

import com.gpushop.common.config.AppConfig;
import com.gpushop.common.db.DataSources;
import com.gpushop.common.db.TransactionManager;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/** Nơi duy nhất lắp ráp đối tượng. Module mới tạo Repository, Service tại đây. */
public final class AppContextListener implements ServletContextListener {
    public static final String DATA_SOURCE = "dataSource";
    public static final String TRANSACTIONS = "transactions";

    private HikariDataSource dataSource;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        AppConfig config = AppConfig.from(System::getenv);
        ServletContext context = event.getServletContext();
        context.getSessionCookieConfig().setSecure(config.cookieSecure());
        dataSource = DataSources.create(config);
        context.setAttribute(DATA_SOURCE, dataSource);
        context.setAttribute(TRANSACTIONS, new TransactionManager(dataSource));
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
