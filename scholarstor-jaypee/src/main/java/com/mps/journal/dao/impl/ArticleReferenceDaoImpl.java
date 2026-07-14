package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.ArticleReferenceDao;
import com.mps.journal.model.ArticleRefData;

@Repository("articleReferenceDao")
public class ArticleReferenceDaoImpl extends GenericDaoImpl<ArticleRefData, Long> implements ArticleReferenceDao, RowMapper<ArticleRefData> {

	public ArticleReferenceDaoImpl() {
		super(ArticleRefData.class);
	}

	@Override
	public String getTableName() {
		return "article_ref_data";
	}

	@Override
	public String getPrimaryKey() {
		return "article_ref_data_id";
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public ArticleRefData mapRow(ResultSet rs, int rowNum) throws SQLException {
		ArticleRefData articleRefData = new ArticleRefData();
		articleRefData.setRefType(rs.getString("ref_pub_type"));
		articleRefData.setPubmedUrl(rs.getString("pubmed_url"));
		articleRefData.setCrossrefUrl(rs.getString("crossref_url"));
		articleRefData.setReferenceData(rs.getString("reference_data"));
		articleRefData.setExternalUrl(rs.getString("external_url"));
		articleRefData.setBibId(rs.getString("article_bib_id"));
		articleRefData.setTitle(rs.getString("title"));
		articleRefData.setAuthors(rs.getString("authors"));
		articleRefData.setMainTitle(rs.getString("main_title"));
		articleRefData.setVolume(rs.getString("volume"));
		articleRefData.setIssue(rs.getString("issue"));
		articleRefData.setFirstPage(rs.getString("first_page"));
		articleRefData.setLastPage(rs.getString("last_page"));
		articleRefData.setTitleYear(rs.getString("title_year"));
		articleRefData.setPlainReferenceData(ScholarStorUtilities.html2text(rs.getString("reference_data")));
		return articleRefData;
	}

	@Override
	public List<ArticleRefData> getArticleReferenceDataByArticleId(Long articleId) throws DataAccessException {
		StringBuilder queryStr = new StringBuilder("SELECT");
		queryStr.append(" arref.ref_pub_type, arref.pubmed_url, arref.crossref_url, arref.reference_data, arref.external_url, arref.article_bib_id,");
		queryStr.append(" arref.title, arref.authors, arref.main_title, arref.volume, arref.issue, arref.first_page, arref.last_page, arref.title_year");
		queryStr.append(" FROM article_ref_data arref, article art");
		queryStr.append(" WHERE art.article_id = arref.article_id ");
		queryStr.append(" AND arref.article_id = ?");
		queryStr.append(" AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(queryStr.toString(), new Object[] { articleId }, this);
	}

}
