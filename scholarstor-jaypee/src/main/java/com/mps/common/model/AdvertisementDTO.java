package com.mps.common.model;

import java.io.Serializable;

public class AdvertisementDTO implements Serializable {
	private static final long serialVersionUID = -8758810042464620430L;

	private Long journalId;
	private String showOnArticle;

	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public String getShowOnArticle() {
		return showOnArticle;
	}

	public void setShowOnArticle(String showOnArticle) {
		this.showOnArticle = showOnArticle;
	}

}
