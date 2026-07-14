package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class UserAccessAnalytics implements Serializable {
	/**
	 *
	 */
	private static final long serialVersionUID = -90954865584139479L;
	private Long publisherId;
	private Long userId;
	private String sessionId;
	private String remoteIp;
	private String remoteIpInet;
	private String userAgent;
	private LocalDateTime loginTime;
	private LocalDateTime logoutTime;
	private String loginStatus;
	private LocalDateTime createdDate;
	private String userType;
	private String loginFlag;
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
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	public String getRemoteIp() {
		return remoteIp;
	}
	public void setRemoteIp(String remoteIp) {
		this.remoteIp = remoteIp;
	}
	public String getRemoteIpInet() {
		return remoteIpInet;
	}
	public void setRemoteIpInet(String remoteIpInet) {
		this.remoteIpInet = remoteIpInet;
	}
	public String getUserAgent() {
		return userAgent;
	}
	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}
	public LocalDateTime getLoginTime() {
		return loginTime;
	}
	public void setLoginTime(LocalDateTime loginTime) {
		this.loginTime = loginTime;
	}
	public LocalDateTime getLogoutTime() {
		return logoutTime;
	}
	public void setLogoutTime(LocalDateTime logoutTime) {
		this.logoutTime = logoutTime;
	}
	public String getLoginStatus() {
		return loginStatus;
	}
	public void setLoginStatus(String loginStatus) {
		this.loginStatus = loginStatus;
	}
	public LocalDateTime getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
	public String getUserType() {
		return userType;
	}
	public void setUserType(String userType) {
		this.userType = userType;
	}
	public String getLoginFlag() {
		return loginFlag;
	}
	public void setLoginFlag(String loginFlag) {
		this.loginFlag = loginFlag;
	}
	@Override
	public String toString() {
		return "UserAccessAnalytics [publisherId=" + publisherId + ", userId=" + userId + ", sessionId=" + sessionId
				+ ", remoteIp=" + remoteIp + ", remoteIpInet=" + remoteIpInet + ", userAgent=" + userAgent
				+ ", loginTime=" + loginTime + ", logoutTime=" + logoutTime + ", loginStatus=" + loginStatus
				+ ", createdDate=" + createdDate + ", userType=" + userType + ", loginFlag=" + loginFlag
				+ ", instituteCode=" + instituteCode + "]";
	}
	public String getInstituteCode() {
		return instituteCode;
	}
	public void setInstituteCode(String instituteCode) {
		this.instituteCode = instituteCode;
	}
}
