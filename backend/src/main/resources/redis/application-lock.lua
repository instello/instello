-- One hash per login. Only login sets the absolute TTL.
local key, action, value = KEYS[1], ARGV[1], ARGV[2]
local time = redis.call('TIME')
local now = time[1] * 1000 + math.floor(time[2] / 1000)
if action == 'start' then
  redis.call('HSET', key, 'minutes', value, 'last', now, 'generation', 0)
  redis.call('EXPIRE', key, ARGV[3])
end
local state = redis.call('HMGET', key, 'minutes', 'last', 'generation')
if not state[1] then return 'expired' end
local minutes, last, generation = tonumber(state[1]), tonumber(state[2]), tonumber(state[3])
-- Zero is a sticky lock. Increment once per transition, even on concurrent requests.
if last > 0 and (action == 'lock' or now >= last + minutes * 60000) then
  last = 0
  generation = generation + 1
  redis.call('HSET', key, 'last', 0, 'generation', generation)
end
if action == 'unlock' then
  if last ~= 0 or generation ~= tonumber(value) then return 'stale' end
  last = now
  redis.call('HSET', key, 'last', now)
elseif last > 0 and (action == 'activity' or action == 'settings') then
  if action == 'settings' then minutes = tonumber(value) end
  last = now
  redis.call('HSET', key, 'last', now, 'minutes', minutes)
end
local remaining = last == 0 and 0 or last + minutes * 60000 - now
return minutes .. ':' .. remaining .. ':' .. generation
