package study.pilot;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

final class Database {
    private Database() {}

    static DataSource source() {
        try {
            URI url = URI.create(System.getenv("DATABASE_URL"));
            if (!Set.of("postgresql", "postgres").contains(url.getScheme()) ||
                    url.getHost() == null || url.getRawUserInfo() == null ||
                    url.getRawPath() == null || !url.getRawPath().matches("/[a-zA-Z0-9_]+") ||
                    url.getRawFragment() != null) {
                throw new IllegalArgumentException();
            }
            String[] login = url.getRawUserInfo().split(":", 2);
            String options = url.getRawQuery();
            if (login.length != 2 || login[0].isEmpty() || login[1].isEmpty() ||
                    (options != null && !options.matches("sslmode=(disable|require|verify-full)"))) {
                throw new IllegalArgumentException();
            }
            int port = url.getPort() < 0 ? 5432 : url.getPort();
            var source = new DriverManagerDataSource();
            source.setDriverClassName("org.postgresql.Driver");
            source.setUrl("jdbc:postgresql://" + url.getHost() + ":" + port + url.getRawPath()
                    + "?connectTimeout=2&socketTimeout=3" + (options == null ? "" : "&" + options));
            source.setUsername(decode(login[0]));
            source.setPassword(decode(login[1]));
            return source;
        } catch (RuntimeException failure) {
            throw new IllegalStateException("DATABASE_URL is missing or invalid");
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    static void migrate() {
        Flyway.configure().dataSource(source()).cleanDisabled(true).load().migrate();
    }
}
