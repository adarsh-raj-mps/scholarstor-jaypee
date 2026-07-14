package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.ArticleCustomData;

public class ArticleCustomDataMapper implements RowMapper<ArticleCustomData> {

	@Override
	public ArticleCustomData mapRow(ResultSet rset, int rowno) throws SQLException {
		ArticleCustomData articleCustomData = new ArticleCustomData();
		articleCustomData.setArticeDOI(rset.getString("article_doi"));
		articleCustomData.setDataName(rset.getString("custom_data_key"));
		articleCustomData.setDataValue(rset.getString("custom_data_value"));

		return articleCustomData;
	}

}
