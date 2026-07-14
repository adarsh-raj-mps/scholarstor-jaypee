package com.mps.journal.utils;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LensMatricsDetail implements Serializable {
	private static final long serialVersionUID = -311407986259576005L;

	private List<LensMatricsResponse> data;
	private String total;
	
	@JsonProperty("aggregations")
    private JsonNode aggregations;

	
	public List<LensMatricsResponse> getData() {
		return data;
	}
	public void setData(List<LensMatricsResponse> data) {
		this.data = data;
	}
	public String getTotal() {
		return total;
	}
	public void setTotal(String total) {
		this.total = total;
	}
	public JsonNode getAggregations() {
		return aggregations;
	}
	public void setAggregations(JsonNode aggregations) {
		this.aggregations = aggregations;
	}

	
}
