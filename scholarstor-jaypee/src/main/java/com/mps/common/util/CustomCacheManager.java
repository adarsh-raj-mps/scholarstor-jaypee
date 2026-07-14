package com.mps.common.util;

import java.util.HashMap;
import java.util.Map;

public class CustomCacheManager {

	private static CustomCacheManager customCacheManager;
	private Map<String, Map<String, ObjectWrapper>> cacheStore;
	private Integer storeCapacity;
	private Integer cacheCapacity;
	private Long cacheRetiontionTime;
	private Long cacheCleanerSleepTime;
	private CacheCleaner cacheCleaner;

	private CustomCacheManager() {
		cacheStore = new HashMap<String, Map<String, ObjectWrapper>>();
		storeCapacity = Integer.MAX_VALUE;
		cacheCapacity = Integer.MAX_VALUE;
		cacheRetiontionTime = 1000L * 60 * 60 * 24; // 24 hours
		cacheCleanerSleepTime = 1000L * 60 * 30; // 30 minutes
		cacheCleaner = new CacheCleaner();
		cacheCleaner.start();
	}

	public static CustomCacheManager getInstance() {
		if (customCacheManager == null) {
			customCacheManager = new CustomCacheManager();
		}
		return customCacheManager;
	}

	public void createStoreIfNotExist(String storeName) throws Exception {
		if (cacheStore.get(storeName) == null) {
			if (cacheStore.size() < storeCapacity) {
				Map<String, ObjectWrapper> cacheMap = new HashMap<String, ObjectWrapper>();
				cacheStore.put(storeName, cacheMap);
			} else {
				throw new Exception("Store Capacity if full");
			}
		}
	}

	public Object getCache(String storeName, String cacheKey) {
		Object response = null;
		Map<String, ObjectWrapper> cacheMap = cacheStore.get(storeName);
		if (cacheMap != null) {
			ObjectWrapper objectWrapper = cacheMap.get(cacheKey);
			if (objectWrapper!=null) {
				response = objectWrapper.getData();
			}
		}
		return response;
	}

	public void setCache(String storeName, String cacheKey, Object cacheValue) throws Exception {
		this.createStoreIfNotExist(storeName);
		Map<String, ObjectWrapper> cacheMap = cacheStore.get(storeName);
		if (cacheMap.size() < cacheCapacity) {
			ObjectWrapper objectWrapper = new ObjectWrapper(cacheValue, System.currentTimeMillis());
			cacheMap.put(cacheKey, objectWrapper);
		} else {
			throw new Exception("Cache Capacity if full");
		}
	}

	public Integer getStoreCapacity() {
		return storeCapacity;
	}

	public void setStoreCapacity(Integer storeCapacity) {
		this.storeCapacity = storeCapacity;
	}

	public Integer getCacheCapacity() {
		return cacheCapacity;
	}

	public void setCacheCapacity(Integer cacheCapacity) {
		this.cacheCapacity = cacheCapacity;
	}

	public Long getCacheRetiontionTime() {
		return cacheRetiontionTime;
	}

	public void setCacheRetiontionTime(Long cacheRetiontionTime) {
		this.cacheRetiontionTime = cacheRetiontionTime;
	}

	public Long getCacheCleanerSleepTime() {
		return cacheCleanerSleepTime;
	}

	public void setCacheCleanerSleepTime(Long cacheCleanerSleepTime) {
		this.cacheCleanerSleepTime = cacheCleanerSleepTime;
	}

	class ObjectWrapper {

		private Object data;
		private Long timeMillis;

		public ObjectWrapper(Object data, Long timeMillis) {
			this.data = data;
			this.timeMillis = timeMillis;
		}

		public Object getData() {
			return data;
		}

		public void setData(Object data) {
			this.data = data;
		}

		public Long getTimeMillis() {
			return timeMillis;
		}

		public void setTimeMillis(Long timeMillis) {
			this.timeMillis = timeMillis;
		}

	}

	class CacheCleaner extends Thread {

		public void run() {
			try {
				while (true) {
					cacheStore.keySet().forEach(storeName -> {
						Map<String, ObjectWrapper> cacheMap = cacheStore.get(storeName);
						cacheMap.keySet().forEach(cacheKey -> {
							ObjectWrapper objectWrapper = cacheMap.get(cacheKey);
							if (System.currentTimeMillis() - objectWrapper.getTimeMillis() > cacheRetiontionTime) {
								cacheMap.remove(cacheKey);
							}
						});
					});
					Thread.sleep(cacheCleanerSleepTime);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

}
