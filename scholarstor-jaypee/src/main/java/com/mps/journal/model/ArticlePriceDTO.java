package com.mps.journal.model;

import java.io.Serializable;
import java.time.LocalDate;

public class ArticlePriceDTO implements Serializable {

	private static final long serialVersionUID = -3835766088690907875L;

	private Long publisherId;
	private Long regionId;
	private Long journalId;
	private int subjectId;
	private Long articleId;
	private String articleDoi;
	private String priceType;
	private Long articlePriceId;
	private float articlePrice;
	private int duration;
	private String durationType;
	private Integer currencyId;
	private String curSymbol;
	private String countryCode;
	private LocalDate effectivePeriodStartDate;
	private LocalDate effectivePeriodEndDate;
	private String articleTitle;
	private String artifactType;
	private Long shoppingCartId;
	private String subscriptionCategory;
	private Integer subscriptionCategoryId;
	private String journalCode;
	private String journalTitle;

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getRegionId() {
		return regionId;
	}

	public void setRegionId(Long regionId) {
		this.regionId = regionId;
	}

	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public int getSubjectId() {
		return subjectId;
	}

	public void setSubjectId(int subjectId) {
		this.subjectId = subjectId;
	}

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public String getArticleDoi() {
		return articleDoi;
	}

	public void setArticleDoi(String articleDoi) {
		this.articleDoi = articleDoi;
	}

	public String getPriceType() {
		return priceType;
	}

	public void setPriceType(String priceType) {
		this.priceType = priceType;
	}

	public Long getArticlePriceId() {
		return articlePriceId;
	}

	public void setArticlePriceId(Long articlePriceId) {
		this.articlePriceId = articlePriceId;
	}

	public float getArticlePrice() {
		return articlePrice;
	}

	public void setArticlePrice(float articlePrice) {
		this.articlePrice = articlePrice;
	}

	public int getDuration() {
		return duration;
	}

	public void setDuration(int duration) {
		this.duration = duration;
	}

	public String getDurationType() {
		return durationType;
	}

	public void setDurationType(String durationType) {
		this.durationType = durationType;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public String getCurSymbol() {
		return curSymbol;
	}

	public void setCurSymbol(String curSymbol) {
		this.curSymbol = curSymbol;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public LocalDate getEffectivePeriodStartDate() {
		return effectivePeriodStartDate;
	}

	public void setEffectivePeriodStartDate(LocalDate effectivePeriodStartDate) {
		this.effectivePeriodStartDate = effectivePeriodStartDate;
	}

	public LocalDate getEffectivePeriodEndDate() {
		return effectivePeriodEndDate;
	}

	public void setEffectivePeriodEndDate(LocalDate effectivePeriodEndDate) {
		this.effectivePeriodEndDate = effectivePeriodEndDate;
	}

	public String getArticleTitle() {
		return articleTitle;
	}

	public void setArticleTitle(String articleTitle) {
		this.articleTitle = articleTitle;
	}

	public String getArtifactType() {
		return artifactType;
	}

	public void setArtifactType(String artifactType) {
		this.artifactType = artifactType;
	}

	public Long getShoppingCartId() {
		return shoppingCartId;
	}

	public void setShoppingCartId(Long shoppingCartId) {
		this.shoppingCartId = shoppingCartId;
	}

	public String getSubscriptionCategory() {
		return subscriptionCategory;
	}

	public void setSubscriptionCategory(String subscriptionCategory) {
		this.subscriptionCategory = subscriptionCategory;
	}

	public Integer getSubscriptionCategoryId() {
		return subscriptionCategoryId;
	}

	public void setSubscriptionCategoryId(Integer subscriptionCategoryId) {
		this.subscriptionCategoryId = subscriptionCategoryId;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getJournalTitle() {
		return journalTitle;
	}

	public void setJournalTitle(String journalTitle) {
		this.journalTitle = journalTitle;
	}

}
