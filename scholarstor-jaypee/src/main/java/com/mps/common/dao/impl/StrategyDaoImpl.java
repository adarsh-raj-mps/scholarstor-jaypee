package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.book.model.BookResourceBean;
import com.mps.common.Constants;
import com.mps.common.dao.IStrategyDao;
import com.mps.common.model.ResourceBean;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.journal.model.JournalResourceBean;

@Repository("istrategyDao")
public class StrategyDaoImpl extends GenericDaoImpl<ResourceBean, Long> implements IStrategyDao, RowMapper<ResourceBean> {

	public StrategyDaoImpl() {
		super(ResourceBean.class);
	}

	@Override
	@Transactional
	public List<ResourceBean> getStrategyByArtId(String articleId) {
		StringBuilder sqlQuery = new StringBuilder("SELECT mpsart.article_id, mpsart.article_doi, mpsart.title, mpsart.article_url, mpsart.journal_id, mpsart.print_publish_date, mpsart.online_publish_date, mpsart.aop_date, mpsart.article_folder_name, mpsart.article_file_name, refat.access_type AS article_access, jour.journal_code, pub.publisher_id, pub.publisher_code, mav.version_code, js.setting_value AS jCodeAlias, jour.journal_title, cmap.region_id");
		sqlQuery.append(" FROM article mpsart ");
		sqlQuery.append(" INNER JOIN (publisher pub, ref_access_type refat, journal jour, map_article_version mav, ref_region_country_map cmap) ON (mpsart.publisher_id = pub.publisher_id AND mpsart.access_type_id = refat.access_type_id AND mpsart.journal_id = jour.journal_id AND pub.country_id = cmap.country_id AND mav.article_version_id = mpsart.article_id) ");
		sqlQuery.append(" LEFT JOIN journal_settings js ON (jour.journal_id = js.journal_id  AND js.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "') ");
		sqlQuery.append(" WHERE mpsart.article_doi = ? ORDER BY mpsart.volume_id DESC");
		return getJDBC().query(sqlQuery.toString(), this, articleId);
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
	public ResourceBean mapRow(ResultSet rs, int arg1) throws SQLException {
		ResourceBean resourceBean = new ResourceBean();
		resourceBean.setArticleDoi(rs.getString("article_doi"));
		resourceBean.setArticleId(rs.getLong("article_id"));
		resourceBean.setArticlePubId(rs.getLong("publisher_id"));
		resourceBean.setJournalId(rs.getLong("journal_id"));
		resourceBean.setTitle(rs.getString("title"));
		resourceBean.setStrategyType(rs.getString("article_access"));
		resourceBean.setJournalCode(rs.getString("journal_code"));
		resourceBean.setPublisherCode(rs.getString("publisher_code"));
		try {
			resourceBean.setPrintPubDate(rs.getString("print_publish_date"));
			resourceBean.setOnlinePubDate(rs.getString("online_publish_date"));
			resourceBean.setAopDate(LocalDateUtil.convertStringToDate(rs.getString("aop_date")));
		} catch (ParseException e) {
			resourceBean.setPrintPubDate(null);
			resourceBean.setOnlinePubDate(null);
			resourceBean.setAopDate(null);
		}
		resourceBean.setRegionId(rs.getLong("region_id"));
		//		resourceBean.setAcountry(rs.getString("country_code"));
		//		resourceBean.setSubjectId(rs.getInt("subject_id"));
		resourceBean.setArticleUrl(rs.getString("article_url"));
		resourceBean.setVersion(rs.getString("version_code"));
		resourceBean.setJournalCodeAlias(rs.getString("jCodeAlias"));
		resourceBean.setJournalTitle(rs.getString("journal_title"));
		resourceBean.setFolderName(rs.getString("article_folder_name"));
		resourceBean.setFileNamePrefix(rs.getString("article_file_name"));
		return resourceBean;
	}

	@Override
	public List<BookResourceBean> getStrategyByIsbn(String isbn) {
		StringBuilder sqlQuery = new StringBuilder("SELECT bk.book_id, bk.isbn,bk.content_type, bk.doi, bk.book_title, pb.publisher_id, cmap.region_id, rc.country_name, tx.subject_name, rat.access_type ");
		sqlQuery.append("FROM book bk, map_book_taxonomy mbt, taxonomy tx, publisher pb, ref_region_country_map cmap, ref_country rc, ref_access_type rat ");
		sqlQuery.append("WHERE bk.publisher_id = pb.publisher_id AND mbt.book_id = bk.book_id AND tx.taxonomy_id = mbt.taxonomy_id AND rat.access_type_id = bk.access_type_id ");
		sqlQuery.append("AND pb.country_id = cmap.country_id AND pb.country_id = rc.country_id AND bk.isbn = ?");
		return getJDBC().query(sqlQuery.toString(), new RowMapper<BookResourceBean>() {
			@Override
			public BookResourceBean mapRow(ResultSet rs, int rownumber) throws SQLException {
				BookResourceBean bookResourceBean = new BookResourceBean();
				bookResourceBean.setBookId(rs.getLong("book_id"));
				bookResourceBean.setIsbn(rs.getString("isbn"));
				bookResourceBean.setContentType(rs.getString("content_type"));
				bookResourceBean.setDoi(rs.getString("doi"));
				bookResourceBean.setBookTitle(rs.getString("book_title"));
				bookResourceBean.setPubId(rs.getLong("publisher_id"));
				bookResourceBean.setRegionId(rs.getLong("region_id"));
				bookResourceBean.setCountry(rs.getString("country_name"));
				bookResourceBean.setSubjectName(rs.getString("subject_name"));
				bookResourceBean.setStrategyType(rs.getString("access_type"));
				return bookResourceBean;
			}
		}, isbn);
	}

	@Override
	public List<BookResourceBean> getStrategyByChapter(String isbn, String chapterNo) {

		StringBuilder sqlQuery = new StringBuilder("SELECT bk.book_id, bk.doi,bk.isbn, bk.book_title, pb.publisher_id, cmap.region_id, rat.access_type, ch.chapter_id, ch.chapter_no, ch.chapter_file_name ");
		sqlQuery.append("FROM book bk JOIN (chapter ch, publisher pb, ref_region_country_map cmap, ref_access_type rat) ON ");
		sqlQuery.append("(bk.book_id = ch.book_id AND bk.publisher_id = pb.publisher_id AND pb.country_id = cmap.country_id ");
		sqlQuery.append("AND rat.access_type_id = ch.access_type_id) WHERE bk.isbn = ? AND ch.chapter_file_name = ?");

		return getJDBC().query(sqlQuery.toString(), new RowMapper<BookResourceBean>() {
			@Override
			public BookResourceBean mapRow(ResultSet rs, int rownumber) throws SQLException {
				BookResourceBean bookResourceBean = new BookResourceBean();
				bookResourceBean.setBookId(rs.getLong("book_id"));
				bookResourceBean.setIsbn(rs.getString("isbn"));
				bookResourceBean.setDoi(rs.getString("doi"));
				bookResourceBean.setBookTitle(rs.getString("book_title"));
				bookResourceBean.setPubId(rs.getLong("publisher_id"));
				bookResourceBean.setRegionId(rs.getLong("region_id"));
				bookResourceBean.setStrategyType(rs.getString("access_type"));
				bookResourceBean.setChapterId(rs.getLong("chapter_id"));
				bookResourceBean.setChapterNo(rs.getString("chapter_no"));
				bookResourceBean.setChapterFileName(rs.getString("chapter_file_name"));
				return bookResourceBean;
			}
		}, isbn, chapterNo);
	}

	@Override
	public List<BookResourceBean> getCaseStrategyByIsbn(String isbn, Long caseId) {
		StringBuilder sqlQuery = new StringBuilder(" SELECT bc.book_case_id as book_id,b.isbn,'Case' as content_type ,b.doi,  bc.title as book_title,pb.publisher_id, cmap.region_id, rc.country_name,tx.subject_name, rat.access_type ");
		sqlQuery.append(" FROM book_case bc , map_case_taxonomy mtx ,taxonomy tx ,publisher pb, ref_region_country_map cmap, ref_country rc, ref_access_type rat, map_book_case mbc ");
		sqlQuery.append(" JOIN book b ON (mbc.book_id = b.book_id)");
		sqlQuery.append(" WHERE mbc.book_case_id = bc.book_case_id AND b.publisher_id = pb.publisher_id AND mtx.book_case_id = bc.book_case_id  AND tx.taxonomy_id = mtx.taxonomy_id ");
		sqlQuery.append(" AND rat.access_type_id = bc.access_type_id ");
		sqlQuery.append(" AND pb.country_id = cmap.country_id AND pb.country_id = rc.country_id AND b.isbn =? AND bc.book_case_id = ? ");
		return getJDBC().query(sqlQuery.toString(), new RowMapper<BookResourceBean>() {
			@Override
			public BookResourceBean mapRow(ResultSet rs, int rownumber) throws SQLException {
				BookResourceBean bookResourceBean = new BookResourceBean();
				bookResourceBean.setBookId(rs.getLong("book_id"));
				bookResourceBean.setIsbn(rs.getString("isbn"));
				bookResourceBean.setContentType(rs.getString("content_type"));
				bookResourceBean.setDoi(rs.getString("doi"));
				bookResourceBean.setBookTitle(rs.getString("book_title"));
				bookResourceBean.setPubId(rs.getLong("publisher_id"));
				bookResourceBean.setRegionId(rs.getLong("region_id"));
				bookResourceBean.setCountry(rs.getString("country_name"));
				bookResourceBean.setSubjectName(rs.getString("subject_name"));
				bookResourceBean.setStrategyType(rs.getString("access_type"));
				return bookResourceBean;
			}
		}, isbn, caseId);
	}
//SCHOLARSTOR-1115
	@Override
	public List<JournalResourceBean> getStrategyByjCode(String jCode) {
		StringBuilder sqlQuery = new StringBuilder("SELECT jr.journal_id, jr.journal_code, 'Journal' AS content_type, jr.doi, jr.journal_title, pb.publisher_id, cmap.region_id, rc.country_name, tx.subject_name, rat.access_type ");
		sqlQuery.append("FROM journal jr, map_journal_taxonomy mjt, taxonomy tx, publisher pb, ref_region_country_map cmap, ref_country rc, ref_access_type rat ");
		sqlQuery.append("WHERE jr.publisher_id = pb.publisher_id AND mjt.journal_id = jr.journal_id AND tx.taxonomy_id = mjt.taxonomy_id AND rat.access_type_id = jr.access_type_id ");
		sqlQuery.append("AND pb.country_id = cmap.country_id AND pb.country_id = rc.country_id AND jr.journal_code = ?");
		return getJDBC().query(sqlQuery.toString(), new RowMapper<JournalResourceBean>() {
			@Override
			public JournalResourceBean mapRow(ResultSet rs, int rownumber) throws SQLException {
				JournalResourceBean journalResourceBean = new JournalResourceBean();
				journalResourceBean.setJournalId(rs.getLong("journal_id"));
				journalResourceBean.setJournalCode(rs.getString("journal_code"));
				journalResourceBean.setContentType(rs.getString("content_type"));
				journalResourceBean.setDoi(rs.getString("doi"));
				journalResourceBean.setJournalTitle(rs.getString("journal_title"));
				journalResourceBean.setPubId(rs.getLong("publisher_id"));
				journalResourceBean.setRegionId(rs.getLong("region_id"));
				journalResourceBean.setCountry(rs.getString("country_name"));
				journalResourceBean.setSubjectName(rs.getString("subject_name"));
				journalResourceBean.setStrategyType(rs.getString("access_type"));
				return journalResourceBean;
			}
		}, jCode);
	}
}
