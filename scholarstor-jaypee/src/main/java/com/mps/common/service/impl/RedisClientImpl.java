package com.mps.common.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.service.RedisClient;
import com.mps.common.webapp.util.CacheUtil;

import redis.clients.jedis.Jedis;

@Service("redisClient")
public class RedisClientImpl implements RedisClient {

	@Autowired
	private Jedis jedis;

	private static final int DIVISION_CONSTANT = 1000;
	private static final int SECOND_CONSTANT = 60;
	private static final int MINUTE_CONSTANT = 60;

	//To set expiry time in seconds
	private static final String EXPIRY_IN_SECOND = "NX";
	//To set expiry time in milliseconds
	private static final String EXPIRY_IN_MILISECOND = "PX";
	//To set key only when it does not exists
	private static final String SET_ONLY_IF_NOT_EXISTS = "NX";
	//To set key only when it exists
	private static final String SET_ONLY_IF_EXISTS = "XX";

	@Override
	public void setStringData(String key, String value) {
		setStringData(key, CacheUtil.defaultCacheExpiry(), value);
	}

	@Override
	public void setStringData(String key, LocalDateTime date, String value) {
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDateTime now = LocalDateTime.now(zoneId);

		long currentTime = now.atZone(zoneId).toEpochSecond();
		long dateTime = date.atZone(zoneId).toEpochSecond();

		Long expiryL = (dateTime - currentTime) / DIVISION_CONSTANT;
		set(key, expiryL.intValue(), value);

	}

	@Override
	public void setStringData(String key, int hours, String value) {
		int expiryLimit = (SECOND_CONSTANT * MINUTE_CONSTANT * hours);
		set(key, expiryLimit, value);
	}

	private void set(String key, int time, String value) {
		jedis.set(key, value, EXPIRY_IN_SECOND, SET_ONLY_IF_NOT_EXISTS, time);
	}

	@Override
	public String get(String key) {
		return jedis.get(key);
	}

	@Override
	public Long delete(String cacheKey) {
		return jedis.del(cacheKey);
	}

}
