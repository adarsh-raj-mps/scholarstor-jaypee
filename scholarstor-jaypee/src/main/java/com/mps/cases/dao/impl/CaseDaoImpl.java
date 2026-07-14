package com.mps.cases.dao.impl;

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

import com.mps.book.model.Book;
import com.mps.cases.dao.CaseDao;
import com.mps.cases.model.BookCase;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.SessionTrackingObject;

@Repository("caseDAO")
public class CaseDaoImpl extends GenericDaoImpl<BookCase, Long> implements CaseDao, RowMapper<BookCase> {

	public CaseDaoImpl() {
		super(BookCase.class);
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
	public BookCase mapRow(ResultSet rs, int arg1) throws SQLException {
		BookCase bookCase = new BookCase();
		bookCase.setCaseId(rs.getLong("book_case_id"));
		bookCase.setBookId(rs.getLong("book_id"));
		bookCase.setTitle(rs.getString("title"));
		bookCase.setFileName(rs.getString("file_name"));
		bookCase.setDescription(rs.getString("description"));
		bookCase.setPublisherCode(rs.getString("publisher_code"));
		bookCase.setIsbn(rs.getString("isbn"));
		if (StringUtils.isNotBlank(rs.getString("authors"))) {
			bookCase.setContributors(rs.getString("authors"));
		}
		else if(StringUtils.isNotBlank(rs.getString("editors"))) 
		{
			bookCase.setContributors(rs.getString("editors"));
		}
		return bookCase;
	}

	@Override
	public List<BookCase> getAllCases(String publisherCode, int startCount, int itemPerPage, String sortByColumn, Long taxonomyId,SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT bc.book_case_id,b.book_id, bc.title, bc.file_name, bc.description, b.isbn, p.publisher_code,");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author " );
		sb.append(" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id ) AS authors,  ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book_case bc LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" INNER JOIN map_institution_purchase mip ON (mbc.book_id=mip.artifact_id )");
		}
		sb.append(" JOIN book b ON b.book_id = mbc.book_id");
		sb.append(" JOIN map_case_taxonomy mtx ON mtx.book_case_id = bc.book_case_id");
		sb.append(" JOIN taxonomy txx ON mtx.taxonomy_id = txx.taxonomy_id");
		sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id ");
		sb.append(" WHERE p.publisher_code=? and txx.taxonomy_id=?  AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'  AND bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		}
		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("bc.title");
		} else {
			sb.append(sortByColumn);
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		List<BookCase> cases = getJDBC().query(sb.toString(), this, publisherCode, taxonomyId);
		if (CollectionUtils.isNotEmpty(cases)) {
			return cases;
		}
		return Collections.emptyList();

	}

	@Override
	public int getCasesCount(String publisherCode, Long taxonomyId,SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder(" SELECT count(1) ");
		sb.append(" FROM book_case bc LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" INNER JOIN map_institution_purchase mip ON (mbc.book_id=mip.artifact_id )");
		}
		sb.append(" JOIN book b ON b.book_id = mbc.book_id");
		sb.append(" JOIN map_case_taxonomy mtx ON mtx.book_case_id = bc.book_case_id");
		sb.append(" JOIN taxonomy txx ON mtx.taxonomy_id = txx.taxonomy_id ");
		sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id ");
		sb.append(" WHERE p.publisher_code = ? AND txx.taxonomy_id = ? ");
		sb.append(" AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		}
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), publisherCode, taxonomyId);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public BookCase getCaseDetails(Long bookCaseId, String publisherCode, String isbn) {
		StringBuilder sb = new StringBuilder("SELECT bc.book_case_id,b.book_id,bc.title,bc.file_name,bc.description,p.publisher_code, b.isbn, ");
		sb.append(" (SELECT GROUP_CONCAT(' ',a.author SEPARATOR ',') AS author  FROM  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author ");
		sb.append(" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id =  (select book_id from book where isbn= ? ) group by  mba.seq_no)  as a ) as authors,");
		sb.append(" (SELECT GROUP_CONCAT(' ',t.editors SEPARATOR ',') AS editors  FROM (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id =  (select book_id from book where isbn= ? )  group  by mbe.seq_no) as t ) as editors ");
		
		sb.append(" FROM book_case bc JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id ");
		sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id");
		sb.append(" WHERE bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" AND bc.book_case_id=? AND p.publisher_code =?  AND b.isbn = ? ");

		List<BookCase> cases = getJDBC().query(sb.toString(),new RowMapper<BookCase>() {
			@Override
			public BookCase mapRow(ResultSet rs, int arg1) throws SQLException {
				BookCase bookCase = new BookCase();
				bookCase.setCaseId(rs.getLong("book_case_id"));
				bookCase.setBookId(rs.getLong("book_id"));
				bookCase.setTitle(rs.getString("title"));
				bookCase.setFileName(rs.getString("file_name"));
				bookCase.setDescription(rs.getString("description"));
				bookCase.setPublisherCode(rs.getString("publisher_code"));
				bookCase.setIsbn(rs.getString("isbn"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					bookCase.setContributors(rs.getString("authors"));
				}else if(StringUtils.isNotBlank(rs.getString("editors"))){
					bookCase.setContributors(rs.getString("editors"));
				}
				return bookCase;
			}
		}, isbn, isbn, bookCaseId, publisherCode, isbn);
				
				
	/*public BookCase mapRow(ResultSet rs, int arg1) throws SQLException {
			BookCase bookCase = new BookCase();
			bookCase.setCaseId(rs.getLong("book_case_id"));
			bookCase.setBookId(rs.getLong("book_id"));
			bookCase.setTitle(rs.getString("title"));
			bookCase.setFileName(rs.getString("file_name"));
			bookCase.setDescription(rs.getString("description"));
			bookCase.setPublisherCode(rs.getString("publisher_code"));
			bookCase.setIsbn(rs.getString("isbn"));
			if (StringUtils.isNotBlank(rs.getString("authors"))) {
				bookCase.setContributors(rs.getString("authors"));
			}
			return bookCase;
		}isbn, isbn, bookCaseId, publisherCode, isbn);*/
		if (CollectionUtils.isNotEmpty(cases)) {
			return cases.get(0);
		}
		return null;
	}

	@Override
	public BookCase getCaseKeys(Long bookCaseId) {
		StringBuilder sb = new StringBuilder(" Select GROUP_CONCAT(k.keyword_value SEPARATOR '~~') AS keywords ");
		sb.append(" FROM keywords k WHERE k.keyword_type = '" + Constants.INFO_TYPE_CASE + "'");
		sb.append("  AND k.generic_id =? ");
		Object[] parameter = new Object[] { bookCaseId };
		List<BookCase> caseKeyList = getJDBC().query(sb.toString(), parameter, new RowMapper<BookCase>() {
			@Override
			public BookCase mapRow(ResultSet rs, int rowNum) throws SQLException {
				BookCase bookCase = new BookCase();
				bookCase.setKeywords(StringUtils.isNotBlank(rs.getString("keywords")) ? rs.getString("keywords").split("~~") : null);
				return bookCase;
			}
		});
		if (CollectionUtils.isNotEmpty(caseKeyList)) {
			return caseKeyList.get(0);
		}

		return null;
	}

	@Override
	public List<BookCase> getCiplaAllCases(String publisherCode, int startCount, int itemPerPage, String sortByColumn, Long taxonomyId, String category) {
		StringBuilder sb = new StringBuilder("SELECT bc.book_case_id,b.book_id, bc.title, bc.file_name, bc.description, b.isbn, p.publisher_code,");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author  ");
		sb.append(" FROM map_book_case_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_case_id = bc.book_case_id) AS authors  ");
		sb.append(" FROM book_case bc LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id");
		sb.append("  INNER JOIN speciality_content specon ON specon.generic_id=mbc.book_id   INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id    ");
		sb.append(" JOIN map_case_taxonomy mtx ON mtx.book_case_id = bc.book_case_id");
		sb.append(" JOIN taxonomy txx ON mtx.taxonomy_id = txx.taxonomy_id");
		sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id ");
		sb.append(" WHERE p.publisher_code=? and txx.taxonomy_id=?  AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND specon.content_type= '" + Constants.INFO_TYPE_BOOK + "' AND spec.speciality_name= ?   ");
		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("bc.title");
		} else {
			sb.append(sortByColumn);
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		List<BookCase> cases = getJDBC().query(sb.toString(), this, publisherCode, taxonomyId, category);
		if (CollectionUtils.isNotEmpty(cases)) {
			return cases;
		}
		return Collections.emptyList();

	}

	@Override
	public int getCiplaCasesCount(String publisherCode, Long taxonomyId, String category) {
		StringBuilder sb = new StringBuilder(" SELECT count(1) ");
		sb.append(" FROM book_case bc LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id");
		sb.append(" INNER JOIN speciality_content specon ON specon.generic_id=mbc.book_id   INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" JOIN map_case_taxonomy mtx ON mtx.book_case_id = bc.book_case_id");
		sb.append(" JOIN taxonomy txx ON mtx.taxonomy_id = txx.taxonomy_id");
		sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id");
		sb.append(" WHERE p.publisher_code = ? AND txx.taxonomy_id = ? ");
		sb.append(" AND bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND specon.content_type= '" + Constants.INFO_TYPE_BOOK + "' AND spec.speciality_name= ? ");

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), publisherCode, taxonomyId, category);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public List<BookCase> getCaseDetailsById(String caseId) {
			String[] BookCaseIds = caseId.split(",");
			StringBuilder sb = new StringBuilder("SELECT bc.book_case_id,b.book_id, bc.title, bc.file_name, bc.description, b.isbn, p.publisher_code,");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author  ");
			sb.append(" FROM map_book_case_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_case_id = bc.book_case_id) AS authors,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') "); // Add editor and check RowMapper editor is null or not for ent & organs 
			sb.append(" AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM book_case bc LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
			sb.append(" JOIN book b ON b.book_id = mbc.book_id");
			sb.append(" JOIN map_case_taxonomy mtx ON mtx.book_case_id = bc.book_case_id");
			sb.append(" JOIN taxonomy txx ON mtx.taxonomy_id = txx.taxonomy_id");
			sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id ");
			sb.append(" Where bc.book_case_id in(:caseIds)   AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
			NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
			MapSqlParameterSource parameters = new MapSqlParameterSource();
			parameters.addValue("caseIds", Arrays.asList(BookCaseIds));
			return namedParameterJdbcTemplate.query(sb.toString(), parameters, this);
		}

	@Override
	public long getCasesCount() {
		StringBuilder sb = new StringBuilder("SELECT COUNT(bc.book_case_id) AS no_of_Cases  FROM book_case bc LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id WHERE bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class));
	}
	
}