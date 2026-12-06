package com.Ferrestock.tienda.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class MysqlUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "mysqlPublicUrl";

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String rawUrl = firstNonBlank(
                environment.getProperty("MYSQL_PUBLIC_URL"),
                environment.getProperty("MYSQL_URL")
        );
        if (rawUrl == null) {
            return;
        }

        String cleaned = stripQuotes(rawUrl.trim());
        if (cleaned.isEmpty()) {
            return;
        }

        Map<String, Object> properties = parseMysqlUrl(cleaned);
        if (!properties.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, properties));
        }
    }

    static Map<String, Object> parseMysqlUrl(String rawUrl) {
        Map<String, Object> properties = new LinkedHashMap<>();

        if (rawUrl.startsWith("jdbc:")) {
            properties.put("spring.datasource.url", rawUrl);
            return properties;
        }

        if (!rawUrl.startsWith("mysql://") && !rawUrl.startsWith("mariadb://")) {
            throw new IllegalArgumentException(
                    "Formato inválido en MYSQL_PUBLIC_URL. Se esperaba mysql://usuario:password@host:puerto/base_datos"
            );
        }

        URI uri = URI.create(rawUrl);
        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("MYSQL_PUBLIC_URL no contiene un host válido");
        }

        int port = uri.getPort() > 0 ? uri.getPort() : 3306;
        String path = (uri.getRawPath() == null || uri.getRawPath().isBlank()) ? "/" : uri.getRawPath();
        String query = ensureQueryParams(uri.getRawQuery());

        String jdbcUrl = "jdbc:mysql://" + host + ":" + port + path + "?" + query;
        properties.put("spring.datasource.url", jdbcUrl);
        properties.put("spring.datasource.driver-class-name", "com.mysql.cj.jdbc.Driver");

        String userInfo = uri.getRawUserInfo();
        if (userInfo != null && !userInfo.isEmpty()) {
            int separatorIndex = userInfo.indexOf(':');
            if (separatorIndex >= 0) {
                String username = decode(userInfo.substring(0, separatorIndex));
                String password = decode(userInfo.substring(separatorIndex + 1));
                properties.put("spring.datasource.username", username);
                properties.put("spring.datasource.password", password);
            } else {
                properties.put("spring.datasource.username", decode(userInfo));
            }
        }

        return properties;
    }

    private static String ensureQueryParams(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return "allowPublicKeyRetrieval=true";
        }
        if (rawQuery.toLowerCase().contains("allowpublickeyretrieval=")) {
            return rawQuery;
        }
        return rawQuery + "&allowPublicKeyRetrieval=true";
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2
                && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1).trim();
        }
        return value;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}