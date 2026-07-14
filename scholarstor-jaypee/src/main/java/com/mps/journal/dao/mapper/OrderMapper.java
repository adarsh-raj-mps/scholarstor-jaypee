package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.SubscriptionOrderDTO;

public class OrderMapper implements RowMapper<SubscriptionOrderDTO> {

	@Override
	public SubscriptionOrderDTO mapRow(ResultSet res, int len) throws SQLException {
		SubscriptionOrderDTO subscriptionOrderDTO = new SubscriptionOrderDTO();
		subscriptionOrderDTO.setCurrency(res.getString("currency_symbol"));
		subscriptionOrderDTO.setOrderNumber(res.getString("order_number"));
		subscriptionOrderDTO.setTotalAmount(res.getInt("amount_paid"));
		subscriptionOrderDTO.setStatus(res.getString("transaction_status"));
		subscriptionOrderDTO.setOrderId(res.getInt("order_id"));
		subscriptionOrderDTO.setOrderDate(res.getObject("order_date", LocalDateTime.class));
		subscriptionOrderDTO.setOrderPurchaseType(res.getString("purchase_type"));
		return subscriptionOrderDTO;
	}

}
