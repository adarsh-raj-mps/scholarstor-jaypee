package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.dao.StarRatingDao;
import com.mps.common.model.StarRating;

@Repository("starRatingDao")
public class StarRatingDaoImpl extends GenericDaoImpl<StarRating, Long> implements StarRatingDao, RowMapper<StarRating> {

	public StarRatingDaoImpl() {
		super(StarRating.class);

	}

	@Override
	public String getTableName() {
		return "star_rating";
	}

	@Override
	public String getPrimaryKey() {
		return "star_rating_id";
	}

	@Override
	public String getFields() {
		return "user_id,publisher_id,rating_type_id,ext_generic_id,rating_value,created_by,created_date,updated_by,updated_date";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public StarRating mapRow(ResultSet rs, int rowNum) throws SQLException {
		StarRating starRating = new StarRating();
		starRating.setRatingValue(rs.getString("rating_value"));
		return starRating;
	}

	@Override
	public List<StarRating> getReviews(Long componentId, String ratingType) throws DataAccessException {
		StringBuilder sqlQuery = new StringBuilder("SELECT rating_value from star_rating strt, ref_rating_type rrt");
		sqlQuery.append(" WHERE strt.rating_type_id = rrt.rating_type_id");
		sqlQuery.append(" AND rrt.rating_type = ?");
		sqlQuery.append(" AND strt.ext_generic_id = ?");
		return getJDBC().query(sqlQuery.toString(), new Object[] { ratingType, componentId }, this);
	}

	@Override
	public int saveUpdateRating(StarRating starRating) throws DataAccessException {

		StringBuilder sqlQuery = new StringBuilder("SELECT rating_value FROM star_rating strt,ref_rating_type rrt ");
		sqlQuery.append("WHERE strt.user_id = ?");
		sqlQuery.append(" AND rrt.rating_type = ?");
		sqlQuery.append(" AND strt.ext_generic_id = ?");
		sqlQuery.append(" AND strt.rating_type_id= rrt.rating_type_id");

		List<Integer> countInt = getJDBC().query(sqlQuery.toString(), new Object[] { starRating.getUserId(), starRating.getRatingType(), starRating.getGenericId() }, new SingleColumnRowMapper<Integer>(Integer.class));
		int count = 0;
		if (CollectionUtils.isNotEmpty(countInt)) {
			count = countInt.get(0);
		}
		StringBuilder queryString = new StringBuilder();
		Object[] arguments;
		String ratingTypeId = getJDBC().queryForObject("SELECT rating_type_id FROM ref_rating_type WHERE rating_type =?", new String[] { starRating.getRatingType() }, String.class);
		if (count == 0) {
			queryString.append("INSERT INTO star_rating (user_id, publisher_id, rating_type_id, ext_generic_id, rating_value, created_by, updated_by) VALUES (?,?,?,?,?,?,?)");
			arguments = new Object[] { starRating.getUserId(), starRating.getPublisherId(), ratingTypeId, starRating.getGenericId(), starRating.getRatingValue(), starRating.getCreatedBy(), starRating.getUpdatedBy() };
		} else {
			queryString.append("UPDATE star_rating SET rating_value = ? where user_id = ? AND rating_type_id = ? AND ext_generic_id = ?");
			arguments = new Object[] { starRating.getRatingValue(), starRating.getUserId(), ratingTypeId, starRating.getGenericId() };
		}

		return getJDBC().update(queryString.toString(), arguments);
	}

}
