package com.mps.book.service.impl;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.book.dao.ChapterDAO;
import com.mps.book.model.Chapter;
import com.mps.book.service.ChapterService;
import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.model.Contributor;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;

@Service("chapterService")
public class ChapterServiceImpl implements ChapterService {

	private static final Logger log = LogManager.getLogger(ChapterServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Autowired
	private MemcacheClientImpl memcacheClient;

	@Autowired
	private ChapterDAO chapterDAO;

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@SuppressWarnings("unchecked")
	@Override
	public List<Chapter> getChapterList(Long bookId, HttpServletRequest request) {
		String cacheKey = null;
		List<Chapter> chapterList = null;
		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapterList", String.valueOf(bookId));
				chapterList = (List<Chapter>) memcacheClient.get(cacheKey);
			}
			if (CollectionUtils.isEmpty(chapterList)) {
				chapterList = chapterDAO.getChapterList(bookId);
				if (CollectionUtils.isNotEmpty(chapterList)) {
					chapterList = getChapterListWithAccessType(chapterList, request, bookId);
					if (cacheEnabled) {
						memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapterList);
					}
				}
			}
		} catch (Exception e) {
			log.error("Error ChapterServiceImpl : getChapterList() " + e);
		}

		return chapterList;
	}

	@Override
	public Chapter getChapterDetails(Long bookId, String chapterNo) {

		String cacheKey = null;
		Chapter chapter = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapter", String.valueOf(bookId + ":" + chapterNo));
				chapter = (Chapter) memcacheClient.get(cacheKey);
			}
			if (chapter == null) {
				chapter = chapterDAO.getChapterDetails(bookId, chapterNo);

				/*int count = subscriptionDaoImpl.getChapterPurchaseCount(chapter.getChapterId());
				if (count != 0) {
					chapter.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}*/

				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapter);
				}
			}
		} catch (Exception e) {
			log.error("Error ChapterServiceImpl : getChapterDetails() " + e);
		}

		return chapter;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Chapter> getChapterByChapterDOI(String doi) {
		List<Chapter> chapters = null;
		String cacheKey = null;
		try {
			StringBuffer articleOnlyDois = new StringBuffer();
			String[] article = doi.split(",");

			for (String s : article) {
				log.info(s);
				String[] type = s.split("type:");
				if (type[1].equalsIgnoreCase(Constants.INFO_TYPE_CHAPTER)) {
					articleOnlyDois.append(type[0]);
					articleOnlyDois.append(",");
				}

			}
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("doi", String.valueOf(doi));
				chapters = (List<Chapter>) memcacheClient.get(cacheKey);
			}
			if (chapters == null) {
				chapters = chapterDAO.getSearchChapterDataByDoi(articleOnlyDois.toString());
			  
				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapters);
				}
			}
		} catch (Exception e) {
			log.error("Class: ChapterServiceImpl   Method: getChapterByChapterDOI() " + e);

		}
		return chapters;
	}

	@Override
	public Chapter getChapterDetailById(Long chapterId) {
		Chapter chapter = null;
		String cacheKey = null;
		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapterId", String.valueOf(chapterId));
				chapter = (Chapter) memcacheClient.get(cacheKey);
			}
			if (chapter == null) {
				chapter = chapterDAO.getChapterDetailsById(chapterId);
			  
				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapter);
				}
			}
			
		} catch (Exception e) {
			log.error("Class: ChapterServiceImpl   Method: getChapterDetailById() " + e);

		}
		return chapter;
	}

	@Override
	public Chapter getChapterDetailsByPage(Long bookId, String pageNo) {

		String cacheKey = null;
		Chapter chapter = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapterPage", String.valueOf(bookId + ":" + pageNo));
				chapter = (Chapter) memcacheClient.get(cacheKey);
			}
			if (chapter == null) {
				chapter = chapterDAO.getChapterDetailsByPage(bookId, pageNo);

				/*int count = subscriptionDaoImpl.getChapterPurchaseCount(chapter.getChapterId());
				if (count != 0) {
					chapter.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}*/

				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapter);
				}
			}
		} catch (Exception e) {
			log.error("Error ChapterServiceImpl : getChapterDetailsByPage() " + e);
		}

		return chapter;
	}

	@Override
	public String getChapterPdfPath(Long chapterId) {

		String cacheKey = null;
		String chapter = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapter", String.valueOf(chapterId));
				chapter = (String) memcacheClient.get(cacheKey);
			}
			if (chapter == null) {
				chapter = chapterDAO.getChapterPdfPath(chapterId);

				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapter);
				}
			}
		} catch (Exception e) {
			log.error("Error ChapterServiceImpl : getChapterPdfPath() " + e);
		}

		return chapter;
	}

	@Override
	public List<Contributor> getChapterContributors(Long chapterId) {
		return chapterDAO.getChapterContributors(chapterId);
	}

	private List<Chapter> getChapterListWithAccessType(List<Chapter> chapterList, HttpServletRequest request, Long bookId) {

		String strategyType = (String) request.getAttribute("strategyType");
		if (CollectionUtils.isNotEmpty(chapterList) && ("Subscribed".equals(strategyType) || "Open".equals(strategyType) || "Free".equals(strategyType))) {
			chapterList.forEach(a -> a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED));
		} else {
			String instituteId = ScholarStorUtilities.getInstituteId(request);

			if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId)) {
				List<Long> chapterPurchaseList = subscriptionDaoImpl.getChapterPurchaseList(bookId, Long.valueOf(instituteId));
				if (CollectionUtils.isNotEmpty(chapterPurchaseList)) {
					chapterList.forEach(a -> {
						if (chapterPurchaseList.contains(a.getChapterId())) {
							a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
						}
					});
				}
			} else {
				long userId = ScholarStorUtilities.getUserId(request);
				if (userId != 0) {
					List<Long> chapterPurchaseList = subscriptionDaoImpl.getUserChapterPurchaseList(bookId, userId);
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

		return chapterList;
	}

	@Override
	public List<Chapter> getChaptersBySection(Long bookId, Long sectionId, HttpServletRequest request) {
		List<Chapter> chapterList = null;
		try {

			chapterList = chapterDAO.getChapters(bookId, sectionId);
			if (CollectionUtils.isNotEmpty(chapterList)) {
				chapterList = getChapterListWithAccessType(chapterList, request, bookId);
			}
		} catch (Exception e) {
			log.error("Class ChapterServiceImpl : getChaptersBySection(): " + e.getMessage());
		}
		return chapterList;
	}

	@Override
	public List<Chapter> getChaptersByVolume(Long bookId, Long volumeId, HttpServletRequest request) {
		List<Chapter> chapterList = null;
		try {

			chapterList = chapterDAO.getChaptersByVolume(bookId, volumeId);
			if (CollectionUtils.isNotEmpty(chapterList)) {
				chapterList = getChapterListWithAccessType(chapterList, request, bookId);
			}
		} catch (Exception e) {
			log.error("Class ChapterServiceImpl : getChaptersByVolume(): " + e.getMessage());
		}
		return chapterList;
	}

	@Override
	public List<Chapter> getFavBookMarksDetails(Long userId, int startCount, int itemPerPage, SessionTrackingObject sto) {
		List<Chapter> chapterList = null;
		try {
			chapterList = chapterDAO.getFavBookMarksDetails(userId, startCount, itemPerPage, sto);
		} catch (Exception e) {
			log.error("Class ChapterServiceImpl : getFavBookMarksDetails(): " + e.getMessage());
		}
		return chapterList;
	}

	@Override
	public List<Chapter> getBookMarksCount(Long userId, SessionTrackingObject sto) {
		List<Chapter> countList = null;
		try {
			countList = chapterDAO.getBookMarksCount(userId, sto);

		} catch (Exception e) {
			log.error("Class ReaderServiceImpl getBookMarksCount() " + e.getMessage());
		}
		return countList;
	}

	@Override
	public void deleteBookMarks(Long bkId, Long userId) {
		try {
			chapterDAO.deleteBookMarks(bkId, userId);

		} catch (Exception e) {
			log.error("Class ChapterServiceImpl : deleteBookMarks(): " + e.getMessage());
		}
	}
}
