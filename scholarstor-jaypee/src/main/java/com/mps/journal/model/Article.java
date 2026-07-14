package com.mps.journal.model;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import com.mps.common.model.LabelValue;

public class Article implements Serializable {

	private static final long serialVersionUID = -239600159498273253L;
	
	private String publisherCode;
	private Long articleId;
	private String articleDoi;
	private String title;
	private String receivedDate;
	private String acceptedDate;
	private String aopDate;
	private String pubDate;
	private String onlinePubDate;
	private String subtitle;
	private String articlePmid;
	private String copyrightStmt;
	private String copyrightYear;
	private String firstPage;
	private String lastPage;
	private int page;
	private String[] authors;
	private String articleAccessType;
	private String xmlExists;
	private String licenseType;
	private String licenseTypeUrl;
	private String imageAbsPath;
	private String fundingData;
	private String fundingDataUrl;
	private String articleType;
	private String[] keywords;
	private String abstractData;
	private String relatedDoi;
	private String articleUrl;
	private List<LabelValue> keywordList;
	private LabelValue subject;
	private String[] subjects;
	private String articleAccessUrl;
	private String folderName;
	private String fileNamePrefix;
	private Long journalId;
	private String jTitle;
	private String journalCode;
	private String jCodeAlias;
	private int artVolume;
	private Long issueId;
	private String issueNumber;
	private String volYear;
	private String issueMonth;
	private String issueTitle;
	private String articleCitation;
	private boolean pdfExist;
	private String displayTitle;
	private String journalUrl;
	private int count;
	private String[] affiliations;
	private String downloadable;
	private String accessible;
	private String articleKeywords;
	private List<ArticleRefData> referenceData;
	
	/*
	 * public String ignoreSpecialChar(String html) { html =
	 * html.replaceAll("[^'.,:a-zA-Z0-9\\s+]",""); return html; }
	 */
	
	@Override
	public String toString() {
		return "Article [publisherCode=" + publisherCode + ", articleId=" + articleId + ", articleDoi=" + articleDoi
				+ ", title=" + title + ", receivedDate=" + receivedDate + ", acceptedDate=" + acceptedDate
				+ ", aopDate=" + aopDate + ", pubDate=" + pubDate + ", onlinePubDate=" + onlinePubDate + ", subtitle="
				+ subtitle + ", articlePmid=" + articlePmid + ", copyrightStmt=" + copyrightStmt + ", copyrightYear="
				+ copyrightYear + ", firstPage=" + firstPage + ", lastPage=" + lastPage + ", page=" + page
				+ ", authors=" + Arrays.toString(authors) + ", articleAccessType=" + articleAccessType + ", xmlExists="
				+ xmlExists + ", licenseType=" + licenseType + ", licenseTypeUrl=" + licenseTypeUrl + ", imageAbsPath="
				+ imageAbsPath + ", fundingData=" + fundingData + ", fundingDataUrl=" + fundingDataUrl
				+ ", articleType=" + articleType + ", keywords=" + Arrays.toString(keywords) + ", abstractData="
				+ abstractData + ", relatedDoi=" + relatedDoi + ", articleUrl=" + articleUrl + ", keywordList="
				+ keywordList + ", subject=" + subject + ", subjects=" + Arrays.toString(subjects)
				+ ", articleAccessUrl=" + articleAccessUrl + ", folderName=" + folderName + ", fileNamePrefix="
				+ fileNamePrefix + ", journalId=" + journalId + ", jTitle=" + jTitle + ", journalCode=" + journalCode
				+ ", jCodeAlias=" + jCodeAlias + ", artVolume=" + artVolume + ", issueId=" + issueId + ", issueNumber="
				+ issueNumber + ", volYear=" + volYear + ", issueMonth=" + issueMonth + ", issueTitle=" + issueTitle
				+ ", articleCitation=" + articleCitation + ", pdfExist=" + pdfExist + ", displayTitle=" + displayTitle
				+ ", journalUrl=" + journalUrl + ", referenceData=" + referenceData + ", count=" + count + ", affiliations=" + Arrays.toString(affiliations)
				+ "]";
	}

	public String getIssueNumber() {
		return issueNumber;
	}

	public void setIssueNumber(String issueNumber) {
		this.issueNumber = issueNumber;
	}

	public String getjTitle() {
		return jTitle;
	}

	public void setjTitle(String jTitle) {
		this.jTitle = jTitle;
	}

	public String[] getAuthors() {
		return authors;
	}

	public void setAuthors(String[] authors) {
		this.authors = authors;
	}

	public int getPage() {
		return page;
	}

	public void setPage(int page) {
		this.page = page;
	}

	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getPubDate() {
		return pubDate;
	}

	public void setPubDate(String pubDate) {
		this.pubDate = pubDate;
	}

	public String getOnlinePubDate() {
		return onlinePubDate;
	}

	public void setOnlinePubDate(String onlinePubDate) {
		this.onlinePubDate = onlinePubDate;
	}

	public String getArticleDoi() {
		return articleDoi;
	}

	public void setArticleDoi(String articleDoi) {
		this.articleDoi = articleDoi;
	}

	public int getArtVolume() {
		return artVolume;
	}

	public void setArtVolume(int artVolume) {
		this.artVolume = artVolume;
	}

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getSubtitle() {
		return subtitle;
	}

	public void setSubtitle(String subtitle) {
		this.subtitle = subtitle;
	}

	public Long getIssueId() {
		return issueId;
	}

	public void setIssueId(Long issueId) {
		this.issueId = issueId;
	}

	public String getArticlePmid() {
		return articlePmid;
	}

	public void setArticlePmid(String articlePmid) {
		this.articlePmid = articlePmid;
	}

	public String getCopyrightStmt() {
		return copyrightStmt;
	}

	public void setCopyrightStmt(String copyrightStmt) {
		this.copyrightStmt = copyrightStmt;
	}

	public String getCopyrightYear() {
		return copyrightYear;
	}

	public void setCopyrightYear(String copyrightYear) {
		this.copyrightYear = copyrightYear;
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

	public String getReceivedDate() {
		return receivedDate;
	}

	public void setReceivedDate(String receivedDate) {
		this.receivedDate = receivedDate;
	}

	public String getAcceptedDate() {
		return acceptedDate;
	}

	public void setAcceptedDate(String acceptedDate) {
		this.acceptedDate = acceptedDate;
	}

	public String getArticleAccessType() {
		return articleAccessType;
	}

	public void setArticleAccessType(String articleAccessType) {
		this.articleAccessType = articleAccessType;
	}

	public String getXmlExists() {
		return xmlExists;
	}

	public void setXmlExists(String xmlExists) {
		this.xmlExists = xmlExists;
	}

	public String getImageAbsPath() {
		return imageAbsPath;
	}

	public void setImageAbsPath(String imageAbsPath) {
		this.imageAbsPath = imageAbsPath;
	}

	public String getFundingData() {
		return fundingData;
	}

	public void setFundingData(String fundingData) {
		this.fundingData = fundingData;
	}

	public String getFundingDataUrl() {
		return fundingDataUrl;
	}

	public void setFundingDataUrl(String fundingDataUrl) {
		this.fundingDataUrl = fundingDataUrl;
	}

	public void setArticleType(String articleTypeId) {
		this.articleType = articleTypeId;
	}

	public String getArticleType() {
		return articleType;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String[] getKeywords() {
		if (keywords != null) {
			return Arrays.copyOf(keywords, keywords.length);
		} else {
			return new String[0];
		}
	}

	public void setKeywords(String[] keywords) {
		this.keywords = Arrays.copyOf(keywords, keywords.length);
	}

	public String getLicenseType() {
		return licenseType;
	}

	public void setLicenseType(String licenseType) {
		this.licenseType = licenseType;
	}

	public String getLicenseTypeUrl() {
		return licenseTypeUrl;
	}

	public void setLicenseTypeUrl(String licenseTypeUrl) {
		this.licenseTypeUrl = licenseTypeUrl;
	}

	public String getAbstractData() {
		return abstractData;		       
	}

	public void setAbstractData(String abstractData) {
		this.abstractData = abstractData;
	}

	public String getRelatedDoi() {
		return relatedDoi;
	}

	public void setRelatedDoi(String relatedDoi) {
		this.relatedDoi = relatedDoi;
	}

	public String getArticleUrl() {
		return articleUrl;
	}

	public void setArticleUrl(String articleUrl) {
		this.articleUrl = articleUrl;
	}

	public List<LabelValue> getKeywordList() {
		return keywordList;
	}

	public void setKeywordList(List<LabelValue> keywordList) {
		this.keywordList = keywordList;
	}

	public LabelValue getSubject() {
		return subject;
	}

	public void setSubject(LabelValue subject) {
		this.subject = subject;
	}

	public String[] getSubjects() {
		return subjects;
	}

	public void setSubjects(String[] subjects) {
		this.subjects = subjects;
	}

	public String getjCodeAlias() {
		return jCodeAlias;
	}

	public void setjCodeAlias(String jCodeAlias) {
		this.jCodeAlias = jCodeAlias;
	}

	public String getArticleAccessUrl() {
		return articleAccessUrl;
	}

	public void setArticleAccessUrl(String articleAccessUrl) {
		this.articleAccessUrl = articleAccessUrl;
	}

	public String getAopDate() {
		return aopDate;
	}

	public void setAopDate(String createdDate) {
		this.aopDate = createdDate;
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

	public String getArticleCitation() {
		return articleCitation;
	}

	public void setArticleCitation(String articleCitation) {
		this.articleCitation = articleCitation;
	}

	public boolean isPdfExist() {
		return pdfExist;
	}

	public void setPdfExist(boolean pdfExist) {
		this.pdfExist = pdfExist;
	}

	public String getDisplayTitle() {
		return displayTitle;
	}

	public void setDisplayTitle(String displayTitle) {
		this.displayTitle = displayTitle;
	}
	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public String getVolYear() {
		return volYear;
	}

	public void setVolYear(String volYear) {
		this.volYear = volYear;
	}

	public String getIssueMonth() {
		return issueMonth;
	}

	public void setIssueMonth(String issueMonth) {
		this.issueMonth = issueMonth;
	}

	public String getIssueTitle() {
		return issueTitle;
	}

	public void setIssueTitle(String issueTitle) {
		this.issueTitle = issueTitle;
	}

	public String getJournalUrl() {
		return journalUrl;
	}

	public void setJournalUrl(String journalUrl) {
		this.journalUrl = journalUrl;
	}

	public String[] getAffiliations() {
		return affiliations;
	}

	public void setAffiliations(String[] affiliations) {
		this.affiliations = affiliations;
	}

	public String getDownloadable() {
		return downloadable;
	}

	public void setDownloadable(String downloadable) {
		this.downloadable = downloadable;
	}

	public String getAccessible() {
		return accessible;
	}

	public void setAccessible(String accessible) {
		this.accessible = accessible;
	}

	public String getArticleKeywords() {
		return articleKeywords;
	}

	public void setArticleKeywords(String articleKeywords) {
		this.articleKeywords = articleKeywords;
	}

	public List<ArticleRefData> getReferenceData() {
		return referenceData;
	}

	public void setReferenceData(List<ArticleRefData> articleRefDataList) {
		this.referenceData = articleRefDataList;
	}

}
