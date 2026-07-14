package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.model.AuthorDetails;
import com.mps.common.Constants;
import com.mps.common.dao.IAuthorDao;
import com.mps.common.dao.mapper.ContributorMapper;
import com.mps.common.model.Author;
import com.mps.common.model.Contributor;

@Repository("iAuthorDao")
public class AuthorDaoImpl extends GenericDaoImpl<Author, Long> implements IAuthorDao, RowMapper<Author> {
	public AuthorDaoImpl() {
		super(Author.class);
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
	public Author mapRow(ResultSet rs, int arg1) throws SQLException {
		Author author = new Author();
		author.setFname(rs.getString("first_name"));
		author.setMname(rs.getString("middle_name"));
		author.setLname(rs.getString("last_name"));
		return author;
	}

	@Override
	public List<Author> getAuthors(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT au.first_name, au.middle_name, au.last_name FROM author au, map_article_author mba ");
		sb.append("WHERE au.author_id = mba.author_id AND mba.article_id = ?  ORDER BY mba.seq_no");
		return getJDBC().query(sb.toString(), new Object[] { articleId }, this);
	}

	@Override
	public List<Author> getChapterAuthors(Long chapterId) {
		StringBuilder sb = new StringBuilder("SELECT au.first_name, au.middle_name, au.last_name FROM author au, map_chapter_author mca ");
		sb.append("WHERE au.author_id = mca.author_id AND mca.chapter_id = ?");
		return getJDBC().query(sb.toString(), new Object[] { chapterId }, this);
	}

	@Override
	public List<Contributor> getBookAuthors(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT au.first_name, au.middle_name, au.last_name FROM author au, map_book_author mba");
		sb.append(" WHERE au.author_id = mba.author_id AND mba.book_id = ?");
		return getJDBC().query(sb.toString(), new ContributorMapper(), bookId);
	}

	@Override
	public List<Contributor> getBookEditors(Long bookId) {
		StringBuilder sb = new StringBuilder("SELECT ed.first_name, ed.middle_name, ed.last_name FROM editor ed, map_book_editor mbe");
		sb.append(" WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = ?");
		return getJDBC().query(sb.toString(), new ContributorMapper(), bookId);
	}

	@Override
	public String getVideoAuthors(Long videoId) {
		StringBuilder sb = new StringBuilder("SELECT GROUP_CONCAT(' ',t.author_names SEPARATOR ',') AS author_names  FROM  ( SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author_names FROM author au, map_video_author mva ");
		sb.append("WHERE au.author_id = mva.author_id AND mva.video_id = ? group by  mva.seq_no ) as t ");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<>(String.class), videoId);
	}

	@Override
	public int getJournalAuthorCount(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(maa.author_id) AS author_count FROM map_article_author maa JOIN (article a, ref_article_status ras) ");
		sb.append("ON (maa.article_id = a.article_id AND a.article_status_id = ras.article_status_id AND ras.article_status_name = '" + Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("WHERE a.journal_id = ?");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<>(Integer.class), journalId);
	}
	
//	@Override//Scholarstor-1446
//	public List<AuthorDetails> getAuthorDetailsById(Long issueId) {
//		StringBuilder sb=new StringBuilder("SELECT art.article_id, art.title, setting_value, "); 
//		sb.append("CONCAT(COALESCE(au.first_name,''),' ',COALESCE( au.middle_name,''), ' ',COALESCE( au.last_name,'')) author, ");
//		sb.append("email, phonenumber FROM article art ");
//		sb.append("LEFT JOIN map_article_author maa ON maa.article_id= art.article_id ");
//		sb.append("LEFT JOIN author au ON au.author_id =  maa.author_id ");
//		sb.append("LEFT JOIN ( SELECT author_id, GROUP_CONCAT(TRIM(aus.setting_value) SEPARATOR ', ') AS setting_value  ");
//		sb.append("FROM author_settings aus GROUP BY author_id)auss ON auss.author_id = au.author_id ");
//		sb.append("WHERE issue_id = ?");
//		return  getJDBC().query(sb.toString(), new RowMapper<AuthorDetails>() {
//			@Override
//			public AuthorDetails mapRow(ResultSet rs, int rownumber) throws SQLException {
//				AuthorDetails authorDetails = new AuthorDetails();
//				authorDetails.setTitle(rs.getString("title"));
//				authorDetails.setEmail(rs.getString("email"));
//				authorDetails.setPhonenumber(rs.getString("phonenumber"));
//				authorDetails.setSettingvalue(rs.getString("setting_value"));
//				authorDetails.setAuthor(rs.getString("author"));
//				return authorDetails;
//			}
//		},issueId);
//		
//		
//	}
	
	@Override
	public List<AuthorDetails> getAuthorDetailsById(Long issueId) {
	    StringBuilder sb = new StringBuilder("SELECT art.article_id, art.title, ");
	    
	    // OPTION 1: Use simple LEFT JOIN instead of subquery (RECOMMENDED)
	    sb.append("GROUP_CONCAT(DISTINCT TRIM(aus.setting_value) SEPARATOR ', ') AS setting_value, ");
	    
	    sb.append("CONCAT(COALESCE(au.first_name,''),' ',COALESCE(au.middle_name,''), ' ',COALESCE(au.last_name,'')) author, ");
	    sb.append("au.email, au.phonenumber FROM article art ");
	    sb.append("LEFT JOIN map_article_author maa ON maa.article_id = art.article_id ");
	    sb.append("LEFT JOIN author au ON au.author_id = maa.author_id ");
	    sb.append("LEFT JOIN author_settings aus ON aus.author_id = au.author_id ");
	    sb.append("WHERE art.issue_id = ? ");  // Specify table alias
	    sb.append("GROUP BY art.article_id, art.title, au.first_name, au.middle_name, au.last_name, au.email, au.phonenumber ");
	    sb.append("ORDER BY art.article_id");  // Optional: add ordering
	    
	    return getJDBC().query(sb.toString(), new RowMapper<AuthorDetails>() {
	        @Override
	        public AuthorDetails mapRow(ResultSet rs, int rownumber) throws SQLException {
	            AuthorDetails authorDetails = new AuthorDetails();
	            authorDetails.setTitle(rs.getString("title"));
	            authorDetails.setEmail(rs.getString("email"));
	            authorDetails.setPhonenumber(rs.getString("phonenumber"));
	            authorDetails.setSettingvalue(rs.getString("setting_value"));
	            authorDetails.setAuthor(rs.getString("author"));
	            return authorDetails;
	        }
	    }, issueId);
	}

}
