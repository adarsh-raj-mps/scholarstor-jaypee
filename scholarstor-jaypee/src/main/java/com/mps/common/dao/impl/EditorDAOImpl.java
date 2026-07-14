package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.EditorDAO;
import com.mps.common.model.Editor;

@Repository("editorDao")
public class EditorDAOImpl extends GenericDaoImpl<Editor, Long> implements EditorDAO, RowMapper<Editor> {

	public EditorDAOImpl() {
		super(Editor.class);
	}

	@Override
	public String getTableName() {
		return "editor";
	}

	@Override
	public String getPrimaryKey() {
		return "editor_id";
	}

	@Override
	public String getFields() {
		return "publisher_id, journal_id, first_name, last_name, editor_type_id, designation, institute, email, url, editor_image, phone, mailing_address";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + ", " + getFields();
	}

	@Override
	public Editor mapRow(ResultSet rs, int rowNum) throws SQLException {
		Editor editor = new Editor();
		editor.setEditorId(rs.getLong("editor_id"));
		editor.setPublisherId(rs.getLong("publisher_id"));
		editor.setFirstName(rs.getString("first_name"));
		editor.setLastName(rs.getString("last_name"));
		editor.setDesignation(rs.getString("designation"));
		editor.setInstitute(rs.getString("institute"));
		editor.setEmail(rs.getString("email"));
		editor.setUrl(rs.getString("url"));
		editor.setEditorImage(rs.getString("editor_image"));
		editor.setPhone(rs.getString("phone"));
		editor.setMailingAddress(rs.getString("mailing_address"));
		editor.setOrcid(rs.getString("orcid"));
		editor.setFieldsOfInterest(rs.getString("fields_of_interest"));
		editor.setRecentPublications(rs.getString("recent_publications"));
		return editor;
	}

	@Override
	public List<Editor> getEditorsById(Long typeId) {
		StringBuilder sb = new StringBuilder("SELECT e.editor_id, e.first_name, e.last_name, ret.editor_type ");
		sb.append(" FROM editor e, ref_editor_type ret, map_journal_editor mje");
		sb.append(" WHERE e.editor_id = mje.editor_id AND mje.editor_type_id = ret.editor_type_id");
		sb.append(" AND mje.journal_id = ?");
		sb.append(" ORDER BY mje.seq_no");
		return getJDBC().query(sb.toString(), new RowMapper<Editor>() {
			@Override
			public Editor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Editor editor = new Editor();
				editor.setEditorId(rs.getLong("editor_id"));
				editor.setFirstName(rs.getString("first_name"));
				editor.setLastName(rs.getString("last_name"));
				editor.setEditorType(rs.getString("editor_type"));
				return editor;
			}
		}, typeId);
	}
	@Override
	public int getJournalEditorCount() {
		StringBuilder sb = new StringBuilder("SELECT COUNT(DISTINCT(e.editor_id)) ");
		sb.append(" FROM journal j, map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret");
		sb.append(" WHERE j.journal_id = mjet.journal_id");
		sb.append(" AND mjet.journal_editor_type_id = mje.journal_editor_type_id");
		sb.append(" AND mjet.editor_type_id = ret.editor_type_id");
		sb.append(" AND mje.editor_id = e.editor_id");
		sb.append(" AND e.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<>(Integer.class));
	}

	@Override
	public List<Editor> getEditorsByCode(String typeCode) {
		StringBuilder sb = new StringBuilder("SELECT e.title, e.editor_id, e.phone, e.first_name, e.last_name, e.middle_name, ret.editor_type, e.qualification, e.designation, e.institute, e.organisation_division, mjet.seq_no, e.email, e.mailing_address ");
		sb.append(" FROM journal j, map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret");
		sb.append(" WHERE j.journal_id = mjet.journal_id");
		sb.append(" AND mjet.journal_editor_type_id = mje.journal_editor_type_id");
		sb.append(" AND mjet.editor_type_id = ret.editor_type_id");
		sb.append(" AND mje.editor_id = e.editor_id");
		sb.append(" AND j.journal_code = ? AND e.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" ORDER BY mjet.seq_no, mje.seq_no");
		return getJDBC().query(sb.toString(), new RowMapper<Editor>() {
			@Override
			public Editor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Editor editor = new Editor();
				editor.setEditorId(rs.getLong("editor_id"));
				editor.setTitle(rs.getString("title"));
				editor.setFirstName(rs.getString("first_name"));
				editor.setLastName(rs.getString("last_name"));
				editor.setEditorType(rs.getString("editor_type"));
				editor.setDesignation(rs.getString("designation"));
				editor.setQualification(rs.getString("qualification"));
				editor.setInstitute(rs.getString("institute"));
				editor.setOrganisationDivision(rs.getString("organisation_division"));
				editor.setMiddleName(rs.getString("middle_name"));
				editor.setEditorTypeSeqNo(rs.getInt("seq_no"));
				editor.setEmail(rs.getString("email"));
				editor.setMailingAddress(rs.getString("mailing_address"));
				editor.setPhone(rs.getString("phone"));
				return editor;
			}
		}, typeCode);
	}

	@Override
	public Editor getEditorDetails(Long editorId) {
		StringBuilder sb = new StringBuilder("SELECT e.editor_id, e.publisher_id, e.first_name, e.last_name, e.designation, ");
		sb.append("e.institute, e.email, e.url, e.editor_image, e.phone, e.mailing_address, e.orcid, e.fields_of_interest, ");
		sb.append("e.recent_publications FROM editor e ");
		sb.append("WHERE e.editor_id = ? AND e.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<Editor> editor = getJDBC().query(sb.toString(), this, editorId);
		return editor.get(0);
	}

	@Override
	public List<Editor> getEditorInChiefList(String editorType) {

		StringBuilder sb = new StringBuilder();
		if (Constants.INFO_TYPE_JOURNAL.equals(editorType)) {
			sb.append("SELECT e.editor_id, e.first_name, e.last_name, e.editor_image, ret.editor_type, j.journal_code, j.journal_title, j.journal_url ");
			sb.append(" FROM journal j");
			sb.append(" JOIN map_journal_editor mje ON j.journal_id = mje.journal_id");
			sb.append(" JOIN map_journal_editor_type mjet ON mje.journal_editor_type_id = mjet.journal_editor_type_id");
			sb.append(" JOIN ref_editor_type ret ON (ret.editor_type_id = mjet.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			sb.append(" JOIN editor e ON e.editor_id = mje.editor_id");

		return getJDBC().query(sb.toString(), new RowMapper<Editor>() {
			@Override
			public Editor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Editor editor = new Editor();
				editor.setEditorId(rs.getLong("editor_id"));
				editor.setFirstName(rs.getString("first_name"));
				editor.setLastName(rs.getString("last_name"));
				editor.setEditorImage(rs.getString("editor_image"));
				editor.setJournalCode(rs.getString("journal_code"));
				editor.setJournalTitle(rs.getString("journal_title"));
				editor.setUrl(rs.getString("journal_url"));
				return editor;
			}
		});
		}

		return Collections.emptyList();
	}

}
