package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.AbuseMonitoring;
import com.mps.common.model.AbuseMonitoringRule;
import com.mps.common.model.SessionData;

public interface AbuseMonitoringDao {

	int insertAbuseData(AbuseMonitoring abusemonitoring);

	int insertSessionDetail(SessionData sessionData);

	Integer hitCount(int minutes);
	//List<SessionData> getSessionDetail(int seconds);
	//SessionData getSessionDetail(int seconds,String ipAddress);

	List<AbuseMonitoringRule> abuseMonitoringRuleList();

	Integer hitCountInfo(int seconds, String ipAddress, String type);
}
