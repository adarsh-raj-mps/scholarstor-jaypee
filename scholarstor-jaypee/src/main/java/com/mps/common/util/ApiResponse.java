package com.mps.common.util;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ApiResponse {

	@JsonProperty
	private Integer Status;
	@JsonProperty
	private String Message;
	@JsonProperty
	private List<News> News = new ArrayList<News>();
	@JsonProperty
	private List<News> RelatedNews = new ArrayList<News>();
	@JsonProperty
	private List<News> Data = new ArrayList<News>();
	
	public Integer getStatus() {
		return Status;
	}

	public void setStatus(Integer status) {
		Status = status;
	}

	public String getMessage() {
		return Message;
	}

	public void setMessage(String message) {
		Message = message;
	}

	@JsonAnySetter

	public void setNews(List<News> news) {
		News = news;
	}	
	@JsonAnyGetter
	public List<News> getNews() {
		return News;
	}
	

	public List<News> getRelatedNews() {
		return RelatedNews;
	}

	public void setRelatedNews(List<News> relatedNews) {
		RelatedNews = relatedNews;
	}

	public List<News> getData() {
		return Data;
	}

	public void setData(List<News> data) {
		Data = data;
	}

	@Override
	public String toString() {
		return "ApiResponse [Status=" + Status + ", Message=" + Message + ", News=" + News + ", RelatedNews="
				+ RelatedNews + ", Data=" + Data + "]";
	}

}