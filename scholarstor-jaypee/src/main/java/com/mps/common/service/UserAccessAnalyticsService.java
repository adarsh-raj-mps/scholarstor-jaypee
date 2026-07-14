package com.mps.common.service;

import com.mps.common.model.UserAccessAnalytics;

public interface UserAccessAnalyticsService {

	int insertUserAccessAnalytics(UserAccessAnalytics userAccessAnalytics);

	int updateUserLogoutEvent(String sessionId);
}
