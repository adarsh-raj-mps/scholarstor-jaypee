package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.ReaderAnnotationDAO;
import com.mps.common.model.ReaderAnnotation;

@Repository("readerAnnotationDAO")
public class ReaderAnnotationDAOImpl extends GenericDaoImpl<ReaderAnnotation, Long> implements ReaderAnnotationDAO, RowMapper<ReaderAnnotation> {

	public ReaderAnnotationDAOImpl() {
		super(ReaderAnnotation.class);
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
	public ReaderAnnotation mapRow(ResultSet rs, int arg1) throws SQLException {
		ReaderAnnotation readerNotes = new ReaderAnnotation();
		readerNotes.setAnnotationId(rs.getLong("annotation_id"));
		readerNotes.setAnnotationType(rs.getString("annotation_type"));
		readerNotes.setGenericId(rs.getLong("generic_id"));
		readerNotes.setDivId(rs.getString("div_id"));
		readerNotes.setSelectedText(rs.getString("selected_text"));
		return readerNotes;
	}

	@Override
	public List<ReaderAnnotation> getAnnotations(Long chapterId, Long userId, String annotationType) {
		StringBuilder sb = new StringBuilder("SELECT ra.annotation_id, ra.annotation_type, ra.generic_id, ra.div_id, ra.selected_text ");
		sb.append(" FROM reader_annotations ra, chapter ch");
		sb.append(" WHERE ra.annotation_type = ? ");
		sb.append(" AND (ra.generic_id = ch.chapter_id AND ra.annotation_for = '" + Constants.INFO_TYPE_CHAPTER + "') ");
		sb.append(" AND ra.generic_id = ? AND ra.user_id = ?");

		return getJDBC().query(sb.toString(), this, annotationType, chapterId, userId);
	}

	@Override
	public int saveAnnotation(ReaderAnnotation readerAnnotation) {
		String insertsql = "INSERT INTO reader_annotations (annotation_for, annotation_type, generic_id, user_id, div_id, selected_text) VALUES (?,?,?,?,?,?)";
		return getJDBC().update(insertsql, readerAnnotation.getAnnotationFor(), readerAnnotation.getAnnotationType(), readerAnnotation.getGenericId(), readerAnnotation.getUserId(), readerAnnotation.getDivId(), readerAnnotation.getSelectedText());

	}

	@Override
	public void deleteAnnotation(Long annotationId) {
		String deleteSQL = "DELETE FROM reader_annotations WHERE annotation_id = ?";
		getJDBC().update(deleteSQL, annotationId);
	}

	@Override
	public List<ReaderAnnotation> getAnnotationsIds(ReaderAnnotation readerAnnotation) {
		StringBuilder sb = new StringBuilder("SELECT ra.annotation_id");
		sb.append(" FROM reader_annotations ra");
		sb.append(" WHERE ra.annotation_type = ? ");
		sb.append(" AND ra.annotation_for = '" + Constants.INFO_TYPE_CHAPTER + "' ");
		sb.append(" AND ra.generic_id = ? AND ra.user_id = ? AND selected_text = ? ");

		List<ReaderAnnotation> annotationIds = getJDBC().query(sb.toString(), new Object[] { readerAnnotation.getAnnotationType(), readerAnnotation.getGenericId(), readerAnnotation.getUserId(), readerAnnotation.getSelectedText() }, new RowMapper<ReaderAnnotation>() {
			@Override
			public ReaderAnnotation mapRow(ResultSet rs, int rownumber) throws SQLException {
				ReaderAnnotation readerAnnotation = new ReaderAnnotation();
				readerAnnotation.setAnnotationId(rs.getLong("annotation_id"));
				return readerAnnotation;
			}
		});

		if (CollectionUtils.isNotEmpty(annotationIds)) {
			return annotationIds;
		}
		return null;
	}

	@Override
	public void deleteAnnotation(List<ReaderAnnotation> annotationsIds) {
		String deleteSQL = "DELETE FROM reader_annotations WHERE annotation_id in  (:annotationsIds) ";

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("annotationsIds", Arrays.asList(annotationsIds));
		namedParameterJdbcTemplate.update(deleteSQL, parameters);
		//getJDBC().update(deleteSQL, annotationsIds);
	}
}
