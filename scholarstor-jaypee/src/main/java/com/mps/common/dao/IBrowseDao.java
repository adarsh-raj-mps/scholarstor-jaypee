package com.mps.common.dao;

import java.util.List;

import com.mps.book.model.Book;
import com.mps.common.model.Advertisement;
import com.mps.common.model.AdvertisementDTO;
import com.mps.common.model.Author;
import com.mps.common.model.AuthorNotes;
import com.mps.common.model.ContactUs;
import com.mps.common.model.FreeTrialDTO;
import com.mps.common.model.LabelValue;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.ReferrerDetails;
import com.mps.common.model.SocialMediaShare;
import com.mps.common.model.StaticPages;
import com.mps.common.model.SubjectCategoryData;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalMetrics;
import com.mps.journal.model.JournalOrder;

public interface IBrowseDao extends GenericDao<String, Long> {
	List<Integer> getTaxonomyFromArticle(String doi);

	List<Issue> getAllIssue(Long jid, String vol);

	String getVolumeYearByVolumeNo(String volumeNo);

	List<Author> getCorrespAuthor(Long articleId);

	String getSubjectParentCatCode(String subjectCatCode);

	List<Author> getAuthorDetails(String articleId);

	String getOpenAccessContent();

	List<SubjectCategoryData> getSubjectCategoryList();

	String getIssueCovePage(Long issueId);

	int insertArticleReprintData(String doi, String addressOfDelivery, String customerEmail, String noOfCopies);

	public Advertisement getAdvertisements(AdvertisementDTO advertisementDTO);

	String getArticleTitle(String doi);

	JournalMetrics getJournalPlatformData(Long journalId);

	List<String> getarticleDoi(Long jId);

	Article getLatestArticleByJournalId(Long jId);

	List<AuthorNotes> getAuthorNoteWithCorros(Long articleId);

	List<MenuDetail> getMenuList(Long journalId);

	int getArticleTypeId(String articleType);

	String getArticleDoiByArticleUrl(String articleUrl);

	List<String> getAllVolumeYearByJournalId(String journalIds);

	List<String> getAllVolumeNoByJournalId(String journalIds);

	List<Issue> getVolumeNoIssueNoList(String journalIds, String volumeNo);

	List<StaticPages> getStaticPagesMap();

	Issue getLatestVolumeIssue(Long journalId);

	List<Journal> getJournalSideList();

	String getStaticPageDetails(String pageType, String key);

	List<Article> getRelatedArticles(Long articleId);

	LabelValue getJournalCodeArticleUrl(Long articleId);

	void insertOrUpdateSocialShareCount(List<SocialMediaShare> sharesCount, Long articleId);

	List<SocialMediaShare> getTotalSocialShareCount(Long articleId);

	List<Article> getArticleDetailForOpenUrl(String doi);

	Advertisement getAdvertisement(Long journalId);

	List<String> getAllVolumeDetailByJournalId(Long journalId, String volumeNo);

	List<LabelValue> getVolumeYearMap(String journalIds);

	List<Article> getPurchasedArticleData(String customerOrderNo);

	String getArticleUrlForQuickLink(Long journalId, String volume, String issue, int page);

	List<LabelValue> getNextPreviousIssueList(Long journalId);

	List<Article> getAopArticles(Long journalId, int startPage, int total);

	int getAopArticlesCount(Long journalId);

	String getTileImagePath(Long articleId);

	LabelValue getArticleIdVersion(String value, String type);

	String getOnlinePubDateByArticleId(Long articleId);

	String getVORArticleUrl(String url);

	List<String> getVolumeYears(String journalCode);
	
	List<PublisherDTO> getPublisherLocationMap(String publisherCode, String journalCode);

	long saveTrackOrder(JournalOrder journalOrder, String trackType);

	int saveFreeTrial(FreeTrialDTO freeTrialDTO);

	int saveContactUsTrack(ContactUs contactUs);

	List<Book> getMARCRecordsbySpeciality(String[] selectedValues);

	String getUserSpeciality(Long userId);
	
	Issue getSubscribeContentLatestVolumeIssue(Long journalId);
	// get Latest Volume Issue Id for Base Url And journal Code
	Issue getLatestIssue(Journal journalId);
	
	String getArticleDoiByArticleId(long articleId);
	
	boolean insertrefrrerDetails(ReferrerDetails referrerDetails);
	
	 ReferrerDetails getReferrerDetails(String key);

}
