package com.mps.common.dao;

import com.mps.common.model.DownloadAccessAnalytics;
import com.mps.common.model.PageAccessAnalytics;

public interface PageAccessAnalyticsDAO {

	int insertPageAccessAnalytics(PageAccessAnalytics pageAccessAnalytics);

	int insertDownloadAccessAnalytics(DownloadAccessAnalytics pageAccessAnalytics, String tableName);

}
