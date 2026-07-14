package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.model.LabelValue;
import com.mps.journal.dao.IssueDao;
import com.mps.journal.dao.mapper.IssueVolumeMapper;
import com.mps.journal.model.Issue;

@Repository("issueDao")
public class IssueDaoImpl extends GenericDaoImpl<Issue, Long> implements IssueDao, RowMapper<Issue> {

	public IssueDaoImpl() {
		super(Issue.class);
	}

	@Override
	public String getTableName() {
		return "issue";
	}

	@Override
	public String getPrimaryKey() {
		return "issue_id";
	}

	@Override
	public String getFields() {
		return "";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public Issue mapRow(ResultSet rs, int rowNum) throws SQLException {
		Issue issue = new Issue();
		issue.setIssueId(rs.getLong("issue_id"));
		issue.setVolumeNumber(rs.getString("volume_no"));
		issue.setNumber(rs.getString("number"));
		issue.setTitle(rs.getString("issue_title"));
		issue.setMonth(rs.getString("month"));
		issue.setYear(rs.getString("year"));
		if (rs.getDate("publish_date") != null) {
			issue.setPublishDate(rs.getObject("publish_date", LocalDate.class));
		}
		return issue;
	}

	@Override
	public List<Issue> getIssueDetailByJournalVolume(Long jId, String volNumber, String issueNumber) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT iss.issue_id, vol.volume_no, vol.year, iss.issue_title, iss.number, iss.month, null AS publish_date FROM volume vol ");
		sb.append("LEFT JOIN issue iss ON iss.volume_id = vol.volume_id WHERE iss.number = ? AND iss.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("AND iss.journal_id = ? AND vol.volume_no = ?");
		return getJDBC().query(sb.toString(), new Object[] { issueNumber, jId, volNumber }, this);
	}

//	@Override
//	public List<Issue> getVolumeList(Long jid) {
//		StringBuilder sb = new StringBuilder("SELECT vol.volume_name, vol.volume_no, vol.year, vol.created_date FROM article art, volume vol, ref_article_status ras ");
//		sb.append("WHERE art.volume_id = vol.volume_id AND vol.journal_id = ? AND ras.article_status_id = art.article_status_id AND ");
//		sb.append("ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ") AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
//		sb.append("GROUP BY vol.volume_no, vol.year, vol.created_date, vol.volume_name ORDER BY vol.volume_no DESC");		
//		return getJDBC().query(sb.toString(), new IssueVolumeMapper(), jid);
//	}

	@Override
	public List<Issue> getVolumeList(Long jid) {
	    StringBuilder sb = new StringBuilder("SELECT vol.volume_name, vol.volume_no, vol.year, vol.created_date FROM article art, volume vol, ref_article_status ras ");
	    sb.append("WHERE art.volume_id = vol.volume_id AND vol.journal_id = ? AND ras.article_status_id = art.article_status_id AND ");
	    sb.append("ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ") AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
	    sb.append("GROUP BY vol.volume_id, vol.volume_name, vol.volume_no, vol.year, vol.created_date ORDER BY vol.volume_no DESC"); // ONLY CHANGE: Add volume_id to GROUP BY
	    return getJDBC().query(sb.toString(), new IssueVolumeMapper(), jid);
	}
	
	@Override
	public List<Issue> getArticleVolumeNoIssueNo(Long journalId, String doi) {
		StringBuilder sb = new StringBuilder("SELECT v.volume_no, v.year, i.number, i.month FROM article art INNER JOIN volume v ON art.volume_id = v.volume_id ");
		sb.append("LEFT JOIN issue i ON art.issue_id = i.issue_id WHERE art.journal_id = ? AND art.article_doi = ? AND art.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue iss = new Issue();
				iss.setVolumeNumber(rs.getString("volume_no"));
				iss.setNumber(rs.getString("number"));
				iss.setYear(rs.getString("year"));
				iss.setMonth(rs.getString("month"));
				return iss;
			}
		}, journalId, doi);
	}

	@Override
	public List<Issue> getArticleVolumeIssueByArticleId(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT i.issue_id, v.volume_no, v.year, i.issue_title, i.number, i.month, null AS publish_date FROM article art INNER JOIN volume v ON art.volume_id = v.volume_id ");
		sb.append("LEFT JOIN issue i ON art.issue_id = i.issue_id WHERE art.article_id = ? AND art.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new Object[] { articleId }, this);
	}

	@Override
	public List<Issue> getArchiveMapList(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT vol.volume_no, vol.year, iss.number, iss.issue_id, iss.month, iss.issue_title, COUNT(art.article_id), ");
		sb.append(
				"(CASE iss.month WHEN 'January' THEN 1 WHEN 'February' THEN 2 WHEN 'March' THEN 3 WHEN 'April' THEN 4 WHEN 'May' THEN 5 WHEN 'June' THEN 6 WHEN 'July' THEN 7 WHEN 'August' THEN 8 WHEN 'September' THEN 9 WHEN 'October' THEN 10 WHEN 'November' THEN 11 WHEN 'December' THEN 12 END) AS iss_month ");
		sb.append("FROM volume vol, issue iss, article art, ref_article_status ras ");
		sb.append("WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id AND art.journal_id = ? AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, iss_month DESC ");

		List<Issue> issueList = getJDBC().query(sb.toString(), new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue issue = new Issue();
				issue.setVolumeNumber(rs.getString("volume_no"));
				issue.setYear(rs.getString("year"));
				issue.setNumber(rs.getString("number"));
				issue.setIssueId(rs.getLong("issue_id"));
				/*if (rs.getDate("publish_date") != null) {
					issue.setPublishDate(rs.getObject("publish_date", LocalDate.class));
				}*/
				issue.setMonth(rs.getString("month"));
				issue.setTitle(rs.getString("issue_title"));
				return issue;
			}
		}, journalId);
		if (issueList != null && !issueList.isEmpty()) {
			return issueList;
		}
		return null;
	}

	@Override
	public List<LabelValue> fetchIssueList(Long journalId, String year) {
		StringBuilder sb = new StringBuilder("SELECT issue_id, number, issue_title FROM issue i, volume v WHERE i.volume_id = v.volume_id AND i.journal_id = ? AND v.year = ? AND  issue_title <>'' AND issue_title IS NOT NULL");
		//do not show without title(SCHOLARSTOR-1164)
		List<LabelValue> issueList = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue issue = new LabelValue();
				issue.setLabel(rs.getString("issue_id"));
				issue.setValue(rs.getString("issue_title"));
				return issue;
			}
		}, journalId, year);
		if (issueList != null && !issueList.isEmpty()) {
			return issueList;
		}
		return null;
	}

	@Override
	public List<LabelValue> fetchIssueListForHardCopy(Long journalId, String year) {
		StringBuilder sb = new StringBuilder("SELECT issue_id, number, issue_title FROM issue i, volume v WHERE i.volume_id = v.volume_id AND i.journal_id = ? AND v.year = ?");
		List<LabelValue> issueList = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue issue = new LabelValue();
				issue.setLabel(rs.getString("number"));
				issue.setValue(rs.getString("issue_title"));
				return issue;
			}
		}, journalId, year);
		if (issueList != null && !issueList.isEmpty()) {
			return issueList;
		}
		return null;
	}

	@Override
	public List<Long> getArchiveVolumeList(Long jId, int startCount, int paginationListCount) {
		StringBuilder sb = new StringBuilder("SELECT vol.volume_id FROM volume vol, article art, ref_article_status ras WHERE ras.article_status_id = art.article_status_id ");
		sb.append("AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") AND art.volume_id = vol.volume_id AND vol.journal_id = ? GROUP BY vol.volume_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC ");
		if (!(startCount == 0 && paginationListCount == 0)) {
			sb.append(" LIMIT " + startCount + "," + paginationListCount);
		}
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), jId);
	}

	@Override
	public List<Issue> getArchiveIssueList(String volumeIds) {

		StringBuilder sb = new StringBuilder("SELECT vol.volume_no, vol.year, iss.number, iss.issue_id, iss.month, iss.issue_title, COUNT(art.article_id), ");
		sb.append( "(SELECT SUM(art.pages) WHERE art.issue_id =  iss.issue_id) AS PageNumber, ");
		sb.append( "(CASE iss.month WHEN 'January' THEN 1 WHEN 'February' THEN 2 WHEN 'March' THEN 3 WHEN 'April' THEN 4 WHEN 'May' THEN 5 WHEN 'June' THEN 6 WHEN 'July' THEN 7 WHEN 'August' THEN 8 WHEN 'September' THEN 9 WHEN 'October' THEN 10 WHEN 'November' THEN 11 WHEN 'December' THEN 12 END) AS iss_month ");
		sb.append("FROM volume vol, issue iss, article art, ref_article_status ras WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id ");
		sb.append("AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("AND iss.volume_id IN (:volId) GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, iss_month DESC");

		List<Issue> issueList = null;
		String[] commaSeperatedJournalIds = volumeIds.split(",");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("volId", Arrays.asList(commaSeperatedJournalIds));
		issueList = namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue issue = new Issue();
				issue.setVolumeNumber(rs.getString("volume_no"));
				issue.setYear(rs.getString("year"));
				issue.setNumber(rs.getString("number"));
				issue.setIssueId(rs.getLong("issue_id"));
				issue.setMonth(rs.getString("month"));
				issue.setTitle(rs.getString("issue_title"));
				issue.setPageNumber(rs.getString("PageNumber"));
				return issue;
			}
		});
		if (!CollectionUtils.isEmpty(issueList)) {
			return issueList;
		}
		return issueList;
	}

	@Override
	public List<Issue> getIssueDetailsByIssueId(String issueId) {
		StringBuilder sb = new StringBuilder("SELECT iss.issue_id, vol.volume_no, vol.year, iss.issue_title, iss.number, iss.month, null AS publish_date FROM volume vol ");
		sb.append("LEFT JOIN issue iss ON iss.volume_id = vol.volume_id WHERE iss.issue_id = ? AND iss.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		return getJDBC().query(sb.toString(), new Object[] { issueId}, this);
	}

}
