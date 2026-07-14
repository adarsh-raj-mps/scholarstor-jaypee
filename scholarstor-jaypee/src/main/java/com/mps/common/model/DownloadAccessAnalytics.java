package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class DownloadAccessAnalytics implements Serializable {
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
	private String downloadType;
	private String articleDOI;
	private LocalDateTime createdDate;
	private String downloadId;
	private String journalCode;
	private String userType;
	private String chapterNumber;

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

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String getDownloadType() {
		return downloadType;
	}

	public void setDownloadType(String downloadType) {
		this.downloadType = downloadType;
	}

	public String getDownloadId() {
		return downloadId;
	}

	public void setDownloadId(String downloadId) {
		this.downloadId = downloadId;
	}

}
