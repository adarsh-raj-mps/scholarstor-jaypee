package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.UserAccessAnalytics;

public interface UserAccessAnalyticsDAO {

	int insertUserAccessAnalytics(UserAccessAnalytics userAccessAnalytics);

	int updateUserAccessAnalytics(String sessionId);

}
