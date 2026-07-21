if redis.call("GET" , KEYS[1]) == ARGS[1] then
  return redis.call("DEL" , KEYS[1])
end

return 0