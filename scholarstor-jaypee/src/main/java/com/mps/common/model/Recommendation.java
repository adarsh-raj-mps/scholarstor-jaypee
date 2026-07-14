package com.mps.common.model;

import java.io.Serializable;

public class Recommendation implements Serializable {
	private static final long serialVersionUID = -5155403909401223285L;

	private Long recommendationId;
	private String recommendedBy;
	private String recommenderImage;
	private String affiliation;
	private String description;
	private String starRating;

	public Long getRecommendationId() {
		return recommendationId;
	}

	public void setRecommendationId(Long recommendationId) {
		this.recommendationId = recommendationId;
	}

	public String getRecommendedBy() {
		return recommendedBy;
	}

	public void setRecommendedBy(String recommendedBy) {
		this.recommendedBy = recommendedBy;
	}

	public String getAffiliation() {
		return affiliation;
	}

	public void setAffiliation(String affiliation) {
		this.affiliation = affiliation;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getRecommenderImage() {
		return recommenderImage;
	}

	public void setRecommenderImage(String recommenderImage) {
		this.recommenderImage = recommenderImage;
	}

	public String getStarRating() {
		return starRating;
	}

	public void setStarRating(String starRating) {
		this.starRating = starRating;
	}

}
