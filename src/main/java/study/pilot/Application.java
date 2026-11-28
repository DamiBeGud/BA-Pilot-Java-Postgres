package study.pilot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("migrate")) {
            try {
                Database.migrate();
            } catch (RuntimeException failure) {
                System.err.println("Native migration failed");
                System.exit(1);
            }
            return;
        }
        SpringApplication.run(Application.class, args);
    }

    @Bean
    JdbcTemplate database() {
        return new JdbcTemplate(Database.source());
    }

    @Bean
    TokenGuard tokenGuard() {
        return new TokenGuard(System.getenv("API_TOKEN"));
    }
}
