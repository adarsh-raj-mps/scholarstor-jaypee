package com.mps.common.service.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.dao.RatingReviewDAO;
import com.mps.common.model.RatingReview;
import com.mps.common.service.RatingReviewService;

@Service("ratingReviewService")
public class RatingReviewServiceImpl implements RatingReviewService {

	private static final Logger log = LogManager.getLogger(RatingReviewServiceImpl.class);

	@Autowired
	private RatingReviewDAO ratingReviewDAO;

	@Override
	public int saveSubmitUserReview(RatingReview ratingReview) {
		try {
			return ratingReviewDAO.saveSubmitUserReview(ratingReview);
		} catch (Exception e) {
			log.error("Class RatingReviewServiceImpl : saveSubmitUserReview " + e.getMessage());
			return 0;
		}
	}

	@Override
	public List<RatingReview> getReviewStatusDetails(long genericId, String reviewType, int startCount, int itemPerPage) {
		List<RatingReview> reviewDTOs = null;
		try {
			reviewDTOs = ratingReviewDAO.getReviewStatusDetails(genericId, reviewType, startCount, itemPerPage);
		} catch (Exception e) {
			log.error("Class RatingReviewServiceImpl : getReviewStatusDetails(): " + e.getMessage());
		}
		return reviewDTOs;
	}

	@Override
	public int getRatingReviewCount(long bookId, String reviewType) {
		int countReviewDTOs = 0;
		try {
			countReviewDTOs = ratingReviewDAO.getRatingReviewCount(bookId, reviewType);
		} catch (Exception e) {
			log.error("Class RatingReviewServiceImpl : getRatingReviewCount(): " + e.getMessage());
		}
		return countReviewDTOs;
	}
}