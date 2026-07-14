package com.mps.analytic.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class SearchAnalytics implements Serializable {
	/**
	 *
	 */
	private static final long serialVersionUID = -9095496817584139479L;
	private Long searchTrackingId;
	private Long publisherId;
	private Long userId;
	private String sessionId;
	private String searchKeyword;
	private String userType;
	private LocalDateTime createdDate;
	private String instituteCode;

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getSearchKeyword() {
		return searchKeyword;
	}

	public void setSearchKeyword(String searchKeyword) {
		this.searchKeyword = searchKeyword;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public Long getSearchTrackingId() {
		return searchTrackingId;
	}

	public void setSearchTrackingId(Long searchTrackingId) {
		this.searchTrackingId = searchTrackingId;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getInstituteCode() {
		return instituteCode;
	}

	public void setInstituteCode(String instituteCode) {
		this.instituteCode = instituteCode;
	}

}
