package com.mps.common.model;

import java.sql.Timestamp;
/*
Arun Bansal
#1337
*/
public class UserLogoutDetails{
	
	private String userType;	
	private String sessionId;
	private String remoteIp;
	private String remoteIpInet;
	private String userAgent;
	private String loginStatus;	
	private Timestamp loginTime;
	private Timestamp logoutTime;	
	
	public UserLogoutDetails(){}


	public String getUserType() {
		return userType;
	}


	public void setUserType(String userType) {
		this.userType = userType;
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


	public Timestamp getLoginTime() {
		return loginTime;
	}


	public void setLoginTime(Timestamp loginTime) {
		this.loginTime = loginTime;
	}


	public Timestamp getLogoutTime() {
		return logoutTime;
	}


	public void setLogoutTime(Timestamp logoutTime) {
		this.logoutTime = logoutTime;
	}


	public String getLoginStatus() {
		return loginStatus;
	}


	public void setLoginStatus(String loginStatus) {
		this.loginStatus = loginStatus;
	}


	@Override
	public String toString() {
		return "UserLogoutDetails [ userType=" + userType 	+ ", sessionId=" + sessionId + ", remoteIp=" + remoteIp + ", remoteIpInet=" + remoteIpInet
				+ ", userAgent=" + userAgent + ", loginTime=" + loginTime + ", logoutTime=" + logoutTime+ ", loginStatus=" + loginStatus + "]";
	}
	
}
