package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.dao.IBrowseArticlePathDao;
import com.mps.journal.model.ArticlePathParam;

@Repository("ibrowseArticlePathDao")
public class BrowseArticlePathParamDaoImpl extends GenericDaoImpl<ArticlePathParam, Long> implements IBrowseArticlePathDao, RowMapper<ArticlePathParam> {

	public BrowseArticlePathParamDaoImpl() {
		super(ArticlePathParam.class);
	}

	@Override
	public String getTableName() {
		return null;
	}

	@Override
	public String getPrimaryKey() {
		return null;
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return null;
	}

	@Override
	public ArticlePathParam mapRow(ResultSet rs, int arg1) throws SQLException {
		ArticlePathParam articlePathParam = new ArticlePathParam();
		articlePathParam.setPubCode(rs.getString("pub_code"));
		articlePathParam.setjCode(rs.getString("journal_code"));
		articlePathParam.setIssue(rs.getString("number"));
		articlePathParam.setVolume(rs.getString("volume"));
		return articlePathParam;
	}

	@Override
	@Transactional
	public List<ArticlePathParam> getPath(String articleDoi) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT jour.journal_code, jour.pub_code, issue.number, issue.volume FROM article art, journal jour, issue issue ");
		sb.append("WHERE art.article_doi = ? AND art.journal_id = issue.journal_id AND art.journal_id = jour.journal_id AND issue.issue_id = art.issue");
		return getJDBC().query(sb.toString(), this);
	}

}
