package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.ArticleFundingData;

public class ArticleFundingMapper implements RowMapper<ArticleFundingData> {

	@Override
	public ArticleFundingData mapRow(ResultSet res, int rowNum) throws SQLException {
		ArticleFundingData articleFunding = new ArticleFundingData();
		articleFunding.setFundingData(res.getString("funding_data"));
		articleFunding.setFundingDataUrl(res.getString("funding_data_url"));
		return articleFunding;
	}

}
