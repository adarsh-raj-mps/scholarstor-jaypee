package com.mps.book.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.book.dao.SectionDAO;
import com.mps.book.model.Section;
import com.mps.common.dao.impl.GenericDaoImpl;

@Repository("sectionDAO")
public class SectionDAOImpl extends GenericDaoImpl<Section, Long> implements SectionDAO, RowMapper<Section> {

	public SectionDAOImpl() {
		super(Section.class);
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
	public Section mapRow(ResultSet rs, int arg1) throws SQLException {
		Section section = new Section();
		section.setBookId(rs.getLong("book_id"));
		section.setSectionId(rs.getLong("section_id"));
		section.setSectionNo(rs.getString("section_no"));
		section.setSectionName(rs.getString("section_name"));
		return section;
	}

	@Override
	public List<Section> getBookSections(Long bookId, String bookContentType) {
		StringBuilder sb = new StringBuilder("SELECT bs.book_id, bs.section_id, bs.section_no, bs.section_name");
		sb.append(" FROM book_section bs, book b");
		sb.append(" WHERE b.book_id = bs.book_id AND b.book_id = ? AND b.content_type =? ");
		sb.append(" order by bs.section_name");
		return getJDBC().query(sb.toString(), this, bookId, bookContentType);
	}

	@Override
	public List<Section> getBookSectionsByVolume(Long bookId, String bookContentType, Long volumeId) {

		StringBuilder sb = new StringBuilder("SELECT bs.book_id, bs.section_id, bs.section_no, bs.section_name ");
		sb.append("FROM book_section bs JOIN book b ON (b.book_id = bs.book_id AND b.content_type = ? ) ");
		sb.append("JOIN (map_book_volume_section mbvs, book_volume bv) ON (mbvs.book_id = b.book_id AND ");
		sb.append("mbvs.volume_id =  bv.volume_id AND mbvs.section_id = bs.section_id AND b.book_id = bv.book_id AND mbvs.volume_id=? ) WHERE b.book_id = ? ");
		sb.append("ORDER BY bv.volume_id, bs.section_name ");
		return getJDBC().query(sb.toString(), this, bookContentType, volumeId, bookId);
	}

}
