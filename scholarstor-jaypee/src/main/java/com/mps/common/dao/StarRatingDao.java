package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.StarRating;

public interface StarRatingDao extends GenericDao<StarRating, Long> {

	public List<StarRating> getReviews(Long componentId, String ratingType);

	public int saveUpdateRating(StarRating starRating);

}
