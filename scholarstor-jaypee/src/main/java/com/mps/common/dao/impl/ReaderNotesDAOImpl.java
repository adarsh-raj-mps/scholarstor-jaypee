package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.ReaderNotesDAO;
import com.mps.common.model.ReaderNotes;

@Repository("readerNotesDAO")
public class ReaderNotesDAOImpl extends GenericDaoImpl<ReaderNotes, Long> implements ReaderNotesDAO, RowMapper<ReaderNotes> {

	public ReaderNotesDAOImpl() {
		super(ReaderNotes.class);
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
	public ReaderNotes mapRow(ResultSet rs, int arg1) throws SQLException {
		ReaderNotes readerNotes = new ReaderNotes();
		readerNotes.setNoteId(rs.getLong("note_id"));
		readerNotes.setNoteType(rs.getString("note_type"));
		readerNotes.setContentType(rs.getString("content_type"));
		readerNotes.setGenericId(rs.getLong("generic_id"));
		readerNotes.setNotesTitle(rs.getString("title"));
		readerNotes.setNotesData(rs.getString("note_data"));
		return readerNotes;
	}

	@Override
	public List<ReaderNotes> getNotesList(Long genericId, Long userId) {
		StringBuilder sb = new StringBuilder("SELECT rn.note_id, rn.note_type, rn.content_type, rn.generic_id, rn.title, rn.note_data ");
		sb.append(" FROM reader_notes rn, chapter ch");
		sb.append(" WHERE rn.content_type = '" + Constants.CONTENT_TYPE_NOTE + "' ");
		sb.append(" AND (rn.generic_id = ch.chapter_id AND rn.note_type = '" + Constants.INFO_TYPE_CHAPTER + "') ");
		sb.append(" AND rn.generic_id = ? AND rn.user_id = ?");
		sb.append(" ORDER BY rn.updated_date DESC");

		return getJDBC().query(sb.toString(), this, genericId, userId);
	}

	@Override
	public int saveNotes(ReaderNotes readerNotes) {
		String insertsql = "INSERT INTO reader_notes (note_type, content_type, generic_id, user_id, title, note_data) VALUES (?,?,?,?,?,?)";
		return getJDBC().update(insertsql, readerNotes.getNoteType(), readerNotes.getContentType(), readerNotes.getGenericId(), readerNotes.getUserId(), readerNotes.getNotesTitle(), readerNotes.getNotesData());

	}

	@Override
	public int updateNotes(ReaderNotes readerNotes) {
		String updateSQL = "UPDATE reader_notes SET title = ?, note_data = ? WHERE note_id = ?";
		return getJDBC().update(updateSQL, new Object[] { readerNotes.getNotesTitle(), readerNotes.getNotesData(), readerNotes.getNoteId() });

	}

	@Override
	public void deleteNote(Long noteId) {
		String deleteSQL = "DELETE FROM reader_notes WHERE note_id = ?";
		getJDBC().update(deleteSQL, noteId);
	}

	@Override
	public List<ReaderNotes> getUserReaderNotes(Long userId, int startCount, int itemPerPage) {

		StringBuilder sb = new StringBuilder("SELECT bk.isbn, ch.chapter_file_name,ch.chapter_title, rn.note_data, rn.title, rn.note_id ");
		sb.append("FROM book bk, chapter ch, reader_notes rn ");
		sb.append("WHERE ch.chapter_id = rn.generic_id AND ch.book_id = bk.book_id AND rn.user_id = ? ORDER BY rn.note_id DESC ");
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}
		return getJDBC().query(sb.toString(), new RowMapper<ReaderNotes>() {
			@Override
			public ReaderNotes mapRow(ResultSet rs, int rownumber) throws SQLException {
				ReaderNotes readerNotes = new ReaderNotes();
				readerNotes.setIsbn(rs.getString("isbn"));
				readerNotes.setChapterFileName(rs.getString("chapter_file_name"));
				readerNotes.setNotesDisplayTitle(rs.getString("chapter_title"));
				readerNotes.setNotesTitle(rs.getString("title"));
				readerNotes.setNotesData(rs.getString("note_data"));
				return readerNotes;
			}
		}, userId);
	}

	@Override
	public List<ReaderNotes> getReaderNotesBookCount(Long userId) {
		StringBuffer sb = new StringBuffer(" SELECT * from reader_notes where user_id=? ");
		return getJDBC().query(sb.toString(), new RowMapper<ReaderNotes>() {
			@Override
			public ReaderNotes mapRow(ResultSet rs, int rownumber) throws SQLException {
				ReaderNotes readerNotes = new ReaderNotes();
				readerNotes.setNotesTitle(rs.getString("title"));
				readerNotes.setNotesData(rs.getString("note_data"));
				return readerNotes;
			}
		}, userId);
	}

	@Override
	public List<ReaderNotes> getUserReaderJournalNotes(Long userId) {

		StringBuilder sb = new StringBuilder("SELECT reader_notes.title,reader_notes.note_data , article.article_doi");
		sb.append(" FROM reader_notes  ");
		sb.append(" LEFT JOIN article ON reader_notes.generic_id = article.article_id  ");
		sb.append(" where note_type='" + Constants.INFO_TYPE_ARTICLE + "'  AND reader_notes.user_id=? ");

		return getJDBC().query(sb.toString(), new RowMapper<ReaderNotes>() {
			@Override
			public ReaderNotes mapRow(ResultSet rs, int rownumber) throws SQLException {
				ReaderNotes readerNotes = new ReaderNotes();
				readerNotes.setArticleDoi(rs.getString("article_doi"));
				readerNotes.setNotesTitle(rs.getString("title"));
				readerNotes.setNotesData(rs.getString("note_data"));
				return readerNotes;
			}
		}, userId);
	}

	@Override
	public String fetchChapterFileName(String isbn, int pageNo) {
		StringBuilder sb = new StringBuilder("SELECT ch.chapter_file_name FROM chapter ch, book bk ");
		sb.append("WHERE ch.book_id = bk.book_id AND bk.isbn = ? AND (? BETWEEN first_page AND last_page)");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<String>(String.class), isbn, pageNo);
	}
}
