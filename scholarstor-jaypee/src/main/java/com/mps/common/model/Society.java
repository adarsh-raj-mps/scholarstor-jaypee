package com.mps.common.model;

import java.io.Serializable;

public class Society implements Serializable {

	private static final long serialVersionUID = 8480237093732168425L;

	private Long societyId;
	private Long publisherId;
	private Long journalId;
	private String societyTitle;
	private String societyLogo;
	private String societyDescription;
	private String isPrimary;

	public Long getSocietyId() {
		return societyId;
	}

	public void setSocietyId(Long societyId) {
		this.societyId = societyId;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public String getSocietyTitle() {
		return societyTitle;
	}

	public void setSocietyTitle(String societyTitle) {
		this.societyTitle = societyTitle;
	}

	public String getSocietyLogo() {
		return societyLogo;
	}

	public void setSocietyLogo(String societyLogo) {
		this.societyLogo = societyLogo;
	}

	public String getSocietyDescription() {
		return societyDescription;
	}

	public void setSocietyDescription(String societyDescription) {
		this.societyDescription = societyDescription;
	}

	public String getIsPrimary() {
		return isPrimary;
	}

	public void setIsPrimary(String isPrimary) {
		this.isPrimary = isPrimary;
	}

}
