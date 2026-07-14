package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.RecommendationDAO;
import com.mps.common.model.Recommendation;

@Repository("recommendationDAO")
public class RecommendationDAOImpl extends GenericDaoImpl<Recommendation, Long> implements RecommendationDAO, RowMapper<Recommendation> {

	public RecommendationDAOImpl() {
		super(Recommendation.class);
	}

	@Override
	public String getTableName() {
		return "partner";
	}

	@Override
	public String getPrimaryKey() {
		return "partner_id";
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public Recommendation mapRow(ResultSet rs, int rowNum) throws SQLException {
		Recommendation recommendation = new Recommendation();
		recommendation.setRecommendationId(rs.getLong("recommendation_id"));
		recommendation.setRecommendedBy(rs.getString("recommender"));
		recommendation.setRecommenderImage(rs.getString("recommender_img"));
		recommendation.setAffiliation(rs.getString("affiliation"));
		recommendation.setDescription(rs.getString("description"));
		recommendation.setStarRating(rs.getString("star_rating"));

		return recommendation;
	}

	@Override
	public List<Recommendation> getRecommendations(boolean featured) {
		StringBuilder sb = new StringBuilder("SELECT recommendation_id, recommender, affiliation, description, recommender_img, star_rating");
		sb.append(" FROM recommendations");
		sb.append(" WHERE display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		if (featured) {
			sb.append(" AND featured='Y'");
		}

		return getJDBC().query(sb.toString(), this);
	}

	@Override
	public List<Recommendation> getpaginationRecommendations(boolean featured, int startCount, int itemPerPage) {
		StringBuilder sb = new StringBuilder("SELECT recommendation_id, recommender, affiliation, description, recommender_img, star_rating");
		sb.append(" FROM recommendations");
		sb.append(" WHERE display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		if (featured) {
			sb.append(" AND featured='Y'");
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), this);
	}

	@Override
	public int getRecommendationsCount(boolean featured) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM recommendations");
		sb.append(" WHERE display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (featured) {
			sb.append(" AND featured='Y'");
		}
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));
		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

}
