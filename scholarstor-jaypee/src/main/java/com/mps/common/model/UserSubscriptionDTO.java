package com.mps.common.model;

import java.time.LocalDate;

public class UserSubscriptionDTO {
	private Long userId;
	private String journalCode;
	private String publisherCode;
	private String journalName;
	private LocalDate startDate;
	private LocalDate endDate;
	private LocalDate expiryDate;
	private Integer subscriptionCategoryId;
	private String subscriptionCategoryName;
	private Integer journalId;
	private Float price;
	private String currency;

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public Integer getJournalId() {
		return journalId;
	}

	public void setJournalId(Integer journalId) {
		this.journalId = journalId;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getJournalName() {
		return journalName;
	}

	public void setJournalName(String journalName) {
		this.journalName = journalName;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public LocalDate getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(LocalDate expiryDate) {
		this.expiryDate = expiryDate;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getSubscriptionCategoryId() {
		return subscriptionCategoryId;
	}

	public void setSubscriptionCategoryId(Integer subscriptionCategoryId) {
		this.subscriptionCategoryId = subscriptionCategoryId;
	}

	public String getSubscriptionCategoryName() {
		return subscriptionCategoryName;
	}

	public void setSubscriptionCategoryName(String subscriptionCategoryName) {
		this.subscriptionCategoryName = subscriptionCategoryName;
	}

}
