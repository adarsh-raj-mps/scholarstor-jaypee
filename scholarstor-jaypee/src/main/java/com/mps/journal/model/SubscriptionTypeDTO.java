package com.mps.journal.model;

import java.io.Serializable;

public class SubscriptionTypeDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4172051913257881484L;

	private String subscriptionType;
	private String journalCode;

	public String getSubscriptionType() {
		return subscriptionType;
	}

	public void setSubscriptionType(String subscriptionType) {
		this.subscriptionType = subscriptionType;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

}
