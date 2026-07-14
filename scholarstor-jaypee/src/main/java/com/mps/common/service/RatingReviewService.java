package com.mps.common.service;

import java.util.List;

import com.mps.common.model.RatingReview;

public interface RatingReviewService {

	int saveSubmitUserReview(RatingReview ratingReview);

	//List<RatingReview> getReviewStatusDetails(String reviewType, int startCount, int itemPerPage);

	List<RatingReview> getReviewStatusDetails(long genericId, String reviewType, int startCount, int itemPerPage);

	int getRatingReviewCount(long bookId, String reviewType);

}
