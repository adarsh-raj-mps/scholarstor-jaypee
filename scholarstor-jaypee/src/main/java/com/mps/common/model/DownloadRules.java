package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class DownloadRules implements Serializable {
	/**
	 *
	 */
	private static final long serialVersionUID = -90954865584139479L;
	private int downloadLimit;
	private Long genericId;
	private String userType;
	private String contentType;
	private String downloadInterval;
	private int createdBy;
	private int updatedBy;
	private LocalDateTime updatedDate;
	private LocalDateTime createdDate;

	public int getDownloadLimit() {
		return downloadLimit;
	}

	public void setDownloadLimit(int downloadLimit) {
		this.downloadLimit = downloadLimit;
	}

	public Long getGenericId() {
		return genericId;
	}

	public void setGenericId(Long genericId) {
		this.genericId = genericId;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getDownloadInterval() {
		return downloadInterval;
	}

	public void setDownloadInterval(String downloadInterval) {
		this.downloadInterval = downloadInterval;
	}

	public int getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(int updatedBy) {
		this.updatedBy = updatedBy;
	}

	public LocalDateTime getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(LocalDateTime updatedDate) {
		this.updatedDate = updatedDate;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public int getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(int createdBy) {
		this.createdBy = createdBy;
	}

	@Override
	public String toString() {
		return "DownloadRules [downloadLimit=" + downloadLimit + ", genericId=" + genericId + ", userType=" + userType + ", contentType=" + contentType + ", downloadInterval=" + downloadInterval + ", createdBy=" + createdBy + ", updatedBy=" + updatedBy + ", updatedDate=" + updatedDate
				+ ", createdDate=" + createdDate + "]";
	}

}
