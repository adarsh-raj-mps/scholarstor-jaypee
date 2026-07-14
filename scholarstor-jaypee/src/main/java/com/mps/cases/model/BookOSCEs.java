package com.mps.cases.model;

import java.io.Serializable;

public class BookOSCEs implements Serializable {
	private static final long serialVersionUID = 3074566262961625940L;

	private Long oscesId;
	private String publisherCode;
	private String title;
	private String fileName;
	private String authors;
	private String isbn;
	private String bookTitle;
	private String accessType;
	private String[] keywords;
	private String description;
	private String isFavourite;
	private String contributors;
	private String bookSubjects;
	private Long bookId;
	public Long getOscesId() {
		return oscesId;
	}
	public void setOscesId(Long oscesId) {
		this.oscesId = oscesId;
	}
	public String getPublisherCode() {
		return publisherCode;
	}
	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}
	public String getTitle() {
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
	public String getAuthors() {
		return authors;
	}
	public void setAuthors(String authors) {
		this.authors = authors;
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
	public String getAccessType() {
		return accessType;
	}
	public void setAccessType(String accessType) {
		this.accessType = accessType;
	}
	public String[] getKeywords() {
		return keywords;
	}
	public void setKeywords(String[] keywords) {
		this.keywords = keywords;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getIsFavourite() {
		return isFavourite;
	}
	public void setIsFavourite(String isFavourite) {
		this.isFavourite = isFavourite;
	}
	public String getContributors() {
		return contributors;
	}
	public void setContributors(String contributors) {
		this.contributors = contributors;
	}
	public String getBookSubjects() {
		return bookSubjects;
	}
	public void setBookSubjects(String bookSubjects) {
		this.bookSubjects = bookSubjects;
	}
	public Long getBookId() {
		return bookId;
	}
	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	


}

