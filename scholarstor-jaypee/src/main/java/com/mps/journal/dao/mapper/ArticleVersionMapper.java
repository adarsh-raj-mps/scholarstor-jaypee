package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.ArticleVersionDTO;

public class ArticleVersionMapper implements RowMapper<ArticleVersionDTO> {

	@Override
	public ArticleVersionDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
		ArticleVersionDTO articleVersion = new ArticleVersionDTO();
		articleVersion.setArticleId(rs.getLong("article_id"));
		articleVersion.setArticleVersionId(rs.getLong("article_version_id"));
		articleVersion.setArticleUrl(rs.getString("article_url"));
		articleVersion.setVersionCode(rs.getString("version_code"));
		return articleVersion;
	}

}
