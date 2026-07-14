package com.mps.common.model;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mps.journal.model.SupplementaryFileInformation;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchResultDTO implements Serializable {
	private static final long serialVersionUID = -365914037314175710L;
	private long _version_;
	private String id;
	private String doi;
	private String documentType;
	private String publisherCode;
	private String publisherName;
	private String title;
	private String subTitle;
	private String description;
	private String contentType;
	private String documentUrl;
	private String firstPage;
	private String lastPage;
	private String aopDate;
	private String onlinePubDate;
	private String printPubDate;
	private String accessType;
	private String licenseType;
	private String documentStatus;
	private String pubYear;
	private String[] keywords;
	private String[] author;
	private String[] subject;
	private String[] subjectCategory;
	private String documentCode;
	private String documentCodeAlias;
	private String mainTitle;
	private String mainSubTitle;
	private String issn;
	private String eissn;
	private String isbn;
	private String volume;
	private String issue;
	private String[] content;
	private String highlightedContents;
	private String articleAccessUrl;
	private String Edition;
	private String parentAccessUrl;
	private String logo;
	private String type;
	private String journalSubscription; 
	private String articleCitation;
    private String documentTitle; 
	private String reviewType;
	private String pubCitationType;
	private String pubCitationLogo;
	private String pubCitationId;
	private String pubCitationCode;
	private String pubBaseUrl;
	private String copyrightStmt;
	private String contentDescription;
	
	private Map<String, String> pubCitationLogoUrls;
	
	private List<SupplementaryFileInformation> supplementaryFileInformation;

	public String getArticleCitation() {
		return articleCitation;
	}

	public void setArticleCitation(String articleCitation) {
		this.articleCitation = articleCitation;
	}

	private Long articleId; 


	public long get_version_() {
		return _version_;
	}

	public void set_version_(long _version_) {
		this._version_ = _version_;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getDocumentType() {
		return documentType;
	}

	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getPublisherName() {
		return publisherName;
	}

	public void setPublisherName(String publisherName) {
		this.publisherName = publisherName;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getSubTitle() {
		return subTitle;
	}

	public void setSubTitle(String subTitle) {
		this.subTitle = subTitle;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getDocumentUrl() {
		return documentUrl;
	}

	public void setDocumentUrl(String documentUrl) {
		this.documentUrl = documentUrl;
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

	public String getAopDate() {
		return aopDate;
	}

	public void setAopDate(String aopDate) {
		this.aopDate = aopDate;
	}

	public String getOnlinePubDate() {
		return onlinePubDate;
	}

	public void setOnlinePubDate(String onlinePubDate) {
		this.onlinePubDate = onlinePubDate;
	}

	public String getPrintPubDate() {
		return printPubDate;
	}

	public void setPrintPubDate(String printPubDate) {
		this.printPubDate = printPubDate;
	}

	public String getAccessType() {
		return accessType;
	}

	public void setAccessType(String accessType) {
		this.accessType = accessType;
	}

	public String getLicenseType() {
		return licenseType;
	}

	public void setLicenseType(String licenseType) {
		this.licenseType = licenseType;
	}

	public String getDocumentStatus() {
		return documentStatus;
	}

	public void setDocumentStatus(String documentStatus) {
		this.documentStatus = documentStatus;
	}

	public String[] getKeywords() {
		return keywords;
	}

	public void setKeywords(String[] keywords) {
		this.keywords = keywords;
	}

	public String[] getAuthor() {
		return author;
	}

	public void setAuthor(String[] author) {
		this.author = author;
	}

	public String[] getSubject() {
		return subject;
	}

	public void setSubject(String[] subject) {
		this.subject = subject;
	}

	public String getDocumentCode() {
		return documentCode;
	}

	public void setDocumentCode(String documentCode) {
		this.documentCode = documentCode;
	}

	public String getDocumentCodeAlias() {
		return documentCodeAlias;
	}

	public void setDocumentCodeAlias(String documentCodeAlias) {
		this.documentCodeAlias = documentCodeAlias;
	}

	public String getMainTitle() {
		return mainTitle;
	}

	public void setMainTitle(String mainTitle) {
		this.mainTitle = mainTitle;
	}

	public String getMainSubTitle() {
		return mainSubTitle;
	}

	public void setMainSubTitle(String mainSubTitle) {
		this.mainSubTitle = mainSubTitle;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getEissn() {
		return eissn;
	}

	public void setEissn(String eissn) {
		this.eissn = eissn;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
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

	public String[] getContent() {
		return content;
	}

	public void setContent(String[] content) {
		this.content = content;
	}

	public String getHighlightedContents() {
		return highlightedContents;
	}

	public void setHighlightedContents(String highlightedContents) {
		this.highlightedContents = highlightedContents;
	}

	public String getArticleAccessUrl() {
		return articleAccessUrl;
	}

	public void setArticleAccessUrl(String articleAccessUrl) {
		this.articleAccessUrl = articleAccessUrl;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String[] getSubjectCategory() {
		return subjectCategory;
	}

	public void setSubjectCategory(String[] subjectCategory) {
		this.subjectCategory = subjectCategory;
	}

	public String getPubYear() {
		return pubYear;
	}

	public void setPubYear(String pubYear) {
		this.pubYear = pubYear;
	}

	public String getParentAccessUrl() {
		return parentAccessUrl;
	}

	public void setParentAccessUrl(String parentAccessUrl) {
		this.parentAccessUrl = parentAccessUrl;
	}

	public String getEdition() {
		return Edition;
	}

	public void setEdition(String edition) {
		Edition = edition;
	}

	public String getLogo() {
		return logo;
	}

	public void setLogo(String logo) {
		this.logo = logo;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getJournalSubscription() {
		return journalSubscription;
	}

	public void setJournalSubscription(String journalSubscription) {
		this.journalSubscription = journalSubscription;
	}

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}
	public String getDocumentTitle() {
		return documentTitle;
	}

	public void setDocumentTitle(String documentTitle) {
		this.documentTitle = documentTitle;
	}
	public String getReviewType() {
		return reviewType;
	}

	public void setReviewType(String reviewType) {
		this.reviewType = reviewType;
	}
	public String getPubCitationType() {
		return pubCitationType;
	}

	public void setPubCitationType(String pubCitationType) {
		this.pubCitationType = pubCitationType;
	}

	public String getPubCitationLogo() {
		return pubCitationLogo;
	}

	public void setPubCitationLogo(String pubCitationLogo) {
		this.pubCitationLogo = pubCitationLogo;
	}
	

	public String getPubCitationId() {
		return pubCitationId;
	}

	public void setPubCitationId(String pubCitationId) {
		this.pubCitationId = pubCitationId;
	}

	public String getPubCitationCode() {
		return pubCitationCode;
	}

	public void setPubCitationCode(String pubCitationCode) {
		this.pubCitationCode = pubCitationCode;
	}

	public String getPubBaseUrl() {
		return pubBaseUrl;
	}

	public void setPubBaseUrl(String pubBaseUrl) {
		this.pubBaseUrl = pubBaseUrl;
	}

	public Map<String, String> getPubCitationLogoUrls() {
		return pubCitationLogoUrls;
	}

	public void setPubCitationLogoUrls(Map<String, String> pubCitationLogoUrls) {
		this.pubCitationLogoUrls = pubCitationLogoUrls;
	}
	
	public List<SupplementaryFileInformation> getSupplementaryFileInformation() {
		return supplementaryFileInformation;
	}

	public void setSupplementaryFileInformation(List<SupplementaryFileInformation> supplementaryFileInformation) {
		this.supplementaryFileInformation = supplementaryFileInformation;
	}
	
	public String getCopyrightStmt() {
	    return copyrightStmt;
	}

	public void setCopyrightStmt(String copyrightStmt) {
	    this.copyrightStmt = copyrightStmt;
	}
	
	public String getContentDescription() {
	    return contentDescription;
	}

	public void setContentDescription(String contentDescription) {
	    this.contentDescription = contentDescription;
	}

	@Override
	public String toString() {
		return "SearchResultDTO [_version_=" + _version_ + ", id=" + id + ", doi=" + doi + ", documentType="
				+ documentType + ", publisherCode=" + publisherCode + ", publisherName=" + publisherName + ", title="
				+ title + ", subTitle=" + subTitle + ", description=" + description + ", contentType=" + contentType
				+ ", documentUrl=" + documentUrl + ", firstPage=" + firstPage + ", lastPage=" + lastPage + ", aopDate="
				+ aopDate + ", onlinePubDate=" + onlinePubDate + ", printPubDate=" + printPubDate + ", accessType="
				+ accessType + ", licenseType=" + licenseType + ", documentStatus=" + documentStatus + ", pubYear="
				+ pubYear + ", keywords=" + Arrays.toString(keywords) + ", author=" + Arrays.toString(author)
				+ ", subject=" + Arrays.toString(subject) + ", subjectCategory=" + Arrays.toString(subjectCategory)
				+ ", documentCode=" + documentCode + ", documentCodeAlias=" + documentCodeAlias + ", mainTitle="
				+ mainTitle + ", mainSubTitle=" + mainSubTitle + ", issn=" + issn + ", eissn=" + eissn + ", isbn="
				+ isbn + ", volume=" + volume + ", issue=" + issue + ", content=" + Arrays.toString(content)
				+ ", highlightedContents=" + highlightedContents + ", articleAccessUrl=" + articleAccessUrl
				+ ", Edition=" + Edition + ", parentAccessUrl=" + parentAccessUrl + ", logo=" + logo + ", type=" + type
				+ ", journalSubscription=" + journalSubscription + ", articleCitation=" + articleCitation
				+ ", articleId=" + articleId + ", documentTitle=" + documentTitle + ", reviewType=" + reviewType 
				+", copyrightStmt=" + copyrightStmt +", contentDescription=" + contentDescription +
 "]";
	}

	
}
