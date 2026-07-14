package com.mps.common.service;

import java.time.LocalDateTime;

public interface RedisClient {
	void setStringData(String key, String value);

	void setStringData(String key, LocalDateTime date, String value);

	void setStringData(String key, int hours, String value);

	String get(String key);

	Long delete(String key);

}
