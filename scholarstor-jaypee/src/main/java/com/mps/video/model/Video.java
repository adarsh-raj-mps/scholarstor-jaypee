package com.mps.video.model;

import java.io.Serializable;


public class Video implements Serializable {
	
	private static final long serialVersionUID = -821040655098799668L;
	

	private Long videoId;
	private String publisherCode;
	private String title;
	private String fileName;
	private String thumbnailName;
	private Long fileSize;
	private String displayFileSize;
	private String description;
	private String authors;
	private String isbn;
	private String bookTitle;
	private String bookContributors;
	private String accessType;
	private String isFavourite;
	private String subjects;
	private String category;
	private int count;
	private String issueNumber;
	private String volumeNumber;
	private String doi;
	private String journalTitle;
	private String journalCode;
	private String contentType;
	private String mainTitleUrl;
	private String downloadable;
	
	/*
	 * public String ignoreSpecialChar(String html) { html =
	 * html.replaceAll("[^'.,:a-zA-Z0-9\\s+]", ""); return html; }
	 */
	
	public Long getVideoId() {
		return videoId;
	}

	public void setVideoId(Long videoId) {
		this.videoId = videoId;
	}

	public String getTitle() {
		//title=ignoreSpecialChar(title);	 
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getThumbnailName() {
		return thumbnailName;
	}

	public void setThumbnailName(String thumbnailName) {
		this.thumbnailName = thumbnailName;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}

	public String getDisplayFileSize() {
		return displayFileSize;
	}

	public void setDisplayFileSize(String displayFileSize) {
		this.displayFileSize = displayFileSize;
	}

	public String getDescription() {	
		 //description=ignoreSpecialChar(description);	
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getAuthors() {
		//authors=ignoreSpecialChar(authors);
		return authors;
	}

	public void setAuthors(String authors) {
		this.authors = authors;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getBookTitle() {
		return bookTitle;
	}

	public void setBookTitle(String bookTitle) {
		this.bookTitle = bookTitle;
	}

	public String getBookContributors() {
		return bookContributors;
	}

	public void setBookContributors(String bookContributors) {
		this.bookContributors = bookContributors;
	}

	public String getAccessType() {
		return accessType;
	}

	public void setAccessType(String accessType) {
		this.accessType = accessType;
	}

	public String getIsFavourite() {
		return isFavourite;
	}

	public void setIsFavourite(String isFavourite) {
		this.isFavourite = isFavourite;
	}

	public String getSubjects() {
		return subjects;
	}

	public void setSubjects(String subjects) {
		this.subjects = subjects;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public String getIssueNumber() {
		return issueNumber;
	}

	public void setIssueNumber(String issueNumber) {
		this.issueNumber = issueNumber;
	}

	public String getVolumeNumber() {
		return volumeNumber;
	}

	public void setVolumeNumber(String volumeNumber) {
		this.volumeNumber = volumeNumber;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getJournalTitle() {
		return journalTitle;
	}

	public void setJournalTitle(String journalTitle) {
		this.journalTitle = journalTitle;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getMainTitleUrl() {
		return mainTitleUrl;
	}

	public void setMainTitleUrl(String mainTitleUrl) {
		this.mainTitleUrl = mainTitleUrl;
	}

	public String getDownloadable() {
		return downloadable;
	}

	public void setDownloadable(String downloadable) {
		this.downloadable = downloadable;
	}

}
