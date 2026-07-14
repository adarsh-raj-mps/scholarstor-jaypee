package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

public class CitationDTO implements Serializable {
	private static final long serialVersionUID = 991204313187305501L;

	private String publisherName;
	private Long mainId;
	private Long artifactId;
	private String artifactDoi;
	private String artifactTitle;
	private List<Author> artifactAuthor;
	private List<Contributor> mainContributors;
	private String title;
	private String volume;
	private String issueNumber;
	private String issnISBN;
	private String publicationYear;
	private LocalDate publicationDate;
	private String firstPage;
	private String lastPage;
	private String journalShortName;

	public String getPublisherName() {
		return publisherName;
	}

	public void setPublisherName(String publisherName) {
		this.publisherName = publisherName;
	}

	public Long getMainId() {
		return mainId;
	}

	public void setMainId(Long mainId) {
		this.mainId = mainId;
	}

	public Long getArtifactId() {
		return artifactId;
	}

	public void setArtifactId(Long artifactId) {
		this.artifactId = artifactId;
	}

	public String getArtifactDoi() {
		return artifactDoi;
	}

	public void setArtifactDoi(String artifactDoi) {
		this.artifactDoi = artifactDoi;
	}

	public String getArtifactTitle() {
		return artifactTitle;
	}

	public void setArtifactTitle(String artifactTitle) {
		this.artifactTitle = artifactTitle;
	}

	public List<Author> getArtifactAuthor() {
		return artifactAuthor;
	}

	public void setArtifactAuthor(List<Author> artifactAuthor) {
		this.artifactAuthor = artifactAuthor;
	}

	public List<Contributor> getMainContributors() {
		return mainContributors;
	}

	public void setMainContributors(List<Contributor> mainContributors) {
		this.mainContributors = mainContributors;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public String getIssueNumber() {
		return issueNumber;
	}

	public void setIssueNumber(String issueNumber) {
		this.issueNumber = issueNumber;
	}

	public String getIssnISBN() {
		return issnISBN;
	}

	public void setIssnISBN(String issnISBN) {
		this.issnISBN = issnISBN;
	}

	public String getPublicationYear() {
		return publicationYear;
	}

	public void setPublicationYear(String publicationYear) {
		this.publicationYear = publicationYear;
	}

	public LocalDate getPublicationDate() {
		return publicationDate;
	}

	public void setPublicationDate(LocalDate publicationDate) {
		this.publicationDate = publicationDate;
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

	public String getJournalShortName() {
		return journalShortName;
	}

	public void setJournalShortName(String journalShortName) {
		this.journalShortName = journalShortName;
	}

}
