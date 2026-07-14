
package com.mps.journal.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.comparator.IssueNumberComparator;
import com.mps.common.dao.EditorDAO;
import com.mps.common.dao.IAuthorDao;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.IBrowseNewsFeatureDao;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.dao.SocietyDAO;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.Advertisement;
import com.mps.common.model.AdvertisementDTO;
import com.mps.common.model.Author;
import com.mps.common.model.Contributor;
import com.mps.common.model.Editor;
import com.mps.common.model.LabelValue;
import com.mps.common.model.NewsFeature;
import com.mps.common.model.NewsFeatureDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.StaticPages;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.service.webservice.TopArtifactSearchService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.S3Detail;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.dao.ArticleReferenceDao;
import com.mps.journal.dao.IArticlePurchaseDAO;
import com.mps.journal.dao.ISupplementaryFileInfoDAO;
import com.mps.journal.dao.IssueDao;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.InvoiceDTO;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalMetrics;
import com.mps.journal.model.JournalSetting;
import com.mps.journal.model.JournalStats;
import com.mps.journal.model.PlaceOrder;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.journal.service.JournalService;
import com.mps.video.dao.VideoDAO;
import com.mps.video.model.Video;
import com.mps.video.util.VideoResourceUtil;

@Service("journalService")
public class JournalServiceImpl implements JournalService {

	private static final Logger log = LogManager.getLogger(JournalServiceImpl.class);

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

	@Autowired
	private MemcacheClientImpl memcacheClient;

	@Autowired
	private IBrowseDao iBrowseDao;

	@Autowired
	private JournalDao journalDao;

	@Autowired
	SocietyDAO societyDAO;

	@Autowired
	private IBrowseNewsFeatureDao ibrowseNewsFeatureDao;

	@Autowired
	private IssueDao issueDao;

	@Autowired
	private ArticleDao articleDao;

	@Autowired
	IAuthorDao iAuthorDao;

	@Autowired
	EditorDAO editorDAO;
	
	@Autowired
	VideoDAO videoDAO;

	@Autowired
	private ISupplementaryFileInfoDAO iSupplementaryFileDao;

	@Autowired
	private TopArtifactSearchService topArtifactSearchService;

	@Autowired
	ArticleReferenceDao articleReferenceDao;

	@Autowired
	ContentBrowseService contentBrowseService;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;
	
	@Autowired
	private IArticlePurchaseDAO articlePurchaseDAO;
	

	@Override
	public Map<String, Journal> getJournalDetailsSub(String awsUrl, String cloudFrontUrl, String... pubType) {
		Map<String, Journal> nameidMap = null;
		try {
			List<Journal> journalList = journalDao.getAllPublications(pubType);
			if (journalList != null && !journalList.isEmpty()) {
				nameidMap = journalList.stream().map(journal -> {
					journal.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journal, awsUrl, cloudFrontUrl));
					journal.setJournalSubject(StringUtils.isNotEmpty(journal.getJournalSubject()) ? journal.getJournalSubject().replaceAll(",", " ") : "");
					journal.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journal.getDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
					return journal;
				}).collect(Collectors.toMap(Journal::getJournalCode, Function.identity()));
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalDetailsSub() :" + e);
		}
		return nameidMap;
	}

	@Override
	public List<Journal> getJournalByIds(String journalIds) {
		List<Journal> journals = null;
		try {
			journals = journalDao.getJournalInfoByJournalId(journalIds);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalByIds:" + e);
		}
		return journals;
	}

	@Override
	public Journal getJournalDetailById(Long journalId) {
		Journal journal = null;
		// >>>CACHE ADDED: journalDetailById:<id>, 24h
		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("journalDetailById", String.valueOf(journalId));
			// First check cache
			journal = (Journal) memcacheClient.get(cacheKey);
			if (journal == null) {
				// Cache miss -> Fetch from DB
				try {
					List<Journal> journals = journalDao.getJournalInfoByJournalId(String.valueOf(journalId));
					if (CollectionUtils.isNotEmpty(journals)) {
						journal = journals.get(0);
						// Store in cache
						memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, journal);
					}
				} catch (Exception e) {
					log.error("JournalServiceImpl.getJournalDetailById:", e);
				}
			}
			// Cache hit -> directly return cached object
		} else {
			// Cache disabled -> always fetch from DB
			try {
				List<Journal> journals = journalDao.getJournalInfoByJournalId(String.valueOf(journalId));
				if (CollectionUtils.isNotEmpty(journals)) {
					journal = journals.get(0);
				}
			} catch (Exception e) {
				log.error("JournalServiceImpl.getJournalDetailById:", e);
			}
		}
		return journal;
	}

	@Override
	public Journal getJournalDetailByArticleDOI(String articleDOI) {
		Journal journal = null;
		try {
			String journalCode = journalDao.getJournalCodeByArtId(articleDOI);
			journal = journalDao.getJournalDetailInfoByCode(journalCode);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalDetailByArticleDOI:" + e);
		}
		return journal;
	}

	@Override
	public List<NewsFeature> getJournalNews(Long journalId, int limit) {
		List<NewsFeature> newsfeature = null;
		try {
			newsfeature = ibrowseNewsFeatureDao.getJournalNews(journalId, limit);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalNews:" + e);
		}
		return newsfeature;
	}

	@Override
	public String getJournalSettingValues(String settingName, Long journalId) {
		String jTitleOrDescription = "";

		try {
			jTitleOrDescription = journalDao.getJournalSettingValues(settingName, journalId);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getJournalSettingValues() " + e);
		}
		return jTitleOrDescription;
	}

	@Override
	public List<Journal> getRecentJournalByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName,SessionTrackingObject sto, String... pubType) {
		List<Journal> recentJournalList = null;
		// >>>CACHE ADDED: recentJournals:<pubCode>:<category>, 12h
		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("recentJournals", publisherCode + ":" + (catagoryName != null ? catagoryName : "all"));
			// First check cache
			@SuppressWarnings("unchecked")
			List<Journal> cached = (List<Journal>) memcacheClient.get(cacheKey);
			if (cached != null) {
				// Cache hit -> return directly
				return cached;
			}
			// Cache miss -> fetch from DB
			try {
				recentJournalList = journalDao.getRecentJournalByPubCode(publisherCode, count, featured, catagoryName, sto, pubType);
				if (CollectionUtils.isNotEmpty(recentJournalList)) {
					for (Journal journalDetail : recentJournalList) {
						if (StringUtils.isNotBlank(journalDetail.getJournalLogo())) {
							journalDetail.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetail, useAWSS3, cloudfrontURL));
						}
						journalDetail.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalDetail.getDescription()), 65, ' ', ' ', Constants.ELLIPSIS));
						journalDetail.setJournalType(pubType.length > 0 ? Constants.PUB_TYPE_PROCEEDING : Constants.PUB_TYPE_JOURNAL);
					}
					// Store in cache
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_12, recentJournalList);
				}
			} catch (Exception e) {
				log.error("JournalServiceImpl.getRecentJournalByPubCode() : " + e);
			}
		} else {
			// Cache disabled -> always fetch from DB
			try {
				recentJournalList = journalDao.getRecentJournalByPubCode(publisherCode, count, featured, catagoryName, sto, pubType);
				if (CollectionUtils.isNotEmpty(recentJournalList)) {
					for (Journal journalDetail : recentJournalList) {
						if (StringUtils.isNotBlank(journalDetail.getJournalLogo())) {
							journalDetail.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetail, useAWSS3, cloudfrontURL));
						}
						journalDetail.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalDetail.getDescription()), 65, ' ', ' ', Constants.ELLIPSIS));
						journalDetail.setJournalType(pubType.length > 0 ? Constants.PUB_TYPE_PROCEEDING : Constants.PUB_TYPE_JOURNAL);
					}
				}
			} catch (Exception e) {
				log.error("JournalServiceImpl.getRecentJournalByPubCode() : " + e);
			}
		}
		return recentJournalList;
	}

	@Override
	public Issue getIssueDetailByJournalVolumeIssue(Long journalId, String volNumber, String issueNumber) {
		Issue issue = null;
		// >>>CACHE ADDED: issueDetail:<id>:<vol>:<issue>, 24h
		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("issueDetail", journalId + ":" + volNumber + ":" + issueNumber);
			// First check cache
			issue = (Issue) memcacheClient.get(cacheKey);
			if (issue == null) {
				// Cache miss -> fetch from DB
				try {
					List<Issue> issueList = issueDao.getIssueDetailByJournalVolume(journalId, volNumber, issueNumber);
					if (CollectionUtils.isNotEmpty(issueList)) {
						issue = issueList.get(0);
						// Store in cache
						memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, issue);
					}
				} catch (Exception e) {
					log.error("Class: JournalServiceImpl   Method: getIssueDetailByJournalVolumeIssue() " + e);
				}
			}
			// Cache hit -> directly return cached object
		} else {
			// Cache disabled -> always fetch from DB
			try {
				List<Issue> issueList = issueDao.getIssueDetailByJournalVolume(journalId, volNumber, issueNumber);
				if (CollectionUtils.isNotEmpty(issueList)) {
					issue = issueList.get(0);
				}
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getIssueDetailByJournalVolumeIssue() " + e);
			}
		}
		return issue;
	}

	@Override
	public String getVolumeYearByVolumeNo(String volumeNo) {
		return iBrowseDao.getVolumeYearByVolumeNo(volumeNo);
	}

	@Override
	public List<Society> getSocietyDetails(Long jId) {
		List<Society> society = null;
		// >>>CACHE ADDED: societyJournal:<id>, 24h
		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("societyJournal", String.valueOf(jId));
			// First check cache
			@SuppressWarnings("unchecked")
			List<Society> cached = (List<Society>) memcacheClient.get(cacheKey);
			if (cached != null) {
				// Cache hit -> return directly
				return cached;
			}
			// Cache miss -> fetch from DB
			try {
				society = societyDAO.getSocietyDetailByJournalId(jId);
				if (CollectionUtils.isNotEmpty(society)) {
					// Store in cache
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, society);
				}
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getSocietyDetails() " + e.getMessage());
			}
		} else {
			// Cache disabled -> always fetch from DB
			try {
				society = societyDAO.getSocietyDetailByJournalId(jId);
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getSocietyDetails() " + e.getMessage());
			}
		}
		return society;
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

//	JAYP-338
	public Journal getLens_urlbyJcode (String jCode) {
		return journalDao.getLens_url(jCode);
	}

	@Override
	public List<SupplementaryFileInformation> getJournalSuppFileInformation(Long journalId) {
		List<SupplementaryFileInformation> suppFileinfoList = null;
		try {
			suppFileinfoList = iSupplementaryFileDao.getJournalSuppFileInformation(journalId);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getJournalSuppFileInformation() " + e);

		}

		return suppFileinfoList;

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
	public String getDisclimerValue(Long journalId) {
		String disclimerValue = null;
		try {
			disclimerValue = journalDao.getDisclimerValue(journalId);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getDisclimerValue:" + e);
		}
		return disclimerValue;
	}
	

	@Override
	public Map<String, Long> getJournalCodeIdMap() {
		Map<String, Long> journalIdAndCode = new HashMap<>();
		try {
			List<Journal> journals = journalDao.getJournalIdCode();
			if (CollectionUtils.isNotEmpty(journals)) {
				for (Journal journal : journals) {
					journalIdAndCode.put(journal.getJournalCode(), journal.getJournalId());
				}

			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalIdCodeMap:" + e);
		}
		return journalIdAndCode;
	}

	@Override
	public Map<String, Issue> archiveMapVolYear(Long journalId) {
		Map<String, Issue> volumeSettingMap = new LinkedHashMap<>();
		try {
			List<Issue> volumeList = issueDao.getVolumeList(journalId);
			if (CollectionUtils.isNotEmpty(volumeList)) {
				for (Issue volData : volumeList) {
					volumeSettingMap.put(volData.getVolumeNumber(), volData);
				}
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.archiveMapVolYear:" + e);
		}
		return volumeSettingMap;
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
	public Advertisement getJournalAdvertisement(Long journalId) {
		Advertisement adData = null;
		AdvertisementDTO advertisementDTO = new AdvertisementDTO();
		// >>>CACHE ADDED: journalAdvertisement:<id>, 24h
		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("journalAdvertisement", String.valueOf(journalId));
			// First check cache
			adData = (Advertisement) memcacheClient.get(cacheKey);
			if (adData == null) {
				// Cache miss -> fetch from DB
				try {
					advertisementDTO.setJournalId(journalId);
					advertisementDTO.setShowOnArticle("");
					adData = iBrowseDao.getAdvertisements(advertisementDTO);
					if (adData != null) {
						// Store in cache
						memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, adData);
					}
				} catch (Exception e) {
					log.error("Class: JournalServiceImpl   Method: getJournalAdvertisment() " + e);
				}
			}
			// Cache hit -> directly return cached object
		} else {
			// Cache disabled -> always fetch from DB
			try {
				advertisementDTO.setJournalId(journalId);
				advertisementDTO.setShowOnArticle("");
				adData = iBrowseDao.getAdvertisements(advertisementDTO);
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getJournalAdvertisment() " + e);
			}
		}
		return adData;
	}

	@Override
	public Map<String, String> getNewsArchive(String jCode) {
		Map<String, String> newsArchiveMap = new HashMap<>();
		List<NewsFeatureDTO> newsFeature = null;
		try {
			newsFeature = ibrowseNewsFeatureDao.getNewsArchive(jCode);
			if (CollectionUtils.isNotEmpty(newsFeature)) {
				for (NewsFeatureDTO newsArchive : newsFeature) {
					newsArchiveMap.put(newsArchive.getArchivekey(), newsArchive.getArchiveValue());
				}
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getNewsAction() " + e);
		}
		return newsArchiveMap;
	}

	@Override
	public Map<String, String> getJournalCodeNameMap() {

		Map<String, String> journalMap = new HashMap<>();
		List<Journal> journalDetails = new ArrayList<>();
		try {
			journalDetails = journalDao.getJournalIdCode();
			if (!CollectionUtils.isEmpty(journalDetails)) {
				for (Journal journal : journalDetails) {
					journalMap.put(journal.getJournalCode(), journal.getJournalTitle());
				}
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getJournalCodeNameMap() " + e);
		}

		return journalMap;
	}

	@Override
	public JournalMetrics getJournalPlatformData(Long journalId) {
		JournalMetrics journalMetrics = null;
		try {
			journalMetrics = iBrowseDao.getJournalPlatformData(journalId);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getJournalPlatformData() " + e);
		}
		return journalMetrics;
	}

	@Override
	public JournalMetrics getJournalPlatformDataViewCount(JournalMetrics journalMetrics, TopArtifactSearchDTO topArtifactSearchDTO) {

		JournalMetrics getJournalPlatformDataCount = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("JournalPlatformData", String.valueOf(journalMetrics.hashCode()));
			getJournalPlatformDataCount = (JournalMetrics) memcacheClient.get(cacheKey);

			if (getJournalPlatformDataCount == null) {
				int viewCount = 0;
				int uniqueViewCount = 0;
				List<TopArtifactSearchResult> topArticles = null;
				try {
					topArticles = topArtifactSearchService.getSearchResults(topArtifactSearchDTO);
					if (CollectionUtils.isNotEmpty(topArticles)) {
						for (TopArtifactSearchResult topArticle : topArticles) {
							viewCount += Integer.parseInt(topArticle.getNb_visits());
							uniqueViewCount += Integer.parseInt(topArticle.getNb_hits());
						}
						journalMetrics.setViewsCount(viewCount);
						journalMetrics.setUniqueViewsCount(uniqueViewCount);
						getJournalPlatformDataCount = journalMetrics;
						memcacheClient.set(cacheKey, CacheUtil.cacheExpiryInHours(Constants.CACHEEXPIRY_INHOURS_12), getJournalPlatformDataCount);
					}
				} catch (Exception e) {
					log.error("Class: JournalServiceImpl   Method: getJournalPlatformDataViewCount() " + e);
				}
			}
		} else {
			int viewCount = 0;
			int uniqueViewCount = 0;
			List<TopArtifactSearchResult> topArticles = null;
			try {
				topArticles = topArtifactSearchService.getSearchResults(topArtifactSearchDTO);
				if (CollectionUtils.isNotEmpty(topArticles)) {
					for (TopArtifactSearchResult topArticle : topArticles) {
						viewCount += Integer.parseInt(topArticle.getNb_visits());
						uniqueViewCount += Integer.parseInt(topArticle.getNb_hits());
					}
					journalMetrics.setViewsCount(viewCount);
					journalMetrics.setUniqueViewsCount(uniqueViewCount);
					getJournalPlatformDataCount = journalMetrics;
				}
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getJournalPlatformDataViewCount() " + e);
			}
		}
		return getJournalPlatformDataCount;
	}

	@Override
	public List<Journal> getAllJournal() {
		return journalDao.getAllPublications();
	}

	@Override
	public String getJournalCodeByArtDOI(String doi) {
		return journalDao.getJournalCodeByArtId(doi);
	}

	@Override
	public Map<String, List<Issue>> getPreviousIssueMap(Long jId, int startCount, int paginationListCount) {
		Map<String, List<Issue>> archiveMap = null;
		try {
			List<Long> volumeIds = issueDao.getArchiveVolumeList(jId, startCount, paginationListCount);
			List<Issue> issueList = issueDao.getArchiveIssueList(StringUtils.join(volumeIds, ","));
			// Collections.sort(issueList, new IssueNumberComparator());
			if (CollectionUtils.isNotEmpty(issueList)) {
				archiveMap = new LinkedHashMap<>();
				List<Issue> newList;
				for (Issue issue : issueList) {
					if (archiveMap.containsKey(issue.getVolumeNumber())) {
						newList = archiveMap.get(issue.getVolumeNumber());
						newList.add(issue);
						archiveMap.put(issue.getVolumeNumber(), newList);
					} else {
						newList = new ArrayList<>();
						newList.add(issue);
						archiveMap.put(issue.getVolumeNumber(), newList);
					}
				}
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getPreviousIssueMap(,) " + e);
		}
		return archiveMap;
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
	public Issue getArticleVolumeIssueByArticleId(Long articleId) {
		List<Issue> issue = null;
		try {
			issue = issueDao.getArticleVolumeIssueByArticleId(articleId);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getArticleVolumeNoIssueNo:" + e);
		}
		if (CollectionUtils.isNotEmpty(issue)) {
			return issue.get(0);
		}
		return null;
	}

	@Override
	public Issue getLatestVolumeIssue(Long journalId) {
		Issue issue = null;
		if (cacheEnabled) {
			// >>>CACHE MODIFIED: key latestIssue:<id>, changed expiry from 1h -> 12h
			String cacheKey = CacheUtil.createCacheKey("latestIssue", String.valueOf(journalId));
			issue = (Issue) memcacheClient.get(cacheKey);
			if (issue == null) {
				try {
					issue = iBrowseDao.getLatestVolumeIssue(journalId);
					if (issue != null) {
						memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_12, issue);
					}
				} catch (Exception e) {
					log.error("Class: JournalServiceImpl   Method: getLatestVolumeIssue() " + e);
				}
			}
			// <<<CACHE END
		} else {
			try {
				issue = iBrowseDao.getLatestVolumeIssue(journalId);
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getLatestVolumeIssue() " + e);
			}
		}
		return issue;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Journal> getJournalSideList() {

		List<Journal> journalList = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("journalSideList", String.valueOf("journalSideList".hashCode()));
			journalList = (List<Journal>) memcacheClient.get(cacheKey);

			if (journalList == null || journalList.isEmpty()) {
				try {
					journalList = iBrowseDao.getJournalSideList();
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, journalList);
				} catch (Exception e) {
					log.error("Class: JournalServiceImpl   Method: getJournalSideList()" + e);
				}
			}
		} else {
			try {
				journalList = iBrowseDao.getJournalSideList();
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getJournalSideList()" + e);
			}
		}

		return journalList;
	}

	@Override
	public String getRelatedJournalCodes(String journalCode) {
		Journal jrn = getJournalDetailByCode(journalCode);
		LabelValue journalIdCodePair = journalDao.getJournalIdList(jrn.getJournalId());
		return journalIdCodePair.getValue();
	}

	@Override
	public LabelValue getJournalCodeArticleUrl(Long articleId) {
		return iBrowseDao.getJournalCodeArticleUrl(articleId);
	}

	@Override
	public Advertisement getAdvertisement(Long journalId) {
		// >>>CACHE ADDED: uncommented and fixed with cacheEnabled guard, key JournalAdvertisement:<id>, 24h
		if (!cacheEnabled) {
			return iBrowseDao.getAdvertisement(journalId);
		}
		String cacheKey = CacheUtil.createCacheKey("JournalAdvertisement", String.valueOf(journalId));
		Advertisement advertisement = (Advertisement) memcacheClient.get(cacheKey);
		if (advertisement == null) {
			try {
				advertisement = iBrowseDao.getAdvertisement(journalId);
				if (advertisement != null) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, advertisement);
				}
			} catch (Exception e) {
				log.error("Class: JournalServiceImpl   Method: getAdvertisement() " + e);
			}
		}
		// <<<CACHE END
		return advertisement;
	}

	@Override
	public List<String> getAllVolumeDetailByJournalId(Long journalId, String volumeNo) {
		return iBrowseDao.getAllVolumeDetailByJournalId(journalId, volumeNo);
	}

	@Override
	public List<Issue> getIssueDetails(Long journalId, String volumeNo) {
		List<Issue> volumeNoIssueNoList = null;
		try {
			long jrnId = journalId;
			List<Long> journalIdList = journalDao.getChangedJournalId(journalId);

			if (journalIdList != null && !journalIdList.isEmpty()) {
				if (journalIdList.get(0).longValue() != 0) {
					jrnId = journalIdList.get(0).longValue();
				}
			}
			LabelValue journalIdCodePair = journalDao.getJournalIdList(jrnId);
			volumeNoIssueNoList = iBrowseDao.getVolumeNoIssueNoList(journalIdCodePair.getLabel(), volumeNo);
			Iterator<Issue> itr = volumeNoIssueNoList.iterator();
			while (itr.hasNext()) {
				Issue iss = itr.next();
				if (iss.getArticleCount() == 0) {
					itr.remove();
				}
			}
			Collections.sort(volumeNoIssueNoList, new IssueNumberComparator());
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getIssueDetails(,) " + e);
		}
		return volumeNoIssueNoList;
	}

	@Override
	public Map<String, String> getVolumeYearMap(Long journalId) {
		Map<String, String> volumeYearMap = new HashMap<>();
		try {
			long jrnId = journalId;
			List<Long> journalIdList = journalDao.getChangedJournalId(journalId);

			if (journalIdList != null && !journalIdList.isEmpty() && journalIdList.get(0).longValue() != 0) {
				jrnId = journalIdList.get(0).longValue();
			}
			LabelValue journalIdCodePair = journalDao.getJournalIdList(jrnId);
			List<LabelValue> volumeYearList = iBrowseDao.getVolumeYearMap(journalIdCodePair.getLabel());

			// Label : Volume No & Value : Merged Year
			for (LabelValue labelValue : volumeYearList) {
				if (StringUtils.isNotBlank(labelValue.getValue())) {
					volumeYearMap.put(labelValue.getLabel(), getVolumeYear(labelValue.getValue()));
				}
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getVolumeYearMap(,) " + e);
		}
		return volumeYearMap;
	}

	private String getVolumeYear(String year) {
		String[] splitedYear = year.split("-");
		Arrays.sort(splitedYear);
		if (splitedYear.length > 1) {
			return splitedYear[0] + "-" + splitedYear[splitedYear.length - 1].substring(2);
		} else {
			return year;
		}
	}

	@Override
	public LabelValue getChangedJournalIdByTitle(String jCode) {
		return journalDao.getChangedJournalIdByTitle(jCode);
	}

	@Override
	public LabelValue getChangedJournalIdByCode(String jCode) {

		LabelValue changedJournal = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("ChangedJournal", String.valueOf(jCode.hashCode()));
			changedJournal = (LabelValue) memcacheClient.get(cacheKey);

			if (changedJournal == null) {
				try {
					changedJournal = journalDao.getChangedJournalIdByCode(jCode);
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, changedJournal);
				} catch (Exception e) {
					log.error("JournalServiceImpl.getChangedJournalIdByCode(): " + e);
				}
			}
		} else {
			try {
				changedJournal = journalDao.getChangedJournalIdByCode(jCode);
			} catch (Exception e) {
				log.error("JournalServiceImpl.getChangedJournalIdByCode(): " + e);
			}
		}

		return changedJournal;
	}

	@Override
	public List<String> getRelatedJournalTitles(Long journalId) {
		return journalDao.getRelatedJournalTitles(journalId);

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
	public Journal getJournalCodeByIssn(String issn) {
		return journalDao.getJournalCodeByIssn(issn);
	}

	@Override
	public Journal getJournalDetailsByJournalTitle(String jTitle) {
		return journalDao.getJournalDetailsByJournalTitle(jTitle);
	}

	@Override
	public List<String> getJournalCodeList(Long jId) {
		List<String> journalList = null;
		try {
			Long journalId = jId;
			List<Long> journalIdList = journalDao.getChangedJournalId(jId);

			if (journalIdList != null && !journalIdList.isEmpty() && journalIdList.get(0) != 0L) {
				journalId = journalIdList.get(0);
			}

			LabelValue journalIdCodePair = journalDao.getJournalIdList(journalId);
			String jCodes = journalIdCodePair.getValue();
			String[] jC = jCodes.split(" ");
			journalList = new ArrayList<>();
			for (String jCs : jC) {
				journalList.add(jCs.replace("\"", "").trim());
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getPreviousIssueMap(,) " + e);
		}
		return journalList;
	}

	@Override
	public List<String> getNextPreviousIssueList(Long jId) {
		List<String> nextPreviousIssueList = new ArrayList<>();
		List<LabelValue> labelValueList = null;
		try {
			Long journalId = jId;
			List<Long> journalIdList = journalDao.getChangedJournalId(jId);

			if (journalIdList != null && !journalIdList.isEmpty() && journalIdList.get(0) != 0L) {
				journalId = journalIdList.get(0);
			}
			labelValueList = iBrowseDao.getNextPreviousIssueList(journalId);
			if (labelValueList != null && !labelValueList.isEmpty()) {
				for (LabelValue labelValue : labelValueList) {
					if (!"0".equals(labelValue.getValue())) {
						nextPreviousIssueList.add(labelValue.getLabel());
					}
				}
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getNextPreviousIssueList() " + e);
		}
		return nextPreviousIssueList;
	}

	@Override
	public LabelValue getJournalCodeAliasArticleUrlByDoi(String articleDoi) {
		return journalDao.getJournalCodeAliasArticleUrlByDoi(articleDoi);
	}

	@Override
	public List<Journal> getJournalByCollection(Long collectionId, String useAWSS3, String cloudFrontUrl, String... pubType) {
		List<Journal> journalList = null;
		try {
			journalList = journalDao.getJournalByCollection(collectionId, pubType);
			if (CollectionUtils.isNotEmpty(journalList)) {
				for (Journal journalDetail : journalList) {
					if (StringUtils.isNotBlank(journalDetail.getJournalLogo())) {
						journalDetail.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetail, useAWSS3, cloudFrontUrl));
					}
					journalDetail.setJournalType(pubType.length > 0 ? Constants.PUB_TYPE_PROCEEDING : Constants.PUB_TYPE_JOURNAL);
				}
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalByCollection() : " + e);
		}
		return journalList;
	}

	@Override
	public List<String> getAllJournalSubjects(String category,SessionTrackingObject sto ) {
		try {
			return iSubjectCategoryDAO.getAllJournalSubjects(category,sto);
		} catch (Exception e) {
			log.error("JournalService.getAllJournalSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<Journal> getJournalListByCategory(String category, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType, SessionTrackingObject sto) {

		List<Journal> journalList = null;
		try {
			journalList = journalDao.getJournalListByCategory(category, startCount, itemPerPage, sortByColumn, childCategory, sortType, sto);
			if (journalList != null && !journalList.isEmpty()) {
				journalList.stream().forEach(journal -> {
					if(StringUtils.isNotBlank(journal.getJournalLogo())) {
					journal.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journal, useAWSS3, cloudfrontURL));
					journal.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journal.getDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
					}
				});
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalListByCategory() :" + e);
		}
		return journalList;
	}

	@Override
	public int getJournalListByCategoryCount(String category, String childCategory,SessionTrackingObject sto) {
		int count = 0;
		try {
			count = journalDao.getJournalListByCategoryCount(category, childCategory,sto);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getJournalListByCategoryCount() " + e);
		}
		return count;
	}

	@Override
	public List<Journal> getJournalListBySpeciality(String category, String useAWSS3, String cloudfrontURL, int startCount, int total) {

		List<Journal> journalList = null;
		try {
			journalList = journalDao.getJournalListBySpeciality(category, startCount, total);
			if (journalList != null && !journalList.isEmpty()) {
				journalList.stream().forEach(journal -> {
					journal.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journal, useAWSS3, cloudfrontURL));
					journal.setJournalSubject(StringUtils.isNotEmpty(journal.getJournalSubject()) ? journal.getJournalSubject().replaceAll(",", " ") : "");
					journal.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journal.getDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
				});
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalListBySpeciality() :" + e);
		}
		return journalList;
	}

	@Override
	public int getJournalListBySpecialityCount(String category) {
		int count = 0;
		try {
			count = journalDao.getJournalListBySpecialityCount(category);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl.getJournalListBySpecialityCount() " + e);
		}
		return count;
	}

	@Override
	public JournalStats getAllJournalStats() {
		JournalStats journalStats = null;
		try {
			journalStats = journalDao.getAllJournalStats();
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getAllJournalStats() " + e);
		}
		return journalStats;
	}

	@Override
	public List<LabelValue> fetchIssueList(Long journalId, String year) {
		List<LabelValue> issueList = null;
		try {
			issueList = issueDao.fetchIssueList(journalId, year);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getVolumeYears() " + e);
		}
		return issueList;
	}

	@Override
	public List<LabelValue> fetchIssueListForHardCopy(Long journalId, String year) {
		List<LabelValue> issueList = null;
		try {
			issueList = issueDao.fetchIssueListForHardCopy(journalId, year);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getVolumeYears() " + e);
		}
		return issueList;
	}

	@Override
	public Society getPrimarySocietyDetails(Long journalId) {
		List<Society> societyList = null;
		Society primarySociety = null;
		try {
			societyList = societyDAO.getSocietyDetailByJournalId(journalId);
			if (CollectionUtils.isNotEmpty(societyList)) {
				societyList = societyList.stream().filter(a -> "Y".equals(a.getIsPrimary())).collect(Collectors.toList());
				primarySociety = societyList.get(0);
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getPrimarySocietyDetails() " + e.getMessage());
		}
		return primarySociety;
	}

	@Override
	public List<LabelValue> fetchVolumeList(Long journalId) {
		List<LabelValue> volumeList = null;
		List<Issue> vList = null;
		try {
			vList = issueDao.getVolumeList(journalId);
			if (CollectionUtils.isNotEmpty(vList)) {
				volumeList = vList.stream().map(a -> new LabelValue(a.getVolumeNumber(), a.getYear())).collect(Collectors.toList());
			}
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: fetchVolumeList() " + e.getMessage());
		}
		return volumeList;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<String, String> getJournalMetricsSettings(Long journalId) {
		Map<String, String> journalSettingMap = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("journalMetricsSettingMap", String.valueOf(journalId.hashCode()));
			journalSettingMap = (Map<String, String>) memcacheClient.get(cacheKey);

			if (journalSettingMap == null) {
				try {
					journalSettingMap = new HashMap<>();
					List<JournalSetting> journalSettings = journalDao.getJournalMetricsSettings(journalId);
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
				List<JournalSetting> journalSettings = journalDao.getJournalMetricsSettings(journalId);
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
	public int getTotalVolumeCount(Long journalId) {
		int count = 0;
		try {
			List<Long> volumeIds = issueDao.getArchiveVolumeList(journalId, 0, 0);
			if (CollectionUtils.isNotEmpty(volumeIds)) {
				count = volumeIds.size();
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getTotalVolumeCount() " + e);
		}
		return count;
	}

	@Override
	public String generateProfomaInvoiceNo(InvoiceDTO invoice) {
		String invoiceNo = null;
		try {

			if (StringUtils.isEmpty(invoice.getInvoiceNo())) {
				LabelValue invoicet = journalDao.createInvoiceNo(invoice);
				invoiceNo = invoicet.getValue();
				invoice.setInvoiceNo(invoiceNo);
			}
			journalDao.saveProformaInvoice(invoice);

		} catch (Exception e) {

		}
		return invoiceNo;
	}

	@Override
	public void saveProfomaInvoice(InvoiceDTO invoice) {
		journalDao.saveProformaInvoice(invoice);
	}

	@Override
	public List<Journal> getMostViewedJournalByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL) {
		TopArtifactSearchDTO topArticleSearchDTO = new TopArtifactSearchDTO();
		topArticleSearchDTO.setUrl(piwikUrl);
		topArticleSearchDTO.setAuthToken(piwikAuthToken);
		topArticleSearchDTO.setSiteId(piwikSiteId);
		topArticleSearchDTO.setModuleName(Constants.SEARCH_MODULE_API);
		topArticleSearchDTO.setMethodName(Constants.SEARCH_METHOD_URL);
		StringBuilder segmentString = new StringBuilder("pageUrl=^");
		segmentString.append(staticUrl);
		segmentString.append("/");
		segmentString.append(","); // , denotes the OR operator for segment.
		segmentString.append("pageUrl=^");
		segmentString.append(staticUrl);
		segmentString.append("/doi/pdf/");
		topArticleSearchDTO.setSearchSegment(segmentString.toString());
		topArticleSearchDTO.setResponseFormat(Constants.JSON);
		topArticleSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
		topArticleSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
		topArticleSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
		topArticleSearchDTO.setRecordCount("100");
		//	List<Article> topArticles = contentBrowseService.getMostViewed(topArticleSearchDTO);

		return null;
	}

	@Override
	public int getJournalAuthorCount(Long journalId) {
		return iAuthorDao.getJournalAuthorCount(journalId);
	}

	@Override
	public int getJournalArticleCount(Long journalId) {
		return articleDao.getJournalArticleCount(journalId);
	}

	@Override
	public int getJournalArticleCount() {
		return articleDao.getJournalArticleCount();
	}
	@Override
	public int getarticleReadership(Long journalId) {
		return articleDao.getarticleReadership(journalId);
	}
	
	@Override
	public int getArticleReadership() {
		return articleDao.getArticleReadership();
	}

	

	@Override
	public List<Journal> getJournalDetailsByJournalCodes(String commaSeparatedJournalCodes) {
		List<Journal> journals = null;
		try {
			journals = journalDao.getJournalDetailsByJournalCodes(commaSeparatedJournalCodes);
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getJournalDetailsByJournalCode() " + e);

		}
		return journals;
	}

	@Override
	public List<Journal> getJournalDetailsByJournalCodesAndType(String commaSeparatedJournalCodes) {
		List<Journal> journals = null;
		try {
			StringBuilder articleOnlyDois = new StringBuilder();
			String[] article = commaSeparatedJournalCodes.split(",");

			for (String s : article) {

				String[] type = s.split("type:");
				if (type[1].equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
					articleOnlyDois.append(type[0]);
					articleOnlyDois.append(",");
				}

			}

			journals = journalDao.getJournalDetailsByJournalCodes(articleOnlyDois.toString());
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getJournalDetailsByJournalCode() " + e);

		}
		return journals;
	}

	@Override
	public List<Journal> getRecentJournalByPubCodeCIPLA(String publisherCode, String specialtyGroup, boolean featured, Integer count, String useAWSS3,String category, String cloudfrontURL) {
		List<Journal> recentJournalList = null;
		try {
			recentJournalList = journalDao.getRecentJournalByPubCodeCIPLA(publisherCode, specialtyGroup, count,category, featured);
			if (CollectionUtils.isNotEmpty(recentJournalList)) {
				for (Journal journalDetail : recentJournalList) {
					if (StringUtils.isNotBlank(journalDetail.getJournalLogo())) {
						journalDetail.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetail, useAWSS3, cloudfrontURL));
					}
					journalDetail.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalDetail.getDescription()), 65, ' ', ' ', Constants.ELLIPSIS));
					journalDetail.setJournalType(Constants.PUB_TYPE_JOURNAL);
				}
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getRecentJournalByPubCodeCIPLA() : " + e);
		}
		return recentJournalList;
	}

	@Override
	public Journal getCiplaJournalDetailByCode(String jCode, String category, String... pubType) {
		Journal journal = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("JournalDetails", String.valueOf(jCode.hashCode()));
			journal = (Journal) memcacheClient.get(cacheKey);

			if (journal == null) {
				try {
					journal = journalDao.getCiplaJournalDetailInfoByCode(jCode, category, pubType);
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, journal);
				} catch (Exception e) {
					log.error("JournalServiceImpl.getJournalDetailByCode() " + e);
				}
			}
		} else {
			try {
				journal = journalDao.getCiplaJournalDetailInfoByCode(jCode, category, pubType);
			} catch (Exception e) {
				log.error("JournalServiceImpl.getJournalDetailByCode() " + e);
			}
		}
		return journal;
	}

	@Override
	public Integer getJournalRatingDetails(Long artifactId, String artifactType) {
		return journalDao.getJournalRatingDetails(artifactId, artifactType);
	}

	@Override
	public Integer getCommonRatingDetails(Long artifactId, String artifactType) {
		return journalDao.getCommonRatingDetails(artifactId, artifactType);
	}
	@Override
	public int getJournalEditorCount() {
		return editorDAO.getJournalEditorCount();
	}
	@Override
	public List<Editor> getEditorInChiefList(String pubCode, String editorType, String useAWSS3, String cloudFrontUrl) {
		List<Editor> editorInChiefList = null;
		try {
			editorInChiefList = editorDAO.getEditorInChiefList(editorType);
			if (CollectionUtils.isNotEmpty(editorInChiefList)) {
				editorInChiefList.forEach(editor -> {
					if (StringUtils.isNotBlank(editor.getEditorImage())) {
						editor.setEditorImage(new StringBuilder(ScholarStorResourceAccessUtil.getImagePrefixUrl(pubCode, ImagePathFolderName.EDITOR.getFolderName(), useAWSS3, cloudFrontUrl)).append(editor.getEditorImage()).toString());
					}
				});
			}
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getEditorInChiefList() " + e);
		}
		return editorInChiefList;

	}

	@Override
	public List<String> getVolumeYears(String journalCode) {
		List<String> volumeYearList = null;
		try {
			volumeYearList = iBrowseDao.getVolumeYears(journalCode);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getVolumeYears() " + e);
		}
		return volumeYearList;
	}

	private Map<Long, Integer> countFrequencies(List<Journal> allBookList) {
		Map<Long, Integer> bookMap = new HashMap<Long, Integer>();
		for (Journal bookId : allBookList) {
			Integer count = bookMap.get(bookId.getJournalId());
			bookMap.put(bookId.getJournalId(), (count == null) ? 1 : count + 1);
		}
		return bookMap;
	}

	@Override
	public String getJournalDomainDetail(String jCode, String url, SessionTrackingObject sto) {

		return journalDao.getJournalDomainDetail(jCode, url, sto);
	}
	@Override
	public Issue getSubscribeContentLatestVolumeIssue(Long journalId) {
		Issue issue = null;
		try {
			issue = iBrowseDao.getSubscribeContentLatestVolumeIssue(journalId);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getArticleVolumeNoIssueNo:" + e);
		}
		return issue;
	}

	/*@Override
	public List<Journal> getJournalDetailsForSubscription() {
		List<Journal> journalDTOs = null;
		try {
			journalDTOs = journalDao.getJournalDetailsForSubscription();
		} catch (Exception e) {
			log.error("Class JournalServiceImpl : getJournalDetailsForSubscription(): " + e.getMessage());
		}

		return journalDTOs;
	}*/

	@Override
	public List<String> getCiplaJournalSubscriptionList(Long userId) {
		return articlePurchaseDAO.getCiplaUserSubscriptionList(userId);
	}

	@Override
	public List<String> getJournalSubscriptionList(Long userId) {
		return articlePurchaseDAO.getUserSubscriptionList(userId);
	}

	@Override
	public List<Editor> getAllEditors(String jCode) {
		return journalDao.getEditorsList(jCode);
	}

	@Override
	public List<Article> fetchArticleList(Long journalId, String volumeNo, String issueId) {
		String issueNo = null;
		List<Issue> issueDetails = issueDao.getIssueDetailsByIssueId(issueId);
		if(CollectionUtils.isNotEmpty(issueDetails)) {
			issueNo = issueDetails.get(0).getNumber();
		}
		return articleDao.fetchArticleDetails(journalId,volumeNo,issueNo);
	}

	@Override
	public List<String> getInstitutionalJournalSubscriptionList(String instituteId) {
		return articlePurchaseDAO.getInstitutionSubscriptionList(instituteId);
	}

	@Override
	public List<String> getJournalUserSubscriptionList(Long userId){
		return articlePurchaseDAO.getInstitutionalUserSubscriptionList(userId);
	} 
	
	@Override
	public Article getLockedArticleDetails(String jCode, Long articleId) {
		Article article = articleDao.getArticleDetails(articleId);
		List<Author> authorList = articleDao.getArticleAuthor(articleId);
		if(CollectionUtils.isNotEmpty(authorList)) {
			List<Long> authorId = new ArrayList<Long>();
			List<String> authorNames = new ArrayList<String>();
			List<String> authorAffiliations = new ArrayList<String>();
			Map<Long, String> authorNamesMap = authorList.stream().collect(Collectors.toMap(Author :: getAuthorId, Author :: getAuthorName));
			for(Entry<Long, String> nameIdMap : authorNamesMap.entrySet()) {
				authorId.add(nameIdMap.getKey());
				authorNames.add(nameIdMap.getValue());
			}
			//List<String> authorNames = authorList.stream().map(a-> a.getAuthorName()).collect(Collectors.toList());
			String [] authors = authorNames.toArray(new String[authorList.size()]);
			article.setAuthors(authors);
			for(Long id : authorId) {
				//authorAffiliations = articleDao.getAuthorSettings(id, Constants.AUTHOR_SETTINGS_AFFILIATION);
				if(articleDao.getAuthorSettings(id, Constants.AUTHOR_SETTINGS_AFFILIATION)!=null) {
					authorAffiliations.add(articleDao.getAuthorSettings(id, Constants.AUTHOR_SETTINGS_AFFILIATION).get(0));
					
				}
				if(CollectionUtils.isNotEmpty(authorAffiliations)) {
					article.setAffiliations(authorAffiliations.toArray(new String[authorAffiliations.size()]));
				}
			}
		}	
		return article;
	}

	@Override
	public Video getLockedVideoDetails(String jCode, Long videoId) {
		return videoDAO.getJournalVideoDetails(jCode, videoId);
		
	}
	
	/*scholarstor-1109*/

	@Override
	public List<Journal> getJournalImagePopUp(Long journalId, String journalCode, String useAWSS3, String cloudfrontURL, S3Detail s3Detail) {
		List<Journal> journalDTOs = null;
		try {
			journalDTOs = journalDao.getJournalImagePopUp(journalId,journalCode, useAWSS3, cloudfrontURL);
			journalDTOs.stream().forEach(journal -> {
				journal.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(journal.getJournalLogo())) {
					boolean imgExist = VideoResourceUtil.checkImageExist(VideoResourceUtil.getS3JournalImageThumbnailUrl(journal, useAWSS3, cloudfrontURL), useAWSS3, s3Detail);
					if (imgExist) {
						journal.setJournalLogo(VideoResourceUtil.getJournalImageThumbnailUrl(journal, useAWSS3, cloudfrontURL));
					} else {
						journal.setJournalLogo("/assets/img/featured-icon.png");
					}
				}
			});
		} catch (Exception e) {
			log.error("Class JournalServiceImpl : getJournalImagePopUp(): " + e.getMessage());
		}
		return journalDTOs;
	}

	@Override
	public List<Journal> getJournalHomeImagePopUp(String useAWSS3, String cloudfrontURL) {
		try {
			return journalDao.getJournalHomeImagePopUp(useAWSS3, cloudfrontURL);
		} catch (Exception e) {
			log.error("Class JournalServiceImpl : getJournalHomeImagePopUp(): " + e.getMessage());
		}
		return null;
	}
	//SCHOLARSTOR-1164
	@Override
	public int savePlaceOrderRegistration(PlaceOrder placeOrder) {
		try {
			return journalDao.savePlaceOrderRegistration(placeOrder);
		} catch (Exception e) {
			log.error("Class JournalServiceImpl : savePlaceOrderRegistration " + e.getMessage());
			return 0;
		}
	}
	@Override
	public int deleteOrderButton(String shoppingCartId) {
		/*try {
			journalDao.deleteOrderButton(shoppingCartId);
		} catch (Exception e) {
			log.error("Class JournalServiceImpl : deleteOrderButton(): " + e.getMessage());
		}*/
		return journalDao.deleteOrderButton(shoppingCartId);
	}
	
	@Override
	public int updateShoppingCart(String sessionId) {
		/*try {
			journalDao.deleteOrderButton(shoppingCartId);
		} catch (Exception e) {
			log.error("Class JournalServiceImpl : deleteOrderButton(): " + e.getMessage());
		}*/
		return journalDao.updateShoppingCart(sessionId);
	}
	
	@Override
	public PlaceOrder getPlaceOrderDetails(String  sessionId) {
		return journalDao.getPlaceOrderDetails(sessionId);
		
	}

	@Override
	public int updateShoppingCartNew(String sessionId, String paymentId,String orderId, String status) {
		return journalDao.updateShoppingCartNew(sessionId,paymentId,orderId,status);
	}
	
	@Override
	public String getJournalDomainCode(String url) {

		return journalDao.getJournalDomainCode( url);
	}
	
	/*SCHOLARSTOR-1372*/
	@Override
	public List<Contributor> getAuthorAffiliationsDetails(Long articleId) {
		return journalDao.getAuthorAffiliationsDetails(articleId);
	}
	/**
	 * @author Maheshwar.Prasad
	 * @param get Journal banner by Journal Id  
	 */
	@Override
	public Journal getJournalBannerById(Long journalId) {
		Journal journal = null;
		try {
			journal = journalDao.getJournalBannerById(journalId);
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalDetailByArticleDOI:" + e);
		}
		return journal;
	}

	@Override
	public List<String> getJournalTitle(String journalCode) {
		return journalDao.getJournalTitleByJournalCode(journalCode);
	}

	@Override
	public Integer getCitationCount(String journalCode) {
		
		return journalDao.getCitationCount(journalCode);
	}

	@Override
	public void updateCitationCount(Integer citationCount,String journalCode) {
		journalDao.updateCitationCount(citationCount,journalCode);
		
	}

	@Override
	public String getBDomainUrlForJournal(String journalCode) {
	    String bDomainUrl = journalDao.getBDomainUrlByJournalCode(journalCode);
	    
	    // return null if nothing found — let interceptor handle homepage redirect
	    if (StringUtils.isBlank(bDomainUrl)) {
	        return null;
	    }
	    return bDomainUrl;
	}


}