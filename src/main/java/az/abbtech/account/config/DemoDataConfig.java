package az.abbtech.account.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

@Configuration
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class DemoDataConfig {
    @Bean
    ApplicationRunner populateDemoData(DataSource dataSource) {
        return args -> new ResourceDatabasePopulator(new ClassPathResource("data.sql"))
                .execute(dataSource);
    }
}
