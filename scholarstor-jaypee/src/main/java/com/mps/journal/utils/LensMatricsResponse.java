package com.mps.journal.utils;

public class LensMatricsResponse {
	private Integer scholarly_citations_count;
	private Integer author_count;
	private String publication_type;
	private Integer year_published;

	public Integer getScholarly_citations_count() {
		return scholarly_citations_count;
	}

	public void setScholarly_citations_count(Integer scholarly_citations_count) {
		this.scholarly_citations_count = scholarly_citations_count;
	}

	public Integer getAuthor_count() {
		return author_count;
	}

	public void setAuthor_count(Integer author_count) {
		this.author_count = author_count;
	}
	public String getPublication_type() {
		return publication_type;
	}

	public void setPublication_type(String publication_type) {
		this.publication_type = publication_type;
	}
	
	public Integer getYear_published() {
		return year_published;
	}

	public void setYear_published(Integer year_published) {
		this.year_published = year_published;
	}
	
}
