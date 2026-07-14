package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.SubscriptionDTO;

public class JournalSubscriptionMapper implements RowMapper<SubscriptionDTO> {

	public JournalSubscriptionMapper() {
	}

	@Override
	public SubscriptionDTO mapRow(ResultSet resultSet, int paramInt) throws SQLException {
		SubscriptionDTO jrnlSubscriptionDTO = new SubscriptionDTO();
		jrnlSubscriptionDTO.setSubsId(resultSet.getLong("subscription_id"));
		jrnlSubscriptionDTO.setPublisherId(resultSet.getLong("publisher_id"));
		jrnlSubscriptionDTO.setJournalLogo(resultSet.getString("journal_logo"));
		jrnlSubscriptionDTO.setJournalName(resultSet.getString("journal_title"));
		jrnlSubscriptionDTO.setDuration(resultSet.getInt("duration"));
		jrnlSubscriptionDTO.setDurationType(resultSet.getString("duration_type"));
		jrnlSubscriptionDTO.setGracePeriod(resultSet.getInt("grace_period"));
		jrnlSubscriptionDTO.setGracePeriodType(resultSet.getString("grace_period_type"));
		jrnlSubscriptionDTO.setSubscriptionCategory(resultSet.getString("subscription_category_name"));
		jrnlSubscriptionDTO.setCurSymbol(resultSet.getString("currency_symbol"));
		jrnlSubscriptionDTO.setCurrencyId(resultSet.getInt("currency_id"));
		jrnlSubscriptionDTO.setPrice(resultSet.getInt("price"));
		jrnlSubscriptionDTO.setCountryCode(resultSet.getString("country_code"));
		jrnlSubscriptionDTO.setJournalCode(resultSet.getString("journal_code"));
		jrnlSubscriptionDTO.setJournalId(resultSet.getLong("journal_id"));
		jrnlSubscriptionDTO.setSubscriptionCategoryId(resultSet.getInt("subscription_category_id"));
		return jrnlSubscriptionDTO;
	}

}
