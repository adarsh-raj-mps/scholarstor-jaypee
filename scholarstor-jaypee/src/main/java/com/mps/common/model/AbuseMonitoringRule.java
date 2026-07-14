package com.mps.common.model;

import java.io.Serializable;

public class AbuseMonitoringRule implements Serializable {
	/**
	 *
	 */
	private static final long serialVersionUID = -2859386127955588846L;
	private Integer ruleId;
	private String ruleCode;
	private String ruleDetail;
	private Integer hitsAllowed;
	private Integer timeUnit;
	private Integer status;

	public int getRuleId() {
		return ruleId;
	}

	public void setRuleId(int ruleId) {
		this.ruleId = ruleId;
	}

	public String getRuleCode() {
		return ruleCode;
	}

	public void setRuleCode(String ruleCode) {
		this.ruleCode = ruleCode;
	}

	public String getRuleDetail() {
		return ruleDetail;
	}

	public void setRuleDetail(String ruleDetail) {
		this.ruleDetail = ruleDetail;
	}

	public Integer getHitsAllowed() {
		return hitsAllowed;
	}

	public void setHitsAllowed(Integer hitsAllowed) {
		this.hitsAllowed = hitsAllowed;
	}

	public Integer getTimeUnit() {
		return timeUnit;
	}

	public void setTimeUnit(Integer timeUnit) {
		this.timeUnit = timeUnit;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

}
