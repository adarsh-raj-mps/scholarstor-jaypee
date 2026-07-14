package com.mps.common.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import com.mps.common.model.AbuseMonitoringRule;

public interface AbuseMonitoringService {

	void abuseMonitoring(HttpServletRequest request, HttpSession session);

	List<AbuseMonitoringRule> abuseMonitoringRuleList();

}
