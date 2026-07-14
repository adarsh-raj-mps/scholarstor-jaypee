
package com.mps.journal.webapp.action;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.codehaus.plexus.util.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.apache.struts2.convention.annotation.InterceptorRef;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.model.AdvertisementImages;
import com.mps.common.model.Editor;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.model.User;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.ISubscriptionService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.S3Detail;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleRefData;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.journal.model.VisualAbstract;
import com.mps.journal.service.JournalService;

public class SubscriptionAction extends BaseAction {
	private static final long serialVersionUID = -6214871176798856066L;
	private static final Logger log = LogManager.getLogger(SubscriptionAction.class);

	@Autowired
	private JournalService journalService;

	@Autowired
	private ContentBrowseService contentBrowseService;
	
	@Autowired
	private ISubscriptionDao ISubscriptionDao;

	@Autowired
	private ISubscriptionService ISubscriptionService;

	@Value("${use.aws.s3}")
	private String useAWSS3;

	@Value("${s3.bucket.name}")
	private String s3BucketName;

	@Value("${s3.access.key}")
	private String s3AccessKey;

	@Value("${s3.secret.key}")
	private String s3SecretKey;

	@Value("${s3.region}")
	private String s3Region;

	@Value("${cloudfront.url}")
	private String cloudfrontURL;

	@Value("${publisher.code}")
	private String publisherCode;
	
	@Value("${app.temp.filepath}")
	private String tempFilePathLocation;
	private SubscriptionContent subscriptionContent;
	private List<SubscriptionContent> searchResult = new ArrayList<>();
	private Map<String, Long> mainTitleFacetList = new HashMap<>();
	private Map<String, Long> keyWordFacetList = new HashMap<>();
	private List<SearchResultFacet> documentTypeFacetList = new ArrayList<>();
	private List<SearchResultFacet> bookTypeFacetList = new ArrayList<>();
	private List<SearchResultFacet> subjectCategoryFacetList = new ArrayList<>();
	private List<SearchResultFacet> subjectFacetList = new ArrayList<>();
	private List<SearchResultFacet> authorFacetList = new ArrayList<>();
	private List<SearchResultFacet> pubYearFacetList = new ArrayList<>();

	private static final Map<String, List<SubscriptionContent>> cacheSubscriptionContentMap = new ConcurrentHashMap<>();
	private static final Map<String, Long> cacheTimestampMap = new ConcurrentHashMap<>();
    private static final long CACHE_DURATION = TimeUnit.HOURS.toMillis(24);
	    
	private static List<SubscriptionContent>  cacheSubscriptionContentList=null;
    String cacheKey =null;
	 
	 
	private String ajaxResponse;
	private String contentType;
	private String fileName;
	private InputStream inputStream;
	private Long journalId;

	@Action(value = "subscription", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/subscribed.ftl") })
	public String subscription() {

		SessionTrackingObject ssto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		List<Subscription> subscriptionList = ssto.getSubscriptions();
		StringBuilder strCsv = new StringBuilder();
		Map<String, String> subsMap = new HashMap<>();
		if (subscriptionList != null && !subscriptionList.isEmpty()) {
			Subscription subs = null;
			for (Iterator<Subscription> iterator = subscriptionList.iterator(); iterator.hasNext();) {
				subs = iterator.next();

				strCsv.append(subs.getJournalId()).append(iterator.hasNext() ? "," : "");
				subsMap.put(subs.getJournalId(), subs.getSubscriptionType());
			}

			getRequest().setAttribute("JOURNALLIST", journalService.getJournalByIds(strCsv.toString()));
			getRequest().setAttribute("SUBSCRIPTIONMAP", subsMap);
		}
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		getRequest().setAttribute("staticPageMap", staticPageMap);

		return SUCCESS;
	}

	@Action(value = "subscribedContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/subscribedContent.ftl") })
	public String subscriptionContent() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		String urlPath=request.getRequestURL().toString();
		long currentTime = System.currentTimeMillis();

		subscriptionContent = new SubscriptionContent();
		int paginateValue = 1;
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;
		if(sto != null && sto.getUser()!= null) {
			request.setAttribute(Constants.CUSTOMER_TYPE,sto.getUser().getCustomerType());
		}
		if (StringUtils.isNotEmpty(numberOfResults)) {
			numberResult = Integer.parseInt(numberOfResults);
		} else {
			request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
		}
		String sortBy = StringUtils.isNotBlank(request.getParameter("sortType")) ? request.getParameter("sortType") : "all";
		int startCount = Constants.LOOP_INT_0;
		if (request.getParameter("paginateValue") != null) {
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;
			}
		}

		if (sto.getUser() != null || sto.getInstitutes() != null) {
			request.setAttribute("institute", sto.getInstitutes());

			if (sto.getUser() != null) {
				subscriptionContent.setUserId(sto.getUser().getUserId());
				subscriptionContent.setUserType(sto.getUser().getCustomerType());
				request.setAttribute("user", sto.getUser());
				cacheKey=sto.getUser().getUserId().toString();
				

			} else {
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				cacheKey=sto.getInstitutes().get(0).getInstituteId();
			}
		}
		subscriptionContent.setStartCount(startCount);
		subscriptionContent.setEndCount(numberResult);
		subscriptionContent.setPublisherCode(getPublisherCode());
		String templatePath = getTemplatePath();
		subscriptionContent.setTemplatePath(templatePath);
		List<SubscriptionContent> subscriptionContentList ;

		if (urlPath.contains("subscribedContentBrowse") || urlPath.contains("mySubscribedContentBrowse")) {
	            subscriptionContentList = ISubscriptionService.getSubscriptionContent(sto, subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
	        } else {
	            if (cacheKey != null) {
	                Long cacheTimestamp = cacheTimestampMap.get(cacheKey);
	                if (cacheSubscriptionContentMap.get(cacheKey) == null || (currentTime - cacheTimestamp) > CACHE_DURATION) {
	                    subscriptionContentList = ISubscriptionService.getSubscriptionContent(sto, subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
	                    cacheSubscriptionContentMap.put(cacheKey, subscriptionContentList);
	                    cacheTimestampMap.put(cacheKey, currentTime);
	                    log.info("SubscriptionAction : Getting subscriptionContentList from normal Query Execution..");
	                } else {
	                    subscriptionContentList = cacheSubscriptionContentMap.get(cacheKey);
	                    log.info("SubscriptionAction : Getting subscriptionContentList from Cache..");
	                }
	            } else {
	                // Handle case where both userId and instituteId are null
	                subscriptionContentList = ISubscriptionService.getSubscriptionContent(sto, subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
	            }
	        }
		
		SearchResultFacet facetObject;
		loadfactedata(request, subscriptionContentList, subscriptionContent, "N");
		setSearchResult(subscriptionContentList);
		/*int sizeResult = ISubscriptionService.getSubscriptionContentCount(subscriptionContent);
		int loopNumber = Constants.LOOP_INT_10;
		if (sizeResult < Constants.LOOP_INT_10) {
			loopNumber = sizeResult;
		}
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > loopNumber) {
			int count = (int) Math.ceil((float) sizeResult / loopNumber);
			if (count > loopNumber) {
				count = loopNumber;
			}
			for (int i = Constants.LOOP_INT_1; i <= count; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}
			if (paginateValue < count) {
				paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
				paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
			}

			request.setAttribute("sizeResult", paginationMap);
			request.setAttribute("paginationCount", Constants.LOOP_INT_1);
			request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
			request.setAttribute("totalCount", sizeResult);

		} else {
			request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
			request.setAttribute("totalCount", sizeResult);
		}
		*/
		return SUCCESS;
	}

	@Action(value = "subscribedContentBrowse", results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/subscribedContent.ftl") })
	public String subscribedContentBrowse() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		subscriptionContent = new SubscriptionContent();
		String sortBy = "";

		if (sto.getUser() != null || sto.getInstitutes() != null) {
			request.setAttribute("institute", sto.getInstitutes());
			if (sto.getUser() != null) {
				subscriptionContent.setUserId(sto.getUser().getUserId());
				subscriptionContent.setUserType(sto.getUser().getCustomerType());
				request.setAttribute("user", sto.getUser());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			} else {
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
			}
		}
		String pubYear = "";
		if (StringUtils.isNotEmpty(request.getParameter("pubYear"))) {
			pubYear = URLDecoder.decode(request.getParameter("pubYear"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setPubYear(pubYear);
			request.setAttribute("pubYear", StringEscapeUtils.escapeHtml4(pubYear.trim()));
		}

		String documentType = "";
		if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
			documentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
			//documentType = documentType.replaceAll("\\s+", "");
			subscriptionContent.setDocumentType(documentType);
			request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(documentType.trim()));
		}
		String type = "";
		if (StringUtils.isNotEmpty(request.getParameter("type"))) {
			type = URLDecoder.decode(request.getParameter("type"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setType(type);
			request.setAttribute("type", StringEscapeUtils.escapeHtml4(type.trim()));
		}
		String subject = "";
		if (StringUtils.isNotBlank(request.getParameter("speciality"))) {
			subject = URLDecoder.decode(request.getParameter("speciality"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setSubject(subject);
			request.setAttribute("speciality", request.getParameter("speciality"));
		}
		String sections = "";
		if (StringUtils.isNotEmpty(request.getParameter("sections"))) {

			sections = URLDecoder.decode(request.getParameter("sections"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setSpeciality(sections);
			request.setAttribute("sections", request.getParameter("sections"));
		}

		String authors = "";
		if (StringUtils.isNotEmpty(request.getParameter("authors"))) {
			authors = URLDecoder.decode(request.getParameter("authors"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setAuthor(authors);
			request.setAttribute("authors", StringEscapeUtils.escapeHtml4(authors.trim()));

		}

		if (StringUtils.isNotEmpty(request.getParameter("sortType"))) {
			sortBy = request.getParameter("sortType");
		}
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;

		if (StringUtils.isNotEmpty(numberOfResults)) {
			request.setAttribute("numberOfResults", numberOfResults);
			numberResult = Integer.parseInt(numberOfResults);
		} else {
			request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
		}
		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;

		if (request.getParameter("paginateValue") != null) {
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;

			}
		}
		subscriptionContent.setStartCount(startCount);
		subscriptionContent.setEndCount(numberResult);
		subscriptionContent.setPublisherCode(getPublisherCode());
		List<SubscriptionContent> subscriptionContentList = ISubscriptionService.getSubscriptionContent(sto, subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy,getS3Detail());
		loadfactedata(request, subscriptionContentList, subscriptionContent, "N");
		setSearchResult(subscriptionContentList);
		SearchResultFacet facetObject;
		int sizeResult = ISubscriptionService.getSubscriptionContentCount(subscriptionContent);
		int loopNumber = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			loopNumber = Integer.parseInt(numberOfResults);
		}

		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > loopNumber) {
			if (paginateValue > 1) {
				paginationMap.put(Constants.PAGINATION_FIRST, "1");
				paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));

			}
			int count = (int) Math.ceil((float) sizeResult / loopNumber);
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
			request.setAttribute("totalCount", sizeResult);
		}
		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		request.setAttribute("sortType", sortBy);
		request.setAttribute("totalCount", sizeResult);
		return SUCCESS;
	}

	@Action(value = "ciplaSubscribedContent",results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/subscribedContent.ftl") })
	public String ciplaSubscribedContent() throws UnsupportedEncodingException {
		HttpServletRequest request = getRequest();
		SessionTrackingObject ssto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		subscriptionContent = new SubscriptionContent();
		if (ssto != null && ssto.getUser() != null && ssto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
		int paginateValue = 1;
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			numberResult = Integer.parseInt(numberOfResults);
		}
		String sortBy = StringUtils.isNotBlank(request.getParameter("sortType")) ? request.getParameter("sortType") : "all";
		int startCount = Constants.LOOP_INT_0;
		if (request.getParameter("paginateValue") != null) {
			request.setAttribute("numberOfResults", numberResult);
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;
			}
		} else {
			request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
		}
		String specialityGroup = "";
		if (ssto != null && ssto.getUser() != null) {
			User user = ssto.getUser();
			specialityGroup = user.getSpeciality();
		}

		subscriptionContent.setStartCount(startCount);
		subscriptionContent.setEndCount(numberResult);
		subscriptionContent.setPublisherCode(getPublisherCode());
		//subscriptionContent.setSpeciality(specialityGroup);
		subscriptionContent.setCiplaCategorySpeciality(specialityGroup);
		List<SubscriptionContent> subscriptionContentList = ISubscriptionService.getCiplaSubscriptionContent(subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy);
		int sizeResult = ISubscriptionService.getCiplaSubscriptionContentCount(subscriptionContent);
		SearchResultFacet facetObject;
		String sections = "";
		if (StringUtils.isNotEmpty(request.getParameter("sections"))) {

			sections = URLDecoder.decode(request.getParameter("sections"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setSpeciality(sections);
			request.setAttribute("sections", request.getParameter("sections"));
		} else {
			subscriptionContent.setSpeciality(null);
		}
		loadfactedata(request, subscriptionContentList, subscriptionContent, "Y");
		setSearchResult(subscriptionContentList);
		int loopNumber = Constants.LOOP_INT_10;
		if (sizeResult < Constants.LOOP_INT_10) {
			loopNumber = sizeResult;
		}
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > loopNumber) {
			int count = (int) Math.ceil((float) sizeResult / loopNumber);
			if (count > loopNumber) {
				count = loopNumber;
			}
			for (int i = Constants.LOOP_INT_1; i <= count; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}
			if (paginateValue < count) {
				paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
				paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
			}

			request.setAttribute("sizeResult", paginationMap);
			request.setAttribute("paginationCount", Constants.LOOP_INT_1);
			request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
			request.setAttribute("isCipla", "Y");
			request.setAttribute("ciplaSubscribedContent", "Y");
				request.setAttribute("totalCount", sizeResult);
		}
		/*System.out.println(" List Size :" + subscriptionContentList.size());
		System.out.println(" Count :" + sizeResult);*/
		}
		request.setAttribute("isCipla", "Y");
		return SUCCESS;

	}

	public List<SubscriptionContent> getSearchResult() {
		return searchResult;
	}

	public void setSearchResult(List<SubscriptionContent> searchResult) {
		this.searchResult = searchResult;
	}

	@Action(value = "ciplaUserSubscribedContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/subscribedContent.ftl") })
	public String ciplaUserSubscriptionContent() {

		HttpServletRequest request = getRequest();
		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		/*fetchCommonData(request);*/
		return SUCCESS;
	}

	public void loadfactedata(HttpServletRequest request, List<SubscriptionContent> subscriptionContent, SubscriptionContent subsContent, String isCipla) {

		if (isCipla.equals("N")) {
		SearchResultResponse searchResp = ISubscriptionService.getSubscriptionContentResult(request, subscriptionContent, subsContent);

		if (searchResp != null) {
			documentTypeFacetList = searchResp.getDocumentTypeFacet();
			bookTypeFacetList = searchResp.getBookTypeFacet();
			subjectCategoryFacetList = searchResp.getSubjectCategoryFacet();
			subjectFacetList = searchResp.getSubjectFacet();
			authorFacetList = searchResp.getAuthorFacet();
			pubYearFacetList = searchResp.getPubYearFacet();
		}
		} else {

			SearchResultResponse searchResp = ISubscriptionService.getSubscriptionContentResultForCipla(request, subscriptionContent, subsContent);

			documentTypeFacetList = searchResp.getDocumentTypeFacet();
			bookTypeFacetList = searchResp.getBookTypeFacet();
			pubYearFacetList = searchResp.getPubYearFacet();
			authorFacetList = searchResp.getAuthorFacet();
			subjectCategoryFacetList = searchResp.getSubjectCategoryFacet();
			subjectFacetList = searchResp.getSubjectFacet();
		}
		setSubjectFacetList(subjectFacetList);
		setDocumentTypeFacetList(documentTypeFacetList);
		setBookTypeFacetList(bookTypeFacetList);
		setPubYearFacetList(pubYearFacetList);
		setSubjectCategoryFacetList(subjectCategoryFacetList);
		setAuthorFacetList(authorFacetList);
		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		/*fetchCommonData(request)*/;
	}

	@Action(value = "ciplasubscribedContentBrowse",
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/subscribedContent.ftl") })
	public String ciplaSubscribedContentBrowse() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		subscriptionContent = new SubscriptionContent();
		String sortBy = "";
		String specialityGroup = "";
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {

			User user = sto.getUser();
			specialityGroup = user.getSpeciality();

		//subscriptionContent.setSpeciality(specialityGroup);
		subscriptionContent.setCiplaCategorySpeciality(specialityGroup);
		String pubYear = "";
		if (StringUtils.isNotEmpty(request.getParameter("pubYear"))) {
			pubYear = URLDecoder.decode(request.getParameter("pubYear"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setPubYear(pubYear);
			request.setAttribute("pubYear", StringEscapeUtils.escapeHtml4(pubYear.trim()));
		}

		String documentType = "";
		if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
			documentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
			documentType = documentType.replaceAll("\\s+", "");
			/*if (documentType.equals("Book Series")) {
				subscriptionContent.setDocumentType(documentType);
			} else {
				subscriptionContent.setDocumentType(documentType);
			}*/
			if (documentType.equals("VideoAtlas")) {
				documentType = Constants.INFO_TYPE_VIDEOATLAS;
				//subscriptionContent.setDocumentType(documentType);
			}
			subscriptionContent.setDocumentType(documentType);
			request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(documentType.trim()));
		}
		String type = "";
		if (StringUtils.isNotEmpty(request.getParameter("type"))) {
			type = URLDecoder.decode(request.getParameter("type"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setType(type);
			request.setAttribute("type", StringEscapeUtils.escapeHtml4(type.trim()));
		}
		String subject = "";
		if (StringUtils.isNotBlank(request.getParameter("speciality"))) {
			subject = URLDecoder.decode(request.getParameter("speciality"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setSubject(subject);
			request.setAttribute("speciality", request.getParameter("speciality"));
		}
		String authors = "";
		if (StringUtils.isNotEmpty(request.getParameter("authors"))) {
			authors = URLDecoder.decode(request.getParameter("authors"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setAuthor(authors);
			request.setAttribute("authors", StringEscapeUtils.escapeHtml4(authors.trim()));

		}
		String sections = "";
		if (StringUtils.isNotEmpty(request.getParameter("sections"))) {

			sections = URLDecoder.decode(request.getParameter("sections"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setSpeciality(sections);
			request.setAttribute("sections", request.getParameter("sections"));
		} else {
			subscriptionContent.setSpeciality(null);
		}
		if (StringUtils.isNotEmpty(request.getParameter("sortType"))) {
			sortBy = request.getParameter("sortType");
		}
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			request.setAttribute("numberOfResults", numberOfResults);
			numberResult = Integer.parseInt(numberOfResults);
		} else {
			request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
		}

		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;

		if (request.getParameter("paginateValue") != null) {
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;

			}
		}
		subscriptionContent.setStartCount(startCount);
		subscriptionContent.setEndCount(numberResult);
		subscriptionContent.setPublisherCode(getPublisherCode());
		List<SubscriptionContent> subscriptionContentList = ISubscriptionService.getCiplaSubscriptionContent(subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy);
		int sizeResult = ISubscriptionService.getCiplaSubscriptionContentCount(subscriptionContent);

		loadfactedata(request, subscriptionContentList, subscriptionContent, "Y");
		setSearchResult(subscriptionContentList);

		SearchResultFacet facetObject;
		int loopNumber = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			loopNumber = Integer.parseInt(numberOfResults);
		}

		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > loopNumber) {
			if (paginateValue > 1) {
				paginationMap.put(Constants.PAGINATION_FIRST, "1");
				paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));

			}
			int count = (int) Math.ceil((float) sizeResult / loopNumber);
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
				//request.setAttribute("totalCount", sizeResult);
		}
		/*System.out.println("Total Count: " + sizeResult);*/
		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		request.setAttribute("ciplaSubscribedContent", "Y");
		request.setAttribute("isCipla", "Y");
		request.setAttribute("sortType", sortBy);
			request.setAttribute("totalCount", sizeResult);
		}
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	public String exportSubscriptionResults() throws UnsupportedEncodingException {
		HttpServletResponse responseObject = getResponse();
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		subscriptionContent = new SubscriptionContent();
		String sortBy = "";
		if(sto!= null && sto.getUser() != null  ) {
			//Subscribe Content Excel export 
			/*
			 * if ((sto.getUser() != null || sto.getInstitutes() != null ) &&
			 * (!sto.getUser().getCustomerType().equals("SUNPHARMA") &&
			 * !sto.getUser().getCustomerType().equals("ENTPHARMA") &&
			 * !sto.getUser().getCustomerType().equals("ORGANSPHARMA") &&
			 * !sto.getUser().getCustomerType().equals("ORTHOPHARMA")&&
			 * !sto.getUser().getCustomerType().equals("IMEDICINE") &&
			 * !sto.getUser().getCustomerType().equals("OBGYNPHARMA"))){ if (sto.getUser()
			 * != null) { subscriptionContent.setUserId(sto.getUser().getUserId());
			 * subscriptionContent.setUserType(sto.getUser().getCustomerType());
			 * request.setAttribute("customerType", sto.getUser().getCustomerType()); } else
			 * {
			 * subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).
			 * getInstituteId())); } }else {
			 * subscriptionContent.setUserType(sto.getUser().getCustomerType()); }
			 */
			
			if ((sto.getUser() != null || sto.getInstitutes() != null ) && (!sto.getUser().getCustomerType().equals("SUNPHARMA") && !sto.getUser().getCustomerType().equals("ENTPHARMA") && !sto.getUser().getCustomerType().equals("ORGANSPHARMA") && !sto.getUser().getCustomerType().equals("ORTHOPHARMA")&& !sto.getUser().getCustomerType().equals("IMEDICINE") && !sto.getUser().getCustomerType().equals("OBGYNPHARMA"))){
				if (sto.getUser() != null && (sto.getInstitutes() == null || sto.getInstitutes().isEmpty())) {
					System.out.println("---- if ");
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
				} else if(sto.getUser() != null && sto.getInstitutes() != null) {
					System.out.println("--- else if ");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
				    request.setAttribute("customerType", sto.getUser().getCustomerType());
				} else {
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				}
			}else {
				subscriptionContent.setUserType(sto.getUser().getCustomerType());
			}
	
		String pubYear = "";
		if (StringUtils.isNotEmpty(request.getParameter("pubYear"))) {
			pubYear = URLDecoder.decode(request.getParameter("pubYear"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setPubYear(pubYear);
			request.setAttribute("pubYear", StringEscapeUtils.escapeHtml4(pubYear.trim()));
		}

		String documentType = "";
		if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
			documentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setDocumentType(documentType);
			request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(documentType.trim()));
		}
		String type = "";
		if (StringUtils.isNotEmpty(request.getParameter("type"))) {
			type = URLDecoder.decode(request.getParameter("type"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setType(type);
			request.setAttribute("type", StringEscapeUtils.escapeHtml4(type.trim()));
		}
		String subject = "";
		if (StringUtils.isNotBlank(request.getParameter("speciality"))) {
			subject = URLDecoder.decode(request.getParameter("speciality"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setSubject(subject);
			request.setAttribute("speciality", request.getParameter("speciality"));
		}
		String sections = "";
		if (StringUtils.isNotEmpty(request.getParameter("sections"))) {

			sections = URLDecoder.decode(request.getParameter("sections"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setSpeciality(sections);
			request.setAttribute("sections", request.getParameter("sections"));
		}

		String authors = "";
		if (StringUtils.isNotEmpty(request.getParameter("authors"))) {
			authors = URLDecoder.decode(request.getParameter("authors"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setAuthor(authors);
			request.setAttribute("authors", StringEscapeUtils.escapeHtml4(authors.trim()));

		}

		if (StringUtils.isNotEmpty(request.getParameter("sortType"))) {
			sortBy = request.getParameter("sortType");
		}
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;

		if (StringUtils.isNotEmpty(numberOfResults)) {
			request.setAttribute("numberOfResults", numberOfResults);
			numberResult = Integer.parseInt(numberOfResults);
		} else {
			request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
		}
		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;

		if (request.getParameter("paginateValue") != null) {
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;

			}
		}
		subscriptionContent.setStartCount(startCount);
		subscriptionContent.setEndCount(0);
		subscriptionContent.setPublisherCode(getPublisherCode());
		String specialityGroup = "";
		List<SubscriptionContent> subscriptionContentList = null;
		if(subscriptionContent != null) {
		if (subscriptionContent.getUserType().equals("CIPLA")) {
			User user = sto.getUser();
			specialityGroup = user.getSpeciality();
			subscriptionContent.setCiplaCategorySpeciality(specialityGroup);
			subscriptionContentList = ISubscriptionService.getCiplaSubscriptionContent(subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy);
		}else if(subscriptionContent.getUserType().equals("SUNPHARMA") || subscriptionContent.getUserType().equals("ENTPHARMA") || subscriptionContent.getUserType().equals("ORGANSPHARMA")|| subscriptionContent.getUserType().equals("ORTHOPHARMA")|| subscriptionContent.getUserType().equals("IMEDICINE")|| subscriptionContent.getUserType().equals("OBGYNPHARMA") ) {
			if (sto.getUser() != null || sto.getInstitutes() != null) {
				if (sto.getInstitutes() != null) {
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("customerType", sto.getUser().getCustomerType());

				} else {
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				}
			}
			 subscriptionContentList = ISubscriptionService.getExportSubscriptionContent(subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
		} else {
			subscriptionContentList = ISubscriptionService.getExportSubscriptionContent(subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());

		}
	}
		String searchValue = "";
		if (StringUtils.isNotEmpty(request.getParameter("searchValue"))) {
			searchValue = URLDecoder.decode(request.getParameter("searchValue"), Constants.DEFAULT_CHARSET).trim();
		}
		@SuppressWarnings("resource")
		SXSSFWorkbook workbook = null;
		try {
			String s=null;
			 workbook = new SXSSFWorkbook(-1);
			String excelName = "SubscribeContent";
			setContentType("application/vnd.ms-excel");
			responseObject.setCharacterEncoding("utf-8");
			Sheet sheet = workbook.createSheet();
			Font font = workbook.createFont();
			CellStyle style = workbook.createCellStyle();
			font.setFontName("Arial");
			font.setBold(true);
			font.setColor(IndexedColors.BLACK.getIndex());
			style.setAlignment(HorizontalAlignment.CENTER);
			Row header = sheet.createRow(0);
			style.setFont(font);

			/*header.createCell(0).setCellValue("ID");
			header.getCell(0).setCellStyle(style);*/

			header.createCell(0).setCellValue("Title");
			header.getCell(0).setCellStyle(style);

			header.createCell(1).setCellValue("SubTitle");
			header.getCell(1).setCellStyle(style);

			header.createCell(2).setCellValue("ISBN/JCODE");
			header.getCell(2).setCellStyle(style);

			header.createCell(3).setCellValue("DOI");
			header.getCell(3).setCellStyle(style);

			header.createCell(4).setCellValue("Edition");
			header.getCell(4).setCellStyle(style);

			header.createCell(5).setCellValue("Content Type");
			header.getCell(5).setCellStyle(style);

			header.createCell(6).setCellValue("PubYear");
			header.getCell(6).setCellStyle(style);

			header.createCell(7).setCellValue("Type");
			header.getCell(7).setCellStyle(style);

			header.createCell(8).setCellValue("Subject");
			header.getCell(8).setCellStyle(style);

			header.createCell(9).setCellValue("Speciality");
			header.getCell(9).setCellStyle(style);

			header.createCell(10).setCellValue("AuthorName");
			header.getCell(10).setCellStyle(style);

			int rowCount = 1;
			for (SubscriptionContent searchResponse : subscriptionContentList) {
				 s = searchResponse.getEdition();
				if(s != null && s.contains("Edition")) {
					s=s.replace("Edition :", "");
				}else {
					s = s;
				}
				Row aRow = sheet.createRow(rowCount++);
				//aRow.createCell(0).setCellValue(searchResponse.getId());
				aRow.createCell(0).setCellValue(searchResponse.getDocumentTitle());
				aRow.createCell(1).setCellValue(searchResponse.getMainTitle());
				aRow.createCell(2).setCellValue(searchResponse.getIsbn());
				aRow.createCell(3).setCellValue(searchResponse.getDoi());
				aRow.createCell(4).setCellValue(s);
				aRow.createCell(5).setCellValue(searchResponse.getDocumentType());
				aRow.createCell(6).setCellValue(searchResponse.getPubYear());
				aRow.createCell(7).setCellValue(searchResponse.getType());

				aRow.createCell(8).setCellValue(searchResponse.getSubject());
				aRow.createCell(9).setCellValue(searchResponse.getSpeciality());
				if (searchResponse.getAuthor() != null) {
					aRow.createCell(10).setCellValue(StringUtils.join(searchResponse.getAuthor()));
				}
			}
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			workbook.write(baos);
			setInputStream(new ByteArrayInputStream(baos.toByteArray()));
			setFileName(excelName + ".xls");
		} catch (Exception e) {
			getLogger().debug("Class: SearchAction Method: ExportSearchResult(): ");
		}finally {
			try {
				if (workbook != null) {
					workbook.close();
				}
			} catch (IOException e) {
			}
		}
		}else {
			 String  url="/authenticate";
			 try {
				responseObject.sendRedirect(url);
				try {
					return super.execute();
				} catch (Exception e) {
					getLogger().debug("Exception for Execution  : ===>"+e.getMessage());
				}
			} catch (IOException e) {
				getLogger().debug("Exception : ===>"+e.getMessage());
			}
		}
		return SUCCESS;

	} 
	
      @Action(value = "abstractArticleContentBrowse",interceptorRefs = { @InterceptorRef("fetchCommonData"),@InterceptorRef("journalDomainCheck")  } ,results = {@Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"),	@Result(name = SUCCESS, type = FREEMARKER, location = "ftl/journal/abstractArticle.ftl") })
    //@Action(value = "abstractArticleContentBrowse" ,results = {@Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"),	@Result(name = SUCCESS, type = FREEMARKER, location = "ftl/journal/abstractArticle.ftl") })
	public String articleContentBrowse() throws UnsupportedEncodingException {
		System.out.println("**********************************************fulltext url issue*******************************************");
		HttpServletRequest request = ServletActionContext.getRequest();
		HttpServletResponse response = ServletActionContext.getResponse();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		String jCode = "";
		String sortBy = "";
		String jid = "";
		String artVolume = "";
		String artIssue = "";
		String artPage = "";
		String abstractArticle = "";
		String articleId = "";
		String jpdAbstractArticle = "";
		String abstractArticleFromDb = "abstractArticleFromDb";
		String targetUrl = (String) request.getSession().getAttribute("targetUrl");
		System.out.println("************************targetUrl :********************************"+targetUrl);
		
		if (targetUrl == null) {
		    // Fallback for localhost or non-domain environments
		    targetUrl = request.getRequestURL().toString();
		    request.getSession().setAttribute("targetUrl", targetUrl);

		    log.info("targetUrl was null, fallback applied: {}", targetUrl);
		}
		
		if(targetUrl!= null &&targetUrl.contains("browseJournal")) {
			request.getSession().setAttribute("journalHomePageUrl", targetUrl);
		}
		String flag = "";
		flag = request.getParameter("flag");
		request.setAttribute("flag", flag);
		if (flag != null && (flag.equalsIgnoreCase("jpdAbstractArticle"))) {
			jpdAbstractArticle = "jpdAbstractArticle";
			request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
		} else {
			if (flag != null && (flag.equalsIgnoreCase("abstractArticle"))) {
				abstractArticle = "abstractArticle";
				request.setAttribute("abstractArticle", abstractArticle);
			}
		}
		if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {
			jCode = URLDecoder.decode(request.getParameter("jCode"), Constants.DEFAULT_CHARSET);
			request.setAttribute("jCode", StringEscapeUtils.escapeHtml4(jCode.trim()));
		}
		String redirectUrl = "/browseJournal/" + jCode;
//		if (StringUtils.isNoneEmpty(jpdAbstractArticle)) {
//			if (sto == null || sto.getUser() == null && sto.getInstitutes().isEmpty() && !sto.isReferrelVal()) {
//				try {
//					response.sendRedirect(redirectUrl);
//				} catch (IOException e) {
//					getLogger().debug("user is null" + e.getMessage());
//				}
//			}
//		}

		if (StringUtils.isNotEmpty(jpdAbstractArticle)) {
		    boolean hasAccess = false;

		    if (sto != null) {
		        if (sto.getUser() != null ||
		            (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) ||
		            sto.isReferrelVal() ||
		            (sto.getSubscriptions() != null && !sto.getSubscriptions().isEmpty())) {
		            hasAccess = true;
		        }
		    }

		    if (!hasAccess) {
		        log.warn("No access detected for jpdAbstractArticle → redirecting to: " + redirectUrl);
		        try {
		            response.sendRedirect(redirectUrl);
		            return INPUT;  // Important: stop method execution after redirect
		        } catch (IOException e) {
		            log.error("Redirect failed", e);
		        }
		    }
		}
		request.setAttribute("abstractArticleFromDb", abstractArticleFromDb);
		if (StringUtils.isNotEmpty(request.getParameter("id"))) {
			articleId = URLDecoder.decode(request.getParameter("id"), Constants.DEFAULT_CHARSET);
		}		
		subscriptionContent = new SubscriptionContent();
		abstractArticle();		
		if (StringUtils.isNotEmpty(request.getParameter("id"))) {
			articleId = URLDecoder.decode(request.getParameter("id"), Constants.DEFAULT_CHARSET);
			if (request.getParameter("paginateValue") != null) {
				articleId = URLDecoder.decode(request.getParameter("paginateValue"), Constants.DEFAULT_CHARSET);
				subscriptionContent.setArticleId(articleId);
				request.setAttribute("id", StringEscapeUtils.escapeHtml4(articleId.trim()));
			} else {
				subscriptionContent.setArticleId(articleId);
				request.setAttribute("id", StringEscapeUtils.escapeHtml4(articleId.trim()));
			}
		}
		if (StringUtils.isNotEmpty(request.getParameter("jpdAbstractArticle"))) {
			jpdAbstractArticle = request.getParameter("jpdAbstractArticle");
			request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
			flag = "jpdAbstractArticle";
			request.setAttribute("flag", flag);
		} else {
			if (StringUtils.isNotEmpty(request.getParameter("abstractArticle"))) {
				abstractArticle = request.getParameter("abstractArticle");
				request.setAttribute("abstractArticle", abstractArticle);
				flag = "abstractArticle";
				request.setAttribute("flag", flag);
			}
		}
		
		if (StringUtils.isNotEmpty(request.getParameter("jid"))) {
			jid = URLDecoder.decode(request.getParameter("jid"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setJournalId(jid);
			request.setAttribute("jid", StringEscapeUtils.escapeHtml4(jid.trim()));
		} else {

			subscriptionContent.setJournalId(journalId.toString());
			request.setAttribute("jid", StringEscapeUtils.escapeHtml4(journalId.toString().trim()));
		}
		if (StringUtils.isNotEmpty(request.getParameter("art_volume"))) {
			artVolume = URLDecoder.decode(request.getParameter("art_volume"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setVolume(artVolume);
			request.setAttribute("artVolume", StringEscapeUtils.escapeHtml4(artVolume.trim()));
		}
		if (StringUtils.isNotEmpty(request.getParameter("art_issue"))) {
			artIssue = URLDecoder.decode(request.getParameter("art_issue"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setIssue(artIssue);
			request.setAttribute("artIssue", StringEscapeUtils.escapeHtml4(artIssue.trim()));
		}
		if (StringUtils.isNotEmpty(request.getParameter("art_page"))) {
			artPage = URLDecoder.decode(request.getParameter("art_page"), Constants.DEFAULT_CHARSET);
			subscriptionContent.setPageNo(artPage);
			request.setAttribute("artPage", StringEscapeUtils.escapeHtml4(artPage.trim()));
		}
		String documentType = "";
		if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
			documentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
			//documentType = documentType.replaceAll("\\s+", "");
			subscriptionContent.setDocumentType(documentType);
			request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(documentType.trim()));
		}
		if (StringUtils.isNotEmpty(request.getParameter("sortType"))) {
			sortBy = request.getParameter("sortType");
			request.setAttribute("sortType", sortBy);
		}
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			request.setAttribute("numberOfResults", numberOfResults);
			numberResult = Integer.parseInt(numberOfResults);
		} else {
			request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
		}
		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;

		if (request.getParameter("paginateValue") != null && !StringUtils.isNotEmpty(request.getParameter("id"))) {
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;

			}
		}
		subscriptionContent.setStartCount(startCount);
		subscriptionContent.setEndCount(numberResult);
		subscriptionContent.setPublisherCode(getPublisherCode());
		//Article Reference
		if (StringUtils.isNotEmpty(request.getParameter("id"))) {
			String iD = subscriptionContent.getArticleId();
			long artID = Long.parseLong(iD);
			List<ArticleRefData> articleRefDataList = contentBrowseService.getArticleReferenceDataByArticleId(artID);
			List<SupplementaryFileInformation> suppFileinfoList =  contentBrowseService.getArticleSuppFileInformation(artID);
			
			request.setAttribute("articleRefDataList", articleRefDataList);
			Article articleDetails = contentBrowseService.getArticleDetails(artID);
			if (articleDetails == null) {
				log.error("No article found for artID: {}", artID);
				return INPUT;
			}
			request.setAttribute("firstPage", articleDetails.getFirstPage());
			request.setAttribute("lastPage", articleDetails.getLastPage());
			Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(artID);
			// VISUAL ABSTRACT FETCH HERE
			List<VisualAbstract> visualAbstractData = contentBrowseService.getVisualAbstractByArticleId(artID);
			List<VisualAbstract> availableVisuals = new ArrayList<>();

			StringBuilder basePath = new StringBuilder();
			for (VisualAbstract vaFile : visualAbstractData) {
			    
			           basePath.append(getPublisherCode())
			        .append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER)
			        .append(FILE_SEP).append("journals")
			        .append(FILE_SEP).append(articleDetails.getJournalCode()) 
			        .append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber())
			        .append(FILE_SEP).append(articleVolumeIssue.getNumber())       
			        .append(FILE_SEP).append(articleDetails.getFolderName())       
			        .append(FILE_SEP).append("visu")
			        .append(FILE_SEP).append(vaFile.getFileOriginalName());

			    boolean availability = ScholarStorBookResourceAccessUtil.checkVisualAbstractFileExist(
			            basePath.toString(), getUseAWSS3(), getS3Detail());

			    System.out.println("Visual Path: " + basePath.toString() + ", available: " + availability);

			    if (availability) {
			        vaFile.setVisualFileExist("Y");
			        vaFile.setFileUrl(getCloudfrontURL() +"/"+ 
			              getPublisherCode()+"/"+
			              Constants.STATIC_CONTENT_FOLDER+
                               "/journals/" +
			                articleDetails.getJournalCode() + "/" +
			                
			                articleVolumeIssue.getVolumeNumber() + "/" +
			                articleVolumeIssue.getNumber() + "/" +
			                articleDetails.getFolderName() + "/visu/" +
			                vaFile.getFileOriginalName());
			       
			    }
			    else {
			        //S3 not available â fallback to local
			        vaFile.setVisualFileExist("N");
			        vaFile.setFileUrl("/assets/img/" + vaFile.getFileOriginalName());
			    }
			    availableVisuals.add(vaFile);
			    System.out.println("path :"+vaFile);
			    basePath.setLength(0); // reset for next file
			}

			request.setAttribute("visualAbstractData", availableVisuals);


			StringBuilder secureCommonPath = new StringBuilder();
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("journals");
			secureCommonPath.append(FILE_SEP).append(articleDetails.getJournalCode()).append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber()).append(FILE_SEP).append(articleDetails.getFolderName()).append(FILE_SEP).append("fulltext").append(FILE_SEP);
			secureCommonPath.append(articleDetails.getFileNamePrefix()).append(".html");
			boolean availability = ScholarStorBookResourceAccessUtil.checkHtmlTextFileExist(secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
			if(availability) {
				request.setAttribute("fullText", "Y");	
			}else {
				request.setAttribute("fullText", "N");	
			}
		}
		List<SubscriptionContent> subscriptionContentList = ISubscriptionService.getSubscriptionContent(sto, subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
		List<Article> articleList = null;
		//String result = request.getParameter("jCode").trim();
		String result = request.getParameter("jCode");

		if (StringUtils.isBlank(result)) {
		    log.error("jCode parameter is missing in request");
		    return INPUT; // or redirect safely
		}

		result = result.trim();

		String journalCode = result.split("/")[0];
		request.setAttribute("jCode", journalCode);
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Long journalId = journalDetails.getJournalId();
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);
		Article art = new Article();
		articleList = new ArrayList<>();

		setSearchResult(subscriptionContentList);
		
		 if(getSearchResult().size()==1) { 
			 if(getSearchResult().get(0).getAuthor() !=null) {
		 List<String> authorList =Arrays.asList(getSearchResult().get(0).getAuthor().split(","));
		 request.setAttribute("authorList",authorList); 
	     }
		 StringBuilder s= new StringBuilder();
		 if(getSearchResult().get(0).getPubYear()!= null) {
			 s.append(getSearchResult().get(0).getPubYear(), 6, 10).append('-').append(getSearchResult().get(0).getPubYear(), 3, 5).append('-').append(getSearchResult().get(0).getPubYear(), 0, 2).toString();
			 request.setAttribute("pubYear",s.toString());	 
		 }
		
		 }
		 List<AdvertisementImages> listAdvertisementImages= iBrowseService.getAllAdvertisementImages(getPublisherCode(), journalCode, getUseAWSS3(), getCloudfrontURL());
		 	String mUser = "mUser";
			String desktopUser = "desktopUser";
			if (request.getHeader("User-Agent").contains("Mobi")) {
				request.setAttribute("mUser", mUser);
			} else {
				request.setAttribute("desktopUser", desktopUser);
			}
		 request.setAttribute("listAdvertisementImages", listAdvertisementImages);

		String volNumber = "";
		String issueNumber = "";
		volNumber = request.getParameter("art_volume");
		issueNumber = request.getParameter("art_issue");
		if (issueNumber != null ) {
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP);
			secureCommonPath.append(volNumber).append(FILE_SEP).append(issueNumber).append(FILE_SEP);
			subscriptionContentList.forEach(a -> {
				a.setPdfExist(false);
				boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(), secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(), ".pdf", getUseAWSS3(), getS3Detail());
				if (pdfExist) {
					a.setPdfExist(true);
				}
				if(a.getArticleId()!=null) {
				List<SubscriptionContent> pubMets = ISubscriptionService.getPubMetCitationTypeAndLogo(a.getArticleId());
				List<SupplementaryFileInformation> suppFileinfoList =  contentBrowseService.getArticleSuppFileInformation(Long.parseLong(a.getArticleId()));
				Map<String, String> pubMetLogo = new LinkedHashMap<>();
				String pubMetRedirectionUrl =null;
				if (pubMets != null)
				{
					for(SubscriptionContent pubMet : pubMets) {
						
						if((pubMet.getPubCitationLogo() != null && !pubMet.getPubCitationLogo().isEmpty())
							&& (pubMet.getPubCitationType() != null && !pubMet.getPubCitationType().isEmpty()))
						{
						String logo =	ScholarStorResourceAccessUtil.getpubMetLogoUrl(
									    pubMet.getPubCitationLogo(), pubMet.getPubCitationType(),
									    journalDetails.getPublisherCode(), useAWSS3, cloudfrontURL);
						
						if(pubMet.getPubCitationCode() !=null && !pubMet.getPubCitationCode().isEmpty()) {
						pubMetRedirectionUrl = pubMet.getPubBaseUrl()+ pubMet.getPubCitationCode();
						}else {
							pubMetRedirectionUrl = pubMet.getPubBaseUrl()+ pubMet.getPubCitationId();
						}
						pubMetLogo.put(logo,pubMetRedirectionUrl);
						}
					}
				a.setPubCitationLogoUrls(pubMetLogo);	

				}
				
				StringBuilder supplementarySecureCommonPaths = new StringBuilder();
				Article articleDetails = contentBrowseService.getArticleDetails(Long.parseLong(a.getArticleId()));
				Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(Long.parseLong(a.getArticleId()));
				
				
						for (SupplementaryFileInformation supplementaryFileInformation : suppFileinfoList) {
							supplementarySecureCommonPaths.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("journals");
							supplementarySecureCommonPaths.append(FILE_SEP).append(articleDetails.getJournalCode()).append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber()).append(FILE_SEP).append(articleDetails.getFolderName()).append(FILE_SEP).append("supp").append(FILE_SEP);
							supplementarySecureCommonPaths.append(supplementaryFileInformation.getFileOriginalName());

							boolean availability = ScholarStorBookResourceAccessUtil.checkSupplementaryFilesExit(
									supplementarySecureCommonPaths.toString(), getUseAWSS3(), getS3Detail());
							if (availability) {
								supplementaryFileInformation.setSupplementaryFileExist("Y");
							} else {
								supplementaryFileInformation.setSupplementaryFileExist("N");
							}
							supplementarySecureCommonPaths.setLength(0);
						}
						a.setSupplementaryFileInformation(suppFileinfoList);
			}
  	   });
   }
		
		int sizeResult = 0;
		List<Integer> abstractsizeResult = null;
		if (StringUtils.isNoneEmpty(subscriptionContent.getArticleId())) {
			abstractsizeResult = ISubscriptionService.getAbstractSubscriptionContentCountList(subscriptionContent);
		} else {
			sizeResult = ISubscriptionService.getSubscriptionContentCount(subscriptionContent);
		}
		int loopNumber = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			loopNumber = Integer.parseInt(numberOfResults);
		}
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > loopNumber) {
			if (paginateValue > 1) {
				paginationMap.put(Constants.ABS_PAGINATION_FIRST, "1");
				paginationMap.put(Constants.ABS_PAGINATION_PREVIOUS, String.valueOf(previousValue));
			}
			int count = (int) Math.ceil((float) sizeResult / loopNumber);
			int pageNo = Constants.LOOP_INT_0;
			if (paginateValue >= Constants.LOOP_INT_5) {
				pageNo = paginateValue - Constants.LOOP_INT_3;
			}
			int loopArticle = Constants.LOOP_INT_9 + pageNo;
			if ((loopArticle) > count) {
				loopArticle = count;
			}
			if (paginateValue < count) {
				paginationMap.put(Constants.ABS_PAGINATION_NEXT, String.valueOf(nextValue));
				paginationMap.put(Constants.ABS_PAGINATION_LAST, String.valueOf(count));
			}
			request.setAttribute("sizeResult", paginationMap);
			request.setAttribute("totalCount", sizeResult);
		} else if ((abstractsizeResult != null) && (abstractsizeResult.size() > 1)) {
			articleId = subscriptionContent.getArticleId();
			int previousIndex = abstractsizeResult.indexOf(Integer.parseInt(articleId)) - 1;
			if (previousIndex >= 0) {
				int previousArticleIdValue = abstractsizeResult.get(previousIndex);
				int firstArticleIdValue = abstractsizeResult.get(0);
				paginationMap.put(Constants.ABS_PAGINATION_FIRST, String.valueOf(firstArticleIdValue));
				paginationMap.put(Constants.ABS_PAGINATION_PREVIOUS, String.valueOf(previousArticleIdValue));
			}
			int nextIndex = abstractsizeResult.indexOf(Integer.parseInt(articleId)) + 1;
			if (nextIndex < abstractsizeResult.size()) {
				int nextArticleIdValue = abstractsizeResult.get(nextIndex);
				int lastArticleIdValue = abstractsizeResult.get(abstractsizeResult.size() - 1);
				paginationMap.put(Constants.ABS_PAGINATION_NEXT, String.valueOf(nextArticleIdValue));
				paginationMap.put(Constants.ABS_PAGINATION_LAST, String.valueOf(lastArticleIdValue));
			}
			request.setAttribute("sizeResult", paginationMap);
			request.setAttribute("totalCount", sizeResult);
		}
		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		request.setAttribute("sortType", sortBy);
		request.setAttribute("totalCount", sizeResult);
		return SUCCESS;
	}
	
	public String abstractArticle() {
		HttpServletRequest request = getRequest();
		String serverName = request.getServerName();
		//String result = request.getParameter("jCode").trim();
		String result = request.getParameter("jCode");

		if (StringUtils.isBlank(result)) {
		    log.error("jCode parameter is missing in request");
		    return INPUT; // or redirect safely
		}

		result = result.trim();

		String journalCode = result.split("/")[0];
		request.setAttribute("jCode", journalCode);
		String art_volume = "";
		if (StringUtils.isNotEmpty(request.getParameter("art_volume"))) {
			art_volume = request.getParameter("art_volume");
		}
		String art_issue = "";
		if (StringUtils.isNotEmpty(request.getParameter("art_issue"))) {
			art_issue = request.getParameter("art_issue");
		}
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		journalId = journalDetails.getJournalId();
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);
		List<LabelValue> volumeList = journalService.fetchVolumeList(journalId);
		List<Integer> volumeLabel = new ArrayList<Integer>();
		List<Integer> volumeYear = new ArrayList<Integer>();
		List<Issue> issueList = new ArrayList<Issue>();
		Map<Issue, List<Issue>> volIssueList = new LinkedHashMap<>();
	    volumeLabel = volumeList.stream().map(i -> Integer.parseInt(i.getLabel())).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
		volumeYear = volumeList.stream().map(i -> Integer.parseInt(i.getValue())).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
		Integer yearValue = 0;
		for (Integer a : volumeLabel) {
			issueList = journalService.getIssueDetails(journalId, a.toString());
			Issue forVol = new Issue();
			Integer year = volumeYear.get(yearValue++);
			forVol.setVolumeNumber(a.toString());
			forVol.setYear(year.toString());
			if (StringUtils.isNotEmpty(art_volume) && art_volume.equals(a.toString())) {
				request.setAttribute("volYear", year);
			}
			volIssueList.put(forVol, issueList);
		}
		Issue issueDetails = null;
		if (StringUtils.isNotEmpty(request.getParameter("art_volume"))) {
			LabelValue jrnDetails = journalService.getChangedJournalIdByCode(request.getParameter("jCode").trim());
			issueDetails = journalService.getIssueDetailByJournalVolumeIssue(Long.valueOf(jrnDetails.getLabel()), art_volume, art_issue);
			request.setAttribute("issueDetails", issueDetails);
		}
		request.setAttribute("volIssue", volIssueList);
		request.setAttribute("volumeList", volumeLabel);
		request.setAttribute("issueList", issueList);

		List<Editor> editorsList = journalService.getAllEditors(journalCode);
		request.setAttribute("editorsList", editorsList);

		return SUCCESS;
	}
	@Action(value = "fullHtmlText", results = {@Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"),	@Result(name = SUCCESS, type = FREEMARKER, location = "ftl/journal/fullHtmlText.ftl") })
	public String fullHtmlText() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		subscriptionContent = new SubscriptionContent();
		String journalCode= request.getParameter("jCode");
		String articleId= request.getParameter("articleId");
		Article articleDetails=contentBrowseService.getArticleDetails(Long.parseLong(articleId)); 
		Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(Long.parseLong(articleId));
		String templatePath = getTemplatePath();
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
		secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("journals");
		secureCommonPath.append(FILE_SEP).append(journalCode).append(FILE_SEP).append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber()).append(FILE_SEP).append(articleDetails.getFolderName()).append(FILE_SEP).append("fulltext").append(FILE_SEP);
		secureCommonPath.append(articleDetails.getFileNamePrefix()).append(".html");
		String chapterFullTextData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
		request.setAttribute("articleFullTextData", chapterFullTextData);

		return SUCCESS;
	}
	
	public String downloadsuplementryFIle() throws IOException {
		log.debug("Inside downloadsuplementryFIle............");

		HttpServletRequest request = getRequest();
		HttpServletResponse responseObject = getResponse();
		setContentType("application/pdf");
		StringBuilder pathUrl = new StringBuilder();

		String fileOriginalName = request.getParameter("fileOriginalName");
		String articleId = request.getParameter("articleId");
		String jCode = request.getParameter("jCode");
		String jid = request.getParameter("jid");

		StringBuilder supplementarySecureCommonPaths = new StringBuilder();
		Article articleDetails = contentBrowseService.getArticleDetails(Long.parseLong(articleId));
		Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(Long.parseLong(articleId));

		supplementarySecureCommonPaths.append(FILE_SEP).append(getPublisherCode()).append(FILE_SEP)
				.append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("journals");
		supplementarySecureCommonPaths.append(FILE_SEP).append(jCode).append(FILE_SEP)
				.append(articleVolumeIssue.getVolumeNumber()).append(FILE_SEP).append(articleVolumeIssue.getNumber())
				.append(FILE_SEP).append(articleDetails.getFolderName()).append(FILE_SEP).append("supp")
				.append(FILE_SEP);
		supplementarySecureCommonPaths.append(fileOriginalName);

		// For Downloading SupplementaryFile
		this.downloadSupplementaryFile(supplementarySecureCommonPaths, fileOriginalName);

		int keyLength = 128;

		String filePath = tempFilePathLocation + FILE_SEP + "supplementaryFile";

		pathUrl.append(filePath + FILE_SEP + fileOriginalName);

		File file = new File(pathUrl.toString());
		OutputStream out = null;
		try {
			if (file.exists()) {
				inputStream = new FileInputStream(file);
				out = responseObject.getOutputStream();
				responseObject.setHeader("Content-Disposition", "attachment;filename=" + fileOriginalName);
				out = responseObject.getOutputStream();
				byte[] buffer = new byte[1024];
				int bytesRead = 0;
				while ((bytesRead = inputStream.read(buffer)) != -1) {
					out.write(buffer, 0, bytesRead);
				}
			}
		} catch (Exception e) {
			log.debug("" + e.getMessage());

		} finally {
			if (out != null) {
				out.flush();
			}
		}

		return SUCCESS;

	}
	
	public String downloadSupplementaryFile(StringBuilder supplementarySecureCommonPaths, String fileOriginalName) throws FileNotFoundException, IOException {
		StringBuilder pathUrl = new StringBuilder();

		String filePath = tempFilePathLocation + FILE_SEP + "supplementaryFile";
		final int arraySize = 8192;

		String directoryName = filePath;
		File directory = new File(directoryName);
		if (directory.exists()) {
			FileUtils.cleanDirectory(directory);
			FileUtils.forceDelete(directory); // delete directory
			FileUtils.forceMkdir(directory); // create directory
		} else {
			FileUtils.forceMkdir(directory); // create directory
		}
		pathUrl.append(directoryName + FILE_SEP + fileOriginalName);
		File file = new File(pathUrl.toString());
		try (OutputStream bos = new FileOutputStream(file);) {

			String templatePath = getTemplatePath();
			InputStream stream = ScholarStorBookResourceAccessUtil.getsupplementaryFile(templatePath,
					supplementarySecureCommonPaths.toString(), getUseAWSS3(), getS3Detail());
			int bytesRead;
			byte[] buffer = new byte[arraySize];

			while ((bytesRead = stream.read(buffer, 0, arraySize)) != -1) {
				bos.write(buffer, 0, bytesRead);
			}

		} catch (Exception e) {
			log.debug(e.getMessage());
		}
		return SUCCESS;

	}
	
	public List<SearchResultFacet> getDocumentTypeFacetList() {
		return documentTypeFacetList;
	}

	public void setDocumentTypeFacetList(List<SearchResultFacet> documentTypeFacetList) {
		this.documentTypeFacetList = documentTypeFacetList;
	}

	public List<SearchResultFacet> getBookTypeFacetList() {
		return bookTypeFacetList;
	}

	public void setBookTypeFacetList(List<SearchResultFacet> bookTypeFacetList) {
		this.bookTypeFacetList = bookTypeFacetList;
	}

	public List<SearchResultFacet> getSubjectCategoryFacetList() {
		return subjectCategoryFacetList;
	}

	public void setSubjectCategoryFacetList(List<SearchResultFacet> subjectCategoryFacetList) {
		this.subjectCategoryFacetList = subjectCategoryFacetList;
	}

	public List<SearchResultFacet> getSubjectFacetList() {
		return subjectFacetList;
	}

	public void setSubjectFacetList(List<SearchResultFacet> subjectFacetList) {
		this.subjectFacetList = subjectFacetList;
	}

	public List<SearchResultFacet> getAuthorFacetList() {
		return authorFacetList;
	}

	public void setAuthorFacetList(List<SearchResultFacet> authorFacetList) {
		this.authorFacetList = authorFacetList;
	}

	public List<SearchResultFacet> getPubYearFacetList() {
		return pubYearFacetList;
	}

	public void setPubYearFacetList(List<SearchResultFacet> pubYearFacetList) {
		this.pubYearFacetList = pubYearFacetList;
	}

	public String getUseAWSS3() {
		return useAWSS3;
	}

	public void setUseAWSS3(String useAWSS3) {
		this.useAWSS3 = useAWSS3;
	}

	public String getS3BucketName() {
		return s3BucketName;
	}

	public void setS3BucketName(String s3BucketName) {
		this.s3BucketName = s3BucketName;
	}

	public String getS3AccessKey() {
		return s3AccessKey;
	}

	public void setS3AccessKey(String s3AccessKey) {
		this.s3AccessKey = s3AccessKey;
	}

	public String getS3SecretKey() {
		return s3SecretKey;
	}

	public void setS3SecretKey(String s3SecretKey) {
		this.s3SecretKey = s3SecretKey;
	}

	public String getS3Region() {
		return s3Region;
	}

	public void setS3Region(String s3Region) {
		this.s3Region = s3Region;
	}

	public String getCloudfrontURL() {
		return cloudfrontURL;
	}

	public void setCloudfrontURL(String cludfrontURL) {
		this.cloudfrontURL = cludfrontURL;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public S3Detail getS3Detail() {
		return new S3Detail(s3BucketName, s3AccessKey, s3SecretKey, s3Region, cloudfrontURL);
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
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

}
