package com.mps.journal.service;

import java.util.List;
import java.util.Map;

import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.TopArtifactSearchResult;

public interface ArticleService {

	List<Article> getRecentArticleByJournalId(Long journalId, int limit);

	String getArticleDOis(Long journalId, String issueNumber, String volNumber);

	int getNoOfArticleByJournalId(Long journalId);

	Issue getArticleVolumeNoIssueNo(Long journalId, String doi);

	int getArticleCount(Long journalId, String issueNumber, String volNumber);

	List<TopArtifactSearchResult> getJournalTopArticles(TopArtifactSearchDTO topArticleSearchDTO);

	List<String> getArticleDoi(Long journalId);

	List<Article> getJournalArticleData(Long journalId);

	Map<String, List<Article>> getArticlesByJid(Long journalId, int limit);

	List<Article> getArticlesByJidAndMenuID(Long journalId, int articleTypeMenuId);

	List<String> getAllCurrentIssueArticleList(String url, String type);

	int getAopArticleCount(Long journalId);

	Map<String, List<Article>> getPublicationArticlesList(Long issueId);

	String getArticlePdfPath(String articleDoi);
	
	Long getArticleDetailsByDoi(String jCode, String doi);

	Object updateViewCount(String articleDOI);


}
