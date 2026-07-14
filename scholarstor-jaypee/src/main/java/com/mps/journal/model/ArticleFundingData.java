package com.mps.journal.model;

import java.io.Serializable;

public class ArticleFundingData implements Serializable {
	private static final long serialVersionUID = 8080104410412382541L;
	
	private String fundingData;
	private String fundingDataUrl;


	public String getFundingData() {
		return fundingData;
	}

	public void setFundingData(String fundingData) {
		this.fundingData = fundingData;
	}

	public String getFundingDataUrl() {
		return fundingDataUrl;
	}

	public void setFundingDataUrl(String fundingDataUrl) {
		this.fundingDataUrl = fundingDataUrl;
	}


}
