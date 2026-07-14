package com.mps.common.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.dao.PageAccessAnalyticsDAO;
import com.mps.common.model.DownloadAccessAnalytics;
import com.mps.common.model.PageAccessAnalytics;
import com.mps.common.service.PageAccessAnalyticsService;

@Service("PageAccessAnalyticsService")
public class PageAccessAnalyticsServiceImpl implements PageAccessAnalyticsService {

	@Autowired
	PageAccessAnalyticsDAO pageAccessAnalyticsDAO;

	@Override
	public int insertPageAccessAnalytics(PageAccessAnalytics pageAccessAnalytics) {

		return pageAccessAnalyticsDAO.insertPageAccessAnalytics(pageAccessAnalytics);
	}

	@Override
	public int insertDownloadAccessAnalytics(DownloadAccessAnalytics downloadAccessAnalytics, String tableName) {

		return pageAccessAnalyticsDAO.insertDownloadAccessAnalytics(downloadAccessAnalytics, tableName);
	}

}
