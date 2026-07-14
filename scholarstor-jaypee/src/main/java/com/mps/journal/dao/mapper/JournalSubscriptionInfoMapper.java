package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import org.springframework.jdbc.core.RowMapper;

import com.mps.common.model.UserSubscriptionDTO;

public class JournalSubscriptionInfoMapper implements RowMapper<UserSubscriptionDTO> {

	@Override
	public UserSubscriptionDTO mapRow(ResultSet res, int arg1) throws SQLException {
		UserSubscriptionDTO jrnSubsInfo = new UserSubscriptionDTO();
		jrnSubsInfo.setJournalName(res.getString("setting_value"));
		jrnSubsInfo.setStartDate(res.getObject("start_date", LocalDate.class));
		jrnSubsInfo.setEndDate(res.getObject("end_date", LocalDate.class));
		jrnSubsInfo.setExpiryDate(res.getObject("expiry_date", LocalDate.class));
		jrnSubsInfo.setSubscriptionCategoryName(res.getString("subscription_category_name"));
		jrnSubsInfo.setJournalId(res.getInt("journal_id"));
		jrnSubsInfo.setJournalCode(res.getString("journal_code"));
		jrnSubsInfo.setPublisherCode(res.getString("publisher_code"));
		jrnSubsInfo.setCurrency(res.getString("currency"));
		jrnSubsInfo.setPrice(res.getFloat("price"));
		return jrnSubsInfo;
	}

}
