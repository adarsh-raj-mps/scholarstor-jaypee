package com.mps.common.model;

import java.io.Serializable;

public class FavouriteDTO implements Serializable {

	private static final long serialVersionUID = -544665320890083858L;

	private long userId;
	private long publisherId;
	private long favouriteTypeId;
	private String favouriteType;
	private String favouriteTitle;
	private String isbn;
	private String issn;
	private String journalCode;
	private String videoType;
	private long bookId;

	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(long publisherId) {
		this.publisherId = publisherId;
	}

	public long getFavouriteTypeId() {
		return favouriteTypeId;
	}

	public void setFavouriteTypeId(long favouriteTypeId) {
		this.favouriteTypeId = favouriteTypeId;
	}

	public String getFavouriteType() {
		return favouriteType;
	}

	public void setFavouriteType(String favouriteType) {
		this.favouriteType = favouriteType;
	}

	public String getFavouriteTitle() {
		return favouriteTitle;
	}

	public void setFavouriteTitle(String favouriteTitle) {
		this.favouriteTitle = favouriteTitle;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getVideoType() {
		return videoType;
	}

	public void setVideoType(String videoType) {
		this.videoType = videoType;
	}

	public long getBookId() {
		return bookId;
	}

	public void setBookId(long bookId) {
		this.bookId = bookId;
	}

}
