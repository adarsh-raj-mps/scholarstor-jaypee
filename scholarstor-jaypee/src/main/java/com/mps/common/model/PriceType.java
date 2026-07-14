package com.mps.common.model;

import java.io.Serializable;

public class PriceType implements Serializable {

	private static final long serialVersionUID = 2709756718502802573L;

	private int priceTypeId;
	private String priceType;
	private String priceTypeCode;

	public int getPriceTypeId() {
		return priceTypeId;
	}

	public void setPriceTypeId(int priceTypeId) {
		this.priceTypeId = priceTypeId;
	}

	public String getPriceType() {
		return priceType;
	}

	public void setPriceType(String priceType) {
		this.priceType = priceType;
	}

	public String getPriceTypeCode() {
		return priceTypeCode;
	}

	public void setPriceTypeCode(String priceTypeCode) {
		this.priceTypeCode = priceTypeCode;
	}

}
