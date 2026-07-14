package com.mps.common.service.impl;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.mps.common.model.AuthorDetails;
import com.mps.book.dao.BookDao;
import com.mps.book.model.Book;
import com.mps.book.model.BookResourceBean;
import com.mps.book.model.BookReview;
import com.mps.book.model.Chapter;
import com.mps.book.service.BookService;
import com.mps.book.service.ChapterService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.cases.model.BookCase;
import com.mps.cases.service.CaseService;
import com.mps.common.Constants;
import com.mps.common.dao.IAuthorDao;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.IStrategyDao;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.model.Advertisement;
import com.mps.common.model.AdvertisementDTO;
import com.mps.common.model.Author;
import com.mps.common.model.AuthorNotes;
import com.mps.common.model.GenericArtifact;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.LabelValue;
import com.mps.common.model.Role;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SocialMediaAddThisSearchDTO;
import com.mps.common.model.SocialMediaShare;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.service.AccessControl;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.ICitationService;
import com.mps.common.service.webservice.ISearchService;
import com.mps.common.service.webservice.TopArtifactSearchService;
import com.mps.common.service.webservice.impl.SocialMediaShareServiceImpl;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.S3Detail;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.dao.ArticleReferenceDao;
import com.mps.journal.dao.IArticlePurchaseDAO;
import com.mps.journal.dao.IHighlightedFiguresDao;
import com.mps.journal.dao.ISupplementaryFileInfoDAO;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.dao.VisualDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleFundingData;
import com.mps.journal.model.ArticleRefData;
import com.mps.journal.model.ArticleVersionDTO;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalResourceBean;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.journal.model.VisualAbstract;
import com.mps.journal.service.JournalService;
import com.mps.video.dao.VideoDAO;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;
import com.mps.video.util.VideoResourceUtil;

@Service("contentBrowseService")
public class ContentBrowseServiceImpl implements ContentBrowseService {

	private static final Logger log = LogManager.getLogger(ContentBrowseServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Value("${home.page.url}")
	private String staticUrl;

	@Value("${page.no.of.items}")
	private int mostViewedArticleCount;
	
	@Value("${journal.home.url}")
	private String journalHomeUrl;
	
	@Autowired
	private MemcacheClientImpl memcacheClient;

	@Autowired
	private IBrowseDao iBrowseDao;
	
	@Autowired
	private BookDao bookDAO;

	@Autowired
	private ArticleDao articleDao;

	@Autowired
	private ChapterService chapterService;

	@Autowired
	private BookDao bookDao;

	@Autowired
	private IArticlePurchaseDAO articlePurchaseDAO;

	@Autowired
	private IHighlightedFiguresDao ibrowseHighlightedFiguresDao;

	@Autowired
	private ISearchService searchService;

	@Autowired
	private ISupplementaryFileInfoDAO iSupplementaryFileDao;

	@Autowired
	private TopArtifactSearchService topArtifactSearchService;

	@Autowired
	private SocialMediaShareServiceImpl socialMediaShareService;

	@Autowired
	ArticleReferenceDao articleReferenceDao;

	@Autowired
	private JournalService journalService;

	@Autowired
	private BookService bookService;

	@Autowired
	private ICitationService iCitationService;

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;
	@Autowired
	private IStrategyDao iStrategyDao;

	@Autowired
	private VideoService videoService;
	@Autowired
	private CaseService caseService;

	@Autowired
	private VideoDAO videoDao;

	@Autowired
	private JournalDao journalDao;

	@Autowired
	private IAuthorDao iAuthorDao;
	@Autowired
	private AccessControl accessControl;
	@Autowired
	private InstituteDAO insDao;
	@Autowired
	private ContentBrowseService contentBrowseService;
    @Autowired
	private VisualDao visualDao;
	@SuppressWarnings("unchecked")
	@Override
	public List<Article> getMostViewed(TopArtifactSearchDTO searchDTO, String jCode) {

		List<Article> mostViewedList = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("TopFiveArticles", String.valueOf(searchDTO.hashCode()));
			mostViewedList = (List<Article>) memcacheClient.get(cacheKey);

			if (mostViewedList == null) {
				try {
					List<TopArtifactSearchResult> mostViewedArtifacts = topArtifactSearchService.getSearchResults(searchDTO);
					List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getMergedTopArticles(mostViewedArtifacts, jCode);
					String topArticleDois = ScholarStorUtilities.convertToArticleDOIList(mostViewedArticle);

					if (topArticleDois != null && !topArticleDois.isEmpty()) {
						mostViewedList = articleDao.getArticleDataByDois(topArticleDois, jCode);
						if (mostViewedList != null && !mostViewedList.isEmpty()) {
							if (mostViewedList.size() < mostViewedArticleCount) {
								for (Article article : mostViewedList) {
									article.setAbstractData(ScholarStorUtilities.html2text(article.getAbstractData()));
								}
							} else {
								int count = 0;
								Iterator<Article> itr = mostViewedList.iterator();
								while (itr.hasNext()) {
									Article article = itr.next();
									if (count < mostViewedArticleCount) {
										article.setAbstractData(ScholarStorUtilities.html2text(article.getAbstractData()));
										count++;
									} else {
										itr.remove();
									}
								}
							}
							memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, mostViewedList);
						}
					}
				} catch (Exception e) {
					log.error("Class: ContentBrowseServiceImpl   Method: getMostViewed() " + e);
				}
			}
		} else {
			try {
				List<TopArtifactSearchResult> mostViewedArtifacts = topArtifactSearchService.getSearchResults(searchDTO);
				List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getMergedTopArticles(mostViewedArtifacts, jCode);
				String topArticleDois = ScholarStorUtilities.convertToArticleDOIList(mostViewedArticle);

				if (topArticleDois != null && !topArticleDois.isEmpty()) {
					mostViewedList = articleDao.getArticleDataByDois(topArticleDois, jCode);
					if (mostViewedList != null && !mostViewedList.isEmpty()) {
						if (mostViewedList.size() < mostViewedArticleCount) {
							for (Article article : mostViewedList) {
								article.setAbstractData(ScholarStorUtilities.html2text(article.getAbstractData()));
							}
						} else {

							Iterator<Article> itr = mostViewedList.iterator();
							int count = 0;
							while (itr.hasNext()) {

								Article article = itr.next();
								if (count < mostViewedArticleCount) {
									article.setAbstractData(ScholarStorUtilities.html2text(article.getAbstractData()));
									count++;
								} else {
									itr.remove();
								}
							}
						}
					}
				}
			} catch (Exception e) {
				log.error("Class: ContentBrowseServiceImpl   Method: getMostViewed() " + e);
			}
		}

		return mostViewedList;
	}

	@Override
	public SearchResultResponse getSearchResult(HttpServletRequest request, SearchDTO searchDTO, String publisherCode, String useAWSS3, String cloudFrontUrl) {

		// Getting article Content Bundle List
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		//		List<Subscription> articleContentBundleList = sto.getSubscriptions();

		// Article List From Solr
		SearchResultResponse searchResultResp = searchService.getSearchResults(request, searchDTO);

		List<SearchResultDTO> searchResultDTOs = searchResultResp.getRes();

		// Comma separated DOI's Of All Article
		String commaSeparatedDOis = ScholarStorUtilities.convertToArticleDOIs(searchResultDTOs);

		// Article List By DOI
		List<Article> articleList = null;
		List<Chapter> chapterList = null;
		List<Book> bookList = null;
		List<Journal> journalList = null;
		List<Video> videoList = null;
		List<BookCase> bookCaseList = null;

		List<String> subscribedJournalsList = new ArrayList<String>();
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (sto != null && sto.getUser().getCustomerType().equalsIgnoreCase("JAYPEE")) {
						if (Constants.READER_ROLE.equals(role.getRoleCode())) {
							subscribedJournalsList = journalService.getJournalSubscriptionList(sto.getUser().getUserId());
							break;
						}
					} else if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}
						break;
					}
				}

			}
		}
				if (sto != null && sto.getUser() != null) {
					if(sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
						subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
					}else if(sto != null && (sto.getUser()!= null) ) {
						Set<Role> roles = sto.getUser().getRoles();
						if (CollectionUtils.isEmpty(roles)) {
							for (Role role : roles) {
							if (Constants.ROLE_INSR.equals(role.getRoleCode()))
						subscribedJournalsList = journalService.getJournalSubscriptionList(sto.getUser().getUserId());
					}
						}
					}
				} else if (sto != null &&  !sto.getInstitutes().isEmpty()) {
					subscribedJournalsList = journalService.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
				}
				
			//SCHOLARSTOR-1115 end
				
		
		if (StringUtils.isNotEmpty(commaSeparatedDOis)) {
			articleList = getArticleByArticleId(commaSeparatedDOis);
			chapterList = chapterService.getChapterByChapterDOI(commaSeparatedDOis);
			journalList = journalService.getJournalDetailsByJournalCodesAndType(commaSeparatedDOis);
			bookList = bookService.getBookDetailsByIsbn(commaSeparatedDOis);
			videoList = videoService.getVideoDetailsById(commaSeparatedDOis);
			bookCaseList = caseService.getCaseDetailsById(commaSeparatedDOis);
			try {
				bookList.stream().forEach(bookReviewType -> {
				String bReviewType = bookDAO.getBookReview(bookReviewType.getBookId());
				bookReviewType.setReviewType(bReviewType);
			});
			} catch (Exception e) {
				log.info(e);
			}
		}
		SearchResultDTO searchResultDTO;
		if (searchResultDTOs != null) {
			Iterator<SearchResultDTO> searchResultItr = searchResultDTOs.iterator();
			while (searchResultItr.hasNext()) {
				searchResultDTO = searchResultItr.next();
				String journalFlag = (String) request.getAttribute("journalFlag");
				String jCode = (String) request.getAttribute("jCode");
				String absData = ScholarStorUtilities.html2text(searchResultDTO.getDescription());
				if (CollectionUtils.isNotEmpty(articleList)) {
					for (Article article : articleList) {
						if (article.getArticleDoi().equalsIgnoreCase(searchResultDTO.getId())) {

						if (sto != null && !sto.isReferrelVal()) {
							long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;
								String institutionId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

								Long instituteId = 0L;
								if (StringUtils.isNotBlank(institutionId) && !"0".equals(institutionId)) {
									instituteId = Long.valueOf(institutionId);
								}

								if (userId != 0) {
									instituteId = insDao.getSiteIdByInstituteAdmin(userId);
								}
								if (instituteId != 0 || userId != 0) {
								if (instituteId != 0) {

										if (!CollectionUtils.isEmpty(sto.getSubscriptions())) {
											for (Subscription subscribedContent : sto.getSubscriptions()) {
												if (subscribedContent.getJournalCode().equals(searchResultDTO.getDocumentCode())) {
													searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);

												}
											}
										}
										searchResultDTO.setArticleAccessUrl("doi/"+searchResultDTO.getDocumentCode()+"/pdf/" + searchResultDTO.getId());

									}

									if (userId != 0) {
										if (sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
											searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
											searchResultDTO.setArticleAccessUrl("doi/"+searchResultDTO.getDocumentCode()+"/pdf/" + searchResultDTO.getId());
										} else {
											int count = articlePurchaseDAO.getExistenceArticlePurchase(article.getArticleDoi(), userId);
											if (count != 0) {
												searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);

											}
											searchResultDTO.setArticleAccessUrl("doi/pdf"+ "/" +searchResultDTO.getDocumentCode()+"/"+"article"+"/"+ searchResultDTO.getId());
											//searchResultDTO.setArticleAccessUrl("doi/pdf/" + searchResultDTO.getId());
										}

									}
								}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
								}else {
									searchResultDTO.setAccessType(searchResultDTO.getAccessType());
									if (!StringUtils.isEmpty(jCode) || !StringUtils.isEmpty(journalFlag) ) {
										searchResultDTO.setParentAccessUrl(article.getJournalUrl() + "/" + "journalDetails" + "/" + searchResultDTO.getDocumentCode());
										searchResultDTO.setArticleAccessUrl(article.getJournalUrl()  + "doi/"+searchResultDTO.getDocumentCode()+"/pdf/" + searchResultDTO.getId());
									} else {

										searchResultDTO.setParentAccessUrl(article.getJournalUrl() + "/" + "browseJournal" + "/" + searchResultDTO.getDocumentCode());
										if (sto != null && sto.getUser() != null ){
											searchResultDTO.setArticleAccessUrl("doi/pdf"+ "/" +searchResultDTO.getDocumentCode()+"/"+"article"+"/"+ searchResultDTO.getId());	
										}else {
											searchResultDTO.setArticleAccessUrl("/" + "browseLockedJournal" + "/" + searchResultDTO.getDocumentCode()+"/article/"+article.getArticleId());
										}
										//searchResultDTO.setArticleAccessUrl("doi/pdf"+ "/" +searchResultDTO.getDocumentCode()+"/"+"article"+"/"+ searchResultDTO.getId());
										
										//searchResultDTO.setArticleAccessUrl("/" + "jov" + "/" + searchResultDTO.getDocumentCode());
										//searchResultDTO.setArticleAccessUrl("/" + "browseJournal" + "/" + searchResultDTO.getDocumentCode());
									}

								}

							}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
							}
							String journalUrl = request.getParameter("abstractArticle");
							String jpdUrl = request.getParameter("jpdAbstractArticle");
						
							if(jpdUrl!=null && jpdUrl.equalsIgnoreCase("jpdAbstractArticle")) {
								searchResultDTO.setParentAccessUrl("/" + "browseJournal" + "/" + searchResultDTO.getDocumentCode());
							}else if(journalUrl!=null && journalUrl.equalsIgnoreCase("abstractArticle")) {
								searchResultDTO.setParentAccessUrl(article.getJournalUrl() + "/" + "journalDetails" + "/" + searchResultDTO.getDocumentCode());
							}else {
							//searchResultDTO.setParentAccessUrl(article.getJournalUrl() + "/" + "journalDetails" + "/" + searchResultDTO.getDocumentCode());
							if (!StringUtils.isEmpty(jCode) || !StringUtils.isEmpty(journalFlag) ) {
								searchResultDTO.setParentAccessUrl(article.getJournalUrl() + "/" + "journalDetails" + "/" + searchResultDTO.getDocumentCode());
								searchResultDTO.setArticleAccessUrl(article.getJournalUrl() + "/" + "doi/"+searchResultDTO.getDocumentCode()+"/pdf/" + searchResultDTO.getId());

							} else {

								if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
									searchResultDTO.setParentAccessUrl("/" + "ciplaBrowseJournal" + "/" + searchResultDTO.getDocumentCode());
								} else {
									searchResultDTO.setParentAccessUrl("/" + "browseJournal" + "/" + searchResultDTO.getDocumentCode());
								}
								//searchResultDTO.setParentAccessUrl("/" + "jov" + "/" + searchResultDTO.getDocumentCode());
								
							}
							}
							//	searchResultDTO.setParentAccessUrl("/" + "jov" + "/" + searchResultDTO.getDocumentCode());
							if (StringUtils.isNotEmpty(article.getAbstractData()) && !"0".equals(article.getAbstractData())) {
								absData = ScholarStorUtilities.html2text(article.getAbstractData());
								//searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));
							}
							searchResultDTO.setIsbn(searchResultDTO.getIssn());

						//	searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

							if (StringUtils.isNotEmpty(searchResultDTO.getAopDate())) {
								searchResultDTO.setAopDate(LocalDateUtil.formatPartialDate(searchResultDTO.getAopDate().replace("T00:00:00Z", "")));
							}
							if (StringUtils.isNotEmpty(searchResultDTO.getOnlinePubDate())) {
								searchResultDTO.setOnlinePubDate(LocalDateUtil.formatPartialDate(searchResultDTO.getOnlinePubDate().replace("T00:00:00Z", "")));
							}
							if (StringUtils.isNotEmpty(searchResultDTO.getPrintPubDate())) {
								searchResultDTO.setPrintPubDate(LocalDateUtil.formatPartialDate(searchResultDTO.getPrintPubDate().replace("T00:00:00Z", "")));
							}

							searchResultDTO.setArticleId(article.getArticleId());

							if(searchResultDTO.getDocumentCode() !=null && CollectionUtils.isNotEmpty(subscribedJournalsList) && subscribedJournalsList.contains(searchResultDTO.getDocumentCode())) {
								searchResultDTO.setJournalSubscription("true");
							}else {
								searchResultDTO.setJournalSubscription("false");
							}
							String abstractArticle = request.getParameter("abstractArticle");
							if(abstractArticle!=null && (abstractArticle.equalsIgnoreCase("abstractArticle"))) {
							searchResultDTO.setArticleCitation(ScholarStorUtilities.html2text(iCitationService.generateArticleCitation(article.getArticleId(), "Text")));
							}
							break;
						}
					}
				}
				if (CollectionUtils.isNotEmpty(chapterList)) {

					for (Chapter chapter : chapterList) {
						if (chapter.getChapterDoi().equals(searchResultDTO.getId())) {

							if (sto != null && !sto.isReferrelVal()) {
								long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;

								String institutionId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

								Long instituteId = 0L;
								if (StringUtils.isNotBlank(institutionId) && !"0".equals(institutionId)) {
									instituteId = Long.valueOf(institutionId);
								}

								else {
									if (userId != 0) {
										instituteId = insDao.getSiteIdByInstituteAdmin(userId);
									}
								}

								if (instituteId != 0) {

									int count = subscriptionDaoImpl.getBookPurchaseCount(chapter.getBookId(), instituteId);
									if (count != 0) {
										chapterList.forEach(a -> a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED));
									} else {
										List<Long> chapterPurchaseList = subscriptionDaoImpl.getChapterPurchaseList(chapter.getBookId(), instituteId);
										if (CollectionUtils.isNotEmpty(chapterPurchaseList)) {
											chapterList.forEach(a -> {
												if (chapterPurchaseList.contains(a.getChapterId())) {
													a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
												}
											});
										}
									}
								}

								if (userId != 0) {

									if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
										chapterList.forEach(a -> a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED));
									} else {

										int count = subscriptionDaoImpl.getUserBookPurchaseCount(chapter.getBookId(), userId);
										if (count != 0) {
											chapterList.forEach(a -> a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED));
										} else {
											List<Long> chapterPurchaseList = subscriptionDaoImpl.getUserChapterPurchaseList(chapter.getBookId(), userId);
											if (CollectionUtils.isNotEmpty(chapterPurchaseList)) {
												chapterList.forEach(a -> {
													if (chapterPurchaseList.contains(a.getChapterId())) {
														a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
													}
												});
											}
										}
									}
								}

								else {
									searchResultDTO.setAccessType(chapter.getChapterAccessType());
								}

							}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								chapterList.forEach(a -> a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED));
							}
							searchResultDTO.setIsbn(searchResultDTO.getDocumentCode());
							searchResultDTO.setAccessType(chapter.getChapterAccessType());
							searchResultDTO.setTitle(chapter.getTitle());
							if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
								searchResultDTO.setArticleAccessUrl("ciplaEReader" + "/" + "chapter" + "/" + searchResultDTO.getDocumentCode() + "/" + chapter.getFileNamePrefix());
								searchResultDTO.setParentAccessUrl("ciplaBooks" + "/" + searchResultDTO.getDocumentCode());
							} else {
								searchResultDTO.setArticleAccessUrl("eReader" + "/" + "chapter" + "/" + searchResultDTO.getDocumentCode() + "/" + chapter.getFileNamePrefix());
								searchResultDTO.setParentAccessUrl("book" + "/" + searchResultDTO.getDocumentCode());
							}
							searchResultDTO.setEdition("Edition : " + searchResultDTO.getIssue());
							searchResultDTO.setMainTitle(searchResultDTO.getMainTitle());
							searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

							break;
						}
					}

				}

				if (CollectionUtils.isNotEmpty(journalList)) {

					for (Journal journal : journalList) {
						if (journal.getJournalCode().equals(searchResultDTO.getId())) {

							if (sto != null && sto.getUser() != null) {
								long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;

								String institutionId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

								Long instituteId = 0L;
								if (StringUtils.isNotBlank(institutionId) && !"0".equals(institutionId)) {
									instituteId = Long.valueOf(institutionId);
								}

								else if (userId != 0) {
									instituteId = insDao.getSiteIdByInstituteAdmin(userId);
								}

								if (instituteId != 0) {
									if (!CollectionUtils.isEmpty(sto.getSubscriptions())) {
										for (Subscription subscribedContent : sto.getSubscriptions()) {
											if (subscribedContent.getJournalCode().equals(journal.getJournalCode())) {
												searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
											}
										}
									}

								}

								if (userId != 0) {
									if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									} else {
										int count = articlePurchaseDAO.getJournalPurchaseDetail(journal.getJournalCode(), userId);
										if (count != 0) {
											searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
										}
									}
								} else {
									searchResultDTO.setAccessType(searchResultDTO.getAccessType());
								}

							}else if(sto != null && sto.getUser() == null && sto.getInstitutes().isEmpty() && sto.isReferrelVal()) {
								journal.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
							}
							searchResultDTO.setIsbn(searchResultDTO.getIssn());
							searchResultDTO.setTitle(journal.getJournalTitle());
							if (!StringUtils.isEmpty(jCode) || !StringUtils.isEmpty(journalFlag)) {
							if (journal.getJournalUrl() != null) {
									searchResultDTO.setArticleAccessUrl(journal.getJournalUrl() + "/" + "journalDetails" + "/" + searchResultDTO.getDocumentCode());
							} else {
									searchResultDTO.setArticleAccessUrl("journalDetails" + "/" + searchResultDTO.getDocumentCode());
								}
							}

							else {

								if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
									searchResultDTO.setArticleAccessUrl("/" + "ciplaBrowseJournal" + "/" + searchResultDTO.getDocumentCode());
								} else {
									searchResultDTO.setArticleAccessUrl("/" + "browseJournal" + "/" + searchResultDTO.getDocumentCode());
								}
								
							}
							/*if (journal.getJournalUrl() != null) {
								searchResultDTO.setArticleAccessUrl(journal.getJournalUrl() + "/" + "journalDetails" + "/" + searchResultDTO.getDocumentCode());
							} else {
								searchResultDTO.setArticleAccessUrl("journalDetails" + "/" + searchResultDTO.getDocumentCode());
							}*/
							searchResultDTO.setMainTitle("");

							searchResultDTO.setAccessType(journal.getAccessType());
							searchResultDTO.setLogo(journal.getJournalLogo());
							if (StringUtils.isNotEmpty(journal.getJournalLogo())) {
								searchResultDTO.setLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journal, useAWSS3, cloudFrontUrl));
							}
							searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

							if(searchResultDTO.getDocumentCode() !=null && CollectionUtils.isNotEmpty(subscribedJournalsList) && subscribedJournalsList.contains(searchResultDTO.getDocumentCode())) {
								searchResultDTO.setJournalSubscription("true");
							}else {
								searchResultDTO.setJournalSubscription("false");
							}
							
							break;
						}

					}
				}

				if (CollectionUtils.isNotEmpty(bookList)) {

					for (Book book : bookList) {

						if (book.getIsbn().equals(searchResultDTO.getId())) {
							
							if (StringUtils.isNotBlank(book.getReviewType())) {
							searchResultDTO.setReviewType(book.getReviewType());
							}
							if (sto != null && !sto.isReferrelVal()) {
								long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;

								String institutionId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

								Long instituteId = 0L;
								if (StringUtils.isNotBlank(institutionId) && !"0".equals(institutionId)) {
									instituteId = Long.valueOf(institutionId);
								}

								else if (userId != 0) {
									instituteId = insDao.getSiteIdByInstituteAdmin(userId);
								}

								if (instituteId != 0) {
									int count = subscriptionDaoImpl.getBookPurchaseCount(book.getBookId(), instituteId);
									if (count != 0) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								}

								if (userId != 0) {
									if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									} else {
										int count = subscriptionDaoImpl.getUserBookPurchaseCount(book.getBookId(), userId);
										if (count != 0) {
											searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
										}
									}
								} else {
									searchResultDTO.setAccessType(searchResultDTO.getAccessType());
								}

							}else if(sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);	
							}

							if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
								searchResultDTO.setArticleAccessUrl("ciplaBooks" + "/" + searchResultDTO.getDocumentCode());
							} else {
								searchResultDTO.setArticleAccessUrl("book" + "/" + searchResultDTO.getDocumentCode());
							}
							if (searchResultDTO.getDocumentType().equalsIgnoreCase("VideoAtlas")) {
								if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
									searchResultDTO.setArticleAccessUrl("ciplaVideoAtlasDetail" + "/" + searchResultDTO.getDocumentCode());
								} else {
									searchResultDTO.setArticleAccessUrl("videoAtlas" + "/" + searchResultDTO.getDocumentCode());
								}
								searchResultDTO.setDocumentType(Constants.INFO_TYPE_VIDEOATLAS);

							}
							searchResultDTO.setIsbn(searchResultDTO.getDocumentCode());
							searchResultDTO.setMainTitle("");
							searchResultDTO.setEdition("Edition : " + book.getEdition());
							if (StringUtils.isNotBlank(book.getBookTitle())) {
								searchResultDTO.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(book.getBookTitle().replaceAll("\\\\", ""), 300, ' ', ' ', Constants.ELLIPSIS));
							}
							if (StringUtils.isNotBlank(book.getBookLogo())) {
								searchResultDTO.setLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
							}
							searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));
							break;
						}

					}
				}

				if (CollectionUtils.isNotEmpty(videoList)) {

					for (Video video : videoList) {

						if (video.getVideoId().toString().equals(searchResultDTO.getId())) {
							List<BookResourceBean> bookDetail = iStrategyDao.getStrategyByIsbn(video.getIsbn());
							List<JournalResourceBean> journalDetail = iStrategyDao.getStrategyByjCode(video.getIsbn());
							if (sto != null && !sto.isReferrelVal()) {
								long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;

								String institutionId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

								Long instituteId = 0L;
								if (StringUtils.isNotBlank(institutionId) && !"0".equals(institutionId)) {
									instituteId = Long.valueOf(institutionId);
								}

								else if (userId != 0) {
									instituteId = insDao.getSiteIdByInstituteAdmin(userId);
								}

								if (instituteId != 0) {
									if (!bookDetail.isEmpty()) {

										int count = subscriptionDaoImpl.getBookPurchaseCount(bookDetail.get(0).getBookId(), instituteId);
										if (count != 0) {
											searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
										}
									}
								}

								if (userId != 0) {

									if (!bookDetail.isEmpty()) {
										if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
											searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
										} else {
											int count = subscriptionDaoImpl.getUserBookPurchaseCount(bookDetail.get(0).getBookId(), userId);
											if (count != 0) {
												searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
											}
										}
									}
								} else {
									searchResultDTO.setAccessType(searchResultDTO.getAccessType());
								}

							}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
							} 
							searchResultDTO.setTitle(searchResultDTO.getTitle());
							if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
								searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									//searchResultDTO.setArticleAccessUrl("ciplaJournalVideo" + "/" + searchResultDTO.getDocumentCode() + "/" + searchResultDTO.getId());
								if ((!CollectionUtils.isEmpty(bookDetail)) && bookDetail.get(0).getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
									searchResultDTO.setParentAccessUrl("ciplaVideoAtlasDetail" + "/" + searchResultDTO.getDocumentCode());
									searchResultDTO.setArticleAccessUrl("ciplaVideo" + "/" + searchResultDTO.getDocumentCode() + "/" + searchResultDTO.getId());
								} 
								else if ((!CollectionUtils.isEmpty(journalDetail)) && journalDetail.get(0).getContentType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
									searchResultDTO.setParentAccessUrl("ciplaBrowseJournal" + "/" + searchResultDTO.getDocumentCode());
									searchResultDTO.setArticleAccessUrl("ciplaJournalVideo" + "/" + searchResultDTO.getDocumentCode() + "/" + searchResultDTO.getId());
								}
								else {
									searchResultDTO.setParentAccessUrl("ciplaBooks" + "/" + searchResultDTO.getDocumentCode());
									searchResultDTO.setArticleAccessUrl("ciplaVideo" + "/" + searchResultDTO.getDocumentCode() + "/" + searchResultDTO.getId());
								}

							} else {
								
								
								if ((!CollectionUtils.isEmpty(bookDetail)) && bookDetail.get(0).getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
									searchResultDTO.setParentAccessUrl("videoAtlas" + "/" + searchResultDTO.getDocumentCode());
								}
								else if ((!CollectionUtils.isEmpty(journalDetail)) && journalDetail.get(0).getContentType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
									searchResultDTO.setParentAccessUrl("browseJournal" + "/" + searchResultDTO.getDocumentCode());
								}
								else {
									searchResultDTO.setParentAccessUrl("book" + "/" + searchResultDTO.getDocumentCode());
								}
								if ((!CollectionUtils.isEmpty(journalDetail)) && journalDetail.get(0).getContentType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
									if (!StringUtils.isEmpty(jCode) || !StringUtils.isEmpty(journalFlag) ) {
										searchResultDTO.setParentAccessUrl(video.getMainTitleUrl() + "/journalDetails" + "/" + searchResultDTO.getDocumentCode());
										searchResultDTO.setArticleAccessUrl(video.getMainTitleUrl() + "/journalVideo" + "/" + searchResultDTO.getDocumentCode() + "/" + searchResultDTO.getId());
									} else {
										searchResultDTO.setArticleAccessUrl("lockedJournalVideo" + "/" + searchResultDTO.getDocumentCode() + "/" + searchResultDTO.getId());
									}
									
									
								} else {
									searchResultDTO.setArticleAccessUrl("video" + "/" + searchResultDTO.getDocumentCode() + "/" + searchResultDTO.getId());
								}
							}
							//searchResultDTO.setIsbn(searchResultDTO.getDocumentCode());
							if (!bookDetail.isEmpty()) {

								searchResultDTO.setMainTitle(bookDetail.get(0).getBookTitle());
							}
							//	searchResultDTO.setEdition("Edition : " + book.getEdition());
							//searchResultDTO.setAccessType(book.getAccessType());

							/*if (book.getBookLogo() != null) {
								searchResultDTO.setLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
							}*/

							searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));
							

							if(searchResultDTO.getDocumentCode() !=null && CollectionUtils.isNotEmpty(subscribedJournalsList) && subscribedJournalsList.contains(searchResultDTO.getDocumentCode())) {
								searchResultDTO.setJournalSubscription("true");
							}else {
								searchResultDTO.setJournalSubscription("false");
							}
							
							break;
						}

					}

				}
				if (CollectionUtils.isNotEmpty(bookCaseList)) {

					for (BookCase bookCase : bookCaseList) {
						if ((searchResultDTO.getDocumentType().equalsIgnoreCase("Bookcase"))&&(searchResultDTO.getId().equals(bookCase.getFileName()+"-"+(bookCase.getCaseId().toString())))) {
						List<BookResourceBean> bookDetail = iStrategyDao.getStrategyByIsbn(bookCase.getIsbn());
						if (sto != null && !sto.isReferrelVal()) {
							long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;

								String institutionId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

								Long instituteId = 0L;
								if (StringUtils.isNotBlank(institutionId) && !"0".equals(institutionId)) {
									instituteId = Long.valueOf(institutionId);
								}

								else if (userId != 0) {
									instituteId = insDao.getSiteIdByInstituteAdmin(userId);
								}

								if (instituteId != 0) {
								if (!bookDetail.isEmpty()) {

										int count = subscriptionDaoImpl.getBookPurchaseCount(bookDetail.get(0).getBookId(), instituteId);
									if (count != 0) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								}
							}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
							}

							if (userId != 0) {

								if (!bookDetail.isEmpty()) {
									if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									} else {
										int count = subscriptionDaoImpl.getUserBookPurchaseCount(bookDetail.get(0).getBookId(), userId);
										if (count != 0) {
											searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
										}
									}
								}
							}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
							}

						}
						searchResultDTO.setTitle(searchResultDTO.getTitle());
							//searchResultDTO.setIsbn(searchResultDTO.getDocumentCode());
						if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
							searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
								searchResultDTO.setArticleAccessUrl("ciplaCaseDetail" + "/" + searchResultDTO.getDocumentCode() + "/" + bookCase.getCaseId() + "/" + bookCase.getBookId());
							searchResultDTO.setParentAccessUrl("ciplaBooks" + "/" + searchResultDTO.getDocumentCode());
						} else {
								searchResultDTO.setArticleAccessUrl("caseDetail" + "/" + searchResultDTO.getDocumentCode() + "/" + bookCase.getCaseId() + "/" + bookCase.getBookId());
							searchResultDTO.setParentAccessUrl("book" + "/" + searchResultDTO.getDocumentCode());
						}

						if (!bookDetail.isEmpty()) {

							searchResultDTO.setMainTitle(bookDetail.get(0).getBookTitle());
						}
						//	searchResultDTO.setEdition("Edition : " + book.getEdition());
						//searchResultDTO.setAccessType(book.getAccessType());

						/*if (book.getBookLogo() != null) {
							searchResultDTO.setLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
						}*/

						searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));
						break;
					}
					}
				}

			}
		}
		searchResultResp.setRes(searchResultDTOs);
		return searchResultResp;
	}

	@Override
	public List<Article> getRelatedContentResult(String[] keywords, String doi, int limit) {
		int i = 0;
		List<Article> relatedArticles = null;
		List<Article> relatedArticleList = new ArrayList<>();
		if (StringUtils.isNoneEmpty(keywords)) {
			relatedArticles = articleDao.getRelatedArticleByKeywords(keywords, doi, limit);
		}

		if (relatedArticles != null && !relatedArticles.isEmpty()) {
			for (Article article : relatedArticles) {
				if (i < limit && !doi.equals(article.getArticleDoi())) {
					relatedArticleList.add(article);
					i++;
				}
			}
		}

		return relatedArticles;
	}

	@Override
	public List<Article> getArticleByArticleId(String articledoi) {
		List<Article> articles = null;
		try {

			StringBuffer articleOnlyDois = new StringBuffer();
			String[] article = articledoi.split(",");

			for (String s : article) {
				log.info(s);
				String[] type = s.split("type:");
				if (type[1].equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
					articleOnlyDois.append(type[0]);
					articleOnlyDois.append(",");
				}

			}

			articles = articleDao.getSearchArticleDataByDoi(articleOnlyDois.toString());
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getArticleByArticleId() " + e);

		}
		return articles;
	}
	
	// jayp -128
	@Override
	public int getArticleId(String articledoi) {
		Object articles = null;
		try {
			System.out.println("Article Doi");
String ArtDoi=articledoi;
			/*StringBuffer articleOnlyDois = new StringBuffer();
			String[] article = articledoi.split(",");

			for (String s : article) {
				log.info(s);
				String[] type = s.split("type:");
				if (type[1].equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
					articleOnlyDois.append(type[0]);
					articleOnlyDois.append(",");
				}

			}*/

			articles = articleDao.getArticleId(ArtDoi);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getArticleByArticleId() " + e);

		}
		return (int) articles;
	}

	@Override
	public List<GenericArtifact> getRecentJournalArtifactsByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName,SessionTrackingObject sto) {
		List<GenericArtifact> recentJournalArtifacts = new ArrayList<>();
		List<GenericArtifact> finalFeaturedArtifactList = new ArrayList<>();
		try {
			List<Journal> recentfeaturedJournals = journalService.getRecentJournalByPubCode(publisherCode, featured, count, useAWSS3, cloudfrontURL, catagoryName, sto);
			int featuredJournalCount = recentfeaturedJournals.size();
			int createdJournalCountExceptFBook= 12-featuredJournalCount;
			if(createdJournalCountExceptFBook >0) {
				List<Journal> recentcreatedJournals = journalService.getRecentJournalByPubCode(publisherCode, false, createdJournalCountExceptFBook, useAWSS3, cloudfrontURL, catagoryName, sto);
				recentfeaturedJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentJournalArtifacts));
				recentcreatedJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentJournalArtifacts));
			}else {
			recentfeaturedJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentJournalArtifacts));
			}
			finalFeaturedArtifactList = recentJournalArtifacts.stream().collect(Collectors.toList());
			Set<GenericArtifact> hashSet = new LinkedHashSet(finalFeaturedArtifactList);
			finalFeaturedArtifactList = new ArrayList(hashSet);
		} catch (Exception e) {
			log.error("ContentBrowseServiceImpl.getRecentJournalArtifactsByPubCode() : " + e);
		}
		return finalFeaturedArtifactList;
	}

	@Override
	public List<GenericArtifact> getRecentBookArtifactsByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName, SessionTrackingObject sto) {
		List<GenericArtifact> recentBookArtifacts = new ArrayList<>();
		List<GenericArtifact> finalFeaturedArtifactList = new ArrayList<>();
		try {

			List<Book> recentfeatureBooks = bookService.getRecentBookByPubCode(publisherCode, featured, count, useAWSS3, cloudfrontURL, catagoryName, sto);
			
			int featuredBookCount = recentfeatureBooks.size();
			int createdBookCountExceptFBook= 12-featuredBookCount;
			if(createdBookCountExceptFBook >0) {
			List<Book> recentCreatedBooks = bookService.getRecentBookByPubCode(publisherCode, false, createdBookCountExceptFBook, useAWSS3, cloudfrontURL, catagoryName, sto);
			recentfeatureBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentBookArtifacts));
			recentCreatedBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(()->recentBookArtifacts));
			}else {
				recentfeatureBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentBookArtifacts));
			}
			finalFeaturedArtifactList = recentBookArtifacts.stream().collect(Collectors.toList());
			Set<GenericArtifact> hashSet = new LinkedHashSet(finalFeaturedArtifactList);
			finalFeaturedArtifactList = new ArrayList(hashSet);
		} catch (Exception e) {
			log.error("ContentBrowseServiceImpl.getRecentBookArtifactsByPubCode() : " + e);
		}
		return finalFeaturedArtifactList;
	}

	/*
	 * Function to get recent or featured artifact.
	 * featured parameter is used to indicate whether recent or featured content are returned by this method.
	 */
	@Override
	public List<GenericArtifact> getRecentArtifactsByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName,SessionTrackingObject sto) {
		List<GenericArtifact> recentArtifactList = new ArrayList<>();
		List<GenericArtifact> finalRecentArtifactList = new ArrayList<>();
		try {
			List<GenericArtifact> recentJournalArtifactList = getRecentJournalArtifactsByPubCode(publisherCode, featured, count, useAWSS3, cloudfrontURL, catagoryName,sto);
			recentArtifactList.addAll(recentJournalArtifactList);

			List<GenericArtifact> recentBookArtifactList = getRecentJournalArtifactsByPubCode(publisherCode, featured, count, useAWSS3, cloudfrontURL, catagoryName, sto);
			recentArtifactList.addAll(recentBookArtifactList);

			if (count != 0) {
				finalRecentArtifactList = recentArtifactList.stream().limit(count).collect(Collectors.toList());
			} else {
				finalRecentArtifactList = recentArtifactList;
			}

		} catch (Exception e) {
			log.error("ContentBrowseServiceImpl.getRecentArtifactsByPubCode() : " + e);
		}
		return finalRecentArtifactList;
	}

	@Override
	public List<GenericArtifact> getMostViewedArtifactsByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL) {
		List<GenericArtifact> recentArtifactList = new ArrayList<>();
		List<GenericArtifact> finalRecentArtifactList = new ArrayList<>();
		try {
			List<Journal> mostViewedJournals = journalService.getMostViewedJournalByPubCode(publisherCode, count, useAWSS3, cloudfrontURL);
			if (CollectionUtils.isNotEmpty(mostViewedJournals)) {
				mostViewedJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			List<Book> mostViewedBooks = bookService.getMostViewedBookByPubCode(publisherCode, count, useAWSS3, cloudfrontURL);
			if (CollectionUtils.isNotEmpty(mostViewedBooks)) {
				mostViewedBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			List<Book> mostViewedAtlas = videoService.getMostViewedVideoAtlasByPubCode(publisherCode, count, useAWSS3, cloudfrontURL);
			if (CollectionUtils.isNotEmpty(mostViewedAtlas)) {
				mostViewedAtlas.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			if (count != 0) {
				finalRecentArtifactList = recentArtifactList.stream().limit(count).collect(Collectors.toList());
			} else {
				finalRecentArtifactList = recentArtifactList;
			}

		} catch (Exception e) {
			log.error("BrowseServiceImpl.getRecentArtifactsByPubCode() : " + e);
		}
		return finalRecentArtifactList;

	}

	@Override
	public HighlightedFigure getHighlightedFigure(String doi) {
		HighlightedFigure highlightedFig = null;
		try {
			List<HighlightedFigure> highlightList = ibrowseHighlightedFiguresDao.getHighlightedFigure(doi, 1);
			if (CollectionUtils.isNotEmpty(highlightList)) {
				highlightedFig = highlightList.get(0);
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getHighlightedFigure() " + e);
		}
		return highlightedFig;
	}
	
	@Override
	public List<HighlightedFigure> highlightedFigureFolderPath(List<String> doi) {
		HighlightedFigure highlightedFigg = null;
		List<HighlightedFigure> highlightListFP =null;
		try {
			highlightListFP = ibrowseHighlightedFiguresDao.highlightedFigureFolderPath(doi);
			
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: highlightedFigureFolderPath() " + e);
		}
		return  highlightListFP;
	}

	@Override
	public List<HighlightedFigure> getHighlightedFigures(String doi) {
		List<HighlightedFigure> highlightList = null;
		try {
			highlightList = ibrowseHighlightedFiguresDao.getHighlightedFigureForArticle(doi, 0);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getHighlightedFigures() " + e);
		}
		return highlightList;
	}

	@Override
	public List<Article> getFeaturedArticles(Integer limit) {
		return articleDao.getFeaturedArticles(limit);

	}

	@Override
	public List<Article> getFeaturedArticlesByJournalId(Long journalId, Integer limit) {
		List<Article> featuredArticlesByJournalList = null;
		try {
			featuredArticlesByJournalList = articleDao.getFeaturedArticlesByJournalId(journalId, limit);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getFeaturedArticlesByJournalId() " + e);
		}
		return featuredArticlesByJournalList;
	}

	@Override
	public List<SupplementaryFileInformation> getArticleSuppFileInformation(Long articleId) {
		List<SupplementaryFileInformation> suppFileinfoList = null;
		try {
			suppFileinfoList = iSupplementaryFileDao.getArticleSuppFileInformation(articleId);
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getArticleSuppFileInformation:" + e);
		}
		return suppFileinfoList;
	}

	@Override
	public int getArticleCustomData(Long articleId) {
		int artCustomListCount = 0;
		try {
			//			artCustomList = articleDao.getArticleCustomInformation(articleId);
			artCustomListCount = articleDao.getArticleCustomInformationCount(articleId);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getArticleCustomData() " + e);
		}
		return artCustomListCount;
	}

	@Override
	public List<Author> getCorrespAuthor(Long articleId) {
		List<Author> correspAuthorList = null;
		try {
			correspAuthorList = iBrowseDao.getCorrespAuthor(articleId);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getCorrespAuthor() " + e);
		}
		return correspAuthorList;
	}

	@Override
	public List<Author> getAuthorDetails(String articleId) {
		List<Author> authorDetails = null;
		try {
			authorDetails = iBrowseDao.getAuthorDetails(articleId);
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getAuthorDetails:" + e);
		}
		return authorDetails;
	}

	@Override
	public Article getArticleDetails(Long articleId) {
		Article articles = null;
		try {
			articles = articleDao.getArticleDetails(articleId);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getArticleDetails() " + e);

		}
		return articles;
	}

	@Override
	public List<ArticleRefData> getArticleReferenceDataByArticleId(Long articleId) {
		List<ArticleRefData> articleReferenceDataList = null;
		try {
			articleReferenceDataList = articleReferenceDao.getArticleReferenceDataByArticleId(articleId);
			articleReferenceDataList.stream().forEach(articleRef -> {
				String s1 = articleRef.getPlainReferenceData();
				StringBuffer sb = new StringBuffer(s1);
			//	sb.insert(s1.indexOf(".")+1,"&nbsp;&nbsp;"); 
				int a = s1.indexOf(".");
				int b=  s1.length();
				articleRef.setPlainReferenceData(s1.subSequence(a+1,b).toString());
			});
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getArticleReferenceDataByDoi() " + e);
		}

		return articleReferenceDataList;
	}

	@Override
	public List<ArticleFundingData> getOpenAccessFundingInfo(String articleId) {
		return articleDao.getOpenAccessFundingInfo(articleId);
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
			log.error("Class: ContentBrowseServiceImpl   Method: getJournalAdvertisment() " + e);
		}
		return adData;
	}

	@Override
	public int insertArticleReprintData(String doi, String addressOfDelivery, String customerEmail, String noOfCopies) {
		return iBrowseDao.insertArticleReprintData(doi, addressOfDelivery, customerEmail, noOfCopies);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<SocialMediaShare> getSocialMediaShareCount(SocialMediaAddThisSearchDTO socialMediaAddThisSearchDTO, Long articleId) {

		List<SocialMediaShare> sharesCount = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("SocialMediaShare", String.valueOf(socialMediaAddThisSearchDTO.hashCode()));
			sharesCount = (List<SocialMediaShare>) memcacheClient.get(cacheKey);

			if (sharesCount == null) {
				try {
					sharesCount = socialMediaShareService.getSocialMediaShareCount(socialMediaAddThisSearchDTO);
					if (sharesCount != null && !sharesCount.isEmpty()) {
						iBrowseDao.insertOrUpdateSocialShareCount(sharesCount, articleId);
					}
					sharesCount = iBrowseDao.getTotalSocialShareCount(articleId);
					memcacheClient.set(cacheKey, CacheUtil.cacheExpiryInHours(Constants.CACHEEXPIRY_INHOURS_24), sharesCount);
				} catch (Exception e) {
					log.error("Class: ContentBrowseServiceImpl   Method: getSocialMediaShareCount() " + e);
					sharesCount = new ArrayList<>();
				}
			}
		} else {
			try {
				sharesCount = socialMediaShareService.getSocialMediaShareCount(socialMediaAddThisSearchDTO);
				if (sharesCount != null && !sharesCount.isEmpty()) {
					iBrowseDao.insertOrUpdateSocialShareCount(sharesCount, articleId);
				}
				sharesCount = iBrowseDao.getTotalSocialShareCount(articleId);
			} catch (Exception e) {
				log.error("Class: ContentBrowseServiceImpl   Method: getSocialMediaShareCount() " + e);
				sharesCount = new ArrayList<>();
			}
		}
		return sharesCount;
	}

	@Override
	public Map<String, Integer> getSocialMediaShareCountJsonData(SocialMediaAddThisSearchDTO socialMediaAddThisSearchDTO, Long articleId) {
		List<SocialMediaShare> socialShareCounts = getSocialMediaShareCount(socialMediaAddThisSearchDTO, articleId);

		Map<String, Integer> serviceCountMap = new HashMap<>();
		if (CollectionUtils.isNotEmpty(socialShareCounts)) {
			for (SocialMediaShare socialShareCount : socialShareCounts) {
				String serviceLabel = ScholarStorUtilities.getSocialMediaServiceLabel(socialShareCount.getService());
				if (serviceCountMap.keySet().contains(serviceLabel)) {
					int count = serviceCountMap.get(serviceLabel) + Integer.valueOf(socialShareCount.getShares());
					serviceCountMap.put(serviceLabel, count);
				} else {
					serviceCountMap.put(serviceLabel, Integer.valueOf(socialShareCount.getShares()));
				}
			}
		}

		return serviceCountMap;
	}

	/*@Override
	public int getSocialMediaShareTotalCount(SocialMediaAddThisSearchDTO socialMediaAddThisDTO, Long articleId) {
		List<SocialMediaShare> socialShareCounts = new ArrayList<>();
		int count = 0;
		try {
			socialShareCounts = getSocialMediaShareCount(socialMediaAddThisDTO);
			if (CollectionUtils.isNotEmpty(socialShareCounts)) {
				for (SocialMediaShare socialShareCount : socialShareCounts) {
					count = count + Integer.parseInt(socialShareCount.getShares());
				}
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getSocialMediaShareTotalCount() " + e);
		}
		return count;
	}*/

	@Override
	public List<AuthorNotes> getAuthorNotesData(Long articleId) {
		List<AuthorNotes> authorNote = null;
		try {
			authorNote = iBrowseDao.getAuthorNoteWithCorros(articleId);
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getAuthorNotesData:" + e);
		}
		return authorNote;
	}

	@Override
	public List<Article> getLatestArticles(int limit) {
		return articleDao.getLatestArticle(limit);
	}

	@Override
	public String getArticleDoiByArticleUrl(String articleUrl) {
		return iBrowseDao.getArticleDoiByArticleUrl(articleUrl);
	}

	@Override
	public List<Article> getArticleByJournalId(Long journalId) {
		return articleDao.getArticlesByJournalId(journalId);
	}

	@Override
	public Article getCorrectionArticle(String doi) {
		return articleDao.getCorrectionArticle(doi);
	}

	@Override
	public List<ArticleVersionDTO> getArticleVersionList(String doi, String version) {
		return articleDao.getArticleVersionList(doi, version);
	}

	@Override
	public Long getArticleId(String label, String type, String versionCode) {
		return articleDao.getArticleId(label, type, versionCode);
	}

	@Override
	public List<Author> getArticleAuthor(Long articleId) {
		List<Author> authorList = null;
		try {
			authorList = articleDao.getArticleAuthor(articleId);
			if (CollectionUtils.isNotEmpty(authorList)) {
				for (Author author : authorList) {
					List<String> affiliationList = articleDao.getAuthorSettings(author.getAuthorId(), Constants.AUTHOR_SETTINGS_AFFILIATION);
					author.setAffiliations(affiliationList);
					List<String> roleList = articleDao.getAuthorSettings(author.getAuthorId(), Constants.AUTHOR_SETTINGS_ROLE);
					author.setRole(roleList != null ? roleList.get(0) : null);
					List<String> uriList = articleDao.getAuthorSettings(author.getAuthorId(), Constants.AUTHOR_SETTINGS_URI);
					if (uriList != null && !uriList.isEmpty()) {
						String uri = uriList.get(0);
						LabelValue lbl = new LabelValue();
						String[] uriS = uri.split("/");
						lbl.setLabel("@" + uriS[uriS.length - 1]);

						/*if (uri.contains("https://www.twitter.com/")) {
							lbl.setLabel(uri.replace("https://www.twitter.com/", "@"));
						} else if (uri.contains("https://twitter.com/")) {
							lbl.setLabel(uri.replace("https://twitter.com/", "@"));
						} else if (uri.contains("https://www.facebook.com/")) {
							lbl.setLabel(uri.replace("https://www.facebook.com/", "@"));
						} else if (uri.contains("https://facebook.com/")) {
							lbl.setLabel(uri.replace("https://facebook.com/", "@"));
						} else if (uri.contains("https://www.linkedin.com/")) {
							lbl.setLabel(uri.replace("https://www.linkedin.com/", "@"));
						} else if (uri.contains("https://linkedin.com/")) {
							lbl.setLabel(uri.replace("https://linkedin.com/", "@"));
						}*/

						lbl.setValue(uri);
						author.setUri(lbl);
					}
				}
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getArticleAuthor() " + e);
		}
		return authorList;
	}

	@Override
	public List<Article> getOnlineArticlesByJournalId(Journal journalDetails) {
		List<Article> articlesList = null;
		try {
			articlesList = articleDao.getOnlineArticleDetailsByJournalId(journalDetails.getJournalId());
			for (Article article : articlesList) {
				article.setjTitle(journalDetails.getJournalTitle());

				if (StringUtils.isNotEmpty(article.getAbstractData())) {
					String absData = ScholarStorUtilities.html2text(article.getAbstractData());
					article.setAbstractData(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));
				}

				article.setArticleAccessUrl(Constants.FILE_SEP + journalDetails.getJournalCodeAlias() + Constants.FILE_SEP + article.getArticleUrl());
				if (StringUtils.isBlank(article.getOnlinePubDate())) {
					article.setOnlinePubDate(article.getPubDate());
				}
				article.setOnlinePubDate(LocalDateUtil.formatPartialDate(article.getOnlinePubDate()));

			}
			Collections.sort(articlesList, (a, b) -> b.getOnlinePubDate().compareTo(a.getOnlinePubDate()));
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getOnlineArticlesByJournalId() " + e);
		}
		return articlesList;
	}

	@Override
	public Map<String, List<Article>> getPublicationArticlesMap(Long issueId) {
		Map<String, List<Article>> articleTypeMap = new LinkedHashMap<>();
		List<Article> articlesList = null;
		try {
			articlesList = articleDao.getPublicationArticlesList(issueId);

			if (CollectionUtils.isNotEmpty(articlesList)) {
				for (Article article : articlesList) {
					String subject = article.getSubject().getValue() != null ? article.getSubject().getValue() : "DUMMY";
					if (articleTypeMap.containsKey(subject)) {
						articleTypeMap.get(subject).add(article);
					} else {
						List<Article> articleList = new ArrayList<>();
						articleList.add(article);
						articleTypeMap.put(subject, articleList);
					}
				}
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getPublicationArticlesMap() " + e);
		}
		return articleTypeMap;
	}

	@Override
	public List<Article> getPublicationArticlesList(Long issueId) {

		List<Article> articleList = null;

		try {
			articleList = articleDao.getPublicationArticlesList(issueId);

			/*	if (CollectionUtils.isNotEmpty(articleList)) {
					articleList.forEach(a -> a.setArticleCitation(ScholarStorUtilities.html2text(iCitationService.generateArticleCitation(a.getArticleId(), "Text"))));
				} */

			if (CollectionUtils.isNotEmpty(articleList)) {
				for (Article article : articleList) {
					article.setArticleCitation(ScholarStorUtilities.html2text(iCitationService.generateArticleCitation(article.getArticleId(), "Text")));
					//added below code for JAYP-111 to get sum of article Views and totalDownload Article count
					Integer countArticle=Integer.parseInt(articleDao.getArticleAccessStatCount(article.getArticleId()));
					Integer totalDownload=articleDao.getTotalDownloadArticleListByDOI(article.getArticleDoi());
					Integer totalViews=countArticle+totalDownload;
					article.setCount(totalViews);
					//End JAYP-111
					
					//article.setArticleKeywords(contentBrowseService.getArticleKewords(article.getArticleId()));
					/*ToDo*/
					String Fpage=article.getFirstPage();
					String Lpage=article.getLastPage();
					int FpageNo =  0;
					int LpageNo = 0;
					
					boolean FNumeric = isNumeric(Fpage);
					boolean LNumeric = isNumeric(Lpage);

			    	if(FNumeric && LNumeric) {
			    		 FpageNo = Integer.parseInt(Fpage);
			    		 LpageNo = Integer.parseInt(Lpage);
			    		 article.setPage((FpageNo - LpageNo) + 1);
							if (FpageNo < LpageNo) {
								int diff = (LpageNo - FpageNo) + 1;
								article.setPage(diff);
								
							}
			        }
			     else {	
			    	 Fpage = Fpage.toUpperCase();	
			     	boolean valid = Fpage.matches("^M{0,4}(CM|CD|D?C{0,3})(XC|XL|L?X{0,3})(IX|IV|V?I{0,3})$");
			     	if(valid) {
			     		FpageNo=romanToDecimal(Fpage);
			     		LpageNo=romanToDecimal(Lpage);
			     		article.setPage((LpageNo - FpageNo) + 1);
						if (FpageNo < LpageNo) {
							//article.setLastPage(article.getFirstPage());
							int diff = (LpageNo - FpageNo) + 1;
							article.setPage(diff);
						}
			     	     
			        	}
			     	else{
			     		
			     	}
			     }
					
					
				/*	int FpageNo = Integer.parseInt(Fpage);
					String Lpage=article.getLastPage();
					int LpageNo = Integer.parseInt(Lpage);
					article.setPage((FpageNo - LpageNo) + 1);
					if (FpageNo > LpageNo) {
						article.setLastPage(article.getFirstPage());
					}*/

				}
			}

		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getPublicationArticlesList() " + e);
		}

		return articleList;
	}

	@Override
	public String getArticleSuccessUrl(long articleId) {
		return articleDao.getArticleSuccessUrl(articleId);
	}

	@Override
	public List<Article> getRelatedArticles(Long articleId) {
		List<Article> relatedArticles = iBrowseDao.getRelatedArticles(articleId);
		if (relatedArticles != null && !relatedArticles.isEmpty()) {
			for (Article relatedArticle : relatedArticles) {
				relatedArticle.setAbstractData(StringUtils.abbreviate(ScholarStorUtilities.html2text(relatedArticle.getAbstractData()), Constants.TEXT_LENGTH_60));
			}
		}
		return relatedArticles;
	}

	@Override
	public List<Article> getArticleDetailForOpenUrl(String doi) {
		return iBrowseDao.getArticleDetailForOpenUrl(doi);
	}

	@Override
	public List<Article> getPurchasedArticleData(String customerOrderNo) {
		return iBrowseDao.getPurchasedArticleData(customerOrderNo);
	}

	@Override
	public String getArticleUrlForQuickLink(Long journalId, String volume, String issue, int page) {
		return iBrowseDao.getArticleUrlForQuickLink(journalId, volume, issue, page);
	}

	@Override
	public List<Article> getAopArticle(Long journalId, String useAWSS3, String cloudFrontUrl, int startPage, int total) {
		List<Article> aopArticleList = null;
		try {
			aopArticleList = iBrowseDao.getAopArticles(journalId, startPage, total);
			if (CollectionUtils.isNotEmpty(aopArticleList)) {
				aopArticleList.forEach(a -> {
					a.setArticleCitation(ScholarStorUtilities.html2text(iCitationService.generateArticleCitation(a.getArticleId(), "Text")));
					a.setOnlinePubDate(LocalDateUtil.formatDate(LocalDateUtil.convertStringToDate("yyyy-MM-dd", a.getOnlinePubDate()), DateTimeFormatter.ofPattern("dd MMM yyyy")));
					a.setAbstractData(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(a.getAbstractData()), 100, ' ', ' ', ""));
					HighlightedFigure highlightedFigure = getHighlightedFigure(a.getArticleDoi());
					a.setImageAbsPath(highlightedFigure != null ? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigure.getImage(), useAWSS3, cloudFrontUrl) : "/assets/img/featured-icon.png");
				});
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getAopArticles(,) " + e);
		}
		return aopArticleList;
	}

	@Override
	public LabelValue getArticleIdVersion(String value, String type) {
		LabelValue articleIdVersion = null;
		try {
			articleIdVersion = iBrowseDao.getArticleIdVersion(value, type);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getAopArticleSueCount(,) " + e);
		}
		return articleIdVersion;
	}

	@Override
	public String getOnlinePubDateByArticleId(Long articleId) {
		String onlinePubDate = null;
		try {
			onlinePubDate = iBrowseDao.getOnlinePubDateByArticleId(articleId);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getOnlinePubDateByArticleId() " + e);
		}
		return onlinePubDate;
	}

	@Override
	public String getVORArticleUrl(String url) {
		String articleUrl = null;
		try {
			articleUrl = iBrowseDao.getVORArticleUrl(url);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getVORArticleUrl() " + e);
		}
		return articleUrl;
	}

	@Override
	public String getFullTextData(String templatePath, String commonSuffixPath, String fileNamePrefix, String useAWSS3, S3Detail s3Detail, Long articleId) {
		String fulltextData = null;
		try {
			if (cacheEnabled) {
				String cacheKey = CacheUtil.createCacheKey("articleFullText", String.valueOf(articleId));
				fulltextData = (String) memcacheClient.get(cacheKey);

				if (StringUtils.isEmpty(fulltextData)) {
					fulltextData = ScholarStorResourceAccessUtil.getArticleTextFileContent(templatePath, commonSuffixPath, "fulltext", fileNamePrefix, ".html", useAWSS3, s3Detail);
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_IN_1_WEEK, fulltextData);
				}
			} else {
				fulltextData = ScholarStorResourceAccessUtil.getArticleTextFileContent(templatePath, commonSuffixPath, "fulltext", fileNamePrefix, ".html", useAWSS3, s3Detail);
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getFullTextData() " + e);
		}
		return fulltextData;
	}

	@Override
	public List<GenericArtifact> getMostViewedArtifacts(String publisherCode, int numberOfRecords, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto) {
		Set<GenericArtifact> recentArtifactList = new HashSet<>();
		List<GenericArtifact> finalFeaturedArtifactList = new ArrayList<>();

		List<Video> videoList = new ArrayList<>();

		List<Book> bookList = new ArrayList<>();
		List<Journal> journalList = new ArrayList<>();
		List<Book> topVideoAtlas = new ArrayList<>();
		try {
			List<String> prevTwelveMonths = getFullYearTableList();
			List<TopArtifactSearchResult> mostViewedArtifacts = topArtifactSearchService.getMostViewedSearchResults(numberOfRecords, Constants.INFO_TYPE_BOOK, null, prevTwelveMonths, sto);
			List<TopArtifactSearchResult> topCountMostVisitedArtifact = mostViewedArtifacts.stream().sorted(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed()).limit(numberOfRecords).collect(Collectors.toList());
			if (CollectionUtils.isNotEmpty(topCountMostVisitedArtifact)) {
				bookList = bookDao.getBookDetailsByBookId(topCountMostVisitedArtifact);
				journalList = journalDao.getJournalDetailsByDoiCodes(topCountMostVisitedArtifact, sto);

				if (bookList != null && !bookList.isEmpty()) {
					if (bookList.size() < numberOfRecords) {
						for (Book book : bookList) {
							if (StringUtils.isNotBlank(book.getBookLogo())) {
								book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
							}
							book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
						}
					} else {
						int count = 0;
						Iterator<Book> itr = bookList.iterator();
						while (itr.hasNext()) {
							Book book = itr.next();
								book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
								if (StringUtils.isNotBlank(book.getBookLogo())) {
									book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
								}
					}
				}
							}
						}

			if (CollectionUtils.isNotEmpty(journalList)) {
				for (Journal journalDetail : journalList) {
					if (StringUtils.isNotBlank(journalDetail.getJournalLogo())) {
						journalDetail.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetail, useAWSS3, cloudfrontURL));
					}
					journalDetail.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalDetail.getDescription()), 65, ' ', ' ', Constants.ELLIPSIS));
					journalDetail.setJournalType(Constants.PUB_TYPE_JOURNAL);
				}
			}
	//		Old Code before 9789356963344 in first position
			/*if (CollectionUtils.isNotEmpty(bookList)) {
				bookList.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}
			
			if (CollectionUtils.isNotEmpty(journalList)) {
				journalList.stream().distinct().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}*/
			
			
// Start added this code to  make 9789356963344 in first position
			List<GenericArtifact> recentArtifactLists = new ArrayList<>(); // Change from Set to List

			// Your existing logic
			if (CollectionUtils.isNotEmpty(bookList)) {
			    List<GenericArtifact> artifacts = bookList.stream()
			        .map(Book::bookToArtifact)
			        .collect(Collectors.toList());
			    recentArtifactLists.addAll(artifacts);
			}

			if (CollectionUtils.isNotEmpty(journalList)) {
			    List<GenericArtifact> artifacts = journalList.stream()
			        .distinct()
			        .map(Journal::journalToArtifact)
			        .collect(Collectors.toList());
			    recentArtifactLists.addAll(artifacts);
			}

			// Order is preserved from most_view total_view DESC via ORDER BY FIELD in BookDaoImpl

			if (CollectionUtils.isNotEmpty(topVideoAtlas)) {
				topVideoAtlas.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			if (numberOfRecords != 0) {
				finalFeaturedArtifactList = recentArtifactLists.stream().limit(numberOfRecords).distinct().collect(Collectors.toList());
			} else {
				finalFeaturedArtifactList = recentArtifactLists.stream().collect(Collectors.toList());

			}

		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getMostViewed() " + e);
		}

		return finalFeaturedArtifactList;

	}

	@Override
	public Integer getJournalRatingDetails(Long artifactId, String artifactType) {
		int JrnArtifact = 0;
		try {
			return journalDao.getJournalRatingDetails(artifactId, artifactType);
		} catch (Exception e) {
			log.error("Class ContentBrowseServiceImpl:getJournalRatingDetails " + e.getMessage());
		}
		return JrnArtifact;
	}

	@Override
	public Integer getBookReviewRatingDetails(Long artifactId, String artifactType) {
		int bookArtifact = 0;
		try {
			return bookDao.getBookReviewRatingDetails(artifactId, artifactType);
		} catch (Exception e) {
			log.error("Class ContentBrowseServiceImpl:getBookReviewRatingDetails " + e.getMessage());
		}
		return bookArtifact;
	}

	@Override
	public Integer getCommonRatingDetails(Long artifactId, String artifactType) {
		int commonArtifact = 0;
		try {
			return journalDao.getCommonRatingDetails(artifactId, artifactType);
		} catch (Exception e) {
			log.error("Class ContentBrowseServiceImpl:getCommonRatingDetails " + e.getMessage());
		}
		return commonArtifact;
	}

	@Override
	public List<Article> getMostlyViewedArticles(int numberOfRecords, Journal journal) {

		List<Article> mostViewedList = null;
		try {
			List<String> monthList = getFullYearTableList();
			List<TopArtifactSearchResult> mostViewedArtifacts = topArtifactSearchService.getMostViewedSearchResults(numberOfRecords, Constants.INFO_TYPE_ARTICLE, Long.toString(journal.getJournalId()), monthList, null);
			//List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getMergedTopArticles(mostViewedArtifacts, journal.getJournalCode());
			List<TopArtifactSearchResult> topCountMostViewedArticles = mostViewedArtifacts.stream().sorted(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed()).limit(numberOfRecords).collect(Collectors.toList());

			//String topArticleDois = ScholarStorUtilities.convertToArticleDOIList(mostViewedArticle);

			if (topCountMostViewedArticles != null && !topCountMostViewedArticles.isEmpty()) {
				String topArticleDois = topCountMostViewedArticles.stream().map(id -> id.getDoi()).collect(Collectors.joining(","));
				mostViewedList = articleDao.getArticleDataByDois(topArticleDois, journal.getJournalCode());
				if (mostViewedList != null && !mostViewedList.isEmpty()) {
					if (mostViewedList.size() < mostViewedArticleCount) {
						for (Article article : mostViewedList) {
							article.setAbstractData(ScholarStorUtilities.html2text(article.getAbstractData()));
						}
					} else {
						int count = 0;
						Iterator<Article> itr = mostViewedList.iterator();
						while (itr.hasNext()) {
							Article article = itr.next();
							if (count < mostViewedArticleCount) {
								article.setAbstractData(ScholarStorUtilities.html2text(article.getAbstractData()));
								count++;
							} else {
								itr.remove();
							}
						}
					}
				}
			}

			/*
			List<TopArtifactSearchResult> mostViewedArticles = topArtifactSearchService.getMostViewedSearchResults(numberOfRecords, Constants.INFO_TYPE_ARTICLE, Long.toString(journal.getJournalId()));
			List<TopArtifactSearchResult> topCountMostViewedArticles  = mostViewedArticles.stream().sorted(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed()).limit(numberOfRecords).collect(Collectors.toList());
			mostViewedList = articleDao.getArticledetailsById(topCountMostViewedArticles);
			if (mostViewedList != null && !mostViewedList.isEmpty()) {
				if (mostViewedList.size() < numberOfRecords) {
					for (Video video : mostViewedList) {
						video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
					}
				} else {
					int count = 0;
					Iterator<Video> itr = mostViewedList.iterator();
					while (itr.hasNext()) {
						Video video = itr.next();
						if (count < numberOfRecords) {
							video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
							count++;
						} else {
							itr.remove();
						}
					}
				}
			}
			//	}
			*/} catch (Exception e) {
			log.error("Class: VideoServiceImpl   Method: getMostViewed() " + e);
		}

		return mostViewedList;
	}

	/*@Override
	public List<GenericArtifact> getMostlyViewedArtifacts(String publisherCode, int numberOfRecords, String useAWSS3, String cloudfrontURL) {
		List<GenericArtifact> finalFeaturedArtifactList = new ArrayList<>();
		List<Journal> allJournalList = new ArrayList<>();
		List<Book> bookList = new ArrayList<>();

		allJournalList = journalService.getMostViewedArtifactDetails();

		bookList = bookDao.getBookDetailsByIsbn(allJournalList)

		return finalFeaturedArtifactList;
	}*/

	/* Journal Videos At Issue level */
	@Override
	public List<Video> getJournalVideosDetail(Long issueId, String useAWSS3, String cloudfrontURL, S3Detail s3Detail) {
		List<Video> videoDtos = null;
		try {
			videoDtos = articleDao.getJournalVideosDetail(issueId, useAWSS3, cloudfrontURL);
			videoDtos.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				//video.setBookTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getBookTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				if (StringUtils.isNotBlank(video.getBookContributors())) {
					video.setBookContributors(ScholarStorUtilities.abbreviateStringByCharacters(video.getBookContributors(), 25, ' ', ' ', Constants.ELLIPSIS));
				}
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {

					//video.setThumbnailName(VideoResourceUtil.getJournalVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
					boolean imgExist = VideoResourceUtil.checkImageExist(VideoResourceUtil.getS3JournalVideoThumbnailUrl(video, useAWSS3, cloudfrontURL), useAWSS3, s3Detail);
					if (imgExist) {
					video.setThumbnailName(VideoResourceUtil.getJournalVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
					} else {
						video.setThumbnailName("");
					}

				}
				if (StringUtils.isNotEmpty(video.getDescription()) && !"0".equals(video.getDescription())) {
					video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_200));
				}
			});

		} catch (Exception e) {
			log.error("Class ContentBrowseServiceImpl : getJournalVideosDetail(): " + e.getMessage());
		}
		return videoDtos;
	}

	@Override
	public Video getRelatedJournalVideoDetails(String journalCode, Long videoId) {
		return videoDao.getRelatedJournalVideoDetails(journalCode, videoId);
	}

	@Override
	public String getVideoAuthors(Long videoId) {
		return iAuthorDao.getVideoAuthors(videoId);
	}
   @Override
   public List<AuthorDetails> getAuthorDetailsById(Long issueId) {
	   return iAuthorDao.getAuthorDetailsById(issueId);
	   
   }
	@Override
	public List<Article> getPublicationArticlesforAcessStList(Long issueId, int month, int year) {

		List<Article> articleList = null;
		try {
			articleList = articleDao.getPublicationArticlesList(issueId);
			if (CollectionUtils.isNotEmpty(articleList)) {
				articleList.forEach(a -> {
					a.setArticleCitation(ScholarStorUtilities.html2text(iCitationService.generateArticleCitation(a.getArticleId(), "Text")));
					a.setCount(Integer.parseInt(articleDao.getArticleAccessStatCount(a.getArticleId(), month, year)));
					//a.setArticleKeywords(contentBrowseService.getArticleKewords(a.getArticleId()));
				});
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getPublicationArticlesList() " + e);
		}

		return articleList;
	}

	private List<String> getFullYearTableList() {
		List<String> listOfMonths = new ArrayList<String>();
		try {
			LocalDate currentDate = LocalDate.now();
			int month = currentDate.getMonthValue();
			String currentMonth = (month < 10 ? "0" : "") + month;
			int year = currentDate.getYear();
			SimpleDateFormat monthDate = new SimpleDateFormat("MM_yyyy");
			Calendar cal = Calendar.getInstance();
			cal.setTime(monthDate.parse(month + "_" + year));
			for (int i = 1; i <= 3; i++) {
				String month_name1 = monthDate.format(cal.getTime());
				listOfMonths.add(month_name1);
				cal.add(Calendar.MONTH, -1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return listOfMonths;
	}

	/**
	 * get SubscribeContent Article List
	 */

	@Override
	public List<Article> getSubscribeContentArticlesforAcessStList(String doi) {

		List<Article> articleList = null;
		try {
			articleList = articleDao.getSubscribeContentArticlesList(doi);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getPublicationArticlesList() " + e);
		}

		return articleList;
	}
	
	public int romanToDecimal(java.lang.String romanNumber) {
        int decimal = 0;
        int lastNumber = 0;
        String romanNumeral = romanNumber.toUpperCase();
        /* operation to be performed on upper cases even if user 
           enters roman values in lower case chars */
        for (int x = romanNumeral.length() - 1; x >= 0 ; x--) {
            char convertToDecimal = romanNumeral.charAt(x);

            switch (convertToDecimal) {
                case 'M':
                    decimal = processDecimal(1000, lastNumber, decimal);
                    lastNumber = 1000;
                    break;

                case 'D':
                    decimal = processDecimal(500, lastNumber, decimal);
                    lastNumber = 500;
                    break;

                case 'C':
                    decimal = processDecimal(100, lastNumber, decimal);
                    lastNumber = 100;
                    break;

                case 'L':
                    decimal = processDecimal(50, lastNumber, decimal);
                    lastNumber = 50;
                    break;

                case 'X':
                    decimal = processDecimal(10, lastNumber, decimal);
                    lastNumber = 10;
                    break;

                case 'V':
                    decimal = processDecimal(5, lastNumber, decimal);
                    lastNumber = 5;
                    break;

                case 'I':
                    decimal = processDecimal(1, lastNumber, decimal);
                    lastNumber = 1;
                    break;
            }
        }
        
        return decimal;
       // System.out.println(decimal);
    }

	public static int processDecimal(int decimal, int lastNumber, int lastDecimal) {
        if (lastNumber > decimal) {
            return lastDecimal - decimal;
        } else {
            return lastDecimal + decimal;
        }
    }
	
	public static boolean isNumeric(String str) { 
  	  try {  
  	    Double.parseDouble(str);  
  	    return true;
  	  } catch(NumberFormatException e){  
  	    return false;  
  	  }  
  	}
	// for keywords behalf of Article Id
	@Override
	public Map<Long, String> getArticleKewords(String articleId) {
		Map<Long, String> articleKeywordsMap = null;
		try {
			List<Article> articleKewords= articleDao.getArticleKewords(articleId);
			if (CollectionUtils.isNotEmpty(articleKewords)) {
				articleKeywordsMap = new HashMap<>();
				for (Article article : articleKewords) {
					//log.info("Article Id : " + article.getArticleId());
					//log.info("Article keywords : " + article.getArticleKeywords());
					articleKeywordsMap.put(article.getArticleId(), article.getArticleKeywords());
				}
			}
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getHighlightedFigure() " + e);
		}
		return articleKeywordsMap;
	}

	@Override
	public List<VisualAbstract> getVisualAbstractByArticleId(Long articleId) {
		List<VisualAbstract> visualFileinfoList = null;
		try {
			visualFileinfoList = visualDao.getVisualAbstractByArticleId(articleId);
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getArticleSuppFileInformation:" + e);
		}
		return visualFileinfoList;
	}

	


	

}