package in.instello.redis;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisService {

  private final StringRedisTemplate stringRedisTemplate;

  public <T> @Nullable T execute(RedisScript<T> script, List<String> keys, String... args) {
    return stringRedisTemplate.execute(script, keys, (Object[]) args);
  }

  public void set(String key, String value, Duration ttl) throws IllegalArgumentException {
    stringRedisTemplate.opsForValue().set(key, value, ttl);
  }

  public long increment(String key, Duration ttlOnCreate) {
    Long value = stringRedisTemplate.opsForValue().increment(key);
    long count = value != null ? value : 0;
    if (count == 1) {
      stringRedisTemplate.expire(key, ttlOnCreate);
    }
    return count;
  }

  public Optional<String> get(String key) {
    return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key));
  }

  public Long getRemainingExpiration(String key) {
    Long ttl = stringRedisTemplate.getExpire(key);
    return ttl != null ? ttl : -2;
  }
}
