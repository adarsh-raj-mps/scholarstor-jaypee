package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PageAccessAnalytics implements Serializable {
	/**
	 *
	 */
	private static final long serialVersionUID = -90954865584139479L;
	private Long publisherId;
	private Long userId;
	private String sessionId;
	private String remoteIp;
	private String remoteIpInet;
	private String refererUrl;
	private String pageType;
	private String articleDOI;
	private LocalDateTime createdDate;
	private String pageId;
	private String journalCode;
	private String userType;
	private String chapterNumber;
	private String accessAllow;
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
	public String getRefererUrl() {
		return refererUrl;
	}
	public void setRefererUrl(String refererUrl) {
		this.refererUrl = refererUrl;
	}
	public String getPageType() {
		return pageType;
	}
	public void setPageType(String pageType) {
		this.pageType = pageType;
	}
	public String getarticleDOI() {
		return articleDOI;
	}
	public void setarticleDOI(String articleDOI) {
		this.articleDOI = articleDOI;
	}
	public LocalDateTime getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
	public String getArticleDOI() {
		return articleDOI;
	}
	public void setArticleDOI(String articleDOI) {
		this.articleDOI = articleDOI;
	}
	public String getPageId() {
		return pageId;
	}
	public void setPageId(String pageId) {
		this.pageId = pageId;
	}
	public String getJournalCode() {
		return journalCode;
	}
	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}
	public String getUserType() {
		return userType;
	}
	public void setUserType(String userType) {
		this.userType = userType;
	}
	public String getChapterNumber() {
		return chapterNumber;
	}
	public void setChapterNumber(String chapterNumber) {
		this.chapterNumber = chapterNumber;
	}
	public String getAccessAllow() {
		return accessAllow;
	}
	public void setAccessAllow(String accessAllow) {
		this.accessAllow = accessAllow;
	}
	@Override
	public String toString() {
		return "PageAccessAnalytics [publisherId=" + publisherId + ", userId=" + userId + ", sessionId=" + sessionId
				+ ", remoteIp=" + remoteIp + ", remoteIpInet=" + remoteIpInet + ", refererUrl=" + refererUrl
				+ ", pageType=" + pageType + ", articleDOI=" + articleDOI + ", createdDate=" + createdDate + ", pageId="
				+ pageId + ", journalCode=" + journalCode + ", userType=" + userType + ", chapterNumber="
				+ chapterNumber + ", accessAllow=" + accessAllow + ", instituteCode=" + instituteCode + "]";
	}
	public String getInstituteCode() {
		return instituteCode;
	}
	public void setInstituteCode(String instituteCode) {
		this.instituteCode = instituteCode;
	}
	
}
