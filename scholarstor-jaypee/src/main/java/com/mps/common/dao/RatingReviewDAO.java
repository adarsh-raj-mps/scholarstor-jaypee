package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.RatingReview;

public interface RatingReviewDAO extends GenericDao<String, Long> {

	int saveSubmitUserReview(RatingReview ratingReview);

	//List<RatingReview> getReviewStatusDetails(String reviewType, int startCount, int itemPerPage);

	int getRatingReviewCount(Long bookId, String reviewType);

	List<RatingReview> getReviewStatusDetails(long genericId, String reviewType, int startCount, int itemPerPage);

}
