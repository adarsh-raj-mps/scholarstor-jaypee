package com.mps.common.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.mps.journal.model.SupplementaryFileInformation;

public class SubscriptionContent implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 3904223970371895387L;

	private String id;
	private String documentTitle;
	private String documentCode;
	private String documentStatus;
	private String documentType;
	private String accessType;
	private String volume;
	private String edition;
	private String pubYear;
	private String issue;
	private String doi;
	private String isbn;
	private String type;
	private String subject;
	private String speciality;
	private String logo;
	private String author;
	private String contentDescription;
	private String articleAccessUrl;
	private String parentAccessUrl;
	private int startCount;
	private int endCount;
	private Long instituteId;
	private Long userId;
	private String publisherCode;
	private String mainTitle;
	private String ciplaSpeciality;
	private String ciplaCategorySpeciality;
	private String contentType;
	private String journalId;
	private String pageNo;
	private String keywords;
	private String articleId;
	private boolean pdfExist;
	private String imageAbsPath;
	private String folderName;
	private String fileNamePrefix;
	private String licenseType;
	private String articleCitation;
	private String issueTitle;
	private String copyrightStmt;
	private String articleType;
	private String reviewType;
	private String pubCitationType;
	private String pubCitationLogo;
	private String pubCitationId;
	private String pubCitationCode;
	private String pubBaseUrl;
	
	
	private Map<String, String> pubCitationLogoUrls;
	
	private List<SupplementaryFileInformation> supplementaryFileInformation;
	
	public String getImageAbsPath() {
		return imageAbsPath;
	}

	public void setImageAbsPath(String imageAbsPath) {
		this.imageAbsPath = imageAbsPath;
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

	public boolean isPdfExist() {
		return pdfExist;
	}

	public void setPdfExist(boolean pdfExist) {
		this.pdfExist = pdfExist;
	}

	private String userType;

	private String templatePath;

	

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDocumentTitle() {
		return documentTitle;
	}

	public void setDocumentTitle(String documentTitle) {
		this.documentTitle = documentTitle;
	}

	public String getDocumentStatus() {
		return documentStatus;
	}

	public void setDocumentStatus(String documentStatus) {
		this.documentStatus = documentStatus;
	}

	public String getAccessType() {
		return accessType;
	}

	public void setAccessType(String accessType) {
		this.accessType = accessType;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public String getEdition() {
		return edition;
	}

	public void setEdition(String edition) {
		this.edition = edition;
	}

	public String getPubYear() {
		return pubYear;
	}

	public void setPubYear(String pubYear) {
		this.pubYear = pubYear;
	}

	public String getIssue() {
		return issue;
	}

	public void setIssue(String issue) {
		this.issue = issue;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getIsbn() {
		return isbn;
	}

	public List<SupplementaryFileInformation> getSupplementaryFileInformation() {
		return supplementaryFileInformation;
	}

	public void setSupplementaryFileInformation(List<SupplementaryFileInformation> supplementaryFileInformation) {
		this.supplementaryFileInformation = supplementaryFileInformation;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getLogo() {
		return logo;
	}

	public void setLogo(String logo) {
		this.logo = logo;
	}

	public String getDocumentType() {
		return documentType;
	}

	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}

	public String getSpeciality() {
		return speciality;
	}

	public void setSpeciality(String speciality) {
		this.speciality = speciality;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getContentDescription() {
		return contentDescription;
	}

	public void setContentDescription(String contentDescription) {
		this.contentDescription = contentDescription;
	}
	public String getArticleAccessUrl() {
		return articleAccessUrl;
	}

	public void setArticleAccessUrl(String articleAccessUrl) {
		this.articleAccessUrl = articleAccessUrl;
	}
	public int getStartCount() {
		return startCount;
	}

	public void setStartCount(int startCount) {
		this.startCount = startCount;
	}

	public int getEndCount() {
		return endCount;
	}

	public void setEndCount(int endCount) {
		this.endCount = endCount;
	}

	public Long getInstituteId() {
		return instituteId;
	}

	public void setInstituteId(Long instituteId) {
		this.instituteId = instituteId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getDocumentCode() {
		return documentCode;
	}

	public void setDocumentCode(String documentCode) {
		this.documentCode = documentCode;
	}

	public String getParentAccessUrl() {
		return parentAccessUrl;
	}

	public void setParentAccessUrl(String parentAccessUrl) {
		this.parentAccessUrl = parentAccessUrl;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getMainTitle() {
		return mainTitle;
	}

	public void setMainTitle(String mainTitle) {
		this.mainTitle = mainTitle;
	}

	public String getCiplaSpeciality() {
		return ciplaSpeciality;
	}

	public void setCiplaSpeciality(String ciplaSpeciality) {
		this.ciplaSpeciality = ciplaSpeciality;
	}

	public String getCiplaCategorySpeciality() {
		return ciplaCategorySpeciality;
	}

	public void setCiplaCategorySpeciality(String ciplaCategorySpeciality) {
		this.ciplaCategorySpeciality = ciplaCategorySpeciality;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getTemplatePath() {
		return templatePath;
	}

	public void setTemplatePath(String templatePath) {
		this.templatePath = templatePath;
	} 
	
	public String getJournalId() {
		return journalId;
	}

	public void setJournalId(String journalId) {
		this.journalId = journalId;
	}
	
	public String getPageNo() {
		return pageNo;
	}

	public void setPageNo(String pageNo) {
		this.pageNo = pageNo;
	}
	public String getKeywords() {
		return keywords;
	}

	public void setKeywords(String keywords) {
		this.keywords = keywords;
	}
	public String getArticleId() {
		return articleId;
	}

	public void setArticleId(String articleId) {
		this.articleId = articleId;
	}
	

	@Override
	public String toString() {
		return "SubscriptionContent [id=" + id + ", documentTitle=" + documentTitle + ", documentCode=" + documentCode
				+ ", documentStatus=" + documentStatus + ", documentType=" + documentType + ", accessType=" + accessType
				+ ", volume=" + volume + ", edition=" + edition + ", pubYear=" + pubYear + ", issue=" + issue + ", doi="
				+ doi + ", isbn=" + isbn + ", type=" + type + ", subject=" + subject + ", speciality=" + speciality
				+ ", logo=" + logo + ", author=" + author + ", contentDescription=" + contentDescription
				+ ", articleAccessUrl=" + articleAccessUrl + ", parentAccessUrl=" + parentAccessUrl + ", startCount="
				+ startCount + ", endCount=" + endCount + ", instituteId=" + instituteId + ", userId=" + userId
				+ ", publisherCode=" + publisherCode + ", mainTitle=" + mainTitle + ", ciplaSpeciality="
				+ ciplaSpeciality + ", ciplaCategorySpeciality=" + ciplaCategorySpeciality + ", contentType="
				+ contentType + ", journalId=" + journalId + ", pageNo=" + pageNo + ", keywords=" + keywords
				+ ", articleId=" + articleId + ", pdfExist=" + pdfExist + ", imageAbsPath=" + imageAbsPath + ",  folderName=" + folderName
				+ ", fileNamePrefix=" + fileNamePrefix + ", userType=" + userType
				+ ", templatePath=" + templatePath + ", articleCitation=" + articleCitation + ", licenseType=" + licenseType + ", articleType=" + articleType + "]";

}

	public String getArticleCitation() {
		return articleCitation;
	}

	public void setArticleCitation(String articleCitation) {
		this.articleCitation = articleCitation;
	}
	public String getLicenseType() {
		return licenseType;
	}

	public void setLicenseType(String licenseType) {
		this.licenseType = licenseType;
	}
	public String getIssueTitle() {
		return issueTitle;
	}

	public void setIssueTitle(String issueTitle) {
		this.issueTitle = issueTitle;
	}
	public String getCopyrightStmt() {
		return copyrightStmt;
	}

	public void setCopyrightStmt(String copyrightStmt) {
		this.copyrightStmt = copyrightStmt;
	}
	public String getArticleType() {
		return articleType;
	}

	public void setArticleType(String articleType) {
		this.articleType = articleType;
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



}