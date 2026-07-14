package com.mps.common.webapp.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class CacheUtil {

	private CacheUtil() {

	}

	public static LocalDateTime defaultCacheExpiry() {
		LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
		now = now.plusDays(1);
		return now;
	}

	public static LocalDateTime cacheExpiryInMinutes(int minutes) {
		LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
		now = now.plusMinutes(minutes);
		return now;
	}

	public static LocalDateTime cacheExpiryInHours(int hours) {
		LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
		now = now.plusHours(hours);
		return now;
	}

	public static String createCacheKey(String className, String key) {
		return className + ":" + key.trim().toLowerCase();
	}
}