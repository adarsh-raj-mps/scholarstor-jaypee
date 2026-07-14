package com.mps.common.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.mps.common.model.AuthorDetails;
import com.mps.common.model.Advertisement;
import com.mps.common.model.Author;
import com.mps.common.model.AuthorNotes;
import com.mps.common.model.GenericArtifact;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SocialMediaAddThisSearchDTO;
import com.mps.common.model.SocialMediaShare;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.webapp.util.S3Detail;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleFundingData;
import com.mps.journal.model.ArticleRefData;
import com.mps.journal.model.ArticleVersionDTO;
import com.mps.journal.model.Journal;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.journal.model.VisualAbstract;
import com.mps.video.model.Video;

/**
 * Service class for Article related methods
 *
 */
public interface ContentBrowseService {
// JAYP-128
	int getArticleId(String articledoi);
	List<Article> getArticleByArticleId(String articledoi);

	List<GenericArtifact> getRecentJournalArtifactsByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName,SessionTrackingObject sto);

	List<GenericArtifact> getRecentBookArtifactsByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName, SessionTrackingObject sto);

	List<GenericArtifact> getRecentArtifactsByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName,SessionTrackingObject sto);

	HighlightedFigure getHighlightedFigure(String doi);

	List<HighlightedFigure> getHighlightedFigures(String doi);
	
	List<HighlightedFigure> highlightedFigureFolderPath(List<String> doi);

	List<Article> getFeaturedArticles(Integer articleCount);

	List<Article> getFeaturedArticlesByJournalId(Long journalId, Integer limit);

	List<SupplementaryFileInformation> getArticleSuppFileInformation(Long articleId);

	SearchResultResponse getSearchResult(HttpServletRequest request, SearchDTO searchDTO, String publisherCode, String useAWSS3, String cloudfrontURL);

	int getArticleCustomData(Long articleId);

	List<Author> getCorrespAuthor(Long articleId);

	List<Author> getAuthorDetails(String articleId);

	Article getArticleDetails(Long articleId);

	public List<ArticleRefData> getArticleReferenceDataByArticleId(Long articleId);

	List<ArticleFundingData> getOpenAccessFundingInfo(String articleId);

	Advertisement getArticleAdvertisement(Long journalId, int showOnArticle);

	int insertArticleReprintData(String doi, String addressOfDelivery, String customerEmail, String noOfCopies);

	List<SocialMediaShare> getSocialMediaShareCount(SocialMediaAddThisSearchDTO socialMediaAddThisDTO, Long articleId);

	Map<String, Integer> getSocialMediaShareCountJsonData(SocialMediaAddThisSearchDTO socialMediaAddThisSearchDTO, Long articleId);

	List<AuthorNotes> getAuthorNotesData(Long articleId);

	List<Article> getRelatedContentResult(String[] keywords, String doi, int limit);

	List<Article> getLatestArticles(int limit);

	String getArticleDoiByArticleUrl(String articleUrl);

	List<Article> getArticleByJournalId(Long journalId);

	Article getCorrectionArticle(String doi);

	List<ArticleVersionDTO> getArticleVersionList(String doi, String version);

	Long getArticleId(String label, String type, String versionCode);

	List<Author> getArticleAuthor(Long articleId);

	List<Article> getOnlineArticlesByJournalId(Journal journalDetails);

	Map<String, List<Article>> getPublicationArticlesMap(Long issueId);

	List<Article> getPublicationArticlesList(Long issueId);

	String getArticleSuccessUrl(long articleId);

	List<Article> getRelatedArticles(Long articleId);

	List<Article> getArticleDetailForOpenUrl(String doi);

	List<Article> getPurchasedArticleData(String customerOrderNo);

	String getArticleUrlForQuickLink(Long journalId, String volume, String issue, int page);

	List<Article> getAopArticle(Long journalId, String useAWSS3, String cloudFrontUrl, int startPage, int total);

	LabelValue getArticleIdVersion(String value, String type);

	String getOnlinePubDateByArticleId(Long articleId);

	String getVORArticleUrl(String value);

	String getFullTextData(String templatePath, String commonSuffixPath, String fileNamePrefix, String useAWSS3, S3Detail s3Detail, Long articleId);

	List<GenericArtifact> getMostViewedArtifactsByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL);

	List<GenericArtifact> getMostViewedArtifacts(String publisherCode, int numberOfRecords, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto);

	List<Article> getMostViewed(TopArtifactSearchDTO searchDTO, String jCode);

	Integer getJournalRatingDetails(Long artifactId, String artifactType);

	Integer getBookReviewRatingDetails(Long artifactId, String artifactType);

	Integer getCommonRatingDetails(Long artifactId, String artifactType);

	List<Article> getMostlyViewedArticles(int paginationCount, Journal journal);

	//List<Video> getJournalVideosDetail(Long issueId, String useAWSS3, String cloudfrontURL);

	Video getRelatedJournalVideoDetails(String journalCode, Long videoId);

	String getVideoAuthors(Long videoId);

	public List<Article> getPublicationArticlesforAcessStList(Long issueId, int month, int year);

	List<Video> getJournalVideosDetail(Long issueId, String useAWSS3, String cloudfrontURL, S3Detail s3Detail);
	
	List<Article> getSubscribeContentArticlesforAcessStList(String doi);
	
	List<AuthorDetails> getAuthorDetailsById(Long issueId);//Scholarstor-1446
	
	Map<Long, String> getArticleKewords(String articleId) ;
	
	List<VisualAbstract> getVisualAbstractByArticleId(Long articleId);


}
