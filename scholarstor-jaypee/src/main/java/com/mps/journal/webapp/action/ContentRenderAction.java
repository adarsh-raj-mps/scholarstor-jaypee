package com.mps.journal.webapp.action;

import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.enums.SocialServiceColor;
import com.mps.common.model.Author;
import com.mps.common.model.AuthorNotes;
import com.mps.common.model.LabelValue;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SocialMediaAddThisSearchDTO;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.ICitationService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleVersionDTO;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.journal.service.JournalService;

/**
 * Action class to show article to user.
 *
 */
public class ContentRenderAction extends BaseAction {

	private static final long serialVersionUID = -4037514607101222025L;
	private static final Logger log = LogManager.getLogger(ContentRenderAction.class);

	@Autowired
	private ContentBrowseService contentBrowseService;

	@Resource
	private JournalService journalService;

	private final List<String> tempArticleList = new ArrayList<>();

	@Autowired
	private ICitationService iCitationService;

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Value("${addThis.pubid}")
	private String addThisId;

	@Value("${addThis.share.api.url}")
	private String addThisApiUrl;

	@Value("${addThis.username}")
	private String addThisUsername;

	@Value("${addThis.password}")
	private String addThisPassword;

	@Value("${openathens.idp}")
	private String defaultAthensIDP;

	private String jCode;
	private String jCodeAlias;
	private String doi;
	private Long articleId;
	private String articleUrl;
	private String articleAccessUrl;
	private String redirectURL;
	private String contentType;
	private String fileName;
	private InputStream inputStream;
	private String version;
	private String abstractText;
	private String imgPath;
	private Long issueId;

	public String getjCode() {
		return jCode;
	}

	public void setjCode(String jCode) {
		this.jCode = jCode;
	}

	public String getjCodeAlias() {
		return jCodeAlias;
	}

	public void setjCodeAlias(String jCodeAlias) {
		this.jCodeAlias = jCodeAlias;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public String getArticleUrl() {
		return articleUrl;
	}

	public void setArticleUrl(String articleUrl) {
		this.articleUrl = articleUrl;
	}

	public String getArticleAccessUrl() {
		return articleAccessUrl;
	}

	public void setArticleAccessUrl(String articleAccessUrl) {
		this.articleAccessUrl = articleAccessUrl;
	}

	public String getRedirectURL() {
		return redirectURL;
	}

	public void setRedirectURL(String redirectURL) {
		this.redirectURL = redirectURL;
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

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getAbstractText() {
		return abstractText;
	}

	public void setAbstractText(String abstractText) {
		this.abstractText = abstractText;
	}

	public String getImgPath() {
		return imgPath;
	}

	public void setImgPath(String imgPath) {
		this.imgPath = imgPath;
	}

	public Long getIssueId() {
		return issueId;
	}

	public void setIssueId(Long issueId) {
		this.issueId = issueId;
	}

	public String redirectArticle(HttpServletRequest request, Long articleId, ResourceBean resourceBean) {
		log.debug("Inside ContentRenderAction.renderArticle()");
		LabelValue jCodeArticleUrl = journalService.getJournalCodeArticleUrl(articleId);
		String strategyType = resourceBean.getStrategyType();
		setDoi(resourceBean.getArticleDoi());
		String result = SUCCESS;

		if (request.getParameter("redirect") != null && Constants.REDIRECT_ARTICLE_YES.equals(request.getParameter("redirect"))) {
			if (Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_OPEN.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_FREE.equals(strategyType)) {
				setRedirectURL("/journal/" + jCodeArticleUrl.getLabel() + "/" + jCodeArticleUrl.getValue() + "/full");
				result = Constants.ARTICLE_REDIRECT;
			} else {
				setRedirectURL("/journal/" + jCodeArticleUrl.getLabel() + "/" + jCodeArticleUrl.getValue() + "/abs");
				result = Constants.ARTICLE_REDIRECT;
			}

		}

		if (SUCCESS.equals(result)) {
			if (Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_OPEN.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_FREE.equals(strategyType)) {
				if (Constants.ARTICLE_PATH.equals(request.getParameter("path"))) {
					setRedirectURL("/doi/full/" + getDoi());
					result = Constants.ARTICLE_REDIRECT;
				} else if (StringUtils.isEmpty(request.getParameter("doi")) && !Constants.FULL_PATH.equals(request.getParameter("path"))) {
					setRedirectURL("/journal/" + jCodeArticleUrl.getLabel() + "/" + jCodeArticleUrl.getValue() + "/full");
					result = Constants.ARTICLE_REDIRECT;
				}
			} else {
				if (Constants.ARTICLE_FULLTEXT_PATH.equals(request.getParameter("path"))) {
					setRedirectURL("/doi/abs/" + getDoi());
					result = Constants.ARTICLE_REDIRECT;
				} else if (StringUtils.isEmpty(request.getParameter("doi")) && !Constants.ABS_PATH.equals(request.getParameter("path"))) {
					setRedirectURL("/journal/" + jCodeArticleUrl.getLabel() + "/" + jCodeArticleUrl.getValue() + "/abs");
					result = Constants.ARTICLE_REDIRECT;
				}
			}
		}
		log.info("article Redirect Url : " + getRedirectURL());
		return result;
	}

	public String renderArticle() {
		log.debug("Inside ContentRenderAction.renderArticle()");
		HttpServletRequest request = getRequest();
		ResourceBean resourceBean = (ResourceBean) request.getAttribute("resourceBean");
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);

		/*String artUrl = request.getParameter("articleUrl");
		setVersion(Constants.ARTICLE_VERSION_VOR);
		if (StringUtils.isEmpty(getDoi())) {
			if (artUrl.contains(Constants.ARTICLE_VERSION_AOP + "-")) {
				setArticleId(iBrowseService.getArticleId(artUrl, "url", Constants.ARTICLE_VERSION_AOP));
				setVersion(Constants.ARTICLE_VERSION_AOP);
				setDoi(iBrowseService.getArticleDoiById(getArticleId()));
			} else if (artUrl.contains("/" + Constants.ARTICLE_VERSION_PRINT)) {
				setArticleId(iBrowseService.getArticleId(artUrl, "url", Constants.ARTICLE_VERSION_PRINT));
				setVersion(Constants.ARTICLE_VERSION_PRINT);
				setDoi(iBrowseService.getArticleDoiById(getArticleId()));
			} else {
				setArticleId(iBrowseService.getArticleId(artUrl, "url", Constants.ARTICLE_VERSION_VOR));
				setDoi(iBrowseService.getArticleDoiById(getArticleId()));
			}
		} else {
			setArticleId(iBrowseService.getArticleId(getDoi(), "doi", Constants.ARTICLE_VERSION_VOR));
		} */

		setArticleId(resourceBean.getArticleId());
		setVersion(resourceBean.getVersion());
		setDoi(resourceBean.getArticleDoi());
		request.setAttribute("version", getVersion());

		String result = redirectArticle(request, getArticleId(), resourceBean);
		if (Constants.ARTICLE_REDIRECT.equals(result)) {
			return Constants.ARTICLE_REDIRECT;
		}

		String journalCode = StringUtils.isEmpty(request.getParameter("jCode")) ? journalService.getJournalCodeByArtDOI(getDoi()) : request.getParameter("jCode");
		request.setAttribute("jCode", journalCode);

		fetchCommonDetails(request, journalCode, Constants.INFO_TYPE_ARTICLE, sto, resourceBean);

		request.setAttribute("resourceBean", resourceBean);
		request.setAttribute("stagingEnvironment", getEnvironmentTypeStaging());
		getRequest().getSession().setAttribute("openAthensIDP", defaultAthensIDP);
		log.debug("End ContentRenderAction:renderArticle");

		return SUCCESS;
	}

	private void fetchCommonDetails(HttpServletRequest request, String jCode, String page, SessionTrackingObject sto, ResourceBean resourceBean) {
		/*setDoi(sto.getResourceBean().getArticleDoi());
		setVersion(sto.getResourceBean().getVersion());
		setArticleId(Long.valueOf(sto.getResourceBean().getArticleId()));
		request.setAttribute("version", getVersion());*/

		// Table Of Content Journal
		request.setAttribute("tocJCode", jCode);

		String parentJCode = journalService.getParentJournalCode(jCode);

		Journal journalDetails = journalService.getJournalDetailByCode(parentJCode);
		setjCodeAlias(journalDetails.getJournalCodeAlias());
		Long journalId = journalDetails.getJournalId();
		if (StringUtils.isNotBlank(journalDetails.getJournalLogo())) {
			String imgUrl = ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL());
			journalDetails.setJournalLogo(imgUrl);
		}

		// Previous Issue
		Issue latestIssue = getLatestIssueDetails(parentJCode);
		Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(getArticleId());
		if (articleVolumeIssue != null) {
			String issueCoverPageName = journalService.getIssueCoverPage(articleVolumeIssue.getIssueId());
			journalDetails.setVolume(articleVolumeIssue.getVolumeNumber());
			journalDetails.setNumber(articleVolumeIssue.getNumber());
			journalDetails.setIssueId(articleVolumeIssue.getIssueId());

			if (StringUtils.isNotBlank(issueCoverPageName)) {
				journalDetails.setIssueCoverPage(issueCoverPageName);
				String issueCoverPageImage = ScholarStorResourceAccessUtil.getIssueCoverImageUrl(journalDetails, jCode, getUseAWSS3(), getCloudfrontURL());
				request.setAttribute("issueCoverPageImage", issueCoverPageImage);
			} else {
				request.setAttribute("issueCoverPageImage", journalDetails.getJournalLogo());
			}

			request.setAttribute("issuePublishDate", LocalDateUtil.formatDate(articleVolumeIssue.getPublishDate(), DateTimeFormatter.ofPattern("dd MMMM yyyy")));

			if (articleVolumeIssue.getPublishDate() != null) {
				request.setAttribute("citationPubDate", articleVolumeIssue.getPublishDate().toString().replace("-", "/"));
			}
			request.setAttribute("articleList", contentBrowseService.getPublicationArticlesList(articleVolumeIssue.getIssueId()));
			request.setAttribute("currentIssue", articleVolumeIssue);

		} else {
			if (latestIssue != null) {
				String issueCoverPageName = journalService.getIssueCoverPage(latestIssue.getIssueId());
				journalDetails.setVolume(latestIssue.getVolumeNumber());
				journalDetails.setNumber(latestIssue.getNumber());
				journalDetails.setIssueId(latestIssue.getIssueId());

				if (StringUtils.isNotBlank(issueCoverPageName)) {
					journalDetails.setIssueCoverPage(issueCoverPageName);
					String issueCoverPageImage = ScholarStorResourceAccessUtil.getIssueCoverImageUrl(journalDetails, jCode, getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("issueCoverPageImage", issueCoverPageImage);
				} else {
					request.setAttribute("issueCoverPageImage", journalDetails.getJournalLogo());
				}

				String issueCoverPageImage = ScholarStorResourceAccessUtil.getIssueCoverImageUrl(journalDetails, journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
				request.setAttribute("issueCoverPageImage", issueCoverPageImage);

				if (StringUtils.isNotEmpty(latestIssue.getDigitalUrl())) {
					request.setAttribute("digitalUrl", latestIssue.getDigitalUrl());
				}
				request.setAttribute("issuePublishDate", LocalDateUtil.formatDate(latestIssue.getPublishDate(), DateTimeFormatter.ofPattern("dd MMMM yyyy")));
				if (latestIssue.getPublishDate() != null) {
					request.setAttribute("citationPubDate", latestIssue.getPublishDate().toString().replace("-", "/"));
				}
				request.setAttribute("articleList", contentBrowseService.getPublicationArticlesList(latestIssue.getIssueId()));
				request.setAttribute("currentIssue", latestIssue);
			}
		}

		if (Constants.INFO_TYPE_ARTICLE.equals(page)) {

			String strategyType = resourceBean.getStrategyType();

			List<String> articleContentBundleList = sto.getContentBundleList();

			// Article Details
			contentRender(request, getArticleId(), articleContentBundleList);

			String artUrl = contentBrowseService.getArticleSuccessUrl(getArticleId());
			if (artUrl.contains("/full/") && !Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equals(strategyType)) {
				artUrl = artUrl.replace("full", "abs");
			}
			request.setAttribute("identifier", getHomePageUrl() + artUrl);

			// Article Reference Data
			//List<ArticleRefData> articleRefDataList = contentBrowseService.getArticleReferenceDataByArticleId(getArticleId());

			if (Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_OPEN.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_FREE.equals(strategyType)) {

				sto.setFullTextDownloadCounter(sto.getFullTextDownloadCounter() + 1);
				String templatePath = getTemplatePath();

				// Supplementary File Information
				StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
				String contentDoiFile = resourceBean.getFileNamePrefix();

				if (articleVolumeIssue != null) {
					secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(jCode).append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber()).append(
							FILE_SEP).append(resourceBean.getFolderName()).append(FILE_SEP);
					boolean pdfExist = false;
					pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(templatePath, secureCommonPath.toString(), "", contentDoiFile, ".pdf", getUseAWSS3(), getS3Detail());
					if (pdfExist) {
						request.setAttribute("pdfExist", "Y");
					}

				} else {
					secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(jCode).append(FILE_SEP).append("aop").append(FILE_SEP).append(resourceBean.getFolderName()).append(FILE_SEP);
					boolean pdfExist = false;
					pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(templatePath, secureCommonPath.toString(), "", contentDoiFile, ".pdf", getUseAWSS3(), getS3Detail());
					if (pdfExist) {
						request.setAttribute("pdfExist", "Y");
					}
				}

				List<SupplementaryFileInformation> articleSuppFileInfo = contentBrowseService.getArticleSuppFileInformation(getArticleId());
				request.setAttribute("SUPPPATH", articleSuppFileInfo);

				// Full Text Path
				/*String secureFolderPath = secureCommonPath.toString();
				String articleFullTextData = contentBrowseService.getFullTextData(templatePath, secureFolderPath, contentDoiFile, getUseAWSS3(), getS3Detail(), getArticleId());
				if (StringUtils.isNotBlank(articleFullTextData)) {
					request.setAttribute("FULLTEXTPATH", articleFullTextData);
				}*/
				//highlighFiguresDetails(request, templatePath); - currently not in use

				/*if (articleRefDataList != null && !articleRefDataList.isEmpty() && sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && StringUtils.isNotBlank(sto.getInstitutes().get(0).getOpenUrl())) {
					Institute ins = sto.getInstitutes().get(0);
					String openurl = ins.getOpenUrl();
					String openUrlLogo = ins.getOpenUrlLogo();
				
					boolean endsWithMark = openurl.endsWith("?");
				
					StringBuilder sb;
					for (ArticleRefData articleRefData : articleRefDataList) {
						if (Constants.INFO_TYPE_JOURNAL.equalsIgnoreCase(articleRefData.getRefType())) {
							sb = new StringBuilder();
				
							if (!endsWithMark) {
								sb.append("?");
							}
				
							sb.append("url_ver=Z39.88-2004&rft.genre=article&rft_val_fmt=info:ofi/fmt:kev:mtx:journal&sid=rcnp&");
				
							if (StringUtils.isNotBlank(articleRefData.getMainTitle())) {
								sb.append("rft.jtitle=" + articleRefData.getMainTitle().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getTitleYear())) {
								sb.append("rft.date=" + articleRefData.getTitleYear().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getVolume())) {
								sb.append("rft.volume=" + articleRefData.getVolume().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getIssue())) {
								sb.append("rft.issue=" + articleRefData.getIssue().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getFirstPage())) {
								sb.append("rft.spage=" + articleRefData.getFirstPage().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getLastPage())) {
								sb.append("rft.epage=" + articleRefData.getLastPage().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getTitle())) {
								sb.append("rft.atitle=" + articleRefData.getTitle().trim() + "&");
							}
				
							if (StringUtils.isNotBlank(articleRefData.getAuthors())) {
								String[] author = articleRefData.getAuthors().split(",");
								String[] authorLastName = author[0].split(" ");
								sb.append("rft.aufirst=" + authorLastName[1].trim() + "&");
								sb.append("rft.aulast=" + authorLastName[0].trim() + "&");
							}
							articleRefData.setOpenurl("<a target=\"_blank\" href=\"" + openurl + sb.substring(0, sb.length() - 1) + "\"><img height=\"30\" src=\"" + openUrlLogo + "\"></a>");
						} else if (Constants.INFO_TYPE_BOOK.equals(articleRefData.getRefType())) {
							sb = new StringBuilder();
				
							if (!endsWithMark) {
								sb.append("?");
							}
							sb.append("url_ver=Z39.88-2004&rft.genre=book&rft_val_fmt=info:ofi/fmt:kev:mtx:book&sid=rcnp&");
							if (StringUtils.isNotBlank(articleRefData.getMainTitle())) {
								sb.append("rft.btitle=" + articleRefData.getMainTitle().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getTitle())) {
								sb.append("rft.title=" + articleRefData.getTitle().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getPublisherName())) {
								sb.append("rft.aucorp=" + articleRefData.getPublisherName().trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getAuthors())) {
								String[] author = articleRefData.getAuthors().split(",");
								String[] authorLastName = author[0].split(" ");
								sb.append("rft.aufirst=" + authorLastName[1].trim() + "&");
								sb.append("rft.aulast=" + authorLastName[0].trim() + "&");
							}
							if (StringUtils.isNotBlank(articleRefData.getTitleYear())) {
								sb.append("rft.date=" + articleRefData.getTitleYear().trim() + "&");
							}
							articleRefData.setOpenurl("<a target=\"_blank\" href=\"" + openurl + sb.substring(0, sb.length() - 1) + "\"><img height=\"30\" src=\"" + openUrlLogo + "\"></a>");
						}
					}
				}*/

				// Article Version List
				/*List<ArticleVersionDTO> articleVersionList = contentBrowseService.getArticleVersionList(getDoi(), getVersion());
				request.setAttribute("articleVersionList", articleVersionList);*/

				// Article Details
				fetchArticleCitationInfo(request);
			}
			//request.setAttribute("articleRefData", articleRefDataList);

			/*Advertisement advertisementData = journalService.getAdvertisement(journalId);
			request.setAttribute("advertisementData", advertisementData);*/

			// setPreviousNextArticleIds(request, getArticleAccessUrl(), journalDetails);
		} else if (Constants.INFO_TYPE_METRICS.equals(page)) {

			List<SupplementaryFileInformation> articleSuppFileInfo = contentBrowseService.getArticleSuppFileInformation(getArticleId());
			request.setAttribute("SUPPPATH", articleSuppFileInfo);
		}

		/*List<Article> relatedArticles = contentBrowseService.getRelatedArticles(getArticleId());
		request.setAttribute("relatedArticles", relatedArticles);*/

		// Journal Menu
		/*List<MenuDetail> menuList = iBrowseService.getMenuList(journalId);
		Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
		Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
		request.setAttribute("parentMenuMap", parentMenuMap);
		request.setAttribute("menuListMap", menuListMap);*/

		Map<String, String> journalSettingMap = journalService.getJournalSettings(journalId);
		request.setAttribute("journalSettingMap", journalSettingMap);

		/*request.setAttribute("subjectColorMap", ScholarStorUtilities.getSubjectColorMap());*/
		request.setAttribute("addThisId", addThisId);
		request.setAttribute("articleId", getArticleId());
		request.setAttribute("journal", journalDetails);

		String appUrl = getHomePageUrl().split("//")[1];
		request.setAttribute("appUrl", appUrl);

	}

	public void contentRender(HttpServletRequest request, Long articleId, List<String> contentBundleList) {
		log.debug("Inside ContentRenderAction:contentRender : articleId : " + articleId);

		Article articleDetails = contentBrowseService.getArticleDetails(articleId);
		setIssueId(articleDetails.getIssueId());
		setArticleUrl(articleDetails.getArticleUrl());
		setArticleAccessUrl(articleDetails.getArticleAccessUrl());
		String publishingDate = LocalDateUtil.formatDateString(articleDetails.getPubDate(), DateTimeFormatter.ofPattern("dd MMMM yyyy"), DateTimeFormatter.ofPattern("yyyy-MM-dd"));

		if (StringUtils.isNotEmpty(publishingDate) && !Constants.DATE_0000_00_00.equals(publishingDate)) {
			request.setAttribute("citationOnlDate", publishingDate.replace("-", "/"));
		}

		String articlePublishDate = null;

		if (StringUtils.isNotEmpty(articleDetails.getOnlinePubDate())) {
			articlePublishDate = articleDetails.getOnlinePubDate();
			if (StringUtils.isBlank(articlePublishDate) || Constants.DATE_0000_00_00.equals(articlePublishDate)) {
				articlePublishDate = articleDetails.getPubDate();
				if (Constants.ENVIRONMENT_TYPE_STAGING_YES.equals(getEnvironmentTypeStaging()) && (StringUtils.isBlank(articlePublishDate) || Constants.DATE_0000_00_00.equals(articlePublishDate))) {
					articlePublishDate = articleDetails.getAopDate();
				}
			}
		}

		articleDetails.setPubDate(LocalDateUtil.formatPartialDate(articleDetails.getPubDate()));
		articleDetails.setOnlinePubDate(LocalDateUtil.formatPartialDate(articleDetails.getOnlinePubDate()));
		articleDetails.setReceivedDate(LocalDateUtil.formatPartialDate(articleDetails.getReceivedDate()));
		articleDetails.setAcceptedDate(LocalDateUtil.formatPartialDate(articleDetails.getAcceptedDate()));

		// Correction For Article
		if (!StringUtils.isBlank(articleDetails.getRelatedDoi())) {
			Article correctionArticle = contentBrowseService.getCorrectionArticle(getDoi());
			request.setAttribute("correctionArticle", correctionArticle);
		}

		if (CollectionUtils.isNotEmpty(contentBundleList) && contentBundleList.contains(getDoi())) {
			articleDetails.setArticleAccessType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
		}

		// ABS FULL & PDF PATHS
		request.setAttribute("citationAbsPath", getHomePageUrl() + articleDetails.getArticleAccessUrl() + "/abs");
		request.setAttribute("citationFullPath", getHomePageUrl() + articleDetails.getArticleAccessUrl() + "/full");
		request.setAttribute("citationPDFPath", getHomePageUrl() + "/" + articleDetails.getArticleAccessUrl() + "/pdf");

		String articleAbstract[] = ScholarStorUtilities.html2text(articleDetails.getAbstractData()).split(" ");
		if (articleAbstract.length >= 50) {
			articleAbstract = ArrayUtils.subarray(articleAbstract, 0, 50);
			request.setAttribute("abstractText", StringUtils.join(articleAbstract, ' '));
		} else {
			request.setAttribute("abstractText", ScholarStorUtilities.html2text(articleDetails.getAbstractData()));
		}

		// Author Notes Data
		List<AuthorNotes> authorNotesData = contentBrowseService.getAuthorNotesData(articleId);
		request.setAttribute("authorNotesData", authorNotesData);

		int articleCustomDataCount = contentBrowseService.getArticleCustomData(articleId);
		if (articleCustomDataCount != 0) {
			request.setAttribute("peerReviewedArticle", "Y");
		}

		List<Author> authorList = contentBrowseService.getArticleAuthor(articleId);
		request.setAttribute("authors", authorList);
		request.setAttribute("articleDetails", articleDetails);
		request.setAttribute("publishingDate", publishingDate);
		request.setAttribute("articleURL", getHomePageUrl() + articleDetails.getArticleAccessUrl());

	}

	public String renderArticlePdf() {
		HttpServletRequest request = getRequest();

		String journalCode = StringUtils.isEmpty(request.getParameter("jCode")) ? journalService.getJournalCodeByArtDOI(getDoi()) : request.getParameter("jCode");
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);

		ResourceBean rb = (ResourceBean) request.getAttribute("resourceBean");

		boolean aop = StringUtils.isNotEmpty(request.getParameter("aop")) ? Boolean.valueOf(request.getParameter("aop")) : false;
		if (aop) {
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP).append("aop").append(FILE_SEP).append(rb.getFolderName()).append(FILE_SEP);
		} else {
			setArticleId(rb.getArticleId());
			Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(getArticleId());
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber()).append(FILE_SEP).append(
					rb.getFolderName()).append(FILE_SEP);
		}

		String templatePath = getTemplatePath();
		String contentDoiFile = rb.getFileNamePrefix();
		setInputStream(ScholarStorResourceAccessUtil.getArticlePDFFileContent(templatePath, secureCommonPath.toString(), "", contentDoiFile, ".pdf", getUseAWSS3(), getS3Detail()));

		if (getInputStream() == null) {
			Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
			request.setAttribute("journal", journalDetails);
		}

		setContentType("application/pdf");
		setFileName(contentDoiFile + ".pdf");
		return SUCCESS;
	}
// New Article Pdf Files 
	public String renderJArticlePdf() {
		HttpServletRequest request = getRequest();

		String journalCode = StringUtils.isEmpty(request.getParameter("jCode")) ? journalService.getJournalCodeByArtDOI(getDoi()) : request.getParameter("jCode");
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);

		ResourceBean rb = (ResourceBean) request.getAttribute("resourceBean");

		boolean aop = StringUtils.isNotEmpty(request.getParameter("aop")) ? Boolean.valueOf(request.getParameter("aop")) : false;
		if (aop) {
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP).append("aop").append(FILE_SEP).append(rb.getFolderName()).append(FILE_SEP);
		} else {
			setArticleId(rb.getArticleId());
			Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(getArticleId());
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber()).append(FILE_SEP).append(
					rb.getFolderName()).append(FILE_SEP);
		}

		String templatePath = getTemplatePath();
		String contentDoiFile = rb.getFileNamePrefix();
		setInputStream(ScholarStorResourceAccessUtil.getArticlePDFFileContent(templatePath, secureCommonPath.toString(), "", contentDoiFile, ".pdf", getUseAWSS3(), getS3Detail()));

		if (getInputStream() == null) {
			Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
			request.setAttribute("journal", journalDetails);
		}

		setContentType("application/pdf");
		setFileName(contentDoiFile + ".pdf");
		return SUCCESS;
	}
	public String renderArticleSVGFile() {
		HttpServletRequest request = getRequest();

		String imageUrl = request.getParameter("imagePath");

		StringBuilder secureCommonPath = new StringBuilder(imageUrl.replace(getCloudfrontURL() + FILE_SEP, "").replace("static", "protected").replace("jpg", "svg"));
		setInputStream(ScholarStorResourceAccessUtil.getArticleSVGFile(getTemplatePath(), secureCommonPath.toString(), getUseAWSS3(), getS3Detail()));

		if (getInputStream() != null) {
			setImgPath(ScholarStorUtilities.readImageDataByInputStream(getInputStream()));
		}

		return SUCCESS;
	}

	public String renderSupplementaryFile() {
		HttpServletRequest request = getRequest();
		ResourceBean rb = (ResourceBean) request.getAttribute("resourceBean");
		setArticleId(rb.getArticleId());
		setVersion(rb.getVersion());
		setDoi(rb.getArticleDoi());

		String templatePath = getTemplatePath();
		String contentDoiFile = getDoi().split("/")[1];
		String suppFileName = request.getParameter("fileName");

		String journalCode = StringUtils.isEmpty(request.getParameter("jCode")) ? journalService.getJournalCodeByArtDOI(getDoi()) : request.getParameter("jCode");
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);

		Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(getArticleId());
		if (articleVolumeIssue != null) {
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber()).append(FILE_SEP);
		} else {
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP).append("aop").append(FILE_SEP);
		}
		setInputStream(ScholarStorResourceAccessUtil.getArticleSuppFileContent(templatePath, secureCommonPath.toString(), contentDoiFile, suppFileName, getUseAWSS3(), getS3Detail()));

		if (getInputStream() == null) {
			Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
			request.setAttribute("journal", journalDetails);
		}

		setContentType("application/pdf");
		setFileName(suppFileName);
		return SUCCESS;
	}

	private void fetchArticleCitationInfo(HttpServletRequest request) {
		// to achieve citation style
		String[] styleType = { "APA", "CHICAGO", "MLA" };
		Map<String, String> styleMap = new TreeMap<>();
		for (int i = 0; i < 3; i++) {
			styleMap.put(styleType[i], iCitationService.generateArticleCitation(getArticleId(), styleType[i]));
		}
		request.setAttribute("styleMap", styleMap);
	}

	@SuppressWarnings({ "unchecked", "unused" })
	private void setPreviousNextArticleIds(HttpServletRequest request, String articleUrl, Journal journalDetails) {
		HttpSession session = request.getSession();

		String artUrl = articleUrl;
		List<String> articleList = getArticleList((List<String>) session.getAttribute("articleSearchDTOList"));
		session.setAttribute("articleSearchDTOList", articleList);

		if (!CollectionUtils.isEmpty(articleList)) {
			for (String articleDoi : articleList) {
				tempArticleList.add(articleDoi);
			}

			String firstId = tempArticleList.get(0);
			if (StringUtils.isNotBlank(firstId)) {
				request.setAttribute(Constants.FIRST_ID, firstId);
			}

			String lastId = tempArticleList.get(tempArticleList.size() - 1);
			if (StringUtils.isNotBlank(lastId)) {
				request.setAttribute(Constants.LAST_ID, lastId);
			}
		} else {
			request.setAttribute(Constants.FIRST_ID, null);
			request.setAttribute(Constants.LAST_ID, null);
		}

		previousList(artUrl);
		nextArticle(artUrl);
	}

	private List<String> getArticleList(List<String> articlesList) {
		List<String> nextPrevArticleList = null;
		if (CollectionUtils.isEmpty(articlesList) || (!CollectionUtils.isEmpty(articlesList) && !articlesList.contains(getArticleAccessUrl()))) {
			Map<String, List<Article>> articleTypeMap = contentBrowseService.getPublicationArticlesMap(getIssueId());
			ArrayList<String> keys = new ArrayList<>(articleTypeMap.keySet());
			List<String> nextPreviousArticle = new LinkedList<>();
			List<Article> articlList = null;
			for (int i = 0; i <= keys.size() - 1; i++) {
				articlList = articleTypeMap.get(keys.get(i));
				for (Article articles : articlList) {
					nextPreviousArticle.add(articles.getArticleAccessUrl());
				}
			}
			nextPrevArticleList = nextPreviousArticle;
		} else {
			nextPrevArticleList = articlesList;
		}
		return nextPrevArticleList;
	}

	private void previousList(String artUrl) {
		String strPrevId = getPreviousArticleId(artUrl);
		if (StringUtils.isNotBlank(strPrevId)) {
			getRequest().setAttribute("prevId", strPrevId);
		} else {
			getRequest().setAttribute(Constants.FIRST_ID, null);
		}
	}

	private void nextArticle(String artUrl) {
		String strNextId = getNextArticleId(artUrl);
		if (StringUtils.isNotBlank(strNextId)) {
			getRequest().setAttribute("nextId", strNextId);
		} else {
			getRequest().setAttribute(Constants.LAST_ID, null);
		}
	}

	private String getPreviousArticleId(String articleId) {
		String prev = "";
		for (String article : tempArticleList) {
			if (article.equals(articleId)) {
				return prev;
			}
			prev = article;
		}
		return "";
	}

	private String getNextArticleId(String articleId) {
		String next = "";
		boolean blnFlag = false;
		for (String article : tempArticleList) {
			next = article;
			if (blnFlag) {
				return next;
			}
			if (article.equals(articleId)) {
				blnFlag = true;
			}
		}
		return "";
	}

	// Function Not In Use
	/*private void highlighFiguresDetails(HttpServletRequest request, String templatePath) {
		List<HighlightedFigure> highlightedFigureList = iBrowseService.getHighlightedFigures(getDoi());
		String contentDoiFile = getDoi().split("/")[1];
		StringBuilder highFigCommonPath = new StringBuilder();
		highFigCommonPath.append(staticFolderPath).append(FILE_SEP).append(contentDoiFile).append(FILE_SEP).append("images");
		String imagePath = "";
		String pptPath = "";
		File pptFilePath = null;
		String captionTitle = "";
		String caption = "";
		for (HighlightedFigure highlightedFigure : highlightedFigureList) {
	
			imagePath = ScholarStorResourceAccessUtil.getHighlightedFileUrlSuffix(templatePath, highFigCommonPath.toString(), highlightedFigure.getImage(), getUseAWSS3(), getCloudfrontURL());
			highlightedFigure.setPath(FILE_SEP + imagePath);
	
			pptPath = highFigCommonPath.toString() + highlightedFigure.getImage().replace(".jpg", ".pptx");
			pptFilePath = new File(templatePath + pptPath);
			if (pptFilePath.exists()) {
				highlightedFigure.setPptPath(FILE_SEP + pptPath);
			}
			caption = highlightedFigure.getCaption();
			if (caption != null) {
				captionTitle = ScholarStorUtilities.html2text(caption);
				highlightedFigure.setCaptionTitle(captionTitle);
			}
		}
		request.setAttribute("highlightedFigures", highlightedFigureList);
	}*/

	private Issue getLatestIssueDetails(String jCode) {
		String journalCode = journalService.getParentJournalCode(jCode);
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Issue issueVolumeList = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
		if (issueVolumeList != null) {
			getRequest().setAttribute("prevVolumeNo", issueVolumeList.getVolumeNumber());
		}
		getRequest().setAttribute("jCode", journalDetails.getJournalCode());
		return issueVolumeList;
	}

	@Action(value = "showMetrics", interceptorRefs = { @InterceptorRef("defaultStack"), @InterceptorRef("accessCheck"), @InterceptorRef("pdfAccessCheckInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/journal/articleMetrics.ftl") })
	public String showMetrics() {
		HttpServletRequest request = getRequest();

		ResourceBean resourceBean = (ResourceBean) request.getAttribute("resourceBean");
		setArticleId(resourceBean.getArticleId());

		List<ArticleVersionDTO> articleVersionList = contentBrowseService.getArticleVersionList(getDoi(), getVersion());
		request.setAttribute("articleVersionList", articleVersionList);

		String journalCode = journalService.getJournalCodeByArtDOI(getDoi());
		journalCode = journalService.getParentJournalCode(journalCode);
		request.setAttribute("jCode", journalCode);

		fetchCommonDetails(request, journalCode, Constants.INFO_TYPE_METRICS, null, resourceBean);

		Article articleDetail = contentBrowseService.getArticleDetails(getArticleId());

		String articleAccessURL = articleDetail.getArticleAccessUrl();
		StringBuilder articleURL = new StringBuilder();
		articleURL.append(getHomePageUrl());
		articleURL.append(articleAccessURL);
		request.setAttribute("piwikWidgetUrl", articleURL.toString());
		request.setAttribute("piwikSiteId", piwikSiteId);

		articleDetail.setArticleAccessUrl(articleAccessURL);
		request.setAttribute("article", articleDetail);

		// AddThis Social share counts
		SocialMediaAddThisSearchDTO socialMediaAddThisDTO = new SocialMediaAddThisSearchDTO();
		socialMediaAddThisDTO.setUsername(addThisUsername);
		socialMediaAddThisDTO.setPassword(addThisPassword);
		socialMediaAddThisDTO.setUrl(addThisApiUrl);
		socialMediaAddThisDTO.setPeriod(Constants.ADD_THIS_SHARE_MEDIA_MONTH);
		socialMediaAddThisDTO.setPubid(addThisId);
		socialMediaAddThisDTO.setArticleUrl(articleURL.toString());
		Map<String, Integer> serviceCountMap = contentBrowseService.getSocialMediaShareCountJsonData(socialMediaAddThisDTO, getArticleId());
		JSONArray socialMediaShareJson = ScholarStorUtilities.prepareSocialShareJsonArray(serviceCountMap);

		List<String> socialColor = new ArrayList<>();

		Iterator<String> itr = serviceCountMap.keySet().iterator();
		String serviceLabel;
		while (itr.hasNext()) {
			serviceLabel = itr.next();
			socialColor.add(Enum.valueOf(SocialServiceColor.class, serviceLabel).getServiceColor());
		}

		JSONArray colorList = new JSONArray(socialColor);

		request.setAttribute("colorList", colorList);
		request.setAttribute("socialMediaShareJson", socialMediaShareJson);
		request.setAttribute("a_hashmap", serviceCountMap);
		Map<String, Integer> customSortedServiceMap = ScholarStorUtilities.socialShareCustomSorting(serviceCountMap);
		request.setAttribute("socialMediaShareMap", customSortedServiceMap);

		int totalShareCount = serviceCountMap.values().stream().mapToInt(Integer::intValue).sum();
		request.setAttribute("totalShareCount", totalShareCount);

		request.setAttribute("articleId", getDoi());

		return SUCCESS;
	}

}