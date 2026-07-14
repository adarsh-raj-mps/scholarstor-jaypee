/**
 *
 */
package com.mps.common.dao.impl;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.PageAccessAnalyticsDAO;
import com.mps.common.model.DownloadAccessAnalytics;
import com.mps.common.model.PageAccessAnalytics;

/**
 * @author Dharmendra.varshney
 *
 */
@Repository("PageAccessAnalyticsDAO")
public class PageAccessAnalyticsDAOImpl extends GenericDaoImpl<PageAccessAnalytics, Serializable> implements PageAccessAnalyticsDAO {

	public PageAccessAnalyticsDAOImpl() {
		super(PageAccessAnalytics.class);

	}

	@Override
	public String getTableName() {
		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? Constants.SET_FLAG_0 : "") + month;
		int year = currentDate.getYear();
		return "page_tracking" + "_" + currentMonth + "_" + year;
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
	public PageAccessAnalytics mapRow(ResultSet rs, int rowNum) throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int insertPageAccessAnalytics(PageAccessAnalytics pageAccessAnalytics) {
		if(!pageAccessAnalytics.getInstituteCode().equals(Constants.INSTITUTION_GNAME)) {
		Object[] arguments = new Object[] { pageAccessAnalytics.getPublisherId(), pageAccessAnalytics.getUserId(),
				pageAccessAnalytics.getSessionId(), pageAccessAnalytics.getRemoteIp(),
				pageAccessAnalytics.getRemoteIpInet(), pageAccessAnalytics.getRefererUrl(),
				pageAccessAnalytics.getPageType(),getId(pageAccessAnalytics),
				pageAccessAnalytics.getCreatedDate(),pageAccessAnalytics.getAccessAllow(),pageAccessAnalytics.getUserType() };
		String sb = new String("INSERT INTO " + getTableName()
				+ " ( publisher_id,user_id,session_id,remote_ip,remote_ip_inet,referer_url,page_type,page_id,created_date,access_allow,user_type)"
				+ "VALUES (?,?,?,?,?,?,?,?,?,?,?)");
		return getJDBC().update(sb, arguments);
		}else {
			return Constants.LOOP_INT_0;
		}
	}

	public long getId(PageAccessAnalytics pageAccessAnalytics) {
		if(pageAccessAnalytics.getPageType().equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
			return getArticleId(pageAccessAnalytics.getarticleDOI());
		}else if(pageAccessAnalytics.getPageType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
			return getParentJournalId(pageAccessAnalytics.getJournalCode());
		}else if(pageAccessAnalytics.getPageType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			return getBookId(pageAccessAnalytics.getPageId());
		}else if(pageAccessAnalytics.getPageType().equalsIgnoreCase(Constants.INFO_TYPE_CHAPTER)) {
			return getChapterId(pageAccessAnalytics.getPageId(), pageAccessAnalytics.getChapterNumber());
		} else if(pageAccessAnalytics.getPageType().equalsIgnoreCase(Constants.INFO_TYPE_VDOATLAS)) {
			return getVideoAtlasBookId(pageAccessAnalytics.getPageId());
		}
		else {
			return parsValue(pageAccessAnalytics.getPageId());
		}
		
	}

	public long getDownloadId(DownloadAccessAnalytics pageAccessAnalytics) {
		if (pageAccessAnalytics.getDownloadType().equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
			return getArticleId(pageAccessAnalytics.getarticleDOI());
		} else if (pageAccessAnalytics.getDownloadType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
			return getParentJournalId(pageAccessAnalytics.getJournalCode());
		} else if (pageAccessAnalytics.getDownloadType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			return getBookId(pageAccessAnalytics.getDownloadId() + "");
		} else if (pageAccessAnalytics.getDownloadType().equalsIgnoreCase(Constants.INFO_TYPE_CHAPTER)) {
			return getChapterId(pageAccessAnalytics.getDownloadId() + "", pageAccessAnalytics.getChapterNumber());
		} else if (pageAccessAnalytics.getDownloadType().equalsIgnoreCase(Constants.INFO_TYPE_VDOATLAS)) {
			return getVideoAtlasBookId(pageAccessAnalytics.getDownloadId() + "");
		} else if (pageAccessAnalytics.getDownloadType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
			return getVideoAtlasBookId(pageAccessAnalytics.getDownloadId() + "");
		} else {
			return parsValue(pageAccessAnalytics.getDownloadId() + "");
		}

	}

	public int getArticleId(String articleDOI) {
		StringBuilder sb = new StringBuilder("SELECT article_id FROM article WHERE article_doi=?");
		List<Integer> articleList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), articleDOI);
		if (articleList != null && !articleList.isEmpty()) {
			return articleList.get(0);
		}else {
			return 0;
		}
	}

	public int getParentJournalId(String journalCode) {
		StringBuilder sb = new StringBuilder("SELECT journal_id FROM journal WHERE journal_code=?");
		List<Integer> journalCodeList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), journalCode);
		if (journalCodeList != null && !journalCodeList.isEmpty()) {
			return journalCodeList.get(0);
		}else {
			return 0;
		}
	}
	public int getBookId(String isbn) {
		StringBuilder sb = new StringBuilder("SELECT book_id FROM book WHERE isbn=?");
		List<Integer> bookCodeList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), isbn);
		if (bookCodeList != null && !bookCodeList.isEmpty()) {
			return bookCodeList.get(0);
		}else {
			return 0;
		}
	}
	public int getChapterId(String isbn, String chNo) {
		StringBuilder sb = new StringBuilder("SELECT ch.chapter_id FROM chapter ch inner join book bk on ch.book_id=bk.book_id where bk.isbn=? and ch.chapter_file_name=?");
		List<Integer> chapterCodeList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), isbn, chNo);
		if (chapterCodeList != null && !chapterCodeList.isEmpty()) {
			return chapterCodeList.get(0);
		}else {
			return 0;
		}
	}
	public int getVideoAtlasBookId(String isbn) {
		StringBuilder sb = new StringBuilder("select book_id from book where isbn=? and content_type=?");
		List<Integer> bookCodeList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), isbn, Constants.INFO_TYPE_VIDEOATLAS);
		if (bookCodeList != null && !bookCodeList.isEmpty()) {
			return bookCodeList.get(0);
		}else {
			return 0;
		}
	}
	
	@Override
	public int insertDownloadAccessAnalytics(DownloadAccessAnalytics downloadAccessAnalytics, String tableName) {
		Object[] arguments = new Object[] { downloadAccessAnalytics.getPublisherId(), downloadAccessAnalytics.getUserId(), downloadAccessAnalytics.getSessionId(), downloadAccessAnalytics.getRemoteIp(), downloadAccessAnalytics.getRemoteIpInet(), downloadAccessAnalytics.getRefererUrl(),
				downloadAccessAnalytics.getDownloadType(), downloadAccessAnalytics.getDownloadId(), downloadAccessAnalytics.getCreatedDate(), downloadAccessAnalytics.getUserType() };
		String sb = new String(" INSERT INTO " + tableName + " ( publisher_id,user_id,session_id,remote_ip,remote_ip_inet,referer_url,download_type,download_id,created_date,user_type)" + "VALUES (?,?,?,?,?,?,?,?,?,?)");
		return getJDBC().update(sb, arguments);
	}
	
	public static long parsValue(String value) {
		long result = 0;
		try {
			Pattern p = Pattern.compile("([0-9])");
			if (value != null && value.trim().length() > Integer.parseInt(Constants.SET_FLAG_0)) {
				value = value.trim();
				Matcher m = p.matcher(value);
				if (m.find()) {
					result = Long.parseLong(value);
				} else {
					result = 0;
				}
			} else {
				result = 0;
			}
		} catch (Exception e) {
			result = 0;
		}
		return result;
	}
}
