package com.mps.book.model;

import java.io.Serializable;

public class BookNameInfo implements Serializable {
	private static final long serialVersionUID = -8534554764235129438L;

	private Long publisherId;
	private String publisherCode;
	private Long bookId;
	private String isbn;
	private String bookTitle;
	private String bookLogoPath;

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long journalId) {
		this.bookId = journalId;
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

	public String getBookLogoPath() {
		return bookLogoPath;
	}

	public void setBookLogoPath(String bookLogoPath) {
		this.bookLogoPath = bookLogoPath;
	}
}
