package com.mps.common.webapp.action;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.model.User;
import com.mps.common.service.ISubscriptionService;
import com.mps.common.webapp.util.S3Detail;
import com.mps.journal.model.Subscription;
import com.mps.journal.service.JournalService;

public class SunPharmaSubscriptionAction extends BaseAction {
	private static final long serialVersionUID = -6214871176798856066L;
	
	private static final Logger log = LogManager.getLogger(SunPharmaSubscriptionAction.class);

	@Autowired
	private JournalService journalService;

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
		
	private static Map<String, List<SearchResultFacet>> cacheDocumentTypeFacetMap = new HashMap<>();
	private static Map<String, List<SearchResultFacet>> cachedBookTypeFacetMap = new HashMap<>();
	private static Map<String, List<SearchResultFacet>> cachedSubjectCategoryFacetMap = new HashMap<>();
	private static Map<String, List<SearchResultFacet>> cachedSubjectFacetMap = new HashMap<>();
	private static Map<String, List<SearchResultFacet>> cachedAuthorFacetMap = new HashMap<>();
	private static Map<String, List<SearchResultFacet>> cachedPubYearFacetMap = new HashMap<>();
	private static Map<String, List<SubscriptionContent>> cacheSubscriptionContentListMap = new HashMap<>();	
    private static Map<String, Long> cacheTimestampMap = new HashMap<>();
    private static final long CACHE_DURATION = TimeUnit.HOURS.toMillis(24);
    String cacheKey;	
	 private static long cacheTimestamp = 0;
	 long currentTime = System.currentTimeMillis();
	 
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

	@Action(value = "mySubscribedContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/subscribedContent.ftl") })
	public String subscriptionContent() {
		HttpServletRequest request = getRequest();
		String urlPath=request.getRequestURL().toString();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		subscriptionContent = new SubscriptionContent();
		int paginateValue = 1;
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;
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
			//request.setAttribute("user", sto.getUser());
		/*	if (sto.getInstitutes() != null) {
				//subscriptionContent.setUserId(sto.getUser().getUserId());
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				subscriptionContent.setUserType(sto.getUser().getCustomerType());
				request.setAttribute("institute", sto.getInstitutes());
				request.setAttribute("customerType", sto.getUser().getCustomerType());

			} else {
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
			}
		}*/
		//JAYPEE-1658  
			if (sto.getInstitutes() != null && sto.getUser()==null ) {
				request.setAttribute("user","null");
				//subscriptionContent.setUserId(sto.getUser().getUserId());
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				subscriptionContent.setUserType("JAYPEE");
				request.setAttribute("institute", sto.getInstitutes());
				request.setAttribute("customerType", "JAYPEE");
				cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();

			}else if (sto.getInstitutes() != null && sto.getUser() != null) {
				request.setAttribute("user", sto.getUser());
				//subscriptionContent.setUserId(sto.getUser().getUserId());
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				subscriptionContent.setUserType(sto.getUser().getCustomerType());
				request.setAttribute("institute", sto.getInstitutes());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
				cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();

			} else {
				request.setAttribute("user", sto.getUser());
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				subscriptionContent.setUserType("JAYPEE");
				request.setAttribute("institute", sto.getInstitutes());
				request.setAttribute("customerType", "JAYPEE");
				cacheKey="user:"+sto.getUser().getUserId();
			}
		}
		subscriptionContent.setStartCount(startCount);
		subscriptionContent.setEndCount(numberResult);
		subscriptionContent.setPublisherCode(getPublisherCode());
		//List<SubscriptionContent> subscriptionContentList = ISubscriptionService.getSubscriptionContent(sto,subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
		List<SubscriptionContent> subscriptionContentList;
	   if (urlPath.contains("subscribedContentBrowse") || urlPath.contains("mySubscribedContentBrowse")) {
				 subscriptionContentList =ISubscriptionService.getSubscriptionContent(sto,subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
	        } else {
	            if (!cacheSubscriptionContentListMap.containsKey(cacheKey) || 
	                (currentTime - cacheTimestampMap.getOrDefault(cacheKey, 0L)) > CACHE_DURATION) {	                
	   			    subscriptionContentList =ISubscriptionService.getSubscriptionContent(sto,subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
	   			    cacheSubscriptionContentListMap.put(cacheKey, subscriptionContentList);
	                cacheTimestampMap.put(cacheKey, currentTime);
	            } else {
	            	subscriptionContentList = cacheSubscriptionContentListMap.get(cacheKey);
	            }
	        }
		 
		SearchResultFacet facetObject;
		loadfactedata(request, subscriptionContentList, subscriptionContent, "N");
		setSearchResult(subscriptionContentList);
		/*int sizeResult = ISubscriptionService.getSubscriptionContentCount(subscriptionContent);
		
		  int loopNumber = Constants.LOOP_INT_10; 
		  if (sizeResult <Constants.LOOP_INT_10) { 
			  loopNumber = sizeResult; 
			  } 
		  int nextValue = paginateValue + Constants.LOOP_INT_1; 
		  Map<String, String> paginationMap = new LinkedHashMap<>(); 
		  if (sizeResult > loopNumber) { int count = (int)Math.ceil((float) sizeResult / loopNumber); 
		  if (count > loopNumber) { 
			  count =loopNumber; 
			  } 
		  for (int i = Constants.LOOP_INT_1; i <= count; i++) {
		  paginationMap.put(String.valueOf(i), String.valueOf(i));
		  } 
		  if (paginateValue< count) {
			  paginationMap.put(Constants.PAGINATION_NEXT,String.valueOf(nextValue));
			  paginationMap.put(Constants.PAGINATION_LAST,String.valueOf(count));
		  }
		  
		  request.setAttribute("sizeResult", paginationMap);
		  request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		  request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		  request.setAttribute("totalCount", sizeResult); } else {
		  request.setAttribute("numberOfResults", Constants.LOOP_INT_10);
		  request.setAttribute("totalCount", sizeResult); }
		 */

		return SUCCESS;
	}

	@Action(value = "mySubscribedContentBrowse", results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/subscribedContent.ftl") })
	public String subscribedContentBrowse() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		subscriptionContent = new SubscriptionContent();
		String sortBy = "";
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			/*
			 * request.setAttribute("user", sto.getUser()); if (sto.getInstitutes() != null)
			 * {
			 * subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).
			 * getInstituteId()));
			 * subscriptionContent.setUserType(sto.getUser().getCustomerType());
			 * request.setAttribute("institute", sto.getInstitutes());
			 * request.setAttribute("customerType", sto.getUser().getCustomerType()); } else
			 * { subscriptionContent.setUserId(sto.getUser().getUserId());
			 * //subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0
			 * ).getInstituteId())); }
			 */
			
			// added  if for JAYPEE-1658
			if (sto.getInstitutes() != null && sto.getUser()==null ) {
				request.setAttribute("user","JAYPEE");
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				request.setAttribute("user", "null");
				subscriptionContent.setUserType("JAYPEE");
				request.setAttribute("institute", sto.getInstitutes());
				//request.setAttribute("customerType", sto.getUser().getCustomerType());
				request.setAttribute("customerType", "JAYPEE");
			} else 	if (sto.getInstitutes() != null) {
				request.setAttribute("user", sto.getUser());
				subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
				subscriptionContent.setUserType(sto.getUser().getCustomerType());
				request.setAttribute("institute", sto.getInstitutes());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			} 
			else {
				request.setAttribute("user", sto.getUser());
				subscriptionContent.setUserId(sto.getUser().getUserId());
				//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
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
		List<SubscriptionContent> subscriptionContentList = ISubscriptionService.getSubscriptionContent(sto, subscriptionContent, getUseAWSS3(), getCloudfrontURL(), getPublisherCode(), sortBy, getS3Detail());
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
				
				 // documentTypeFacetList = searchResp.getDocumentTypeFacet(); 
				//  bookTypeFacetList= searchResp.getBookTypeFacet();
				 // subjectCategoryFacetList =searchResp.getSubjectCategoryFacet(); 
				 // subjectFacetList = searchResp.getSubjectFacet(); 
				// authorFacetList = searchResp.getAuthorFacet();
				 // pubYearFacetList = searchResp.getPubYearFacet();
				 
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
	
	@Action(value = "fetchDocumentTypeCount",			
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/fetchDocumentTypeCount.ftl") })
	public String fetchDocumentTypeCount() throws UnsupportedEncodingException {
		try {
			HttpServletRequest request = getRequest();
			String checkURL = request.getParameter("checkURL");
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");

			subscriptionContent = new SubscriptionContent();
			String sortBy = "";
			if (sto.getUser() != null || sto.getInstitutes() != null) {
				
				// added  if for JAYPEE-1658
				if (sto.getInstitutes() != null && sto.getUser()==null && !sto.getInstitutes().isEmpty() ) {
					request.setAttribute("user","JAYPEE");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					request.setAttribute("user", "null");
					subscriptionContent.setUserType("JAYPEE");
					request.setAttribute("institute", sto.getInstitutes());
					//request.setAttribute("customerType", sto.getUser().getCustomerType());
					request.setAttribute("customerType", "JAYPEE");
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} else 	if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("institute", sto.getInstitutes());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} 
				else {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					cacheKey="user:"+sto.getUser().getUserId();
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
			//documentTypeFacetList = ISubscriptionDao.getDocumentFacet(subscriptionContent);

		      if (checkURL.contains("subscribedContentBrowse") || checkURL.contains("mySubscribedContentBrowse")) {
		    	  documentTypeFacetList = ISubscriptionDao.getDocumentFacet(subscriptionContent);
		        } else {
		            if (!cacheDocumentTypeFacetMap.containsKey(cacheKey) || 
		                (currentTime - cacheTimestampMap.getOrDefault(cacheKey, 0L)) > CACHE_DURATION) {	                
		            	documentTypeFacetList = ISubscriptionDao.getDocumentFacet(subscriptionContent);
		            	cacheDocumentTypeFacetMap.put(cacheKey, documentTypeFacetList);
		                cacheTimestampMap.put(cacheKey, currentTime);
		            } else {
		            	documentTypeFacetList = cacheDocumentTypeFacetMap.get(cacheKey);
		            }
		        }
	
			return SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			return INPUT;
		}
	}
	
	@Action(value = "fetchBookTypeCount",			
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/fetchBookTypeCount.ftl") })
	public String fetchBookTypeCount() throws UnsupportedEncodingException {
		try {
			HttpServletRequest request = getRequest();
			String checkURL = request.getParameter("checkURL");
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			subscriptionContent = new SubscriptionContent();
			String sortBy = "";
			if (sto.getUser() != null || sto.getInstitutes() != null) {			
				// added  if for JAYPEE-1658
				if (sto.getInstitutes() != null && sto.getUser()==null && !sto.getInstitutes().isEmpty() ) {
					request.setAttribute("user","JAYPEE");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					request.setAttribute("user", "null");
					subscriptionContent.setUserType("JAYPEE");
					request.setAttribute("institute", sto.getInstitutes());
					//request.setAttribute("customerType", sto.getUser().getCustomerType());
					request.setAttribute("customerType", "JAYPEE");
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} else 	if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("institute", sto.getInstitutes());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} 
				else {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					cacheKey="user:"+sto.getUser().getUserId();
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
			//bookTypeFacetList = ISubscriptionDao.getBookTypeFacetCount(subscriptionContent);
			
		      if (checkURL.contains("subscribedContentBrowse") || checkURL.contains("mySubscribedContentBrowse")) {
		    	  bookTypeFacetList =ISubscriptionDao.getBookTypeFacetCount(subscriptionContent);
		        } else {
		            if (!cachedBookTypeFacetMap.containsKey(cacheKey) || 
		                (currentTime - cacheTimestampMap.getOrDefault(cacheKey, 0L)) > CACHE_DURATION) {	                
		            	 bookTypeFacetList =ISubscriptionDao.getBookTypeFacetCount(subscriptionContent);
		            	cachedBookTypeFacetMap.put(cacheKey, bookTypeFacetList);
		                cacheTimestampMap.put(cacheKey, currentTime);
		            } else {
		            	bookTypeFacetList = cachedBookTypeFacetMap.get(cacheKey);
		            }
		        }
			return SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			return INPUT;
		}
	}
	
	@Action(value = "fetchPubYearCount",			
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/fetchPubYearCount.ftl") })
	public String fetchPubYearCount() throws UnsupportedEncodingException {
		try {
			HttpServletRequest request = getRequest();
			String checkURL = request.getParameter("checkURL");
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			subscriptionContent = new SubscriptionContent();
			String sortBy = "";
			if (sto.getUser() != null || sto.getInstitutes() != null ) {
				// added  if for JAYPEE-1658
				if (sto.getInstitutes() != null && sto.getUser()==null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user","JAYPEE");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					request.setAttribute("user", "null");
					subscriptionContent.setUserType("JAYPEE");
					request.setAttribute("institute", sto.getInstitutes());
					//request.setAttribute("customerType", sto.getUser().getCustomerType());
					request.setAttribute("customerType", "JAYPEE");
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} else 	if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("institute", sto.getInstitutes());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} 
				else {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					cacheKey="user:"+sto.getUser().getUserId();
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
			//pubYearFacetList = ISubscriptionDao.getYearFacet(subscriptionContent);

			 if (checkURL.contains("subscribedContentBrowse") || checkURL.contains("mySubscribedContentBrowse")) {
				 pubYearFacetList = ISubscriptionDao.getYearFacet(subscriptionContent);
		        } else {
		            if (!cachedPubYearFacetMap.containsKey(cacheKey) || 
		                (currentTime - cacheTimestampMap.getOrDefault(cacheKey, 0L)) > CACHE_DURATION) {	                
		            	pubYearFacetList = ISubscriptionDao.getYearFacet(subscriptionContent);
		            	cachedPubYearFacetMap.put(cacheKey, pubYearFacetList);
		                cacheTimestampMap.put(cacheKey, currentTime);
		            } else {
		            	pubYearFacetList = cachedPubYearFacetMap.get(cacheKey);
		            }
		        }	
			 
			return SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			return INPUT;
		}
	}
	
	@Action(value = "fetchSubjectCategoryCount",			
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/fetchSubjectCategoryCount.ftl") })
	public String fetchSubjectCategoryCount() throws UnsupportedEncodingException {
		try {
			HttpServletRequest request = getRequest();
			String checkURL = request.getParameter("checkURL");
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			subscriptionContent = new SubscriptionContent();
			String sortBy = "";
			if (sto.getUser() != null || sto.getInstitutes() != null) {
				// added  if for JAYPEE-1658
				if (sto.getInstitutes() != null && sto.getUser()==null && !sto.getInstitutes().isEmpty() ) {
					request.setAttribute("user","JAYPEE");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					request.setAttribute("user", "null");
					subscriptionContent.setUserType("JAYPEE");
					request.setAttribute("institute", sto.getInstitutes());
					//request.setAttribute("customerType", sto.getUser().getCustomerType());
					request.setAttribute("customerType", "JAYPEE");
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} else 	if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("institute", sto.getInstitutes());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} 
				else {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					cacheKey="user:"+sto.getUser().getUserId();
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
			//subjectCategoryFacetList = ISubscriptionDao.getSubjectFacet(subscriptionContent);
			
			
			 if (checkURL.contains("subscribedContentBrowse") || checkURL.contains("mySubscribedContentBrowse")) {
				 subjectCategoryFacetList =  ISubscriptionDao.getSubjectFacet(subscriptionContent);
		     } else {
		            if (!cachedSubjectCategoryFacetMap.containsKey(cacheKey) || 
		                (currentTime - cacheTimestampMap.getOrDefault(cacheKey, 0L)) > CACHE_DURATION) {	                
		            	subjectCategoryFacetList =  ISubscriptionDao.getSubjectFacet(subscriptionContent);
		            	cachedSubjectCategoryFacetMap.put(cacheKey, subjectCategoryFacetList);
		                cacheTimestampMap.put(cacheKey, currentTime);
		            } else {
		            	subjectCategoryFacetList = cachedSubjectCategoryFacetMap.get(cacheKey);
		            }
		        }		
			return SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			return INPUT;
		}
	}
	
	@Action(value = "fetchSubjectCount",			
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/fetchSubjectCount.ftl") })
	public String fetchSubjectCount() throws UnsupportedEncodingException {
		try {
			HttpServletRequest request = getRequest();
			String checkURL = request.getParameter("checkURL");
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			subscriptionContent = new SubscriptionContent();
			String sortBy = "";
			if (sto.getUser() != null || sto.getInstitutes() != null) {

				// added  if for JAYPEE-1658
				if (sto.getInstitutes() != null && sto.getUser()==null && !sto.getInstitutes().isEmpty() ) {
					request.setAttribute("user","JAYPEE");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					request.setAttribute("user", "null");
					subscriptionContent.setUserType("JAYPEE");
					request.setAttribute("institute", sto.getInstitutes());
					//request.setAttribute("customerType", sto.getUser().getCustomerType());
					request.setAttribute("customerType", "JAYPEE");
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} else 	if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("institute", sto.getInstitutes());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} 
				else {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					cacheKey="user:"+sto.getUser().getUserId();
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
           // subjectFacetList = ISubscriptionDao.getSpecialityFacet(subscriptionContent);
			
			 if (checkURL.contains("subscribedContentBrowse") || checkURL.contains("mySubscribedContentBrowse")) {
				 subjectFacetList =  ISubscriptionDao.getSpecialityFacet(subscriptionContent);
		     } else {
		            if (!cachedSubjectFacetMap.containsKey(cacheKey) || 
		                (currentTime - cacheTimestampMap.getOrDefault(cacheKey, 0L)) > CACHE_DURATION) {	                
		            	subjectFacetList =  ISubscriptionDao.getSpecialityFacet(subscriptionContent);
		            	cachedSubjectFacetMap.put(cacheKey, subjectFacetList);
		                cacheTimestampMap.put(cacheKey, currentTime);
		            } else {
		            	subjectFacetList = cachedSubjectFacetMap.get(cacheKey);
		            }
		        }
			
			return SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			return INPUT;
		}
	}
	
	
	@Action(value = "fetchAuthorCount",			
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/fetchAuthorCount.ftl") })
	public String fetchAuthorCount() throws UnsupportedEncodingException {
		try {
			HttpServletRequest request = getRequest();
			String checkURL = request.getParameter("checkURL");
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			subscriptionContent = new SubscriptionContent();
			String sortBy = "";
			if (sto.getUser() != null || sto.getInstitutes() != null) {

				// added  if for JAYPEE-1658
				if (sto.getInstitutes() != null && sto.getUser()==null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user","JAYPEE");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					request.setAttribute("user", "null");
					subscriptionContent.setUserType("JAYPEE");
					request.setAttribute("institute", sto.getInstitutes());
					//request.setAttribute("customerType", sto.getUser().getCustomerType());
					request.setAttribute("customerType", "JAYPEE");
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} else 	if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("institute", sto.getInstitutes());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} 
				else {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					cacheKey="user:"+sto.getUser().getUserId();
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
			//authorFacetList =ISubscriptionDao.getAuthorFacet(subscriptionContent);		
			 if (checkURL.contains("subscribedContentBrowse") || checkURL.contains("mySubscribedContentBrowse")) {
				 authorFacetList = ISubscriptionDao.getAuthorFacet(subscriptionContent);
		     } else {
		            if (!cachedAuthorFacetMap.containsKey(cacheKey) || 
		                (currentTime - cacheTimestampMap.getOrDefault(cacheKey, 0L)) > CACHE_DURATION) {	                
		            	authorFacetList = ISubscriptionDao.getAuthorFacet(subscriptionContent);
		            	cachedAuthorFacetMap.put(cacheKey, authorFacetList);
		                cacheTimestampMap.put(cacheKey, currentTime);
		            } else {
		            	authorFacetList = cachedAuthorFacetMap.get(cacheKey);
		            }
		        }

		   
			return SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			return INPUT;
		}
	}
	
	
	@Action(value = "fetchSubscriptionContentCount",			
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/fetchSubscriptionContentCount.ftl") })
	public String fetchSubscriptionContentCount() throws UnsupportedEncodingException {
		try {
			HttpServletRequest request = getRequest();
			String checkURL = request.getParameter("checkURL");
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			subscriptionContent = new SubscriptionContent();
			String sortBy = "";
			if (sto.getUser() != null || sto.getInstitutes() != null) {

				// added  if for JAYPEE-1658
				if (sto.getInstitutes() != null && sto.getUser()==null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user","JAYPEE");
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					request.setAttribute("user", "null");
					subscriptionContent.setUserType("JAYPEE");
					request.setAttribute("institute", sto.getInstitutes());
					//request.setAttribute("customerType", sto.getUser().getCustomerType());
					request.setAttribute("customerType", "JAYPEE");
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} else 	if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					request.setAttribute("institute", sto.getInstitutes());
					request.setAttribute("customerType", sto.getUser().getCustomerType());
					cacheKey="institute:"+sto.getInstitutes().get(0).getInstituteId();
				} 
				else {
					request.setAttribute("user", sto.getUser());
					subscriptionContent.setUserId(sto.getUser().getUserId());
					subscriptionContent.setUserType(sto.getUser().getCustomerType());
					//subscriptionContent.setInstituteId(Long.parseLong(sto.getInstitutes().get(0).getInstituteId()));
					cacheKey="user:"+sto.getUser().getUserId();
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
			int sizeResult = ISubscriptionService.getSubscriptionContentCount(subscriptionContent);
	
				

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
		
			return SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			return INPUT;
		}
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

}
