package com.mps.journal.webapp.action;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.AdvertisementImages;
import com.mps.common.model.Author;
import com.mps.common.model.AuthorDetails;
import com.mps.common.model.Banner;
import com.mps.common.model.Contributor;
import com.mps.common.model.Editor;
import com.mps.common.model.EventSeminar;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.LabelValue;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.model.User;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.ICitationService;
import com.mps.common.service.IResourceStrategyService;
import com.mps.common.service.ISubscriptionPriceService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.service.webservice.LensMatricsService;
import com.mps.common.service.webservice.ManuscriptService;
import com.mps.common.util.CustomCacheManager;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalMetrics;
import com.mps.journal.model.JournalStats;
import com.mps.journal.model.ManuscriptDetail;
import com.mps.journal.model.ManuscriptHeadofPrint;
import com.mps.journal.model.PurchaseForm;
import com.mps.journal.model.SubscriptionPriceDTO;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.journal.service.ArticleService;
import com.mps.journal.service.JournalService;
import com.mps.journal.utils.LensMatricsDetail;
import com.mps.video.model.Range;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;
import com.mps.video.util.VideoResourceUtil;
//import java.net.URL;
//import java.net.MalformedURLException;

public class PublicationAction extends BaseAction {
	private static final long serialVersionUID = 7881457585952990001L;

//Scholarstor-1115
	private static final Logger log = LogManager.getLogger(PublicationAction.class);

	@Autowired
	private ContentBrowseService contentBrowseService;

	@Resource
	private JournalService journalService;

	@Resource
	private VideoService videoService;

	@Resource
	private ArticleService articleService;

	@Autowired
	private ISubscriptionPriceService subscriptionPriceService;

	@Autowired
	ManuscriptService manuscriptService;

	@Autowired
	LensMatricsService lensMatricsService;

	@Autowired
	IResourceStrategyService resourceStrategyService;

	@Autowired
	SubjectCategoryService subjectCategoryService;
	@Autowired
	private ICitationService iCitationService;
	
	@Autowired
	private static JournalDao journalDao;

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Value("${page.no.of.items}")
	private String paginationCount;

	@Value("${page.no.of.items}")
	private String totalNoOfAopArticle;

	@Value("${manuscript.base.url}")
	private String manuscriptBaseUrl;

	@Value("${page.no.of.items}")
	private int paginationListCount;

	@Value("${use.aws.s3}")
	private String useAWSS3;

	@Value("${cipla.my.page.url}")
	private String myPageUrl;

	@Value("${cloudfront.url}")
	private String cloudfrontURL;

	@Value("${default.cc.email}")
	private String ccEmail;
	@Autowired
	FavouriteService favouriteService;

//Scholarstor-1115
	@Value("${app.temp.filepath}")
	private String tempFilePathLocation;

	@Value("${jaypeedigital.article.url}")
	private String jaypeedigitalArticleUrl;

	private final List<String> tempVolumeIssueList = new ArrayList<>();

	private String redirectUrl;

	private List<LabelValue> journalList;

	private ManuscriptDetail manuscriptDetail;

	private String ajaxResponse;

	private String downloadFile;
	private String contentType;
	private String fileName;

	private InputStream inputStream;

	List<String> articleContentBundleList = new ArrayList<>();

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	public List<LabelValue> getJournalList() {
		return journalList;
	}

	public void setJournalList(List<LabelValue> journalList) {
		this.journalList = journalList;
	}

	public ManuscriptDetail getManuscriptDetail() {
		return manuscriptDetail;
	}

	public void setManuscriptDetail(ManuscriptDetail manuscriptDetail) {
		this.manuscriptDetail = manuscriptDetail;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "publicationDetails", interceptorRefs = { @InterceptorRef("journalAccessAnalyticsInterceptor"),
			@InterceptorRef("journalDomainCheck") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/publicationDetails.ftl"),
					@Result(name = ERROR, location = "/WEB-INF/pages/error.jsp") })

	public String publicationDetails() {
		HttpServletRequest request = getRequest();

		
		// Extract journalCode from request
//	    String journalCode = request.getParameter("jCode");
//	    if (journalCode == null || journalCode.trim().isEmpty()) {
//	        return ERROR;
//	    }
//	    journalCode = journalCode.trim();
//      
//	    String bDomainUrl ="https://www.vjim.org";
//	    String currentHost = request.getServerName(); 
//	    System.out.println("currentHost "+currentHost);
//	    if (StringUtils.isNotBlank(bDomainUrl)) {
//	        if (!bDomainUrl.startsWith("http")) {
//	            bDomainUrl = "https://" + bDomainUrl;
//	        }
//
//	        try {
//	            String targetHost = new URL(bDomainUrl).getHost().replace("www.", "").trim();
//	            String currentCleanHost = currentHost.replace("www.", "").trim();
//
//	            // Redirect only if NOT already on the same domain
//	            if (!currentCleanHost.equalsIgnoreCase(targetHost)) {
//	                String query = request.getQueryString();
//	                String redirectUrl = bDomainUrl;
//	                if (query != null) {
//	                    redirectUrl += "?" + query;
//	                }
//
//	                HttpServletResponse response = getResponse();
//	                response.setStatus(HttpServletResponse.SC_FOUND); // 302 redirec
//	                response.setHeader("Location", redirectUrl);
//	                return null;
//	            }
//	        } catch (MalformedURLException e) {
//	            e.printStackTrace();
//	        }
//	    }
	    
		String serverName = request.getServerName();
		System.out.println("serverName : " + serverName);
		String journalCode = request.getParameter("jCode").trim();
		request.setAttribute("jCode", journalCode);
		String flag = "abstractArticle";
		request.setAttribute("flag", flag);
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Long journalId = journalDetails.getJournalId();
//		JAYP-338
		Journal lensUrl = journalService.getLens_urlbyJcode(journalCode);
		String lensUrlString = lensUrl.getLens_url();
		if (lensUrlString != null && !lensUrlString.isEmpty()) {
			if (lensUrlString.startsWith("https://") || lensUrlString.startsWith("http://")) {
				request.setAttribute("lensUrl", lensUrlString);
			} else {
				String lensUrlValidation = "https://" + lensUrlString;
				request.setAttribute("lensUrl", lensUrlValidation);
			}
		} else {
			System.out.println("lensUrlString is null.....");
		request.setAttribute("lensUrl", lensUrlString);
		}
		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);
		if (journalDetails == null) {
			return ERROR;
		} else {
		if (!journalDetails.getJournalUrl().contains(serverName)) {				
			return ERROR;
			}
			
//			String journalUrl = journalDetails.getJournalUrl();
//			if (journalUrl != null) {
//			    String normalizedJournalUrl = journalUrl
//			        .replace("https://", "")
//			        .replace("http://", "")
//			        .replace("www.", "")
//			        .trim();
//
//			    String normalizedServerName = serverName
//			        .replace("www.", "")
//			        .trim();
//
//			    if (!(normalizedJournalUrl.contains(normalizedServerName)
//			          || normalizedServerName.equals("jaypeejournals-staging.mpstechnologies.com")
//			          || normalizedServerName.equals("jaypeejournals.com"))) {
//			        return ERROR;
//			    }
//			}
			
			
			// JAYP-293
			if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
				journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails,
						getUseAWSS3(), getCloudfrontURL(), getLatestIssueDetails(journalCode)));
			}
			if (journalId != null) {
				Journal journalBannerDetails = journalService.getJournalBannerById(journalId);
				if (journalBannerDetails != null) {
					journalDetails.setJournal_banner(ScholarStorResourceAccessUtil
							.getS3JournalBannerImage(journalBannerDetails, getUseAWSS3(), getCloudfrontURL()));
					journalDetails.setJournal_banner_url(journalBannerDetails.getJournal_banner_url());
				} else {
					journalDetails.setJournal_banner("");
				}
			}
			/*
			 * StringBuilder licenseLogo = new StringBuilder(); if
			 * (StringUtils.isNotEmpty(journalDetails.getLicenseLogo())) {
			 * licenseLogo.append(ScholarStorResourceAccessUtil.getImagePrefixUrl(
			 * getPublisherCode(), ImagePathFolderName.LICENSE.getFolderName(),
			 * getUseAWSS3(), getCloudfrontURL())).append(journalDetails.getLicenseLogo());
			 * journalDetails.setLicenseLogo(licenseLogo.toString()); }
			 */

			List<Article> articleList = null;
			// List<String> articleIdList = null;
			ArrayList<Long> articleIdList = null;
			List<String> checkDOI = null;
			Issue issueVolumeDetails = getLatestIssueDetails(journalCode);
			if (issueVolumeDetails != null) {
				articleList = contentBrowseService.getPublicationArticlesList(issueVolumeDetails.getIssueId());
				String commaSeparatedIDs = ScholarStorUtilities.convertToArticleIDs(articleList);
				Map<Long, String> articleKeywordsMap = contentBrowseService.getArticleKewords(commaSeparatedIDs);
				checkDOI = articleList.stream().map(Article::getArticleDoi).collect(Collectors.toList());
				List<HighlightedFigure> highlightedFigureFolderPath = contentBrowseService
						.highlightedFigureFolderPath(checkDOI);
				if (CollectionUtils.isNotEmpty(articleList)) {
					articleIdList = new ArrayList<>();
					StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
					secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
							.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode)
							.append(FILE_SEP);
					secureCommonPath.append(issueVolumeDetails.getVolumeNumber()).append(FILE_SEP)
							.append(issueVolumeDetails.getNumber()).append(FILE_SEP);
					articleList.forEach(a -> {
						List<HighlightedFigure> highlightedFigurees = highlightedFigureFolderPath.stream()
								.filter(l1 -> l1.getDoi().equals(a.getArticleDoi())).collect(Collectors.toList());
						if ((highlightedFigurees != null && !highlightedFigurees.isEmpty())
								&& highlightedFigurees.get(0) != null) {
							a.setImageAbsPath(highlightedFigurees.get(0) != null
									? ScholarStorResourceAccessUtil.getArticleAbsImage(
											highlightedFigurees.get(0).getImage(), getUseAWSS3(), getCloudfrontURL())
									: "/assets/img/featured-icon.png");
						} else {
							a.setImageAbsPath("/assets/img/featured-icon.png");
						}
						a.setDisplayTitle(a.getTitle());
						if (articleKeywordsMap != null) {
							a.setArticleKeywords(articleKeywordsMap.get(a.getArticleId()));
						}
						a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(
								a.getTitle().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
					});
				}
				request.setAttribute("issueDetails", issueVolumeDetails);
			}

			List<Journal> journalImage = journalService.getJournalImagePopUp(journalId, journalCode, getUseAWSS3(),
					getCloudfrontURL(), getS3Detail());
			if (!CollectionUtils.isEmpty(journalImage)) {
				getRequest().setAttribute("journalImage", journalImage);
			}
			List<AdvertisementImages> listAdvertisementImages = iBrowseService
					.getAllAdvertisementImages(getPublisherCode(), journalCode, getUseAWSS3(), getCloudfrontURL());
			String mUser = "mUser";
			String desktopUser = "desktopUser";
			if (request.getHeader("User-Agent").contains("Mobi")) {
				request.setAttribute("mUser", mUser);
			} else {
				request.setAttribute("desktopUser", desktopUser);
			}
			request.setAttribute("listAdvertisementImages", listAdvertisementImages);
			/* End */
			int timerJournal = journalDetails.getPopupTimer();
			request.setAttribute("timerJournal", timerJournal);

			request.setAttribute("journal", journalDetails);
			request.setAttribute("articleList", articleList);

			int authorCount = journalService.getJournalAuthorCount(journalId);
			request.setAttribute("authorCount", authorCount);

			int articlePublishedCount = journalService.getJournalArticleCount(journalId);
			request.setAttribute("articlePublishedCount", articlePublishedCount);

			int articleReadership = journalService.getarticleReadership(journalId);
			request.setAttribute("articleReadership", articleReadership);

			ManuscriptDetail manuscriptDetail = manuscriptService.getManuscriptTotalCountDetail(journalCode);
			request.setAttribute("articleSubmitted",
					manuscriptDetail != null ? manuscriptDetail.getArticleSubmitted() : 0);
			request.setAttribute("manuscriptBaseUrl", manuscriptBaseUrl);


			//START JAYP-353{For Individual Journal}
     	    //CustomCacheManager customCacheManager = CustomCacheManager.getInstance();//	  GEtting Object of 
			  List<String> journalTitle =journalService.getJournalTitle(journalCode); // customCacheManager 
			  Integer lensDetail = null;
			  
			  try {
			 //customCacheManager.createStoreIfNotExist("LensMatricsDetailStore");
			 // lensDetail = (Integer)customCacheManager.getCache("LensMatricsDetailStore",journalCode);
			  Integer citationCount=journalService.getCitationCount(journalCode);
			  if (citationCount == null|| citationCount==0 ) {
				  citationCount = lensMatricsService.getTotalScholarlyCitationsCount(journalTitle.get(0));
				  if (citationCount != null) {
					  journalService.updateCitationCount(citationCount,journalCode);
					  //customCacheManager.setCache("LensMatricsDetailStore", journalCode,lensDetail);
					  request.setAttribute("scholarlyCitationsCount", citationCount);
					  log.info("Getting Citation Count from Lens API For IndividualSite:" +journalCode);
				  }else{ 
					  request.setAttribute("scholarlyCitationsCount",0);
			          log.info("Getting Null value from Lens API For IndividualSite:" + journalCode); 		          
				  }			  
			  }else { 
				  request.setAttribute("scholarlyCitationsCount", citationCount!= null ? citationCount : 0);
                  log.info("Getting Citation Count from Database For IndividualSite:"+ journalCode); 
                  
			  } } catch (Exception e) {
				  request.setAttribute("scholarlyCitationsCount",0);
				  log.info("Getting Exception in lensDetail from Cache For IndividualSite:" +journalCode); e.printStackTrace();
			}
			 
			Map<String, String> journalMetricsSettings = journalService
					.getJournalMetricsSettings(journalDetails.getJournalId());
			if (journalMetricsSettings != null) {
				request.setAttribute("journalMetricsSettings", journalMetricsSettings);
			}
			request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);

			// Retrieve common journal details
			fetchCommonDetails(request, journalDetails);

			/*
			 * String locale = request.getLocale().toString(); // String pageContent =
			 * ScholarStorResourceAccessUtil.getStaticPageContent(getTemplatePath(),
			 * getPublisherCode(), journalCode, "about", Constants.DEFAULT_LOCALE,
			 * getUseAWSS3(), getCloudfrontURL()); String pageContent =
			 * ScholarStorResourceAccessUtil.getStaticPageFileContent(getTemplatePath(),
			 * getPublisherCode(), locale, journalCode, "about.html", getUseAWSS3(),
			 * getS3BucketName(), getEnvironmentType(), getS3AccessKey(), getS3SecretKey(),
			 * "journals"); request.setAttribute(Constants.CONTENT_PATH, pageContent);
			 * 
			 * 
			 * // News NewsFeatureDTO newsFeatureDTO = new NewsFeatureDTO();
			 * newsFeatureDTO.setjCode(journalCode); List<NewsFeature> listNewsFeature =
			 * iBrowseService.getNewsAction(newsFeatureDTO, 6);
			 * 
			 * if (!CollectionUtils.isEmpty(listNewsFeature)) { List<NewsFeature> recentNews
			 * = new ArrayList<>(); String newsBasePath =
			 * ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
			 * ImagePathFolderName.NEWS.getFolderName(), getUseAWSS3(), getCloudfrontURL());
			 * String title = null; int countImages = 0;
			 * 
			 * for (NewsFeature newsFeature : listNewsFeature) { title =
			 * newsFeature.getTitle(); if (newsFeature.getTitle().length() > 60) {
			 * newsFeature.setTitle(title.substring(0,
			 * 60).concat(Constants.ELLIPSIS_WITH_PARANTH)); } if
			 * (StringUtils.isNotBlank(newsFeature.getImage()) && countImages < 3) {
			 * newsFeature.setImageURL(newsBasePath + newsFeature.getImage());
			 * countImages++; } recentNews.add(newsFeature); }
			 * request.setAttribute("recentNews", recentNews); }
			 * 
			 * List<Society> societyData = journalService.getSocietyDetails(journalId); if
			 * (societyData != null) { String societyBasePath =
			 * ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
			 * ImagePathFolderName.SOCIETY.getFolderName(), getUseAWSS3(),
			 * getCloudfrontURL()); for (Society society : societyData) { if
			 * (StringUtils.isNotEmpty(society.getSocietyLogo())) { String societyLogoPath =
			 * societyBasePath + society.getSocietyLogo();
			 * society.setSocietyLogo(societyLogoPath); } } }
			 * request.setAttribute("societyData", societyData);
			 */

			// for supplementary file info
			/*
			 * List<SupplementaryFileInformation> sFileList =
			 * iBrowseService.getJournalSuppFileInformation(journalId); String journalPath =
			 * journalDetails.getPublisherCode() + "/" + "journals" + "/" +
			 * journalDetails.getJournalCode() + "/"; Path file = null; String filePath;
			 * String fileType; for (SupplementaryFileInformation suppFile : sFileList) {
			 * filePath = journalPath + "supp" + "/" + suppFile.getFileOriginalName();
			 * suppFile.setFilePath(filePath); file = new File(filePath).toPath(); int
			 * sizeInKB = new Double(Math.ceil(suppFile.getFileSize()) / 1024).intValue();
			 * suppFile.setFileSize(sizeInKB); try { fileType =
			 * ScholarStorUtilities.getTypeOfFile(file); suppFile.setFileType(fileType); }
			 * catch (IOException e) { suppFile.setFileType(""); } }
			 * request.setAttribute("suppFileInfoList", sFileList);
			 * 
			 * request.setAttribute("staticUrl", staticUrl + "/authenticate");
			 * request.setAttribute("identifier", staticUrl + "/" +
			 * journalDetails.getJournalTitle());
			 * 
			 * if (issueVolumeList != null) { String tocUrl = "/toc/" +
			 * journalDetails.getJournalCode() + "/" + issueVolumeList.getVolumeNumber() +
			 * "/" + issueVolumeList.getNumber(); setPreviousNextIssues(request, journalId,
			 * tocUrl); }
			 */
			return SUCCESS;
		}

	}

		@Action(value = "publicationArticles", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
				@Result(name = "success", type = "freemarker", location = "ftl/journal/publicationArticles.ftl") })
	public String readPublicationArticles() {
		getLogger().debug("In PublicationAction  - readPublicationArticles");
		HttpServletRequest request = getRequest();
		String target = SUCCESS;
         
		  HttpServletResponse response = getResponse();
		 String journalCode = request.getParameter("jCode").trim();
//         System.out.println("jcode "+journalCode);
//		    if (journalCode == null || journalCode.trim().isEmpty()) {
//		        return INPUT;
//		    }
//		    journalCode = journalCode.trim();
//
//		    // 🔹 Fetch full redirect URL from DB (no extra path)
//		    String bDomainUrl = journalService.getBDomainUrlForJournal(journalCode);
//
//
//		    if (StringUtils.isNotBlank(bDomainUrl)) {
//		        try {
//		            response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY); 
//		            response.setHeader("Location", bDomainUrl); 
//		            return null;
//		        } catch (Exception  e) {
//		            e.printStackTrace();
//		            return INPUT;
//		        }
//		    }
		// Getting article Content Bundle List
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		// getLogger().debug("SessionTrackingObject: " + sto.toString());
		List<String> articleContentBundleList = sto.getContentBundleList();

		String flag = "abstractArticle";
		request.setAttribute("flag", flag);
		String parentJournalCode = journalService.getParentJournalCode(journalCode);
		Journal journalDetails = journalService.getJournalDetailByCode(parentJournalCode);
		request.setAttribute("jCode", journalDetails.getJournalCode());

		Long journalId = journalDetails.getJournalId();
		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);

		String volNumber = "";
		String issueNumber = "";
		String label = "Current Issue";
		List<Article> articleList = null;
		List<String> checkDOI = null;
		Issue issueDetails = null;
		if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
			LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
			volNumber = request.getParameter("vol");
			issueNumber = request.getParameter("issue");
			issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()),
					volNumber, issueNumber);
			articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());
			label = "Table of Content";
		} else {
			issueDetails = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
			if (issueDetails != null) {
				volNumber = issueDetails.getVolumeNumber();
				issueNumber = issueDetails.getNumber();
				articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());
				/*
				 * for(Article article: articleList) article.setArticleAccessType("Paid");
				 */

			}
		}
		/* Journal Videos at issue level */
		if (issueDetails != null) {
			List<Video> journalVideos = contentBrowseService.getJournalVideosDetail(issueDetails.getIssueId(),
					getUseAWSS3(), getCloudfrontURL(), getS3Detail());
			request.setAttribute("journalVideos", journalVideos);
		}
		/* End */
		checkDOI = articleList.stream().map(Article::getArticleDoi).collect(Collectors.toList());
		List<HighlightedFigure> highlightedFigureFolderPath = contentBrowseService
				.highlightedFigureFolderPath(checkDOI);
		if (issueDetails != null && CollectionUtils.isNotEmpty(articleList)) {
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
					.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP);
			secureCommonPath.append(issueDetails.getVolumeNumber()).append(FILE_SEP).append(issueDetails.getNumber())
					.append(FILE_SEP);
			String commaSeparatedIDs = ScholarStorUtilities.convertToArticleIDs(articleList);
			Map<Long, String> articleKeywordsMap = contentBrowseService.getArticleKewords(commaSeparatedIDs);

			articleList.forEach(a -> {
				// a.setAbstractData(ScholarStorUtilities.html2text(a.getAbstractData()));
				// a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle(),
				// 30, ' ', ' ', Constants.ELLIPSIS));
				List<HighlightedFigure> highlightedFigurees = highlightedFigureFolderPath.stream()
						.filter(l1 -> l1.getDoi().equals(a.getArticleDoi())).collect(Collectors.toList());
				if ((highlightedFigurees != null && !highlightedFigurees.isEmpty())
						&& highlightedFigurees.get(0) != null) {
					a.setImageAbsPath(highlightedFigurees.get(0) != null
							? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigurees.get(0).getImage(),
									getUseAWSS3(), getCloudfrontURL())
							: "/assets/img/featured-icon.png");
				} else {
					a.setImageAbsPath("/assets/img/featured-icon.png");
				}
				if (articleKeywordsMap != null) {
					a.setArticleKeywords(articleKeywordsMap.get(a.getArticleId()));
				}
				a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),
						900000, ' ', ' ', Constants.ELLIPSIS));
				/*
				 * a.setPdfExist(false); boolean pdfExist =
				 * ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
				 * secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "",
				 * a.getFileNamePrefix(), ".pdf", getUseAWSS3(), getS3Detail()); if (pdfExist) {
				 * a.setPdfExist(true); }
				 */
				if (CollectionUtils.isNotEmpty(articleContentBundleList)
						&& articleContentBundleList.contains(a.getArticleDoi())) {
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				}
			});
		}

		request.setAttribute("pageHeader", label);
		request.setAttribute("articleList", articleList);

		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);

		journalDetails.setVolume(volNumber);
		journalDetails.setNumber(issueNumber);
		request.setAttribute("issueDetails", issueDetails);
		request.setAttribute("journal", journalDetails);
		request.setAttribute("accessType", "TOC");
		request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias());
		request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);
		// Retrieve common journal details
		fetchCommonDetails(request, journalDetails);

		/*
		 * if (issueDetails != null) { String tocUrl = "/toc/" + journalCode + "/" +
		 * issueDetails.getVolumeNumber() + "/" + issueDetails.getNumber();
		 * setPreviousNextIssues(request, journalDetails.getJournalId(), tocUrl); }
		 */

		return target;

	}

	@Action(value = "editorialBoard", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/editorialBoard.ftl"),
			@Result(name = "input", type = "freemarker", location = "ftl/journal/editorialBoardStatic.ftl") })
	public String editorialBoard() {
		HttpServletRequest request = getRequest();
		 HttpServletResponse response = getResponse();
		 String journalCode = request.getParameter("jCode").trim();
//          System.out.println("jcode "+journalCode);
//		    if (journalCode == null || journalCode.trim().isEmpty()) {
//		        return INPUT;
//		    }
//		    journalCode = journalCode.trim();
//
//		    // 🔹 Fetch full redirect URL from DB (no extra path)
//		    String bDomainUrl = journalService.getBDomainUrlForJournal(journalCode);
//
//
//		    if (StringUtils.isNotBlank(bDomainUrl)) {
//		        try {
//		            response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY); 
//		            response.setHeader("Location", bDomainUrl); 
//		            return null;
//		        } catch (Exception  e) {
//		            e.printStackTrace();
//		            return INPUT;
//		        }
//		    }
		
		request.setAttribute("jCode", journalCode);

		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		request.setAttribute("journal", journalDetails);

		Long journalId = journalDetails.getJournalId();
		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);

		// Editorial Information
		Map<String, List<Editor>> editorialInfo = iBrowseService.getEditorsByCode(journalCode);
		request.setAttribute("editorialInfo", editorialInfo);

		List<String> editorRoleList = iBrowseService.getEditorRoleList(journalCode);
		request.setAttribute("editorRoleList", editorRoleList);
		
		//JAYPEE-1674 
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);

		fetchCommonDetails(request, journalDetails);
		if (journalDetails != null && (journalDetails.getJournalCode().equalsIgnoreCase("JFASAP"))) {
			return INPUT;
		}

		return SUCCESS;
	}

	@Action(value = "manuscriptTrack", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/manuscriptTrack.ftl") })
	public String manuscriptTrack() {
		HttpServletRequest request = getRequest();
		String journalCode = request.getParameter("jCode");
		request.setAttribute("jCode", journalCode);

		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		request.setAttribute("journal", journalDetails);

		Long journalId = journalDetails.getJournalId();
		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);
		
		//JAYPEE-1674 
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);

		fetchCommonDetails(request, journalDetails);

		return SUCCESS;
	}

	public String manuscriptTrackDetail() {
		HttpServletRequest request = getRequest();
		String manuscriptId = request.getParameter("manuscriptId");
		String jCode = request.getParameter("jCode");
		setManuscriptDetail(manuscriptService.getManuscriptDetail(manuscriptId, jCode));
		return SUCCESS;
	}

	@Action(value = "editorDetail", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/editorialInfo.ftl") })
	public String editorDetails() {
		String editorId = getRequest().getParameter("editorId");
		Editor editorDetail = iBrowseService.getEditorDetails(Long.parseLong(editorId));
		StringBuilder editorImagePath = new StringBuilder();
		if (StringUtils.isNotBlank(editorDetail.getEditorImage())) {
			editorImagePath
					.append(ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
							ImagePathFolderName.EDITOR.getFolderName(), getUseAWSS3(), getCloudfrontURL()))
					.append(editorDetail.getEditorImage());
		}
		editorDetail.setEditorImage(editorImagePath.toString());
		getRequest().setAttribute("editor", editorDetail);
		return SUCCESS;
	}

	@Action(value = "showJournalMetrics", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/journalMetrics.ftl") })
	public String showJournalMetrics() {
		HttpServletRequest request = getRequest();
		String jCode = getRequest().getParameter("jCode");

		Issue articleVolumeIssue = null;
		StringBuilder highFigPath = new StringBuilder("/");
		String imgCompleteName = "";
		HighlightedFigure highlightedFigure = null;
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);

		// METRICS TAB
		TopArtifactSearchDTO topArtifactSearchDTO = new TopArtifactSearchDTO();
		topArtifactSearchDTO.setUrl(piwikUrl);
		topArtifactSearchDTO.setAuthToken(piwikAuthToken);
		topArtifactSearchDTO.setSiteId(piwikSiteId);
		topArtifactSearchDTO.setModuleName(Constants.SEARCH_MODULE_API);
		topArtifactSearchDTO.setMethodName(Constants.SEARCH_METHOD_URL);
		StringBuilder segmentString = new StringBuilder("pageUrl=@");
		segmentString.append(jCode + "/doi");
		topArtifactSearchDTO.setSearchSegment(segmentString.toString());
		topArtifactSearchDTO.setResponseFormat(Constants.JSON);
		topArtifactSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
		topArtifactSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
		topArtifactSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
		topArtifactSearchDTO.setRecordCount("5");
		List<TopArtifactSearchResult> topArticle = articleService.getJournalTopArticles(topArtifactSearchDTO);

		for (TopArtifactSearchResult topArticles : topArticle) {
			articleVolumeIssue = journalService.getArticleVolumeNoIssueNo(journalDetails.getJournalId(),
					topArticles.getDoi());
			highlightedFigure = contentBrowseService.getHighlightedFigure(topArticles.getDoi());
			highFigPath = new StringBuilder("/");
			highFigPath.append(getPublisherCode()).append("/journals/").append(jCode).append("/")
					.append(articleVolumeIssue.getVolumeNumber()).append("/").append(articleVolumeIssue.getNumber())
					.append("/").append("graphic").append("/");
			imgCompleteName = "";
			if (highlightedFigure != null) {
				imgCompleteName = ScholarStorUtilities.getImageName(highlightedFigure.getImage(), "-thumb");
				topArticles.setImage_url(highFigPath + imgCompleteName);
			} else {
				topArticles.setImage_url("/assets/img/featured-icon.png");
			}
		}
		getRequest().setAttribute("topArticle", topArticle);

		// PLATFORM TAB
		JournalMetrics journalMetrics = journalService.getJournalPlatformData(journalDetails.getJournalId());
		journalMetrics.setjCode(jCode);
		topArtifactSearchDTO.setRecordCount("0");
		journalMetrics = journalService.getJournalPlatformDataViewCount(journalMetrics, topArtifactSearchDTO);
		getRequest().setAttribute("journalMetrics", journalMetrics);

		request.setAttribute("journalDetails", journalDetails);
		return SUCCESS;
	}

	@Action(value = "archiveArticle", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/previousIssues.ftl") })
	public String archiveArticleAction() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		if (sto.getUser() != null) {
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
		}
		String jCode = request.getParameter("jCode");
		request.setAttribute("jCode", jCode);

		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		Long journalId = journalDetails.getJournalId();

		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);

		int articlePublishedCount = journalService.getJournalArticleCount(journalId);
		request.setAttribute("articlePublishedCount", articlePublishedCount);

		int paginateValue = StringUtils.isEmpty(request.getParameter("pageNo")) ? 1
				: Integer.parseInt(request.getParameter("pageNo"));
		int startCount = Constants.LOOP_INT_0;

		if (paginateValue > Constants.LOOP_INT_1) {
			startCount = (paginateValue - Constants.LOOP_INT_1) * paginationListCount;
		}

		Map<String, List<Issue>> archiveMap = journalService.getPreviousIssueMap(journalId, startCount,
				paginationListCount);
		if (archiveMap != null) {
			request.setAttribute("keyCount", archiveMap.keySet().size());
		}
		request.setAttribute("journal", journalDetails);
		request.setAttribute("archiveMap", archiveMap);

		int totalSize = journalService.getTotalVolumeCount(journalId);
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (totalSize > paginationListCount) {
			if (paginateValue > 1) {
				paginationMap.put("PREVIOUS", String.valueOf(previousValue));
			} else {
				paginationMap.put("PREVIOUS", "#");
			}
			int count = (int) Math.ceil((float) totalSize / paginationListCount);
			int pageNo = Constants.LOOP_INT_0;
			if (paginateValue >= Constants.LOOP_INT_5) {
				pageNo = paginateValue - Constants.LOOP_INT_3;
			}
			int loopArticle = Constants.LOOP_INT_9 + pageNo;
			if ((loopArticle) > count) {
				loopArticle = count;
			}
			for (int i = Constants.LOOP_INT_1 + pageNo; i <= count; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}

			if (paginateValue < count) {
				paginationMap.put("NEXT", String.valueOf(nextValue));
			} else {
				paginationMap.put("NEXT", "#");
			}
			request.setAttribute("paginationMap", paginationMap);
		} else {
			paginationMap.put("PREVIOUS", "#");
			paginationMap.put("1", "1");
			paginationMap.put("NEXT", "#");
			request.setAttribute("paginationMap", paginationMap);
		}
		request.setAttribute("paginationCount", paginateValue);
		request.setAttribute("currentPage",
				StringUtils.isEmpty(request.getParameter("pageNo")) ? "1" : request.getParameter("pageNo"));
		request.setAttribute("startCount",
				totalSize == 0 ? 0 : (paginateValue * paginationListCount - paginationListCount + 1));
		request.setAttribute("total",
				totalSize < (paginateValue * paginationListCount) ? totalSize : (paginateValue * paginationListCount));
		request.setAttribute("totalSize", totalSize);

		fetchCommonDetails(request, journalDetails);
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				jCode, getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);

		return SUCCESS;
	}

	@Action(value = "archiveArticleByVolume", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/previousIssues.ftl") })
	public String archiveArticleByVolumeAction() {
		HttpServletRequest request = getRequest();

		String volumeNo = request.getParameter("volumeNo");

		String jCode = request.getParameter("jCode");
		jCode = journalService.getParentJournalCode(jCode);
		request.setAttribute("jCode", jCode);
		request.setAttribute("archivePage", "Y");

		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		Long journalId = journalDetails.getJournalId();
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}

		fetchCommonDetails(request, journalDetails);

		Issue issue = getLatestIssueDetails(jCode);
		// Requested Volume Issue List
		List<Issue> volumeYearList = null;
		List<Issue> currentYearList = null;
		List<String> allVolumeNos = null;
		List<Issue> leftVolumeYearList = new ArrayList<>();
		List<Issue> rightVolumeYearList = new ArrayList<>();

		if (issue != null) {
			String volNumber = issue.getVolumeNumber();

			if (StringUtils.isBlank(volumeNo)) {
				volumeNo = volNumber;
			}

			String issueNumber = issue.getNumber();
			journalDetails.setVolume(volNumber);
			journalDetails.setNumber(issueNumber);
			request.setAttribute("journal", journalDetails);

			allVolumeNos = journalService.getAllVolumeDetailByJournalId(journalId, volNumber);
			Collections.sort(allVolumeNos, (a, b) -> Integer.parseInt(b) - Integer.parseInt(a));

			/*
			 * if (volNumber.equals(volumeNo) && allVolumeNos != null &&
			 * !allVolumeNos.isEmpty()) { volumeNo = allVolumeNos.get(0); }
			 */

			volumeYearList = journalService.getIssueDetails(journalId, volumeNo);
			if (volumeYearList != null && !volumeYearList.isEmpty()) {
				int count = 1;
				int half;
				if ((volumeYearList.size() % 2) == 0) {
					half = volumeYearList.size() / 2;
				} else {
					half = volumeYearList.size() / 2 + 1;
				}

				for (Issue volumeYearL : volumeYearList) {
					if (!StringUtils.isEmpty(volumeYearL.getCoverPageImage())) {
						volumeYearL.setCoverPage(FILE_SEP + journalDetails.getPublisherCode() + FILE_SEP
								+ Constants.STATIC_CONTENT_FOLDER + FILE_SEP + "journals" + FILE_SEP
								+ volumeYearL.getJournalCode() + FILE_SEP + volumeYearL.getVolumeNumber() + FILE_SEP
								+ volumeYearL.getNumber() + FILE_SEP + volumeYearL.getCoverPageImage());
						if (Constants.USE_AMAZON_S3_TRUE.equals(getUseAWSS3())) {
							volumeYearL.setCoverPage(getCloudfrontURL() + FILE_SEP + journalDetails.getPublisherCode()
									+ FILE_SEP + Constants.STATIC_CONTENT_FOLDER + FILE_SEP + "journals" + FILE_SEP
									+ volumeYearL.getJournalCode() + FILE_SEP + volumeYearL.getVolumeNumber() + FILE_SEP
									+ volumeYearL.getNumber() + FILE_SEP + volumeYearL.getCoverPageImage());
						}
					}

					if (count <= half) {
						leftVolumeYearList.add(volumeYearL);
					} else {
						rightVolumeYearList.add(volumeYearL);
					}
					count++;
				}
			}

			// Current Volume Issue List
			currentYearList = journalService.getIssueDetails(journalId, volNumber);
			if (!CollectionUtils.isEmpty(currentYearList)) {
				/*
				 * Iterator<Issue> itr = currentYearList.iterator(); while (itr.hasNext()) {
				 * Issue iss = itr.next(); if (iss.getVolumeNumber().equals(volNumber) &&
				 * iss.getNumber().equals(issueNumber)) { itr.remove(); } }
				 */
				for (Issue currentYearL : currentYearList) {
					if (!StringUtils.isEmpty(currentYearL.getCoverPageImage())) {
						currentYearL.setCoverPage(FILE_SEP + journalDetails.getPublisherCode() + FILE_SEP
								+ Constants.STATIC_CONTENT_FOLDER + FILE_SEP + "journals" + FILE_SEP
								+ journalDetails.getJournalCode() + FILE_SEP + currentYearL.getVolumeNumber() + FILE_SEP
								+ currentYearL.getNumber() + FILE_SEP + currentYearL.getCoverPageImage());
						if (Constants.USE_AMAZON_S3_TRUE.equals(getUseAWSS3())) {
							currentYearL.setCoverPage(getCloudfrontURL() + FILE_SEP + journalDetails.getPublisherCode()
									+ FILE_SEP + Constants.STATIC_CONTENT_FOLDER + FILE_SEP + "journals" + FILE_SEP
									+ journalDetails.getJournalCode() + FILE_SEP + currentYearL.getVolumeNumber()
									+ FILE_SEP + currentYearL.getNumber() + FILE_SEP
									+ currentYearL.getCoverPageImage());
						}
					}
				}
			}
		} else {
			request.setAttribute("journal", journalDetails);
		}

		Map<String, String> volumeYearMap = journalService.getVolumeYearMap(journalId);
		request.setAttribute("volumeYearMap", volumeYearMap);
		request.setAttribute("allYear", allVolumeNos);
		request.setAttribute("volumeYear", volumeNo);
		request.setAttribute("volumeYearList", volumeYearList);
		request.setAttribute("leftVolumeYearList", leftVolumeYearList);
		request.setAttribute("rightVolumeYearList", rightVolumeYearList);
		request.setAttribute("currentYearList", currentYearList);
		if (issue != null) {
			String tocUrl = "/toc/" + journalDetails.getJournalCode() + "/" + issue.getVolumeNumber() + "/"
					+ issue.getNumber();
			setPreviousNextIssues(request, journalId, tocUrl);
		}
		return SUCCESS;
	}

	@Action(value = "publicationOnlineArticles", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/publicationOnlineArticles.ftl") })
	public String publicationOnlineArticles() {
		HttpServletRequest request = getRequest();

		String jCode = request.getParameter("jCode");
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);

		List<Article> aopArticleList = null;

		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;
		int total = Integer.parseInt(totalNoOfAopArticle);
		String page = request.getParameter("page");

		if (StringUtils.isNotEmpty(page)) {
			paginateValue = Integer.parseInt(page);
		}

		if (paginateValue > Constants.LOOP_INT_1) {
			startCount = (paginateValue - Constants.LOOP_INT_1) * total;
		}

		aopArticleList = contentBrowseService.getAopArticle(journalDetails.getJournalId(), getUseAWSS3(),
				getCloudfrontURL(), startCount, total);

		if (CollectionUtils.isNotEmpty(aopArticleList)) {
			List<String> articleContentBundleList = ScholarStorResourceAccessUtil.getSessionTrackingObject(request)
					.getContentBundleList();
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
					.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(jCode).append(FILE_SEP)
					.append("aop").append(FILE_SEP);
			aopArticleList.forEach(a -> {
				a.setPdfExist(false);
				boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
						secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(), ".pdf",
						getUseAWSS3(), getS3Detail());
				if (pdfExist) {
					a.setPdfExist(true);
				}
				if (CollectionUtils.isNotEmpty(articleContentBundleList)
						&& articleContentBundleList.contains(a.getArticleDoi())) {
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				}
			});
		}

		int sizeResult = articleService.getAopArticleCount(journalDetails.getJournalId());
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > total) {
			if (paginateValue > 1) {
				paginationMap.put(Constants.PAGINATION_FIRST, "1");
				paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
			}
			int count = (int) Math.ceil((float) sizeResult / total);
			int pageNo = Constants.LOOP_INT_0;
			if (paginateValue >= Constants.LOOP_INT_5) {
				pageNo = paginateValue - Constants.LOOP_INT_3;
			}
			int loopArticle = Constants.LOOP_INT_9 + pageNo;
			if ((loopArticle) > count) {
				loopArticle = count;
			}
			for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopArticle; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}

			if (paginateValue < count) {
				paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
				paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
			}
			request.setAttribute("sizeResult", paginationMap);
		}
		request.setAttribute("aopArticleList", aopArticleList);
		request.setAttribute("jCode", jCode);
		request.setAttribute("aop", "Y");
		request.setAttribute("articleComaSeparatedDois", "");
		request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalTitle());
		request.setAttribute("paginationCount", paginateValue);

		fetchCommonDetails(request, journalDetails);

		// Previous Issue
		getLatestIssueDetails(jCode);

		request.setAttribute("isLatestIssue", 'Y');

		return SUCCESS;
	}

	private void fetchCommonDetails(HttpServletRequest request, Journal journalDetails) {
		Long journalId = journalDetails.getJournalId();

		Map<String, String> journalSettingMap = journalService.getJournalSettings(journalId);
		request.setAttribute("journalSettingMap", journalSettingMap);

		if (StringUtils.isNotBlank(journalSettingMap.get("overview"))) {
			request.setAttribute("shortOverview", ScholarStorUtilities.abbreviateStringByCharacters(
					ScholarStorUtilities.html2text(journalSettingMap.get("overview")), 200, ' ', ' ', " "));
		}

		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.JOURNAL_LOGO))) {
			getRequest().setAttribute("JournalLogo",
					ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(),
							journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL())
							+ journalSettingMap.get(Constants.JOURNAL_LOGO));
		} else {
			getRequest().setAttribute("JournalLogo", "NAT");
		}
		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.SOCIETY_LOGO))) {
			getRequest().setAttribute("societyLogon",
					ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(),
							journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL())
							+ journalSettingMap.get(Constants.SOCIETY_LOGO));
		} else {
			getRequest().setAttribute("societyLogon", "NAT");
		}
		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.SOCIETY_LOGO1))) {
			getRequest().setAttribute("societyLogon1",
					ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(),
							journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL())
							+ journalSettingMap.get(Constants.SOCIETY_LOGO1));
		} else {
			getRequest().setAttribute("societyLogon1", "NAT");
		}
		PublisherDTO publisherDTO = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(),
				getCloudfrontURL());
		getRequest().setAttribute("publisherDetail", publisherDTO);

		if (StringUtils.isNotBlank(journalDetails.getLicenseLogo())) {
			getRequest().setAttribute("licenseLogo",
					ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
							ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL())
							+ journalDetails.getLicenseLogo());
		}
		// fetchSocietyLogo(journalId);

	}

	private void setPreviousNextIssues(HttpServletRequest request, Long jId, String volumeIssueNumber) {
		List<String> getVolumeIssueList = null;
		try {
			getVolumeIssueList = journalService.getNextPreviousIssueList(jId);
		} catch (Exception e) {
			getLogger().error("Class: BrowseServiceImpl   Method: getJournalSideList()" + e);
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
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Issue issueVolumeList = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
		if (issueVolumeList != null) {
			getRequest().setAttribute("prevVolumeNo", issueVolumeList.getVolumeNumber());
			getRequest().setAttribute("jCode", journalDetails.getJournalCode());
		}

		return issueVolumeList;
	}

	@Action(value = "tocRedirect", results = {
			@Result(name = SUCCESS, type = "redirect", location = "${redirectUrl}") })
	public String tocRedirect() {
		String jCode = journalService.getParentJournalCode(getRequest().getParameter("jCode"));
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		setRedirectUrl("/" + journalDetails.getJournalCodeAlias());
		return SUCCESS;

	}

	@Action(value = "journalHome", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/journalHome.ftl") })
	public String journalHome() {
		HttpServletRequest request = getRequest();
		// SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		if (GoogleIndexingNonDoiAndJCodeValidation.onlyMainJournal(request, response, getLogger(), "journalHome",
				"PublicationAction.java", "journalHome()") == null) {
			return null;
		}

		// Cache manager used for banner + lens data caching
		CustomCacheManager customCacheManager = CustomCacheManager.getInstance();

		// Banner - cached to avoid DB hit on every page load
		List<Banner> listBanner = null;
		try {
			customCacheManager.createStoreIfNotExist("BannerStore");
			listBanner = (List<Banner>) customCacheManager.getCache("BannerStore", Constants.INFO_TYPE_JOURNAL);
			if (listBanner == null) {
				listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_JOURNAL,
						getUseAWSS3(), getCloudfrontURL());
				if (listBanner != null) {
					customCacheManager.setCache("BannerStore", Constants.INFO_TYPE_JOURNAL, listBanner);
					log.info("Loaded banner from DB and cached for JournalHomePage");
				}
			} else {
				log.info("Loaded banner from cache for JournalHomePage");
			}
		} catch (Exception e) {
			log.error("Error fetching banner from cache, falling back to DB: " + e);
			listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_JOURNAL,
					getUseAWSS3(), getCloudfrontURL());
		}
		request.setAttribute("banner", listBanner);

		JournalStats journalStats = journalService.getAllJournalStats();
		request.setAttribute("journalStats", journalStats);

		int editorCount = journalService.getJournalEditorCount();
		request.setAttribute("editorCount", editorCount);

		int articleReadership = journalService.getArticleReadership();
		request.setAttribute("articleReadership", articleReadership);

		List<Editor> editorInChiefList = journalService.getEditorInChiefList(getPublisherCode(),
				Constants.INFO_TYPE_JOURNAL, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("editorInChiefList", editorInChiefList);

		int articlePublishedCount = journalService.getJournalArticleCount();
		request.setAttribute("articlePublishedCount", articlePublishedCount);

		ManuscriptDetail manuscriptDetail = manuscriptService.getManuscriptTotalCountDetail(null);
		request.setAttribute("totalManuscriptCount", manuscriptDetail != null ? manuscriptDetail.getTotalManuscripts() : 0);

	
		// START JAYP-353{JournalHomePAGE}
		// Start Lens Graph Code for JournalHome Page
		List<String> journalTitle = journalService.getJournalTitle(null);
		LensMatricsDetail lensDetail = null;
		try {
			customCacheManager.createStoreIfNotExist("LensMatricsDetailStore");
			lensDetail = (LensMatricsDetail) customCacheManager.getCache("LensMatricsDetailStore", null);
			if (lensDetail == null) {
				lensDetail = lensMatricsService.getDocumnetsCountAndPublicationYear(journalTitle);
				if (lensDetail != null) {
					customCacheManager.setCache("LensMatricsDetailStore", null, lensDetail);
					log.info("Getting LensDetail from Lens API For JournalHomePage");
					
					List<String> docCount = new ArrayList<>();
					for (JsonNode node : lensDetail.getAggregations().get("date_histo")) {
						docCount.add(node.fields().next().getValue().asText());
					}
					request.setAttribute("documentCount", docCount);
					JsonNode scholarlyCitationsCountJournalHome = lensDetail.getAggregations().get("scholarly_citations");
					request.setAttribute("scholarlyCitationsCountJournalHome", scholarlyCitationsCountJournalHome);

					JsonNode author_count = lensDetail.getAggregations().get("author_count");
					request.setAttribute("citedAuthors", author_count);

					ObjectMapper objectMapper = new ObjectMapper();

					JsonNode node = objectMapper.valueToTree(lensDetail.getAggregations());
					JsonNode x = node.get("date_histo");
					Map<String, Object> result = objectMapper.convertValue(x, new TypeReference<Map<String, Object>>() {
					});
					Set keys = result.keySet();
					Iterator i = keys.iterator();
					List<String> year = new ArrayList<>();

					while (i.hasNext()) {
						year.add(i.next().toString());
					}
					request.setAttribute("publicationYear", year);
				} 
				} else {
				    log.info("Getting lensDetail from Cache For JournalHomePage");
				    List<String> docCount = new ArrayList<>();
				    for (JsonNode node : lensDetail.getAggregations().get("date_histo")) {
				    	docCount.add(node.fields().next().getValue().asText());
				    }
				    request.setAttribute("documentCount", docCount);
				    JsonNode scholarlyCitationsCountJournalHome = lensDetail.getAggregations().get("scholarly_citations");
				    request.setAttribute("scholarlyCitationsCountJournalHome", scholarlyCitationsCountJournalHome);

				    JsonNode author_count = lensDetail.getAggregations().get("author_count");
				    request.setAttribute("citedAuthors", author_count);

				    ObjectMapper objectMapper = new ObjectMapper();

				    JsonNode node = objectMapper.valueToTree(lensDetail.getAggregations());
				    JsonNode x = node.get("date_histo");
				    Map<String, Object> result = objectMapper.convertValue(x, new TypeReference<Map<String, Object>>() {
				    });
				    Set keys = result.keySet();
				    Iterator i = keys.iterator();
				    List<String> year = new ArrayList<>();

				    while (i.hasNext()) {
				    	year.add(i.next().toString());
				    }
				    request.setAttribute("publicationYear", year);
					}
		} catch (Exception e) {
			log.info("Getting Exception occure in lensDetail For JournalHomepage");
			e.printStackTrace();
		}

		// END JAYP-353 {JournalHomePAGE}
		// End Lens Graph Code for JournalHome Page

		Map<String, String> journalNameList = journalService.getAllJournal().stream()
				.collect(Collectors.toMap(Journal::getJournalCode, Journal::getJournalTitle));
		request.setAttribute("journalNameList", journalNameList);

		Map<String, String> journalNameMap = new HashMap<String, String>();
		journalService.getAllJournal().stream().forEach(journal -> {
			journal.setJournalCode(journal.getJournalUrl() + "/journalDetails/" + journal.getJournalCode());
			journalNameMap.put(journal.getJournalCode(), journal.getJournalTitle());
		});
		request.setAttribute("journalNameMap", journalNameMap);

		savePropertiesInSession(request);

		request.setAttribute("manuscriptBaseUrl", manuscriptBaseUrl);
		List<EventSeminar> eventsList = iBrowseService.getEventSeminer(getPublisherCode(), Constants.EVENT_TYPE_EVENT,
				Constants.JOURNALS_FOLDER, 0);
		if (CollectionUtils.isNotEmpty(eventsList)) {
			String baseStaticPath = ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
					ImagePathFolderName.EVENTS.getFolderName(), getUseAWSS3(), getCloudfrontURL());
			eventsList.stream().forEach(event -> {
				event.setStart(LocalDateUtil.formatDateTime(event.getStartDate(), dateFormat));
				event.setEnd(LocalDateUtil.formatDateTime(event.getEndDate(), dateFormat));
				if (!StringUtils.isEmpty(event.getImageName())) {
					event.setImageName(baseStaticPath + event.getImageName());
				}
			});
			request.setAttribute("eventsList", eventsList);
		}
		/* fetchCommonData(request); */

		List<Journal> journalHomeImage = journalService.getJournalHomeImagePopUp(getUseAWSS3(), getCloudfrontURL());
		if (!CollectionUtils.isEmpty(journalHomeImage)) {
			request.setAttribute("journalImage", journalHomeImage);
			request.setAttribute("timerJournal", 3);
		}

		return SUCCESS;

	}

	@Action(value = "mostDownloadedArticles", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/mostDownloadedArticles.ftl") })
	public String mostDownloadedArticles() {
		List<Article> mostViewedArticleList = new ArrayList<>();
		HttpServletRequest request = getRequest();
		String jCode = getRequest().getParameter("jCode").toUpperCase();
		request.setAttribute("jCode", jCode);
		HighlightedFigure highlightedFigure = null;
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);

		// METRICS TAB
		TopArtifactSearchDTO topArtifactSearchDTO = new TopArtifactSearchDTO();
		topArtifactSearchDTO.setUrl(piwikUrl);
		topArtifactSearchDTO.setAuthToken(piwikAuthToken);
		topArtifactSearchDTO.setSiteId(piwikSiteId);
		topArtifactSearchDTO.setModuleName(Constants.SEARCH_MODULE_API);
		topArtifactSearchDTO.setMethodName(Constants.SEARCH_METHOD_URL);
		StringBuilder segmentString = new StringBuilder("pageUrl=@");
		segmentString.append("/doi/pdfreader/");
		topArtifactSearchDTO.setSearchSegment(segmentString.toString());
		topArtifactSearchDTO.setResponseFormat(Constants.JSON);
		topArtifactSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
		topArtifactSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
		topArtifactSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
		topArtifactSearchDTO.setRecordCount("1000");
		List<Article> articleList = contentBrowseService.getMostlyViewedArticles(Integer.parseInt(paginationCount),
				journalDetails);

		if (CollectionUtils.isNotEmpty(articleList)) {
			articleList.stream().filter(article -> jCode.equals(article.getJournalCode()))
					.collect(Collectors.toCollection(() -> mostViewedArticleList));

			for (Article article : mostViewedArticleList) {
				// Highlighted Figure
				highlightedFigure = contentBrowseService.getHighlightedFigure(article.getArticleDoi());
				article.setArticleCitation(ScholarStorUtilities
						.html2text(iCitationService.generateArticleCitation(article.getArticleId(), "Text")));

				if (highlightedFigure != null) {
					article.setImageAbsPath(highlightedFigure.getImage());
				} else {
					article.setImageAbsPath("/assets/img/featured-icon.png");
				}
			}
		}
		Issue issueVolumeDetails = getLatestIssueDetails(jCode);
		request.setAttribute("articleList", mostViewedArticleList);
		request.setAttribute("journal", journalDetails);
		request.setAttribute("issueDetails", issueVolumeDetails);
		
		//JAYPEE-1674 
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);

		if (StringUtils.isNotBlank(journalDetails.getLicenseLogo())) {
			getRequest().setAttribute("licenseLogo",
					ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
							ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL())
							+ journalDetails.getLicenseLogo());
		}
		return SUCCESS;
	}

	@Action(value = "subscribeJournal", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/addJournalInCart.ftl") })
	public String subscribeJournal() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String journalCode = request.getParameter("jCode").trim();
		
//		 if (StringUtils.isBlank(journalCode)) {
//        return INPUT;
//    }
//
//    // 🔹 Fetch B-domain from DB for this journal
//		 String bDomainUrl = journalService.getBDomainUrlForJournal(journalCode);
//
//    // ✅ If B-domain exists → Redirect directly there
//         if (StringUtils.isNotBlank(bDomainUrl)) {
//        // Add scheme if missing
//         if (!bDomainUrl.startsWith("http")) {
//            bDomainUrl = "https://" + bDomainUrl;
//         }
//
//        response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY); // 301
//        response.setHeader("Location", bDomainUrl);
//        return null; // Stop further processing
//        }
		
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		ResourceBean resourceBean = new ResourceBean();
		resourceBean.setJournalId(journalDetails.getJournalId());
		resourceBean.setJournalCode(journalCode);
		resourceBean.setJournalTitle(journalDetails.getJournalTitle());

		Long journalId = journalDetails.getJournalId();
		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);

		List<SubjectCategoryData> subjectCategories = subjectCategoryService.getSecondLevelSubjectCategories(false);
		request.setAttribute("subjectCategoriesList", subjectCategories);

		Map<String, String> issueSubscriptionDTOMap = subscriptionPriceService.getIssuePriceDetails(resourceBean);
		request.setAttribute("issueSubscriptionDTOMap", issueSubscriptionDTOMap);

		Map<String, String> journalSubscriptionPriceDTOMap = subscriptionPriceService
				.getJournalPriceDetails(resourceBean);
		request.setAttribute("journalSubscriptionPriceDTOMap", journalSubscriptionPriceDTOMap);

		List<String> volumeYears = journalService.getVolumeYears(journalCode);
		request.setAttribute("volumeYears", volumeYears);
		
		//JAYPEE-1674 
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		request.setAttribute("sto", sto);
		request.setAttribute("journal", journalDetails);
		request.setAttribute("jCode", journalCode);

		fetchCommonDetails(request, journalDetails);

		return SUCCESS;
	}

	@Action(value = "journalStaticPage", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/staticPage.ftl"),
			@Result(name = INPUT, location = "/WEB-INF/pages/error.jsp") })
	public String publicationStaticPage() {
		HttpServletRequest request = getRequest();
		
		String journalCode = request.getParameter("jCode").trim();

//	    if (journalCode == null || journalCode.trim().isEmpty()) {
//	        return INPUT;
//	    }
//	    journalCode = journalCode.trim();
//
//	    
//	    String bDomainUrl = journalService.getBDomainUrlForJournal(journalCode);
//	    if (bDomainUrl != null && !bDomainUrl.isEmpty()) {
//	        try {
//	            getResponse().sendRedirect(bDomainUrl); 
//	            return null; 
//	        } catch (IOException e) {
//	            e.printStackTrace();
//	            return INPUT;
//	        }
//	    }
	    
		String key = request.getParameter("page");
		//String journalCode = request.getParameter("jCode");
		request.setAttribute("jCode", journalCode);
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);

		Long journalId = journalDetails.getJournalId();
		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);
       
       //JAYPEE-1674
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);
		
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);

		if (StringUtils.isNotBlank(key)) {
			String locale = "en_US";
			String jCode = journalCode.toUpperCase();
			
			if(key.contains("grievance-redressal")) {
				String pageContent = ScholarStorResourceAccessUtil.getStaticPageFileContent(getTemplatePath(),
						getPublisherCode(), locale, key, ".html", getUseAWSS3(), getS3Detail(), Constants.JOURNALS_FOLDER,
						null);
				request.setAttribute(Constants.CONTENT_PATH, pageContent);
				request.setAttribute("staticPageTitle",iBrowseService.getStaticPageDetails(Constants.INFO_TYPE_JOURNAL, key));
			}else {
				String pageContent = ScholarStorResourceAccessUtil.getStaticPageFileContent(getTemplatePath(),
						getPublisherCode(), locale, key, ".html", getUseAWSS3(), getS3Detail(), "journals", jCode);
				request.setAttribute(Constants.CONTENT_PATH, pageContent);
				if ("author_instructions".equals(key)) {
					request.setAttribute("staticPageTitle", "Author Instructions");
				} else if ("about".equals(key)) {
					// request.setAttribute("staticPageTitle", journalDetails.getJournalTitle());
				} else if ("advertisement".equals(key)) {
					request.setAttribute("staticPageTitle", "Advertisement");
				} else if ("abstract_index".equals(key)) {
					request.setAttribute("staticPageTitle",
							journalDetails.getJournalTitle() + " is Indexed and Abstracted with the Below Databases:");
				} else if ("policy".equals(key)) {
					request.setAttribute("staticPageTitle", "Policy");
				}
			}
		
		}
		fetchCommonDetails(request, journalDetails);
		return SUCCESS;
	}

	@Action(value = "journalHomeStaticPageContent", results = {
			@Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/staticPage.ftl"),
			@Result(name = INPUT, location = "/WEB-INF/pages/error.jsp") })
	public String journalHomeStaticPageContent() {
		HttpServletRequest request = getRequest();
		// SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		if (GoogleIndexingNonDoiAndJCodeValidation.onlyMainJournal(request, response, getLogger(),
				"jaypeeAccessstatsArticles", "PublicationAction.java", "jaypeeAccessstatsArticles()") == null) {
			return null;
		}
		String key = request.getParameter("key");

		if (StringUtils.isNotBlank(key)) {
			String locale = "en_US";
			String pageContent = ScholarStorResourceAccessUtil.getStaticPageFileContent(getTemplatePath(),
					getPublisherCode(), locale, key, ".html", getUseAWSS3(), getS3Detail(), Constants.JOURNALS_FOLDER,
					null);
			request.setAttribute(Constants.CONTENT_PATH, pageContent);
			request.setAttribute("staticPageTitle",
					iBrowseService.getStaticPageDetails(Constants.INFO_TYPE_JOURNAL, key));
		}

		if ("For-Authors".equalsIgnoreCase(key)) {
			Map<String, String> journalNameList = journalService.getAllJournal().stream()
					.collect(Collectors.toMap(Journal::getJournalCode, Journal::getJournalTitle));
			request.setAttribute("journalNameList", journalNameList);
		}

		/*
		 * savePropertiesInSession(request); fetchCommonData(request);
		 */
		return SUCCESS;
	}

	private void fetchSocietyLogo(Long journalId) {
		Society societyData = journalService.getPrimarySocietyDetails(journalId);
		if (societyData != null && StringUtils.isNotEmpty(societyData.getSocietyLogo())) {
			getRequest().setAttribute("societyLogo",
					ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
							ImagePathFolderName.SOCIETY.getFolderName(), getUseAWSS3(), getCloudfrontURL())
							+ societyData.getSocietyLogo());
		}
	}

	@Action(value = "journalAlert", results = {
			@Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/ealert.ftl"),
			@Result(name = INPUT, location = "/WEB-INF/pages/error.jsp") })
	public String journalAlert() {
		return SUCCESS;
	}

	@Action(value = "purchaseForm", interceptorRefs = { @InterceptorRef("accessCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/purchaseForm.ftl") })
	public String purchaseForm() {
		HttpServletRequest request = getRequest();
		ResourceBean resourceBeanData = (ResourceBean) request.getAttribute("resourceBean");

		if (resourceBeanData != null) {
			String jCode = request.getParameter("jCode");
			request.setAttribute("jCode", jCode);
			Journal journalDetails = journalService.getJournalDetailByCode(jCode);
			request.setAttribute("journal", journalDetails);
			Article article = contentBrowseService.getArticleDetails(resourceBeanData.getArticleId());
			List<Author> authors = contentBrowseService.getArticleAuthor(resourceBeanData.getArticleId());
			StringBuilder str = new StringBuilder();
			if (CollectionUtils.isNotEmpty(authors)) {
				List<String> authName = new ArrayList<>();
				for (Author author : authors) {
					if (StringUtils.isNotBlank(author.getAuthorName())) {
						authName.add(author.getAuthorName());
						str.append(author.getAuthorName()).append(",");
					}
				}
				String[] array = new String[authName.size()];
				authName.toArray(array);
				article.setAuthors(array);
			}
			request.setAttribute("article", article);
			request.setAttribute("authors", str.deleteCharAt(str.length() - 1).toString());
			List<SubscriptionPriceDTO> articleSubscriptionPriceDTO = subscriptionPriceService
					.getArticlePriceDetails(resourceBeanData);
			if (CollectionUtils.isNotEmpty(articleSubscriptionPriceDTO)) {
				request.setAttribute("subscriptionPrice", articleSubscriptionPriceDTO.get(0));
			}
		}

		return SUCCESS;
	}

	public String savePurchaseForm() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		try {
			PurchaseForm purchaseForm = new PurchaseForm();
			purchaseForm.setTitle(request.getParameter("txtTitle"));
			purchaseForm.setUserName(request.getParameter("txtUName"));
			purchaseForm.setFirstName(request.getParameter("txtFName"));
			purchaseForm.setLastName(request.getParameter("txtLName"));
			purchaseForm.setAddressOne(request.getParameter("txtAdd1"));
			purchaseForm.setAddressTwo(request.getParameter("txtAdd2"));
			purchaseForm.setAddressThree(request.getParameter("txtAdd3"));
			purchaseForm.setCity(request.getParameter("txtCity"));
			purchaseForm.setState(request.getParameter("txtState"));
			purchaseForm.setCountry(request.getParameter("txtCountry"));
			purchaseForm.setZipCode(request.getParameter("txtCode"));
			purchaseForm.setEmail(request.getParameter("txtEMail"));
			purchaseForm.setConfirmEmail(request.getParameter("txtConfirmEMail"));
			purchaseForm.setTelephone(request.getParameter("txtTel"));
			purchaseForm.setFax(request.getParameter("txtFax"));
			String journalTitle = request.getParameter("journalTitle");
			String articleType = request.getParameter("articleType");
			String articleTitle = request.getParameter("articleTitle");
			String author = request.getParameter("authors");
			String page = request.getParameter("page");
			String price = request.getParameter("price");
			String doi = request.getParameter("doi");
			Properties properties = getMailProperties();
			Map<String, Object> model = new HashMap<>();
			model.put("STO", sto);
			model.put("senderName", purchaseForm.getFirstName());
			model.put("senderEmail", purchaseForm.getEmail());
			model.put("recipientName", purchaseForm.getFirstName());
			model.put("recipientEmail", purchaseForm);
			model.put("message", "Order received");
			model.put("subject", "Place Order Details");
			model.put("purchaseDate", LocalDate.now());
			model.put("domainLink", getHomePageUrl());
			model.put("title", purchaseForm.getTitle());

			model.put("username", purchaseForm.getUserName());
			model.put("firstName", purchaseForm.getFirstName());
			model.put("lastName", purchaseForm.getLastName());
			model.put("addressOne", purchaseForm.getAddressOne());
			model.put("addressTwo", purchaseForm.getAddressTwo());
			model.put("addressThree", purchaseForm.getAddressThree());
			model.put("city", purchaseForm.getCity());
			model.put("state", purchaseForm.getState());
			model.put("country", purchaseForm.getCountry());
			model.put("postalCode", purchaseForm.getZipCode());
			model.put("email", purchaseForm.getEmail());
			model.put("telephone", purchaseForm.getTelephone());
			model.put("fax", purchaseForm.getFax());

			model.put("journalTitle", journalTitle);
			model.put("articleType", articleType);
			model.put("articleTitle", articleTitle);
			model.put("authors", author);
			model.put("page", page);
			model.put("price", price);
			model.put("doi", doi);
			model.put("article", request.getParameter("article"));
			String purchaseFormTemplate = "purchaseFormTemplate.ftl";
			String subject = "Purchase Form";
			int result = getMailEngine().sendEmail(properties, getAppFromEmail(), ccEmail, subject,
					purchaseFormTemplate, model);
			// int result= getMailEngine().sendEmail(properties, getAppFromEmail(),
			// purchaseForm.getFirstName() + "<" + purchaseForm.getEmail() + ">", subject,
			// purchaseFormTemplate, model);
			if (result == 1) {
				setAjaxResponse("successfull");
			} else {
				setAjaxResponse("unsuccessfull");
			}
		} catch (Exception e) {
			getLogger().error("Class CartAction : savePlaceOrderRegistration " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}
		return SUCCESS;
	}

	@Action(value = "ciplaPublicationArticles", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/publicationArticles.ftl"),
			@Result(name = INPUT, type = "redirect", location = "${redirectUrl}") })
	public String readCiplaPublicationArticles() {
		getLogger().debug("In PublicationAction  - readPublicationArticles");
		HttpServletRequest request = getRequest();
		String target = SUCCESS;
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			String journalCode = request.getParameter("jCode").trim();

			String parentJournalCode = journalService.getParentJournalCode(journalCode);
			Journal journalDetails = journalService.getCiplaJournalDetailByCode(parentJournalCode,
					sto.getUser().getSpeciality());
			request.setAttribute("jCode", journalDetails.getJournalCode());

			String volNumber = "";
			String issueNumber = "";
			String label = "Current Issue";
			List<Article> articleList = null;

			Issue issueDetails = null;
			if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
				LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
				volNumber = request.getParameter("vol");
				issueNumber = request.getParameter("issue");
				issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()),
						volNumber, issueNumber);
				articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());
				label = "Table of Content";
			} else {
				issueDetails = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
				if (issueDetails != null) {
					volNumber = issueDetails.getVolumeNumber();
					issueNumber = issueDetails.getNumber();
					articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());

				}
			}

			/* CiplaJournal Videos at issue level */
			if (issueDetails != null) {
				List<Video> journalVideos = contentBrowseService.getJournalVideosDetail(issueDetails.getIssueId(),
						getUseAWSS3(), getCloudfrontURL(), getS3Detail());
				request.setAttribute("journalVideos", journalVideos);
			}
			/* End */

			if (issueDetails != null && CollectionUtils.isNotEmpty(articleList)) {
				StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
				secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
						.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode)
						.append(FILE_SEP);
				secureCommonPath.append(issueDetails.getVolumeNumber()).append(FILE_SEP)
						.append(issueDetails.getNumber()).append(FILE_SEP);
				articleList.forEach(a -> {
					HighlightedFigure highlightedFigure = contentBrowseService.getHighlightedFigure(a.getArticleDoi());
					a.setImageAbsPath(highlightedFigure != null
							? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigure.getImage(),
									getUseAWSS3(), getCloudfrontURL())
							: "/assets/img/featured-icon.png");
					a.setPdfExist(false);
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_OPEN);
					boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
							secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(),
							".pdf", getUseAWSS3(), getS3Detail());
					if (pdfExist) {
						a.setPdfExist(true);
					}

				});
			}

			request.setAttribute("pageHeader", label);
			request.setAttribute("articleList", articleList);
			if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
				journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails,
						getUseAWSS3(), getCloudfrontURL()));
			}

			journalDetails.setVolume(volNumber);
			journalDetails.setNumber(issueNumber);
			request.setAttribute("issueDetails", issueDetails);
			request.setAttribute("journal", journalDetails);
			request.setAttribute("accessType", "TOC");
			request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
			// Retrieve common journal details
			fetchCommonDetails(request, journalDetails);
		} else {
			setRedirectUrl(FILE_SEP + "toc" + FILE_SEP + request.getParameter("jCode") + FILE_SEP
					+ request.getParameter("vol") + FILE_SEP + request.getParameter("issue"));
			target = INPUT;
		}

		return target;

	}

	@Action(value = "aheadOfPrintArticles", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/aheadOfPrintArticles.ftl") })
	public String aheadOfPrintArticles() {
		// change for aop
		HttpServletRequest request = getRequest();
		String jpdAbstractArticle = "";
	
		String flag = "";
		String journalCode = request.getParameter("jCode").trim();
		request.setAttribute("jCode", journalCode);
		
		//added flag="false" for JAYPEE-2049 to deiplay only preproduction result.
		if(journalCode.equals("IJCPD")) {
			flag="false";
			
		if (StringUtils.isNotEmpty(request.getParameter("jpdAbstractArticle"))) {
			jpdAbstractArticle = request.getParameter("jpdAbstractArticle");
			request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
			flag = "jpdAbstractArticle";
			request.setAttribute("flag", flag);
		}
		String status =flag;
		request.setAttribute("flagStatus", status);
		getAopDetails(request, status);
		
		}else {
			
			if (StringUtils.isNotEmpty(request.getParameter("jpdAbstractArticle"))) {
				jpdAbstractArticle = request.getParameter("jpdAbstractArticle");
				request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
				flag = "jpdAbstractArticle";
				request.setAttribute("flag", flag);
			}
			String status = request.getParameter("flag");
			request.setAttribute("flagStatus", status);
			getAopDetails(request, status);
		}

		
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Long journalId = journalDetails.getJournalId();
		String disclimerValue = journalService.getDisclimerValue(journalId);
		request.setAttribute("disclimer", disclimerValue);
 
       //JAYPEE-1674
		List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
				journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
		String mUser = "mUser";
		String desktopUser = "desktopUser";
		if (request.getHeader("User-Agent").contains("Mobi")) {
			request.setAttribute("mUser", mUser);
		} else {
			request.setAttribute("desktopUser", desktopUser);
		}
		request.setAttribute("listAdvertisementImages", listAdvertisementImages);
		return SUCCESS;
	}

	// changes for aop
	@Action(value = "prePublishArticles", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/prePublish.ftl") })
	public String prePublishArticles() {
		// change for aop
		HttpServletRequest request = getRequest();
		String status = request.getParameter("flag");
		request.setAttribute("flagStatus", status);
		getAopDetails(request, status);

		return SUCCESS;

	}

	// changes for aop
	@Action(value = "onlineFirstArticles", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/onlineFirst.ftl") })
	public String onlineFirstArticles() {
		// change for aop
		HttpServletRequest request = getRequest();
		String status = request.getParameter("flag");
		request.setAttribute("flagStatus", status);
		getAopDetails(request, status);

		return SUCCESS;

	}

	@Action(value = "aheadOfPrintArticlesBrowse", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/aheadOfPrintArticles.ftl") })
	public String aheadOfPrintArticlesBrowse() {
		// change for aop
		HttpServletRequest request = getRequest();
		String jpdAbstractArticle = "";
		String flag = "";
		if (StringUtils.isNotEmpty(request.getParameter("jpdAbstractArticle"))) {
			jpdAbstractArticle = request.getParameter("jpdAbstractArticle");
			request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
			flag = "jpdAbstractArticle";
			request.setAttribute("flag", flag);
		}
		String status = request.getParameter("flag");
		request.setAttribute("flagStatus", status);
		getAopDetails(request, status);

		return SUCCESS;
	}

	/* Journal Video Details */
	@Action(value = "journalVideoDetails", interceptorRefs = {
			@InterceptorRef("videosAccessAnalyticsInterceptor") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/journalVideoDetails.ftl") })
	public String journalVideoDetails() {
		HttpServletRequest request = getRequest();
		// 1302 and SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		if (GoogleIndexingNonDoiAndJCodeValidation.urlValidateOnlyCipla_And_NotLogin(request, response, getLogger(),
				"journalVideoDetails", "PublicationAction.java", "journalVideoDetails()") == null) {
			return null;
		}

		String journalCode = request.getParameter("jCode");
		request.setAttribute("jCode", journalCode);
		Long videoId = Long.valueOf(request.getParameter("videoId"));
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Video video = contentBrowseService.getRelatedJournalVideoDetails(journalCode, videoId);
		request.setAttribute("video", video);

		String authorNames = contentBrowseService.getVideoAuthors(videoId);
		request.setAttribute("authorNames", authorNames);
		request.setAttribute("journal", journalDetails);
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER)
				.append("/journals/").append(video.getIsbn()).append(FILE_SEP).append(video.getVolumeNumber())
				.append(FILE_SEP).append(video.getIssueNumber()).append(FILE_SEP).append("Video").append(FILE_SEP)
				.append(video.getFileName());
		if (VideoResourceUtil.checkVideoExist(secureVideoPath.toString(), getUseAWSS3(), getS3Detail())) {
			request.setAttribute("videoAvailable", Constants.VIDEO_AVAILABILITY);
		} else {
			request.setAttribute("videoAvailable", Constants.VIDEO_NOT_AVAILABILITY);
		}

		if (StringUtils.isNotBlank(journalDetails.getLicenseLogo())) {
			getRequest().setAttribute("licenseLogo",
					ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
							ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL())
							+ journalDetails.getLicenseLogo());
		}
		return SUCCESS;
	}

	public String renderJournalVideo() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		// String isbn = request.getParameter("isbn");
		String journalCode = request.getParameter("jCode");
		Long videoId = Long.valueOf(request.getParameter("videoId"));
		String downloadYN = StringUtils.isNotBlank(request.getParameter("download")) ? request.getParameter("download")
				: "N";

		if ("Y".equals(downloadYN)) {
			setDownloadFile("attachment");
		} else {
			setDownloadFile("inline");
		}

		Video video = contentBrowseService.getRelatedJournalVideoDetails(journalCode, videoId);

		String videoFileName = video.getFileName();
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER)
				.append("/journals/").append(video.getIsbn()).append(FILE_SEP).append(video.getVolumeNumber())
				.append(FILE_SEP).append(video.getIssueNumber()).append(FILE_SEP).append("Video").append(FILE_SEP)
				.append(video.getFileName());
		setFileName(journalCode + "_" + videoFileName);
		setContentType("video/mp4");
		long videoSize = video.getFileSize();

		String status = journalProcessRequest(request, response, secureVideoPath.toString(), videoSize);

		return status;
	}

	private String journalProcessRequest(HttpServletRequest request, HttpServletResponse response,
			String secureVideoPath, long videoSize) {
		getLogger().debug("INSIDE processRequest start...");
		String templatePath = getTemplatePath();

		String rangeHeader = request.getHeader("range");
		getLogger().debug("processRequest - rangeHeader..." + rangeHeader);
		Range full = new Range(0, videoSize - 1, videoSize);
		List<Range> ranges = new ArrayList<>();

		// Validate and process Range
		try {
			response.setHeader("Accept-Encoding", "identity");
			response.setHeader("X-Frame-Options", "*");

			if (rangeHeader != null) {
				response.setHeader("Accept-Ranges", "bytes");
				// Range header should match format "bytes=n-n,n-n,n-n...". If not, then return
				// 416.
				if (!rangeHeader.matches("^bytes=\\d*-\\d*(,\\d*-\\d*)*$")) {
					response.setHeader("Content-Range", "bytes */" + videoSize); // Required in 416.
					response.sendError(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
					return SUCCESS;
				}

				// If any valid If-Range header, then process each part of byte range.
				if (ranges.isEmpty()) {
					getLogger().debug("...INSIDE processRequest ranges empty...");
					for (String part : rangeHeader.substring(6).split(",")) {
						long start = ScholarStorUtilities.extractLongFromString(part, 0, part.indexOf("-"));
						long end = ScholarStorUtilities.extractLongFromString(part, part.indexOf("-") + 1,
								part.length());

						if (start == -1) {
							start = videoSize - end;
							end = videoSize - 1;
						} else if (end == -1 || end > videoSize - 1) {
							end = videoSize - 1;
						}

						// Check if Range is syntactically valid. If not, then return 416.
						if (start > end) {
							response.setHeader("Content-Range", "bytes */" + videoSize); // Required in 416.
							response.sendError(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
							return SUCCESS;
						}

						// Add range.
						ranges.add(new Range(start, end, videoSize));
					}
				}
			}

			if (ranges.isEmpty()) {
				getLogger().debug("...INSIDE processRequest ranges empty...");
				response.setHeader("Accept-Ranges", "bytes");
				response.setHeader("Content-Range", "bytes 0-1/" + videoSize);
				response.setHeader("Content-Length", String.valueOf(videoSize));
				InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, full,
						getUseAWSS3(), getS3Detail());
				setInputStream(videoStream);
			} else if (ranges.get(0) == full) {
				getLogger().debug("...INSIDE processRequest ranges empty...");
				response.setHeader("Accept-Ranges", "bytes");
				response.setHeader("Content-Range",
						"bytes " + full.getStart() + "-" + full.getEnd() + "/" + full.getTotal());
				response.setHeader("Content-Length", String.valueOf(videoSize));
				InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, full,
						getUseAWSS3(), getS3Detail());
				setInputStream(videoStream);
			} else if (ranges.size() == 1) {
				getLogger().debug("...INSIDE processRequest single range...");
				// Return single part of file.
				Range range = ranges.get(0);
				response.setContentType(contentType);
				response.setHeader("Content-Range",
						"bytes " + range.getStart() + "-" + range.getEnd() + "/" + range.getTotal());
				response.setHeader("Content-Length", String.valueOf(range.getLength()));
				response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
				InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, range,
						getUseAWSS3(), getS3Detail());
				setInputStream(videoStream);
			} else {
				getLogger().debug("...INSIDE processRequest mulitpart/bytearray range...");
				// Return multiple parts of file.
				response.setContentType("multipart/byteranges; boundary=MULTIPART_BYTERANGES");
				response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);

				ServletOutputStream output = response.getOutputStream();
				for (Range range : ranges) {
					output.println();
					output.println("--MULTIPART_BYTERANGES");
					output.println("Content-Type: " + contentType);
					response.setHeader("Content-Range",
							"bytes " + range.getStart() + "-" + range.getEnd() + "/" + range.getTotal());
					InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath,
							range, getUseAWSS3(), getS3Detail());
					setInputStream(videoStream);
				}
				output.println();
				output.println("--MULTIPART_BYTERANGES--");
			}
		} catch (IOException e) {
			getLogger().debug("Excpetion in class - VideoAction, mehtod - processRequest ", e.getMessage());
		}

		getLogger().debug("...INSIDE processRequest END...");
		return SUCCESS;
	}
	/* End */

	@Override
	public String getUseAWSS3() {
		return useAWSS3;
	}

	@Override
	public void setUseAWSS3(String useAWSS3) {
		this.useAWSS3 = useAWSS3;
	}

	@Override
	public String getCloudfrontURL() {
		return cloudfrontURL;
	}

	@Override
	public void setCloudfrontURL(String cloudfrontURL) {
		this.cloudfrontURL = cloudfrontURL;
	}

	@Action(value = "accessstatsArticles", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/accessStatics.ftl") })
	public String accessstatsArticles() {
		getLogger().debug("In PublicationAction  - accessstatsArticles");
		HttpServletRequest request = getRequest();
		// Getting article Content Bundle List
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		getLogger().debug("SessionTrackingObject: " + sto);
		if (sto != null) {
			articleContentBundleList = sto.getContentBundleList();
		} else {
			articleContentBundleList = null;
		}
		/* List<String> articleContentBundleList = sto.getContentBundleList(); */

		String journalCode = request.getParameter("jCode").trim();

		String parentJournalCode = journalService.getParentJournalCode(journalCode);
		Journal journalDetails = journalService.getJournalDetailByCode(parentJournalCode);
		request.setAttribute("jCode", journalDetails.getJournalCode());

		String volNumber = "";
		String issueNumber = "";
		String label = "Access Statistic";
		List<Article> articleList = null;
		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? "0" : "") + month;
		int year = currentDate.getYear();
		// String tableName = "page_tracking" + "_" + currentMonth + "_" + year;
		Issue issueDetails = null;
		if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
			LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
			volNumber = request.getParameter("vol");
			issueNumber = request.getParameter("issue");
			issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()),
					volNumber, issueNumber);
			articleList = contentBrowseService.getPublicationArticlesforAcessStList(issueDetails.getIssueId(), month,
					year);
			label = "Access Statistics";
		} else {
			issueDetails = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
			if (issueDetails != null) {
				volNumber = issueDetails.getVolumeNumber();
				issueNumber = issueDetails.getNumber();
				articleList = contentBrowseService.getPublicationArticlesforAcessStList(issueDetails.getIssueId(),
						month, year);
				for (Article article : articleList) {
					article.setArticleAccessType("Paid");
				}

			}
		}

		if (issueDetails != null && CollectionUtils.isNotEmpty(articleList)) {
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
					.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP);
			secureCommonPath.append(issueDetails.getVolumeNumber()).append(FILE_SEP).append(issueDetails.getNumber())
					.append(FILE_SEP);
			String commaSeparatedIDs = ScholarStorUtilities.convertToArticleIDs(articleList);
			Map<Long, String> articleKeywordsMap = contentBrowseService.getArticleKewords(commaSeparatedIDs);
			articleList.forEach(a -> {
				HighlightedFigure highlightedFigure = contentBrowseService.getHighlightedFigure(a.getArticleDoi());
				a.setImageAbsPath(
						highlightedFigure != null
								? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigure.getImage(),
										getUseAWSS3(), getCloudfrontURL())
								: "/assets/img/featured-icon.png");
				a.setPdfExist(false);
				if (articleKeywordsMap != null) {
					a.setArticleKeywords(articleKeywordsMap.get(a.getArticleId()));
				}
				boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
						secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(), ".pdf",
						getUseAWSS3(), getS3Detail());
				if (pdfExist) {
					a.setPdfExist(true);
				}
				if (CollectionUtils.isNotEmpty(articleContentBundleList)
						&& articleContentBundleList.contains(a.getArticleDoi())) {
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				}
			});
		}

		request.setAttribute("pageHeader", label);
		request.setAttribute("articleList", articleList);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}

		journalDetails.setVolume(volNumber);
		journalDetails.setNumber(issueNumber);
		request.setAttribute("issueDetails", issueDetails);
		request.setAttribute("journal", journalDetails);
		request.setAttribute("accessType", "TOC");
		request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias());
		request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);
		// Retrieve common journal details
		fetchCommonDetails(request, journalDetails);

		if (issueDetails != null) {
			String tocUrl = "/toc/" + journalCode + "/" + issueDetails.getVolumeNumber() + "/"
					+ issueDetails.getNumber();
			setPreviousNextIssues(request, journalDetails.getJournalId(), tocUrl);
		}

		return SUCCESS;

	}

	@Action(value = "jaypeePublicationArticles", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/publicationArticles.ftl") })
	public String readJaypeePublicationArticles() {
		getLogger().debug("In PublicationAction  - readJaypeePublicationArticles");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		
		// Prevent browser from caching authenticated journal pages (fixes green lock persisting after logout)
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		
		// SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		if (GoogleIndexingNonDoiAndJCodeValidation.urlValidateAll(request, response, getLogger(),
				"jaypeePublicationArticles", "PublicationAction.java", "readJaypeePublicationArticles()") == null) {
			return null;
		}
		String target = SUCCESS;
		String url = request.getServerName();
		// Getting article Content Bundle List
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<String> subscribedJournalsList = new ArrayList<String>();
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
		}
		if (url.contains("ciplamed")) {
			request.setAttribute("ciplamed", "Y");
			if (sto != null) {
				if (sto.getUser() != null) {
					request.setAttribute("ciplamedUserLogged", "Y");
				} else if (!sto.getInstitutes().isEmpty()) {
					request.setAttribute("ciplamedUserLogged", "Y");
				} else {
					request.setAttribute("ciplamedUserLogged", "LY");
				}
			}
		} else {
			request.setAttribute("ciplamed", "N");
			request.setAttribute("ciplamedUserLogged", "N");
		}
		// getLogger().debug("SessionTrackingObject: " + sto.toString());
		List<String> articleContentBundleList = sto.getContentBundleList();

		String journalCode = request.getParameter("jCode").trim();
		String parentJournalCode = journalService.getParentJournalCode(journalCode);
		Journal journalDetails = journalService.getJournalDetailByCode(parentJournalCode);
		request.setAttribute("jCode", journalDetails.getJournalCode());
		request.setAttribute("jaypeeDigital", "Y");
		String volNumber = "";
		String issueNumber = "";
		String label = "Current Issue";
		List<Article> articleList = null;

		Issue issueDetails = null;
		if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
			LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
			volNumber = request.getParameter("vol");
			issueNumber = request.getParameter("issue");
			issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()),
					volNumber, issueNumber);
			articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());
			label = "Table of Content";
		} else {
			issueDetails = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
			if (issueDetails != null) {
				volNumber = issueDetails.getVolumeNumber();
				issueNumber = issueDetails.getNumber();
				articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());
				/*
				 * for(Article article: articleList) article.setArticleAccessType("Paid");
				 */

			}
		}
		/* Journal Videos at issue level */
		if (issueDetails != null) {
			List<Video> journalVideos = contentBrowseService.getJournalVideosDetail(issueDetails.getIssueId(),
					getUseAWSS3(), getCloudfrontURL(), getS3Detail());
			request.setAttribute("journalVideos", journalVideos);
		}
		/* End */
		if (issueDetails != null && CollectionUtils.isNotEmpty(articleList)) {
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
					.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP);
			secureCommonPath.append(issueDetails.getVolumeNumber()).append(FILE_SEP).append(issueDetails.getNumber())
					.append(FILE_SEP);
			articleList.forEach(a -> {
				// a.setAbstractData(ScholarStorUtilities.html2text(a.getAbstractData()));
				// a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle(),
				// 30, ' ', ' ', Constants.ELLIPSIS));
				HighlightedFigure highlightedFigure = contentBrowseService.getHighlightedFigure(a.getArticleDoi());
				a.setImageAbsPath(
						highlightedFigure != null
								? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigure.getImage(),
										getUseAWSS3(), getCloudfrontURL())
								: "/assets/img/featured-icon.png");
				// Scholarstor-1482
				a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),
						900000, ' ', ' ', Constants.ELLIPSIS));
				a.setPdfExist(false);
				boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
						secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(), ".pdf",
						getUseAWSS3(), getS3Detail());
				if (pdfExist) {
					a.setPdfExist(true);
				}
				if (CollectionUtils.isNotEmpty(articleContentBundleList)
						&& articleContentBundleList.contains(a.getArticleDoi())) {
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				}
			});
		}

		request.setAttribute("pageHeader", label);
		request.setAttribute("articleList", articleList);

		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}

		journalDetails.setVolume(volNumber);
		journalDetails.setNumber(issueNumber);
		request.setAttribute("issueDetails", issueDetails);
		request.setAttribute("journal", journalDetails);
		request.setAttribute("accessType", "TOC");
		request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias());

		// Retrieve common journal details
		fetchCommonDetails(request, journalDetails);

		/*
		 * if (issueDetails != null) { String tocUrl = "/toc/" + journalCode + "/" +
		 * issueDetails.getVolumeNumber() + "/" + issueDetails.getNumber();
		 * setPreviousNextIssues(request, journalDetails.getJournalId(), tocUrl); }
		 */

		return target;

	}

	@Action(value = "ciplaPagePublicationArticles", interceptorRefs = {
			@InterceptorRef("fetchCommonData") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/publicationArticles.ftl"),
					@Result(name = INPUT, type = "redirect", location = "${redirectUrl}") })
	public String readCiplaPagePublicationArticles() {
		getLogger().debug("In PublicationAction  - readPublicationArticles");
		HttpServletRequest request = getRequest();
		String target = SUCCESS;
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		request.setAttribute("jaypeeDigital", "Y");
		if (sto != null && sto.getUser() != null) {
			String journalCode = request.getParameter("jCode").trim();

			String parentJournalCode = journalService.getParentJournalCode(journalCode);
			Journal journalDetails = journalService.getCiplaJournalDetailByCode(parentJournalCode,
					sto.getUser().getSpeciality());
			if (journalDetails == null) {
				setRedirectUrl(myPageUrl);
				target = INPUT;
				return target;
			} else {
				request.setAttribute("jCode", journalDetails.getJournalCode());
			}
			String volNumber = "";
			String issueNumber = "";
			String label = "Current Issue";
			List<Article> articleList = null;
			if (sto != null && sto.getUser() != null) {
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			}

			Issue issueDetails = null;
			if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
				LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
				volNumber = request.getParameter("vol");
				issueNumber = request.getParameter("issue");
				issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()),
						volNumber, issueNumber);
				articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());
				label = "Table of Content";
			} else {
				issueDetails = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
				if (issueDetails != null) {
					volNumber = issueDetails.getVolumeNumber();
					issueNumber = issueDetails.getNumber();
					articleList = contentBrowseService.getPublicationArticlesList(issueDetails.getIssueId());

				}
			}

			/* CiplaJournal Videos at issue level */
			if (issueDetails != null) {
				List<Video> journalVideos = contentBrowseService.getJournalVideosDetail(issueDetails.getIssueId(),
						getUseAWSS3(), getCloudfrontURL(), getS3Detail());
				request.setAttribute("journalVideos", journalVideos);
			}
			/* End */

			if (issueDetails != null && CollectionUtils.isNotEmpty(articleList)) {
				StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
				secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
						.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode)
						.append(FILE_SEP);
				secureCommonPath.append(issueDetails.getVolumeNumber()).append(FILE_SEP)
						.append(issueDetails.getNumber()).append(FILE_SEP);
				articleList.forEach(a -> {
					HighlightedFigure highlightedFigure = contentBrowseService.getHighlightedFigure(a.getArticleDoi());
					a.setImageAbsPath(highlightedFigure != null
							? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigure.getImage(),
									getUseAWSS3(), getCloudfrontURL())
							: "/assets/img/featured-icon.png");
					a.setPdfExist(false);
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_OPEN);
					boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
							secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(),
							".pdf", getUseAWSS3(), getS3Detail());
					if (pdfExist) {
						a.setPdfExist(true);
					}

				});
			}

			request.setAttribute("pageHeader", label);
			request.setAttribute("articleList", articleList);
			if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
				journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails,
						getUseAWSS3(), getCloudfrontURL()));
			}

			journalDetails.setVolume(volNumber);
			journalDetails.setNumber(issueNumber);
			request.setAttribute("issueDetails", issueDetails);
			request.setAttribute("journal", journalDetails);
			request.setAttribute("accessType", "TOC");
			request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
			// Retrieve common journal details
			fetchCommonDetails(request, journalDetails);
		} else {
			setRedirectUrl(FILE_SEP + "toc" + FILE_SEP + request.getParameter("jCode") + FILE_SEP
					+ request.getParameter("vol") + FILE_SEP + request.getParameter("issue"));
			target = INPUT;
		}

		return target;

	}

	// Changes Journal All Issue for JPD
	@Action(value = "archiveAllArticle", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/previousIssues.ftl") })
	public String archiveAllArticleAction() {
		HttpServletRequest request = getRequest();
		// SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		if (GoogleIndexingNonDoiAndJCodeValidation.urlValidateAll(request, response, getLogger(),
				"jaypeeAccessstatsArticles", "PublicationAction.java", "jaypeeAccessstatsArticles()") == null) {
			return null;
		}
		getLogger().debug("In PublicationAction  - archiveAllArticle");
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
		}
		String jCode = request.getParameter("jCode");
		request.setAttribute("jCode", jCode);
		request.setAttribute("jaypeeDigital", "Y");
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		Long journalId = journalDetails.getJournalId();
		// request.setAttribute("journalTitle", journalDetails.getJournalTitle());

		int articlePublishedCount = journalService.getJournalArticleCount(journalId);
		request.setAttribute("articlePublishedCount", articlePublishedCount);

		int paginateValue = StringUtils.isEmpty(request.getParameter("pageNo")) ? 1
				: Integer.parseInt(request.getParameter("pageNo"));
		int startCount = Constants.LOOP_INT_0;

		if (paginateValue > Constants.LOOP_INT_1) {
			startCount = (paginateValue - Constants.LOOP_INT_1) * paginationListCount;
		}

		Map<String, List<Issue>> archiveMap = journalService.getPreviousIssueMap(journalId, startCount,
				paginationListCount);
		if (archiveMap != null) {
			request.setAttribute("keyCount", archiveMap.keySet().size());
		}
		request.setAttribute("journal", journalDetails);
		request.setAttribute("archiveMap", archiveMap);

		int totalSize = journalService.getTotalVolumeCount(journalId);
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (totalSize > paginationListCount) {
			if (paginateValue > 1) {
				paginationMap.put("PREVIOUS", String.valueOf(previousValue));
			} else {
				paginationMap.put("PREVIOUS", "#");
			}
			int count = (int) Math.ceil((float) totalSize / paginationListCount);
			int pageNo = Constants.LOOP_INT_0;
			if (paginateValue >= Constants.LOOP_INT_5) {
				pageNo = paginateValue - Constants.LOOP_INT_3;
			}
			int loopArticle = Constants.LOOP_INT_9 + pageNo;
			if ((loopArticle) > count) {
				loopArticle = count;
			}
			for (int i = Constants.LOOP_INT_1 + pageNo; i <= count; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}

			if (paginateValue < count) {
				paginationMap.put("NEXT", String.valueOf(nextValue));
			} else {
				paginationMap.put("NEXT", "#");
			}
			request.setAttribute("paginationMap", paginationMap);
		} else {
			paginationMap.put("PREVIOUS", "#");
			paginationMap.put("1", "1");
			paginationMap.put("NEXT", "#");
			request.setAttribute("paginationMap", paginationMap);
		}
		request.setAttribute("paginationCount", paginateValue);
		request.setAttribute("currentPage",
				StringUtils.isEmpty(request.getParameter("pageNo")) ? "1" : request.getParameter("pageNo"));
		request.setAttribute("startCount",
				totalSize == 0 ? 0 : (paginateValue * paginationListCount - paginationListCount + 1));
		request.setAttribute("total",
				totalSize < (paginateValue * paginationListCount) ? totalSize : (paginateValue * paginationListCount));
		request.setAttribute("totalSize", totalSize);

		// fetchCommonDetails(request, journalDetails);

		return SUCCESS;
	}

	@Action(value = "jaypeeAccessstatsArticles", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/accessStatics.ftl") })
	public String jaypeeAccessstatsArticles() {
		getLogger().debug("In PublicationAction  - jaypeeAccessstatsArticles");
		HttpServletRequest request = getRequest();
		// SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		if (GoogleIndexingNonDoiAndJCodeValidation.urlValidateAll(request, response, getLogger(),
				"jaypeeAccessstatsArticles", "PublicationAction.java", "jaypeeAccessstatsArticles()") == null) {
			return null;
		}

		// Getting article Content Bundle List
		String url = request.getServerName();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		getLogger().debug("SessionTrackingObject: " + sto);
		request.setAttribute("jaypeeDigital", "Y");
		if (sto != null) {
			articleContentBundleList = sto.getContentBundleList();
		} else {
			articleContentBundleList = null;
		}
		/* List<String> articleContentBundleList = sto.getContentBundleList(); */
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
		}
		if (url.contains("ciplamed")) {
			request.setAttribute("ciplamed", "Y");
			if (sto != null) {
				if (sto.getUser() != null) {
					request.setAttribute("ciplamedUserLogged", "Y");
				} else if (!sto.getInstitutes().isEmpty()) {
					request.setAttribute("ciplamedUserLogged", "Y");
				} else {
					request.setAttribute("ciplamedUserLogged", "LY");
				}
			}
		} else {
			request.setAttribute("ciplamed", "N");
			request.setAttribute("ciplamedUserLogged", "N");
		}
		String journalCode = request.getParameter("jCode").trim();

		String parentJournalCode = journalService.getParentJournalCode(journalCode);
		Journal journalDetails = journalService.getJournalDetailByCode(parentJournalCode);
		request.setAttribute("jCode", journalDetails.getJournalCode());
		String volNumber = "";
		String issueNumber = "";
		String label = "Access Statistic";
		List<Article> articleList = null;
		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? "0" : "") + month;
		int year = currentDate.getYear();
		// String tableName = "page_tracking" + "_" + currentMonth + "_" + year;
		Issue issueDetails = null;
		if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
			LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
			volNumber = request.getParameter("vol");
			issueNumber = request.getParameter("issue");
			issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()),
					volNumber, issueNumber);
			articleList = contentBrowseService.getPublicationArticlesforAcessStList(issueDetails.getIssueId(), month,
					year);
			label = "Access Statistics";
		} else {
			issueDetails = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
			if (issueDetails != null) {
				volNumber = issueDetails.getVolumeNumber();
				issueNumber = issueDetails.getNumber();
				articleList = contentBrowseService.getPublicationArticlesforAcessStList(issueDetails.getIssueId(),
						month, year);
				for (Article article : articleList) {
					article.setArticleAccessType("Paid");
				}

			}
		}

		if (issueDetails != null && CollectionUtils.isNotEmpty(articleList)) {
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP)
					.append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP);
			secureCommonPath.append(issueDetails.getVolumeNumber()).append(FILE_SEP).append(issueDetails.getNumber())
					.append(FILE_SEP);
			articleList.forEach(a -> {
				HighlightedFigure highlightedFigure = contentBrowseService.getHighlightedFigure(a.getArticleDoi());
				a.setImageAbsPath(
						highlightedFigure != null
								? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigure.getImage(),
										getUseAWSS3(), getCloudfrontURL())
								: "/assets/img/featured-icon.png");
				a.setPdfExist(false);
				boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
						secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(), ".pdf",
						getUseAWSS3(), getS3Detail());
				if (pdfExist) {
					a.setPdfExist(true);
				}
				if (CollectionUtils.isNotEmpty(articleContentBundleList)
						&& articleContentBundleList.contains(a.getArticleDoi())) {
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				}
			});
		}

		request.setAttribute("pageHeader", label);
		request.setAttribute("articleList", articleList);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}

		journalDetails.setVolume(volNumber);
		journalDetails.setNumber(issueNumber);
		request.setAttribute("issueDetails", issueDetails);
		request.setAttribute("journal", journalDetails);
		request.setAttribute("accessType", "TOC");
		request.setAttribute("identifier", getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias());

		// Retrieve common journal details
		fetchCommonDetails(request, journalDetails);

		if (issueDetails != null) {
			String tocUrl = "/jtoc/" + journalCode + "/" + issueDetails.getVolumeNumber() + "/"
					+ issueDetails.getNumber();
			setPreviousNextIssues(request, journalDetails.getJournalId(), tocUrl);
		}

		return SUCCESS;

	}

	/* Journal Video Details */
	@Action(value = "jaypeeJournalVideoDetails", interceptorRefs = { @InterceptorRef("fetchCommonData"),
			@InterceptorRef("videosAccessAnalyticsInterceptor") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/journalVideoDetails.ftl") })
	public String jaypeeJournalVideoDetails() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<String> subscribedJournalsList = new ArrayList<String>();
		getLogger().debug("In PublicationAction  - jaypeeJournalVideoDetails");
		String journalCode = request.getParameter("jCode");
		request.setAttribute("jCode", journalCode);
		Long videoId = Long.valueOf(request.getParameter("videoId"));
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Video video = contentBrowseService.getRelatedJournalVideoDetails(journalCode, videoId);
		request.setAttribute("video", video);
		request.setAttribute("jaypeeDigital", "Y");
		String authorNames = contentBrowseService.getVideoAuthors(videoId);
		request.setAttribute("authorNames", authorNames);
		request.setAttribute("journal", journalDetails);
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER)
				.append("/journals/").append(video.getIsbn()).append(FILE_SEP).append(video.getVolumeNumber())
				.append(FILE_SEP).append(video.getIssueNumber()).append(FILE_SEP).append("Video").append(FILE_SEP)
				.append(video.getFileName());
		if (VideoResourceUtil.checkVideoExist(secureVideoPath.toString(), getUseAWSS3(), getS3Detail())) {
			request.setAttribute("videoAvailable", Constants.VIDEO_AVAILABILITY);
		} else {
			request.setAttribute("videoAvailable", Constants.VIDEO_NOT_AVAILABILITY);
		}
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}

		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
		}

		if (StringUtils.isNotBlank(journalDetails.getLicenseLogo())) {
			getRequest().setAttribute("licenseLogo",
					ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(),
							ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL())
							+ journalDetails.getLicenseLogo());
		}

		return SUCCESS;
	}

	@Action(value = "jaypeeEditorialBoard", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/editorialBoard.ftl") })
	public String jaypeeEditorialBoard() {
		HttpServletRequest request = getRequest();
		String journalCode = request.getParameter("jCode");
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<String> subscribedJournalsList = new ArrayList<String>();

		request.setAttribute("jCode", journalCode);
		request.setAttribute("jaypeeDigital", "Y");
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		request.setAttribute("journal", journalDetails);
		/* getUserInstSubscritions(subscribedJournalsList); */
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
		}

		// Editorial Information
		Map<String, List<Editor>> editorialInfo = iBrowseService.getEditorsByCode(journalCode);
		request.setAttribute("editorialInfo", editorialInfo);

		List<String> editorRoleList = iBrowseService.getEditorRoleList(journalCode);
		request.setAttribute("editorRoleList", editorRoleList);

		fetchCommonDetails(request, journalDetails);

		return SUCCESS;
	}
//JAYPEE-1694
//	@Action(value = "browseSpecificJournal", interceptorRefs = { @InterceptorRef("fetchCommonData"),
//			@InterceptorRef("journalAccessAnalyticsInterceptor") }, results = {
//					@Result(name = "success", type = "freemarker", location = "ftl/journal/journalDetails.ftl") })
	@Action(value = "browseSpecificJournal", interceptorRefs = { @InterceptorRef("fetchCommonData"),@InterceptorRef("authInterceptor"),
			@InterceptorRef("journalAccessAnalyticsInterceptor") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/journalDetails.ftl") })
	public String browseJournalAction() {
		getLogger().debug("In PublicationAction  - browseJournal");

		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		
		// Prevent browser from caching authenticated journal pages (fixes green lock persisting after logout)
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		String url = request.getServerName();
		if (GoogleIndexingNonDoiAndJCodeValidation.urlValidateExcludeNonSunPharma(request, response, getLogger(),
				"browseJournalAction()", "PublicationAction.java", "browseJournalAction()") == null) {
			return null;
		}

		String jCode = request.getParameter("jCode");
		String flag = "jpdAbstractArticle";
		request.setAttribute("flag", flag);
		List<String> subscribedJournalsList = new ArrayList<String>();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.READER_ROLE.equals(role.getRoleCode())) {
						if (sto != null && sto.getUser().getCustomerType().equalsIgnoreCase("JAYPEE")) {
							subscribedJournalsList = journalService
									.getJournalSubscriptionList(sto.getUser().getUserId());
							break;
						}
					} else if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}
						break;
					}
				}
			}
		}

		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
			// get subscribed journals for user
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
			}
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
			// get subscribed journals for institute
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
			// subscribedJournalsList =
			// journalService.getInstitutionalJournalSubscriptionList(sto.getUser().getUserId());

		}
		request.setAttribute("jCode", jCode);
		if (sto.getUser() != null && (subscribedJournalsList.contains(jCode))) {
		} else {
			try {
				String customerType = sto.getUser().getCustomerType();
				if (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
					response.sendRedirect("/entPharmaHome");
				} else if (customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
					response.sendRedirect("/organsPharmaHome");
				} else if (customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
					response.sendRedirect("/orthoPharmaHome");
				} else if (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
					response.sendRedirect("/sunPharmaHome");
				}
			} catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : " + e.getMessage());
			}
		}
		// request.setAttribute("jaypeeDigital", "Y");
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		// Clone before mutating — journalDetails may be a Memcached object shared across all requests.
		// Mutating it directly (setJournalLogo, setDescription, setIsFavourite) corrupts the cache
		// and causes other users to see wrong logo/description/favourite state.
		if (journalDetails != null) {
			journalDetails = new Journal(journalDetails);
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, useAWSS3, cloudfrontURL));
			journalDetails.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(
					journalDetails.getDescription().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
		}
		Long journalId = null;
		if (journalDetails != null) {
			journalId = journalDetails.getJournalId();
			request.setAttribute("journalTitle", journalDetails.getJournalTitle());
		}
		/* SCHOLARSTOR-1362 */
		if (sto.getUser() != null) {
			List<Long> favouriteList = null;
			String journalContentType = Constants.INFO_TYPE_JOURNAL;
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Journal");
			if (journalContentType.equals(Constants.INFO_TYPE_JOURNAL)) {
				if (journalDetails != null && CollectionUtils.isNotEmpty(favouriteList)) {
					if (favouriteList.contains(journalDetails.getJournalId())) {
						journalDetails.setIsFavourite("Y");
					}
				}
			}
		}
		request.setAttribute("journal", journalDetails);

		List<LabelValue> volumeList = journalService.fetchVolumeList(journalId);
		List<Integer> volumeLabel = new ArrayList<Integer>();
		List<Issue> issueList = new ArrayList<Issue>();
		List<Video> videoList = null;

		if (CollectionUtils.isNotEmpty(volumeList)) {
			volumeLabel = volumeList.stream().map(i -> Integer.parseInt(i.getLabel())).collect(Collectors.toList());
			issueList = journalService.getIssueDetails(journalId, volumeLabel.get(0).toString());
			request.setAttribute("volumeList", volumeLabel);
		}
		request.setAttribute("issueList", issueList);

		if (CollectionUtils.isNotEmpty(volumeLabel) && CollectionUtils.isNotEmpty(issueList)) {
			Long getLatestIssue = issueList.get(0).getIssueId();
			List<Article> articleList = journalService.fetchArticleList(journalId, volumeLabel.get(0).toString(),
					issueList.get(0).getIssueId().toString());
			// Scholarstor-1482
			if (sto != null && sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
				request.setAttribute("isReferrel", sto.isReferrelVal());
				articleList.forEach(a -> {
					a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),
							900000, ' ', ' ', Constants.ELLIPSIS));
					a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				});
			} else {
				articleList.forEach(a -> {
					a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),
							900000, ' ', ' ', Constants.ELLIPSIS));
				});
			}

			request.setAttribute("articleList", articleList);
			request.setAttribute("latestIssue", getLatestIssue);

			videoList = contentBrowseService.getJournalVideosDetail(issueList.get(0).getIssueId(), getUseAWSS3(),
					getCloudfrontURL(), getS3Detail());
			if (sto != null && sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
				videoList.forEach(a -> {
					a.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				});
			}
			request.setAttribute("videoList", videoList);
		}
		if (jCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
				&& subscribedJournalsList.contains(jCode)) {
			request.setAttribute("subscribed", "true");
		} else if (sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("subscribed", "true");
		} else {
			request.setAttribute("subscribed", "false");
		}
		List<Editor> editorsList = journalService.getAllEditors(jCode);
		request.setAttribute("editorsList", editorsList);

		Map<String, List<Editor>> editorialInfo = iBrowseService.getEditorsByCode(jCode);
		request.setAttribute("editorialInfo", editorialInfo);
		List<String> editorRoleList = iBrowseService.getEditorRoleList(jCode);
		request.setAttribute("editorRoleList", editorRoleList);

		return SUCCESS;
	}

	@Action(value = "fetchIssueByJournalIdAndVolumeId", interceptorRefs = {
			@InterceptorRef("fetchCommonData") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/onchangeIssueVolume.ftl") })
	public String fetchIssueByJournalIdAndVolumeId() {
		getLogger().info(
				"Inside PublicationAction.fetchIssueByJournalIdAndVolumeId() to fetch article of perticular volume");
		HttpServletRequest request = getRequest();
		String volumeId = request.getParameter("volumeId");
		String journalId = request.getParameter("journalId");
		String jCode = request.getParameter("jCode");
		Long journalVolumeId = Long.parseLong(journalId);
		List<Issue> issueList = journalService.getIssueDetails(journalVolumeId, volumeId);
		request.setAttribute("browseIssueList", issueList);

		return SUCCESS;
	}

	@Action(value = "fetchArticleByJournalIdAndVolumeId", interceptorRefs = {
			@InterceptorRef("fetchCommonData") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/onchangeIssueVolume.ftl") })
	public String fetchArticleByJournalIdAndVolumeId() {
		getLogger().info(
				"Inside PublicationAction.fetchArticleByJournalIdAndVolumeId() to fetch article of perticular volume");

		HttpServletRequest request = getRequest();
		String volumeId = request.getParameter("volumeId");
		String journalId = request.getParameter("journalId");
		String jCode = request.getParameter("jCode");
		Long journalVolumeId = Long.parseLong(journalId);
		List<Issue> issueList = journalService.getIssueDetails(journalVolumeId, volumeId);
		Long IssueId = issueList.get(0).getIssueId();
		List<Article> articleList = journalService.fetchArticleList(journalVolumeId, volumeId, IssueId.toString());
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		// Scholarstor-1482
		if (sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			articleList.forEach(a -> {
				a.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),
						900000, ' ', ' ', Constants.ELLIPSIS));
			});
		} else {
			articleList.forEach(a -> {
				a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),
						900000, ' ', ' ', Constants.ELLIPSIS));
			});
		}
		request.setAttribute("articleList", articleList);
		request.setAttribute("jCode", jCode);
		List<String> subscribedJournalsList = new ArrayList<String>();
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
//					JAYP-327
					if (Constants.ROLE_INSR.equals(role.getRoleCode())
							|| Constants.ROLE_INSA.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}
//		JAYP-327
		if (sto != null && sto.getUser() != null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
			// get subscribed journals for user
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
			} else {
				Set<Role> roles = sto.getUser().getRoles();
				if (CollectionUtils.isNotEmpty(roles)) {
					for (Role role : roles) {
						if (!Constants.ROLE_INSR.equals(role.getRoleCode())) {
							subscribedJournalsList = journalService
									.getJournalSubscriptionList(sto.getUser().getUserId());
						}
					}
				}
			}
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
			// get subscribed journals for institute
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
		}

		if (jCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
				&& subscribedJournalsList.contains(jCode)) {
			request.setAttribute("subscribed", "true");
		} else if (sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("subscribed", "true");
		} else {
			request.setAttribute("subscribed", "false");
		}
		getLogger().info(
				"Inside PublicationAction.fetchArticleByJournalIdAndVolumeId() Successful loading data *********************** under Volume List. *************");
		return SUCCESS;
	}

	@Action(value = "fetchVideoByJournalIdAndVolumeId", interceptorRefs = {
			@InterceptorRef("fetchCommonData") }, results = {
					@Result(name = "success", type = "freemarker", location = "ftl/journal/onChangeVideoList.ftl") })
	public String fetchVideoByJournalIdAndVolumeId() {
		getLogger().info(
				"Inside PublicationAction.fetchVideoByJournalIdAndVolumeId() to fetch article of perticular volume");
		HttpServletRequest request = getRequest();
		String jCode = request.getParameter("jCode");
		String volumeId = request.getParameter("volumeId");
		String journalId = request.getParameter("journalId");
		Long journalVolumeId = Long.parseLong(journalId);
		List<Issue> issueList = journalService.getIssueDetails(journalVolumeId, volumeId);
		Long IssueId = issueList.get(0).getIssueId();

		List<Video> videoList = contentBrowseService.getJournalVideosDetail(IssueId, getUseAWSS3(), getCloudfrontURL(),
				getS3Detail());
		request.setAttribute("videoList", videoList);
		request.setAttribute("jCode", jCode);

		List<String> subscribedJournalsList = new ArrayList<String>();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}

		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
			// get subscribed journals for user
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
			} else {
				Set<Role> roles = sto.getUser().getRoles();
				if (CollectionUtils.isNotEmpty(roles)) {
					for (Role role : roles) {
						if (!Constants.ROLE_INSR.equals(role.getRoleCode())) {
							subscribedJournalsList = journalService
									.getJournalSubscriptionList(sto.getUser().getUserId());
						}
					}
				}
			}
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
			// get subscribed journals for institute
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
		}
		if (jCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
				&& subscribedJournalsList.contains(jCode)) {
			request.setAttribute("subscribed", "true");
		} else if (sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("subscribed", "true");
		} else {
			request.setAttribute("subscribed", "false");
		}
		getLogger().info(
				"Inside PublicationAction.fetchVideoByJournalIdAndVolumeId() Succesful result **************************");

		return SUCCESS;
	}

	@Action(value = "fetchArticleByIssueNumber", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/onchangeIssueVolume.ftl") })
	public String fetchArticleByIssueNumber() {
		getLogger().info("Inside PublicationAction.fetchArticleByIssueNumber() to fetch article of perticular volume");
		HttpServletRequest request = getRequest();
		String volumeId = request.getParameter("volumeId");
		String journalId = request.getParameter("journalId");
		String jCode = request.getParameter("jCode");
		String issueId = request.getParameter("IssueId").replace(",", "");
		Long journalVolumeId = Long.parseLong(journalId);

		List<Article> articleList = journalService.fetchArticleList(journalVolumeId, volumeId, issueId);
		articleList.forEach(a -> {
			a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""), 900000,
					' ', ' ', Constants.ELLIPSIS));
		});
		request.setAttribute("articleList", articleList);
		request.setAttribute("jCode", jCode);

		List<String> subscribedJournalsList = new ArrayList<String>();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())
							|| Constants.ROLE_INSA.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}
//		if (sto != null && sto.getUser() != null)
		if (sto != null && sto.getUser() != null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
			// get subscribed journals for user
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
			} else {
				Set<Role> roles = sto.getUser().getRoles();
				if (CollectionUtils.isNotEmpty(roles)) {
					for (Role role : roles) {
						if (!Constants.ROLE_INSR.equals(role.getRoleCode())) {
							subscribedJournalsList = journalService
									.getJournalSubscriptionList(sto.getUser().getUserId());
						}
					}
				}

			}
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
			// get subscribed journals for institute
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
		}
		if (jCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
				&& subscribedJournalsList.contains(jCode)) {
			request.setAttribute("subscribed", "true");
		} else if (sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("subscribed", "true");
		} else {
			request.setAttribute("subscribed", "false");
		}
		getLogger().info(
				"Inside PublicationAction.fetchArticleByIssueNumber() Successful result : **************************");

		return SUCCESS;
	}

	@Action(value = "fetchVideoByIssueNumber", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/onChangeVideoList.ftl") })
	public String fetchVideoByIssueNumber() {
		getLogger().info("Inside PublicationAction.fetchVideoByIssueNumber() to fetch volume of particular issue");
		HttpServletRequest request = getRequest();
		String volumeId = request.getParameter("volumeId");
		String journalId = request.getParameter("journalId");
		String jCode = request.getParameter("jCode");
		String issueId = request.getParameter("IssueId");
		Long getIssueId = null;
		if (StringUtils.isNotBlank(issueId)) {
			getIssueId = Long.parseLong(issueId.replace(",", ""));
		}
		Long journalVolumeId = Long.parseLong(journalId);

		List<Video> videoList = contentBrowseService.getJournalVideosDetail(getIssueId, getUseAWSS3(),
				getCloudfrontURL(), getS3Detail());
		request.setAttribute("videoList", videoList);
		request.setAttribute("jCode", jCode);

		List<String> subscribedJournalsList = new ArrayList<String>();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

		if (sto == null) {
			sto = new SessionTrackingObject();
		}

		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
			// get subscribed journals for user
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
			} else {
				Set<Role> roles = sto.getUser().getRoles();
				if (CollectionUtils.isNotEmpty(roles)) {
					for (Role role : roles) {
						if (!Constants.ROLE_INSR.equals(role.getRoleCode())) {
							subscribedJournalsList = journalService
									.getJournalSubscriptionList(sto.getUser().getUserId());
						}
					}
				}
			}
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
			// get subscribed journals for institute
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
			getLogger().info(
					"Inside PublicationAction.fetchVideoByIssueNumber() to subscribedJournalsList list if institute and sto is not null *********************");
		}
		if (jCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
				&& subscribedJournalsList.contains(jCode)) {
			request.setAttribute("subscribed", "true");
		} else if (sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("subscribed", "true");
		} else {
			request.setAttribute("subscribed", "false");
		}
		getLogger().info("Inside PublicationAction.fetchVideoByIssueNumber() Return Successful *********************");
		return SUCCESS;
	}
//JAYPEE-1694
//	@Action(value = "articleAbstract", interceptorRefs = { @InterceptorRef("fetchCommonData"),
//			@InterceptorRef("journalAccessAnalyticsInterceptor") }, results = {
//					@Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/lockedJournals.ftl") })
	@Action(value = "articleAbstract", interceptorRefs = { @InterceptorRef("fetchCommonData"),@InterceptorRef("authInterceptor"),
			@InterceptorRef("journalAccessAnalyticsInterceptor") }, results = {
					@Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/lockedJournals.ftl") })
	public String articleAbstract() {
		getLogger().debug("Inside articleAbstract action");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		
		// Prevent browser from caching authenticated journal pages (fixes green lock persisting after logout)
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		
		// SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		if (GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),
				"articleAbstract", "PublicationAction.java", "articleAbstract()") == null) {
			return null;
		}

		String url = request.getServerName();
		String category = null;
		int isbnAccessCount = 0;
		String jCode = request.getParameter("jCode");
		request.setAttribute("jCode", jCode);
		String articleId = request.getParameter("articleId");
		request.setAttribute("articleId", articleId);
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<String> subscribedJournalsList = new ArrayList<String>();
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		// if (url.contains("localhost")) {
		if (url.contains("ciplamed")) {
			request.setAttribute("ciplamed", "Y");
			if (sto != null) {
				if (sto.getUser() != null) {
					category = sto.getUser().getSpeciality();
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.CIPLA);
				}
			}
			request.setAttribute("ciplamedUserLogged", "LY");
		} else {
			request.setAttribute("ciplamed", "N");
			request.setAttribute("ciplamedUserLogged", "N");
		}
		/* getUserInstSubscritions(subscribedJournalsList); */
		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.READER_ROLE.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService.getJournalSubscriptionList(sto.getUser().getUserId());
						break;
					} else if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}
					}
				}
			}
		}
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				subscribedJournalsList = journalService.getJournalSubscriptionList(sto.getUser().getUserId());
			}
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
		}

		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		Long journalId = null;
		if (journalDetails != null) {
			if (journalDetails != null) {
				journalDetails.setJournalLogo(
						ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, useAWSS3, cloudfrontURL));
				// journalDetails.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalDetails.getDescription()),
				// 200, ' ', ' ', Constants.ELLIPSIS));
				journalDetails.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(
						journalDetails.getDescription(), 900000, ' ', ' ', Constants.ELLIPSIS));
			}
			journalId = journalDetails.getJournalId();
			request.setAttribute("journalTitle", journalDetails.getJournalTitle());
		}
		request.setAttribute("journal", journalDetails);

		Article articleDetail = journalService.getLockedArticleDetails(jCode,
				Long.parseLong(articleId.replace(",", "")));
		request.setAttribute("articles", articleDetail);

		request.setAttribute("articleContributors", articleDetail.getAuthors());
		request.setAttribute("articleContributorAffiliations", articleDetail.getAffiliations());
		/* SCHOLARSTOR-1372 */

		Long articleId1 = Long.parseLong(articleId);
		List<Contributor> artAuthorAff = journalService.getAuthorAffiliationsDetails(articleId1);
		request.setAttribute("articleContributorAffiliations", artAuthorAff);
		if (jCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
				&& subscribedJournalsList.contains(jCode)) {
			request.setAttribute("subscribed", "true");
		} else if (sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("subscribed", "true");
		} else {
			request.setAttribute("subscribed", "false");
		}
		return SUCCESS;
	}

	@Action(value = "lockedJournalVideo", interceptorRefs = { @InterceptorRef("fetchCommonData"),
			@InterceptorRef("videosAccessAnalyticsInterceptor") }, results = {
					@Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/lockedJournalVideos.ftl") })
	public String lockedJournalVideo() {
		getLogger().debug("Inside lockedJournalVideo action");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		
		// Prevent browser from caching authenticated journal pages (fixes green lock persisting after logout)
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		
		// SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		if (GoogleIndexingNonDoiAndJCodeValidation.lockedJournalVideoUrlCheck(request, response, getLogger()) == null) {
			return null;
		}

		String url = request.getServerName();
		String category = null;
		int isbnAccessCount = 0;
		String jCode = request.getParameter("jCode");
		request.setAttribute("jCode", jCode);
		String videoId = request.getParameter("videoId");
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<String> subscribedJournalsList = new ArrayList<String>();
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		// if (url.contains("localhost")) {
		if (url.contains("ciplamed")) {
			request.setAttribute("ciplamed", "Y");
			if (sto != null) {
				if (sto.getUser() != null) {
					category = sto.getUser().getSpeciality();
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.CIPLA);
				}
			}
			request.setAttribute("ciplamedUserLogged", "LY");
		} else {
			request.setAttribute("ciplamed", "N");
			request.setAttribute("ciplamedUserLogged", "N");
		}
		/* getUserInstSubscritions(subscribedJournalsList); */
		if (sto != null && sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
//					JAYP-327
//					if (Constants.READER_ROLE.equals(role.getRoleCode())) 
					if (Constants.ROLE_INSR.equals(role.getRoleCode())
							|| Constants.READER_ROLE.equals(role.getRoleCode())
							|| Constants.ROLE_INSA.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService.getJournalSubscriptionList(sto.getUser().getUserId());
						break;
					} else if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						subscribedJournalsList = journalService
								.getJournalUserSubscriptionList(sto.getUser().getUserId());
						if (subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
							request.setAttribute("instUser", "true");
						}

					}
				}
			}
		}
//JAYP-327
//		if (sto != null && sto.getUser() != null) 
		if (sto != null && sto.getUser() != null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());

		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			request.setAttribute("customerType", sto.getInstitutes().get(0).getInstituteId());
			request.setAttribute("institute", sto.getInstitutes());
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());

		}

		Video videoDetail = journalService.getLockedVideoDetails(jCode, Long.parseLong(videoId));
		request.setAttribute("video", videoDetail);

		if (StringUtils.isNotBlank(videoDetail.getAuthors())) {
			String[] authorArray = videoDetail.getAuthors().split(",");
			request.setAttribute("authorList", Arrays.asList(authorArray));
		}
		request.setAttribute("identifier", getHomePageUrl() + "/video/" + jCode + "/" + videoId);

		String authorNames = videoService.getVideoAuthors(Long.parseLong(videoId));
		request.setAttribute("authorNames", authorNames);

		/*
		 * List<Video> relatedVideos = videoService.getRelatedVideos(getPublisherCode(),
		 * jCode, videoId, 10, getUseAWSS3(), getCloudfrontURL());
		 * request.setAttribute("relatedVideos", relatedVideos);
		 */

		// JournalResourceBean rb = (JournalResourceBean)
		// request.getAttribute("journalResourceBean");
		// request.setAttribute("strategyType", rb.getStrategyType());
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		// secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(videoDetail.getIsbn()).append(FILE_SEP).append("video").append(FILE_SEP).append(videoDetail.getFileName());
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER)
				.append("/journals/").append(videoDetail.getIsbn()).append(FILE_SEP)
				.append(videoDetail.getVolumeNumber()).append(FILE_SEP).append(videoDetail.getIssueNumber())
				.append(FILE_SEP).append("Video").append(FILE_SEP).append(videoDetail.getFileName());
		if (VideoResourceUtil.checkVideoExist(secureVideoPath.toString(), getUseAWSS3(), getS3Detail())) {
			request.setAttribute("videoAvailable", Constants.VIDEO_AVAILABILITY);
		} else {
			request.setAttribute("videoAvailable", Constants.VIDEO_NOT_AVAILABILITY);
		}

		if (jCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
				&& subscribedJournalsList.contains(jCode)) {
			request.setAttribute("subscribed", "true");
		} else if (sto != null && sto.isReferrelVal() && sto.getUser() == null && sto.getInstitutes().isEmpty()) {
			request.setAttribute("subscribed", "true");
		} else {
			request.setAttribute("subscribed", "false");
		}

		return SUCCESS;
	}

	// Scholarstor-1446
	@Action(value = "articleBoard", results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/articleBoard.ftl") })
	public String articleBoard() {
		HttpServletRequest request = getRequest();
		String journalCode = request.getParameter("jCode");
		request.setAttribute("jCode", journalCode);
		String volNumber = request.getParameter("vol");
		String issueNumber = request.getParameter("issue");
		try {
			Issue issueDetails = null;
			List<AuthorDetails> authorDetails = null;
			LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
			issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()),
					volNumber, issueNumber);
			authorDetails = contentBrowseService.getAuthorDetailsById(issueDetails.getIssueId());
			authorDetails.forEach(a -> {
				a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),
						900000, ' ', ' ', Constants.ELLIPSIS));
			});
			Map<String, List<AuthorDetails>> authorList = authorDetails.stream()
					.collect(Collectors.groupingBy(AuthorDetails::getTitle));
			request.setAttribute("authorDetails", authorDetails);
			request.setAttribute("authorList", authorList);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return SUCCESS;
	}

	public String checkArticleAvailability() {
		String filePath = tempFilePathLocation + FILE_SEP;
		HttpServletRequest request = getRequest();
		String articleDoi = request.getParameter("articleDoi");
		String articlePdf = articleService.getArticlePdfPath(articleDoi);

		StringBuilder securePDFPath = new StringBuilder();
		String templatePath = getTemplatePath();
		try {
			securePDFPath.append(FILE_SEP).append(getPublisherCode()).append(FILE_SEP)
					.append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("journals").append(FILE_SEP)
					.append(articlePdf).append(".pdf");
			InputStream stream = ScholarStorBookResourceAccessUtil.getChapterPDFFileContent(templatePath,
					securePDFPath.toString(), getUseAWSS3(), getS3Detail());
			if (stream != null) {
				setAjaxResponse("found");
			} else {
				setAjaxResponse("not Found");
			}

		} catch (Exception e) {
			log.error("Error Message under article pdf check " + e.getMessage());
			setAjaxResponse("error");
		}

		return SUCCESS;

	}
//commented End

	@Action(value = "downloadSubscription", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = {
			@Result(name = SUCCESS, type = "redirect", location = "csvDownload") })
	public String downloadSubscription() {

		return SUCCESS;
	}

	public String csvDownload() throws FileNotFoundException, IOException {
		getLogger().debug("PublicationAction priceListXLS :::");
		HttpServletRequest request = getRequest();
		final int arraySize = 8192;
		StringBuilder securePriceListPath = new StringBuilder(FILE_SEP);
		securePriceListPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER)
				.append("/journals/").append("journalHome").append(FILE_SEP).append("PriceList").append(".xls");
		// File fileToDownload = new File("D:\\DetailsInfo.pdf");
		StringBuilder pathUrl = new StringBuilder();
		String templatePath = getTemplatePath();

		boolean existpdf = true;

		try {
			if (VideoResourceUtil.checkPriceListXclExist(securePriceListPath.toString(), getUseAWSS3(),
					getS3Detail())) {
				request.setAttribute("pdfAvailable", "Y");
				existpdf = true;
			} else {
				request.setAttribute("pdfAvailable", "N");
			}
			if (existpdf) {

				String stream = ScholarStorBookResourceAccessUtil.getSaticXCLFile((getPublisherCode()),
						securePriceListPath.toString(), getUseAWSS3(), getCloudfrontURL());
				File fileToDownload = new File(stream);
				inputStream = ScholarStorBookResourceAccessUtil.getChapterPDFFileContent(templatePath,
						securePriceListPath.toString(), getUseAWSS3(), getS3Detail());
				fileName = fileToDownload.getName();

				setContentType("application/xls");
				setFileName("SubscriptionPriceList" + ".xls");
			}
		} catch (Exception e) {
			getLogger().debug(e.getMessage());
		}
		return SUCCESS;

	}

	// Catalogue download
	public String downloadCataloguePDF() throws FileNotFoundException, IOException {
		getLogger().debug("PublicationAction CataloguePDF :::");
		HttpServletRequest request = getRequest();
		final int arraySize = 8192;
		StringBuilder secureCatalougePath = new StringBuilder(FILE_SEP);
		secureCatalougePath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER)
				.append("/journals/").append("journalHome").append(FILE_SEP).append("Catalogue").append(".pdf");
		// File fileToDownload = new File("D:\\DetailsInfo.pdf");
		StringBuilder pathUrl = new StringBuilder();
		String templatePath = getTemplatePath();
		// pathUrl.append(templatePath + FILE_SEP + "Catalogue" + ".pdf");
		// File file = new File(pathUrl.toString());
		boolean existpdf = true;
		// setContentType("application/pdf");
		try {
			if (VideoResourceUtil.checkPdfExist(secureCatalougePath.toString(), getUseAWSS3(), getS3Detail())) {
				request.setAttribute("pdfAvailable", "Y");
				existpdf = true;
			} else {
				request.setAttribute("pdfAvailable", "N");
			}
			if (existpdf) {

				String stream = ScholarStorBookResourceAccessUtil.getSaticPDFFile((getPublisherCode()),
						secureCatalougePath.toString(), getUseAWSS3(), getCloudfrontURL());
				File fileToDownload = new File(stream);
				inputStream = ScholarStorBookResourceAccessUtil.getChapterPDFFileContent(templatePath,
						secureCatalougePath.toString(), getUseAWSS3(), getS3Detail());
				fileName = fileToDownload.getName();

				setContentType("application/pdf");
				setFileName("Catalouge" + ".pdf");
			}
		} catch (Exception e) {
			getLogger().debug(e.getMessage());
		}
		return SUCCESS;

	}

	public String subscribeContentArticlePdf() {
		Issue issueDetails = null;
		String volNumber = "";
		String issueNumber = "";
		String label = "Access Statistic";
		List<Article> articleList = null;
		HttpServletRequest request = getRequest();
		String status = null;
		String journalCode = request.getParameter("jCode");
		if (StringUtils.isNotEmpty(request.getParameter("jId"))) {
			Long journalId = Long.parseLong(request.getParameter("jId"));
			String articleDoi = request.getParameter("doi");
			issueDetails = journalService.getSubscribeContentLatestVolumeIssue(journalId);
			if (issueDetails != null) {
				volNumber = issueDetails.getVolumeNumber();
				issueNumber = issueDetails.getNumber();
				articleList = contentBrowseService.getSubscribeContentArticlesforAcessStList(issueDetails.getDoi());
				for (Article article : articleList) {
					article.setArticleAccessType("Paid");
				}

			} else {
				articleList = contentBrowseService.getSubscribeContentArticlesforAcessStList(articleDoi);
			}
		}

		if (issueDetails != null && CollectionUtils.isNotEmpty(articleList)) {
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER)
					.append("/journals/").append(journalCode).append(FILE_SEP);
			secureCommonPath.append(issueDetails.getVolumeNumber()).append(FILE_SEP).append(issueDetails.getNumber())
					.append(FILE_SEP);
			articleList.forEach(a -> {
				a.setPdfExist(false);
				boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),
						secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(), ".pdf",
						getUseAWSS3(), getS3Detail());
				if (pdfExist) {
					a.setPdfExist(true);
				}
			});

		}
		if (articleList != null && articleList.size() > 0) {
			if (articleList.get(0).isPdfExist()) {
				setAjaxResponse("PdfExist");
			} else {
				setAjaxResponse("PdfNoExist");
			}
		} else {
			setAjaxResponse("PdfNoExist");
		}
		return SUCCESS;
	}

	public String getDownloadFile() {
		return downloadFile;
	}

	public void setDownloadFile(String downloadFile) {
		this.downloadFile = downloadFile;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public InputStream getInputStream() {
		return inputStream;
	}

	public void setInputStream(InputStream inputStream) {
		this.inputStream = inputStream;
	}

//SCHOLARSTOR-1114 start
	@Action(value = "pendingDetails", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = {
			@Result(name = "success", type = "freemarker", location = "ftl/journal/yetToBePublished.ftl") })
	public String pendingDetails() {
		// change for aop
		HttpServletRequest request = getRequest();
		String status = request.getParameter("flag");
		request.setAttribute("flagStatus", status);
		getAopDetails(request, status);

		return SUCCESS;
	}

	@Action(value = "pendingDetailsBrowse", results = {
			@Result(name = SUCCESS, location = "ftl/journal/yetToBePublishedBrowse.ftl") })
	public String pendingDetailsBrowse() {
		HttpServletRequest request = getRequest();
		// change for aop
		String status = request.getParameter("flag");
		request.setAttribute("flagStatus", status);
		getAopDetails(request, status);

		return SUCCESS;
	}

	private void getAopDetails(HttpServletRequest request, String status) {
		String jCode = request.getParameter("jCode");
		String flag = request.getParameter("flag");
		request.setAttribute("flag", flag);
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);
		List<ManuscriptDetail> manuDetailsList = null;
		List<ManuscriptHeadofPrint> manuDetailsforheadOfprintList = null;

		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;
		// int total = Integer.parseInt(totalNoOfAopArticle);
		// int itemPerPage = Integer.parseInt(totalNoOfAopArticle);
		String page = request.getParameter("pageNo");

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("pageNo"))
				? Integer.parseInt(request.getParameter("pageNo"))
				: Constants.LOOP_INT_1;
		if (pageNumber == 0) {
			pageNumber = Constants.LOOP_INT_1;
		}
		if (StringUtils.isNotEmpty(page)) {
			paginateValue = Integer.parseInt(page);
		}

		if (paginateValue > Constants.LOOP_INT_1) {
			startCount = (paginateValue - Constants.LOOP_INT_1) * itemPerPage;
		}
		request.setAttribute("itemPerPage", itemPerPage);

		manuDetailsforheadOfprintList = manuscriptService.getManuscriptDetailList(jCode, startCount,
				paginationListCount, status);
		Map<Integer, Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>>> issueMap = new HashMap<Integer, Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>>>();
		Map<Integer, Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>>> finalIssueMap = new LinkedHashMap<Integer, Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>>>();
		List<ManuscriptDetail> manuscriptList = new ArrayList<ManuscriptDetail>();

		if (CollectionUtils.isNotEmpty(manuDetailsforheadOfprintList)) {
			for (ManuscriptHeadofPrint aop : manuDetailsforheadOfprintList) {
				manuscriptList.addAll(aop.getManuscripts());
			}
		}
		issueMap = manuscriptList.stream()
				.collect(Collectors.groupingBy(ManuscriptDetail::getIssueYear,
						Collectors.groupingBy(ManuscriptDetail::getIssueMonth,
								Collectors.groupingBy(ManuscriptDetail::getIssueName,
										Collectors.groupingBy(ManuscriptDetail::getArticleType)))));

		Map<Integer, Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>>> issueMapNew = issueMap.entrySet()
				.stream()
				// .sorted(Collections.reverseOrder(Map.Entry.comparingByKey()))
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (oldValue, newValue) -> oldValue,
						LinkedHashMap::new));
		for (Map.Entry<Integer, Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>>> monthMap : issueMapNew
				.entrySet()) {
			Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>> ascSortedMonthMap = monthMap.getValue()
					.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
							(oldValue, newValue) -> oldValue, LinkedHashMap::new));
			// finalIssueMap.put(monthMap.getKey(), ascSortedMonthMap);
		}

		for (Map.Entry<Integer, Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>>> monthMap : issueMapNew
				.entrySet()) {
			Map<Integer, Map<String, Map<String, List<ManuscriptDetail>>>> sortedMonthMap = monthMap.getValue()
					.entrySet().stream()
					// .sorted(Collections.reverseOrder(Map.Entry.comparingByKey()))
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (oldValue, newValue) -> oldValue,
							LinkedHashMap::new));
			finalIssueMap.put(monthMap.getKey(), sortedMonthMap);

		}

		request.setAttribute("issuelist", finalIssueMap);
		int total = manuscriptService.getManuscriptDetailCount(jCode, startCount, paginationListCount, status);
		request.setAttribute("total", total);
		int yetToBeAssignedCount = manuscriptService.getyetToBeAssignedCount(jCode, startCount, paginationListCount,
				status);
		request.setAttribute("yetToBeAssignedCount", yetToBeAssignedCount);
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		int nextValue = pageNumber + Constants.LOOP_INT_1;
		int previousValue = pageNumber - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (total > itemPerPage) {
			if (pageNumber > 1) {
				paginationMap.put(Constants.PAGINATION_FIRST, "1");
				paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
			}
			int count = (int) Math.ceil((float) total / itemPerPage);
			int pageNo = Constants.LOOP_INT_0;
			if (pageNumber >= Constants.LOOP_INT_5) {
				pageNo = pageNumber - Constants.LOOP_INT_3;
			}
			int loopArticle = Constants.LOOP_INT_9 + pageNo;
			if ((loopArticle) > count) {
				loopArticle = count;
			}
			for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopArticle; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}

			if (pageNumber < count) {
				paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
				paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
			}
			request.setAttribute("sizeResult", paginationMap);
		}

		request.setAttribute("pageNumber", pageNumber);

		startCount = (pageNumber * itemPerPage - itemPerPage + 1);
		request.setAttribute("startCount", startCount);

		int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
		request.setAttribute("endCount", endCount);

		request.setAttribute("paginationCount", paginateValue);
		request.setAttribute("currentPage",
				StringUtils.isEmpty(request.getParameter("pageNo")) ? "1" : request.getParameter("pageNo"));

		request.setAttribute("totalSize", total);
		request.setAttribute("jCode", jCode);
		request.setAttribute("manuScriptDetails", manuDetailsList);
		request.setAttribute("manuScriptDetailsheadOfprintList", manuDetailsforheadOfprintList);
		fetchCommonDetails(request, journalDetails);
	}

	/* SCHOLARSTOR-1362 */
	public String addJournalToFavourite() {
		HttpServletRequest request = getRequest();

		try {
			FavouriteDTO favouriteDTO = new FavouriteDTO();

			SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
			if (sto != null && sto.getUser() != null) {
				User user = sto.getUser();
				favouriteDTO.setUserId(user.getUserId());
			}
			String favType = request.getParameter("favType");
			String favId = request.getParameter("favTypeId");
			Long favTypeId = Long.parseLong(favId);

			PublisherDTO publisher = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(),
					getCloudfrontURL());
			favouriteDTO.setPublisherId(Long.valueOf(publisher.getPublisherId()));
			favouriteDTO.setFavouriteType(favType);
			favouriteDTO.setFavouriteType(Constants.INFO_TYPE_JOURNAL);
			favouriteDTO.setFavouriteTypeId(favTypeId);

			int countVideo = favouriteService.favouriteAvailableCount(favouriteDTO);
			if (countVideo == 0) {
				favouriteService.addToFavourite(favouriteDTO);
			}
			// favouriteService.addToFavourite(favouriteDTO);
			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class PublicationAction : addJournalToFavourite " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}

}
