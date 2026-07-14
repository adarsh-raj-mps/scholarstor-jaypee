package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import org.springframework.jdbc.core.RowMapper;

import com.mps.common.model.UserArticlePurchaseDTO;

public class ArticlePurchaseInfoMapper implements RowMapper<UserArticlePurchaseDTO> {

	@Override
	public UserArticlePurchaseDTO mapRow(ResultSet res, int arg1) throws SQLException {
		UserArticlePurchaseDTO jrnSubsInfo = new UserArticlePurchaseDTO();
		jrnSubsInfo.setTitle(res.getString("title"));
		jrnSubsInfo.setStartDate(res.getObject("start_date", LocalDate.class));
		jrnSubsInfo.setEndDate(res.getObject("end_date", LocalDate.class));
		jrnSubsInfo.setExpiryDate(res.getObject("expiry_date", LocalDate.class));
		jrnSubsInfo.setSubscriptionCategoryName(res.getString("subscription_category_name"));
		jrnSubsInfo.setArticleId(res.getLong("article_id"));
		jrnSubsInfo.setArticleDoi(res.getString("article_doi"));
		jrnSubsInfo.setPrice(res.getFloat("price"));
		jrnSubsInfo.setPurchaseType(res.getString("purchase_type"));
		jrnSubsInfo.setCurrency(res.getString("currency"));
		return jrnSubsInfo;
	}

}
