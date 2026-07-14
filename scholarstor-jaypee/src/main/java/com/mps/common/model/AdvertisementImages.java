package com.mps.common.model;

import java.io.Serializable;

public class AdvertisementImages implements Serializable {

	private static final long serialVersionUID = 479260989609177705L;
	
	private Long adwordId;
	private Long publisherId;
	private String pageType;
	private String bannerType;
	private Long journalId;
	private String adwordFilename;
	private String adwordURL;
	private String adwordContent;
	private String mAdwordContent;
	private String displayStatus;
	
	
	public Long getAdwordId() {
		return adwordId;
	}
	public void setAdwordId(Long adwordId) {
		this.adwordId = adwordId;
	}
	public Long getPublisherId() {
		return publisherId;
	}
	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}
	public String getPageType() {
		return pageType;
	}
	public void setPageType(String pageType) {
		this.pageType = pageType;
	}
	public String getBannerType() {
		return bannerType;
	}
	public void setBannerType(String bannerType) {
		this.bannerType = bannerType;
	}
	public Long getJournalId() {
		return journalId;
	}
	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}
	public String getAdwordFilename() {
		return adwordFilename;
	}
	public void setAdwordFilename(String adwordFilename) {
		this.adwordFilename = adwordFilename;
	}
	public String getAdwordURL() {
		return adwordURL;
	}
	public void setAdwordURL(String adwordURL) {
		this.adwordURL = adwordURL;
	}
	public String getAdwordContent() {
		return adwordContent;
	}
	public void setAdwordContent(String adwordContent) {
		this.adwordContent = adwordContent;
	}
	public String getmAdwordContent() {
		return mAdwordContent;
	}
	public void setmAdwordContent(String mAdwordContent) {
		this.mAdwordContent = mAdwordContent;
	}
	public String getDisplayStatus() {
		return displayStatus;
	}
	public void setDisplayStatus(String displayStatus) {
		this.displayStatus = displayStatus;
	}
	@Override
	public String toString() {
		return "AdvertisementImages [adwordId=" + adwordId + ", publisherId=" + publisherId + ", pageType=" + pageType
				+ ", bannerType=" + bannerType + ", journalId=" + journalId + ", adwordFilename=" + adwordFilename
				+ ", adwordURL=" + adwordURL + ", adwordContent=" + adwordContent + ", mAdwordContent=" + mAdwordContent
				+ ", displayStatus=" + displayStatus + "]";
	}
}
