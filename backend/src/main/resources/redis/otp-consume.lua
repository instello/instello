-- Verify and consume atomically to prevent replay.
local digest = redis.call('HGET', KEYS[1], 'digest')
if not digest then return nil end
if digest == ARGV[1] then
  local subject = redis.call('HGET', KEYS[1], 'subject')
  redis.call('DEL', KEYS[1])
  return subject
end
if redis.call('HINCRBY', KEYS[1], 'attempts', 1) >= tonumber(ARGV[2]) then
  redis.call('DEL', KEYS[1])
end
return nil
