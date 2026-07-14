package com.mps.common.model;

import java.io.Serializable;

public class SearchResultFacet implements Serializable {
	private static final long serialVersionUID = 6658997082470863101L;

	private String facetValue;
	private String facetDisplayValue;
	private int facetCount;

	public String getFacetValue() {
		return facetValue;
	}

	public void setFacetValue(String facetValue) {
		this.facetValue = facetValue;
	}

	public String getFacetDisplayValue() {
		return facetDisplayValue;
	}

	public void setFacetDisplayValue(String facetDisplayValue) {
		this.facetDisplayValue = facetDisplayValue;
	}

	public int getFacetCount() {
		return facetCount;
	}

	public void setFacetCount(int facetCount) {
		this.facetCount = facetCount;
	}

}
