package in.instello;

import io.github.cdimascio.dotenv.Dotenv;
import java.util.TimeZone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@ConfigurationPropertiesScan
public class InstelloApplication {

  private final Logger logger = LoggerFactory.getLogger(InstelloApplication.class);

  @Bean
  ApplicationRunner redisConnectionCheck(RedisConnectionFactory connectionFactory) {

    return args -> {
      String response = connectionFactory.getConnection().ping();

      logger.info("Redis connection status: {}", response);
    };
  }

  public static void main(String[] args) {
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

    Dotenv dotenv = Dotenv.configure().load();
    dotenv.entries().forEach((entry) -> System.setProperty(entry.getKey(), entry.getValue()));

    SpringApplication.run(InstelloApplication.class, args);
  }
}
