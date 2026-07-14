package com.mps.common.service;

import java.time.LocalDateTime;

public interface MemcacheClient {
	Object get(String key);

	void set(String key, Object object);

	void set(String key, LocalDateTime date, Object object);

	void setData(String key, int hours, Object cacheObject);

	Object delete(String key);

}
