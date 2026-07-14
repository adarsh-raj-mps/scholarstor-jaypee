package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.model.HighlightedFigure;
import com.mps.journal.dao.IHighlightedFiguresDao;

@Repository("ibrowseHighlightedFiguresDao")
public class HighlightedFiguresDaoImpl extends GenericDaoImpl<HighlightedFigure, Long> implements IHighlightedFiguresDao, RowMapper<HighlightedFigure> {

	public HighlightedFiguresDaoImpl() {
		super(HighlightedFigure.class);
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
	public HighlightedFigure mapRow(ResultSet rs, int arg1) throws SQLException {

		final int MINLENGTH = 3;
		ResultSetMetaData rsMetaData = rs.getMetaData();
		int numberOfColumns = rsMetaData.getColumnCount();

		HighlightedFigure highlightedfigure = new HighlightedFigure();
		highlightedfigure.setId(rs.getInt("figure_id"));
		highlightedfigure.setDoi(rs.getString("article_doi"));
		highlightedfigure.setImage(rs.getString("image_name"));
		if (numberOfColumns > MINLENGTH) {
			highlightedfigure.setLabel(rs.getString("label"));
			highlightedfigure.setCaption(rs.getString("caption"));
		}
		return highlightedfigure;

	}

	@Override
	public List<HighlightedFigure> getHighlightedFigure(String doi, int limit) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT hf.figure_id, art.article_doi, CONCAT(hf.image_path, hf.image_name) AS image_name FROM highlighted_figure hf, article art WHERE hf.article_id = art.article_Id AND art.article_doi = ? AND hf.highlighted_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "'");
		if (limit != 0) {
			sb.append(" LIMIT " + limit);
		}
		return getJDBC().query(sb.toString(), this, doi);
	}
	
	@Override
	public List<HighlightedFigure> highlightedFigureFolderPath(List<String> doi) throws DataAccessException {
		String[] doI = doi.stream().toArray(String[] ::new);
		StringBuilder sb = new StringBuilder("SELECT hf.figure_id, art.article_doi, CONCAT(hf.image_path, hf.image_name) AS image_name FROM highlighted_figure hf, article art WHERE hf.article_id = art.article_Id AND art.article_doi AND art.article_doi IN(:doI)  AND hf.highlighted_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "'");		
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("doI", Arrays.asList(doI));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, this);
	}

	@Override
	public List<HighlightedFigure> getHighlightedFigureForArticle(String doi, int limit) {
		StringBuilder sb = new StringBuilder("SELECT hf.figure_id, art.article_doi, hf.image_name, hf.label, hf.caption FROM highlighted_figure hf, article art WHERE hf.article_id = art.article_Id AND art.article_doi = ? AND hf.highlighted_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (limit != 0) {
			sb.append(" LIMIT " + limit);
		}
		return getJDBC().query(sb.toString(), this, doi);
	}

}
