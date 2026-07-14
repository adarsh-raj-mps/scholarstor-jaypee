package com.mps.journal.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import com.mps.common.model.CountryDTO;
import com.mps.common.model.PublisherDTO;

public class SubscriptionDTO implements Serializable {
	private static final long serialVersionUID = 4767869809127784922L;

	private Long subsId;
	private Long publisherId;
	private Long journalId;
	private Long articlePriceId;
	private Long articleId;
	private Long regionId;
	private PublisherDTO publisher;
	private String articleTitle;
	private String journalName;
	private String journalLogo;
	private String journalCode;
	private float price;
	private float articlePrice;
	private int duration;
	private String durationType;
	private int issueCount;
	private Integer currencyId;
	private String curSymbol;
	private String subsDescription;
	private String countryCode;
	private float subTotal;
	private int accessPeriod;
	private String accessPeriodType;
	private LocalDate effectivePeriodStartDate;
	private LocalDate effectivePeriodEndDate;
	private int gracePeriod;
	private String gracePeriodType;
	private String priceType;
	private String countryName;
	private List<CountryDTO> country;
	private String artifactType;
	private Long shoppingCartId;
	private String subscriptionCategory;
	private Integer subscriptionCategoryId;
	private int subjectId;

	public String getCountryName() {
		return countryName;
	}

	public void setCountryName(String countryName) {
		this.countryName = countryName;
	}

	public float getArticlePrice() {
		return articlePrice;
	}

	public void setArticlePrice(float articlePrice) {
		this.articlePrice = articlePrice;
	}

	public String getArticleTitle() {
		return articleTitle;
	}

	public void setArticleTitle(String articleTitle) {
		this.articleTitle = articleTitle;
	}

	public Long getArticlePriceId() {
		return articlePriceId;
	}

	public void setArticlePriceId(Long articlePriceId) {
		this.articlePriceId = articlePriceId;
	}

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public Long getRegionId() {
		return regionId;
	}

	public void setRegionId(Long regionId) {
		this.regionId = regionId;
	}

	public int getAccessPeriod() {
		return accessPeriod;
	}

	public void setAccessPeriod(int accessPeriod) {
		this.accessPeriod = accessPeriod;
	}

	public String getAccessPeriodType() {
		return accessPeriodType;
	}

	public void setAccessPeriodType(String accessPeriodType) {
		this.accessPeriodType = accessPeriodType;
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

	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public float getSubTotal() {
		return subTotal;
	}

	public void setSubTotal(float subTotal) {
		this.subTotal = subTotal;
	}

	public PublisherDTO getPublisher() {
		return publisher;
	}

	public void setPublisher(PublisherDTO publisher) {
		this.publisher = publisher;
	}

	public String getSubsDescription() {
		return subsDescription;
	}

	public void setSubsDescription(String subsDescription) {
		this.subsDescription = subsDescription;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public Long getSubsId() {
		return subsId;
	}

	public void setSubsId(Long subsId) {
		this.subsId = subsId;
	}

	public String getJournalName() {
		return journalName;
	}

	public void setJournalName(String journalName) {
		this.journalName = journalName;
	}

	public String getJournalLogo() {
		return journalLogo;
	}

	public void setJournalLogo(String journalLogo) {
		this.journalLogo = journalLogo;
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

	public int getIssueCount() {
		return issueCount;
	}

	public void setIssueCount(int issueCount) {
		this.issueCount = issueCount;
	}

	public String getCurSymbol() {
		return curSymbol;
	}

	public void setCurSymbol(String curSymbol) {
		this.curSymbol = curSymbol;
	}

	public List<CountryDTO> getCountry() {
		return country;
	}

	public void setCountry(List<CountryDTO> country) {
		this.country = country;
	}

	public int getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(int currencyId) {
		this.currencyId = currencyId;
	}

	public String getDurationType() {
		return durationType;
	}

	public void setDurationType(String durationType) {
		this.durationType = durationType;
	}

	public int getGracePeriod() {
		return gracePeriod;
	}

	public void setGracePeriod(int gracePeriod) {
		this.gracePeriod = gracePeriod;
	}

	public String getGracePeriodType() {
		return gracePeriodType;
	}

	public void setGracePeriodType(String gracePeriodType) {
		this.gracePeriodType = gracePeriodType;
	}

	public String getPriceType() {
		return priceType;
	}

	public void setPriceType(String priceType) {
		this.priceType = priceType;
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

	public int getSubscriptionCategoryId() {
		return subscriptionCategoryId;
	}

	public void setSubscriptionCategoryId(int subscriptionCategoryId) {
		this.subscriptionCategoryId = subscriptionCategoryId;
	}

	public int getSubjectId() {
		return subjectId;
	}

	public void setSubjectId(int subjectId) {
		this.subjectId = subjectId;
	}

	@Override
	public String toString() {
		return "SubscriptionDTO [subsId=" + subsId + ", publisherId=" + publisherId + ", journalId=" + journalId + ", articlePriceId=" + articlePriceId + ", articleId=" + articleId + ", regionId=" + regionId + ", publisher=" + publisher + ", articleTitle=" + articleTitle + ", journalName="
				+ journalName + ", journalLogo=" + journalLogo + ", journalCode=" + journalCode + ", price=" + price + ", articlePrice=" + articlePrice + ", duration=" + duration + ", durationType=" + durationType + ", issueCount=" + issueCount + ", currencyId=" + currencyId + ", curSymbol="
				+ curSymbol + ", subsDescription=" + subsDescription + ", countryCode=" + countryCode + ", subTotal=" + subTotal + ", accessPeriod=" + accessPeriod + ", accessPeriodType=" + accessPeriodType + ", effectivePeriodStartDate=" + effectivePeriodStartDate + ", effectivePeriodEndDate="
				+ effectivePeriodEndDate + ", gracePeriod=" + gracePeriod + ", gracePeriodType=" + gracePeriodType + ", priceType=" + priceType + ", countryName=" + countryName + ", country=" + country + ", artifactType=" + artifactType + ", shoppingCartId=" + shoppingCartId
				+ ", subscriptionCategory=" + subscriptionCategory + ", subscriptionCategoryId=" + subscriptionCategoryId + ", subjectId=" + subjectId + "]";
	}
	
	

}
