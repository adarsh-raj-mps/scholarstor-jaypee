package com.mps.common.model;

import java.io.Serializable;

import com.mps.common.Constants;

public class UserAlertDTO implements Serializable, Comparable<UserAlertDTO> {
	private static final long serialVersionUID = 4698338301370114902L;

	private Long alertId;
	private Long userAlertId;
	private Long alertTypeId;
	private String alertType;
	private Long publisherId;
	private Long journalId;
	private String journalName;
	private String journalSubjectName;
	private Integer journalSubjectId;

	private Integer subjectCatId;
	private String subjectCatCode;
	private String subjectCatName;
	private Integer subjectCatLevel;
	private Long subjectCatParentId;
	private String subjectDisplayStatus;
	private boolean registered;

	public Long getAlertId() {
		return alertId;
	}

	public void setAlertId(Long alertId) {
		this.alertId = alertId;
	}

	public Long getUserAlertId() {
		return userAlertId;
	}

	public void setUserAlertId(Long userAlertId) {
		this.userAlertId = userAlertId;
	}

	public Long getAlertTypeId() {
		return alertTypeId;
	}

	public void setAlertTypeId(Long alertTypeId) {
		this.alertTypeId = alertTypeId;
	}

	public String getAlertType() {
		return alertType;
	}

	public void setAlertType(String alertType) {
		this.alertType = alertType;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	/*
	public Long getArticleTypeId() {
		return articleTypeId;
	}
	
	public void setArticleTypeId(Long articleTypeId) {
		this.articleTypeId = articleTypeId;
	}
	
	public String getArticleTypeCode() {
		return articleTypeCode;
	}
	
	public void setArticleTypeCode(String articleTypeCode) {
		this.articleTypeCode = articleTypeCode;
	}
	
	public String getArticleTypeDisplayStatus() {
		return articleTypeDisplayStatus;
	}
	
	public void setArticleTypeDisplayStatus(String articleTypeDisplayStatus) {
		this.articleTypeDisplayStatus = articleTypeDisplayStatus;
	}
	*/
	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public String getJournalName() {
		return journalName;
	}

	public void setJournalName(String journalName) {
		this.journalName = journalName;
	}

	public String getJournalSubjectName() {
		return journalSubjectName;
	}

	public void setJournalSubjectName(String journalSubjectName) {
		this.journalSubjectName = journalSubjectName;
	}

	public Integer getJournalSubjectId() {
		return journalSubjectId;
	}

	public void setJournalSubjectId(Integer journalSubjectId) {
		this.journalSubjectId = journalSubjectId;
	}

	public Integer getSubjectCatId() {
		return subjectCatId;
	}

	public void setSubjectCatId(Integer subjectCatId) {
		this.subjectCatId = subjectCatId;
	}

	public String getSubjectCatCode() {
		return subjectCatCode;
	}

	public void setSubjectCatCode(String subjectCatCode) {
		this.subjectCatCode = subjectCatCode;
	}

	public String getSubjectCatName() {
		return subjectCatName;
	}

	public void setSubjectCatName(String subjectCatName) {
		this.subjectCatName = subjectCatName;
	}

	public Integer getSubjectCatLevel() {
		return subjectCatLevel;
	}

	public void setSubjectCatLevel(Integer subjectCatLevel) {
		this.subjectCatLevel = subjectCatLevel;
	}

	public Long getSubjectCatParentId() {
		return subjectCatParentId;
	}

	public void setSubjectCatParentId(Long subjectCatParentId) {
		this.subjectCatParentId = subjectCatParentId;
	}

	public String getSubjectDisplayStatus() {
		return subjectDisplayStatus;
	}

	public void setSubjectDisplayStatus(String subjectDisplayStatus) {
		this.subjectDisplayStatus = subjectDisplayStatus;
	}

	public boolean isRegistered() {
		return registered;
	}

	public void setRegistered(boolean registered) {
		this.registered = registered;
	}

	@Override
	public int compareTo(UserAlertDTO userAlertDto) {
		if (userAlertDto.getAlertType().equals(Constants.ALERT_TYPE_SUBJECT)) {
			return this.getSubjectCatName().compareTo(userAlertDto.getSubjectCatName());
		} else {
			return this.getJournalName().compareTo(userAlertDto.getJournalName());
		}
	}

	@Override
	public String toString() {
		if (alertType.equals(Constants.ALERT_TYPE_SUBJECT)) {
			return "[Type=" + alertType + ", Subject Cat Name=" + subjectCatName + ", Level=" + subjectCatLevel + ", registered=" + registered + "]";
		}
		return "[Type=" + alertType + ", Journal Name=" + journalName + ", registered=" + registered + "]";
	}

}
