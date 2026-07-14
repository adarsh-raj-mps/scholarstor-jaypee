package com.mps.common.model;

import java.io.Serializable;

public class Advertisement implements Serializable {

	private static final long serialVersionUID = 479260989609177705L;
	private Long adwordId;
	private String advertismentImage;
	private String advertismentUrl;
	private String showPopup;
	private String showOnArticle;
	private String advertismentImagePath;
	private String adwordHeaderContent;
	private String adwordFooterContent;
	private String adwordMpuContent;
	private String crawlerContent;
	private String jobWidget;

	public Long getAdwordId() {
		return adwordId;
	}

	public void setAdwordId(Long adwordId) {
		this.adwordId = adwordId;
	}

	public String getAdvertismentImage() {
		return advertismentImage;
	}

	public void setAdvertismentImage(String advertismentImage) {
		this.advertismentImage = advertismentImage;
	}

	public String getAdvertismentUrl() {
		return advertismentUrl;
	}

	public void setAdvertismentUrl(String advertismentUrl) {
		this.advertismentUrl = advertismentUrl;
	}

	public String getShowPopup() {
		return showPopup;
	}

	public void setShowPopup(String showPopup) {
		this.showPopup = showPopup;
	}

	public String getShowOnArticle() {
		return showOnArticle;
	}

	public void setShowOnArticle(String showOnArticle) {
		this.showOnArticle = showOnArticle;
	}

	public String getAdvertismentImagePath() {
		return advertismentImagePath;
	}

	public void setAdvertismentImagePath(String advertismentImagePath) {
		this.advertismentImagePath = advertismentImagePath;
	}

	public String getAdwordHeaderContent() {
		return adwordHeaderContent;
	}

	public void setAdwordHeaderContent(String adwordHeaderContent) {
		this.adwordHeaderContent = adwordHeaderContent;
	}

	public String getAdwordFooterContent() {
		return adwordFooterContent;
	}

	public void setAdwordFooterContent(String adwordFooterContent) {
		this.adwordFooterContent = adwordFooterContent;
	}

	public String getAdwordMpuContent() {
		return adwordMpuContent;
	}

	public void setAdwordMpuContent(String adwordMpuContent) {
		this.adwordMpuContent = adwordMpuContent;
	}

	public String getCrawlerContent() {
		return crawlerContent;
	}

	public void setCrawlerContent(String crawlerContent) {
		this.crawlerContent = crawlerContent;
	}

	public String getJobWidget() {
		return jobWidget;
	}

	public void setJobWidget(String jobWidget) {
		this.jobWidget = jobWidget;
	}
}
