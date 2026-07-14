package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.QueryBuilder;
import com.mps.common.dao.IUserSubscriptionDao;
import com.mps.journal.model.Subscription;

@Repository("iUserSubscriptionDao")
public class UserSubscriptionDaoImpl extends GenericDaoImpl<Subscription, Long> implements IUserSubscriptionDao, RowMapper<Subscription> {

	public UserSubscriptionDaoImpl() {
		super(Subscription.class);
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
	public List<Subscription> getAll() {
		return null;
	}

	@Override
	public List<Subscription> getAllDistinct() {
		return null;
	}

	@Override
	public Subscription get(Long id) {
		return null;
	}

	@Override
	public boolean exists(Long id) {
		return false;
	}

	@Override
	public void update(QueryBuilder qb) {

	}

	@Override
	public List<Map<String, Object>> getObjects(QueryBuilder qb) {
		return null;
	}

	@Override
	public List<Subscription> getPartialObject(QueryBuilder qb) {
		return null;
	}

	@Override
	public void remove(Long id) {

	}

	@Override
	@Transactional
	public List<Subscription> getUserSubscription(Long userId) throws DataAccessException {
		StringBuilder query = new StringBuilder("SELECT journ.journal_code, usersubs.subscription_category_id, usersubs.start_date, usersubs.end_date, usersubs.expiry_date FROM map_user_subscription usersubs, subscription subs, map_offer_journal moj, journal journ WHERE usersubs.subscription_id = subs.subscription_id AND subs.subscription_id = moj.subscription_id AND moj.journal_id = journ.journal_id ");
		query.append("AND usersubs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND subs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		query.append(" AND user_id = ?");
		return getJDBC().query(query.toString(), new Object[] { userId }, this);
	}
		
	@Override
	@Transactional
	public List<Subscription> getInstituteSubscription(long instituteId) {
		StringBuilder query = new StringBuilder("SELECT journ.journal_code, usersubs.subscription_category_id, usersubs.start_date, usersubs.end_date, usersubs.expiry_date FROM map_user_subscription usersubs, subscription subs, map_offer_journal moj, journal journ WHERE usersubs.subscription_id = subs.subscription_id AND subs.subscription_id = moj.subscription_id AND moj.journal_id = journ.journal_id ");
		query.append("AND usersubs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND subs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		query.append(" AND user_id = ?");
		return getJDBC().query(query.toString(), new Object[] { instituteId }, this);
	}
	
	
	@Override
	@Transactional
	public Subscription mapRow(ResultSet rs, int arg1) throws SQLException {

		Subscription subscription = new Subscription();
		subscription.setSubscriptionCategoryId(rs.getLong("subscription_category_id"));
		if (rs.getObject("start_date") != null) {
			subscription.setStartDate(rs.getObject("start_date", LocalDate.class));
		}
		if (rs.getObject("end_date") != null) {
			subscription.setEndDate(rs.getObject("end_date", LocalDate.class));
		}
		if (rs.getObject("expiry_date") != null) {
			subscription.setExpiryDate(rs.getObject("expiry_date", LocalDate.class));
		}
		subscription.setJournalCode(rs.getString("journal_code"));
		return subscription;
	}

}
