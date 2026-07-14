package com.mps.journal.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import com.mps.common.Constants;
import com.mps.common.enums.ArtifactType;
import com.mps.common.model.GenericArtifact;
import com.mps.common.model.Society;

public class Journal implements Serializable {
	private static final long serialVersionUID = -425979126295363085L;

	private long publisherId;
	private String publisherCode;
	private String publisherName;
	private Long journalId;
	private String journalCode;
	private String journalCodeAlias;
	private String journalDOI;
	private String journalTitle;
	private String journalSubTitle;
	private String journalLogo;
	private String journalType;
	private String subsType;
	private List<Society> societyList;
	private String societyTitle;
	private String journalSubjects;
	private Integer journalSubjectId;
	private String journalSubject;
	private String journalSubjectName;
	private List<Article> articleList;
	private String issn;
	private String eissn;
	private String volume;
	private String number;
	private String journalDescription;
	private String journalCoverPage;
	private String issueDescription;
	private String issueCoverPage;
	private String description;
	private Long issueId;
	private String issueTitle;
	private String startPage;
	private String endPage;
	private String license;
	private String licenseURL;
	private String noOfIssues;
	private String accessType;
	private String featured;
	private String editorInChiefList;
	private String volumeYear;
	private LocalDate issuePublishDate;
	private String journalUrl;
	private String readerShip;
	private String rating;
	private String licenseLogo;
	private int count;
	private String InstListPrice;
	private String speciality;
	private String isFavourite;
	private int popupTimer;
	private String urlLink;
    private String journal_short_name;
    private String journal_banner;
    private String journal_banner_text;
    private String journal_banner_title;
    private String journal_banner_url;
	private String lens_url;
	private Integer citation_count;

	public String getIsFavourite() {
		return isFavourite;
	}

	public void setIsFavourite(String isFavourite) {
		this.isFavourite = isFavourite;
	}

	public String getStartPage() {
		return startPage;
	}

	public void setStartPage(String startPage) {
		this.startPage = startPage;
	}

	public String getEndPage() {
		return endPage;
	}

	public void setEndPage(String endPage) {
		this.endPage = endPage;
	}

	public String getJournalLogo() {
		return journalLogo;
	}

	public void setJournalLogo(String journalLogo) {
		this.journalLogo = journalLogo;
	}

	public String getJournalType() {
		return journalType;
	}

	public void setJournalType(String journalType) {
		this.journalType = journalType;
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

	public String getJournalDOI() {
		return journalDOI;
	}

	public void setJournalDOI(String journalDOI) {
		this.journalDOI = journalDOI;
	}

	public Long getIssueId() {
		return issueId;
	}

	public void setIssueId(Long issueId) {
		this.issueId = issueId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getJournalDescription() {
		return journalDescription;
	}

	public void setJournalDescription(String journalDescription) {
		this.journalDescription = journalDescription;
	}

	public String getJournalCoverPage() {
		return journalCoverPage;
	}

	public void setJournalCoverPage(String journalCoverPage) {
		this.journalCoverPage = journalCoverPage;
	}

	public String getIssueTitle() {
		return issueTitle;
	}

	public void setIssueTitle(String issueTitle) {
		this.issueTitle = issueTitle;
	}

	public String getIssueDescription() {
		return issueDescription;
	}

	public void setIssueDescription(String issueDescription) {
		this.issueDescription = issueDescription;
	}

	public String getIssueCoverPage() {
		return issueCoverPage;
	}

	public void setIssueCoverPage(String issueCoverPage) {
		this.issueCoverPage = issueCoverPage;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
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

	public String getJournalTitle() {
		return journalTitle;
	}

	public void setJournalTitle(String journalTitle) {
		this.journalTitle = journalTitle;
	}

	public String getJournalSubTitle() {
		return journalSubTitle;
	}

	public void setJournalSubTitle(String journalSubTitle) {
		this.journalSubTitle = journalSubTitle;
	}

	public List<Society> getSocietyList() {
		return societyList;
	}

	public void setSocietyList(List<Society> societyList) {
		this.societyList = societyList;
	}

	public String getSocietyTitle() {
		return societyTitle;
	}

	public String getJournalSubjects() {
		return journalSubjects;
	}

	public void setJournalSubjects(String journalSubjects) {
		this.journalSubjects = journalSubjects;
	}

	public void setSocietyTitle(String societyTitle) {
		this.societyTitle = societyTitle;
	}

	public List<Article> getArticleList() {
		return articleList;
	}

	public void setArticleList(List<Article> articleList) {
		this.articleList = articleList;
	}

	public String getSubsType() {
		return subsType;
	}

	public void setSubsType(String subsType) {
		this.subsType = subsType;
	}

	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(long publisherId) {
		this.publisherId = publisherId;
	}

	public String getLicense() {
		return license;
	}

	public void setLicense(String license) {
		this.license = license;
	}

	public String getLicenseLogo() {
		return licenseLogo;
	}

	public void setLicenseLogo(String licenseLogo) {
		this.licenseLogo = licenseLogo;
	}

	public String getLicenseURL() {
		return licenseURL;
	}

	public void setLicenseURL(String licenseURL) {
		this.licenseURL = licenseURL;
	}

	public String getNoOfIssues() {
		return noOfIssues;
	}

	public void setNoOfIssues(String noOfIssues) {
		this.noOfIssues = noOfIssues;
	}

	public String getAccessType() {
		return accessType;
	}

	public void setAccessType(String accessType) {
		this.accessType = accessType;
	}

	public String getFeatured() {
		return featured;
	}

	public void setFeatured(String featured) {
		this.featured = featured;
	}

	public Integer getJournalSubjectId() {
		return journalSubjectId;
	}

	public void setJournalSubjectId(Integer journalSubjectId) {
		this.journalSubjectId = journalSubjectId;
	}

	public String getJournalSubject() {
		return journalSubject;
	}

	public void setJournalSubject(String journalSubject) {
		this.journalSubject = journalSubject;
	}

	public String getJournalSubjectName() {
		return journalSubjectName;
	}

	public void setJournalSubjectName(String journalSubjectName) {
		this.journalSubjectName = journalSubjectName;
	}

	public static GenericArtifact journalToArtifact(Journal journal) {
		GenericArtifact recentArtifact = new GenericArtifact();
		if (Constants.PUB_TYPE_JOURNAL.equals(journal.getJournalType())) {
			recentArtifact.setArtifactType(ArtifactType.JOURNAL.toString());
		} else {
			recentArtifact.setArtifactType(ArtifactType.PROCEEDING.toString());
		}
		recentArtifact.setArtifactId(journal.getJournalId());
		recentArtifact.setArtifactCode(journal.getJournalCode());
		recentArtifact.setArtifactTitle(journal.getJournalTitle());
		recentArtifact.setArtifactSubTitle(journal.getJournalSubTitle());
		recentArtifact.setArtifactLogo(journal.getJournalLogo());
		recentArtifact.setArtifactAccessType(journal.getAccessType());
		recentArtifact.setFeatured(journal.getFeatured());
		recentArtifact.setContributers(journal.getEditorInChiefList());
		recentArtifact.setArtifactUrl(journal.getJournalUrl());
		return recentArtifact;
	}

	public String getEditorInChiefList() {
		return editorInChiefList;
	}

	public void setEditorInChiefList(String editorInChiefList) {
		this.editorInChiefList = editorInChiefList;
	}

	public String getVolumeYear() {
		return volumeYear;
	}

	public void setVolumeYear(String volumeYear) {
		this.volumeYear = volumeYear;
	}

	public LocalDate getIssuePublishDate() {
		return issuePublishDate;
	}

	public void setIssuePublishDate(LocalDate issuePublishDate) {
		this.issuePublishDate = issuePublishDate;
	}

	public String getJournalUrl() {
		return journalUrl;
	}

	public void setJournalUrl(String journalUrl) {
		this.journalUrl = journalUrl;
	}

	public String getReaderShip() {
		return readerShip;
	}

	public void setReaderShip(String readerShip) {
		this.readerShip = readerShip;
	}

	public String getRating() {
		return rating;
	}

	public void setRating(String rating) {
		this.rating = rating;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public String getInstListPrice() {
		return InstListPrice;
	}

	public void setInstListPrice(String instListPrice) {
		InstListPrice = instListPrice;
	}

	public String getSpeciality() {
		return speciality;
	}

	public void setSpeciality(String speciality) {
		this.speciality = speciality;
	}

	public int getPopupTimer() {
		return popupTimer;
	}

	public void setPopupTimer(int popupTimer) {
		this.popupTimer = popupTimer;
	}

	public String getUrlLink() {
		return urlLink;
	}

	public void setUrlLink(String urlLink) {
		this.urlLink = urlLink;
	}

	public String getJournal_short_name() {
		return journal_short_name;
	}

	public void setJournal_short_name(String journal_short_name) {
		this.journal_short_name = journal_short_name;
	}

	public String getJournal_banner() {
		return journal_banner;
	}

	public void setJournal_banner(String journal_banner) {
		this.journal_banner = journal_banner;
	}

	public String getJournal_banner_text() {
		return journal_banner_text;
	}

	public void setJournal_banner_text(String journal_banner_text) {
		this.journal_banner_text = journal_banner_text;
	}

	public String getJournal_banner_title() {
		return journal_banner_title;
	}

	public void setJournal_banner_title(String journal_banner_title) {
		this.journal_banner_title = journal_banner_title;
	}

	public String getJournal_banner_url() {
		return journal_banner_url;
	}

	public void setJournal_banner_url(String journal_banner_url) {
		this.journal_banner_url = journal_banner_url;
	}
//	JAYP-338
	/**
	 * @return the lens_url
	 */
	public String getLens_url() {
		return lens_url;
	}
//	JAYP-338
	/**
	 * @param lens_url the lens_url to set
	 */
	public void setLens_url(String lens_url) {
		this.lens_url = lens_url;
	}
	
	public Integer getCitation_count() {
		return citation_count;
	}

	public void setCitation_count(Integer citation_count) {
		this.citation_count = citation_count;
	}

}
