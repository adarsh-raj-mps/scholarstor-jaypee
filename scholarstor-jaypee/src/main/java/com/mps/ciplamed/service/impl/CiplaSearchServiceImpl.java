package com.mps.ciplamed.service.impl;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.book.dao.BookDao;
import com.mps.book.dao.ChapterDAO;
import com.mps.book.model.Book;
import com.mps.book.model.BookResourceBean;
import com.mps.book.model.Chapter;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.ciplamed.service.CiplaSearchService;
import com.mps.common.Constants;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.IStrategyDao;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.dao.ReaderAnnotationDAO;
import com.mps.common.dao.ReaderNotesDAO;
import com.mps.common.dao.UserSavedSearchDAO;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.UserSavedSearch;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.service.webservice.ISearchService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.dao.IArticlePurchaseDAO;
import com.mps.journal.dao.IHighlightedFiguresDao;
import com.mps.journal.dao.IssueDao;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalSetting;
import com.mps.journal.model.Subscription;
import com.mps.video.dao.VideoDAO;
import com.mps.video.model.Video;

@Service("CiplaSearchService")
public class CiplaSearchServiceImpl implements CiplaSearchService {
	private static final Logger log = LogManager.getLogger(CiplaSearchServiceImpl.class);

	@Value("${cache.enabled}")
	private boolean cacheEnabled;
	@Autowired
	private MemcacheClientImpl memcacheClient;

	@Autowired
	private IBrowseDao iBrowseDao;

	@Autowired
	private ArticleDao articleDao;

	@Autowired
	private ChapterDAO chapterDao;

	@Autowired
	private JournalDao journalDao;

	@Autowired
	private BookDao bookDao;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Autowired
	private IssueDao issueDao;

	@Autowired
	private IHighlightedFiguresDao ibrowseHighlightedFiguresDao;

	@Autowired
	private IArticlePurchaseDAO articlePurchaseDAO;

	@Autowired
	private ISearchService searchService;

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Autowired
	private IStrategyDao iStrategyDao;

	@Autowired
	private VideoDAO videoDao;

	@Autowired
	ReaderNotesDAO readerNotesDAO;

	@Autowired
	ReaderAnnotationDAO readerAnnotationDAO;
	@Autowired
	private UserSavedSearchDAO userSavedSearchDAO;

	@Override
	public SearchResultResponse getSearchResult(HttpServletRequest request, SearchDTO searchDTO, String publisherCode, String useAWSS3, String cloudFrontUrl) {

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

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
		if (StringUtils.isNotEmpty(commaSeparatedDOis)) {
			articleList = getCiplaArticleByArticleId(commaSeparatedDOis, sto.getUser().getSpeciality());
			chapterList = getChapterByChapterDOI(commaSeparatedDOis, sto.getUser().getSpeciality());
			journalList = getJournalDetailsByJournalCodes(commaSeparatedDOis, sto.getUser().getSpeciality());
			bookList = getBookDetailsByIsbn(commaSeparatedDOis, sto.getUser().getSpeciality());
			videoList = getVideoDetailsById(commaSeparatedDOis, sto.getUser().getSpeciality());
		}
		SearchResultDTO searchResultDTO;
		if (searchResultDTOs != null) {
			Iterator<SearchResultDTO> searchResultItr = searchResultDTOs.iterator();
			while (searchResultItr.hasNext()) {
				searchResultDTO = searchResultItr.next();

				String absData = ScholarStorUtilities.html2text(searchResultDTO.getDescription());
				if (CollectionUtils.isNotEmpty(articleList)) {
					for (Article article : articleList) {

						if (sto != null) {
							long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;
							String instituteId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

							if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId) && !CollectionUtils.isEmpty(sto.getSubscriptions())) {

								for (Subscription subscribedContent : sto.getSubscriptions()) {
									if (subscribedContent.getJournalCode().equals(searchResultDTO.getDocumentCode())) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								}
							}

							if (userId != 0) {
								int count = articlePurchaseDAO.getExistenceArticlePurchase(article.getArticleDoi(), userId);
								if (count != 0) {
									searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
								}
							} else {
								searchResultDTO.setAccessType(searchResultDTO.getAccessType());
							}

						}
						searchResultDTO.setArticleAccessUrl("doi/"+searchResultDTO.getDocumentCode()+"/pdf/" + searchResultDTO.getId());
						searchResultDTO.setParentAccessUrl("journalDetails" + "/" + searchResultDTO.getDocumentCode());
						if (StringUtils.isNotEmpty(article.getAbstractData()) && !"0".equals(article.getAbstractData())) {
							absData = ScholarStorUtilities.html2text(article.getAbstractData());
							searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));
						}
						searchResultDTO.setIsbn(searchResultDTO.getIssn());
					}

					searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

					if (StringUtils.isNotEmpty(searchResultDTO.getAopDate())) {
						searchResultDTO.setAopDate(LocalDateUtil.formatPartialDate(searchResultDTO.getAopDate().replace("T00:00:00Z", "")));
					}
					if (StringUtils.isNotEmpty(searchResultDTO.getOnlinePubDate())) {
						searchResultDTO.setOnlinePubDate(LocalDateUtil.formatPartialDate(searchResultDTO.getOnlinePubDate().replace("T00:00:00Z", "")));
					}
					if (StringUtils.isNotEmpty(searchResultDTO.getPrintPubDate())) {
						searchResultDTO.setPrintPubDate(LocalDateUtil.formatPartialDate(searchResultDTO.getPrintPubDate().replace("T00:00:00Z", "")));
					}
				}

				if (CollectionUtils.isNotEmpty(chapterList)) {

					for (Chapter chapter : chapterList) {
						if (chapter.getChapterDoi().equals(searchResultDTO.getId())) {

							if (sto != null) {
								long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;
								String instituteId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";
								if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId)) {

									int count = subscriptionDaoImpl.getBookPurchaseCount(chapter.getBookId(), Long.valueOf(instituteId));
									if (count != 0) {
										chapterList.forEach(a -> a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED));
									} else {
										List<Long> chapterPurchaseList = subscriptionDaoImpl.getChapterPurchaseList(chapter.getBookId(), Long.valueOf(instituteId));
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
								} else {
									searchResultDTO.setAccessType(chapter.getChapterAccessType());
								}

							}
							searchResultDTO.setAccessType(chapter.getChapterAccessType());
							searchResultDTO.setTitle(chapter.getTitle());
							searchResultDTO.setArticleAccessUrl("book" + "/" + searchResultDTO.getDocumentCode() + "/" + "Chapter" + "/" + chapter.getFileNamePrefix());
							searchResultDTO.setParentAccessUrl("book" + "/" + searchResultDTO.getDocumentCode());
							searchResultDTO.setEdition("Edition : " + searchResultDTO.getIssue());
							searchResultDTO.setMainTitle(searchResultDTO.getMainTitle());
							break;
						}
					}

					searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

				}

				if (CollectionUtils.isNotEmpty(journalList)) {

					for (Journal journal : journalList) {
						if (journal.getJournalCode().equals(searchResultDTO.getId())) {

							if (sto != null) {
								long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;
								String instituteId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";

								if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId) && !CollectionUtils.isEmpty(sto.getSubscriptions())) {

									for (Subscription subscribedContent : sto.getSubscriptions()) {
										if (subscribedContent.getJournalCode().equals(journal.getJournalCode())) {
											searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
										}
									}
								}

								if (userId != 0) {
									int count = articlePurchaseDAO.getJournalPurchaseDetail(journal.getJournalCode(), userId);
									if (count != 0) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								} else {
									searchResultDTO.setAccessType(searchResultDTO.getAccessType());
								}

							}

							searchResultDTO.setTitle(journal.getJournalTitle());
							if (journal.getJournalUrl() != null) {
								searchResultDTO.setArticleAccessUrl(journal.getJournalUrl());
							} else {
								searchResultDTO.setArticleAccessUrl("journalDetails" + "/" + searchResultDTO.getDocumentCode());
							}
							searchResultDTO.setMainTitle("");

							searchResultDTO.setAccessType(journal.getAccessType());
							searchResultDTO.setLogo(journal.getJournalLogo());
							if (StringUtils.isNotEmpty(journal.getJournalLogo())) {
								searchResultDTO.setLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journal, useAWSS3, cloudFrontUrl));
							}
						}

						searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

					}
				}

				if (CollectionUtils.isNotEmpty(bookList)) {

					for (Book book : bookList) {

						if (book.getIsbn().equals(searchResultDTO.getId())) {

							if (sto != null) {
								long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;
								String instituteId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";
								if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId)) {
									int count = subscriptionDaoImpl.getBookPurchaseCount(book.getBookId(), Long.valueOf(instituteId));
									if (count != 0) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								}

								if (userId != 0) {
									int count = subscriptionDaoImpl.getUserBookPurchaseCount(book.getBookId(), userId);
									if (count != 0) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								} else {
									searchResultDTO.setAccessType(searchResultDTO.getAccessType());
								}

							}

							searchResultDTO.setTitle(book.getBookTitle());
							searchResultDTO.setArticleAccessUrl("book" + "/" + searchResultDTO.getDocumentCode());
							if (searchResultDTO.getDocumentType().equalsIgnoreCase("VideoAtlas")) {
								searchResultDTO.setDocumentType(Constants.INFO_TYPE_VIDEOATLAS);
								searchResultDTO.setArticleAccessUrl("videoAtlas" + "/" + searchResultDTO.getDocumentCode());
							}

							searchResultDTO.setMainTitle("");
							searchResultDTO.setEdition("Edition : " + book.getEdition());

							if (book.getBookLogo() != null) {
								searchResultDTO.setLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
							}

						}

						searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

					}
				}

				if (CollectionUtils.isNotEmpty(videoList)) {

					for (Video video : videoList) {

						List<BookResourceBean> bookDetail = iStrategyDao.getStrategyByIsbn(video.getIsbn());
						if (sto != null) {
							long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;
							String instituteId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";
							if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId)) {

								if (!bookDetail.isEmpty()) {
									int count = subscriptionDaoImpl.getBookPurchaseCount(bookDetail.get(0).getBookId(), Long.valueOf(instituteId));
									if (count != 0) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								}
							}

							if (userId != 0) {

								if (!bookDetail.isEmpty()) {
									int count = subscriptionDaoImpl.getUserBookPurchaseCount(bookDetail.get(0).getBookId(), userId);
									if (count != 0) {
										searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
									}
								}
							} else {
								searchResultDTO.setAccessType(searchResultDTO.getAccessType());
							}

						}

						searchResultDTO.setTitle(video.getTitle());
						searchResultDTO.setArticleAccessUrl("Video" + "/" + searchResultDTO.getIsbn() + "/" + searchResultDTO.getId());
						searchResultDTO.setParentAccessUrl("book" + "/" + searchResultDTO.getIsbn());
						searchResultDTO.setMainTitle(bookDetail.get(0).getBookTitle());
						//	searchResultDTO.setEdition("Edition : " + book.getEdition());
						//searchResultDTO.setAccessType(book.getAccessType());

						/*if (book.getBookLogo() != null) {
							searchResultDTO.setLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
						}*/

						searchResultDTO.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(absData, 165, ' ', ' ', Constants.ELLIPSIS));

					}
					searchResultDTO.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}
			}

		}

		searchResultResp.setRes(searchResultDTOs);
		return searchResultResp;
	}

	@Override
	public List<Article> getArticleByArticleId(String articledoi) {
		List<Article> articles = null;
		try {
			articles = articleDao.getSearchArticleDataByDoi(articledoi);
		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getArticleByArticleId() " + e);

		}
		return articles;
	}

	public List<Article> getCiplaArticleByArticleId(String articledoi, String speciality) {
		List<Article> articles = null;
		try {
			articles = articleDao.getCiplaSearchArticleDataByDoi(articledoi, speciality);
		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getArticleByArticleId() " + e);

		}
		return articles;
	}

	@Override
	public List<Chapter> getChapterByChapterDOI(String doi, String category) {
		List<Chapter> chapters = null;
		try {
			chapters = chapterDao.getSearchCiplaChapterDataByDoi(doi, category);
		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getArticleByArticleId() " + e);

		}
		return chapters;
	}

	@Override
	public List<Journal> getJournalDetailsByJournalCodes(String commaSeparatedJournalCodes, String category) {
		List<Journal> journals = null;
		try {
			journals = journalDao.getCiplaJournalDetailsByJournalCodes(commaSeparatedJournalCodes, category);
		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getJournalDetailsByJournalCode() " + e);

		}
		return journals;
	}

	@Override
	public List<Book> getBookDetailsByIsbn(String isbn, String category) {
		List<Book> books = null;
		try {
			books = bookDao.getCiplaBookDetailsByIsbn(isbn, category);
		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getbookDeatil() " + e);

		}
		return books;
	}

	@Override
	public List<Video> getVideoDetailsById(String id, String category) {
		List<Video> videos = null;
		try {
			videos = videoDao.getCiplaVideoDetailsById(id, category);
		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getbookDeatil() " + e);

		}
		return videos;
	}

	@Override
	public int userSavedSearch(UserSavedSearch userSaveSearch) {

		return userSavedSearchDAO.userSavedSearch(userSaveSearch);
	}

	@Override
	public String getParentJournalCode(String journalCode) {

		String parentJournalCode = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("ParentJournalCode", String.valueOf(journalCode.hashCode()));
			parentJournalCode = (String) memcacheClient.get(cacheKey);

			if (parentJournalCode == null) {
				try {
					parentJournalCode = journalDao.getParentJournalCode(journalCode);
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, parentJournalCode);
				} catch (Exception e) {
					log.error("JournalServiceImpl.getParentJournalCode() " + e);
				}
			}
		} else {
			try {
				parentJournalCode = journalDao.getParentJournalCode(journalCode);
			} catch (Exception e) {
				log.error("JournalServiceImpl.getParentJournalCode() " + e);
			}
		}

		return parentJournalCode;
	}

	@Override
	public Journal getJournalDetailByCode(String jCode, String... pubType) {
		Journal journal = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("JournalDetails", String.valueOf(jCode.hashCode()));
			journal = (Journal) memcacheClient.get(cacheKey);

			if (journal == null) {
				try {
					journal = journalDao.getJournalDetailInfoByCode(jCode, pubType);
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, journal);
				} catch (Exception e) {
					log.error("JournalServiceImpl.getJournalDetailByCode() " + e);
				}
			}
		} else {
			try {
				journal = journalDao.getJournalDetailInfoByCode(jCode, pubType);
			} catch (Exception e) {
				log.error("JournalServiceImpl.getJournalDetailByCode() " + e);
			}
		}
		return journal;
	}

	@Override
	public String getIssueCoverPage(Long issueId) {
		String issueCoverPage = "";
		try {
			issueCoverPage = iBrowseDao.getIssueCovePage(issueId);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getIssueCoverPage() " + e);
		}
		return issueCoverPage;
	}

	@Override
	public List<Article> getFeaturedArticles(int limit) {
		return articleDao.getFeaturedArticles(limit);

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
	public List<Book> getCiplaBookDetailsBySpecility(String category) {
		try {
			return bookDao.getCiplaBookDetailsBySpecility(category);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	@Override
	public Issue getIssueDetailByJournalVolumeIssue(Long journalId, String volNumber, String issueNumber) {
		Issue issue = null;
		try {
			List<Issue> issueList = issueDao.getIssueDetailByJournalVolume(journalId, volNumber, issueNumber);
			if (CollectionUtils.isNotEmpty(issueList)) {
				issue = issueList.get(0);
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getIssueDetailByJournalVolumeIssue() " + e);
		}

		return issue;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<String, String> getJournalSettings(Long journalId) {

		Map<String, String> journalSettingMap = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("journalSettingMap", String.valueOf(journalId.hashCode()));
			journalSettingMap = (Map<String, String>) memcacheClient.get(cacheKey);

			if (journalSettingMap == null) {
				try {
					journalSettingMap = new HashMap<>();
					List<JournalSetting> journalSettings = journalDao.getJournalSettings(journalId);
					if (CollectionUtils.isNotEmpty(journalSettings)) {
						for (JournalSetting journalSetting : journalSettings) {
							journalSettingMap.put(journalSetting.getSettingName(), journalSetting.getSettingValue());
						}
					}
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, journalSettingMap);
				} catch (Exception e) {
					log.error("JournalServiceImpl.getJournalSettings() " + e);
				}
			}
		} else {
			try {
				journalSettingMap = new HashMap<>();
				List<JournalSetting> journalSettings = journalDao.getJournalSettings(journalId);
				if (CollectionUtils.isNotEmpty(journalSettings)) {
					for (JournalSetting journalSetting : journalSettings) {
						journalSettingMap.put(journalSetting.getSettingName(), journalSetting.getSettingValue());
					}
				}
			} catch (Exception e) {
				log.error("JournalServiceImpl.getJournalSettings() " + e);
			}
		}
		return journalSettingMap;
	}

	@Override
	public Issue getLatestVolumeIssue(Long journalId) {
		Issue issue = null;
		try {
			issue = iBrowseDao.getLatestVolumeIssue(journalId);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getLatestVolumeIssue() " + e);

		}
		return issue;
	}

	@Override
	public Issue getArticleVolumeNoIssueNo(Long journalId, String doi) {
		Issue issue = null;
		try {
			issue = issueDao.getArticleVolumeNoIssueNo(journalId, doi).get(0);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getArticleVolumeNoIssueNo:" + e);
		}
		return issue;
	}

	@Override
	public List<SubjectCategoryData> getSecondLevelSubjectCategories(boolean featured) {
		List<SubjectCategoryData> specialtyList = null;
		try {
			specialtyList = iSubjectCategoryDAO.getSpecialities(featured);
			specialtyList = specialtyList.stream().sorted((s1, s2) -> s1.compareTo(s2)).collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSecondLevelSubjectCategories() " + e);
		}
		return specialtyList;
	}
}
