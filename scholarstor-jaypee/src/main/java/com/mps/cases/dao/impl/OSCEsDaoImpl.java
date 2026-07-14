package com.mps.cases.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.cases.dao.OSCEsDao;
import com.mps.cases.model.BookCase;
import com.mps.cases.model.BookOSCEs;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.SessionTrackingObject;



@Repository("oscesDAO")
public class OSCEsDaoImpl extends GenericDaoImpl<BookOSCEs, Long> implements OSCEsDao, RowMapper<BookOSCEs> {
	

	public OSCEsDaoImpl() {
		super(BookOSCEs.class);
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

	public BookOSCEs mapRow(ResultSet rs, int arg1) throws SQLException {
		BookOSCEs bookOSCEs = new BookOSCEs();
		bookOSCEs.setOscesId(rs.getLong("book_osces_id"));
		bookOSCEs.setBookId(rs.getLong("book_id"));
		bookOSCEs.setTitle(rs.getString("title"));
		bookOSCEs.setFileName(rs.getString("file_name"));
		bookOSCEs.setDescription(rs.getString("description"));
		bookOSCEs.setPublisherCode(rs.getString("publisher_code"));
		bookOSCEs.setIsbn(rs.getString("isbn"));
		if (StringUtils.isNotBlank(rs.getString("authors"))) {
			bookOSCEs.setContributors(rs.getString("authors"));
		}
		else if(StringUtils.isNotBlank(rs.getString("editors"))) 
		{
			bookOSCEs.setContributors(rs.getString("editors"));
		}
		return bookOSCEs;
	}

	@Override
	public List<BookOSCEs> getAllOSCEs(String publisherCode, int startCount, int itemPerPage, String sortByColumn,
	                                   Long taxonomyId, SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT bo.book_osces_id,b.book_id, bo.title, bo.file_name, bo.description, b.isbn, p.publisher_code,");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author " );
		sb.append(" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id ) AS authors,  ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book_osces bo LEFT JOIN map_book_osces mbo ON mbo.book_osces_id = bo.book_osces_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" INNER JOIN map_institution_purchase mip ON (mbo.book_id=mip.artifact_id )");
		}
		sb.append(" JOIN book b ON b.book_id = mbo.book_id");
		sb.append(" JOIN map_osces_taxonomy mtx ON mtx.book_osces_id = bo.book_osces_id");
		sb.append(" JOIN taxonomy txx ON mtx.taxonomy_id = txx.taxonomy_id");
		sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id ");
		sb.append(" WHERE p.publisher_code=? and txx.taxonomy_id=?  AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'  AND bo.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		}
		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("bo.title");
		} else {
			sb.append(sortByColumn);
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		List<BookOSCEs> osces = getJDBC().query(sb.toString(), this, publisherCode, taxonomyId);
		if (CollectionUtils.isNotEmpty(osces)) {
			return osces;
		}
		return Collections.emptyList();
	}


	@Override
	public int getOSCEsCount(String publisherCode, Long taxonomyId, SessionTrackingObject sto) {
	    String customerType = "";
	    if (sto != null && sto.getUser() != null) {
	        customerType = sto.getUser().getCustomerType();
	    }

	    StringBuilder sb = new StringBuilder(" SELECT count(1) ");
	    sb.append(" FROM book_osces bc ");
	    sb.append(" LEFT JOIN map_book_osces mbc ON mbc.book_osces_id = bc.book_osces_id ");

	    if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
	        sb.append(" INNER JOIN map_institution_purchase mip ON (mbc.book_id = mip.artifact_id) ");
	    }

	    sb.append(" JOIN book b ON b.book_id = mbc.book_id ");
	    sb.append(" JOIN map_osces_taxonomy mtx ON mtx.book_osces_id = bc.book_osces_id ");
	    sb.append(" JOIN taxonomy txx ON mtx.taxonomy_id = txx.taxonomy_id ");
	    sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id ");
	    sb.append(" WHERE p.publisher_code = ? AND txx.taxonomy_id = ? ");
	    sb.append(" AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
	    sb.append(" AND bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

	    if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
	        if (sto != null && sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
	            sb.append(" AND mip.institute_id = " + sto.getInstitutes().get(0).getInstituteId());
	            sb.append(" AND mip.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
	        }
	    }

	    List<Integer> count = getJDBC().query(sb.toString(),new SingleColumnRowMapper<>(Integer.class),publisherCode, taxonomyId);

	    if (count != null && !count.isEmpty()) {
	        return count.get(0);
	    }
	    return 0;
	}


	@Override
	public BookOSCEs getOscesKeys(Long bookOSCEsId) {
		StringBuilder sb = new StringBuilder(" Select GROUP_CONCAT(k.keyword_value SEPARATOR '~~') AS keywords ");
		sb.append(" FROM keywords k WHERE k.keyword_type = '" + Constants.INFO_TYPE_OSCES + "'");
		sb.append("  AND k.generic_id =? ");
		Object[] parameter = new Object[] { bookOSCEsId };
		List<BookOSCEs> oscesKeyList = getJDBC().query(sb.toString(), parameter, new RowMapper<BookOSCEs>() {
			@Override
			public BookOSCEs mapRow(ResultSet rs, int rowNum) throws SQLException {
				BookOSCEs bookOsces = new BookOSCEs();
				bookOsces.setKeywords(StringUtils.isNotBlank(rs.getString("keywords")) ? rs.getString("keywords").split("~~") : null);
				return bookOsces;
			}
		});
		if (CollectionUtils.isNotEmpty(oscesKeyList)) {
			return oscesKeyList.get(0);
		}

		return null;
	}
	

	@Override
	public BookOSCEs getOscesDetails(Long bookOSCEsId, String publisherCode, String isbn) {
			StringBuilder sb = new StringBuilder("SELECT bc.book_osces_id,b.book_id,bc.title,bc.file_name,bc.description,p.publisher_code, b.isbn, ");
			sb.append(" (SELECT GROUP_CONCAT(' ',a.author SEPARATOR ',') AS author  FROM  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author ");
			sb.append(" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id =  (select book_id from book where isbn= ? ) group by  mba.seq_no)  as a ) as authors,");
			sb.append(" (SELECT GROUP_CONCAT(' ',t.editors SEPARATOR ',') AS editors  FROM (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id =  (select book_id from book where isbn= ? )  group  by mbe.seq_no) as t ) as editors ");
			
			sb.append(" FROM book_osces bc JOIN map_book_osces mbc ON mbc.book_osces_id = bc.book_osces_id ");
			sb.append(" JOIN book b ON b.book_id = mbc.book_id ");
			sb.append(" JOIN publisher p ON b.publisher_id = p.publisher_id");
			sb.append(" WHERE bc.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
			sb.append(" AND bc.book_osces_id=? AND p.publisher_code =?  AND b.isbn = ? ");

			List<BookOSCEs> osces= getJDBC().query(sb.toString(),new RowMapper<BookOSCEs>() {
				@Override
				public BookOSCEs mapRow(ResultSet rs, int arg1) throws SQLException {
					BookOSCEs bookOsces = new BookOSCEs();
					bookOsces.setOscesId(rs.getLong("book_osces_id"));
					bookOsces.setBookId(rs.getLong("book_id"));
					bookOsces.setTitle(rs.getString("title"));
					bookOsces.setFileName(rs.getString("file_name"));
					bookOsces.setDescription(rs.getString("description"));
					bookOsces.setPublisherCode(rs.getString("publisher_code"));
					bookOsces.setIsbn(rs.getString("isbn"));
					if (StringUtils.isNotBlank(rs.getString("authors"))) {
						bookOsces.setContributors(rs.getString("authors"));
					}else if(StringUtils.isNotBlank(rs.getString("editors"))){
						bookOsces.setContributors(rs.getString("editors"));
					}
					return bookOsces;
				}
			}, isbn, isbn, bookOSCEsId, publisherCode, isbn);
					
			if (CollectionUtils.isNotEmpty(osces)) {
				return osces.get(0);
			}
			return null;
		}

	@Override
	public int getOsceCount() {
	    String sql = "SELECT COUNT(*) FROM book_osces WHERE display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'";
	    return getJDBC().queryForObject(sql, Integer.class);
	}



	
}

