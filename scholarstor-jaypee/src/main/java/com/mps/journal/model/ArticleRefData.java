package com.mps.journal.model;

import java.io.Serializable;

public class ArticleRefData implements Serializable {

	private static final long serialVersionUID = -4331856485970853092L;
	private String refType;
	private String authors;
	private String titleYear;
	private String title;
	private String mainTitle;
	private String volume;
	private String issue;
	private String publisherLoc;
	private String publisherName;
	private String firstPage;
	private String lastPage;
	private String articleDoi;
	private String articlePmid;
	private String pubmedUrl;
	private String crossrefUrl;
	private String scopusUrl;
	private String referenceData;
	private String externalUrl;
	private String bibId;
	private String openurl;
	private String plainReferenceData;

	public String getRefType() {
		return refType;
	}

	public void setRefType(String refType) {
		this.refType = refType;
	}

	public String getAuthors() {
		return authors;
	}

	public void setAuthors(String authors) {
		this.authors = authors;
	}

	public String getTitleYear() {
		return titleYear;
	}

	public void setTitleYear(String titleYear) {
		this.titleYear = titleYear;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getMainTitle() {
		return mainTitle;
	}

	public void setMainTitle(String mainTitle) {
		this.mainTitle = mainTitle;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public String getIssue() {
		return issue;
	}

	public void setIssue(String issue) {
		this.issue = issue;
	}

	public String getPublisherLoc() {
		return publisherLoc;
	}

	public void setPublisherLoc(String publisherLoc) {
		this.publisherLoc = publisherLoc;
	}

	public String getPublisherName() {
		return publisherName;
	}

	public void setPublisherName(String publisherName) {
		this.publisherName = publisherName;
	}

	public String getFirstPage() {
		return firstPage;
	}

	public void setFirstPage(String firstPage) {
		this.firstPage = firstPage;
	}

	public String getLastPage() {
		return lastPage;
	}

	public void setLastPage(String lastPage) {
		this.lastPage = lastPage;
	}

	public String getArticleDoi() {
		return articleDoi;
	}

	public void setArticleDoi(String articleDoi) {
		this.articleDoi = articleDoi;
	}

	public String getArticlePmid() {
		return articlePmid;
	}

	public void setArticlePmid(String articlePmid) {
		this.articlePmid = articlePmid;
	}

	public String getPubmedUrl() {
		return pubmedUrl;
	}

	public void setPubmedUrl(String pubmedUrl) {
		this.pubmedUrl = pubmedUrl;
	}

	public String getCrossrefUrl() {
		return crossrefUrl;
	}

	public void setCrossrefUrl(String crossrefUrl) {
		this.crossrefUrl = crossrefUrl;
	}

	public String getScopusUrl() {
		return scopusUrl;
	}

	public void setScopusUrl(String scopusUrl) {
		this.scopusUrl = scopusUrl;
	}

	public String getReferenceData() {
		return referenceData;
	}

	public void setReferenceData(String referenceData) {
		this.referenceData = referenceData;
	}

	public String getExternalUrl() {
		return externalUrl;
	}

	public void setExternalUrl(String externalUrl) {
		this.externalUrl = externalUrl;
	}

	public String getBibId() {
		return bibId;
	}

	public void setBibId(String bibId) {
		this.bibId = bibId;
	}

	public String getOpenurl() {
		return openurl;
	}

	public void setOpenurl(String openurl) {
		this.openurl = openurl;
	}

	public String getPlainReferenceData() {
		return plainReferenceData;
	}

	public void setPlainReferenceData(String plainReferenceData) {
		this.plainReferenceData = plainReferenceData;
	}

}
