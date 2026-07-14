package com.mps.common.model;

import java.time.LocalDate;

public class UserArticlePurchaseDTO {
	private Long userId;
	private Long articleId;
	private String title;
	private LocalDate startDate;
	private LocalDate endDate;
	private LocalDate expiryDate;
	private int subscriptionCategoryId;
	private String subscriptionCategoryName;
	private String articleDoi;
	private String purchaseType;
	private float price;
	private String currency;

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getArticleDoi() {
		return articleDoi;
	}

	public void setArticleDoi(String articleDoi) {
		this.articleDoi = articleDoi;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public LocalDate getStartDate() {
		if (startDate != null) {
			return startDate;
		}
		return null;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		if (endDate != null) {
			return endDate;
		}
		return null;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public LocalDate getExpiryDate() {
		if (expiryDate != null) {
			return expiryDate;
		}
		return null;
	}

	public void setExpiryDate(LocalDate expiryDate) {
		this.expiryDate = expiryDate;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public int getSubscriptionCategoryId() {
		return subscriptionCategoryId;
	}

	public void setSubscriptionCategoryId(int subscriptionCategoryId) {
		this.subscriptionCategoryId = subscriptionCategoryId;
	}

	public String getSubscriptionCategoryName() {
		return subscriptionCategoryName;
	}

	public void setSubscriptionCategoryName(String subscriptionCategoryName) {
		this.subscriptionCategoryName = subscriptionCategoryName;
	}

	public String getPurchaseType() {
		return purchaseType;
	}

	public void setPurchaseType(String purchaseType) {
		this.purchaseType = purchaseType;
	}

}
