package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDate;

public class NewsFeature implements Serializable {
	private static final long serialVersionUID = 6491412804552643522L;
	private int newsFeatureId;
	private String typeId;
	private String publisherId;
	private String journalId;
	private String title;
	private String imageName;
	private String imageURL;
	private String description;
	private String url;
	private String publishIn;
	private LocalDate publishedDate;
	private String showDate;
	private String author;
	private int newsRating;
	private int newsReview;
	private String journalName;
	private String newsUrlDate;
	private String pressRoom;

	public int getNewsFeatureId() {
		return newsFeatureId;
	}

	public void setNewsFeatureId(int newsFeatureId) {
		this.newsFeatureId = newsFeatureId;
	}

	public String getTypeId() {
		return typeId;
	}

	public void setTypeId(String typeId) {
		this.typeId = typeId;
	}

	public String getJournalId() {
		return journalId;
	}

	public void setJournalId(String journalId) {
		this.journalId = journalId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getImage() {
		return imageName;
	}

	public void setImage(String image) {
		this.imageName = image;
	}

	public String getImageURL() {
		return imageURL;
	}

	public void setImageURL(String imageURL) {
		this.imageURL = imageURL;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getPublishat() {
		return publishIn;
	}

	public void setPublishat(String publishat) {
		this.publishIn = publishat;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public int getNewsRating() {
		return newsRating;
	}

	public void setNewsRating(int newsRating) {
		this.newsRating = newsRating;
	}

	public int getNewsReview() {
		return newsReview;
	}

	public void setNewsReview(int newsReview) {
		this.newsReview = newsReview;
	}

	public String getJournalName() {
		return journalName;
	}

	public void setJournalName(String journalName) {
		this.journalName = journalName;
	}

	public LocalDate getPublishedDate() {
		return publishedDate;
	}

	public void setPublishedDate(LocalDate publishedDate) {
		this.publishedDate = publishedDate;
	}

	public String getShowDate() {
		return showDate;
	}

	public void setShowDate(String showDate) {
		this.showDate = showDate;
	}

	public String getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(String publisherId) {
		this.publisherId = publisherId;
	}

	public String getNewsUrlDate() {
		return newsUrlDate;
	}

	public void setNewsUrlDate(String newsUrlDate) {
		this.newsUrlDate = newsUrlDate;
	}

	public String getPressRoom() {
		return pressRoom;
	}

	public void setPressRoom(String pressRoom) {
		this.pressRoom = pressRoom;
	}
}
