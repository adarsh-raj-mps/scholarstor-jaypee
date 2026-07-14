package com.mps.common.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.dao.UserAccessAnalyticsDAO;
import com.mps.common.model.UserAccessAnalytics;
import com.mps.common.service.UserAccessAnalyticsService;

@Service("userAccessAnalyticsService")
public class UserAccessAnalyticsServiceImpl implements UserAccessAnalyticsService {

	@Autowired
	UserAccessAnalyticsDAO userAccessAnalyticsDAO;

	@Override
	public int insertUserAccessAnalytics(UserAccessAnalytics userAccessAnalytics) {

		return userAccessAnalyticsDAO.insertUserAccessAnalytics(userAccessAnalytics);
	}

	@Override
	public int updateUserLogoutEvent(String sessionId) {
		return userAccessAnalyticsDAO.updateUserAccessAnalytics(sessionId);
	}

}
