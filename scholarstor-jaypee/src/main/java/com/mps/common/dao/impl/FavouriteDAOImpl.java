package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.FavouriteDAO;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.SessionTrackingObject;

@Repository("favouriteDAO")
public class FavouriteDAOImpl extends GenericDaoImpl<FavouriteDTO, Long> implements FavouriteDAO, RowMapper<FavouriteDTO> {

	public FavouriteDAOImpl() {
		super(FavouriteDTO.class);
	}

	@Override
	public String getTableName() {
		return "user_favourite";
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
	public FavouriteDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
		return null;
	}

	@Override
	public int saveFavorite(FavouriteDTO favourite) {
		String countQuery = "SELECT count(1) FROM user_favourite WHERE favourite_type = ?  AND favourite_type_id = ? AND user_id = ? ";
		List<Integer> chapterFavourite = getJDBC().query(countQuery, new SingleColumnRowMapper<Integer>(Integer.class), favourite.getFavouriteType(), favourite.getFavouriteTypeId(), favourite.getUserId());

		if (chapterFavourite.get(0) == 0) {
			String insertsql = "INSERT INTO user_favourite (favourite_type, favourite_type_id, user_id, publisher_id, created_by, updated_by) VALUES (?,?,?,?,?,?)";
			return getJDBC().update(insertsql, favourite.getFavouriteType(), favourite.getFavouriteTypeId(), favourite.getUserId(), favourite.getPublisherId(), favourite.getUserId(), favourite.getUserId());
		}

		return 0;
	}

	@Override
	public List<FavouriteDTO> getUserFavouriteBookList(long userId, int startCount, int itemPerPage, SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT DISTINCT b.book_id, b.isbn, b.book_title,uf.favourite_id FROM user_favourite uf ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN book b ON (b.book_id = uf.favourite_type_id AND uf.favourite_type = '" + Constants.INFO_TYPE_BOOK + "')");
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id=mip.artifact_id AND artifact_type= '" + Constants.INFO_TYPE_BOOK + "') ");
			sb.append(" WHERE uf.user_id = ? AND mip.institute_id= "+ sto.getInstitutes().get(0).getInstituteId() +" AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ORDER BY uf.favourite_id DESC ");
		}
		else {
		sb.append("JOIN book b ON (b.book_id = uf.favourite_type_id AND uf.favourite_type = '" + Constants.INFO_TYPE_BOOK + "') WHERE uf.user_id = ? AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ORDER BY uf.favourite_id DESC");
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}
		return getJDBC().query(sb.toString(), new RowMapper<FavouriteDTO>() {
			@Override
			public FavouriteDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				FavouriteDTO favouriteDTO = new FavouriteDTO();
				favouriteDTO.setFavouriteTypeId(rs.getLong("book_id"));
				favouriteDTO.setIsbn(rs.getString("isbn"));
				favouriteDTO.setFavouriteTitle(rs.getString("book_title"));
				return favouriteDTO;
			}
		}, userId);
	}

	@Override

	public int getFavouritesAllTabCount(long userId, String reviewType,SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT COUNT( DISTINCT uf.favourite_type_id) FROM user_favourite uf ");
		if(reviewType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())))) {
			sb.append(" ,book b ");
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id=mip.artifact_id AND artifact_type= '"+Constants.INFO_TYPE_BOOK+"' ) ");
		}
		if(reviewType.equalsIgnoreCase(Constants.ALERT_TYPE_JOURNAL) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())))) {
			sb.append(" ,journal j ");
			sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)   ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id )");
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		}/*else if(reviewType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())))) {
		}*/
		else if(reviewType.equalsIgnoreCase(Constants.INFO_TYPE_CASE) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())))) {
			sb.append(" ,book_case bc ");
			sb.append(" INNER JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
			sb.append(" INNER JOIN map_institution_purchase mip ON (mbc.book_id=mip.artifact_id ) ");
			sb.append(" INNER JOIN book b ON b.book_id = mbc.book_id ");
			}
		
		sb.append(" WHERE uf.favourite_type=? AND uf.user_id=?  ");
		
		if(reviewType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())))) {
		sb.append(" AND b.book_id = uf.favourite_type_id AND  mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" ");
		sb.append(" AND mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		}
		if(reviewType.equalsIgnoreCase(Constants.ALERT_TYPE_JOURNAL) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())))) {
			sb.append(" AND j.journal_id = uf.favourite_type_id ");	
			sb.append(" AND  mus.site_id ="+ sto.getInstitutes().get(0).getInstituteId() +" ");	
			sb.append(" AND mus.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND j.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"'");	
		}
		else if(reviewType.equalsIgnoreCase(Constants.INFO_TYPE_CASE) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())))) {
			sb.append(" AND bc.book_case_id = uf.favourite_type_id ");
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" ");
			sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		
		}
		
	//	SELECT COUNT(1) FROM user_favourite WHERE favourite_type=? AND user_id=? ");

		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), reviewType, userId);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteJournals(long userId,int jrnStartCount, int itemPerPage,SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT DISTINCT j.journal_id,uf.favourite_id, CASE WHEN (j.print_issn='' and j.e_issn='') then 'NA' ");
		sb.append(" WHEN( j.print_issn='' and j.e_issn!='') then concat('NA/',j.e_issn)");
		sb.append(" WHEN(j.print_issn!='' and j.e_issn='')then concat(j.print_issn,'/NA')");
		sb.append(" else  concat(j.print_issn,'/',j.e_issn) END AS issn ,j.journal_title,j.journal_code from journal j ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			
		}
		sb.append(" JOIN user_favourite uf ON j.journal_id = uf.favourite_type_id ");
		
		sb.append(" WHERE uf.user_id = ? AND j.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append("  AND  mus.site_id ="+ sto.getInstitutes().get(0).getInstituteId() +"  AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND uf.favourite_type= '" + Constants.INFO_TYPE_JOURNAL + "' ");
		sb.append(" ORDER BY uf.favourite_id DESC ");
		
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (jrnStartCount) + "," + itemPerPage);
		}
		return getJDBC().query(sb.toString(), new RowMapper<FavouriteDTO>() {
			@Override
			public FavouriteDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				FavouriteDTO favouriteDTO = new FavouriteDTO();
				favouriteDTO.setFavouriteTypeId(rs.getLong("journal_id"));
				favouriteDTO.setFavouriteTitle(rs.getString("journal_title"));
				favouriteDTO.setIssn(rs.getString("issn"));
				favouriteDTO.setJournalCode(rs.getString("journal_code"));
				return favouriteDTO;
			}
		}, userId);
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteVideoAtlas(long userId, int vdoAtlstartCount, int itemPerPage, SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder();
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append("SELECT DISTINCT b.isbn, b.book_id, b.book_title,uf.favourite_id FROM user_favourite uf ");
			sb.append(" JOIN book b ON (b.book_id = uf.favourite_type_id AND uf.favourite_type ='" + Constants.INFO_TYPE_VIDEOATLAS + "' )");
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id=mip.artifact_id AND artifact_type= '"+Constants.INFO_TYPE_BOOK+"') ");
			sb.append(" WHERE uf.user_id = ? AND mip.institute_id ="+ sto.getInstitutes().get(0).getInstituteId() +" AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ORDER BY uf.favourite_id DESC");	
		}else {
			sb.append("SELECT b.isbn, b.book_id, b.isbn, b.book_title,uf.favourite_id FROM user_favourite uf ");
			sb.append(" JOIN book b ON (b.book_id = uf.favourite_type_id AND uf.favourite_type ='" + Constants.INFO_TYPE_VIDEOATLAS + "' AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "') ");
			sb.append(" WHERE uf.user_id = ? ORDER BY uf.favourite_id DESC");
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (vdoAtlstartCount) + "," + itemPerPage);
		}
		return getJDBC().query(sb.toString(), new RowMapper<FavouriteDTO>() {
			@Override
			public FavouriteDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				FavouriteDTO favouriteDTO = new FavouriteDTO();
				favouriteDTO.setFavouriteTypeId(rs.getLong("book_id"));
				favouriteDTO.setIsbn(rs.getString("isbn"));
				favouriteDTO.setFavouriteTitle(rs.getString("book_title"));
				return favouriteDTO;
			}
		}, userId);
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteVideo(long userId, int videoStartCount, int itemPerPage, SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder("(SELECT distinct(v.video_id) , b.isbn, v.title ,uf.favourite_id, 'Book' as vtype  FROM video v  JOIN map_book_video mbv ON v.video_id = mbv.video_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
		sb.append(" JOIN book b on mbv.book_id =b.book_id JOIN map_institution_purchase mip ON ( b.book_id=mip.artifact_id AND artifact_type='" + Constants.INFO_TYPE_BOOK + "' )");
		sb.append(" AND b.book_id = mbv.book_id AND v.video_id = mbv.video_id JOIN user_favourite uf on v.video_id =uf.favourite_type_id ");
		sb.append(" WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		sb.append(" AND  mip.institute_id ="+ sto.getInstitutes().get(0).getInstituteId() +" AND uf.user_id = ? ) ");
		}
		else {
		sb.append(" JOIN book b on mbv.book_id =b.book_id JOIN user_favourite uf on v.video_id =uf.favourite_type_id ");
		sb.append(" WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' and uf.user_id = ? )");
		}
		paramList.add(userId);
		sb.append(" UNION ");
		sb.append(" (SELECT distinct(v.video_id) , j.journal_code, v.title ,uf.favourite_id, 'Journal' as vtype FROM video v ");
		sb.append(" JOIN map_video_journal mvj ON v.video_id = mvj.video_id JOIN journal j on mvj.journal_id =j.journal_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id )  JOIN map_institute_subscription mus ");
		sb.append(" ON (s.subscription_id= mus.subscription_id) JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN  user_favourite uf on v.video_id =uf.favourite_type_id WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND j.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		sb.append(" AND  mus.site_id ="+ sto.getInstitutes().get(0).getInstituteId() +" AND uf.user_id = ? ) ");
		}
		else {
		sb.append(" JOIN  user_favourite uf on v.video_id =uf.favourite_type_id WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND j.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' and uf.user_id = ? ) ");
		}
		paramList.add(userId);
		sb.append("ORDER BY favourite_id DESC ");
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (videoStartCount) + "," + itemPerPage);
		}
		arr = paramList.toArray();

		return getJDBC().query(sb.toString(), arr, new RowMapper<FavouriteDTO>() {
			@Override
			public FavouriteDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				FavouriteDTO favouriteDTO = new FavouriteDTO();
				favouriteDTO.setFavouriteTypeId(rs.getLong("video_id"));
				favouriteDTO.setIsbn(rs.getString("isbn"));
				favouriteDTO.setFavouriteTitle(rs.getString("title"));
				favouriteDTO.setVideoType(rs.getString("vtype"));
				return favouriteDTO;
			}
		});
	}

	@Override
	public List<FavouriteDTO> getVideoCount(long userId) {
		StringBuilder sb = new StringBuilder("SELECT distinct(b.isbn), v.video_id, b.isbn, v.title FROM video v  JOIN map_book_video mbv ON v.video_id = mbv.video_id ");
		sb.append("JOIN book b on mbv.book_id =b.book_id JOIN  user_favourite uf on v.video_id =uf.favourite_type_id ");
		sb.append("WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' and uf.user_id = ? ");

		return getJDBC().query(sb.toString(), new RowMapper<FavouriteDTO>() {
			@Override
			public FavouriteDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				FavouriteDTO favouriteDTO = new FavouriteDTO();
				favouriteDTO.setFavouriteTypeId(rs.getLong("video_id"));
				favouriteDTO.setIsbn(rs.getString("isbn"));
				favouriteDTO.setFavouriteTitle(rs.getString("title"));
				return favouriteDTO;
			}
		}, userId);
	}

	@Override
	public void deleteFavouriteBook(Long bkId, Long userId) {
		String deleteSQL = "DELETE FROM user_favourite WHERE favourite_type_id = ? AND user_id = ? AND favourite_type = '" + Constants.INFO_TYPE_BOOK + "' ";
		getJDBC().update(deleteSQL, bkId, userId);
	}

	@Override
	public void deleteFavouriteJournal(Long jrnId, Long userId) {
		String deleteSQL = "DELETE FROM user_favourite WHERE favourite_type_id = ? AND user_id = ? AND favourite_type = '" + Constants.INFO_TYPE_JOURNAL + "' ";
		getJDBC().update(deleteSQL, jrnId, userId);
	}

	@Override
	public void deleteFavouriteVideoAtlas(Long vdoAtlsId, Long userId) {
		String deleteSQL = "DELETE FROM user_favourite WHERE favourite_type_id = ? AND user_id = ? AND favourite_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ";
		getJDBC().update(deleteSQL, vdoAtlsId, userId);
	}

	@Override
	public void deleteFavouriteVideo(Long vdoId, Long userId) {
		String deleteSQL = "DELETE FROM user_favourite WHERE favourite_type_id = ? AND user_id = ? AND favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' ";
		getJDBC().update(deleteSQL, vdoId, userId);
	}

	@Override
	public void deleteFavouriteCase(Long bookCaseId, Long userId) {
		String deleteSQL = "DELETE FROM user_favourite WHERE favourite_type_id = ? AND user_id = ? AND favourite_type = '" + Constants.INFO_TYPE_CASE + "' ";
		getJDBC().update(deleteSQL, bookCaseId, userId);
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteCase(long userId, int caseStartCount, int itemPerPage, SessionTrackingObject sto) {
		StringBuilder sb = new StringBuilder("SELECT distinct(bc.book_case_id), bc.title,b.isbn, uf.favourite_id,b.book_id FROM user_favourite uf ");
		sb.append(" JOIN book_case bc ON (bc.book_case_id = uf.favourite_type_id AND uf.favourite_type ='" + Constants.INFO_TYPE_CASE + "') ");
		sb.append(" JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id  ");
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))
		{
		sb.append(" INNER JOIN map_institution_purchase mip ON (mbc.book_id=mip.artifact_id ) ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id  ");
		sb.append(" WHERE uf.user_id = ? AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" AND mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		sb.append(" AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ORDER BY uf.favourite_id DESC ");
		}
		else {
		sb.append(" JOIN book b ON b.book_id = mbc.book_id  ");
		sb.append(" WHERE uf.user_id = ? ORDER BY uf.favourite_id DESC ");
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (caseStartCount) + "," + itemPerPage);
		}
		return getJDBC().query(sb.toString(), new RowMapper<FavouriteDTO>() {
			@Override
			public FavouriteDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				FavouriteDTO favouriteDTO = new FavouriteDTO();
				favouriteDTO.setFavouriteTypeId(rs.getLong("book_case_id"));
				favouriteDTO.setIsbn(rs.getString("isbn"));
				favouriteDTO.setFavouriteTitle(rs.getString("title"));
				favouriteDTO.setBookId(rs.getLong("book_id"));
				return favouriteDTO;
			}
		}, userId);
	}

	@Override
	public int addToFavourite(FavouriteDTO favouriteDTO) {
		StringBuilder sb = new StringBuilder("INSERT INTO user_favourite (user_id, publisher_id, favourite_type, favourite_type_id, created_by, updated_by) VALUES (?,?,?,?,?,?)");
		return getJDBC().update(sb.toString(), new Object[] { favouriteDTO.getUserId(), favouriteDTO.getPublisherId(), favouriteDTO.getFavouriteType(), favouriteDTO.getFavouriteTypeId(), favouriteDTO.getUserId(), favouriteDTO.getUserId() });
	}

	@Override
	public List<Long> fetchFavouriteListByUserId(Long userId, String favType) {
		StringBuilder sb = new StringBuilder("SELECT favourite_type_id FROM user_favourite WHERE favourite_type = ? AND user_id = ?");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), favType, userId);
	}

	public int favouriteAvailableCount(FavouriteDTO favouriteDTO) {
		String countQuery = (" SELECT count(1) FROM user_favourite WHERE favourite_type_id=? AND user_id= ? AND favourite_type=? ");
		List<Integer> count = getJDBC().query(countQuery.toString(), new SingleColumnRowMapper<Integer>(Integer.class), favouriteDTO.getFavouriteTypeId(), favouriteDTO.getUserId(), favouriteDTO.getFavouriteType());
		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}
	@Override
	public int  fetchUserFavouriteVideoCount(long userId, String reviewType,SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();

		StringBuilder sb = new StringBuilder("SELECT COUNT( DISTINCT video_id) FROM ( (SELECT distinct(v.video_id)  FROM video v  JOIN map_book_video mbv ON v.video_id = mbv.video_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
		sb.append(" JOIN book b on mbv.book_id =b.book_id JOIN map_institution_purchase mip ON ( b.book_id=mip.artifact_id AND artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" AND b.book_id = mbv.book_id AND v.video_id = mbv.video_id JOIN  user_favourite uf on v.video_id =uf.favourite_type_id ");
		sb.append(" WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
		sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" AND uf.user_id = ? ) ");
		}
		else {
		sb.append(" JOIN book b on mbv.book_id =b.book_id JOIN  user_favourite uf on v.video_id =uf.favourite_type_id ");
		sb.append(" WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND b.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' and uf.user_id = ? )");
		}
		sb.append(" UNION ALL");
		sb.append("(SELECT distinct(v.video_id) FROM video v ");
		sb.append(" JOIN map_video_journal mvj ON v.video_id = mvj.video_id JOIN journal j on mvj.journal_id =j.journal_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) JOIN subscription s ON (moj.subscription_id = s.subscription_id )  JOIN map_institute_subscription mus  ON (s.subscription_id= mus.subscription_id) JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN  user_favourite uf on v.video_id =uf.favourite_type_id WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND j.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND  mus.site_id ="+ sto.getInstitutes().get(0).getInstituteId() +" AND uf.user_id = ? ) ");
		}
		else {
		sb.append(" JOIN  user_favourite uf on v.video_id =uf.favourite_type_id WHERE  uf.favourite_type = '" + Constants.INFO_TYPE_VIDEO + "' AND v.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' AND j.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' and uf.user_id = ? ) ");
		}
		//paramList.add(userId);
		sb.append("   ) AS video_id ");

		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), userId,userId);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}
	//	public int getCasefavCount(long userId) {
	//		String countQuery = ("SELECT count(1) FROM user_favourite WHERE favourite_type = '" + Constants.INFO_TYPE_CASE + "' AND user_id =? ");
	//		List<Integer> count = getJDBC().query(countQuery.toString(), new SingleColumnRowMapper<Integer>(Integer.class), userId);
	//		if (count != null && !count.isEmpty()) {
	//			return count.get(0);
	//		}
	//		return 0;
	//	}
}
