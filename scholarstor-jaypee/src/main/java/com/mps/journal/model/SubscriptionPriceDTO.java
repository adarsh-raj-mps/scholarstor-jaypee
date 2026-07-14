package com.mps.journal.model;

import java.io.Serializable;
import java.time.LocalDate;

public class SubscriptionPriceDTO implements Serializable {

	private static final long serialVersionUID = 3347441026836688786L;

	private Long subscriptionId;
	private Long shoppingCartId;
	private Long publisherId;
	private Long artifactId;
	private String artifactType;
	private String artifactCode;
	private String artifactTitle;
	private float price;
	private int duration;
	private String durationType;
	private Integer currencyId;
	private String curSymbol;
	private String countryCode;
	private LocalDate effectivePeriodStartDate;
	private LocalDate effectivePeriodEndDate;
	private String subscriptionCategory;
	private int subscriptionCategoryId;
	private Long regionId;
	private String priceType;
	private String artifactFormat;
	private int artifactFormatId;
	private int priceTypeId;
	private String currencyCode;
	private int year;

	public Long getSubscriptionId() {
		return subscriptionId;
	}

	public void setSubscriptionId(Long subscriptionId) {
		this.subscriptionId = subscriptionId;
	}

	public Long getShoppingCartId() {
		return shoppingCartId;
	}

	public void setShoppingCartId(Long shoppingCartId) {
		this.shoppingCartId = shoppingCartId;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getArtifactId() {
		return artifactId;
	}

	public void setArtifactId(Long artifactId) {
		this.artifactId = artifactId;
	}

	public String getArtifactType() {
		return artifactType;
	}

	public void setArtifactType(String artifactType) {
		this.artifactType = artifactType;
	}

	public String getArtifactCode() {
		return artifactCode;
	}

	public void setArtifactCode(String artifactCode) {
		this.artifactCode = artifactCode;
	}

	public String getArtifactTitle() {
		return artifactTitle;
	}

	public void setArtifactTitle(String artifactTitle) {
		this.artifactTitle = artifactTitle;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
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

	public String getSubscriptionCategory() {
		return subscriptionCategory;
	}

	public void setSubscriptionCategory(String subscriptionCategory) {
		this.subscriptionCategory = subscriptionCategory;
	}

	public int getSubscriptionCategoryId() {
		return subscriptionCategoryId;
	}

	public void setSubscriptionCategoryId(int subscriptionCategoryId) {
		this.subscriptionCategoryId = subscriptionCategoryId;
	}

	public Long getRegionId() {
		return regionId;
	}

	public void setRegionId(Long regionId) {
		this.regionId = regionId;
	}

	public String getPriceType() {
		return priceType;
	}

	public void setPriceType(String priceType) {
		this.priceType = priceType;
	}

	public String getArtifactFormat() {
		return artifactFormat;
	}

	public void setArtifactFormat(String artifactFormat) {
		this.artifactFormat = artifactFormat;
	}

	public int getArtifactFormatId() {
		return artifactFormatId;
	}

	public void setArtifactFormatId(int artifactFormatId) {
		this.artifactFormatId = artifactFormatId;
	}

	public int getPriceTypeId() {
		return priceTypeId;
	}

	public void setPriceTypeId(int priceTypeId) {
		this.priceTypeId = priceTypeId;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	public int getYear() {
		return year;
	}

	public void setYear(int year) {
		this.year = year;
	}

}
