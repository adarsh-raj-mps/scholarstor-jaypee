package com.mps.journal.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

public class Subscription implements Serializable {
	private static final long serialVersionUID = -6013270888090145965L;
	private String subscriptionId;
	private String subscriptionType;
	private String instituteId;
	private String journalId;
	private String journalName;
	private String journalPublisher;
	private LocalDate pubDate;
	private String issn;
	private String validFrom;
	private String validTo;
	private String journalCode;
	private String source;
	private String scope;
	private Long subscriptionCategoryId;
	private LocalDate startDate;
	private LocalDate endDate;
	private LocalDate expiryDate;
	private LocalDate createdDate;
	private String subscriptionTypeCode;
	private LocalDate licenseStartDate;
	private LocalDate licenseEndDate;
	private int duration;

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

	public LocalDate getCreatedOn() {
		return createdDate;
	}

	public void setCreatedOn(LocalDate createdOn) {
		this.createdDate = createdOn;
	}

	public Long getSubscriptionCategoryId() {
		return subscriptionCategoryId;
	}

	public void setSubscriptionCategoryId(Long subscriptionCategoryId) {
		this.subscriptionCategoryId = subscriptionCategoryId;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	private List<Journal> journals;

	public String getInstituteId() {
		return instituteId;
	}

	public void setInstituteId(String instituteId) {
		this.instituteId = instituteId;
	}

	public String getJournalId() {
		return journalId;
	}

	public void setJournalId(String journalId) {
		this.journalId = journalId;
	}

	public String getSubscriptionId() {
		return subscriptionId;
	}

	public void setSubscriptionId(String subscriptionId) {
		this.subscriptionId = subscriptionId;
	}

	public String getSubscriptionType() {
		return subscriptionType;
	}

	public void setSubscriptionType(String subscriptionType) {
		this.subscriptionType = subscriptionType;
	}

	public String getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(String validFrom) {
		this.validFrom = validFrom;
	}

	public String getValidTo() {
		return validTo;
	}

	public void setValidTo(String validTo) {
		this.validTo = validTo;
	}

	public List<Journal> getJournals() {
		return journals;
	}

	public void setJournals(List<Journal> journals) {
		this.journals = journals;
	}

	public String getJournalName() {
		return journalName;
	}

	public void setJournalName(String journalName) {
		this.journalName = journalName;
	}

	public String getJournalPublisher() {
		return journalPublisher;
	}

	public void setJournalPublisher(String journalPublisher) {
		this.journalPublisher = journalPublisher;
	}

	public LocalDate getPubDate() {
		return pubDate;
	}

	public void setPubDate(LocalDate pubDate) {
		this.pubDate = pubDate;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getScope() {
		return scope;
	}

	public void setScope(String scope) {
		this.scope = scope;
	}

	public String getSubscriptionTypeCode() {
		return subscriptionTypeCode;
	}

	public void setSubscriptionTypeCode(String subscriptionTypeCode) {
		this.subscriptionTypeCode = subscriptionTypeCode;
	}

	public LocalDate getLicenseStartDate() {
		return licenseStartDate;
	}

	public void setLicenseStartDate(LocalDate licenseStartDate) {
		this.licenseStartDate = licenseStartDate;
	}

	public LocalDate getLicenseEndDate() {
		return licenseEndDate;
	}

	public void setLicenseEndDate(LocalDate licenseEndDate) {
		this.licenseEndDate = licenseEndDate;
	}

	public int getDuration() {
		return duration;
	}

	public void setDuration(int duration) {
		this.duration = duration;
	}

}
