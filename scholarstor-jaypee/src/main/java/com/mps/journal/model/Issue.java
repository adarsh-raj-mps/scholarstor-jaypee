package com.mps.journal.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Issue implements Serializable {
	
	private static final long serialVersionUID = -9175784041069185435L;

	private Long issueId;
	private String number;
	private String title;
	private String month;
	private String year;
	private String volumeNumber;
	private String current;
	private String coverPageImage;
	private String coverPage;
	private LocalDate publishDate;
	private String formattedPublishDate;
	private boolean showCoverPage;
	private String journalCode;
	private int articleCount;
	private String digitalUrl;
	private String pageNumber;
	private String doi; 
	

	public Long getIssueId() {
		return issueId;
	}

	public void setIssueId(Long issueId) {
		this.issueId = issueId;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getMonth() {
		return month;
	}

	public void setMonth(String month) {
		this.month = month;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public String getVolumeNumber() {
		return volumeNumber;
	}

	public void setVolumeNumber(String volumeNumber) {
		this.volumeNumber = volumeNumber;
	}

	public String getCurrent() {
		return current;
	}

	public void setCurrent(String current) {
		this.current = current;
	}

	public String getCoverPageImage() {
		return coverPageImage;
	}

	public void setCoverPageImage(String coverPageImage) {
		this.coverPageImage = coverPageImage;
	}

	public String getCoverPage() {
		return coverPage;
	}

	public void setCoverPage(String coverPage) {
		this.coverPage = coverPage;
	}

	public LocalDate getPublishDate() {
		return publishDate;
	}

	public void setPublishDate(LocalDate publishDate) {
		this.publishDate = publishDate;
	}

	public String getFormattedPublishDate() {
		return formattedPublishDate;
	}

	public void setFormattedPublishDate(String formattedPublishDate) {
		this.formattedPublishDate = formattedPublishDate;
	}

	public boolean isShowCoverPage() {
		return showCoverPage;
	}

	public void setShowCoverPage(boolean showCoverPage) {
		this.showCoverPage = showCoverPage;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public int getArticleCount() {
		return articleCount;
	}

	public void setArticleCount(int articleCount) {
		this.articleCount = articleCount;
	}

	public String getDigitalUrl() {
		return digitalUrl;
	}

	public void setDigitalUrl(String digitalUrl) {
		this.digitalUrl = digitalUrl;
	}

	public String getPageNumber() {
		return pageNumber;
	}

	public void setPageNumber(String pageNumber) {
		this.pageNumber = pageNumber;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

@Override
public String toString() {
	return "Issue [issueId=" + issueId + ", number=" + number + ", title=" + title + ", month=" + month + ", year="
			+ year + ", volumeNumber=" + volumeNumber + ", current=" + current + ", coverPageImage=" + coverPageImage
			+ ", coverPage=" + coverPage + ", publishDate=" + publishDate + ", formattedPublishDate="
			+ formattedPublishDate + ", showCoverPage=" + showCoverPage + ", journalCode=" + journalCode
			+ ", articleCount=" + articleCount + ", digitalUrl=" + digitalUrl + ", pageNumber=" + pageNumber + ", doi="
			+ doi + "]";
}

}
