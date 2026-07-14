package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.ArticleType;

public class ArticleTypeMapper implements RowMapper<ArticleType> {

	@Override
	public ArticleType mapRow(ResultSet res, int len) throws SQLException {
		ArticleType articleType = new ArticleType();
		articleType.setArticleTypeId(res.getInt("article_type_id"));
		articleType.setArticleTypeCode(res.getString("article_type_code"));
		articleType.setArticleType(res.getString("article_type"));
		return articleType;
	}

}
