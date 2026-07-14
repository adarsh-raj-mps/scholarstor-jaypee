/**
 *
 */
package com.mps.journal.dao;

import java.util.List;

import com.mps.common.dao.GenericDao;
import com.mps.common.model.Author;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleCustomData;
import com.mps.journal.model.ArticleFundingData;
import com.mps.journal.model.ArticleStats;
import com.mps.journal.model.ArticleVersionDTO;
import com.mps.video.model.Video;

/**
 * @author i.alam
 *
 */
public interface ArticleDao extends GenericDao<Article, Long> {
// jayp-128
	int getArticleId(String articledoi);
	int getArticleCountByJournal(Long journalId);

	List<Article> getSearchArticleDataByDoi(String articledoi);

	List<Article> getRelatedContentArticle(String commaSeparatedTaxomomyIds, String doi, int limit);

	List<Article> getRecentArticleByJournalId(Long journalId, int limit);

	List<Article> getArticleDoisByJournalIdIssueNo(Long journalId, String issuenum, String volume);

	List<Article> getFeaturedArticles(Integer limit);

	List<Article> getFeaturedArticlesByJournalId(Long journalId, Integer limit);

	List<Article> getArticleDataByDois(String commaSeparatedDOIs, String jCode);

	List<ArticleCustomData> getArticleCustomInformation(Long articleId);

	List<ArticleFundingData> getOpenAccessFundingInfo(String articleId);

	List<Article> getRelatedArticleByKeywords(String[] keywords, String doi, int limit);

	List<Article> getArticlesByJournalId(Long journalId);

	List<Article> getLatestArticle(int limit);

	List<Article> getArticlesByJournalIdMenuId(Long journalId, int articleTypeMenuId);

	Article getCorrectionArticle(String doi);

	List<String> getAllCurrentIssueArticleList(String url, String type);

	List<ArticleVersionDTO> getArticleVersionList(String doi, String version);

	Long getArticleId(String label, String type, String versionCode);

	Article getArticleDetails(Long articleId);

	List<Author> getArticleAuthor(Long articleId);

	List<String> getAuthorSettings(Long authorId, String settingName);

	List<Article> getOnlineArticleDetailsByJournalId(Long journalId);

	List<Article> getPublicationArticlesList(Long issueId);

	String getArticleSuccessUrl(long articleId);

	List<Article> getArticleDataByArticleUrl(String topArticleDois);

	List<Article> getRssArticleListForJournal(Long jId);

	public List<String> getKbartArticleListForJournal(Long jId);

	Article getArticledetailForNodeCretaion(String doi);

	int getArticleCustomInformationCount(Long articleId);

	Article getArticleDetailsForFavorite(Long articleId);

	String getArticleIdsFromDOI(String commaSeparatedDOis);

	int getJournalArticleCount(Long journalId);

	List<Article> getCiplaSearchArticleDataByDoi(String articleId, String category);

	List<ArticleStats> getArchiveArticleStats(String jCode);

	List<ArticleStats> getArchiveArticleStatsForCipla(String speciality);

	List<String> getArticleDoiById(String isbnCommaSeparated, String jCode);

	List<Video> getJournalVideosDetail(Long issueId, String useAWSS3, String cloudfrontURL);

	String getArticleAccessStatCount(Long articleId, int month, int year);
	
	String getArticleAccessStatCount(Long articleId);

	List<Article> getMostViewedArticleDetails(String infoType, String jCode, List<String> prevTwelveMonths);

	List<Article> fetchArticleDetails(Long journalId, String volumeNo, String issueNo);

	List<Article> getSubscribeContentArticlesList(String articleDoi) ;

	String getArticlePdf(String articleDoi);
	
	Long getArticledetailsByDOI(String jCode, String doi);

	Object updateArticleViewCount(String articleDOI);
	
	List<Article> getArticleKewords(String articleId);

	int getJournalArticleCount();

	int getarticleReadership(Long journalId);

	int getArticleReadership();

	Integer getTotalDownloadArticleListByDOI(String articleDoi);

}
