package com.mps.journal.service;

import java.util.List;
import java.util.Map;

import com.mps.common.model.Advertisement;
import com.mps.common.model.Contributor;
import com.mps.common.model.Editor;
import com.mps.common.model.LabelValue;
import com.mps.common.model.NewsFeature;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.webapp.util.S3Detail;
import com.mps.journal.model.Article;
import com.mps.journal.model.InvoiceDTO;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalMetrics;
import com.mps.journal.model.JournalStats;
import com.mps.journal.model.PlaceOrder;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.video.model.Video;

public interface JournalService {

	Map<String, Journal> getJournalDetailsSub(String awsUrl, String cloudFrontUrl, String... pubType);

	List<Journal> getAllJournal();

	List<Journal> getJournalSideList();

	List<Journal> getJournalByIds(String journalIds);

	List<Journal> getJournalByCollection(Long collectionId, String useAWSS3, String cloudFrontUrl, String... pubType);

	List<Journal> getRecentJournalByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName,SessionTrackingObject sto, String... pubType );

	Journal getJournalCodeByIssn(String issn);

	Journal getJournalDetailsByJournalTitle(String jTitle);

	Journal getJournalDetailByCode(String jCode, String... pubType);

	Journal getJournalDetailById(Long journalId);

	Journal getJournalDetailByArticleDOI(String articleDOI);

	JournalMetrics getJournalPlatformData(Long journalId);

	JournalMetrics getJournalPlatformDataViewCount(JournalMetrics journalMetrics, TopArtifactSearchDTO topArticleSearchDTO);

	String getJournalSettingValues(String settingName, Long journalId);

	List<NewsFeature> getJournalNews(Long journalId, int limit);

	Issue getIssueDetailByJournalVolumeIssue(Long journalId, String volNumber, String issueNumber);

	String getVolumeYearByVolumeNo(String volumeNo);

	List<Society> getSocietyDetails(Long journalId);

	Map<String, String> getJournalSettings(Long journalId);

	List<SupplementaryFileInformation> getJournalSuppFileInformation(Long journalId);

	Issue getArticleVolumeNoIssueNo(Long journalId, String doi);

	Map<String, Long> getJournalCodeIdMap();

	Map<String, Issue> archiveMapVolYear(Long journalId);

	String getIssueCoverPage(Long issueId);

	Advertisement getJournalAdvertisement(Long journalId);

	Map<String, String> getNewsArchive(String jCode);

	Map<String, String> getJournalCodeNameMap();

	Map<String, List<Issue>> getPreviousIssueMap(Long journalId, int startCount, int paginationListCount);

	Issue getArticleVolumeIssueByArticleId(Long articleId);

	Issue getLatestVolumeIssue(Long journalId);

	String getRelatedJournalCodes(String journalCode);

	String getJournalCodeByArtDOI(String doi);

	LabelValue getJournalCodeArticleUrl(Long articleId);

	LabelValue getJournalCodeAliasArticleUrlByDoi(String articleId);

	Advertisement getAdvertisement(Long journalId);

	List<String> getAllVolumeDetailByJournalId(Long journalId, String volumeNo);

	List<Issue> getIssueDetails(Long journalId, String volumeNo);

	Map<String, String> getVolumeYearMap(Long journalId);

	LabelValue getChangedJournalIdByTitle(String jTitle);

	LabelValue getChangedJournalIdByCode(String jCode);

	List<String> getRelatedJournalTitles(Long journalId);

	String getParentJournalCode(String journalCode);

	List<String> getJournalCodeList(Long journalId);

	List<String> getNextPreviousIssueList(Long jId);

	List<Journal> getJournalListByCategory(String category, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String sortByColumn, String childCategory,String sortType,SessionTrackingObject sto );

	int getJournalListByCategoryCount(String category, String childCategory,SessionTrackingObject sto);

	List<Journal> getJournalListBySpeciality(String category, String useAWSS3, String cloudfrontURL, int startCount, int total);

	int getJournalListBySpecialityCount(String category);

	List<String> getAllJournalSubjects(String category,SessionTrackingObject sto);

	JournalStats getAllJournalStats();

	List<LabelValue> fetchIssueList(Long journalId, String year);

	List<LabelValue> fetchIssueListForHardCopy(Long journalId, String year);

	Society getPrimarySocietyDetails(Long journalId);

	List<LabelValue> fetchVolumeList(Long journalId);

	Map<String, String> getJournalMetricsSettings(Long journalId);

	int getTotalVolumeCount(Long journalId);

	String generateProfomaInvoiceNo(InvoiceDTO invoice);

	List<Journal> getMostViewedJournalByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL);

	void saveProfomaInvoice(InvoiceDTO invoice);

	int getJournalAuthorCount(Long journalId);

	int getJournalArticleCount(Long journalId);

	List<Journal> getJournalDetailsByJournalCodes(String commaSeparatedJournalCodes);

	List<Journal> getRecentJournalByPubCodeCIPLA(String publisherCode, String specialtyGroup, boolean b, Integer count, String useAWSS3, String categoryName, String cloudfrontURL);

	Journal getCiplaJournalDetailByCode(String jCode, String category, String... pubType);

	Integer getJournalRatingDetails(Long artifactId, String artifactType);

	Integer getCommonRatingDetails(Long artifactId, String artifactType);

	List<Editor> getEditorInChiefList(String pubCode, String editorType, String useAWSS3, String cloudFrontUrl);

	List<String> getVolumeYears(String journalCode);

	List<Journal> getJournalDetailsByJournalCodesAndType(String commaSeparatedJournalCodes);

	String getJournalDomainDetail(String jCode, String url, SessionTrackingObject sto);
	
	Issue getSubscribeContentLatestVolumeIssue(Long journalId);
	List<Journal> getJournalImagePopUp(Long journalId, String journalCode, String useAWSS3, String cloudfrontURL, S3Detail s3Detail);

	List<Journal> getJournalHomeImagePopUp(String useAWSS3, String cloudfrontURL);

	List<String> getJournalSubscriptionList(Long userId);

	List<Editor> getAllEditors(String jCode);

	List<Article> fetchArticleList(Long journalId, String volumeNo, String issueNo);

	List<String> getInstitutionalJournalSubscriptionList(String instituteId);

	Article getLockedArticleDetails(String jCode, Long articleId);

	Video getLockedVideoDetails(String jCode, Long videoId);

	List<String> getCiplaJournalSubscriptionList(Long userId);

	int savePlaceOrderRegistration(PlaceOrder placeOrder);

	int deleteOrderButton(String shoppingCartId);
	
	int updateShoppingCart(String  sessionId);
	
	PlaceOrder getPlaceOrderDetails(String sessionId);

	int updateShoppingCartNew(String id, String paymentId,String orderId, String string);
	
	String getJournalDomainCode( String url);

	List<String> getJournalUserSubscriptionList(Long userId);

	List<Contributor> getAuthorAffiliationsDetails(Long articleId);
	
	Journal getJournalBannerById(Long journalId);

	String getDisclimerValue(Long journalId);
	//	JAYP-338
	Journal getLens_urlbyJcode (String jCode);

	int getJournalEditorCount();

	int getJournalArticleCount();

	int getarticleReadership(Long journalId);

	int getArticleReadership();

	List<String> getJournalTitle(String journalCode);

	Integer getCitationCount(String journalCode);

	void updateCitationCount(Integer citationCount, String journalCode);
    
	String getBDomainUrlForJournal(String journalCode);

}
