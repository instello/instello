-- Keep the send budget independent of challenge replacement and consumption.
local issued = redis.call('INCR', KEYS[2])
if issued == 1 then redis.call('PEXPIRE', KEYS[2], ARGV[2]) end
if issued > tonumber(ARGV[4]) then return 0 end

redis.call('HSET', KEYS[1], 'digest', ARGV[1], 'attempts', 0, 'subject', ARGV[3])
return redis.call('PEXPIRE', KEYS[1], ARGV[2])
