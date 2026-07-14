package com.mps.book.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.mps.book.dao.BookDao;
import com.mps.book.mapper.BookReviewMapper;
import com.mps.book.mapper.BookSettingsMapper;
import com.mps.book.model.Book;
import com.mps.book.model.BookReview;
import com.mps.book.model.BookSettings;
import com.mps.book.model.BookVolumes;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Contributor;
import com.mps.common.model.ImageBank;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.video.model.Video;

@Repository("bookDAO")
public class BookDaoImpl extends GenericDaoImpl<Book, Long> implements BookDao, RowMapper<Book> {

	private static final Logger log = LogManager.getLogger(BookDaoImpl.class);

	public BookDaoImpl() {
		super(Book.class);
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
	public Book mapRow(ResultSet rs, int arg1) throws SQLException {
		Book book = new Book();
		book.setBookId(rs.getLong("book_id"));
		book.setIsbn(rs.getString("isbn"));
		book.setDoi(rs.getString("doi"));
		book.setBookTitle(rs.getString("book_title"));
		book.setBookLogo(rs.getString("book_logo"));
		book.setFeatured(rs.getString("featured"));
		book.setBookType(rs.getString("book_type"));
		book.setEdition(rs.getString("edition"));
		book.setYear(rs.getString("publishing_year"));
		book.setPages(rs.getString("no_of_pages"));
		book.setRating(rs.getString("rating"));
		if (StringUtils.isNotBlank(rs.getString("authors"))) {
			book.setContributors(rs.getString("authors"));
		} else {
			book.setEditedBook(true);
			book.setContributors(rs.getString("editors"));
		}
		if (StringUtils.isNotBlank(rs.getString("content_type"))) {
			book.setContentType(rs.getString("content_type"));
		}
		book.setBookDescription(rs.getString("overview"));
		book.setPublisherCode(rs.getString("publisher_code"));
		if (rs.getMetaData().getColumnCount() > 16) {
			book.setBookSubjects(rs.getString("subjectIds"));
		}

		return book;
	}

	@Override
	public long getPublishedBookCount() {
		StringBuilder sb = new StringBuilder("SELECT COUNT(book_id) AS no_of_books FROM book WHERE display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class));
	}

	@Override
	public List<Book> getAllBooks(String publisherCode, String category, String contentType, int startCount, int itemPerPage, String sortByColumn, String childCategory, SessionTrackingObject sto, String sortType) {
		String customerType = null;
		// JAYP-85
		  Date date = new Date();
	      SimpleDateFormat formatter = new SimpleDateFormat("yyyy/MM/dd");
	       String cDate = formatter.format(date);
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		
		if(sortType ==null ||sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
			   if((sto != null && sto.getUser() != null)  && 
				 (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) ||
				  sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || 
				  sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || 
				  sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || 
				  sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||
				 sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||
				 sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) 
			   {
					   sortType ="desc";
			   }
			   else
			   { 
				   //sortType ="asc";
				   sortType ="desc";
			   }
				
			} 
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM publisher p,book b LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')  ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" INNER JOIN map_institution_purchase mip on (b.book_id=mip.artifact_id and artifact_type= '" + Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			//sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' " + " AND (date(mip.license_end_date)>='"+cDate+"' OR date(license_end_date) IS NULL)");
		}
		sb.append(" AND p.publisher_code = ? ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.content_type = ? ");

		Object[] arr = new Object[] { publisherCode, contentType };
		if (!"all".equalsIgnoreCase(category)) {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE (mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) AND (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
				arr = new Object[] { publisherCode, contentType, category, childCategory };
			} else {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
				arr = new Object[] { publisherCode, contentType, category };
			}
		} else {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
				arr = new Object[] { publisherCode, contentType, childCategory };
			}
		}

		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("b.book_title " +sortType);
		} else {
			sb.append(sortByColumn + " " +sortType);
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append("," +"edition, b.book_id"+ " " +"ASC");	
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), this, arr);

	}

	@Override
	public int getBooksCount(String publisherCode, String category, String contentType, String childCategory, SessionTrackingObject sto) {
		String customerType = null;
		// JAYP-85
		  Date date = new Date();
	      SimpleDateFormat formatter = new SimpleDateFormat("yyyy/MM/dd");
	       String cDate = formatter.format(date);
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT count(1) FROM publisher p , book b LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" INNER JOIN map_institution_purchase mip on (b.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			//sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' " + " AND (date(mip.license_end_date)>='"+cDate+"' OR date(license_end_date) IS NULL)");
		}
		sb.append(" AND p.publisher_code = ?   ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.content_type = ? ");

		Object[] arguments = new Object[] { publisherCode, contentType };
		if (!"all".equalsIgnoreCase(category)) {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE (mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) AND (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
				arguments = new Object[] { publisherCode, contentType, category, childCategory };
			} else {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
				arguments = new Object[] { publisherCode, contentType, category };
			}
		} else {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
				arguments = new Object[] { publisherCode, contentType, childCategory };
			}
		}

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arguments);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public List<BookReview> getBookReviewList(String publisherCode, String reviewType, int startCount, int itemPerPage, String sortByColumn) {
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.edition, b.publishing_year, bs.setting_value as overview, p.publisher_code,  br.file_name, br.review_by, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book_review br ");
		sb.append(" JOIN book b ON b.book_id = br.book_id ");
		sb.append(" JOIN publisher p ON p.publisher_id = b.publisher_id");
		sb.append(" LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" WHERE p.publisher_code = ? AND br.review_type = ?");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		Object[] arr = new Object[] { publisherCode, reviewType };

		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("b.book_title");
		} else {
			sb.append(sortByColumn);
			sb.append(" DESC");
		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), new BookReviewMapper(), arr);

	}

	@Override
	public int getBookReviewCount(String publisherCode, String reviewType) {
		StringBuilder sb = new StringBuilder("SELECT count(1)  FROM book_review br ");
		//sb.append(" JOIN publisher p ON p.publisher_id = b.publisher_id");
		//sb.append(" LEFT JOIN book_settings bsr ON (b.book_id = bsr.book_id AND bsr.setting_name = '" + Constants.SETTING_NAME_REVIEW_TYPE + "' AND setting_value=? )");
		//sb.append(" WHERE p.publisher_code = ? ");
		//sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		sb.append(" JOIN book b ON b.book_id = br.book_id ");
		sb.append(" JOIN publisher p ON p.publisher_id = b.publisher_id");
		sb.append(" LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" WHERE p.publisher_code = ? AND br.review_type = ?");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		Object[] arguments = new Object[] { publisherCode, reviewType };

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arguments);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public Book getBookDetails(SessionTrackingObject sto, String isbn, String publisherCode) {
		
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		
		
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code, ");
		sb.append(" (Select GROUP_CONCAT(' ',tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (SELECT GROUP_CONCAT(' ',t.author SEPARATOR ',') AS author  FROM  (Select  GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author ");
		sb.append("  FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id =(select b.book_id from book b where b.isbn=?) group by  mba.seq_no)  as t ) as authors,");
		sb.append(" (SELECT GROUP_CONCAT(' ',e.editors SEPARATOR ',') AS editors FROM  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = (select b.book_id from book b where b.isbn=?) group by  mbe.seq_no)  as e ) AS editors ");
		/*sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id ) AS authors, ");*/
		//sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM publisher p,book b LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
			sb.append(" INNER JOIN map_institution_purchase mip on (b.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND b.isbn = ? AND p.publisher_code = ?");

		List<Book> books = getJDBC().query(sb.toString(), this,isbn,isbn, isbn, publisherCode);

		if (CollectionUtils.isNotEmpty(books)) {
			return books.get(0);
		}

		return null;
	}

	@Override
	public List<BookSettings> getBookSettings(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT book_id,setting_name,setting_value FROM book_settings WHERE book_id = ?");
		return getJDBC().query(sb.toString(), new BookSettingsMapper(), bookId);
	}

	@Override
	public List<Contributor> getBookAuthors(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT mba.book_id, au.suffix, au.first_name, au.middle_name, au.last_name, au.email, group_concat(aus.setting_value SEPARATOR '~~~') AS affs ");
		sb.append("FROM author au ");
		sb.append("LEFT JOIN author_settings aus ON (au.author_id = aus.author_id AND aus.setting_name = '" + Constants.AUTHOR_SETTINGS_AFFILIATION + "') ");
		sb.append("JOIN map_book_author mba ON mba.author_id = au.author_id ");
		sb.append("WHERE mba.book_id = ? GROUP BY au.author_id order by mba.seq_no");

		List<Contributor> bookAuthors = getJDBC().query(sb.toString(), new Object[] { bookId }, new RowMapper<Contributor>() {
			@Override
			public Contributor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Contributor bookContributor = new Contributor();
				bookContributor.setBookId(rs.getLong("book_id"));
				bookContributor.setSuffix(rs.getString("suffix"));
				bookContributor.setFirstName(rs.getString("first_name"));
				bookContributor.setMiddleName(rs.getString("middle_name"));
				bookContributor.setLastName(rs.getString("last_name"));
				bookContributor.setAffiliations(StringUtils.isNotBlank(rs.getString("affs")) ? Arrays.asList(rs.getString("affs")) : null);
				return bookContributor;
			}
		});

		if (CollectionUtils.isNotEmpty(bookAuthors)) {
			return bookAuthors;
		}

		return null;
	}

	@Override
	public List<Contributor> getBookEditors(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT mbe.book_id, ed.first_name, ed.middle_name, ed.last_name, ed.email, ed.institute AS affs ");
		sb.append("FROM editor ed, map_book_editor mbe WHERE mbe.editor_id = ed.editor_id AND mbe.book_id = ? order by mbe.seq_no asc ");

		List<Contributor> bookEditors = getJDBC().query(sb.toString(), new Object[] { bookId }, new RowMapper<Contributor>() {
			@Override
			public Contributor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Contributor bookContributor = new Contributor();
				bookContributor.setBookId(rs.getLong("book_id"));
				bookContributor.setFirstName(rs.getString("first_name"));
				bookContributor.setMiddleName(rs.getString("middle_name"));
				bookContributor.setLastName(rs.getString("last_name"));
				bookContributor.setEmail(rs.getString("email"));
				bookContributor.setAffiliations(StringUtils.isNotBlank(rs.getString("affs")) ? Arrays.asList(rs.getString("affs").split("~~~")) : null);
				return bookContributor;
			}
		});

		if (CollectionUtils.isNotEmpty(bookEditors)) {
			return bookEditors;
		}

		return null;
	}

	@Override
	public List<Society> getBookSociety(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT s.society_title, s.society_logo, s.society_description FROM society s, map_book_society mbs ");
		sb.append("WHERE s.society_id = mbs.society_id AND mbs.book_id = ? AND s.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<Society> society = getJDBC().query(sb.toString(), new Object[] { bookId }, new RowMapper<Society>() {
			@Override
			public Society mapRow(ResultSet rs, int rownumber) throws SQLException {
				Society society = new Society();
				society.setSocietyTitle(rs.getString("society_title"));
				society.setSocietyLogo(rs.getString("society_logo"));
				society.setSocietyDescription(rs.getString("society_description"));
				return society;
			}
		});

		if (CollectionUtils.isNotEmpty(society)) {
			return society;
		}

		return null;
	}

	@Override
	public List<Book> getRecentBookByPubCode(String publisherCode, boolean featured, Integer count, String catagoryName, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.featured, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code, ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') FROM map_book_author mba, author au WHERE mba.book_id = b.book_id AND mba.author_id = au.author_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (catagoryName.isEmpty()) {
			sb.append(" FROM book b ");
			sb.append(" INNER JOIN publisher p ON (p.publisher_id = b.publisher_id AND p.publisher_code = ? )");
			sb.append(" LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" INNER JOIN map_institution_purchase mip on (b.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "')");
			}
			sb.append(" WHERE b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			}
		} else {
			sb.append(" FROM book b ");
			sb.append(" INNER JOIN publisher p ON (p.publisher_id = b.publisher_id AND p.publisher_code = ? )");
			sb.append(" LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" INNER JOIN map_institution_purchase mip on (b.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
			}
			sb.append(" WHERE b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			}
		}
		if (featured) {
			sb.append("AND b.featured = 'Y' ");
		}
		else {
			sb.append("AND b.featured = 'N' ");
		}
		if (!catagoryName.isEmpty()) {
			sb.append("AND EXISTS (SELECT 1 FROM map_book_taxonomy mbt2, taxonomy tx2 WHERE mbt2.book_id = b.book_id AND tx2.taxonomy_id = mbt2.parent_taxonomy_id AND tx2.subject_name = ?) ");
		}
		sb.append("ORDER BY b.created_date DESC ");
		if (count > 0) {
			sb.append("LIMIT " + count);
		}

		Object[] arr = new Object[] { publisherCode };
		if (!catagoryName.isEmpty()) {
			arr = new Object[] { publisherCode, catagoryName };
		}

		return getJDBC().query(sb.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();
				book.setBookId(rs.getLong("book_id"));
				book.setIsbn(rs.getString("isbn"));
				book.setDoi(rs.getString("doi"));
				book.setBookTitle(rs.getString("book_title"));
				book.setBookLogo(rs.getString("book_logo"));
				book.setFeatured(rs.getString("featured"));
				book.setBookType(rs.getString("book_type"));
				book.setEdition(rs.getString("edition"));
				book.setYear(rs.getString("publishing_year"));
				book.setPages(rs.getString("no_of_pages"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					book.setContributors(rs.getString("authors"));
				} else {
					book.setEditedBook(true);
					book.setContributors(rs.getString("editors"));
				}
				if (StringUtils.isNotBlank(rs.getString("content_type"))) {
					book.setContentType(rs.getString("content_type"));
				}
				book.setRating(rs.getString("rating"));
				book.setBookDescription(rs.getString("overview"));
				book.setPublisherCode(rs.getString("publisher_code"));

				return book;
			}
		}, arr);

	}

	@Override
	public List<Book> getBookByCollection(Long collectionId, Integer count) {
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_title, b.book_logo, b.featured, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, ");
		sb.append("(SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') FROM map_book_author mba, author au WHERE mba.book_id = b.book_id AND mba.author_id = au.author_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM map_collection_content mcc ");
		sb.append(" JOIN book b ON (mcc.artifact_id = b.book_id AND mcc.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id ");
		sb.append(" WHERE mcc.artifact_collection_id = ? ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		return getJDBC().query(sb.toString(), this, collectionId);
	}

	@Override
	public List<LabelValue> getBookBySubjectId(Long id) {
		StringBuilder sb = new StringBuilder("SELECT b.isbn, b.book_title FROM book b, map_book_taxonomy mbt, taxonomy tx ");
		sb.append(" WHERE b.book_id = mbt.book_id AND mbt.taxonomy_id = tx.taxonomy_id AND tx.taxonomy_id = ?");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		return getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("isbn"));
				labelValue.setValue(rs.getString("book_title"));
				return labelValue;
			}
		}, id);
	}

	@Override
	public List<Book> getSeriesBooks(Long collectionId, int startCount, int itemPerPage, String sortByColumn, SessionTrackingObject sto,  String sortType) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
//	 	SCHOLARSTOR-1350 
		if(sortType ==null || sortType.equals("") ||  sortType.equalsIgnoreCase("undefined")) {
			/* JAYPEE-1769 : Changing order of displayed book from new to old */
//			sortType ="asc";
			sortType="desc";
		}
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book b, book_settings bs, publisher p, map_collection_content mcc");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" , map_institution_purchase mip ");
		}
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" AND p.publisher_id = b.publisher_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND b.book_id=mip.artifact_id and mip.artifact_type='Book' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND (b.book_id = mcc.artifact_id AND mcc.artifact_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if ("Title".equals(sortByColumn)) {
			sb.append(" ORDER BY b.book_title " +sortType);
//		 	SCHOLARSTOR-1350
		}else if (!(sortByColumn ==null || sortByColumn.equals("") ||  sortByColumn.equalsIgnoreCase("undefined")) && sortByColumn.equalsIgnoreCase("publishing_year") ) {
			sb.append(" ORDER BY b.publishing_year " +sortType);
		
		}else {
//		 	SCHOLARSTOR-1411
			sb.append(" ORDER BY mcc.seq_no " +sortType);
		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		log.info("Book Query : " + sb.toString());
		return getJDBC().query(sb.toString(), this, collectionId);

	}

	@Override
	public int getSeriesBooksCount(Long collectionId, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT count(1) FROM book b, book_settings bs, publisher p, map_collection_content mcc");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" , map_institution_purchase mip ");
		}
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" AND p.publisher_id = b.publisher_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND b.book_id=mip.artifact_id and mip.artifact_type='Book' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND (b.book_id = mcc.artifact_id AND mcc.artifact_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), collectionId);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public List<Book> getRelatedBooksBySpecialty(Long bookId, int limit, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.featured, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code, ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') FROM map_book_author mba, author au WHERE mba.book_id = b.book_id AND mba.author_id = au.author_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book b, book_settings bs, publisher p, map_book_taxonomy mbt");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" , map_institution_purchase mip ");
		}
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND b.book_id=mip.artifact_id and mip.artifact_type='Book' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}

		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.book_id = mbt.book_id ");
		sb.append(" AND mbt.taxonomy_id in(Select mbt1.taxonomy_id FROM map_book_taxonomy mbt1 WHERE mbt1.book_id = ?) ");
		sb.append(" AND b.book_id != ? ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" ORDER BY b.created_date DESC ");
		if (limit > 0) {
			sb.append("LIMIT " + limit);
		}

		return getJDBC().query(sb.toString(), this, bookId, bookId);
	}

	@Override
	public List<Book> getBookDetailsByIsbn(String isbn) {
		String[] isbnList = isbn.split(",");
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type,b.content_type, b.rating, b.edition, b.publishing_year, p.publisher_code ");
		//sb.append(" ,(Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		//	sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		//sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book b, book_settings bs, publisher p");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND b.isbn in (:isbn) ");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("isbn", Arrays.asList(isbnList));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();
				book.setBookId(rs.getLong("book_id"));
				book.setIsbn(rs.getString("isbn"));
				book.setDoi(rs.getString("doi"));
				book.setBookTitle(rs.getString("book_title"));
				book.setBookLogo(rs.getString("book_logo"));
				book.setFeatured(rs.getString("featured"));
				book.setBookType(rs.getString("book_type"));
				book.setContentType(rs.getString("content_type"));
				book.setRating(rs.getString("rating"));
				book.setEdition(rs.getString("edition"));
				book.setYear(rs.getString("publishing_year"));
				book.setPublisherCode(rs.getString("publisher_code"));
				return book;
			}
		});
		
	}	
	@Override
	public List<BookVolumes> getBookVolumes(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT book_id,volume_id,volume_name FROM book_volume WHERE book_id = ? ORDER BY volume_id desc ");
		List<BookVolumes> bookVolumes = getJDBC().query(sb.toString(), new Object[] { bookId }, new RowMapper<BookVolumes>() {
			@Override
			public BookVolumes mapRow(ResultSet rs, int rownumber) throws SQLException {
				BookVolumes bookVolumes = new BookVolumes();
				bookVolumes.setBookId(rs.getLong("book_id"));
				bookVolumes.setVolumeId(rs.getLong("volume_id"));
				bookVolumes.setVolumeName(rs.getString("volume_name"));
				return bookVolumes;
			}
		});
		if (CollectionUtils.isNotEmpty(bookVolumes)) {
			return bookVolumes;
		}
		return Collections.emptyList();
	}

	@Override
	public BookReview getBookReviewDetail(String publisherCode, String reviewType, String isbn) {
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.edition, b.publishing_year, bs.setting_value as overview, p.publisher_code,  br.file_name, br.review_by ");

		sb.append(" FROM book_review br ");
		sb.append(" JOIN book b ON b.book_id = br.book_id ");
		sb.append(" JOIN publisher p ON p.publisher_id = b.publisher_id");
		sb.append(" LEFT JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" WHERE p.publisher_code = ? AND br.review_type = ? and b.isbn =?");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		Object[] arr = new Object[] { publisherCode, reviewType, isbn };

		List<BookReview> bookReviewList = getJDBC().query(sb.toString(), arr, new RowMapper<BookReview>() {
			@Override
			public BookReview mapRow(ResultSet rs, int rowNum) throws SQLException {
				BookReview bookReview = new BookReview();
				bookReview.setBookId(rs.getLong("book_id"));
				bookReview.setIsbn(rs.getString("isbn"));
				bookReview.setDoi(rs.getString("doi"));
				bookReview.setBookTitle(rs.getString("book_title"));
				bookReview.setBookLogo(rs.getString("book_logo"));
				bookReview.setEdition(rs.getString("edition"));
				bookReview.setYear(rs.getString("publishing_year"));

				bookReview.setBookDescription(rs.getString("overview"));
				bookReview.setPublisherCode(rs.getString("publisher_code"));
				bookReview.setReviewBy(rs.getString("review_by"));
				bookReview.setReviewFileName(rs.getString("file_name"));

				return bookReview;
			}
		});

		if (CollectionUtils.isNotEmpty(bookReviewList)) {
			return bookReviewList.get(0);
		}

		return null;
	}

	@Override
	public List<Book> getBookDetailsBySelectedContent(String selectedContent) {
		StringBuilder sb = new StringBuilder("SELECT  b.isbn, b.doi, b.book_title,b.book_type,b.edition, b.rating, b.publishing_year");
		sb.append(" ,(Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors ");
		sb.append(" ,(Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" ,(Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds ");
		sb.append(" ,(Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS category FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id) AS category ");
		sb.append(" FROM book b, book_settings bs, publisher p");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		List<Book> bookList = getJDBC().query(sb.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rowNum) throws SQLException {
				Book book = new BookReview();
				book.setIsbn(rs.getString("isbn"));
				book.setDoi(rs.getString("doi"));
				book.setBookTitle(rs.getString("book_title"));
				book.setBookType(rs.getString("book_type"));
				book.setEdition(rs.getString("edition"));
				book.setRating(rs.getString("rating"));
				book.setYear(rs.getString("publishing_year"));
				book.setContributors(rs.getString("authors"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					book.setContributors(rs.getString("authors"));
				} else {
					book.setContributors(rs.getString("editors"));
				}
				book.setBookSubjects(rs.getString("subjectIds"));
				book.setCategory(rs.getString("category"));

				return book;
			}
		});
		if (CollectionUtils.isNotEmpty(bookList)) {
			return bookList;
		}
		return null;
	}

	@Override
	public List<Book> getRecentBookByPubCodeCIPLA(String publisherCode, String specialityGroup, boolean featured,String catagoryName, Integer count) {
		StringBuilder sb = new StringBuilder("SELECT distinct b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.featured, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code, ");
		sb.append("(SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') FROM map_book_author mba, author au WHERE mba.book_id = b.book_id AND mba.author_id = au.author_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (catagoryName.isEmpty()) {
		sb.append(" FROM book b, book_settings bs, publisher p, speciality_content sc, speciality s");
		}else {
		sb.append(" , (SELECT DISTINCT tx.subject_name AS taxonomy FROM map_book_taxonomy mbt, taxonomy tx WHERE b.book_id = mbt.book_id AND mbt.parent_taxonomy_id = tx.taxonomy_id) AS taxonomy ");
		sb.append(" FROM book b, book_settings bs, publisher p, speciality_content sc, speciality s");
		}
		sb.append(" WHERE (p.publisher_id = b.publisher_id AND p.publisher_code = ?) ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.book_id = sc.generic_id AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK + "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "') ");
		sb.append(" AND sc.speciality_id = s.speciality_id ");
		sb.append(" AND s.speciality_name = ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (featured) {
			sb.append("AND b.featured = 'Y' ");
		}
		else {
			sb.append("AND b.featured = 'N' ");
		}
		sb.append("GROUP BY  b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.featured, b.book_type, b.edition, b.publishing_year,b.no_of_pages, b.content_type, b.rating, bs.setting_value ");
		if (!catagoryName.isEmpty()) {
			sb.append(" HAVING taxonomy = ? ");
		}	
		
		sb.append(" ORDER BY b.created_date DESC ");
		if (count > 0) {
			sb.append("LIMIT " + count);
		}
		Object[] arr = new Object[] { publisherCode,specialityGroup };
		if (!catagoryName.isEmpty()) {
			arr = new Object[] { publisherCode,specialityGroup, catagoryName };
		}
		/*return getJDBC().query(sb.toString(), this, arr);*/
		return getJDBC().query(sb.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();
				book.setBookId(rs.getLong("book_id"));
				book.setIsbn(rs.getString("isbn"));
				book.setDoi(rs.getString("doi"));
				book.setBookTitle(rs.getString("book_title"));
				book.setBookLogo(rs.getString("book_logo"));
				book.setFeatured(rs.getString("featured"));
				book.setBookType(rs.getString("book_type"));
				book.setEdition(rs.getString("edition"));
				book.setYear(rs.getString("publishing_year"));
				book.setPages(rs.getString("no_of_pages"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					book.setContributors(rs.getString("authors"));
				} else {
					book.setEditedBook(true);
					book.setContributors(rs.getString("editors"));
				}
				if (StringUtils.isNotBlank(rs.getString("content_type"))) {
					book.setContentType(rs.getString("content_type"));
				}
				book.setRating(rs.getString("rating"));
				book.setBookDescription(rs.getString("overview"));
				book.setPublisherCode(rs.getString("publisher_code"));

				return book;
			}
		}, arr);

	}

	@Override
	public List<Book> getAllCiplaBooks(String publisherCode, String category, String contentType, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType ) {
//	 	SCHOLARSTOR-1350 	
		if(sortType ==null || sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
			sortType ="asc";
		}
		
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book_settings bs, publisher p ,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND p.publisher_code = ? ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND specon.content_type = ? AND b.content_type = ? and  spec.speciality_name= ? ");

		Object[] arr = new Object[] { publisherCode, contentType, contentType,category };
		if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
			arr = new Object[] { publisherCode, contentType,contentType, category, childCategory };
		} /*else {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
			arr = new Object[] { publisherCode, contentType, category };
			}*/
		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("b.book_title " +sortType);
		} else {
			sb.append(sortByColumn +" "+sortType );
		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), this, arr);

	}	
	

	@Override
	public int getAllCiplaBooksCount(String publisherCode, String category, String contentType, String childCategory) {
		StringBuilder sb = new StringBuilder(" SELECT count(1) FROM  speciality_content specon INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" INNER JOIN book b ON specon.generic_id=b.book_id  INNER JOIN publisher p ON p.publisher_id = b.publisher_id  ");
		sb.append(" INNER JOIN book_settings bs ON  b.book_id = bs.book_id where  p.publisher_code = ?   AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND specon.content_type = ? AND b.content_type = ? and    spec.speciality_name=? ");

		Object[] arguments = new Object[] { publisherCode, contentType,contentType, category };

		if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE  (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
			arguments = new Object[] { publisherCode, contentType, contentType,category, childCategory };
		}

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arguments);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public List<Book> getRelatedCiplaBooksBySpecialty(Long bookId, String category, int limit) {
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.featured, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code, ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') FROM map_book_author mba, author au WHERE mba.book_id = b.book_id AND mba.author_id = au.author_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM  book_settings bs, publisher p, map_book_taxonomy mbt, book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id  ");
		sb.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id    ");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.book_id = mbt.book_id ");
		sb.append(" AND mbt.taxonomy_id in(Select mbt1.taxonomy_id FROM map_book_taxonomy mbt1 WHERE mbt1.book_id = ?) ");
		sb.append(" AND b.book_id != ? and specon.content_type='" + Constants.INFO_TYPE_BOOK + "' AND spec.speciality_name= ? ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" ORDER BY b.created_date DESC ");
		if (limit > 0) {
			sb.append("LIMIT " + limit);
		}

		return getJDBC().query(sb.toString(), this, bookId, bookId, category);
	}

	@Override
	public List<Book> getCiplaSeriesBooks(Long collectionId, String category, int startCount, int itemPerPage, String sortByColumn, String sortType) {
//	 	SCHOLARSTOR-1350 		
		if(sortType ==null || sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
			sortType ="asc";
		}
		
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM  book_settings bs, publisher p, map_collection_content mcc,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id ");
		sb.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id    ");
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" AND p.publisher_id = b.publisher_id  ");
		sb.append(" AND (b.book_id = mcc.artifact_id AND specon.content_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ?  AND spec.speciality_name= ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if ("Title".equals(sortByColumn)) {
			sb.append(" ORDER BY b.book_title " +sortType );
		}
//	 	SCHOLARSTOR-1350 
		else if (!(sortByColumn ==null || sortByColumn.equals("") ||  sortByColumn.equalsIgnoreCase("undefined")) && sortByColumn.equalsIgnoreCase("publishing_year") ) {
			sb.append(" ORDER BY b.publishing_year " +sortType);
		
		}
		else { //	 	SCHOLARSTOR-1411
			sb.append(" ORDER BY mcc.seq_no " +sortType);
		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		log.info("Book Query : " + sb.toString());
		return getJDBC().query(sb.toString(), this, collectionId, category);

	}

	@Override
	public int getCiplaSeriesBooksCount(Long collectionId, String category) {
		StringBuilder sb = new StringBuilder("SELECT count(1) FROM  book_settings bs, publisher p, map_collection_content mcc ,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id ");
		sb.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id    ");
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" AND p.publisher_id = b.publisher_id  ");
		sb.append(" AND (b.book_id = mcc.artifact_id AND specon.content_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ? AND spec.speciality_name= ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), collectionId, category);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public List<Book> getCiplaBookDetailsByIsbn(String isbn, String category) {
		String[] isbnList = isbn.split(",");
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type,b.content_type, b.rating, b.edition, b.publishing_year, p.publisher_code ");
		//sb.append(" ,(Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		//	sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		//sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM  book_settings bs, publisher p ,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'   AND spec.speciality_name= :speciality AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND b.isbn in (:isbn) ");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("isbn", Arrays.asList(isbnList));
		parameters.addValue("speciality", category);
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();

				book.setBookId(rs.getLong("book_id"));
				book.setIsbn(rs.getString("isbn"));
				book.setDoi(rs.getString("doi"));
				book.setBookTitle(rs.getString("book_title"));
				book.setBookLogo(rs.getString("book_logo"));
				book.setFeatured(rs.getString("featured"));
				book.setBookType(rs.getString("book_type"));
				book.setContentType(rs.getString("content_type"));
				book.setRating(rs.getString("rating"));
				book.setEdition(rs.getString("edition"));
				book.setYear(rs.getString("publishing_year"));
				book.setPublisherCode(rs.getString("publisher_code"));
				return book;
			}
		});

	}

	@Override
	public List<Book> getCiplaBookDetailsBySpecility(String category) {

		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type,b.content_type, b.rating,  b.edition, b.publishing_year, p.publisher_code ");
		//sb.append(" ,(Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		//	sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		//sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM  book_settings bs, publisher p ,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'   AND spec.speciality_name= :speciality AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();

		parameters.addValue("speciality", category);
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();

				book.setBookId(rs.getLong("book_id"));
				book.setIsbn(rs.getString("isbn"));
				book.setDoi(rs.getString("doi"));
				book.setBookTitle(rs.getString("book_title"));
				book.setBookLogo(rs.getString("book_logo"));
				book.setFeatured(rs.getString("featured"));
				book.setBookType(rs.getString("book_type"));
				book.setContentType(rs.getString("content_type"));
				book.setRating(rs.getString("rating"));
				book.setEdition(rs.getString("edition"));
				book.setYear(rs.getString("publishing_year"));
				book.setPublisherCode(rs.getString("publisher_code"));
				return book;
			}
		});

	}

	@Override
	public Integer getBookReviewRatingDetails(Long artifactId, String artifactType) {
		StringBuilder sb = new StringBuilder("select rating from book where book_id =? and content_type=?");
		if (artifactType.equals(Constants.INFO_TYPE_VDOATLAS)) {
			artifactType = Constants.INFO_TYPE_VIDEOATLAS;
		}
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), artifactId, artifactType);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public List<Book> getCiplaVideoAtlasList(String publisherCode, String category, String contentType, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType) {
//	 	SCHOLARSTOR-1350
			if(sortType ==null ||sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
				sortType ="asc";
			}
		
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book_settings bs, publisher p ,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND p.publisher_code = ? ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ( specon.content_type = '" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS
				+ "')  and  spec.speciality_name= ? and b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");

		Object[] arr = new Object[] { publisherCode, category };
		if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
			arr = new Object[] { publisherCode, contentType, category, childCategory };
		}
		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) { //	 	SCHOLARSTOR-1350
			sb.append("b.book_title " +sortType);
		} else {
			sb.append(sortByColumn+ " " +sortType);
		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), this, arr);

	}

	@Override
	public int getCiplaVideoAtlasCount(String publisherCode, String category, String contentType, String childCategory) {
		StringBuilder sb = new StringBuilder(" SELECT count(1) FROM  speciality_content specon INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" INNER JOIN book b ON specon.generic_id=b.book_id  INNER JOIN publisher p ON p.publisher_id = b.publisher_id  ");
		sb.append(" INNER JOIN book_settings bs ON  b.book_id = bs.book_id where  p.publisher_code = ?   AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ( specon.content_type = '" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS
				+ "')  AND b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' AND    spec.speciality_name=? ");

		Object[] arguments = new Object[] { publisherCode, category };

		if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE  (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
			arguments = new Object[] { publisherCode, contentType, category, childCategory };
		}

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arguments);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public Integer getIsbnAccessCheck(String isbn, String category) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(b.isbn) from book b  ");
		sb.append(" INNER JOIN (speciality_content sc,speciality sp) ON (sc.generic_id=b.book_id AND sc.speciality_id=sp.speciality_id)");
		sb.append(" INNER JOIN map_user_speciality mas ON (sp.speciality_id = mas.speciality_id ) ");
		sb.append(" WHERE  sp.speciality_name=? AND b.isbn = ? ");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), category, isbn);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public List<Book> getBookDetailsByBookId(List<TopArtifactSearchResult> mostViewedArtifacts) {
		List<String> bookId = new ArrayList<String>();
		mostViewedArtifacts.stream().forEach(id -> bookId.add(id.getIsbn()));
		if(CollectionUtils.isNotEmpty(bookId)) {
		//List<String> bookId = mostViewedArtifacts.stream().forEach(id ->bookId.add(result.getDoi())).collect(Collectors.toList());
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type,b.content_type, b.rating, b.edition, b.publishing_year, p.publisher_code, ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') FROM map_book_author mba, author au WHERE mba.book_id = b.book_id AND mba.author_id = au.author_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book b, book_settings bs, publisher p");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND b.isbn in (:isbn) ");
		// Preserve the order from most_view (total_view DESC) — without this,
		// MySQL returns rows in arbitrary order and UI shows wrong book order
		sb.append(" ORDER BY FIELD(b.isbn, " + bookId.stream().map(isbn -> "'" + isbn + "'").collect(java.util.stream.Collectors.joining(",")) + ") ");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("isbn", bookId);
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();

				book.setBookId(rs.getLong("book_id"));
				book.setIsbn(rs.getString("isbn"));
				book.setDoi(rs.getString("doi"));
				book.setBookTitle(rs.getString("book_title"));
				book.setBookLogo(rs.getString("book_logo"));
				book.setFeatured(rs.getString("featured"));
				book.setBookType(rs.getString("book_type"));
				book.setContentType(rs.getString("content_type"));
				book.setRating(rs.getString("rating"));
				book.setEdition(rs.getString("edition"));
				book.setYear(rs.getString("publishing_year"));
				book.setPublisherCode(rs.getString("publisher_code"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					book.setContributors(rs.getString("authors"));
				} else {
					book.setEditedBook(true);
					book.setContributors(rs.getString("editors"));
				}
				return book;
			}
		});
	}
		return null;
	}

	@Override
	public Integer getRelatedBooksRating(Long bookId, String contentType) {
		StringBuilder sb = new StringBuilder("SELECT rating from book  where book_id= ? ");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), bookId);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
}

	@Override
	public List<Book> getMostViewedBookDetails(String infoType, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}

		StringBuilder queryString = new StringBuilder();
		StringBuilder getBookListQuery = new StringBuilder();
		String tableMonth = null;
/*
		if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
			Iterator<String> stringIterator = prevTwelveMonths.iterator();
			while (stringIterator.hasNext()) {
				tableMonth = stringIterator.next();
				queryString.append("select ch.book_id as page_id, pt.user_id from page_tracking_" + tableMonth + " pt inner join chapter ch on (ch.chapter_id=pt.page_id) where pt.page_type='chapter' union all ");
				queryString.append("select bk.book_id as page_id, pt.user_id from book bk inner join (map_book_video mbv, page_tracking_" + tableMonth + "  pt) on (mbv.video_id=pt.page_id and mbv.book_id=bk.book_id) where bk.content_type='Video Atlas' and pt.page_type='video' union all ");
				queryString.append("select mbv.book_id as page_id, pt.user_id from page_tracking_" + tableMonth + " pt INNER JOIN map_book_video mbv ON mbv.video_id=pt.page_id where page_type='video'");
				if (stringIterator.hasNext()) {
					queryString.append(" union all ");
				}
			}
		}
		getBookListQuery.append("select bk.isbn,id.page_id,count(id.page_id) as count from (");
		getBookListQuery.append(queryString);
		if (customerType != null && customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			getBookListQuery.append(") as id inner join (book bk, map_institution_purchase mip) on (bk.book_id=id.page_id AND bk.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "')  where mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId()
					+ " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by id.page_id ");
		} else {
		getBookListQuery.append(") as id inner join book bk on bk.book_id=id.page_id group by id.page_id");
		}
*/
		//changes for most viewed book
		if(sto!=null && sto.getUser()!=null && sto.getUser().getCustomerType()!=null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			long instituteId = getJDBC().queryForObject("select site_id from site_account where institute_code= ?", new String[] { sto.getUser().getCustomerType() }, Long.class);
			getBookListQuery.append("select b.isbn, mv.generic_id, mv.total_view from most_view mv, book b, map_institution_purchase mip where mv.generic_id=b.book_id and mip.artifact_id=mv.generic_id and mip.institute_id="+instituteId+" AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"'  AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND mv.content_type='"+Constants.INFO_TYPE_BOOK+"' order by total_view desc");	
		}		
		else if(sto!=null && sto.getUser()!=null && sto.getUser().getCustomerType()!=null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			getBookListQuery.append(" select DISTINCT b.isbn, mv.generic_id, mv.total_view from most_view mv INNER JOIN book b on mv.generic_id=b.book_id ");
			getBookListQuery.append(" INNER JOIN map_institution_purchase mip on mip.artifact_id=mv.generic_id WHERE mip.institute_id='"+ sto.getInstitutes().get(0).getInstituteId()+"' ");
			getBookListQuery.append(" AND mv.content_type='"+Constants.INFO_TYPE_BOOK+"' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' order by total_view desc ");
		}
		else {
			getBookListQuery.append("select b.isbn, mv.generic_id, mv.total_view from most_view mv, book b where mv.generic_id=b.book_id AND mv.content_type='"+Constants.INFO_TYPE_BOOK+"' AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' order by total_view desc");
		}
		
		
		List<Book> bookList = getJDBC().query(getBookListQuery.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book bookDetail = new Book();
				bookDetail.setBookId(rs.getLong("generic_id"));
				bookDetail.setIsbn(rs.getString("isbn"));
				bookDetail.setCount(rs.getInt("total_view"));
				return bookDetail;
			}
		});
		if (bookList != null && !bookList.isEmpty()) {
			return bookList;
		}
		return null;
	}

	@Override
	public List<String> getIsbnNumber(String allBookIsbnList) {
		StringBuilder sb = new StringBuilder("SELECT isbn from book where book_id in (" + allBookIsbnList + ")");
		List<String> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class));
		if (countData != null && !countData.isEmpty()) {
			return countData;
		}
		return null;
	}

	@Override
	public List<Book> getMostViewedCiplaBookDetails(String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup) {

		StringBuilder queryString = new StringBuilder();
		StringBuilder ciplaQueryString = new StringBuilder();
		String tableMonth = null;
	/*	if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
			Iterator<String> stringIterator = prevTwelveMonths.iterator();
			while (stringIterator.hasNext()) {
				tableMonth = stringIterator.next();
				queryString.append("select ch.book_id as page_id, pt.user_id from page_tracking_" + tableMonth + " pt inner join chapter ch on (ch.chapter_id=pt.page_id) where pt.page_type='chapter' union all ");
				queryString.append("select bk.book_id as page_id, pt.user_id from book bk inner join (map_book_video mbv, page_tracking_" + tableMonth + "  pt) on (mbv.video_id=pt.page_id and mbv.book_id=bk.book_id) where bk.content_type='Video Atlas' and pt.page_type='video' union all ");
				queryString.append("select mbv.book_id as page_id, pt.user_id from page_tracking_" + tableMonth + " pt INNER JOIN map_book_video mbv ON mbv.video_id=pt.page_id where page_type='video'");
				if (stringIterator.hasNext()) {
					queryString.append(" union all ");
				}
			}
		} */
		//changes for cipla most viewed book
		if (!StringUtils.isEmpty(specialityGroup)) {
			ciplaQueryString.append("select id.isbn,id.generic_id,id.total_view from (");
			ciplaQueryString.append("select b.isbn, mv.generic_id, mv.total_view from most_view mv, book b where mv.generic_id=b.book_id AND mv.content_type='"+Constants.INFO_TYPE_BOOK+"'");
			ciplaQueryString.append(") as id inner join (speciality_content sc,speciality sp) on (sc.generic_id=id.generic_id and sp.speciality_id=sc.speciality_id) where sc.content_type in ('"+Constants.INFO_TYPE_BOOK+"','"+Constants.INFO_TYPE_VIDEOATLAS+"') AND sp.speciality_name='"+specialityGroup+"' group by id.isbn,id.generic_id,id.total_view");

		}

		List<Book> bookList = getJDBC().query(ciplaQueryString.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book bookDetail = new Book();
				bookDetail.setBookId(rs.getLong("generic_id"));
				bookDetail.setIsbn(rs.getString("isbn"));
				bookDetail.setCount(rs.getInt("total_view"));
				return bookDetail;
			}
		});
		if (bookList != null && !bookList.isEmpty()) {
			return bookList;
		}
		return null;
	}

	@Override
	public List<Book> getSeriesBookBrowse(Long collectionId, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto, String sortType) {

		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		} 
//	 	SCHOLARSTOR-1350
			if(sortType ==null ||sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
				sortType ="asc";
			}
		
		StringBuilder sb = new StringBuilder("select temp.* from map_book_taxonomy mbt1 inner join (");
		sb.append(" SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id ) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book b, book_settings bs, publisher p, map_collection_content mcc");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" , map_institution_purchase mip ");
		}
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND b.book_id=mip.artifact_id and mip.artifact_type='Book' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = mcc.artifact_id AND mcc.artifact_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		if ("Title".equals(sortByColumn)) {
			sb.append(" ORDER BY b.book_title " +sortType);
		} else {
			sb.append(" ORDER BY b.publishing_year " +sortType);
		}
		sb.append(" ) temp on temp.book_id = mbt1.book_id where mbt1.taxonomy_id = ? and mbt1.book_id IN (select artifact_id from map_collection_content where artifact_collection_id = ?)");

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		log.info("Book Query : " + sb.toString());

		return getJDBC().query(sb.toString(), this, collectionId, subjectId, collectionId);

	}

	@Override
	public List<Book> getBookDetailsByVideoId(List<Video> allVideoList) {
		List<Long> videoIdList = new ArrayList<Long>();
		allVideoList.stream().forEach(id -> videoIdList.add(id.getVideoId()));

		StringBuilder sb = new StringBuilder("SELECT book_id, count(book_id) as count from map_book_video where video_id in (:videoId) group by book_id");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("videoId", videoIdList);
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();
				book.setBookId(rs.getLong("book_id"));
				book.setCount(rs.getInt("count"));
				return book;
			}
		});
	}

	@Override
	public Integer getSubjectId(String category) {
		StringBuilder sb = new StringBuilder("SELECT taxonomy_id from taxonomy where subject_name = ? ");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), category);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public List<Book> getCiplaSeriesBooksBrowse(Long collectionId, String category, int startCount, int itemPerPage, String sortByColumn, Integer subjectId, String sortType) {
//	 	SCHOLARSTOR-1350 
		if(sortType ==null || sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
			sortType ="asc";
		}
		
		StringBuilder sb = new StringBuilder("select temp.* from map_book_taxonomy mbt1 inner join (");
		sb.append(" SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM  book_settings bs, publisher p, map_collection_content mcc,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id ");
		sb.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id    ");
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" AND p.publisher_id = b.publisher_id  ");
		sb.append(" AND (b.book_id = mcc.artifact_id AND specon.content_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ?  AND spec.speciality_name= ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		if ("Title".equals(sortByColumn)) {
			sb.append(" ORDER BY b.book_title " +sortType);
		} else {
			sb.append(" ORDER BY b.publishing_year " +sortType);
		}
		sb.append(" ) temp on temp.book_id = mbt1.book_id where mbt1.taxonomy_id = ? and mbt1.book_id IN (select artifact_id from map_collection_content where artifact_collection_id = ?)");

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		log.info("Book Query : " + sb.toString());

		return getJDBC().query(sb.toString(), this, collectionId, category, subjectId, collectionId);

	}

	@Override
	public List<Book> getCiplaSeriesBooksBrowseCount(Long collectionId, String category, int startCount, int itemPerPage, String sortByColumn, Integer subjectId) {

		StringBuilder sb = new StringBuilder("select temp.* from map_book_taxonomy mbt1 inner join (");
		sb.append(" SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM  book_settings bs, publisher p, map_collection_content mcc,book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id ");
		sb.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id    ");
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append(" AND p.publisher_id = b.publisher_id  ");
		sb.append(" AND (b.book_id = mcc.artifact_id AND specon.content_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ?  AND spec.speciality_name= ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		if ("Title".equals(sortByColumn)) {
			sb.append(" ORDER BY b.book_title");
		} else {
			sb.append(" ORDER BY b.publishing_year");
		}
		sb.append(" ) temp on temp.book_id = mbt1.book_id where mbt1.taxonomy_id = ? and mbt1.book_id IN (select artifact_id from map_collection_content where artifact_collection_id = ?)");

		log.info("getCiplaSeriesBooksBrowseCount : " + sb.toString());

		return getJDBC().query(sb.toString(), this, collectionId, category, subjectId, collectionId);

	}

	@Override
	public List<Book> getSeriesBookBrowseCount(Long collectionId, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto) {

		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("select temp.* from map_book_taxonomy mbt1 inner join (");
		sb.append(" SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.featured, b.book_title, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, b.rating, bs.setting_value as overview, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id ) AS subjectIds, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book b, book_settings bs, publisher p, map_collection_content mcc");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" ,map_institution_purchase mip ");
		}
		sb.append(" WHERE (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND b.book_id=mip.artifact_id and mip.artifact_type='Book' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = mcc.artifact_id AND mcc.artifact_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" AND mcc.artifact_collection_id = ? AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		if ("Title".equals(sortByColumn)) {
			sb.append(" ORDER BY b.book_title");
		} else {
			sb.append(" ORDER BY b.publishing_year");
		}
		sb.append(" ) temp on temp.book_id = mbt1.book_id where mbt1.taxonomy_id = ? and mbt1.book_id IN (select artifact_id from map_collection_content where artifact_collection_id = ?)");

		log.info("Book Query : " + sb.toString());

		return getJDBC().query(sb.toString(), this, collectionId, subjectId, collectionId);

	}

	@Override
	public Integer getCaseIsbnAccessCheck(String isbn, String category, long bookId) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(b.isbn) from book b  ");
		sb.append(" INNER JOIN (speciality_content sc,speciality sp) ON (sc.generic_id=b.book_id AND sc.speciality_id=sp.speciality_id)");
		sb.append(" INNER JOIN map_user_speciality mas ON (sp.speciality_id = mas.speciality_id ) ");
		sb.append(" WHERE  sp.speciality_name=? AND b.isbn = ?  AND b.book_id =? ");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), category, isbn, bookId);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}
	
	// author and editor for Book List 
	@Override
	public Book getBookContributors(long bookId,String isbn) {
		Object[] arr = new Object[0];
		StringBuilder sb = new StringBuilder();
		if(StringUtils.isNotEmpty(isbn)) {
		sb.append(" SELECT ");
		sb.append(" (SELECT GROUP_CONCAT(' ',a.author SEPARATOR ',') AS author  FROM  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author ");
		sb.append("  FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id =  (select book_id from book where isbn= ? ) group by  mba.seq_no)  as a ) as authors,");
		sb.append(" (SELECT GROUP_CONCAT(' ',t.editors SEPARATOR ',') AS editors  FROM (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append("  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id =  (select book_id from book where isbn= ? )  group  by mbe.seq_no) as t ) as editors");
		sb.append("  FROM book b WHERE  b.book_id =  (select book_id from book where isbn= ? ) ");
			
		arr = new Object[] { isbn,isbn,isbn};
		}else {
		sb.append(" SELECT ");
		sb.append(" (SELECT GROUP_CONCAT(' ',a.author SEPARATOR ',') AS author  FROM  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author ");
		sb.append("  FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = ? group by  mba.seq_no)  as a ) as authors,");
		sb.append(" (SELECT GROUP_CONCAT(' ',t.editors SEPARATOR ',') AS editors  FROM (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append("  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = ?  group  by mbe.seq_no) as t ) as editors");
		sb.append("  FROM book b WHERE  b.book_id = ?");
		arr = new Object[] {bookId,bookId,bookId};
		}

		List<Book> books = getJDBC().query(sb.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					book.setContributors(rs.getString("authors"));
				} else {
					book.setEditedBook(true);
					book.setContributors(rs.getString("editors"));
				}
				return book;
			}
		/*},bookId,bookId,bookId);*/
		},arr);

		if (CollectionUtils.isNotEmpty(books)) {
			return books.get(0);
		}

		return null;
	}
	// Chapter Author Name 
	@Override
	public Book getChapterContributors(long ChapterId,String isbn) {
		Object[] arr = new Object[0];
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  ( SELECT GROUP_CONCAT(' ',a.author SEPARATOR ',') AS author FROM  ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author  ");
		sb.append("  FROM map_chapter_author mca, author au WHERE au.author_id = mca.author_id AND mca.chapter_id = ? group by  mca.seq_no)  as a ) as authors ,");
		sb.append(" (SELECT GROUP_CONCAT(' ',t.editors SEPARATOR ',') AS editors  FROM ( Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append("  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = (Select book_id from book where isbn =? ) group  by mbe.seq_no) as t ) as editors ");
		sb.append("   FROM chapter c WHERE  c.chapter_id = ? ");
		arr = new Object[] {ChapterId,isbn,ChapterId};

		List<Book> books = getJDBC().query(sb.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					book.setContributors(rs.getString("authors"));
				} else {
					book.setEditedBook(true);
					book.setContributors(rs.getString("editors"));
				}
				return book;
			}
		},arr);

		if (CollectionUtils.isNotEmpty(books)) {
			return books.get(0);
		}

		return null;
	}
	
	@Override
	public String getBookReview(long bookId) {
		StringBuilder sb=new StringBuilder(" SELECT (CASE WHEN review_type='Doody' THEN 'Doody' ");
		sb.append(" WHEN review_type='Other' THEN 'Other' ");
		sb.append(" WHEN review_type='Both' THEN 'Both' END) ");
		sb.append(" AS review FROM book_review br WHERE book_id=? ");
		List<String> bookR = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), bookId);
		if (bookR != null && !bookR.isEmpty()) {
			return bookR.get(0);
		}
		return null;

			
	}	
	// for Article Author behalf of Article Id 
	@Override
	public Book getArticleContributors(long articleId,String isbn) {
		Object[] arr = new Object[0];
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  ( SELECT GROUP_CONCAT(' ',a.author SEPARATOR ',') AS author FROM ");
		sb.append("  (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author  ");
		sb.append(" FROM  map_article_author maa ,author au   WHERE maa.author_id = au.author_id AND maa.article_id = ? group by  maa.seq_no)  as a )  AS authors ");
		sb.append("  From article art  where art.article_id =? ");
		arr = new Object[] {articleId,articleId};
		List<Book> books = getJDBC().query(sb.toString(), new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book book = new Book();
					book.setContributors(rs.getString("authors"));
				return book;
			}
		},arr);

		if (CollectionUtils.isNotEmpty(books)) {
			return books.get(0);
		}

		return null;
	}
	
	// Changes for Images Bank
	@Override
	public List<ImageBank> getAllCiplaImages(String publisherCode, String category, String contentType, int startCount, int itemPerPage, String sortByColumn, String childCategory) {
		StringBuilder sb = new StringBuilder();
		String str="";
		sb.append(" SELECT image_bank_id, image_title,image_name,image_path,caption,keywords,speciality ");
		sb.append(" FROM image_bank ");
		sb.append(" WHERE binary speciality like  '%"+category+"%' ");
		if(childCategory != null && !childCategory.equals("all")) {
			if(childCategory.contains("'")) {
				str = childCategory.replace("'","\\'");
				sb.append(" AND keywords like '%"+str+"%'");
			}else{
				sb.append(" AND keywords like '%"+childCategory+"%'");
			}
			
			
		}
		//Object[] arr = new Object[] {category };
		/*if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
			arr = new Object[] { publisherCode, contentType, category, childCategory };
		} else {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
			arr = new Object[] { publisherCode, contentType, category };
			}*/
		sb.append(" ORDER BY image_bank_id asc ");
		/*if ("Title".equals(sortByColumn)) {
			sb.append("b.book_title");
		} else {
			sb.append(sortByColumn);
		}*/

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		List<ImageBank> imageBanks = getJDBC().query(sb.toString(), new RowMapper<ImageBank>() {
			@Override
			public ImageBank mapRow(ResultSet rs, int rownumber) throws SQLException {
				ImageBank imageBank = new ImageBank();
				imageBank.setImagebankId(rs.getLong("image_bank_id"));
				imageBank.setImageTitle(rs.getString("image_title"));
				imageBank.setImageName(rs.getString("image_name"));
				imageBank.setImagePath(rs.getString("image_path"));
				imageBank.setCaption(rs.getString("caption"));
				imageBank.setKeywords(rs.getString("keywords"));
				imageBank.setSpeciality(rs.getString("speciality"));

				return imageBank;
			}
		});

		if (CollectionUtils.isNotEmpty(imageBanks)) {
			return imageBanks;
		}
		log.debug("imageBanks Dao Impl ------------------------>");
		
		return null;

	}
	
	@Override
	public Integer getAllCiplaImagesCount(String publisherCode, String category, String contentType, String childCategory) {
		String str="";
		StringBuilder sb = new StringBuilder(" SELECT count(1) FROM  image_bank   ");
		sb.append("  WHERE binary speciality like '%"+category+"%'  ");
		if(childCategory != null && !childCategory.equals("all")) {
			if(childCategory.contains("'")) {
				str = childCategory.replace("'","\\'");
				sb.append(" AND keywords like '%"+str+"%'");
			}else{
				sb.append(" AND keywords like '%"+childCategory+"%'");
			}
			
		
		}
		//Object[] arguments = new Object[] {category };

	/*	if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx, taxonomy tx1 WHERE  (mbt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
			arguments = new Object[] { publisherCode, contentType, category, childCategory };
		}*/

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}
//JAYPEE-1761
	@Override
	public String checkBookExist(String isbn) {
		String sb = ("SELECT COUNT(*) FROM book WHERE isbn = ? AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		 return getJDBC().queryForObject(sb, new Object[]{isbn}, String.class);
	}
}
