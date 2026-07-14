package com.mps.book.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.mps.book.dao.ChapterDAO;
import com.mps.book.mapper.ChapterBasicDetailMapper;
import com.mps.book.mapper.ChapterDetailsMapper;
import com.mps.book.model.Chapter;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Contributor;
import com.mps.common.model.SessionTrackingObject;

@Repository("chapterDAO")
public class ChapterDAOImpl extends GenericDaoImpl<Chapter, Long> implements ChapterDAO, RowMapper<Chapter> {

	public ChapterDAOImpl() {
		super(Chapter.class);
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
	public Chapter mapRow(ResultSet rs, int arg1) throws SQLException {
		Chapter chapter = new Chapter();
		chapter.setBookId(rs.getLong("book_id"));
		chapter.setChapterId(rs.getLong("chapter_id"));
		chapter.setChapterDoi(rs.getString("doi"));
		chapter.setChapterNo(rs.getString("chapter_no"));
		chapter.setTitle(rs.getString("chapter_title"));
		chapter.setFirstPage(rs.getString("first_page"));
		chapter.setLastPage(rs.getString("last_page"));
		chapter.setFileNamePrefix(rs.getString("chapter_file_name"));
		chapter.setChapterAccessType(rs.getString("access_type"));
		return chapter;
	}

	@Override
	public List<Chapter> getChapterList(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT ch.book_id, ch.chapter_id, ch.doi, ch.chapter_no, ch.chapter_title, ch.first_page, ch.last_page, ch.chapter_file_name, rat.access_type ,downloadable");
		sb.append(" FROM chapter ch, ref_access_type rat");
		sb.append(" WHERE ch.access_type_id = rat.access_type_id");
		sb.append(" AND ch.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ch.book_id = ?");
		sb.append(" ORDER BY ch.seq_no");
		List<Chapter> chapters = getJDBC().query(sb.toString(), new Object[] { bookId }, new RowMapper<Chapter>() {
			@Override
			public Chapter mapRow(ResultSet rs, int rownumber) throws SQLException {
				Chapter chapter = new Chapter();
				chapter.setBookId(rs.getLong("book_id"));
				chapter.setChapterId(rs.getLong("chapter_id"));
				chapter.setChapterDoi(rs.getString("doi"));
				chapter.setChapterNo(rs.getString("chapter_no"));
				chapter.setTitle(rs.getString("chapter_title"));
				chapter.setFirstPage(rs.getString("first_page"));
				chapter.setLastPage(rs.getString("last_page"));
				chapter.setFileNamePrefix(rs.getString("chapter_file_name"));
				chapter.setChapterAccessType(rs.getString("access_type"));
				chapter.setDownloadable(rs.getString("downloadable"));
				return chapter;
			}
		});

		if (CollectionUtils.isNotEmpty(chapters)) {
			return chapters;
		}

		return Collections.emptyList();
	}
	@Override
	public Chapter getChapterDetails(Long bookId, String chapterNo) {
		StringBuilder sb = new StringBuilder("SELECT ch.chapter_id, ch.book_id, ch.doi, ch.chapter_no, ch.chapter_title, ch.first_page, ch.last_page,(ch.last_page - ch.first_page) +1 as page_no, ch.description, ch.chapter_file_name, rat.access_type,");
		sb.append(" (Select GROUP_CONCAT(k.keyword_value SEPARATOR '~~') AS keywords FROM keywords k WHERE k.keyword_type = '" + Constants.INFO_TYPE_CHAPTER + "' AND k.generic_id = ch.chapter_id) AS keywords, ");
		sb.append(" (select GROUP_CONCAT(tx.subject_name SEPARATOR '~~') AS subject_name from taxonomy tx where tx.taxonomy_id in (select mbt.taxonomy_id from map_book_taxonomy mbt where mbt.book_id=ch.book_id)) as subject");
		sb.append(" FROM chapter ch, ref_access_type rat");
		sb.append(" WHERE ch.access_type_id = rat.access_type_id");
		sb.append(" AND ch.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ch.book_id = ? AND ch.chapter_file_name = ?");

		List<Chapter> chapterDetails = getJDBC().query(sb.toString(), new ChapterDetailsMapper(), bookId, chapterNo);

		if (CollectionUtils.isNotEmpty(chapterDetails)) {
			return chapterDetails.get(0);
		}
		return null;
	}

	@Override
	public Chapter getChapterDetailsByPage(Long bookId, String pageNo) {
		StringBuilder sb = new StringBuilder("SELECT ch.chapter_id, ch.book_id, ch.doi, ch.chapter_no, ch.chapter_title, ch.first_page, ch.last_page, ch.description, ch.chapter_file_name, rat.access_type,");
		sb.append(" (Select GROUP_CONCAT(k.keyword_value SEPARATOR '~~') AS keywords FROM keywords k WHERE k.keyword_type = '" + Constants.INFO_TYPE_CHAPTER + "'  AND k.generic_id = ch.chapter_id ) AS keywords,");
		sb.append(" (select GROUP_CONCAT(tx.subject_name SEPARATOR '~~') AS subject_name from taxonomy tx where tx.taxonomy_id in (select mbt.taxonomy_id from map_book_taxonomy mbt where mbt.book_id=ch.book_id)) as subject");
		sb.append(" FROM chapter ch, ref_access_type rat");
		sb.append(" WHERE ch.access_type_id = rat.access_type_id");
		sb.append(" AND ch.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ch.book_id = ?");
		sb.append(" AND (CAST(? AS UNSIGNED) BETWEEN CAST(ch.first_page AS UNSIGNED) AND CAST(ch.last_page AS UNSIGNED))");

		List<Chapter> chapterDetails = getJDBC().query(sb.toString(), new ChapterDetailsMapper(), bookId, pageNo);

		if (CollectionUtils.isNotEmpty(chapterDetails)) {
			return chapterDetails.get(0);
		}
		return null;
	}

	@Override
	public String getChapterPdfPath(Long chapterId) {
		StringBuilder sb = new StringBuilder("SELECT CONCAT(bk.isbn,'/', 'Chapters', '/pdf/',ch.chapter_file_name ) AS filePath FROM chapter ch, book bk ");
		sb.append("WHERE ch.book_id = bk.book_id AND ch.chapter_id = ?");

		List<String> pdfPaths = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), chapterId);

		if (CollectionUtils.isNotEmpty(pdfPaths)) {
			return pdfPaths.get(0);
		}

		return null;
	}

	@Override
	public List<Contributor> getChapterContributors(Long chapterId) {
		StringBuilder sb = new StringBuilder("SELECT mca.chapter_id, au.salutation, au.first_name, au.middle_name, au.last_name, au.suffix, au.email, group_concat(aus.setting_value SEPARATOR '~~') AS affs ");
		sb.append(" FROM author au ");
		sb.append(" LEFT JOIN author_settings aus ON (au.author_id = aus.author_id AND aus.setting_name = '" + Constants.AUTHOR_SETTINGS_AFFILIATION + "') ");
		sb.append(" JOIN map_chapter_author mca ON mca.author_id = au.author_id WHERE mca.chapter_id = ? ");
		sb.append(" GROUP BY au.author_id");
		sb.append(" ORDER BY mca.seq_no ");

		List<Contributor> contributors = getJDBC().query(sb.toString(), new Object[] { chapterId }, new RowMapper<Contributor>() {
			@Override
			public Contributor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Contributor chapterContributor = new Contributor();
				chapterContributor.setChapterId(rs.getLong("chapter_id"));
				chapterContributor.setSaluation(rs.getString("salutation"));
				chapterContributor.setFirstName(rs.getString("first_name"));
				chapterContributor.setMiddleName(rs.getString("middle_name"));
				chapterContributor.setLastName(rs.getString("last_name"));
				chapterContributor.setSuffix(rs.getString("suffix"));
				chapterContributor.setEmail(rs.getString("email"));
				chapterContributor.setAffiliations(StringUtils.isNotBlank(rs.getString("affs")) ? Arrays.asList(rs.getString("affs").split("~~")) : null);
				return chapterContributor;
			}
		});

		if (CollectionUtils.isNotEmpty(contributors)) {
			return contributors;
		}

		return Collections.emptyList();
	}

	@Override
	public List<Chapter> getSearchChapterDataByDoi(String doi) {
		String[] chapterDOIs = doi.split(",");
		StringBuilder sb = new StringBuilder("SELECT bs.book_id,chp.chapter_id,CONCAT(chp.chapter_no ,' ' ,chp.chapter_title) as chaptertitle, chp.description, chp.doi, chp.chapter_file_name,rat.access_type FROM chapter chp, book bs, book_settings bs1,");
		sb.append(" ref_access_type rat WHERE chp.access_type_id = rat.access_type_id AND bs.publish_status IN (" + getPublishStatusByEnvironment() + ") AND chp.book_id = bs.book_id");
		sb.append(" AND bs.book_id = bs1.book_id  AND chp.doi IN (:chapterDOIs) ");
		sb.append("AND chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY chapter_no ");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("chapterDOIs", Arrays.asList(chapterDOIs));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new ChapterBasicDetailMapper());
	}

	@Override
	public Chapter getChapterDetailsById(Long chapterId) {
		StringBuilder sb = new StringBuilder("SELECT bs.book_id,chp.chapter_id,CONCAT(chp.chapter_no ,' ' ,chp.chapter_title) as chaptertitle, chp.description, chp.doi, chp.chapter_file_name,rat.access_type FROM chapter chp, book bs, book_settings bs1,");
		sb.append(" ref_access_type rat WHERE chp.access_type_id = rat.access_type_id AND bs.publish_status IN (" + getPublishStatusByEnvironment() + ") AND chp.book_id = bs.book_id");
		sb.append(" AND bs.book_id = bs1.book_id  AND chp.chapter_id = ? ");
		sb.append("AND chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY chapter_no ");

		List<Chapter> chapterList = getJDBC().query(sb.toString(), new ChapterBasicDetailMapper(), chapterId);

		if (CollectionUtils.isNotEmpty(chapterList)) {
			return chapterList.get(0);
		}

		return null;
	}

	@Override
	public List<Chapter> getChapters(Long bookId, Long sectionId) {
		StringBuilder sb = new StringBuilder("SELECT ch.book_id, ch.chapter_id, ch.doi, ch.chapter_no, ch.chapter_title, ch.first_page, ");
		sb.append("ch.last_page, ch.chapter_file_name, rat.access_type  FROM chapter ch, ref_access_type rat WHERE ch.chapter_id IN ");
		sb.append("(SELECT msc.chapter_id FROM map_section_chapter msc WHERE msc.section_id = ? AND ch.book_id = ? )");
		sb.append("AND ch.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ch.access_type_id = rat.access_type_id  ORDER BY ch.seq_no");

		return getJDBC().query(sb.toString(), this, sectionId, bookId);
	}

	@Override
	public List<Chapter> getFavBookMarksDetails(Long userId, int startCount, int itemPerPage, SessionTrackingObject sto) {
		StringBuilder sb = new StringBuilder("SELECT ");
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
		sb.append(" DISTINCT (uf.favourite_id),b.book_id, b.isbn, ch.chapter_file_name, ch.chapter_id, ch.chapter_title FROM user_favourite uf ");
		sb.append(" JOIN chapter ch ON (ch.chapter_id = uf.favourite_type_id AND uf.favourite_type ='" + Constants.INFO_TYPE_CHAPTER + "') ");
		sb.append(" JOIN book b ON b.book_id = ch.book_id ");
		sb.append(" JOIN map_institution_purchase mip ON (b.book_id=mip.artifact_id AND artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" WHERE uf.user_id = ? AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" " );
		sb.append(" AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ORDER BY uf.favourite_id DESC ");
		}
		else {
		sb.append(" b.isbn,b.book_id, ch.chapter_file_name,ch.chapter_id,ch.chapter_title ");
		sb.append(" FROM book b INNER JOIN chapter ch ON b.book_id =ch.book_id LEFT JOIN user_favourite uf ON  uf.favourite_type_id=ch.chapter_id ");
		//sb.append("left join chapter ch ON (uf.favourite_id = ch.chapter_id) ");
		sb.append(" where uf.favourite_type = '" + Constants.INFO_TYPE_CHAPTER + "' AND user_id=? ORDER BY uf.favourite_id DESC ");
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}
		return getJDBC().query(sb.toString(), new RowMapper<Chapter>() {
			@Override
			public Chapter mapRow(ResultSet rs, int rownumber) throws SQLException {
				Chapter chapter = new Chapter();
				chapter.setChapterId(rs.getLong("chapter_id"));
				chapter.setIsbn(rs.getString("isbn"));
				chapter.setTitle(rs.getString("chapter_title"));
				chapter.setFileNamePrefix(rs.getString("chapter_file_name"));
				chapter.setBookId(rs.getLong("book_id"));

				return chapter;
			}
		}, userId);
	}

	@Override
	public List<Chapter> getBookMarksCount(Long userId, SessionTrackingObject sto) {
		StringBuilder sb = new StringBuilder(" SELECT ");
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(" DISTINCT (uf.favourite_id),b.book_id, b.isbn, ch.chapter_file_name, ch.chapter_id, ch.chapter_title FROM user_favourite uf ");
			sb.append(" JOIN chapter ch ON (ch.chapter_id = uf.favourite_type_id AND uf.favourite_type ='" + Constants.INFO_TYPE_CHAPTER + "') ");
			sb.append(" JOIN book b ON b.book_id = ch.book_id ");
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id=mip.artifact_id AND artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
			sb.append(" WHERE uf.user_id = ? AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" " );
			sb.append(" AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		}
		else {
		sb.append(" * from chapter ch,user_favourite uf");
		sb.append(" where ch.chapter_id=uf.favourite_type_id AND uf.favourite_type='" + Constants.INFO_TYPE_CHAPTER + "' AND uf.user_id=?");
		}
		return getJDBC().query(sb.toString(), new RowMapper<Chapter>() {
			@Override
			public Chapter mapRow(ResultSet rs, int rownumber) throws SQLException {
				Chapter chapter = new Chapter();
				//readerNotes.setIsbn(rs.getString("isbn"));
				//readerNotes.setChapterFileName(rs.getString("chapter_file_name"));
				chapter.setChapterId(rs.getLong("chapter_id"));
				chapter.setTitle(rs.getString("chapter_title"));
				chapter.setFileNamePrefix(rs.getString("chapter_file_name"));
				return chapter;
			}
		}, userId);
	}

	@Override
	public void deleteBookMarks(Long bkId, Long userId) {
		String deleteSQL = "DELETE FROM user_favourite WHERE favourite_type_id = ? AND user_id = ? AND favourite_type = '" + Constants.INFO_TYPE_CHAPTER + "' ";
		getJDBC().update(deleteSQL, bkId, userId);
	}

	@Override
	public List<Chapter> getChaptersByVolume(Long bookId, Long volumeId) {
		StringBuilder sb = new StringBuilder("SELECT * from (SELECT ch.book_id, ch.chapter_id, ch.doi, ch.chapter_no, ch.chapter_title, ch.first_page, ch.seq_no,ch.last_page,ch.downloadable ,");
		sb.append("  ch.chapter_file_name, rat.access_type  FROM chapter ch, ref_access_type rat WHERE ch.chapter_id IN ");
		sb.append("(SELECT msc.chapter_id FROM map_section_chapter msc WHERE msc.section_id IN (SELECT section_id FROM map_book_volume_section WHERE volume_id = ?) )");
		sb.append(" AND ch.book_id = ? AND ch.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ch.access_type_id = rat.access_type_id ");
		sb.append(" UNION DISTINCT ");
		sb.append(" SELECT ch.book_id, ch.chapter_id, ch.doi, ch.chapter_no, ch.chapter_title, ch.first_page,ch.seq_no, ch.last_page,ch.downloadable , ");
		sb.append(" ch.chapter_file_name, rat.access_type  FROM chapter ch, ref_access_type rat WHERE ch.chapter_id IN (SELECT chapter_id ");
		sb.append(" from map_volume_chapter where volume_id =?) AND ch.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ch.access_type_id = rat.access_type_id ) as i  ORDER BY seq_no ");
		List<Chapter> chapters = getJDBC().query(sb.toString(), new Object[] { volumeId, bookId, volumeId }, new RowMapper<Chapter>() {
			@Override
			public Chapter mapRow(ResultSet rs, int rownumber) throws SQLException {
				Chapter chapter = new Chapter();
				chapter.setBookId(rs.getLong("book_id"));
				chapter.setChapterId(rs.getLong("chapter_id"));
				chapter.setChapterDoi(rs.getString("doi"));
				chapter.setChapterNo(rs.getString("chapter_no"));
				chapter.setTitle(rs.getString("chapter_title"));
				chapter.setFirstPage(rs.getString("first_page"));
				chapter.setLastPage(rs.getString("last_page"));
				chapter.setFileNamePrefix(rs.getString("chapter_file_name"));
				chapter.setChapterAccessType(rs.getString("access_type"));
				chapter.setDownloadable(rs.getString("downloadable"));
				return chapter;
			}
		});
		if (CollectionUtils.isNotEmpty(chapters)) {
			return chapters;
		}

		return Collections.emptyList();
	}

	@Override
	public List<Chapter> getSearchCiplaChapterDataByDoi(String doi, String category) {
		String[] article = doi.split(",");
		StringBuilder sb = new StringBuilder("SELECT bs.book_id,chp.chapter_id,CONCAT(chp.chapter_no ,' ' ,chp.chapter_title) as chaptertitle, chp.description, chp.doi, chp.chapter_file_name,rat.access_type FROM chapter chp,  book_settings bs1,ref_access_type rat,book bs ");
		sb.append(" INNER JOIN speciality_content specon  ON specon.generic_id=bs.book_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id WHERE chp.access_type_id = rat.access_type_id AND bs.publish_status IN (" + getPublishStatusByEnvironment()
				+ ") AND chp.book_id = bs.book_id");
		sb.append(" AND bs.book_id = bs1.book_id  AND chp.doi IN (:articleId) AND spec.speciality_name=:speciality ");
		sb.append(" AND chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY chapter_no ");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("articleId", Arrays.asList(article));
		parameters.addValue("speciality", category);
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new ChapterBasicDetailMapper());
	}
}
