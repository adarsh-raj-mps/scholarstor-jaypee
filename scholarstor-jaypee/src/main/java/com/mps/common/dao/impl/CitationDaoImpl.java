package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.ICitationDao;
import com.mps.common.model.CitationDTO;

@Repository("iCitationDao")
public class CitationDaoImpl extends GenericDaoImpl<CitationDTO, Long> implements ICitationDao, RowMapper<CitationDTO> {

	public CitationDaoImpl() {
		super(CitationDTO.class);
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
	public CitationDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		CitationDTO citation = new CitationDTO();

		if (Constants.INFO_TYPE_ARTICLE.equals(rs.getString("artifact_type"))) {
			citation.setArtifactDoi(rs.getString("article_doi"));
			citation.setArtifactTitle(rs.getString("title"));
			citation.setPublisherName(rs.getString("publisher_name"));
			if (rs.getDate("online_publish_date") != null) {
				citation.setPublicationDate(rs.getObject("online_publish_date", LocalDate.class));
			}
			citation.setTitle(rs.getString("journal_title"));
			citation.setVolume(rs.getString("volume_no"));
			citation.setIssueNumber(rs.getString("number"));
			citation.setFirstPage(rs.getString("first_page"));
			citation.setLastPage(rs.getString("last_page"));
			citation.setIssnISBN(rs.getString("e_issn"));
			citation.setArtifactId(rs.getLong("article_id"));
			citation.setPublicationYear(rs.getString("year"));
			citation.setJournalShortName(rs.getString("journal_short_name"));
		} else {
			citation.setArtifactDoi(rs.getString("doi"));
			citation.setArtifactTitle(rs.getString("chapter_title"));
			citation.setPublisherName(rs.getString("publisher_name"));

			citation.setMainId(rs.getLong("book_id"));
			citation.setTitle(rs.getString("book_title"));
			citation.setIssnISBN(rs.getString("isbn"));
			citation.setArtifactId(rs.getLong("chapter_id"));
			citation.setPublicationYear(rs.getString("year"));
		}

		return citation;
	}

	@Override
	@Transactional
	public CitationDTO getArticleCitation(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT 'Article' AS artifact_type, art.article_id, art.article_doi, art.title, art.first_page, art.last_page, art.display_status,art.journal_id, art.online_publish_date, jour.journal_title,jour.journal_short_name, iss.number, vol.volume_no, vol.year, jour.e_issn, publish.publisher_name ");
		sb.append("FROM article art INNER JOIN (journal jour, publisher publish) ");
		sb.append("ON (jour.journal_id = art.journal_id AND publish.publisher_id = art.publisher_id) ");
		sb.append("LEFT JOIN volume vol ON (art.volume_id = vol.volume_id AND vol.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "') ");
		sb.append("LEFT JOIN issue iss ON (art.issue_id = iss.issue_id AND iss.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "') ");
		sb.append("WHERE art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND art.article_id = ?");

		List<CitationDTO> citationList = getJDBC().query(sb.toString(), this, articleId);

		if (citationList != null && !citationList.isEmpty()) {
			return citationList.get(0);
		}

		return null;
	}

	@Override
	@Transactional
	public CitationDTO getChapterCitation(Long chapterId) {
		StringBuilder sb = new StringBuilder("SELECT 'Chapter' AS artifact_type, bk.publishing_year AS year, ch.book_id, bk.isbn, bk.book_title,");
		sb.append(" ch.chapter_id, ch.doi, ch.chapter_title, p.publisher_name");
		sb.append(" FROM chapter ch INNER JOIN (book bk, publisher p) ON (bk.book_id = ch.book_id AND p.publisher_id = bk.publisher_id)");
		sb.append("WHERE ch.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ch.chapter_id = ?");

		List<CitationDTO> citationList = getJDBC().query(sb.toString(), this, chapterId);

		if (citationList != null && !citationList.isEmpty()) {
			return citationList.get(0);
		}

		return null;
	}
}
