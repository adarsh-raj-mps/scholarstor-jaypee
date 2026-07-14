package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDate;

public class ResourceBean implements Serializable {
	private static final long serialVersionUID = -4202812221817050624L;

	private long articleId;
	private String articleDoi;
	private long articlePubId;
	private long journalId;
	private String title;
	private String strategyType;
	private String journalCode;
	private String journalCodeAlias;
	private String publisherCode;
	private String printPubDate;
	private String onlinePubDate;
	private long regionId;
	private String acountry;
	private int subjectId;
	private String articleUrl;
	private int accessStatus;
	private String version;
	private LocalDate aopDate;
	private String journalTitle;
	private String folderName;
	private String fileNamePrefix;

	private String journalSubscription;

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public String getArticleDoi() {
		return articleDoi;
	}

	public void setArticleDoi(String articleDoi) {
		this.articleDoi = articleDoi;
	}

	public long getArticlePubId() {
		return articlePubId;
	}

	public void setArticlePubId(long articlePubId) {
		this.articlePubId = articlePubId;
	}

	public long getJournalId() {
		return journalId;
	}

	public void setJournalId(long journalId) {
		this.journalId = journalId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getStrategyType() {
		return strategyType;
	}

	public void setStrategyType(String strategyType) {
		this.strategyType = strategyType;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getJournalCodeAlias() {
		return journalCodeAlias;
	}

	public void setJournalCodeAlias(String journalCodeAlias) {
		this.journalCodeAlias = journalCodeAlias;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getPrintPubDate() {
		return printPubDate;
	}

	public void setPrintPubDate(String printPubDate) {
		this.printPubDate = printPubDate;
	}

	public String getOnlinePubDate() {
		return onlinePubDate;
	}

	public void setOnlinePubDate(String onlinePubDate) {
		this.onlinePubDate = onlinePubDate;
	}

	public long getRegionId() {
		return regionId;
	}

	public void setRegionId(long regionId) {
		this.regionId = regionId;
	}

	public String getAcountry() {
		return acountry;
	}

	public void setAcountry(String acountry) {
		this.acountry = acountry;
	}

	public int getSubjectId() {
		return subjectId;
	}

	public void setSubjectId(int subjectId) {
		this.subjectId = subjectId;
	}

	public String getArticleUrl() {
		return articleUrl;
	}

	public void setArticleUrl(String articleUrl) {
		this.articleUrl = articleUrl;
	}

	public int getAccessStatus() {
		return accessStatus;
	}

	public void setAccessStatus(int accessStatus) {
		this.accessStatus = accessStatus;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public LocalDate getAopDate() {
		return aopDate;
	}

	public void setAopDate(LocalDate aopDate) {
		this.aopDate = aopDate;
	}

	public String getJournalTitle() {
		return journalTitle;
	}

	public void setJournalTitle(String journalTitle) {
		this.journalTitle = journalTitle;
	}

	public String getFolderName() {
		return folderName;
	}

	public void setFolderName(String folderName) {
		this.folderName = folderName;
	}

	public String getFileNamePrefix() {
		return fileNamePrefix;
	}

	public void setFileNamePrefix(String fileNamePrefix) {
		this.fileNamePrefix = fileNamePrefix;
	}

	public String getJournalSubscription() {
		return journalSubscription;
	}

	public void setJournalSubscription(String journalSubscription) {
		this.journalSubscription = journalSubscription;
	}

}
