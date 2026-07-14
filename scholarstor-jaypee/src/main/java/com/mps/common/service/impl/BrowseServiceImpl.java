package com.mps.common.service.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.mps.book.dao.BookDao;
import com.mps.book.model.Book;
import com.mps.cases.dao.CaseDao;
import com.mps.cases.dao.OSCEsDao;
import com.mps.common.Constants;
import com.mps.common.dao.AdvertisementImagesDao;
import com.mps.common.dao.BannerDao;
import com.mps.common.dao.ContactUsDAO;
import com.mps.common.dao.EditorDAO;
import com.mps.common.dao.EventSeminarDAO;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.IBrowseNewsFeatureDao;
import com.mps.common.dao.ICountryDAO;
import com.mps.common.dao.IPublisherDAO;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.dao.NewsletterDAO;
import com.mps.common.dao.PartnerDAO;
import com.mps.common.dao.RecommendationDAO;
import com.mps.common.dao.SocietyDAO;
import com.mps.common.dao.StarRatingDao;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.Advertisement;
import com.mps.common.model.AdvertisementDTO;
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
import com.mps.common.model.ShoppingCartDTO;
import com.mps.common.model.StarRating;
import com.mps.common.model.StaticPages;
import com.mps.common.service.AccessControl;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.IShoppingCartService;
import com.mps.common.service.ISubscriptionService;
import com.mps.common.service.ResourceAccessControl;
import com.mps.common.service.webservice.impl.SocialMediaShareServiceImpl;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.CookieUtility;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.common.webapp.util.SubscriptionScope;
import com.mps.common.webapp.util.SubscriptionSource;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.JournalOrder;
import com.mps.journal.model.SubscriptionSet;
import com.mps.mcq.dao.MCQDao;
import com.mps.video.dao.VideoDAO;

@Service("iBrowseService")
public class BrowseServiceImpl implements IBrowseService {

	private static final Logger log = LogManager.getLogger(BrowseServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Autowired
	private MemcacheClientImpl memcacheClient;

	@Autowired
	private IBrowseDao iBrowseDao;

	@Autowired
	private IPublisherDAO publisherDAO;

	@Autowired
	private InstituteDAO instituteDao;

	@Autowired
	private IBrowseNewsFeatureDao ibrowseNewsFeatureDao;

	@Autowired
	private EventSeminarDAO eventSeminarDao;

	@Autowired
	private BannerDao bannerDao;

	@Autowired
	private AdvertisementImagesDao advertisementImagesDao;
	
	@Autowired
	private ContactUsDAO contactUsDAO;

	@Autowired
	private EditorDAO editorDao;

	@Autowired
	NewsletterDAO newsletterDao;

	@Autowired
	StarRatingDao starRatingDao;

	@Autowired
	SocietyDAO societyDAO;

	@Autowired
	private ICountryDAO countryDAO;

	@Autowired
	private SocialMediaShareServiceImpl socialMediaShareService;

	@Autowired
	private ResourceAccessControl resourceAccessControl;

	@Autowired
	private IShoppingCartService shoppingCartService;

	@Autowired
	private CookieUtility cookieUtility;

	@Autowired
	private ISubscriptionService subscriptionService;

	@Autowired
	private AccessControl accessControl;

	@Autowired
	private PartnerDAO partnerDAO;

	@Autowired
	private RecommendationDAO recommendationDAO;

	@Autowired
	private JournalDao journalDao;

	@Autowired
	private BookDao bookDao;

	@Autowired
	private VideoDAO videoDAO;

	@Autowired
	private MCQDao mcqDao;
	
	@Autowired
	private CaseDao caseDao; 
   
	@Autowired
    private OSCEsDao oSCEsDao;
	
	@Override
	public List<NewsFeature> getNews(int limit) {
		List<NewsFeature> newsList = null;
		try {
			newsList = ibrowseNewsFeatureDao.getNews(limit);
			String ratingtype = Constants.RATING_TYPE_NEWS;
			int titleCount = 0;
			String newsDesription;
			int[] rateReview;
			List<NewsFeature> recentNewsList = new ArrayList<>();

			for (NewsFeature newsFeature : newsList) {
				newsFeature.setShowDate(LocalDateUtil.formatDate(newsFeature.getPublishedDate(), DateTimeFormatter.ofPattern(Constants.DATE_FORMAT)));
				recentNewsList.add(newsFeature);
				titleCount = newsFeature.getTitle().length();
				newsDesription = ScholarStorUtilities.html2text(newsFeature.getDescription());

				if (newsDesription.length() > (Integer.parseInt(Constants.HOME_NEWS_CONTENT_LENGTH) - titleCount)) {
					newsFeature.setDescription(newsDesription.substring(0, (Integer.parseInt(Constants.HOME_NEWS_CONTENT_LENGTH) - titleCount)).concat(Constants.ELLIPSIS_WITH_PARANTH));
				} else {
					newsFeature.setDescription(newsDesription);
				}

				rateReview = getRateAndReviews(Long.valueOf(newsFeature.getNewsFeatureId()), ratingtype);
				newsFeature.setNewsRating(rateReview[0]);
				newsFeature.setNewsReview(rateReview[1]);

			}
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getNews() " + e);

		}
		return newsList;
	}

	@Override
	public NewsFeature getCurrentNews(Long newsId) {
		NewsFeature newsFeature = null;
		try {
			newsFeature = ibrowseNewsFeatureDao.getCurrentNews(newsId);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getCurrentNews() " + e);
		}
		return newsFeature;
	}

	@Override
	public List<EventSeminar> getEventSeminer(String publisherCode, String eventType, String eventFor, int limit) {
		List<EventSeminar> eventsList = null;
		try {
			eventsList = eventSeminarDao.getEvents(publisherCode, eventType, eventFor, limit);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getEventSeminer() " + e);
		}
		return eventsList;

	}

	@Override
	public PublisherDTO getPublisherDetailByCode(String publisherCode, String useAWSS3, String cloudFrontUrl) {
		PublisherDTO publisher = null;
		try {
			List<PublisherDTO> publisherList = publisherDAO.getPublisherDetailByCode(publisherCode);
			if (CollectionUtils.isNotEmpty(publisherList)) {
				publisher = publisherList.get(0);

				publisher.setHeaderLogo(ScholarStorResourceAccessUtil.getImagePrefixUrl(publisherCode, ImagePathFolderName.PUBLISHER.getFolderName(), useAWSS3, cloudFrontUrl) + publisher.getHeaderLogo());
				publisher.setFooterLogo(ScholarStorResourceAccessUtil.getImagePrefixUrl(publisherCode, ImagePathFolderName.PUBLISHER.getFolderName(), useAWSS3, cloudFrontUrl) + publisher.getFooterLogo());
			}
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getPublisherDetailByCode() " + e);
		}
		return publisher;
	}

	@Override
	public List<Banner> getAllActiveBanners(String publisherCode, String bannerType, String useAWSS3, String cloudFrontUrl) {
		List<Banner> bannerList = null;
		try {
			bannerList = bannerDao.getAllActiveBanners(bannerType);

			if (!CollectionUtils.isEmpty(bannerList)) {
				bannerList.stream().forEach(banner -> {
					if (StringUtils.isNotBlank(banner.getBannerText())) {
						banner.setBannerText(banner.getBannerText().replace("'", "").replace("\\r", "").replace("\\n", "").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "'").replace("&nbsp;", " ").replace("&amp;", "&"));
					}
					banner.setBannerImage(ScholarStorResourceAccessUtil.getBannerImageUrl(publisherCode, bannerType, banner.getBannerImage(), useAWSS3, cloudFrontUrl));
				});
			}
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getAllActiveBanners() : " + e);
		}
		return bannerList;
	}
	
	@Override
	public List<AdvertisementImages> getAllAdvertisementImages(String publisherCode, String journalCode, String useAWSS3, String cloudFrontUrl) {
		List<AdvertisementImages> advertList = null;
		try {
			advertList = advertisementImagesDao.getAllAdvertisementImages(journalCode);

			if (!CollectionUtils.isEmpty(advertList)) {
				advertList.stream().forEach(advertisementimages -> {
					if (StringUtils.isNotBlank(advertisementimages.getAdwordFilename())) {
						advertisementimages.setAdwordFilename(ScholarStorResourceAccessUtil.getImagePrefixAdvert(publisherCode, journalCode, advertisementimages.getAdwordFilename(), useAWSS3, cloudFrontUrl));
					}
					
				});
			}
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getAllAdvertisementImages : " + e);
		}
		return advertList;
	}

	
	@Override
	public List<Banner> getAllActiveBannersForCipla(String publisherCode, String bannerType, String useAWSS3, String cloudFrontUrl) {
		List<Banner> bannerList = null;
		try {
			bannerList = bannerDao.getAllActiveBannersForCipla(bannerType);

			if (!CollectionUtils.isEmpty(bannerList)) {
				bannerList.stream().forEach(banner -> {
					if (StringUtils.isNotBlank(banner.getBannerText())) {
						banner.setBannerText(banner.getBannerText().replace("'", "").replace("\\r", "").replace("\\n", "").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "'").replace("&nbsp;", " ").replace("&amp;", "&"));
					}
					banner.setBannerImage(ScholarStorResourceAccessUtil.getBannerImageUrl(publisherCode, bannerType, banner.getBannerImage(), useAWSS3, cloudFrontUrl));
				});
			}
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getAllActiveBanners() : " + e);
		}
		return bannerList;
	}

	
	@Override
	public int saveContactUsForm(ContactUs contactUs) {
		return contactUsDAO.saveContactUsForm(contactUs);

	}

	@Override
	public int saveNewsletter(Newsletter newsletter) {
		int saveNews = 0;
		try {
			saveNews = newsletterDao.saveNewsletter(newsletter);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: saveNewsletter() " + e);
		}

		return saveNews;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<MenuDetail> getMenuList(Long journalId) {

		List<MenuDetail> menuList = null;

		if (cacheEnabled) {
			String cacheKey;
			if (journalId == 0) {
				cacheKey = CacheUtil.createCacheKey("NoJournalMenuList", String.valueOf("NoJournalMenuList".hashCode()));
			} else {
				cacheKey = CacheUtil.createCacheKey("JournalMenuList", String.valueOf(journalId.hashCode()));
			}

			menuList = (List<MenuDetail>) memcacheClient.get(cacheKey);
			if (menuList == null) {
				try {
					menuList = iBrowseDao.getMenuList(journalId);
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, menuList);
				} catch (Exception e) {
					log.error("BrowseServiceImpl.getParentMenuMap() " + e);
				}
			}
		} else {
			try {
				menuList = iBrowseDao.getMenuList(journalId);
			} catch (Exception e) {
				log.error("BrowseServiceImpl.getParentMenuMap() " + e);
			}
		}

		return menuList;
	}

	@Override
	public Map<Integer, MenuDetail> getParentMenuMap(List<MenuDetail> menuList) {
		return menuList.stream().filter(menuDetail -> menuDetail.getParentMenuId() == 0).collect(Collectors.toMap(MenuDetail::getParentMenuId, Function.identity()));
	}

	@Override
	public Map<Integer, Set<MenuDetail>> getChildMenuMap(List<MenuDetail> menuList) {
		return menuList.stream().filter(menuDetail -> menuDetail.getParentMenuId() != 0).collect(Collectors.groupingBy(MenuDetail::getParentMenuId, Collectors.toSet()));
	}

	@Override
	public int[] getRateAndReviews(Long componentId, String ratingType) {
		int total = 0;
		int count = 0;
		int averageRating = 0;
		int review = 0;
		int[] rateAndReview = new int[2];
		try {
			List<StarRating> starRatings = starRatingDao.getReviews(componentId, ratingType);
			for (StarRating starRating : starRatings) {
				count++;
				total += Integer.parseInt(starRating.getRatingValue());
			}
			review = count;
			if (count != 0) {
				averageRating = total / count;
			}
			rateAndReview[0] = averageRating;
			rateAndReview[1] = review;
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getRateAndReviews() " + e);
		}
		return rateAndReview;
	}

	@Override
	public int saveUpdateRating(StarRating starRating) {
		int saveUpdateRatings = 0;
		try {
			saveUpdateRatings = starRatingDao.saveUpdateRating(starRating);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: saveUpdateRating() " + e);
		}
		return saveUpdateRatings;
	}

	@Override
	public Map<String, List<Editor>> getEditorsById(Long typeId) {
		Map<String, List<Editor>> editorMap = new LinkedHashMap<>();
		try {
			List<Editor> editors = editorDao.getEditorsById(typeId);

			editorMap = editors.stream().collect(Collectors.groupingBy(Editor::getEditorType));

			/*List<Editor> editorList;
			for (Editor editor : editors) {
				if (editorMap.containsKey(editor.getEditorType())) {
					editorMap.get(editor.getEditorType()).add(editor);
				} else {
					editorList = new ArrayList<>();
					editorList.add(editor);
					editorMap.put(editor.getEditorType(), editorList);
			
				}
			}*/
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getEditorByJid() " + e);
		}
		return editorMap;
	}

	@Override
	public Map<String, List<Editor>> getEditorsByCode(String typeCode) {
		Map<String, List<Editor>> editorMap = new LinkedHashMap<>();
		try {
			List<Editor> editors = editorDao.getEditorsByCode(typeCode);

			editorMap = editors.stream().collect(Collectors.groupingBy(Editor::getEditorType));

			/*List<Editor> editorList;
			for (Editor editor : editors) {
				if (editorMap.containsKey(editor.getEditorType())) {
					editorMap.get(editor.getEditorType()).add(editor);
				} else {
					editorList = new ArrayList<>();
					editorList.add(editor);
					editorMap.put(editor.getEditorType(), editorList);
			
				}
			}*/
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getEditorsByCode() " + e);
		}
		return editorMap;
	}

	@Override
	public Editor getEditorDetails(Long editorId) {
		Editor editor = null;
		try {
			editor = editorDao.getEditorDetails(editorId);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getEditorDetails() " + e);
		}
		return editor;
	}

	@Override
	public Advertisement getHomeAdvertisment() {
		Advertisement adData = null;
		AdvertisementDTO advertisementDTO = new AdvertisementDTO();
		try {
			advertisementDTO.setJournalId(0L);
			advertisementDTO.setShowOnArticle("");
			adData = iBrowseDao.getAdvertisements(advertisementDTO);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getHomeAdvertisment() " + e);
		}
		return adData;
	}

	@Override
	public Advertisement getArticleAdvertisement(Long journalId, int showOnArticle) {
		Advertisement adData = null;
		AdvertisementDTO advertisementDTO = new AdvertisementDTO();
		try {
			advertisementDTO.setJournalId(journalId);
			advertisementDTO.setShowOnArticle(String.valueOf(showOnArticle));
			adData = iBrowseDao.getAdvertisements(advertisementDTO);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getJournalAdvertisment() " + e);
		}
		return adData;
	}

	@Override
	public int insertArticleReprintData(String doi, String addressOfDelivery, String customerEmail, String noOfCopies) {
		return iBrowseDao.insertArticleReprintData(doi, addressOfDelivery, customerEmail, noOfCopies);
	}

	@Override
	public List<NewsFeature> getNewsAction(NewsFeatureDTO newsFeatureDTO, int limit) {
		List<NewsFeature> newsFeature = null;
		try {
			newsFeature = ibrowseNewsFeatureDao.getNewsFeatureAction(newsFeatureDTO, limit);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getNewsAction() " + e);
		}
		return newsFeature;
	}

	@Override
	public List<FacebookModel> getFacebookPosts(FacebookDTO facebookDTO) {
		List<FacebookModel> facebookData = new ArrayList<>();
		try {
			facebookData = socialMediaShareService.getFacebookCount(facebookDTO);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getSocialMediaShareTotalCount() " + e);
		}
		return facebookData;
	}

	@Override
	public Map<String, String> getStaticPagesMap() {

		Map<String, String> staticPagesMap = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("StaticPageMap", String.valueOf("StaticPageMap".hashCode()));
			staticPagesMap = (Map<String, String>) memcacheClient.get(cacheKey);

			if (staticPagesMap == null || staticPagesMap.isEmpty()) {
				staticPagesMap = new HashMap<>();
				try {
					List<StaticPages> staticPagesList = iBrowseDao.getStaticPagesMap();
					for (StaticPages staticPages : staticPagesList) {
						if (Constants.STATIC_PAGE_STATUS_APPROVED.equals(staticPages.getPageStatus())) {
							staticPagesMap.put(staticPages.getPageTitle(), staticPages.getPageUrl());
						}
					}
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, staticPagesMap);
				} catch (Exception e) {
					log.error("Class: BrowseServiceImpl   Method: getStaticPagesMap() " + e);
				}
			}
		} else {
			staticPagesMap = new HashMap<>();
			try {
				List<StaticPages> staticPagesList = iBrowseDao.getStaticPagesMap();
				for (StaticPages staticPages : staticPagesList) {
					if (Constants.STATIC_PAGE_STATUS_APPROVED.equals(staticPages.getPageStatus())) {
						staticPagesMap.put(staticPages.getPageTitle(), staticPages.getPageUrl());
					}
				}
			} catch (Exception e) {
				log.error("Class: BrowseServiceImpl   Method: getStaticPagesMap() " + e);
			}
		}

		return staticPagesMap;
	}

	@Deprecated
	public Map<String, String> getStaticPagesMapOld() {
		Map<String, String> staticPagesMap = new HashMap<>();
		List<StaticPages> staticPagesList = iBrowseDao.getStaticPagesMap();
		if (Constants.ENVIRONMENT_TYPE_STAGING_YES.equals(environmentTypeStaging)) {
			for (StaticPages staticPages : staticPagesList) {
				staticPagesMap.put(staticPages.getPageTitle(), staticPages.getPageUrl());
			}
		} else {
			for (StaticPages staticPages : staticPagesList) {
				if (Constants.STATIC_PAGE_STATUS_APPROVED.equals(staticPages.getPageStatus())) {
					staticPagesMap.put(staticPages.getPageTitle(), staticPages.getPageUrl());
				}
			}
		}
		return staticPagesMap;
	}

	@Override
	public List<CountryDTO> getCountryDetails() {

		return countryDAO.getInstituteCountryDetail();
	}

	@Override
	public List<Institute> getAllInstituteDetail(int countryid) {
		List<Institute> instituteList = null;
		try {
			instituteList = instituteDao.getAllInstituteDetail(countryid);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getAllInstituteDetail()" + e);
		}
		return instituteList;
	}

	@Override
	public List<Institute> getAllInstituteDetailByKeyword(String instituteName) {
		List<Institute> instituteList = null;
		try {
			instituteList = instituteDao.getAllInstituteDetailByKeyword(instituteName);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getAllInstituteDetailByKeyword()" + e);
		}
		return instituteList;
	}

	@Override
	public String getStaticPageDetails(String pageType, String key) {
		try {
			return iBrowseDao.getStaticPageDetails(pageType, key);
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public SessionTrackingObject setCartItems(HttpServletRequest request, HttpServletResponse response, SessionTrackingObject sto) {
		sto = shoppingCartService.getArticleCartItems(sto, request);

		int subsCount = 0;

		if (sto.getSubscriptionSet() != null && !sto.getSubscriptionSet().isEmpty()) {
			for (SubscriptionSet subSet : sto.getSubscriptionSet()) {
				if (subSet.getSubscriptions(SubscriptionSource.User, SubscriptionScope.Journal) != null && !subSet.getSubscriptions(SubscriptionSource.User, SubscriptionScope.Journal).isEmpty()) {
					subsCount = 1;
				}
			}
		}

		if (CollectionUtils.isNotEmpty(sto.getInstitutes())) {
			sto.setContentBundleList(accessControl.getAllContentBundle(sto.getInstitutes().get(0).getInstituteId(), String.valueOf(sto.getUser().getUserId()), subsCount));
		} else {
			sto.setContentBundleList(accessControl.getAllContentBundle(null, String.valueOf(sto.getUser().getUserId()), subsCount));
		}

		Set<String> articleSubscribedList = new HashSet<>();
		articleSubscribedList.addAll(sto.getContentBundleList());

		// User Purchased Article
		List<String> userSubscriptionList = subscriptionService.getUserPurchasedArticleList(sto.getUser().getUserId());

		if (userSubscriptionList != null && !userSubscriptionList.isEmpty()) {
			articleSubscribedList.addAll(userSubscriptionList);
		}

		// Open Access Article
		List<String> openAccessArticleList = subscriptionService.getOpenAccessArticleList();
		if (openAccessArticleList != null && !openAccessArticleList.isEmpty()) {
			articleSubscribedList.addAll(openAccessArticleList);
		}

		// Journal Code List For Subscription List
		List<String> subscriptionList = resourceAccessControl.getUserSubscriptionList(sto.getUser().getUserId());

		String newSessionId = request.getSession().getId();
		if (StringUtils.isNotBlank(newSessionId)) {

			List<ArticlePriceDTO> cartItem = updateArticleCartItems(request.getCookies(), response, newSessionId, sto.getUser().getUserId());

			if (cartItem == null && sto.getShoppingCart() != null) {
				cartItem = sto.getShoppingCart().getArticlePriceDTO();
			}

			if (cartItem != null && !cartItem.isEmpty()) {
				List<Long> removeShoppingCartId = new ArrayList<>();
				Iterator<ArticlePriceDTO> it = cartItem.iterator();
				while (it.hasNext()) {
					ArticlePriceDTO article = it.next();
					if ((subscriptionList != null && subscriptionList.contains(article.getJournalCode())) || (articleSubscribedList != null && articleSubscribedList.contains(article.getArticleDoi()))) {
						removeShoppingCartId.add(article.getShoppingCartId());
						it.remove();
					}
				}

				if (removeShoppingCartId != null && !removeShoppingCartId.isEmpty()) {
					shoppingCartService.deleteArticleFromCart(removeShoppingCartId);
				}

				ShoppingCartDTO shoppingCartDTO = new ShoppingCartDTO();
				shoppingCartDTO.setArticlePriceDTO(cartItem);
				float subTotal = 0.0f;
				for (ArticlePriceDTO item : cartItem) {
					subTotal = subTotal + item.getArticlePrice();
				}
				shoppingCartDTO.setSubTotal(subTotal);
				sto.setShoppingCart(shoppingCartDTO);
				sto.setShoppingCartCount(cartItem.size());
			}

			sto.setSessionId(newSessionId);
		}

		return sto;

	}

	private List<ArticlePriceDTO> updateArticleCartItems(Cookie[] cookies, HttpServletResponse response, String newSessionId, Long userId) {
		log.info("IN updateCartItems FOR userId: " + userId + " newSessionId:" + newSessionId);
		String encryptedCartItemCookieValue = null;
		Cookie cartItemCookie = null;
		List<ArticlePriceDTO> cartItems = null;
		//check if cart item cookie exists
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if (cookie.getName().equalsIgnoreCase(Constants.COOKIE_CARTITEM)) {
					encryptedCartItemCookieValue = cookie.getValue();
					cartItemCookie = cookie;
					break;
				}
			}
		}

		if (StringUtils.isNotBlank(encryptedCartItemCookieValue)) {
			//Get decrypted cart item cookie value
			String decryptedCartItemCookieValue = cookieUtility.getDecryptedCartItemIds(encryptedCartItemCookieValue);
			if (StringUtils.isNotBlank(decryptedCartItemCookieValue)) {
				//Now update cart item with new session id
				cartItems = shoppingCartService.updateArticleCartItems(userId, newSessionId, decryptedCartItemCookieValue, "");
				log.info("in updateCartItems cart item updated:");

				//Now delete the cart item cookie
				if (cartItemCookie != null) {
					cartItemCookie.setValue(null);
					cartItemCookie.setMaxAge(0);
					response.addCookie(cartItemCookie);
					log.info("cookie " + cartItemCookie.getName() + " also deleted");
				}
			}
		}
		if (!CollectionUtils.isEmpty(cartItems)) {
			return cartItems;
		}
		return cartItems;
	}

	@Override
	public List<LabelValue> getAllCountryList() {
		List<LabelValue> countryList = null;
		List<CountryDTO> countryDetailsList = null;
		try {
			countryDetailsList = countryDAO.getCountryDetail();
			if (CollectionUtils.isNotEmpty(countryDetailsList)) {
				countryList = new ArrayList<>();
				for (CountryDTO country : countryDetailsList) {
					countryList.add(new LabelValue(country.getCountryName(), country.getCountryName()));
				}
			}
		} catch (DataAccessException dae) {
			log.error("Class: BrowseServiceImpl   Method: getAllCountryList() DataAccessException" + dae.getMessage());
		}
		return countryList;
	}

	@Override
	public List<Partner> getPartners(String countryCode, int startCount, int total, String useAWSS3, String cloudFrontUrl) {
		List<Partner> partnersList = null;
		try {
			partnersList = partnerDAO.getPartners(countryCode, startCount, total);

			if (partnersList != null) {
				partnersList.stream().forEach(partner -> {
					if (StringUtils.isNotBlank(partner.getLogo())) {
						partner.setLogo(ScholarStorResourceAccessUtil.getImagePrefixUrl(publisherCode, ImagePathFolderName.PARTNER.getFolderName(), useAWSS3, cloudFrontUrl) + partner.getLogo());
					}
				});
			}

		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getPartners() " + e);
		}
		return partnersList;

	}

	@Override
	public int getPartnerCount(String countryCode) {
		return partnerDAO.getPartnerCount(countryCode);
	}

	@Override
	public List<Recommendation> getRecommendations(boolean featured, boolean abbreviate, String useAWSS3, String cloudFrontUrl) {
		List<Recommendation> recommendations = recommendationDAO.getRecommendations(featured);

		recommendations.stream().forEach(recommendation -> {
			if (abbreviate && StringUtils.isNotBlank(recommendation.getDescription())) {
				recommendation.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(recommendation.getDescription()), 100, ' ', ' ', Constants.ELLIPSIS));
			}

			if (StringUtils.isNotBlank(recommendation.getRecommenderImage())) {
				recommendation.setRecommenderImage(ScholarStorResourceAccessUtil.getImagePrefixUrl(publisherCode, ImagePathFolderName.RECOMMENDATION.getFolderName(), useAWSS3, cloudFrontUrl) + recommendation.getRecommendationId() + "-" + recommendation.getRecommenderImage());
			}
		});

		return recommendations;
	}

	@Override
	public List<String> getEditorRoleList(String typeCode) {
		List<String> editorListData = new LinkedList<>();
		try {
			List<Editor> editors = editorDao.getEditorsByCode(typeCode);
			editorListData = editors.stream().map(p -> p.getEditorType()).distinct().collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getEditorRoleList() " + e);
		}
		return editorListData;
	}

	@Override
	public Map<String, List<PublisherDTO>> getPublisherLocationMap(String publisherCode, String journalCode) {

		Map<String, List<PublisherDTO>> publisherLocationMap = null;
		List<PublisherDTO> publisherLocationList = null;
		try {
			publisherLocationList = iBrowseDao.getPublisherLocationMap(publisherCode,journalCode);
			if (CollectionUtils.isNotEmpty(publisherLocationList)) {
				publisherLocationMap = new LinkedHashMap<>();
				List<PublisherDTO> tempList = null;
				
			
			 for (PublisherDTO pub : publisherLocationList) {
						if (publisherLocationMap.containsKey(pub.getPublisherOfficeType())) {
							tempList = publisherLocationMap.get(pub.getPublisherOfficeType());
							tempList.add(pub);
							publisherLocationMap.put(pub.getPublisherOfficeType(), tempList);
						} else {
							tempList = new ArrayList<>();
							tempList.add(pub);
							publisherLocationMap.put(pub.getPublisherOfficeType(), tempList);
						}
					} 
			
			//	 publisherLocationMap = publisherLocationList.parallelStream().collect(Collectors.groupingBy(PublisherDTO::getPublisherOfficeType));
			}
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getPublisherLocationMap() " + e.getMessage());
		}

		return publisherLocationMap;
	}

	@Override
	public long saveTrackOrder(JournalOrder journalOrder, String trackType) {
		try {
			return iBrowseDao.saveTrackOrder(journalOrder, trackType);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: saveTrackOrder() " + e.getMessage());
			return 0;
		}
	}

	@Override
	public List<CountryDTO> getCountryList() {
		List<CountryDTO> countryDetailsList = null;
		try {
			countryDetailsList = countryDAO.getCountryDetail();
		} catch (DataAccessException dae) {
			log.error("Class: BrowseServiceImpl   Method: getCountryList()" + dae.getMessage());
		}
		return countryDetailsList;
	}

	@Override
	public int saveFreeTrial(FreeTrialDTO freeTrialDTO) {
		try {
			return iBrowseDao.saveFreeTrial(freeTrialDTO);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: saveFreeTrial() " + e.getMessage());
			return 0;
		}
	}

	@Override
	public List<String> getPartnersRegion() {
		List<String> regionCodeList = null;
		try {
			regionCodeList = partnerDAO.getPartnersRegion();
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getPartnersRegion() " + e.getMessage());
		}
		return regionCodeList;
	}

	@Override
	public int saveContactUsTrack(ContactUs contactUs) {
		try {
			return iBrowseDao.saveContactUsTrack(contactUs);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: saveContactUsTrack() " + e);
			return 0;
		}
	}

	@Override
	public PublishedContentDetailDTO getPublisherContentDetail(String publisherCode) {
		PublishedContentDetailDTO contentDetail = new PublishedContentDetailDTO();

		long journalCount = journalDao.getJournalCount();
		contentDetail.setJournalCount(journalCount);

		long bookCount = bookDao.getPublishedBookCount();
		contentDetail.setBookCount(bookCount);

		long videoCount = videoDAO.getVideoCount();
		contentDetail.setVideoCount(videoCount);

		long questionCount = mcqDao.getQuestionCount();
		contentDetail.setQuestionCount(questionCount);
		
		long clinicalCaseCount=caseDao.getCasesCount();
		contentDetail.setClinicalCaseCount(clinicalCaseCount);
		

	    //  Added OSCE count
	    int osceCount = oSCEsDao.getOsceCount(); 
	    contentDetail.setOsceCount(osceCount);

		return contentDetail;
	}

	@Override
	public List<Book> getMARCRecordsbySpeciality(String[] selectedValues) {
		List<Book> bookList = iBrowseDao.getMARCRecordsbySpeciality(selectedValues);

		return bookList;
	}

	@Override
	public int getRecommendationsCount(boolean featured) {
		return recommendationDAO.getRecommendationsCount(featured);
	}

	@Override
	public List<Recommendation> getpaginationRecommendations(int startCount, int total, boolean featured, boolean abbreviate, String useAWSS3, String cloudFrontUrl) {

		List<Recommendation> recommendations = recommendationDAO.getpaginationRecommendations(featured, startCount, total);

		recommendations.stream().forEach(recommendation -> {
			if (abbreviate && StringUtils.isNotBlank(recommendation.getDescription())) {
				recommendation.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(recommendation.getDescription()), 40000, ' ', ' ', Constants.ELLIPSIS));
			}

			if (StringUtils.isNotBlank(recommendation.getRecommenderImage())) {
				recommendation.setRecommenderImage(ScholarStorResourceAccessUtil.getImagePrefixUrl(publisherCode, ImagePathFolderName.RECOMMENDATION.getFolderName(), useAWSS3, cloudFrontUrl) + recommendation.getRecommendationId() + "-" + recommendation.getRecommenderImage());
			}
		});

		return recommendations;

	}

	@Override

	public long getPublisherIdByCode(String publisherCode) {
		return publisherDAO.getPublisherIdByCode(publisherCode);
	}
	
	public String getArticleDoiByArticleId(long articleId) {
		return iBrowseDao.getArticleDoiByArticleId(articleId);
	}
	
	@Override
	public List<Institute> getSelfRegisteredInstitute() {
		List<Institute> SelfRegisteredInstitute =null;
		try {

			SelfRegisteredInstitute = instituteDao.getSelfRegisteredInstitute();

		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getSelfRegisteredInstitute() " + e);
		}
		return SelfRegisteredInstitute;
	}

	@Override
	public String getInstitutenameByInstCode(String insCode) {
		
		String instituteName =null;
		try {

			instituteName = instituteDao.getInstitutenameByInstCode(insCode);

		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getInstitutenameByInstCode() " + e);
		}
		return instituteName;
	}

	@Override
	public String getInstituteIdByInstCode(String insCode) {
		
		String instituteId =null;
		try {

			instituteId = instituteDao.getInstituteIdByInstCode(insCode);

		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getInstituteIdByInstCode() " + e);
		}
		return instituteId;
	}
	@Override
	public List<String> getInstituteAdminMailId(String instCode) {
		List<String> adminMailId =null;
		try {

			adminMailId = instituteDao.getInstituteAdminMailId(instCode);

		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getInstituteAdminMailId() " + e);
		}
		return adminMailId;
	}	
	
	public boolean insertrefrrerDetails(ReferrerDetails referrerDetails) {
		boolean x= false;
		try{
			x=iBrowseDao.insertrefrrerDetails(referrerDetails);
		}catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: insertrefrrerDetails() " + e);
		}
		return x;
	}
	
	public ReferrerDetails getReferrerDetails(String key) {
		ReferrerDetails referrerDetails = null;
		try {
			referrerDetails = iBrowseDao.getReferrerDetails(key);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getEditorDetails() " + e);
		}
		return referrerDetails;
	}

}