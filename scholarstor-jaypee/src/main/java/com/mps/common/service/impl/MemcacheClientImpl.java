package com.mps.common.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.service.MemcacheClient;
import com.mps.common.webapp.util.CacheUtil;

import net.spy.memcached.MemcachedClient;

@Service("memcacheClient")
public class MemcacheClientImpl implements MemcacheClient {

	@Autowired
	private MemcachedClient memcachedClient;

	private static final int DIVISION_CONSTANT = 1000;
	private static final int SECOND_CONSTANT = 60;
	private static final int MINUTE_CONSTANT = 60;

	@Override
	public void set(String key, Object cacheObject) {
		set(key, CacheUtil.defaultCacheExpiry(), cacheObject);
	}

	@Override
	public void set(String key, LocalDateTime date, Object cacheObject) {
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDateTime now = LocalDateTime.now(zoneId);

		long currentTime = now.atZone(zoneId).toEpochSecond();
		long dateTime = date.atZone(zoneId).toEpochSecond();

		Long expiryL = (dateTime - currentTime) / DIVISION_CONSTANT;
		set(key, expiryL.intValue(), cacheObject);

	}

	public void setData(String key, int hours, Object cacheObject) {
		int expiryLimit = (SECOND_CONSTANT * MINUTE_CONSTANT * hours);
		set(key, expiryLimit, cacheObject);
	}

	private void set(String key, int time, final Object cacheObject) {
		memcachedClient.set(key, time, cacheObject);

	}

	@Override
	public Object get(String cacheKey) {
		return memcachedClient.get(cacheKey);
	}

	@Override
	public Object delete(String cacheKey) {
		return memcachedClient.delete(cacheKey);
	}

}
