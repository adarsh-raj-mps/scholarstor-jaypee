package com.mps.common.model;

import java.io.Serializable;

public class PublishedContentDetailDTO implements Serializable {
	private static final long serialVersionUID = 397909105482753955L;

	private String publisherId;
	private Long bookCount;
	private Long videoCount;
	private Long journalCount;
	private Long questionCount;
	private Long clinicalCaseCount;
	private int osceCount;

	public String getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(String publisherId) {
		this.publisherId = publisherId;
	}

	public Long getBookCount() {
		return bookCount;
	}

	public void setBookCount(Long bookCount) {
		this.bookCount = bookCount;
	}

	public Long getVideoCount() {
		return videoCount;
	}

	public void setVideoCount(Long videoCount) {
		this.videoCount = videoCount;
	}

	public Long getJournalCount() {
		return journalCount;
	}

	public void setJournalCount(Long journalCount) {
		this.journalCount = journalCount;
	}

	public Long getQuestionCount() {
		return questionCount;
	}

	public void setQuestionCount(Long questionCount) {
		this.questionCount = questionCount;
	}

	public Long getClinicalCaseCount() {
		return clinicalCaseCount;
	}

	public void setClinicalCaseCount(Long clinicalCaseCount) {
		this.clinicalCaseCount = clinicalCaseCount;
	}
	

    public int getOsceCount() {
        return osceCount;
    }

    public void setOsceCount(int osceCount) {
        this.osceCount = osceCount;
    }

}
