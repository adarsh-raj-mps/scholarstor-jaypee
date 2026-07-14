package com.mps.common.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mps.book.model.Book;
import com.mps.common.model.Advertisement;
import com.mps.common.model.AdvertisementImages;
import com.mps.common.model.Banner;
import com.mps.common.model.ContactUs;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Editor;
import com.mps.common.model.EventSeminar;
import com.mps.common.model.FacebookDTO;
import com.mps.common.model.FacebookModel;
import com.mps.common.model.FreeTrialDTO;
import com.mps.common.model.Institute;
import com.mps.common.model.LabelValue;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.NewsFeature;
import com.mps.common.model.NewsFeatureDTO;
import com.mps.common.model.Newsletter;
import com.mps.common.model.Partner;
import com.mps.common.model.PublishedContentDetailDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.Recommendation;
import com.mps.common.model.ReferrerDetails;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.StarRating;
import com.mps.journal.model.JournalOrder;

public interface IBrowseService {

	PublishedContentDetailDTO getPublisherContentDetail(String publisherCode);

	List<NewsFeature> getNews(int limit);

	NewsFeature getCurrentNews(Long newsId);

	List<EventSeminar> getEventSeminer(String publisherCode, String eventType, String eventFor, int limit);

	PublisherDTO getPublisherDetailByCode(String publisherCode, String useAWSS3, String cloudFrontUrl);

	List<Banner> getAllActiveBanners(String publisherCode, String bannerType, String useAWSS3, String cloudFrontUrl);
	List<Banner> getAllActiveBannersForCipla(String publisherCode, String bannerType, String useAWSS3, String cloudFrontUrl);
	
	List<AdvertisementImages> getAllAdvertisementImages(String publisherCode, String journalCode, String useAWSS3, String cloudFrontUrl);

	int saveContactUsForm(ContactUs contactUs);

	int saveNewsletter(Newsletter newsletter);

	int[] getRateAndReviews(Long componentId, String ratingType);

	public int saveUpdateRating(StarRating starRating);

	Map<String, List<Editor>> getEditorsById(Long typeId);

	Map<String, List<Editor>> getEditorsByCode(String typeCode);

	Editor getEditorDetails(Long editorId);

	Advertisement getHomeAdvertisment();

	Advertisement getArticleAdvertisement(Long journalId, int showOnArticle);

	int insertArticleReprintData(String doi, String addressOfDelivery, String customerEmail, String noOfCopies);

	List<NewsFeature> getNewsAction(NewsFeatureDTO newsFeatureDTO, int limit);

	List<FacebookModel> getFacebookPosts(FacebookDTO facebookDTO);

	Map<Integer, MenuDetail> getParentMenuMap(List<MenuDetail> menuList);

	Map<Integer, Set<MenuDetail>> getChildMenuMap(List<MenuDetail> menuList);

	Map<String, String> getStaticPagesMap();

	List<CountryDTO> getCountryDetails();

	List<Institute> getAllInstituteDetail(int countryid);

	List<Institute> getAllInstituteDetailByKeyword(String instituteName);

	String getStaticPageDetails(String pageType, String key);

	SessionTrackingObject setCartItems(HttpServletRequest request, HttpServletResponse response, SessionTrackingObject sto);

	List<MenuDetail> getMenuList(Long journalId);

	List<LabelValue> getAllCountryList();

	List<Partner> getPartners(String countryCode, int startCount, int total, String useAWSS3, String cloudFrontUrl);

	List<Recommendation> getRecommendations(boolean featured, boolean abbreviate, String useAWSS3, String cloudFrontUrl);

	List<String> getEditorRoleList(String journalCode);
	Map<String, List<PublisherDTO>> getPublisherLocationMap(String publisherCode,String journal_code);

	long saveTrackOrder(JournalOrder journalOrder, String trackType);

	List<CountryDTO> getCountryList();

	int saveFreeTrial(FreeTrialDTO freeTrialDTO);

	List<String> getPartnersRegion();

	int saveContactUsTrack(ContactUs contactUs);

	int getPartnerCount(String countryCode);

	List<Book> getMARCRecordsbySpeciality(String[] selectedValues);

	int getRecommendationsCount(boolean featured);

	List<Recommendation> getpaginationRecommendations(int startCount, int total, boolean featured, boolean abbreviate, String useAWSS3, String cloudFrontUrl);

	long getPublisherIdByCode(String publisherCode);
	
	String getArticleDoiByArticleId(long articleId);
	
	List<Institute> getSelfRegisteredInstitute();
	
	public String getInstitutenameByInstCode(String insCode);
	
	List<String> getInstituteAdminMailId(String instCode);
	
	boolean insertrefrrerDetails(ReferrerDetails referrerDetails);
	 
	 ReferrerDetails getReferrerDetails(String key);

	String getInstituteIdByInstCode(String insCode);

}
