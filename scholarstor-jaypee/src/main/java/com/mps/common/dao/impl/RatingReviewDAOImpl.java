package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.RatingReviewDAO;
import com.mps.common.model.RatingReview;

@Repository("ratingReviewDAO")
public class RatingReviewDAOImpl extends GenericDaoImpl<String, Long> implements RatingReviewDAO, RowMapper<String> {

	public RatingReviewDAOImpl() {
		super(String.class);
	}

	@Value("${home.page.url}")
	private String appStaticUrl;

	@Override
	public String mapRow(ResultSet rs, int rowNum) throws SQLException {
		return null;
	}

	@Override
	public String getTableName() {
		return null;
	}

	@Override
	public String getPrimaryKey() {
		return null;
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return null;
	}

	@Override
	public int saveSubmitUserReview(RatingReview ratingReview) {
		StringBuilder sb = new StringBuilder("INSERT INTO rating_review (publisher_id,review_page,generic_id,reviewer_name,reviewer_email,reviewer_feedback,review_star,review_status,url,created_by,updated_by) VALUES (?,?,?,?,?,?,?,?,?,?,?)");

		return getJDBC().update(sb.toString(), ratingReview.getPublisherId(), ratingReview.getReviewPage(), ratingReview.getGenericId(), ratingReview.getReviewerName(), ratingReview.getReviewerEmail(), ratingReview.getReviewerFeedback(), ratingReview.getReviewerStar(), ratingReview.getReviewStatus(),ratingReview.getUrl(), ratingReview.getPublisherId(), ratingReview.getPublisherId());
	}

	@Override
	public List<RatingReview> getReviewStatusDetails(long genericId, String reviewType, int startCount, int itemPerPage) {
		StringBuilder sb = null;

		if (reviewType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb = new StringBuilder("SELECT rr.reviewer_email,b.isbn,b.book_id,rr.reviewer_name,rr.review_status,rr.generic_id,rr.review_star,rr.created_date,rr.reviewer_feedback from rating_review rr ");
			sb.append("JOIN book b ON b.book_id=rr.generic_id  Where rr.review_page= ('" + Constants.INFO_TYPE_BOOK + "') And review_status='Approved' AND generic_id=? ORDER BY rr.created_date DESC ");
		}
		//		else if (reviewType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
		//			sb = new StringBuilder("SELECT distinct(rr.reviewer_email),b.book_id,rr.reviewer_name,rr.review_status,rr.generic_id,rr.review_star,rr.created_date,rr.reviewer_feedback,b.isbn from rating_review rr ");
		//			sb.append("JOIN book b ON b.book_id=rr.generic_id  Where rr.review_page= ('" + Constants.INFO_TYPE_VIDEO + "') And review_status='Approved' AND generic_id=? ");
		//		} 
		else if (reviewType.equalsIgnoreCase(Constants.INFO_TYPE_CHAPTER)) {
			sb = new StringBuilder("SELECT rr.reviewer_email,ch.chapter_id,rr.reviewer_name,rr.review_status,rr.generic_id,rr.review_star,rr.created_date,rr.reviewer_feedback from rating_review rr ");
			sb.append("JOIN chapter ch ON ch.chapter_id=rr.generic_id Where rr.review_page= ('" + Constants.INFO_TYPE_CHAPTER + "') And review_status='Approved' AND generic_id=? ORDER BY rr.created_date DESC ");
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), new RowMapper<RatingReview>() {
			@Override
			public RatingReview mapRow(ResultSet rs, int rownumber) throws SQLException {
				RatingReview ratingReview = new RatingReview();
				ratingReview.setGenericId(rs.getLong("generic_id"));
				ratingReview.setReviewerName(rs.getString("reviewer_name"));
				ratingReview.setReviewerEmail(rs.getString("reviewer_email"));
				ratingReview.setReviewStatus(rs.getString("review_status"));
				ratingReview.setReviewerStar(rs.getString("review_star"));
				ratingReview.setDate(rs.getString("created_date"));
				ratingReview.setReviewerFeedback(rs.getString("reviewer_feedback"));
				return ratingReview;
			}
		}, genericId);
	}

	@Override
	public int getRatingReviewCount(Long genericId, String reviewType) {

		StringBuilder sb = new StringBuilder(" SELECT COUNT(1) FROM rating_review where review_status='Approved' AND review_page=? And generic_id= ? ");

		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), reviewType, genericId);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}
}
