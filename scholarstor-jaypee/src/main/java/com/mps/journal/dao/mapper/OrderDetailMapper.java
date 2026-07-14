package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.SubscriptionDTO;

public class OrderDetailMapper implements RowMapper<SubscriptionDTO> {

	@Override
	public SubscriptionDTO mapRow(ResultSet res, int len) throws SQLException {
		LocalDate startCal = res.getObject("start_date", LocalDate.class);
		LocalDate endCal = res.getObject("end_date", LocalDate.class);
		String durationType = res.getString("duration_type");
		int duration = 0;

		switch (durationType) {
			case "Year":
				duration = endCal.getYear() - startCal.getYear();
				break;

			case "Month":
				duration = endCal.getMonthValue() - startCal.getMonthValue();
				break;

			case "Days":
				duration = endCal.getDayOfMonth() - startCal.getDayOfMonth();
				break;
		}
		SubscriptionDTO journalSubsciptionDTO = new SubscriptionDTO();
		journalSubsciptionDTO.setJournalName(res.getString("journal_name"));
		journalSubsciptionDTO.setSubscriptionCategory(res.getString("subscription_type"));
		journalSubsciptionDTO.setDuration(duration);
		journalSubsciptionDTO.setCurSymbol(res.getString("currency"));
		journalSubsciptionDTO.setPrice(res.getInt("price"));
		journalSubsciptionDTO.setDurationType(res.getString("duration_type"));
		if (res.getString("purchase_type") != null) {
			journalSubsciptionDTO.setPriceType(res.getString("purchase_type"));
		}
		return journalSubsciptionDTO;
	}

}
