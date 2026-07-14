package com.mps.journal.model;

public class JrnNameAndId {
	private String settingName;
	private Long journalId;
	private String journalCode;
	private String publisherCode;
	private Long publisherId;
	private String journalLogoPath;
	private int newsRating;
	private int newsReview;

	public int getNewsRating() {
		return newsRating;
	}

	public void setNewsRating(int newsRating) {
		this.newsRating = newsRating;
	}

	public int getNewsReview() {
		return newsReview;
	}

	public void setNewsReview(int newsReview) {
		this.newsReview = newsReview;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public synchronized java.lang.String getSettingName() {
		return settingName;
	}

	public synchronized void setSettingName(String settingName) {
		this.settingName = settingName;
	}

	public synchronized Long getJournalId() {
		return journalId;
	}

	public synchronized void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public String getJournalLogoPath() {
		return journalLogoPath;
	}

	public void setJournalLogoPath(String journalLogoPath) {
		this.journalLogoPath = journalLogoPath;
	}

	@Override
	public String toString() {
		return "JrnNameAndId [settingName=" + settingName + ", journalId=" + journalId + ", journalCode=" + journalCode + ", publisherCode=" + publisherCode + ", publisherId=" + publisherId + "]";
	}

}
