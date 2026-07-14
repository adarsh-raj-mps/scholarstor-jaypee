package com.mps.analytic.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.analytic.dao.SearchAnalyticsDAO;
import com.mps.analytic.model.SearchAnalytics;
import com.mps.analytic.service.SearchAnalyticsService;

@Service("searchAnalyticsService")
public class SearchAnalyticsServiceImpl implements SearchAnalyticsService {

	@Autowired
	SearchAnalyticsDAO searchAnalyticsDao;

	@Override
	public int insertSearchAnalytics(SearchAnalytics searchAnalytics) {

		return searchAnalyticsDao.insertSearchAnalytics(searchAnalytics);
	}

}
