package com.mps.journal.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.dao.IAuthorDao;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.SocietyDAO;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.StaticPages;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.service.webservice.TopArtifactSearchService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.dao.ArticleReferenceDao;
import com.mps.journal.dao.IHighlightedFiguresDao;
import com.mps.journal.dao.IssueDao;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.journal.service.ArticleService;

@Service("articleService")
public class ArticleServiceImpl implements ArticleService {

	private static final Logger log = LogManager.getLogger(ArticleServiceImpl.class);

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
	private ArticleDao articleDao;

	@Autowired
	private JournalDao journalDao;

	@Autowired
	SocietyDAO societyDAO;

	@Autowired
	private IHighlightedFiguresDao ibrowseHighlightedFiguresDao;

	@Autowired
	private IssueDao issueDao;

	@Autowired
	IAuthorDao iAuthorDao;

	@Autowired
	private TopArtifactSearchService topArticleSearchService;

	@Autowired
	ArticleReferenceDao articleReferenceDao;

	@Override
	public List<Article> getRecentArticleByJournalId(Long journalId, int limit) {
		return articleDao.getRecentArticleByJournalId(journalId, limit);
	}

	@Override
	public String getArticleDOis(Long journalId, String issueNumber, String volNumber) {
		List<Article> articlesWithDoiOnly = null;
		try {
			articlesWithDoiOnly = articleDao.getArticleDoisByJournalIdIssueNo(journalId, issueNumber, volNumber);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getArticleDOis() " + e);
		}
		return ScholarStorUtilities.convert(articlesWithDoiOnly);
	}

	@Override
	public int getNoOfArticleByJournalId(Long jId) {
		int count = 0;
		try {

			long journalId = jId;
			List<Long> journalIdList = journalDao.getChangedJournalId(jId);

			if (journalIdList != null && !journalIdList.isEmpty() && journalIdList.get(0).longValue() != 0) {
				journalId = journalIdList.get(0).longValue();
			}
			count = articleDao.getArticleCountByJournal(journalId);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getNoOfArticleByJournalId:" + e);
		}
		return count;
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
	public int getArticleCount(Long journalId, String issueNumber, String volNumber) {
		int count = 0;
		List<Article> articlesWithDoiOnly = null;
		try {
			articlesWithDoiOnly = articleDao.getArticleDoisByJournalIdIssueNo(journalId, issueNumber, volNumber);
			if (CollectionUtils.isNotEmpty(articlesWithDoiOnly)) {
				count = articlesWithDoiOnly.size();
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getArticleDOis() " + e);
		}
		return count;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<TopArtifactSearchResult> getJournalTopArticles(TopArtifactSearchDTO topArticleSearchDTO) {

		List<TopArtifactSearchResult> getJournalTopArticlesCount = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("JournalTopArticles", String.valueOf(topArticleSearchDTO.hashCode()));
			getJournalTopArticlesCount = (List<TopArtifactSearchResult>) memcacheClient.get(cacheKey);

			if (CollectionUtils.isEmpty(getJournalTopArticlesCount)) {
				try {
					getJournalTopArticlesCount = topArticleSearchService.getSearchResults(topArticleSearchDTO);
					if (CollectionUtils.isNotEmpty(getJournalTopArticlesCount)) {
						for (TopArtifactSearchResult topArticle : getJournalTopArticlesCount) {
							topArticle.setDoi(topArticle.getLabel().split("doi/")[1]);
							String title = iBrowseDao.getArticleTitle(topArticle.getLabel().split("doi/")[1]);
							topArticle.setTitle(title);
						}
						memcacheClient.set(cacheKey, CacheUtil.cacheExpiryInHours(Constants.CACHEEXPIRY_INHOURS_12), getJournalTopArticlesCount);
					}
				} catch (Exception e) {
					log.error("Class: JournalServiceImpl   Method: getJournalTopArticles() " + e);
				}
			}
		} else {
			try {
				getJournalTopArticlesCount = topArticleSearchService.getSearchResults(topArticleSearchDTO);
				if (CollectionUtils.isNotEmpty(getJournalTopArticlesCount)) {
					for (TopArtifactSearchResult topArticle : getJournalTopArticlesCount) {
						topArticle.setDoi(topArticle.getLabel().split("doi/")[1]);
						String title = iBrowseDao.getArticleTitle(topArticle.getLabel().split("doi/")[1]);
						topArticle.setTitle(title);
					}
				}
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getJournalTopArticles() " + e);
			}
		}

		return getJournalTopArticlesCount;
	}

	@Override
	public List<String> getArticleDoi(Long jId) {
		return iBrowseDao.getarticleDoi(jId);
	}

	@Override
	public List<Article> getJournalArticleData(Long journalId) {
		List<Article> articleWithJournal = new ArrayList<>();
		try {
			List<Journal> allJournals = iBrowseDao.getJournalSideList();
			for (Journal journal : allJournals) {
				Article articleData = iBrowseDao.getLatestArticleByJournalId(journal.getJournalId());
				if (articleData != null && (journalId == 0 || journal.getJournalId() != journalId)) {
					articleData.setJournalId(journal.getJournalId());
					articleData.setjTitle(journal.getJournalTitle());
					articleData.setJournalCode(journal.getJournalCode());
					articleData.setjCodeAlias(journal.getJournalCodeAlias());
					articleWithJournal.add(articleData);
				}
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getJournalArticleData() " + e);
		}
		return articleWithJournal;
	}

	@Override
	public Map<String, List<Article>> getArticlesByJid(Long journalId, int limit) {
		Map<String, List<Article>> articleTypeMap = new HashMap<>();
		try {
			List<Article> articles = articleDao.getArticlesByJournalId(journalId);
			List<HighlightedFigure> highlightedFigure;
			StringBuilder highFigPath;
			HighlightedFigure highFig;

			for (Article article : articles) {
				article.setTitle(StringUtils.abbreviate(article.getTitle(), Constants.TEXT_LENGTH_60));
				highlightedFigure = ibrowseHighlightedFiguresDao.getHighlightedFigure(article.getArticleDoi(), 1);
				highFigPath = new StringBuilder("/");
				if (CollectionUtils.isNotEmpty(highlightedFigure)) {
					highFig = highlightedFigure.get(0);
					highFigPath.append(publisherCode).append("/journals/").append(article.getJournalCode()).append("/").append(article.getArtVolume()).append("/").append(article.getIssueNumber()).append("/");
					highFigPath.append(article.getArticleDoi().split("/")[1]).append("/").append("graphic").append("/");
					article.setImageAbsPath(highFigPath + highFig.getImage());
				}

				if (articleTypeMap.containsKey(article.getArticleType())) {
					if (articleTypeMap.get(article.getArticleType()).size() < 6) {
						articleTypeMap.get(article.getArticleType()).add(article);
					}
				} else {
					List<Article> articleList = new ArrayList<>();
					articleList.add(article);
					articleTypeMap.put(article.getArticleType(), articleList);
				}

			}

		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getArticlesByJid() " + e);
		}

		return articleTypeMap;
	}

	@Override
	public List<Article> getArticlesByJidAndMenuID(Long journalId, int articleTypeMenuId) {
		List<Article> articlesMenuId = null;
		try {
			articlesMenuId = articleDao.getArticlesByJournalIdMenuId(journalId, articleTypeMenuId);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getArticlesByJidAndMenuID() " + e);
		}
		return articlesMenuId;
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
	public List<String> getAllCurrentIssueArticleList(String url, String type) {
		return articleDao.getAllCurrentIssueArticleList(url, type);
	}

	@Override
	public int getAopArticleCount(Long journalId) {
		int aopArticleList = 0;
		try {
			aopArticleList = iBrowseDao.getAopArticlesCount(journalId);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getAopArticleSueCount(,) " + e);
		}
		return aopArticleList;
	}

	@Override
	public Map<String, List<Article>> getPublicationArticlesList(Long issueId) {
		Map<String, List<Article>> articleTypeMap;
		articleTypeMap = new LinkedHashMap<>();
		List<Article> articlesList = null;
		try {
			articlesList = articleDao.getPublicationArticlesList(issueId);
			StringBuilder sb = new StringBuilder();
			for (Article article : articlesList) {
				sb.append(article.getArticleId() + ",");
			}

			if (CollectionUtils.isNotEmpty(articlesList)) {
				for (Article article : articlesList) {
					String subject = article.getSubject().getValue();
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
			log.error("Class: JournalServiceImpl   Method: getPublicationArticlesList() " + e);
		}
		return articleTypeMap;
	}

	@Override
	public String getArticlePdfPath(String articleDoi) {
			return articleDao.getArticlePdf(articleDoi);
	}

	@Override
	public Object updateViewCount(String articleDOI) {
		return articleDao.updateArticleViewCount(articleDOI);
	}

	@Override
	public Long getArticleDetailsByDoi(String jCode, String doi) {
		return articleDao.getArticledetailsByDOI(jCode, doi);
	}

}