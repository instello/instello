package in.instello.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.RedisScript;

@Configuration(proxyBeanMethods = false)
public class RedisConfiguration {

  @Bean
  RedisScript<Long> otpIssueScript() {
    return RedisScript.of(new ClassPathResource("redis/otp-issue.lua"), Long.class);
  }

  @Bean
  RedisScript<Long> otpConsumeScript() {
    return RedisScript.of(new ClassPathResource("redis/otp-consume.lua"), Long.class);
  }
}
