package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.journal.dao.ArticleTypeDao;
import com.mps.journal.model.ArticleType;

@Repository("articleTypeDao")
public class ArticleTypeDaoImpl extends GenericDaoImpl<ArticleType, Long> implements ArticleTypeDao, RowMapper<ArticleType> {

	public ArticleTypeDaoImpl() {
		super(ArticleType.class);
	}

	@Override
	public String getTableName() {
		return "ref_article_type";
	}

	@Override
	public String getPrimaryKey() {
		return "article_type_id";
	}

	@Override
	public String getFields() {
		return "display_status,publisher_id,article_type,article_type_code";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public ArticleType mapRow(ResultSet rs, int rowNum) throws SQLException {
		ArticleType articleType = new ArticleType();
		articleType.setDisplayStatus(rs.getString("display_status"));
		articleType.setPublisherId(rs.getInt("publisher_id"));
		articleType.setArticleTypeId(rs.getInt("article_type_id"));
		articleType.setArticleType(rs.getString("article_type"));
		return articleType;
	}

	@Override
	public List<ArticleType> getAlArticleType() throws DataAccessException {
		return getAll();
	}

}
