redis.call('HSET', KEYS[1], 'digest', ARGV[1], 'attempts', 0)
return redis.call('PEXPIRE', KEYS[1], ARGV[2])
