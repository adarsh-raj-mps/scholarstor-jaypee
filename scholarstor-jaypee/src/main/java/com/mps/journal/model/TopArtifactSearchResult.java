package com.mps.journal.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TopArtifactSearchResult implements Serializable {

	private static final long serialVersionUID = 6597144984194347901L;

	private String doi;
	private String label;
	private String nb_visits;
	private String url;
	private String segment;
	private String title;
	private String nb_hits;
	private String exit_rate;
	private String bounce_rate;
	private String avg_time_on_page;
	private String avg_time_generation;
	private String image_url;
	private Integer totalCount;
	private String isbn;
	private String videoId;
	private String journalCode;
	

	public Integer getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(Integer totalCount) {
		this.totalCount = totalCount;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getNb_visits() {
		return nb_visits;
	}

	public void setNb_visits(String nb_visits) {
		this.nb_visits = nb_visits;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getSegment() {
		return segment;
	}

	public void setSegment(String segment) {
		this.segment = segment;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getNb_hits() {
		return nb_hits;
	}

	public void setNb_hits(String nb_hits) {
		this.nb_hits = nb_hits;
	}

	public String getExit_rate() {
		return exit_rate;
	}

	public void setExit_rate(String exit_rate) {
		this.exit_rate = exit_rate;
	}

	public String getBounce_rate() {
		return bounce_rate;
	}

	public void setBounce_rate(String bounce_rate) {
		this.bounce_rate = bounce_rate;
	}

	public String getAvg_time_on_page() {
		return avg_time_on_page;
	}

	public void setAvg_time_on_page(String avg_time_on_page) {
		this.avg_time_on_page = avg_time_on_page;
	}

	public String getAvg_time_generation() {
		return avg_time_generation;
	}

	public void setAvg_time_generation(String avg_time_generation) {
		this.avg_time_generation = avg_time_generation;
	}

	public String getImage_url() {
		return image_url;
	}

	public void setImage_url(String image_url) {
		this.image_url = image_url;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getVideoId() {
		return videoId;
	}

	public void setVideoId(String videoId) {
		this.videoId = videoId;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

}
