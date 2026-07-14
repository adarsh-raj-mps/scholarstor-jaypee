package com.mps.journal.model;

import java.io.Serializable;

public class SubscriptionDurationDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4555249625667374528L;

	private int duration;
	private String journalCode;

	public int getDuration() {
		return duration;
	}

	public void setDuration(int duration) {
		this.duration = duration;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

}
