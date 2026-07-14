package com.mps.common.model;

import java.io.Serializable;

public class RatingReview implements Serializable {
	private static final long serialVersionUID = -7373705729540377226L;

	private long publisherId;
	private String reviewerName;
	private String reviewerEmail;
	private String reviewerFeedback;
	private String reviewerStar;
	private String ratingReviewId;
	private String reviewPage;
	private long genericId;
	private String reviewStatus;
	private String date;
	private String url;

	public long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(long publisherId) {
		this.publisherId = publisherId;
	}

	public String getReviewerName() {
		return reviewerName;
	}

	public void setReviewerName(String reviewerName) {
		this.reviewerName = reviewerName;
	}

	public String getReviewerEmail() {
		return reviewerEmail;
	}

	public void setReviewerEmail(String reviewerEmail) {
		this.reviewerEmail = reviewerEmail;
	}

	public String getReviewerFeedback() {
		return reviewerFeedback;
	}

	public void setReviewerFeedback(String reviewerFeedback) {
		this.reviewerFeedback = reviewerFeedback;
	}

	public String getReviewerStar() {
		return reviewerStar;
	}

	public void setReviewerStar(String reviewerStar) {
		this.reviewerStar = reviewerStar;
	}

	public String getRatingReviewId() {
		return ratingReviewId;
	}

	public void setRatingReviewId(String ratingReviewId) {
		this.ratingReviewId = ratingReviewId;
	}

	public String getReviewPage() {
		return reviewPage;
	}

	public void setReviewPage(String reviewPage) {
		this.reviewPage = reviewPage;
	}

	public long getGenericId() {
		return genericId;
	}

	public void setGenericId(long genericId) {
		this.genericId = genericId;
	}

	public String getReviewStatus() {
		return reviewStatus;
	}

	public void setReviewStatus(String reviewStatus) {
		this.reviewStatus = reviewStatus;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}
}
