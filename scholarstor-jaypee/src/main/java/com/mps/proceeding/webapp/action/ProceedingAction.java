package com.mps.proceeding.webapp.action;

import java.time.Year;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.model.Advertisement;
import com.mps.common.model.LabelValue;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

public class ProceedingAction extends BaseAction {
	private static final long serialVersionUID = -3702018536632335243L;

	private static final Logger log = LogManager.getLogger(ProceedingAction.class);

	@Autowired
	private ContentBrowseService contentBrowseService;

	@Resource
	JournalService journalService;

	@Value("${journal.metrics.api.url}")
	private String journalMetricsURL;

	@Value("${journal.metrics.api.key}")
	private String journalMetricsAPIKey;

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Value("${page.no.of.items}")
	private String paginationCount;

	private final List<String> tempVolumeIssueList = new ArrayList<>();

	private String redirectUrl;

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	@Action(value = "proceedingDetails", results = { @Result(name = "success", type = "freemarker", location = "ftl/proceeding/proceedingDetails.ftl") })
	public String proceedingDetails() {
		HttpServletRequest request = getRequest();

		String journalCode = request.getParameter("jCode").trim();
		request.setAttribute("tocJCode", journalCode);
		request.setAttribute("jCode", journalCode);

		Journal journalDetails = journalService.getJournalDetailByCode(journalCode, Constants.PUB_TYPE_PROCEEDING);
		Long journalId = journalDetails.getJournalId();
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}

		String volNumber = "";
		String issueNumber = "";
		Issue issueVolumeList = getLatestIssueDetails(journalCode);
		if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
			volNumber = request.getParameter("vol");
			issueNumber = request.getParameter("issue");
		} else {
			if (issueVolumeList != null) {
				volNumber = issueVolumeList.getVolumeNumber();
				issueNumber = issueVolumeList.getNumber();
			}
		}

		journalDetails.setVolume(volNumber);
		journalDetails.setNumber(issueNumber);
		request.setAttribute("volNumber", volNumber);
		request.setAttribute("issueNumber", issueNumber);
		request.setAttribute("journal", journalDetails);

		//Retrieve common journal details
		fetchCommonDetails(request, journalDetails);

		String locale = request.getLocale().toString();
		String pageContent = ScholarStorResourceAccessUtil.getStaticPageFileContent(getTemplatePath(), getPublisherCode(), locale, journalCode, "about.html", getUseAWSS3(), getS3Detail(), "journals", null);
		request.setAttribute(Constants.CONTENT_PATH, pageContent);

		/*
		// News
		List<NewsFeature> recentNews = new ArrayList<>();
		String baseStaticPath = ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.NEWS.getFolderName(), getUseAWSS3(), getCludfrontURL());
		
		NewsFeatureDTO newsFeatureDTO = new NewsFeatureDTO();
		newsFeatureDTO.setjCode(journalCode);
		String title = null;
		List<NewsFeature> listNewsFeature = iBrowseService.getNewsAction(newsFeatureDTO, 6);
		int countImages = 0;
		if (!CollectionUtils.isEmpty(listNewsFeature)) {
			for (NewsFeature newsFeature : listNewsFeature) {
				title = newsFeature.getTitle();
				if (newsFeature.getTitle().length() > 60) {
					newsFeature.setTitle(title.substring(0, 60).concat(Constants.ELLIPSIS_WITH_PARANTH));
				}
				if (StringUtils.isNotBlank(newsFeature.getImage()) && countImages < 3) {
					newsFeature.setImageURL(baseStaticPath + newsFeature.getImage());
					countImages++;
				}
				recentNews.add(newsFeature);
			}
		}
		request.setAttribute("recentNews", recentNews);*/

		/*Society societyData = iBrowseService.getSocietyDetails(journalDetails.getSocietyId());
		if (StringUtils.isNotEmpty(societyData.getSocietyLogo())) {
			String societyLogoPath = baseStaticPath + "society" + FILE_SEP + societyData.getSocietyLogo();
			societyData.setSocietyLogo(societyLogoPath);
		}
		
		request.setAttribute("societyData", societyData);*/

		// Editorial Information
		/*Map<String, List<Editor>> editorialInfo = iBrowseService.getEditorByJid(Long.valueOf(journalId));
		request.setAttribute("editorialInfo", editorialInfo);*/

		// for supplementary file info
		/*List<SupplementaryFileInformation> sFileList = iBrowseService.getJournalSuppFileInformation(journalId);
		String journalPath = journalDetails.getPublisherCode() + "/" + "journals" + "/" + journalDetails.getJournalCode() + "/";
		Path file = null;
		String filePath;
		String fileType;
		for (SupplementaryFileInformation suppFile : sFileList) {
			filePath = journalPath + "supp" + "/" + suppFile.getFileOriginalName();
			suppFile.setFilePath(filePath);
			file = new File(filePath).toPath();
			int sizeInKB = new Double(Math.ceil(suppFile.getFileSize()) / 1024).intValue();
			suppFile.setFileSize(sizeInKB);
			try {
				fileType = ScholarStorUtilities.getTypeOfFile(file);
				suppFile.setFileType(fileType);
			} catch (IOException e) {
				suppFile.setFileType("");
			}
		}
		request.setAttribute("suppFileInfoList", sFileList);*/

		request.setAttribute("getHomePageUrl()", getHomePageUrl() + "/authenticate");
		request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalTitle());

		if (issueVolumeList != null) {
			String tocUrl = "/toc/" + journalDetails.getJournalCode() + "/" + issueVolumeList.getVolumeNumber() + "/" + issueVolumeList.getNumber();
			setPreviousNextIssues(request, journalId, tocUrl);
		}

		return SUCCESS;
	}

	@Action(value = "proceedingArticles", results = { @Result(name = "success", type = "freemarker", location = "ftl/journal/publicationArticles.ftl") })
	public String readProceedingArticles() {
		log.debug("In PublicationAction  - readPublicationArticles");
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		String target = SUCCESS;

		// Getting article Content Bundle List
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<String> articleContentBundleList = null;
		if (sto != null && CollectionUtils.isNotEmpty(sto.getContentBundleList())) {
			articleContentBundleList = sto.getContentBundleList();
		}

		String journalCode = request.getParameter("jCode").trim();

		// Table Of Content Journal
		request.setAttribute("tocJCode", journalCode);

		String parentJournalCode = journalService.getParentJournalCode(journalCode);
		Journal journalDetails = journalService.getJournalDetailByCode(parentJournalCode);
		request.setAttribute("jCode", journalDetails.getJournalCode());

		String volNumber = "";
		String issueNumber = "";

		Map<String, List<Article>> subjectArticleMap = null;

		Issue issueVolumeList = null;
		Long issueId = 0L;
		if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
			LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
			volNumber = request.getParameter("vol");
			issueNumber = request.getParameter("issue");
			issueVolumeList = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()), volNumber, issueNumber);

			if (issueVolumeList != null) {
				subjectArticleMap = contentBrowseService.getPublicationArticlesMap(issueVolumeList.getIssueId());
			}

		} else {
			issueVolumeList = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
			if (issueVolumeList != null) {
				volNumber = issueVolumeList.getVolumeNumber();
				issueNumber = issueVolumeList.getNumber();
				request.setAttribute("isLatestIssue", 'Y');
				issueId = issueVolumeList.getIssueId();
				subjectArticleMap = contentBrowseService.getPublicationArticlesMap(issueId);
			}
		}

		if (subjectArticleMap != null) {
			ArrayList<String> keys = new ArrayList<>(subjectArticleMap.keySet());
			List<String> nextPreviousArticle = new LinkedList<>();
			List<Article> articleList;
			for (int i = 0; i <= keys.size() - 1; i++) {
				articleList = subjectArticleMap.get(keys.get(i));
				for (Article articles : articleList) {
					nextPreviousArticle.add(articles.getArticleAccessUrl());
					if (CollectionUtils.isNotEmpty(articleContentBundleList) && articleContentBundleList.contains(articles.getArticleDoi())) {
						articles.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
					}
				}
			}
			session.setAttribute("articleSearchDTOList", nextPreviousArticle);
			request.setAttribute("articleMap", subjectArticleMap);
			request.setAttribute("articleHalfCount", (nextPreviousArticle != null && !nextPreviousArticle.isEmpty()) ? nextPreviousArticle.size() / 2 : 1);
		}

		List<Article> aopArticle = contentBrowseService.getAopArticle(journalDetails.getJournalId(), getUseAWSS3(), getCloudfrontURL(), 0, 0);

		if (aopArticle != null && !aopArticle.isEmpty()) {
			for (Article aop : aopArticle) {
				if (CollectionUtils.isNotEmpty(articleContentBundleList) && articleContentBundleList.contains(aop.getArticleDoi())) {
					aop.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				}
			}
			request.setAttribute("aopArticleList", aopArticle);
		}

		if (issueVolumeList != null) {
			request.setAttribute("prevVolumeNo", issueVolumeList.getVolumeNumber());
		}

		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}

		journalDetails.setVolume(volNumber);
		journalDetails.setNumber(issueNumber);
		request.setAttribute("volNumber", volNumber);
		request.setAttribute("issueNumber", issueNumber);
		request.setAttribute("journal", journalDetails);
		request.setAttribute("accessType", "TOC");
		request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias());
		//Retrieve common journal details
		fetchCommonDetails(request, journalDetails);

		if (issueVolumeList != null) {
			String tocUrl = "/toc/" + journalCode + "/" + issueVolumeList.getVolumeNumber() + "/" + issueVolumeList.getNumber();
			setPreviousNextIssues(request, journalDetails.getJournalId(), tocUrl);
		}

		return target;

		/*Map<String, String> subjectTypeMap = iBrowseService.getSubjectCategoryMap();
		request.setAttribute("subjectTypeMap", subjectTypeMap);
		
		String articleComaSeparatedDois = ScholarStorUtilities.convertToArticleId(articlesList);
		request.setAttribute("articleComaSeparatedDois", articleComaSeparatedDois);*/

		/*List<Article> journalFeaturedArticles = iBrowseService.getFeaturedArticlesByJournalId(journalId, 4);
		Issue articleVolumeIssue = null;
		StringBuilder highFigPath;
		String imgCompleteName;
		HighlightedFigure highlightedFigure;
		for (Article journalFeaturedArticle : journalFeaturedArticles) {
			articleVolumeIssue = iBrowseService.getArticleVolumeNoIssueNo(journalFeaturedArticle.getJournalId(), journalFeaturedArticle.getArticleDoi());
			highlightedFigure = iBrowseService.getHighlightedFigure(journalFeaturedArticle.getArticleDoi());
			highFigPath = new StringBuilder("/");
			highFigPath.append(journalDetails.getPublisherCode()).append("/journals/").append(journalDetails.getJournalCode()).append("/").append(articleVolumeIssue.getVolumeNumber()).append("/").append(articleVolumeIssue.getNumber()).append("/").append("graphic").append("/");
			imgCompleteName = "";
			if (highlightedFigure != null) {
				imgCompleteName = ScholarStorUtilities.getImageName(highlightedFigure.getImage(), "-thumb");
				journalFeaturedArticle.setImageAbsPath(highFigPath + imgCompleteName);
			} else {
				journalFeaturedArticle.setImageAbsPath("/assets/img/featured-icon.png");
			}
		}
		request.setAttribute("journalFeaturedArticles", journalFeaturedArticles);
		
		request.setAttribute("paginationCount", Integer.parseInt(paginationCount));*/
	}

	private void fetchCommonDetails(HttpServletRequest request, Journal journalDetails) {
		Long journalId = journalDetails.getJournalId();
		String volNumber = journalDetails.getVolume();
		String issueNumber = journalDetails.getNumber();

		String issueMonth = "";
		String issueCoverPageName = "";
		Issue issueDetails = null;
		if (StringUtils.isEmpty(volNumber)) {
			issueDetails = getLatestIssueDetails(journalDetails.getJournalCode());
			if (issueDetails != null) {
				journalDetails.setVolume(issueDetails.getVolumeNumber());
				journalDetails.setNumber(issueDetails.getNumber());
			}
		} else {

			if (request.getParameter("jCode").equals(journalDetails.getJournalCode())) {
				issueDetails = journalService.getIssueDetailByJournalVolumeIssue(journalId, volNumber, issueNumber);
			} else {
				issueDetails = journalService.getIssueDetailByJournalVolumeIssue(journalId, volNumber, issueNumber);
			}
		}

		if (issueDetails != null) {
			issueMonth = issueDetails.getMonth();
			issueCoverPageName = journalService.getIssueCoverPage(issueDetails.getIssueId());
			request.setAttribute("issuePublishDate", LocalDateUtil.formatDate(issueDetails.getPublishDate(), DateTimeFormatter.ofPattern("dd MMMM yyyy")));

			if (StringUtils.isNotEmpty(issueDetails.getDigitalUrl())) {
				request.setAttribute("digitalUrl", issueDetails.getDigitalUrl());
			}

		}
		request.setAttribute("issueMonth", issueMonth);

		String issueCoverPageImage = "";
		if (!ScholarStorUtilities.isNullString(issueCoverPageName)) {
			journalDetails.setIssueCoverPage(issueCoverPageName);
			issueCoverPageImage = ScholarStorResourceAccessUtil.getIssueCoverImageUrl(journalDetails, request.getParameter("jCode"), getUseAWSS3(), getCloudfrontURL());
		}
		request.setAttribute("issueCoverPageImage", issueCoverPageImage);

		// Journal Menu
		List<MenuDetail> menuList = iBrowseService.getMenuList(journalId);
		Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
		Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
		request.setAttribute("parentMenuMap", parentMenuMap);
		request.setAttribute("menuListMap", menuListMap);

		ZoneId zoneId = ZoneId.systemDefault();
		String prevYear = String.valueOf(Year.now(zoneId).getValue() - 1);
		request.setAttribute("prevYear", prevYear);

		// Top 5 Articles
		TopArtifactSearchDTO topArticleSearchDTO = new TopArtifactSearchDTO();
		topArticleSearchDTO.setUrl(piwikUrl);
		topArticleSearchDTO.setAuthToken(piwikAuthToken);
		topArticleSearchDTO.setSiteId(piwikSiteId);
		topArticleSearchDTO.setModuleName(Constants.SEARCH_MODULE_API);
		topArticleSearchDTO.setMethodName(Constants.SEARCH_METHOD_URL);
		StringBuilder segmentString = new StringBuilder("pageUrl=^");
		segmentString.append(getHomePageUrl());
		segmentString.append("/" + journalDetails.getJournalCodeAlias() + "/");
		segmentString.append(","); // , denotes the OR operator for segment.
		segmentString.append("pageUrl=^");
		segmentString.append(getHomePageUrl());
		segmentString.append("/doi/full/" + Constants.DOI_PREFIX + journalDetails.getJournalCode());
		topArticleSearchDTO.setSearchSegment(segmentString.toString());
		topArticleSearchDTO.setResponseFormat(Constants.JSON);
		topArticleSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
		topArticleSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
		topArticleSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
		topArticleSearchDTO.setRecordCount("20");
		List<Article> topArticles = contentBrowseService.getMostViewed(topArticleSearchDTO, "all");
		request.setAttribute("topArticles", topArticles);

		Map<String, String> journalSettingMap = journalService.getJournalSettings(journalId);
		request.setAttribute("journalSettingMap", journalSettingMap);

		Advertisement advertisementData = journalService.getAdvertisement(journalId);
		request.setAttribute("advertisementData", advertisementData);

		/*List<Journal> journals = iBrowseService.getJournalSideList();
		request.setAttribute("allJournalName", journals);
		savePropertiesInSession(request);
		publisherSocialLinks(getPublisherCode());*/

		String appUrl = getHomePageUrl().split("//")[1];
		request.setAttribute("appUrl", appUrl);
	}

	private void setPreviousNextIssues(HttpServletRequest request, Long jId, String volumeIssueNumber) {

		List<String> getVolumeIssueList = null;
		try {
			getVolumeIssueList = journalService.getNextPreviousIssueList(jId);
		} catch (Exception e) {
			log.error("Class: BrowseServiceImpl   Method: getJournalSideList()" + e);
		}

		if (!CollectionUtils.isEmpty(getVolumeIssueList)) {
			for (String volumeIssueList : getVolumeIssueList) {
				tempVolumeIssueList.add(volumeIssueList);
			}
		}

		String strPrevIssue = getPreviousIssue(volumeIssueNumber);
		if (strPrevIssue != null) {
			request.setAttribute("prevIssue", strPrevIssue);
		}

		String strNextIssue = getNextIssue(volumeIssueNumber);
		if (strNextIssue != null) {
			request.setAttribute("nextIssue", strNextIssue);
		}

	}

	private String getNextIssue(String volumeIssueNumber) {
		String next = null;
		for (String tempVolumeIssue : tempVolumeIssueList) {
			if (tempVolumeIssue.equals(volumeIssueNumber)) {
				return next;
			}
			next = tempVolumeIssue;
		}
		return null;
	}

	private String getPreviousIssue(String volumeIssueNumber) {
		String prev = null;
		boolean blnFlag = false;
		for (String tempVolumeIssue : tempVolumeIssueList) {
			prev = tempVolumeIssue;
			if (blnFlag) {
				return prev;
			}
			if (tempVolumeIssue.equals(volumeIssueNumber)) {
				blnFlag = true;
			}
		}
		return null;
	}

	private Issue getLatestIssueDetails(String jCode) {
		String journalCode = journalService.getParentJournalCode(jCode);
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode, Constants.PUB_TYPE_PROCEEDING);
		Issue issueVolumeList = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
		if (issueVolumeList != null) {
			getRequest().setAttribute("prevVolumeNo", issueVolumeList.getVolumeNumber());
			getRequest().setAttribute("jCode", journalDetails.getJournalCode());
		}

		return issueVolumeList;
	}

	@Action(value = "tocRedirect", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectUrl}") })
	public String tocRedirect() {
		String jCode = journalService.getParentJournalCode(getRequest().getParameter("jCode"));
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		setRedirectUrl("/" + journalDetails.getJournalCodeAlias());
		return SUCCESS;

	}

}
