package com.mps.video.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.mps.book.model.Book;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.DownloadRules;
import com.mps.common.model.SessionTrackingObject;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.video.dao.VideoDAO;
import com.mps.video.mapper.VideoDetailsMapper;
import com.mps.video.model.Video;

@Repository("videoDAO")
public class VideoDAOImpl extends GenericDaoImpl<Video, Long> implements VideoDAO, RowMapper<Video> {

	public VideoDAOImpl() {
		super(Video.class);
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
	public Video mapRow(ResultSet rs, int arg1) throws SQLException {
		Video video = new Video();
		video.setVideoId(rs.getLong("video_id"));
		video.setTitle(rs.getString("title"));
		video.setFileName(rs.getString("file_name"));
		video.setFileSize(rs.getLong("file_size"));
		video.setThumbnailName(rs.getString("thumbnail_name"));
		video.setIsbn(rs.getString("isbn"));
		video.setBookTitle(rs.getString("book_title"));
		if (StringUtils.isNotBlank(rs.getString("authors"))) {
			video.setBookContributors(rs.getString("authors"));
		} else {
			video.setBookContributors(rs.getString("editors"));
		}
		video.setDoi(rs.getString("doi"));
		video.setJournalTitle(rs.getString("journal_title"));
		video.setJournalCode(rs.getString("journal_code"));
		video.setContentType(rs.getString("content_type"));
		video.setMainTitleUrl(rs.getString("url"));

		return video;
	}

	@Override
	public long getVideoCount() {
		//StringBuilder sb = new StringBuilder("SELECT COUNT(video_id) AS no_of_videos FROM video WHERE display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND file_size !=0 ");
		StringBuilder sb = new StringBuilder(" SELECT count(*) FROM ( select DISTINCT v.video_id as video_id FROM video v, map_book_video mbv,  publisher p ,book b ");
				sb.append(" WHERE v.video_id = mbv.video_id AND mbv.book_id = b.book_id ");
				sb.append(" AND b.publisher_id = p.publisher_id AND p.publisher_code = '"+Constants.JAYPEE+"' ");
				sb.append(" AND v.display_status = '"+ Constants.DISPLAY_STATUS_ACTIVE +"' AND b.publish_status = '"+Constants.ARTIFACT_STATUS_LIVE+"'  AND v.file_size > 0 ");
				sb.append(" UNION ALL ");
				sb.append("  SELECT DISTINCT v.video_id as video_id FROM video v, map_video_journal mvj,  publisher p,journal j ");
				sb.append("  WHERE v.video_id = mvj.video_id  AND  mvj.journal_id =j.journal_id   AND j.publisher_id = p.publisher_id ");
				sb.append("  AND p.publisher_code = '"+Constants.JAYPEE+"'  AND v.display_status =  '"+Constants.DISPLAY_STATUS_ACTIVE+"' AND j.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"'  AND v.file_size > 0 ) as video ");
		
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class));
	}

	@Override
	public List<Video> getVideosByCount(String publisherCode, int count, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {
			sb.append("SELECT v.video_id, v.title,b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, b.isbn, b.book_title,'' as doi, '' as journal_title,'' as journal_code, b.publish_status, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv, book b, publisher p, map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ");
			sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size >  0 ");

			if (count != 0) {
				sb.append(" LIMIT " + count);
			}
			paramList.add(publisherCode);
		}else if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append("SELECT v.video_id, v.title,b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, b.isbn, b.book_title,'' as doi, '' as journal_title,'' as journal_code, b.publish_status, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv, book b, publisher p, map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ");
			sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			paramList.add(publisherCode);
			sb.append(" UNION ALL ");
			sb.append(" SELECT v.video_id, v.title,'' as content_type ,jr.journal_url as url, v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, '' as isbn , '' as book_title,jr.doi , jr.journal_title , jr.journal_code, '' as publish_status, ");
			sb.append(" '' as author, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_journal_editor mje,  editor ed WHERE ed.editor_id = mje.editor_id AND mje.journal_id = jr.journal_id) AS editors  ");
			sb.append(" FROM video v, publisher p, map_video_journal mvj, journal jr ");
			sb.append("  JOIN map_offer_journal moj ON (jr.journal_id = moj.journal_id) "); 
			sb.append("  LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) "); 
			sb.append("  JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(" JOIN  journal_settings bs ON (jr.journal_id = bs.journal_id AND bs.setting_name = '"+Constants.SETTING_NAME_OVERVIEW+"' ) ");
			sb.append(" JOIN ref_access_type rat ON jr.access_type_id = rat.access_type_id  "); 
			sb.append("  WHERE v.video_id = mvj.video_id  AND  mvj.journal_id =jr.journal_id   ");
			sb.append("  AND jr.publisher_id = p.publisher_id  AND  ");
			sb.append("  v.video_id = mvj.video_id  AND p.publisher_code = ?  AND mvj.journal_id = jr.journal_id  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append("  AND jr.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"'  AND v.file_size > 0   AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE ");
			sb.append("  WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END "); 
			sb.append("  AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");
			paramList.add(publisherCode);
			if (count != 0) {
				sb.append(" LIMIT " + count);
			}
		} else {
			sb.append("SELECT v.video_id, v.title,b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, b.isbn, b.book_title,'' as doi, '' as journal_title,'' as journal_code, b.publish_status, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv, book b, publisher p");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ");
			sb.append(" UNION ");
			sb.append(" SELECT v.video_id, v.title,'' as content_type ,jr.journal_url as url, v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, '' as isbn , '' as book_title,jr.doi , jr.journal_title , jr.journal_code, '' as publish_status, ");
			sb.append(" '' as author, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_journal_editor mje,  editor ed WHERE ed.editor_id = mje.editor_id AND mje.journal_id = jr.journal_id) AS editors  ");
			sb.append(" FROM video v, publisher p, map_video_journal mvj, journal jr  WHERE jr.publisher_id = p.publisher_id  AND ");
			sb.append("  v.video_id = mvj.video_id  AND p.publisher_code = ?  AND mvj.journal_id = jr.journal_id  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size >  0 ");

			if (count != 0) {
				sb.append(" LIMIT " + count);
			}
			paramList.add(publisherCode);
			paramList.add(publisherCode);
		}

		return getJDBC().query(sb.toString(), paramList.toArray(), new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int rownumber) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setTitle(rs.getString("title"));
				video.setFileName(rs.getString("file_name"));
				video.setFileSize(rs.getLong("file_size"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setIsbn(rs.getString("isbn"));
				video.setBookTitle(rs.getString("book_title"));
				video.setDoi(rs.getString("doi"));
				video.setJournalTitle(rs.getString("journal_title"));
				video.setJournalCode(rs.getString("journal_code"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					video.setBookContributors(rs.getString("authors"));
				} else {
					video.setBookContributors(rs.getString("editors"));
				}
				video.setContentType(rs.getString("content_type"));
				video.setMainTitleUrl(rs.getString("url"));
				return video;
			}
		});

	}

	@Override
	public List<Video> getVideoList(String publisherCode, int startCount, int itemPerPage, String category, String contentType, String searchKey, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		boolean status=true;
		sb.append(" SELECT * FROM ( ");
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(", map_institution_purchase mip ");
			}
			sb.append(" WHERE v.video_id = mbv.video_id");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			}
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");	
				sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");	
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");	
				sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'Overview' ) ");	
				sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");	
			}
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size > 0 ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append("  AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");	
				sb.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");	
			}
			paramList.add(publisherCode);
		}else if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(", map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
		} else if (!"all".equals(contentType) && (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString())))) {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(", map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
		} else {
			status=false;
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,'' as doi, '' as journal_title, '' as journal_code,b.publish_status,  ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(", map_institution_purchase mip ");
			}
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			if (customerType != null && ( customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			}
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}

			sb.append(" UNION ");

			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			if(customerType!= null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");	
				sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");	
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");	
				sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'Overview' ) ");	
				sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");	
			}
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size > 0 ");
			
			if(customerType!= null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append("  AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");	
				sb.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");	
			}
			paramList.add(publisherCode);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}

		}
		if(status) {
		if (!contentType.equals(Constants.INFO_TYPE_JOURNAL) && (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS) ||
				(customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||
						customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))))) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}

		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}
		}
		}
		sb.append(" ) as video  ");
		if (StringUtils.isNotBlank(searchKey)) {
			sb.append(" where  title like '%" + searchKey + "%'  ");

		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}
		parameter = paramList.toArray();
		return getJDBC().query(sb.toString(), this, parameter);
	}

	@Override
	public int getVideoCount(String publisherCode, String contentType, String category, String searchKey) {
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT count(1) AS count FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  v.file_size > 0  ");
			paramList.add(publisherCode);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append(" SELECT count(1) AS count FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  v.file_size > 0 ");
			paramList.add(publisherCode);
		} else {
			sb.append(" SELECT count(1) AS count FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  v.file_size > 0  ");
			paramList.add(publisherCode);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}
			sb.append(" UNION ");

			sb.append(" SELECT count(1) AS count FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  v.file_size > 0 ");
			paramList.add(publisherCode);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}
		}

		//Object[] parameter = new Object[] { publisherCode, category, publisherCode, category };

		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}

		}
		if (StringUtils.isNotBlank(searchKey)) {
			sb.append(" AND v.title like '%" + searchKey + "%'  ");

		}
		parameter = paramList.toArray();
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), parameter);

		if (count != null && !count.isEmpty()) {
			int totalCount = 0;
			for (Integer allCount : count) {
				totalCount = totalCount + allCount;
			}
			return totalCount;
		}
		return 0;
	}

	@Override
	public List<Video> getVideosByBookId(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, b.publish_status ,rat.access_type, v.author_name,");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=b.publisher_id) as publisher_code ");
		sb.append(" FROM video v, ref_access_type rat, map_book_video mbv, book b");
		sb.append(" WHERE mbv.video_id = v.video_id ");
		sb.append(" AND b.access_type_id = rat.access_type_id");
		sb.append(" AND mbv.book_id = b.book_id ");
		sb.append(" AND mbv.book_id = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ");
		return getJDBC().query(sb.toString(), new VideoDetailsMapper(), bookId);
	}

	@Override
	public Video getVideoDetails(String isbn, Long videoId) {
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, rat.access_type, v.author_name,");
		sb.append(" ( SELECT GROUP_CONCAT( ' ', t.author SEPARATOR ',') as authors  FROM   ( Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = (select b.book_id from book b where b.isbn= ? )  group by mba.seq_no  ) as t ) AS authors, ");
		sb.append(" (SELECT GROUP_CONCAT( ' ', t.editors SEPARATOR ',') as editors  FROM  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id =  (select b.book_id from book b where b.isbn= ? )  group by mbe.seq_no ) as t )AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=b.publisher_id) as publisher_code,v.downloadable ");
		sb.append(" FROM video v, ref_access_type rat, map_book_video mbv, book b ");
		sb.append(" WHERE v.video_id = mbv.video_id");
		sb.append(" AND b.access_type_id = rat.access_type_id");
		sb.append(" AND mbv.book_id = b.book_id");
		sb.append(" AND b.isbn=? AND v.video_id=? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<Video> videos = getJDBC().query(sb.toString(),new Object[] {isbn,isbn,isbn, videoId}, new VideoDetailsMapper() {
		@Override
		public Video mapRow(ResultSet rs, int arg1) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setTitle(rs.getString("title"));
				video.setFileName(rs.getString("file_name"));
				video.setFileSize(rs.getLong("file_size"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setIsbn(rs.getString("isbn"));
				video.setBookTitle(rs.getString("book_title"));
				video.setAccessType(rs.getString("access_type"));
				video.setAuthors(rs.getString("author_name"));
				video.setDescription(rs.getString("description"));
				video.setContentType(rs.getString("content_type"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					video.setBookContributors(rs.getString("authors"));
				} else {
					video.setBookContributors(rs.getString("editors"));
				}
				video.setPublisherCode(rs.getString("publisher_code"));
				video.setDownloadable(rs.getString("downloadable"));
				return video;
				}

		});
		if (CollectionUtils.isNotEmpty(videos)) {
			return videos.get(0);
		}

		return null;
	}

	@Override
	public List<Video> getRelatedVideos(String isbn, Long videoId, int count) {
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, '' as doi, '' as journal_title, '' as journal_code, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM video v, map_book_video mbv, book b ");
		sb.append(" WHERE v.video_id = mbv.video_id");
		sb.append(" AND mbv.book_id = b.book_id");
		sb.append(" AND b.display_status = '1' ");
		sb.append(" AND b.isbn = ? ");
		sb.append(" AND v.video_id != ? ");
		sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0");

		if (count != 0) {
			sb.append(" LIMIT " + count);
		}

		return getJDBC().query(sb.toString(), this, isbn, videoId);
	}

	@Override
	public List<Video> getVideoDetailsById(String videoId) {

		String[] videosId = videoId.split(",");
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, rat.access_type, v.author_name, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=b.publisher_id) as publisher_code ");
		sb.append(" FROM video v, ref_access_type rat, map_book_video mbv, book b ");
		sb.append(" WHERE v.video_id = mbv.video_id");
		sb.append(" AND b.access_type_id = rat.access_type_id");
		sb.append(" AND mbv.book_id = b.book_id");
		sb.append("  AND v.video_id in (:videoId) AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
//SCHOLARSTOR-1115 start
		sb.append(" UNION ALL ");
		sb.append(" SELECT v.video_id, v.title, 'Journal' as content_type, j.journal_url AS url, v.file_name, v.thumbnail_name, v.file_size, v.description, j.journal_code, j.journal_title, rat.access_type, v.author_name, '' AS authors, ");
		sb.append("(SELECT Group_concat(Trim(Concat_ws(' ',ed.first_name, Trim(Concat_ws(' ', ed.middle_name, ed.last_name)))) SEPARATOR ', ') AS editors FROM   map_journal_editor mje, editor ed WHERE  ed.editor_id = mje.editor_id AND mje.journal_id = j.journal_id) AS editors, "); 
		sb.append("(SELECT p.publisher_code FROM   publisher p WHERE  p.publisher_id = j.publisher_id) AS publisher_code ");
		sb.append("FROM video v, ref_access_type rat, map_video_journal mvj, journal j ");
		sb.append("WHERE  v.video_id = mvj.video_id ");
		sb.append("AND j.access_type_id = rat.access_type_id ");
		sb.append("AND mvj.journal_id = j.journal_id ");
		sb.append("AND v.video_id IN ( :videoId) AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
//SCHOLARSTOR-1115 end
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("videoId", Arrays.asList(videosId));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new VideoDetailsMapper());
	}

	@Override
	public List<Video> getRecentVideosByPubCode(String publisherCode, Integer count, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {
			sb.append("SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date as created_date,'' as url, b.isbn , b.book_title, '' as doi, '' as journal_title, '' as journal_code ,b.content_type ,'' as url,b.publish_status as publish_status,  ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv, book b, publisher p, map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status ='" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ");
			sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
			
			sb.append(" ORDER BY created_date DESC ");
			if (count != 0) {
				sb.append(" LIMIT " + count);
			}
			paramList.add(publisherCode);
		}else if (customerType != null && ( customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
			sb.append("SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date as created_date,'' as url, b.isbn , b.book_title, '' as doi, '' as journal_title, '' as journal_code ,b.content_type ,'' as url,b.publish_status as publish_status,  ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv, book b, publisher p, map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status ='" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ");
			sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
			sb.append(" UNION ");
			sb.append(" SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date as created_date,jr.journal_url as url, '' as isbn , '' as book_title,jr.doi , jr.journal_title , jr.journal_code,'' as content_type ,jr.journal_url as url, '' as publish_status, '' as authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_journal_editor mje, ");
			sb.append(" editor ed WHERE ed.editor_id = mje.editor_id AND mje.journal_id = jr.journal_id) AS editors ");
			sb.append(" FROM video v, publisher p, map_video_journal mvj, journal jr ");
			sb.append(" JOIN map_offer_journal moj ON (jr.journal_id = moj.journal_id) "); 
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) "); 
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(" JOIN  journal_settings bs ON (jr.journal_id = bs.journal_id AND bs.setting_name = '"+Constants.SETTING_NAME_OVERVIEW+"' )"); 
			sb.append("  JOIN ref_access_type rat ON jr.access_type_id = rat.access_type_id   ");
			sb.append("  WHERE v.video_id = mvj.video_id  AND  mvj.journal_id =jr.journal_id ");  
			sb.append(" AND jr.publisher_id = p.publisher_id ");
			sb.append(" AND v.video_id = mvj.video_id ");
			sb.append(" AND p.publisher_code = ? ");
			sb.append(" AND mvj.journal_id = jr.journal_id ");
			sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND jr.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
			sb.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");
			sb.append(" ORDER BY created_date DESC ");
			if (count != 0) {
				sb.append(" LIMIT " + count);
			}
			paramList.add(publisherCode);
			paramList.add(publisherCode);
		}else {
			sb.append("SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date as created_date,'' as url, b.isbn , b.book_title, '' as doi, '' as journal_title, '' as journal_code ,b.content_type ,'' as url,b.publish_status as publish_status,  ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv, book b, publisher p");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status ='" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ");
			sb.append(" union ");
			sb.append(" SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date as created_date,jr.journal_url as url, '' as isbn , '' as book_title,jr.doi , jr.journal_title , jr.journal_code,'' as content_type ,jr.journal_url as url, '' as publish_status, '' as authors, ");
			sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_journal_editor mje, ");
			sb.append(" editor ed WHERE ed.editor_id = mje.editor_id AND mje.journal_id = jr.journal_id) AS editors ");
			sb.append(" FROM video v, publisher p, map_video_journal mvj, journal jr ");
			sb.append(" WHERE jr.publisher_id = p.publisher_id ");
			sb.append(" AND v.video_id = mvj.video_id ");
			sb.append(" AND p.publisher_code = ? ");
			sb.append(" AND mvj.journal_id = jr.journal_id ");
			sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND jr.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");

			sb.append(" ORDER BY created_date DESC ");
			if (count != 0) {
				sb.append(" LIMIT " + count);
			}
			paramList.add(publisherCode);
			paramList.add(publisherCode);
		}

		//return getJDBC().query(sb.toString(), this, publisherCode);
		return getJDBC().query(sb.toString(), paramList.toArray(), new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int rownumber) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setTitle(rs.getString("title"));
				video.setFileName(rs.getString("file_name"));
				video.setFileSize(rs.getLong("file_size"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setIsbn(rs.getString("isbn"));
				video.setBookTitle(rs.getString("book_title"));
				video.setDoi(rs.getString("doi"));
				video.setJournalTitle(rs.getString("journal_title"));
				video.setJournalCode(rs.getString("journal_code"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					video.setBookContributors(rs.getString("authors"));
				} else {
					video.setBookContributors(rs.getString("editors"));
				}
				video.setContentType(rs.getString("content_type"));
				video.setMainTitleUrl(rs.getString("url"));
				return video;
			}
		});

	}

	@Override
	public List<Video> getRecentVideosByCategory(String publisherCode, Integer count, String contentType, String category, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		boolean status= true;
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT v.video_id, v.title,b.content_type, b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(", map_institution_purchase mip ");
			}
			sb.append(" WHERE v.video_id = mbv.video_id");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			}
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  v.file_size > 0  ");
			paramList.add(publisherCode);
			//paramList.add(category);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");	
				sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");	
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");	
				sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'Overview' ) ");	
				sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");	
			}
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size > 0 ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append("  AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");	
				sb.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");	
			}
			paramList.add(publisherCode);
			//paramList.add(category);
		} else if (!"all".equals(contentType) && ( customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString())))) {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(", map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			/*if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}*/
		} else {
			status=false;
			sb.append(" SELECT * FROM (  ");
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, b.isbn, b.book_title, '' as doi, '' as journal_title, '' as journal_code,b.publish_status, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(", map_institution_purchase mip ");
			}
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			if (customerType != null && ( customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			}
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  v.file_size > 0  ");
			paramList.add(publisherCode);
			//paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}
			sb.append(" UNION ");

			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			if(customerType!= null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");	
				sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");	
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");	
				sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'Overview' ) ");	
				sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");	
			}
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size > 0 ");
			if(customerType!= null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append("  AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");	
				sb.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");	
			}
			paramList.add(publisherCode);
			//paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND b.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}
			sb.append(" ) as video ");
		}

		//Object[] parameter = new Object[] { publisherCode, category, publisherCode, category };
		if(status) {
		if (!contentType.equals(Constants.INFO_TYPE_JOURNAL) &&  (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS) ||
				(customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||
						customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))))) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" ORDER BY v.created_date DESC ");
		} else {
			sb.append(" ORDER BY created_date DESC ");
		}
		}else {
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" ORDER BY created_date DESC ");
		} else {
			sb.append(" ORDER BY created_date DESC ");
		}
		}
		if (count != 0) {
			sb.append(" LIMIT " + count);
		}
		parameter = paramList.toArray();
		return getJDBC().query(sb.toString(), this, parameter);
	}

	@Override
	public List<Video> getVideosByBookAndVolumeId(Long bookId, Long volumeId) {
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, rat.access_type, v.author_name,b.publish_status, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=b.publisher_id) as publisher_code ");
		sb.append(" FROM video v, ref_access_type rat, map_book_video mbv, book b ");
		sb.append(" WHERE mbv.video_id = v.video_id ");
		sb.append(" AND b.access_type_id = rat.access_type_id ");
		sb.append(" AND mbv.book_id = b.book_id ");
		sb.append(" AND mbv.book_id = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status ='" + Constants.ARTIFACT_STATUS_LIVE + "'");
		sb.append(" AND v.video_id IN (select video_id from map_volume_video where volume_id = ? )  AND v.file_size > 0 ");
		return getJDBC().query(sb.toString(), new VideoDetailsMapper(), bookId, volumeId);
	}

	@Override
	public List<Video> getVideosByBookAndSectionId(Long bookId, Long sectionId) {
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, rat.access_type, v.author_name, b.publish_status, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=b.publisher_id) as publisher_code ");
		sb.append(" FROM video v, ref_access_type rat, map_book_video mbv, book b ");
		sb.append(" WHERE mbv.video_id = v.video_id ");
		sb.append(" AND b.access_type_id = rat.access_type_id ");
		sb.append(" AND mbv.book_id = b.book_id ");
		sb.append(" AND mbv.book_id = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status ='" + Constants.ARTIFACT_STATUS_LIVE + "' ");
		sb.append(" AND v.video_id IN (select video_id FROM map_section_video WHERE section_id = ? ) AND v.file_size > 0 ");
		return getJDBC().query(sb.toString(), new VideoDetailsMapper(), bookId, sectionId);
	}

	@Override
	public List<Book> getRelatedVideoAtlasBySpecialty(Long bookId, int limit) {
		StringBuilder sb = new StringBuilder("SELECT b.book_id, b.isbn, b.doi, b.book_logo, b.book_title, b.featured, b.book_type, b.edition, b.publishing_year, b.no_of_pages, b.content_type, bs.setting_value as overview, p.publisher_code, b.publish_status, ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') FROM map_book_author mba, author au WHERE mba.book_id = b.book_id AND mba.author_id = au.author_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM book b, book_settings bs, publisher p, map_book_taxonomy mbt");
		sb.append(" WHERE p.publisher_id = b.publisher_id ");
		sb.append(" AND (b.book_id = bs.book_id AND bs.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" AND b.book_id = mbt.book_id ");
		sb.append(" AND mbt.taxonomy_id in(Select mbt1.taxonomy_id FROM map_book_taxonomy mbt1 WHERE mbt1.book_id = ?) ");
		sb.append(" AND mbt.parent_taxonomy_id in(Select mbt1.parent_taxonomy_id FROM map_book_taxonomy mbt1 WHERE mbt1.book_id = ?) ");
		sb.append(" AND b.book_id != ? ");
		sb.append(" AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'  AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' AND b.publish_status='" + Constants.ARTIFACT_STATUS_LIVE + "' ");
		sb.append("ORDER BY b.created_date DESC ");

		if (limit > 0) {
			sb.append("LIMIT " + limit);
		}

		return getJDBC().query(sb.toString(), new Object[] { bookId, bookId, bookId }, new RowMapper<Book>() {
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
				book.setBookDescription(rs.getString("overview"));
				book.setPublisherCode(rs.getString("publisher_code"));

				if (rs.getMetaData().getColumnCount() > 15) {
					book.setBookSubjects(rs.getString("subjectIds"));
				}

				return book;
			}
		});
	}

	@Override
	public void videoReport(Long videoId, String videoReport) {
		StringBuilder sb = new StringBuilder("INSERT INTO video_report_track(video_id, description) VALUES (?,?)");
		getJDBC().update(sb.toString(), videoId, videoReport);

	}

	@Override
	public List<Video> getVideoList(String publisherCode) {
		StringBuilder sb = new StringBuilder(" SELECT v.video_id, v.title, v.description, b.isbn, b.book_title,b.publish_status, ");
		sb.append("  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author  FROM map_video_author mva, author au WHERE au.author_id = mva.author_id AND mva.video_id = v.video_id ) AS authors,");
		sb.append("  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ,");
		sb.append("  (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_book_taxonomy mbt ");
		sb.append("  WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subjectIds ,");
		sb.append("  (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS category FROM taxonomy tx, map_book_taxonomy mbt ");
		sb.append("  WHERE tx.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id) AS category  ");
		sb.append("  FROM video v, map_book_video mbv, book b, publisher p ");
		sb.append("  WHERE v.video_id = mbv.video_id ");
		sb.append("  AND mbv.book_id = b.book_id ");
		sb.append("  AND b.publisher_id = p.publisher_id ");
		sb.append("  AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status='" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0  ");
		sb.append("  ORDER BY v.created_date DESC ");

		List<Video> videoes = getJDBC().query(sb.toString(), new Object[] { publisherCode }, new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int rownumber) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setTitle(rs.getString("title"));
				video.setDescription(rs.getString("description"));
				video.setIsbn(rs.getString("isbn"));
				video.setBookTitle(rs.getString("book_title"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					video.setAuthors(rs.getString("authors"));
				} else {
					video.setAuthors(rs.getString("editors"));
				}
				video.setSubjects(rs.getString("subjectIds"));
				video.setCategory(rs.getString("category"));
				return video;
			}
		});

		if (CollectionUtils.isNotEmpty(videoes)) {
			return videoes;
		}

		return null;
	}

	@Override
	public List<Video> getCiplaRecentVideosByPubCode(String publisherCode, String category, Integer count) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT v.video_id, v.title, b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, b.isbn, b.book_title,'' as doi , '' as journal_title , '' as journal_code,b.content_type, b.publish_status, ");
		sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM video v, map_book_video mbv, publisher p, book b ");
		sb.append(" INNER JOIN speciality_content specon  ON specon.generic_id = b.book_id  INNER JOIN speciality spec  ON spec.speciality_id = specon.speciality_id ");
		sb.append(" WHERE v.video_id = mbv.video_id ");
		sb.append(" AND mbv.book_id = b.book_id ");
		sb.append(" AND b.publisher_id = p.publisher_id ");
		sb.append(" AND p.publisher_code = ?  AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status='" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0 ");
		sb.append(" GROUP BY video_id,v.title, v.file_name,b.content_type, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,authors,editors ");
		sb.append(" union ");
		sb.append(" SELECT v.video_id, v.title, '' as content_type ,jr.journal_url as url, v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, '' as isbn , '' as book_title,jr.doi , jr.journal_title , jr.journal_code,'' as content_type , '' as publish_status, '' as authors, ");
		sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_journal_editor mje, ");
		sb.append(" editor ed WHERE ed.editor_id = mje.editor_id AND mje.journal_id = jr.journal_id) AS editors ");
		sb.append(" FROM video v, publisher p, map_video_journal mvj, journal jr ");
		sb.append(" INNER JOIN speciality_content specon  ON (specon.generic_id = jr.journal_id AND specon.content_type='" + Constants.ALERT_TYPE_JOURNAL + "' )  INNER JOIN speciality spec  ON spec.speciality_id = specon.speciality_id ");
		sb.append(" WHERE jr.publisher_id = p.publisher_id ");
		sb.append(" AND v.video_id = mvj.video_id ");
		sb.append(" AND p.publisher_code = ? AND  spec.speciality_name= ?");
		sb.append(" AND mvj.journal_id = jr.journal_id ");
		sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'AND jr.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
		sb.append(" ORDER BY created_date DESC ");
		if (count != 0) {
			sb.append(" LIMIT " + count);
		}
		return getJDBC().query(sb.toString(), new Object[] { publisherCode, category, publisherCode, category }, new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int rownumber) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setTitle(rs.getString("title"));
				video.setFileName(rs.getString("file_name"));
				video.setFileSize(rs.getLong("file_size"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setIsbn(rs.getString("isbn"));
				video.setBookTitle(rs.getString("book_title"));
				video.setDoi(rs.getString("doi"));
				video.setJournalTitle(rs.getString("journal_title"));
				video.setJournalCode(rs.getString("journal_code"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					video.setBookContributors(rs.getString("authors"));
				} else {
					video.setBookContributors(rs.getString("editors"));
				}
				video.setContentType(rs.getString("content_type"));
				video.setMainTitleUrl(rs.getString("url"));
				return video;
			}
		});

	}

	@Override
	public List<Video> getCiplaVideosByCount(String publisherCode, String category, int count) {
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
		sb.append(" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM video v, map_book_video mbv,  publisher p,book b");
		sb.append(" INNER JOIN speciality_content specon  ON (specon.generic_id=b.book_id AND (specon.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type ='" + Constants.INFO_TYPE_VIDEOATLAS + "'))  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" WHERE v.video_id = mbv.video_id");
		sb.append(" AND mbv.book_id = b.book_id");
		sb.append(" AND b.publisher_id = p.publisher_id");
		sb.append(" AND p.publisher_code = ?  AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status='" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");

		sb.append(" UNION ");

		sb.append("  SELECT DISTINCT v.video_id as id ,v.title as title ,'' as content_type ,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
		sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
		sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
		sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
		sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
		sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
		sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
		sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
		sb.append(" WHERE v.video_id = mvj.video_id ");
		sb.append(" AND  mvj.journal_id =j.journal_id  ");
		sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
		sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND  spec.speciality_name= ?  AND v.file_size > 0 ");

		if (count != 0) {
			sb.append(" LIMIT " + count);
		}

		return getJDBC().query(sb.toString(), this, publisherCode, category, publisherCode, category);

	}

	@Override
	public List<Video> getCiplaVideoList(String publisherCode, int startCount, int itemPerPage, String category, String childCategory, String contentType, String searchKey) {
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		sb.append(" SELECT * FROM ( ");
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT v.video_id, v.title, b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id )  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND b.content_type=? AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(contentType);
			paramList.add(publisherCode);
			paramList.add(category);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  spec.speciality_name= ?  AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
		} else {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, '' as doi, '' as journal_title, '' as journal_code,b.publish_status, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id AND (specon.content_type='" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type='" + Constants.INFO_TYPE_VIDEOATLAS + "' ))  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
			sb.append(" UNION ");

			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  spec.speciality_name= ?  AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}

		//Object[] parameter = new Object[] { publisherCode, category, publisherCode, category };

		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}
		sb.append(" ) as video  ");
		if (StringUtils.isNotBlank(searchKey)) {
			sb.append(" where  title like '%" + searchKey + "%'  ");

		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}
		parameter = paramList.toArray();
		return getJDBC().query(sb.toString(), this, parameter);
	}

	@Override
	public int getCiplaVideoCount(String publisherCode, String contentType, String category, String childCategory, String searchKey) {
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT count(1) AS count FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id AND (specon.content_type='" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type='" + Constants.INFO_TYPE_VIDEOATLAS + "' ))  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			paramList.add(category);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append(" SELECT count(1) AS count FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "') ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  spec.speciality_name= ?  AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
		} else {
			sb.append(" SELECT count(1) AS count FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id AND (specon.content_type='" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type='" + Constants.INFO_TYPE_VIDEOATLAS + "' ))  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
			sb.append(" UNION ");

			sb.append(" SELECT count(1) AS count FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "') ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  spec.speciality_name= ?  AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND b.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}

		//Object[] parameter = new Object[] { publisherCode, category, publisherCode, category };

		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}
		if (StringUtils.isNotBlank(searchKey)) {
			sb.append(" AND v.title like '%" + searchKey + "%'  ");

		}
		parameter = paramList.toArray();
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), parameter);

		if (count != null && !count.isEmpty()) {
			int totalCount = 0;
			for (Integer allCount : count) {
				totalCount = totalCount + allCount;
			}
			return totalCount;
		}
		return 0;
	}

	@Override
	public List<Video> getCiplaVideoDetailsById(String videoId, String category) {

		String[] videosId = videoId.split(",");
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, b.publish_status,b.content_type, rat.access_type, v.author_name, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=b.publisher_id) as publisher_code ");
		sb.append(" FROM video v, ref_access_type rat, map_book_video mbv, book b INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" WHERE v.video_id = mbv.video_id");
		sb.append(" AND b.access_type_id = rat.access_type_id");
		sb.append(" AND mbv.book_id = b.book_id");
		sb.append("  AND v.video_id in (:videoId) and spec.speciality_name= :speciality AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status ='" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0  ");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("speciality", category);
		parameters.addValue("videoId", Arrays.asList(videosId));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new VideoDetailsMapper());
	}

	@Override
	public List<Video> getRecentCiplaVideosByCategory(String publisherCode, Integer count, String contentType, String category, String childCategory) {
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT v.video_id, v.title,b.content_type, b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id )  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append("  AND b.content_type=? AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(contentType);
			paramList.add(publisherCode);
			paramList.add(category);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, v.created_date, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  spec.speciality_name= ? AND j.pub_type='" + Constants.ALERT_TYPE_JOURNAL + "' AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
		} else {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id AND (specon.content_type='" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type='" + Constants.INFO_TYPE_VIDEOATLAS + "' ))  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
			sb.append(" UNION ");

			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description,v.created_date, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "') ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND j.pub_type='" + Constants.ALERT_TYPE_JOURNAL + "' AND  spec.speciality_name= ?  AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND b.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}

		//Object[] parameter = new Object[] { publisherCode, category, publisherCode, category };

		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}
		sb.append(" ORDER BY created_date DESC ");
		if (count != 0) {
			sb.append(" LIMIT " + count);
		}
		parameter = paramList.toArray();
		return getJDBC().query(sb.toString(), this, parameter);

	}

	@Override
	public List<Video> getCiplaRelatedVideos(String isbn, Long videoId, int count, String category) {
		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title,b.content_type ,'' as url, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		sb.append(" FROM video v, map_book_video mbv, map_book_taxonomy mbt, book b");
		sb.append(" INNER JOIN speciality_content specon  ON specon.generic_id=b.book_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" WHERE v.video_id = mbv.video_id");
		sb.append(" AND mbv.book_id = b.book_id");
		sb.append(" AND b.book_id = mbt.book_id ");
		sb.append(" AND mbt.taxonomy_id in(Select mbt1.taxonomy_id FROM map_book_taxonomy mbt1, book b1 WHERE b1.book_id = mbt1.book_id AND b1.isbn = ?) ");
		sb.append(" AND mbt.parent_taxonomy_id in(Select mbt1.parent_taxonomy_id FROM map_book_taxonomy mbt1, book b1 WHERE b1.book_id = mbt1.book_id AND b1.isbn = ?) ");
		sb.append(" AND v.video_id != ? ");
		sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status='" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");

		if (count != 0) {
			sb.append(" LIMIT " + count);
		}

		return getJDBC().query(sb.toString(), this, isbn, isbn, videoId, category);
	}

	@Override
	public List<Video> getVideoDetails(List<TopArtifactSearchResult> mostViewedVideos) {

		List<String> videoId = new ArrayList<String>();
		for (TopArtifactSearchResult result : mostViewedVideos) {
			videoId.add(result.getVideoId());
		}
		//changes for adding journal video by Binod - start

		StringBuilder sb = new StringBuilder("SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,'' as doi, '' as journal_title, '' as journal_code,b.content_type ,'' as url, b.publish_status, rat.access_type, v.author_name, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=b.publisher_id) as publisher_code ");
		sb.append(" FROM video v, ref_access_type rat, map_book_video mbv, book b ");
		sb.append(" WHERE v.video_id = mbv.video_id");
		sb.append(" AND b.access_type_id = rat.access_type_id");
		sb.append(" AND mbv.book_id = b.book_id");
		sb.append("  AND v.video_id in (:videoId) AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status='" + Constants.ARTIFACT_STATUS_LIVE + "' ");
		sb.append(" union ");
		sb.append(" SELECT v.video_id, v.title, v.file_name, v.thumbnail_name, v.file_size, v.description, '' as isbn , '' as book_title, jr.doi , jr.journal_title , jr.journal_code,'' as content_type ,jr.journal_url as url, '' as publish_status, rat.access_type, v.author_name, '' as authors, ");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_journal_editor mje, editor ed WHERE ed.editor_id = mje.editor_id AND mje.journal_id = jr.journal_id) AS editors, ");
		sb.append(" (select p.publisher_code from publisher p where p.publisher_id=jr.publisher_id) as publisher_code");
		sb.append(" FROM video v, ref_access_type rat, map_video_journal mvj, journal jr ");
		sb.append(" WHERE v.video_id = mvj.video_id AND jr.access_type_id = rat.access_type_id ");
		sb.append(" AND mvj.journal_id = jr.journal_id");
		sb.append(" AND publisher_code = '"+Constants.JAYPEE+"' AND v.video_id in (:videoId)");
		sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND jr.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("videoId", videoId);
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int arg1) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setTitle(rs.getString("title"));
				video.setFileName(rs.getString("file_name"));
				video.setFileSize(rs.getLong("file_size"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setIsbn(rs.getString("isbn"));
				video.setBookTitle(rs.getString("book_title"));
				video.setAccessType(rs.getString("access_type"));
				video.setAuthors(rs.getString("author_name"));
				video.setDescription(rs.getString("description"));
				if (StringUtils.isNotBlank(rs.getString("authors"))) {
					video.setBookContributors(rs.getString("authors"));
				} else {
					video.setBookContributors(rs.getString("editors"));
				}
				video.setPublisherCode(rs.getString("publisher_code"));
				video.setDoi(rs.getString("doi"));
				video.setJournalTitle(rs.getString("journal_title"));
				video.setJournalCode(rs.getString("journal_code"));
				video.setContentType(rs.getString("content_type"));
				video.setMainTitleUrl(rs.getString("url"));
				return video;
			}
		});
		//end
	}

	@Override
	public Video getRelatedJournalVideoDetails(String journalCode, Long videoId) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT( v.video_id) as video_id, v.thumbnail_name,v.file_name,v.description, v.title  , v.file_size ,jrn.journal_code,jrn.journal_title, rat.access_type,v.author_name,vol.volume_no, iss.number, 'Journal' as content_type,");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_video_author mba, author au WHERE au.author_id = mba.author_id AND mba.video_id = v.video_id) AS authors ,");
		
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_journal_editor_type mjet,map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = jrn.journal_id  ");
		sb.append(" AND mjet.journal_editor_type_id = mje.journal_editor_type_id  AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		sb.append(" FROM journal jrn ");
		sb.append(" INNER JOIN (article art, volume vol, issue iss, ref_article_status ras, ref_access_type rat, ref_article_type at ) ");
		sb.append(" ON (ras.article_status_id = art.article_status_id AND rat.access_type_id = art.access_type_id) ");
		sb.append("  AND art.journal_id = jrn.journal_id AND art.volume_id = vol.volume_id AND iss.issue_id = art.issue_id  AND art.article_type_id = at.article_type_id AND ras.article_status_name  ='"+Constants.ARTIFACT_STATUS_LIVE+"' LEFT JOIN map_video_journal mvj ");
		sb.append(" ON (mvj.journal_id = iss.journal_id AND mvj.issue_id = iss.issue_id) LEFT JOIN video v  ON (v.video_id= mvj.video_id)");
		sb.append(" WHERE v.file_size >0  AND v.video_id= ? AND jrn.journal_code= ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<Video> videos = getJDBC().query(sb.toString(), new Object[] { videoId, journalCode }, new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int arg1) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setDescription(rs.getString("description"));
				video.setFileName(rs.getString("file_name"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setTitle(rs.getString("title"));
				video.setFileSize(rs.getLong("file_size"));
				video.setIsbn(rs.getString("journal_code"));
				video.setBookTitle(rs.getString("journal_title"));
				video.setAuthors(rs.getString("author_name"));
				video.setAccessType(rs.getString("access_type"));
				video.setVolumeNumber(rs.getString("volume_no"));
				video.setIssueNumber(rs.getString("number"));
				if (rs.getString("content_type") != null
						&& rs.getString("content_type").equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
					video.setBookContributors(rs.getString("editors"));
				} else {
					if (StringUtils.isNotBlank(rs.getString("authors"))) {
						video.setBookContributors(rs.getString("authors"));
					} else {
						video.setBookContributors(rs.getString("editors"));
					}
				}
				return video;
			}
		});

		if (CollectionUtils.isNotEmpty(videos))

		{
			return videos.get(0);
		}
		return null;
	}

	@Override
	public List<Video> getMostViewedVideoDetails(String infoType, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto) {

		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}

		StringBuilder queryString = new StringBuilder();
		StringBuilder getVideoListQuery = new StringBuilder();
		StringBuilder journalQueryString = new StringBuilder();

		boolean isPharmaCustomer = customerType != null && (
				customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) ||
				customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) ||
				customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) ||
				customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||
				customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||
				customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||
				customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()));

		if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
			Iterator<String> stringIterator = prevTwelveMonths.iterator();
			while (stringIterator.hasNext()) {
				if (isPharmaCustomer) {
					// pharma path needs book_id for the institution purchase join
					queryString.append("select mbv.book_id, mbv.video_id from page_tracking_" + stringIterator.next() + " pt INNER JOIN map_book_video mbv ON mbv.video_id=pt.page_id where page_type='" + Constants.INFO_TYPE_VIDEO + "'");
				} else {
					// non-pharma: only video_id needed — smaller temp table
					queryString.append("select mbv.video_id from page_tracking_" + stringIterator.next() + " pt INNER JOIN map_book_video mbv ON mbv.video_id=pt.page_id where page_type='" + Constants.INFO_TYPE_VIDEO + "'");
				}
				if (stringIterator.hasNext()) {
					queryString.append(" union all ");
				}
			}
			Iterator<String> stringjournalIterator = prevTwelveMonths.iterator();
			while (stringjournalIterator.hasNext()) {
				if (isPharmaCustomer) {
					journalQueryString.append(" select mvj.journal_id as book_id, mvj.video_id from page_tracking_" + stringjournalIterator.next() + " pt  INNER JOIN map_video_journal mvj ON mvj.video_id=pt.page_id where page_type='" + Constants.INFO_TYPE_VIDEO + "'");
				} else {
					journalQueryString.append(" select mvj.video_id from page_tracking_" + stringjournalIterator.next() + " pt  INNER JOIN map_video_journal mvj ON mvj.video_id=pt.page_id where page_type='" + Constants.INFO_TYPE_VIDEO + "'");
				}
				if (stringjournalIterator.hasNext()) {
					journalQueryString.append(" union all ");
				}
			}
		}

		queryString.append(" UNION ALL ");
		queryString.append(journalQueryString);

		getVideoListQuery.append(" SELECT map.video_id, COUNT(*) AS count FROM (");
		getVideoListQuery.append(queryString);
		if (isPharmaCustomer) {
			getVideoListQuery.append(") as map inner join  map_institution_purchase mip on (map.book_id=mip.artifact_id and (mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' OR mip.artifact_type='" + Constants.INFO_TYPE_JOURNAL + "' )) AND mip.institute_id="
					+ sto.getInstitutes().get(0).getInstituteId() + " AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by video_id ");
		} else {
			getVideoListQuery.append(") as map group by video_id ");
		}

		List<Video> videoList = getJDBC().query(getVideoListQuery.toString(), new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int rownumber) throws SQLException {
				Video videoDetail = new Video();
				videoDetail.setVideoId(rs.getLong("video_id"));
				videoDetail.setCount(rs.getInt("count"));
				return videoDetail;
			}
		});

		if (videoList != null && !videoList.isEmpty()) {
			return videoList;
		}
		return null;
	}

	@Override
	public List<Video> getMostViewedCiplaVideoDetails(String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup) {

		StringBuilder queryString = new StringBuilder();
		StringBuilder videoQueryString = new StringBuilder();
		StringBuilder journalQueryString = new StringBuilder();

		if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
			Iterator<String> stringIterator = prevTwelveMonths.iterator();
			while (stringIterator.hasNext()) {
				queryString.append("select mbv.book_id, mbv.video_id, pt.user_id from page_tracking_" + stringIterator.next() + " pt INNER JOIN map_book_video mbv ON mbv.video_id=pt.page_id where page_type='" + Constants.INFO_TYPE_VIDEO + "'");
				if (stringIterator.hasNext()) {
					queryString.append(" union all ");
				}
			}
			Iterator<String> stringjournalIterator = prevTwelveMonths.iterator();
			while (stringjournalIterator.hasNext()) {
				journalQueryString.append(" select mvj.journal_id as book_id, mvj.video_id, pt.user_id from page_tracking_" + stringjournalIterator.next() + " pt  INNER JOIN map_video_journal mvj ON mvj.video_id=pt.page_id where page_type='" + Constants.INFO_TYPE_VIDEO + "'");
				if (stringjournalIterator.hasNext()) {
					journalQueryString.append(" union all ");
				}
			}
		}

		queryString.append(" UNION ALL ");
		queryString.append(journalQueryString);
		videoQueryString.append("SELECT map.video_id, COUNT(map.video_id) AS count FROM (");
		videoQueryString.append(queryString);
		videoQueryString.append(") AS map INNER JOIN (speciality_content sc,speciality sp) ON (sc.generic_id=map.book_id AND sp.speciality_id=sc.speciality_id ) WHERE sp.speciality_name='" + specialityGroup
				+ "' and map.user_id in (select user_id from map_user_speciality where speciality_id=sc.speciality_id) GROUP BY map.video_id");

		List<Video> videoList = getJDBC().query(videoQueryString.toString(), new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int rownumber) throws SQLException {
				Video videoDetail = new Video();
				videoDetail.setVideoId(rs.getLong("video_id"));
				videoDetail.setCount(rs.getInt("count"));
				return videoDetail;
			}
		});

		if (videoList != null && !videoList.isEmpty()) {
			return videoList;
		}
		return null;
	}

	@Override
	public DownloadRules getDownloadRulesList(String publisherCode, long userId, String contentType, String userType) {
		StringBuilder sb = new StringBuilder(" SELECT id,download_limit,download_interval,content_type from download_rules ");
		sb.append("  WHERE generic_id =? AND user_type=?  AND content_type=? ");

		List<DownloadRules> downloadRules = getJDBC().query(sb.toString(), new Object[] { userId, userType, contentType }, new RowMapper<DownloadRules>() {
			@Override
			public DownloadRules mapRow(ResultSet rs, int rownumber) throws SQLException {
				DownloadRules downloadRule = new DownloadRules();
				downloadRule.setGenericId(rs.getLong("id"));
				downloadRule.setDownloadLimit(rs.getInt("download_limit"));
				downloadRule.setDownloadInterval(rs.getString("download_interval"));
				downloadRule.setContentType(rs.getString("content_type"));
				//downloadRules.setCreatedDate(rs.getObject("", LocalDateTime.class));
				return downloadRule;
			}
		});

		if (CollectionUtils.isNotEmpty(downloadRules)) {
			return downloadRules.get(0);
		}

		return null;
	}

	@Override
	public int getDownloadCount(String videoId, long userId, String userType, String contentType, String tableName, String downloadInterval) {
		if (userType.equals(Constants.SUBSCRIPTION_TYPE_INSTITUTIONAL)) {
			userType = Constants.INSTITUTION_FOLDER;
		} else if (userType.equals(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL)) {
			userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
		} else {
			userType = Constants.ANONYMOUS;
		}
		StringBuilder sb = new StringBuilder("SELECT count(1) FROM " + tableName + " as dt");
		if (downloadInterval.equals(Constants.DAILY)) {
			sb.append(" WHERE DATE(created_date) = DATE(NOW()) ");
		} else if (downloadInterval.equals(Constants.WEEKLY)) {
			sb.append(" WHERE WEEKOFYEAR(created_date)=WEEKOFYEAR(NOW()) ");
		} else if (downloadInterval.equals(Constants.MONTHLY)) {
			sb.append(" WHERE YEAR(created_date) = YEAR(NOW()) AND MONTH(created_date)=MONTH(NOW()) ");
		} else {
			sb.append(" WHERE YEAR(created_date) = YEAR(NOW()) ");
		}
		sb.append(" AND dt.user_id =? AND user_type=?  ");
		sb.append(" AND download_type=? AND download_id =? ");

		Object[] parameter = new Object[] { userId, userType, contentType, videoId };
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), parameter);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;

	}

	@Override
	public List<Video> getVideoListCount(String publisherCode, String category, String contentType, String searchKey, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		boolean status=true;
		sb.append(" SELECT * FROM ( ");
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(", map_institution_purchase mip ");
			}
			sb.append(" WHERE v.video_id = mbv.video_id");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			}
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			if(customerType != null && ( customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");	
				sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");	
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");	
				sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'Overview' ) ");	
				sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");	
			}
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size > 0 ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append("  AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");	
				sb.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");	
			}
			paramList.add(publisherCode);
		} else if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(", map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
		}else if (!"all".equals(contentType) && (customerType != null && ( customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString())))) {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(", map_institution_purchase mip ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
		} else {
			status=false;
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, '' as doi, '' as journal_title, '' as journal_code, b.publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(", map_institution_purchase mip ");
			}
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" AND mbv.book_id = mip.artifact_id AND mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='1' ");
			}
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}

			sb.append(" UNION ");

			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			if(customerType!= null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");	
				sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");	
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");	
				sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'Overview' ) ");	
				sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");	
			}
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size > 0 ");
			if(customerType!= null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				sb.append("  AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");	
				sb.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");	
			}
			paramList.add(publisherCode);
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}

		}
		if(status) {
		if (!contentType.equals(Constants.INFO_TYPE_JOURNAL) && (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS) || (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||
				customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))))) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(category);
			}

		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(category)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(category);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(category)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(category);
			}
		 }
		}
		sb.append(" ) as video  ");
		if (StringUtils.isNotBlank(searchKey)) {
			sb.append(" where  title like '%" + searchKey + "%'  ");

		}

		parameter = paramList.toArray();
		return getJDBC().query(sb.toString(), this, parameter);
	}

	@Override
	public List<Video> getCiplaVideoListCount(String publisherCode, String category, String childCategory, String contentType, String searchKey) {
		StringBuilder sb = new StringBuilder();
		Object[] parameter = new Object[] {};
		ArrayList<Object> paramList = new ArrayList<Object>();
		sb.append(" SELECT * FROM ( ");
		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" SELECT v.video_id, v.title, b.content_type ,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title,b.publish_status, '' as doi, '' as journal_title, '' as journal_code, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id )  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND b.content_type=? AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(contentType);
			paramList.add(publisherCode);
			paramList.add(category);
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "') ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND  spec.speciality_name= ? AND j.pub_type='" + Constants.ALERT_TYPE_JOURNAL + "'  AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
		} else {
			sb.append(" SELECT v.video_id, v.title,b.content_type,'' as url,v.file_name, v.thumbnail_name, v.file_size, v.description, b.isbn, b.book_title, '' as doi, '' as journal_title, '' as journal_code, b.publish_status, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
			sb.append(" FROM video v, map_book_video mbv,  publisher p ,book b ");
			sb.append(" INNER JOIN speciality_content specon  ON ( specon.generic_id=b.book_id AND (specon.content_type='" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type='" + Constants.INFO_TYPE_VIDEOATLAS + "' ))  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			sb.append(" WHERE v.video_id = mbv.video_id");
			sb.append(" AND mbv.book_id = b.book_id");
			sb.append(" AND b.publisher_id = p.publisher_id");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND  spec.speciality_name= ?  AND v.file_size > 0  ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
			sb.append(" UNION ");

			sb.append("  SELECT DISTINCT v.video_id as video_id ,v.title as title ,'' as content_type,j.journal_url as url,v.file_name, v.thumbnail_name, v.file_size, v.description, ");
			sb.append("  '' as isbn, '' as book_title, j.doi , j.journal_title , j.journal_code,j.display_status as publish_status,");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society  ");
			sb.append(" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id ");
			sb.append(" AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");
			sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
			sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			sb.append(" WHERE mjet.journal_id = j.journal_id  AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" AND mje.editor_id = e.editor_id	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors  ");
			sb.append(" FROM video v, map_video_journal mvj,  publisher p,journal j ");
			sb.append(" JOIN speciality_content sc   ON (sc.generic_id=j.journal_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id)   ");
			sb.append(" WHERE v.video_id = mvj.video_id ");
			sb.append(" AND  mvj.journal_id =j.journal_id  ");
			sb.append(" AND j.publisher_id = p.publisher_id  AND p.publisher_code = ? ");
			sb.append(" AND v.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND j.pub_type='" + Constants.ALERT_TYPE_JOURNAL + "' AND  spec.speciality_name= ?  AND v.file_size > 0 ");
			paramList.add(publisherCode);
			paramList.add(category);
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ?");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);

			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}

		//Object[] parameter = new Object[] { publisherCode, category, publisherCode, category };

		if (contentType.equals(Constants.INFO_TYPE_BOOK) || contentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND b.content_type = ? ");
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND b.content_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND b.book_id IN (SELECT DISTINCT mbt.book_id FROM map_book_taxonomy mbt, taxonomy tx WHERE mbt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				paramList.add(childCategory);
			}
		} else if (contentType.equals(Constants.INFO_TYPE_JOURNAL)) {
			if (!"all".equals(contentType) && !"all".equals(childCategory)) {
				sb.append(" AND j.pub_type = ? ");
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(contentType);
				paramList.add(childCategory);
			} else if (!"all".equals(contentType)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(contentType);
			} else if (!"all".equals(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name =  ?) ");
				paramList.add(childCategory);
			}
		}
		sb.append(" ) as video  ");
		if (StringUtils.isNotBlank(searchKey)) {
			sb.append(" where  title like '%" + searchKey + "%'  ");

		}

		parameter = paramList.toArray();
		return getJDBC().query(sb.toString(), this, parameter);
	}

	@Override
	public Video getJournalVideoDetails(String jCode, Long videoId) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT( v.video_id) as video_id, v.thumbnail_name,v.file_name,v.description, v.title  , v.file_size , rat.access_type,v.author_name,vol.volume_no, iss.number,");
		sb.append(" 'Journal' as content_type, jrn.journal_url as url,jrn.journal_code as isbn, jrn.journal_title as book_title,v.downloadable,");
		sb.append(" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_video_author mba, author au WHERE au.author_id = mba.author_id AND mba.video_id = v.video_id) AS authors ,");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_journal_editor_type mjet,map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = jrn.journal_id  ");
		sb.append(" AND mjet.journal_editor_type_id = mje.journal_editor_type_id  AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		sb.append(" FROM journal jrn ");
		sb.append(" INNER JOIN (article art, volume vol, issue iss, ref_article_status ras, ref_access_type rat, ref_article_type at ) ");
		sb.append(" ON (ras.article_status_id = art.article_status_id AND rat.access_type_id = art.access_type_id) ");
		sb.append("  AND art.journal_id = jrn.journal_id AND art.volume_id = vol.volume_id AND iss.issue_id = art.issue_id  AND art.article_type_id = at.article_type_id AND ras.article_status_name  ='Live' LEFT JOIN map_video_journal mvj ");
		sb.append(" ON (mvj.journal_id = iss.journal_id AND mvj.issue_id = iss.issue_id) LEFT JOIN video v  ON (v.video_id= mvj.video_id)");
		sb.append(" WHERE v.file_size >0  AND v.video_id= ? AND jrn.journal_code= ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<Video> videos = getJDBC().query(sb.toString(), new Object[] { videoId, jCode }, new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int arg1) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setDescription(rs.getString("description"));
				video.setFileName(rs.getString("file_name"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setTitle(rs.getString("title"));
				video.setFileSize(rs.getLong("file_size"));
				//video.setIsbn(rs.getString("journal_code"));
				//video.setBookTitle(rs.getString("journal_title"));
				video.setAuthors(rs.getString("author_name"));
				video.setAccessType(rs.getString("access_type"));
				video.setVolumeNumber(rs.getString("volume_no"));
				video.setIssueNumber(rs.getString("number"));
				
				video.setBookTitle(rs.getString("book_title"));
				video.setContentType(rs.getString("content_type"));
				video.setIsbn(rs.getString("isbn"));
				video.setMainTitleUrl(rs.getString("url"));
				video.setDownloadable(rs.getString("downloadable"));
				if (rs.getString("content_type") != null
						&& rs.getString("content_type").equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
					video.setBookContributors(rs.getString("editors"));
				} else {
					if (StringUtils.isNotBlank(rs.getString("authors"))) {
						video.setBookContributors(rs.getString("authors"));
					} else {
						video.setBookContributors(rs.getString("editors"));
					}
				}
				return video;
			}
		});

		if (CollectionUtils.isNotEmpty(videos))

		{
			return videos.get(0);
		}

		return null;
	}
}
