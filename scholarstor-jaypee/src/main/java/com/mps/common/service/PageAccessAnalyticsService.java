package com.mps.common.service;

import com.mps.common.model.DownloadAccessAnalytics;
import com.mps.common.model.PageAccessAnalytics;

public interface PageAccessAnalyticsService {

	int insertPageAccessAnalytics(PageAccessAnalytics pageAccessAnalytics);

	int insertDownloadAccessAnalytics(DownloadAccessAnalytics downloadAccessAnalytics, String tableName);
}
