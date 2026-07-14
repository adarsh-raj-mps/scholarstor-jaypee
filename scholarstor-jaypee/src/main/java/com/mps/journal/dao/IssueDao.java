package com.mps.journal.dao;

import java.util.List;

import com.mps.common.dao.GenericDao;
import com.mps.common.model.LabelValue;
import com.mps.journal.model.Issue;

public interface IssueDao extends GenericDao<Issue, Long> {

	List<Issue> getIssueDetailByJournalVolume(Long jId, String volNumber, String issueNumber);

	List<Issue> getVolumeList(Long jid);

	List<Issue> getArticleVolumeNoIssueNo(Long journalId, String doi);

	List<Issue> getArticleVolumeIssueByArticleId(Long articleId);

	List<Issue> getArchiveMapList(Long journalId);

	List<LabelValue> fetchIssueList(Long journalId, String year);

	List<Long> getArchiveVolumeList(Long jId, int startCount, int paginationListCount);

	List<Issue> getArchiveIssueList(String join);

	List<LabelValue> fetchIssueListForHardCopy(Long journalId, String year);

	List<Issue> getIssueDetailsByIssueId(String issueId);

}
