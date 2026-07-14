package com.mps.journal.dao;

import java.util.List;

import com.mps.common.dao.GenericDao;
import com.mps.common.model.Contributor;
import com.mps.common.model.Editor;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.journal.model.InvoiceDTO;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalSetting;
import com.mps.journal.model.JournalStats;
import com.mps.journal.model.PlaceOrder;
import com.mps.journal.model.TopArtifactSearchResult;

public interface JournalDao extends GenericDao<Journal, Long> {

	long getJournalCount();

	List<Journal> getAllPublications(String... pubType);

	List<Journal> getJournalIdCode();

	List<Journal> getJournalDetailsByTitle();

	List<Journal> getJournalInfoByJournalId(String journalIds);

	List<Journal> getRecentJournalByPubCode(String publisherCode, Integer count, boolean featured, String catagoryName,SessionTrackingObject sto, String... pubType);

	Journal getJournalDetailInfoByCode(String jCode, String... pubType);

	List<String> getRelatedJournalTitles(Long journalId);

	List<Journal> getJournalByCollection(Long collectionId, String[] pubType);

	List<Long> getChangedJournalId(Long jId);

	List<JournalSetting> getJournalSettings(Long jid);

	String getJournalSettingValues(String settingName, Long jid);

	String getParentJournalCode(String journalCode);

	String getJournalCodeByArtId(String doi);

	LabelValue getJournalCodeAliasArticleUrlByDoi(String articleDoi);

	LabelValue getJournalIdList(Long jId);

	LabelValue getChangedJournalIdByTitle(String jTitle);

	LabelValue getChangedJournalIdByCode(String jCode);

	Journal getJournalDataForRssFeeds(String jCode);

	Journal getJournalCodeByIssn(String issn);

	Journal getJournalDetailsByJournalTitle(String jTitle);

	List<Journal> getJournalListByCategory(String category, int startCount, int total, String sortByColumn, String childCategory, String sortType,SessionTrackingObject sto);

	int getJournalListByCategoryCount(String category, String childCategory,SessionTrackingObject sto);

	List<Journal> getJournalListBySpeciality(String category, int startCount, int total);

	int getJournalListBySpecialityCount(String category);

	JournalStats getAllJournalStats();

	List<JournalSetting> getJournalMetricsSettings(Long journalId);

	LabelValue createInvoiceNo(InvoiceDTO invoice);

	void saveProformaInvoice(InvoiceDTO invoice);

	List<Journal> getJournalDetailsByJournalCodes(String commaSeparatedJournalCodes);

	List<Journal> getRecentJournalByPubCodeCIPLA(String publisherCode, String specialtyGroup, Integer count,String category, boolean featured);

	List<Journal> getCiplaJournalListByCategory(String category, int startCount, int total, String sortByColumn, String childCategory, String sortType);

	int getCiplaJournalListByCategoryCount(String category, String childCategory);

	List<Journal> getCiplaJournalDetailsByJournalCodes(String commaSeparatedJournalCodes, String category);

	Journal getCiplaJournalDetailInfoByCode(String jCode,String category, String... pubType);

	Integer getJournalRatingDetails(Long artifactId, String artifactType);

	Integer getCommonRatingDetails(Long artifactId, String artifactType);

	Integer getNewReleasesRatingDetails(Long artifactId, String artifactType);

	Integer getIssuePageNumber(Long issueId);

	List<Journal> getMostViewedJournalDetails(String type, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto);

	long getBookIdFromChapterId(Long journalId);

	List<Journal> getJournalDetailsByDoiCodes(List<TopArtifactSearchResult> topCountMostVisitedArtifact, SessionTrackingObject sto);

	List<Journal> getMostViewedCiplaJournalDetails(String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup);

	List<String> getJournalDoiById(String string, String jCode);

	String getJournalDomainDetail(String jCode, String url, SessionTrackingObject sto);
	/*scholarstor-1109*/
	List<Journal> getJournalImagePopUp(Long journalId, String journalCode, String useAWSS3, String cloudfrontURL);

	List<Journal> getJournalHomeImagePopUp(String useAWSS3, String cloudfrontURL);

	int savePlaceOrderRegistration(PlaceOrder placeOrder);
	

	Integer getJournalAccessCheck(String jCode, String speciality);
	
	public Integer getArticleAccessCheck(String articleDoi, String category);

	List<Editor> getEditorsList(String jCode);

	List<Journal> getJournalDetailsForSubscription();

	int deleteOrderButton(String shoppingCartId);
	
	int updateShoppingCart(String SessionId);
	
	PlaceOrder getPlaceOrderDetails(String SessionId);

	int updateShoppingCartNew(String sessionId, String paymentId,String orderId, String status);
	
	String getJournalDomainCode(String url);

	List<Contributor> getAuthorAffiliationsDetails(Long articleId); 
	
	Journal getJournalBannerById(Long journalId);

	String getDisclimerValue(Long journalId);
	
	List<String> getJournalTitleByJournalCode(String journalCode);

//	JAYP-338
	Journal getLens_url(String jCode);

	Integer getCitationCount(String journalCode);

	void updateCitationCount(Integer citationCount, String journalCode);

	String getBDomainUrlByJournalCode(String journalCode);
}
