package com.mps.common.webapp.action;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.jsoup.helper.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.book.service.BookService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.comparator.SearchResultComparator;
import com.mps.common.enums.CustomerType;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.enums.SolrSearchType;
import com.mps.common.model.Editor;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.LabelValue;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.Role;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.model.User;
import com.mps.common.model.UserSavedSearch;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.ISubscriptionService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.service.UserAccountService;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleRefData;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.journal.model.SupplementaryFileInformation;
import com.mps.journal.service.JournalService;


public class SearchAction extends BaseAction {
	private static final long serialVersionUID = -217711286808439323L;
	public static final String ABSTRACTARTICLE = "abstractArticle";
	public static final String JPDABSTRACTARTICLE = "jpdAbstractArticle";

	private static final Logger log = LogManager.getLogger(SearchAction.class);

	@Autowired
	private ContentBrowseService contentBrowseService;
	@Autowired
	private UserAccountService userAccountService;
	@Autowired
	SubjectCategoryService subjectCategoryService;
	
	@Autowired
	private ISubscriptionService ISubscriptionService;
	
	@Value("${jaypeedigital.article.url}")
	private String jaypeedigitalArticleUrl;

	@Resource
	JournalService journalService;

	@Resource
	BookService bookService;

	@Value("${solr.url}")
	private String url;

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;
	
	@Value("${use.aws.s3}")
	private String useAWSS3;
	
	@Value("${cloudfront.url}")
	private String cloudfrontURL;

	private String terms;
	private SearchDTO searchDTO;
	private String journalName;
	private String ajaxResponse;
	private String contentType;
	private String fileName;
	private InputStream inputStream;
	private String redirectionUrl;
	private List<SearchResultDTO> searchResult = new ArrayList<>();
	private List<SearchResultFacet> mainTitleFacetList = new ArrayList<>();
	private List<SearchResultFacet> keyWordFacetList = new ArrayList<>();
	private List<SearchResultFacet> authorFacetList = new ArrayList<>();
	private List<SearchResultFacet> subjectFacetList = new ArrayList<>();
	private List<SearchResultFacet> subjectCategoryFacetList = new ArrayList<>();
	private List<SearchResultFacet> documentTypeFacetList = new ArrayList<>();
	private List<SearchResultFacet> pubYearFacetList = new ArrayList<>();
	private List<SearchResultFacet> bookTypeFacetList = new ArrayList<>();

	public String getTerms() {
		return terms;
	}

	public void setTerms(String terms) {
		this.terms = terms;
	}

	public SearchDTO getSearchDTO() {
		return searchDTO;
	}

	public void setSearchDTO(SearchDTO searchDTO) {
		this.searchDTO = searchDTO;
	}

	public List<SearchResultDTO> getSearchResult() {
		return searchResult;
	}

	public void setSearchResult(List<SearchResultDTO> searchResult) {
		this.searchResult = searchResult;
	}

	public List<SearchResultFacet> getKeyWordFacetList() {
		return keyWordFacetList;
	}

	public void setKeyWordFacetList(List<SearchResultFacet> keyWordFacetList) {
		this.keyWordFacetList = keyWordFacetList;
	}

	public List<SearchResultFacet> getAuthorFacetList() {
		return authorFacetList;
	}

	public void setAuthorFacetList(List<SearchResultFacet> authorFacetList) {
		this.authorFacetList = authorFacetList;
	}

	public List<SearchResultFacet> getSubjectFacetList() {
		return subjectFacetList;
	}

	public void setSubjectFacetList(List<SearchResultFacet> subjectFacetList) {
		this.subjectFacetList = subjectFacetList;
	}

	public List<SearchResultFacet> getSubjectCategoryFacetList() {
		return subjectCategoryFacetList;
	}

	public void setSubjectCategoryFacetList(List<SearchResultFacet> subjectCategoryFacetList) {
		this.subjectCategoryFacetList = subjectCategoryFacetList;
	}

	public List<SearchResultFacet> getMainTitleFacetList() {
		return mainTitleFacetList;
	}

	public void setMainTitleFacetList(List<SearchResultFacet> mainTitleFacetList) {
		this.mainTitleFacetList = mainTitleFacetList;
	}

	public List<SearchResultFacet> getDocumentTypeFacetList() {
		return documentTypeFacetList;
	}

	public void setDocumentTypeFacetList(List<SearchResultFacet> documentTypeFacetList) {
		this.documentTypeFacetList = documentTypeFacetList;
	}

	public List<SearchResultFacet> getPubYearFacetList() {
		return pubYearFacetList;
	}

	public void setPubYearFacetList(List<SearchResultFacet> pubYearFacetList) {
		this.pubYearFacetList = pubYearFacetList;
	}

	public List<SearchResultFacet> getBookTypeFacetList() {
		return bookTypeFacetList;
	}

	public void setBookTypeFacetList(List<SearchResultFacet> bookTypeFacetList) {
		this.bookTypeFacetList = bookTypeFacetList;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "searchAction", interceptorRefs = { @InterceptorRef("searchAnalytics") }, results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl"),@Result(name = ABSTRACTARTICLE, type = FREEMARKER, location = "ftl/journal/abstractArticle.ftl"),@Result(name = JPDABSTRACTARTICLE, type = FREEMARKER, location = "ftl/journal/abstractArticle.ftl"), @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl") })
	public String search() throws UnsupportedEncodingException {

		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<String> subscribedJournalsList = new ArrayList<String>();
		int paginateValue = 1;
		searchDTO = new SearchDTO();
		String journalCode = request.getParameter("jCode");
		request.getSession().setAttribute("jCode", journalCode);
		String bookCode = request.getParameter("bCode");
		fetchCommonDetails(request, journalCode);
		String journalFlag = request.getParameter("journalFlag");
		String searchTypeFlag = request.getParameter("searchTypeFlag");
		request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);
		
		//Set Flag on JPD Abstract page 
		String flag = "";
		flag = request.getParameter("flag");
		request.setAttribute("flag", flag);
		String abstractArticle = "";
		String jpdAbstractArticle = "";
		if(flag!=null && (flag.equalsIgnoreCase("jpdAbstractArticle"))) {
			jpdAbstractArticle = "jpdAbstractArticle";
			request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
		}else {
			if(flag!=null && (flag.equalsIgnoreCase("abstractArticle"))) {
				abstractArticle = "abstractArticle";
				request.setAttribute("abstractArticle", abstractArticle);
			}
		}
		
		if (StringUtils.isNotEmpty(request.getParameter("abstractArticle"))) {
			abstractArticle = request.getParameter("abstractArticle");
			request.setAttribute("abstractArticle", abstractArticle);
			flag = "abstractArticle";
			request.setAttribute("flag", flag);
		}else {
			if (StringUtils.isNotEmpty(request.getParameter("jpdAbstractArticle"))) {
				jpdAbstractArticle = request.getParameter("jpdAbstractArticle");
				request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
				flag = "jpdAbstractArticle";
				request.setAttribute("flag", flag);
				}
		}
		String redirectUrl = "/browseJournal/" + journalCode;
		if (StringUtils.isNoneEmpty(jpdAbstractArticle)) {
			if (sto == null || sto.getUser() == null && sto.getInstitutes().isEmpty() && !sto.isReferrelVal()) {
				try {
					response.sendRedirect(redirectUrl);
					return redirectUrl;
				} catch (IOException e) {
					getLogger().debug("user is null" + e.getMessage());
				}
			}
		}
		if (StringUtils.isNotBlank(request.getParameter("id"))) {
			searchDTO.setId(request.getParameter("id"));
			request.setAttribute("id", request.getParameter("id"));
		}
		
		if (StringUtils.isNotBlank(journalCode) && journalCode.equalsIgnoreCase("journalAll")) {
			journalFlag = journalCode;
		}
		if (StringUtils.isNotBlank(journalFlag) && journalFlag.equalsIgnoreCase("journalAll")) {
			request.setAttribute("journalFlag", journalFlag);
		}
		String documentType = "";
		String searchType = "";
		if (request.getParameter("key") != null) {
			searchType = request.getParameter("key");
		}
		String searchTerm = "";
		String encodedSearchTerm = "";
//		if (StringUtils.isNotEmpty(request.getParameter("searchTerm"))) {
//			try {
//				encodedSearchTerm = StringEscapeUtils.escapeHtml4(request.getParameter("searchTerm"));
//				searchTerm = URLDecoder.decode(request.getParameter("searchTerm"), Constants.DEFAULT_CHARSET);
//			} catch (UnsupportedEncodingException e) {
//				log.debug("Class: searchAction   Method: searchAction()" + e);
//			}
//		}
		if (StringUtils.isNotEmpty(request.getParameter("searchTerm"))) {
	        try {
	            String rawSearchTerm = request.getParameter("searchTerm");
	            
	            
	            searchTerm = URLDecoder.decode(rawSearchTerm, Constants.DEFAULT_CHARSET);
	            
	            
	            if (!searchTerm.matches("^[a-zA-Z0-9\\s\\-,.]+$")) {
	                // Invalid input: Log, reject, and redirect or show error
	                log.warn("Invalid search term detected: " + searchTerm + " (possible spam/injection)");
	                request.setAttribute("errorMessage", "Invalid search term. Only letters, numbers, spaces, hyphens, commas, and periods are allowed.");
	                return INPUT;  
	            }
	            
	            
	            if (searchTerm.length() > 200) {
	                request.setAttribute("errorMessage", "Search term is too long. Maximum 200 characters allowed.");
	                return INPUT;
	            }
	            
	           
	            encodedSearchTerm = StringEscapeUtils.escapeHtml4(searchTerm);
	            
	        } catch (UnsupportedEncodingException e) {
	            log.debug("Class: searchAction Method: searchAction()" + e);
	            return INPUT;  // Handle error gracefully
	        }
	    }
		
		String sortType = request.getParameter("sortType");
		if ("author".equals(searchType)) {
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchTerm);
			searchDTO.setKeywordOpt("authors");
			searchDTO.setSearchOpt("phrasearticle");
			searchDTO.setSearchType(SolrSearchType.AUTHOR.name());
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		} else if ("keyword".equals(searchType)) {
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchTerm);
			searchDTO.setKeywordOpt("keywords");
			searchDTO.setSearchOpt("phrasearticle");
			searchDTO.setSearchType(SolrSearchType.KEYWORD.name());
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		} else if ("pubYear".equals(searchType)) {
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchTerm);
			searchDTO.setKeywordOpt("pubYear");
			searchDTO.setSearchOpt("phrasearticle");
			searchDTO.setSearchType(SolrSearchType.PUBYEAR.name());
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		}

		else if ("documentType".equals(searchType)) {
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchTerm);
			searchDTO.setKeywordOpt("documentType");
			searchDTO.setSearchOpt("phrasearticle");
			searchDTO.setSearchType(SolrSearchType.DOCUMENTTYPE.name());
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		}

		else if ("speciality".equals(searchType)) {
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchTerm);
			searchDTO.setKeywordOpt("speciality");
			searchDTO.setSearchOpt("phrasearticle");
			searchDTO.setSearchType(SolrSearchType.SUBJECTCATEGORY.name());
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		}

		else if ("subject".equals(searchType)) {
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchTerm);
			searchDTO.setKeywordOpt("subject");
			searchDTO.setSearchOpt("phrasearticle");
			searchDTO.setSearchType(SolrSearchType.SUBJECT.name());
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		}

		else {
			searchDTO.setSearchKey(searchTerm);
			searchDTO.setUrl(url);
			if(StringUtils.isNoneEmpty(searchTerm) && !(StringUtils.isNoneEmpty(searchDTO.getId()))) {				
			searchDTO.setSearchType(SolrSearchType.SIMPLE.name());
			}else {
				searchDTO.setSearchType(SolrSearchType.ADVANCED.name());
			}
			searchDTO.setSearchOpt(" ");
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			
			if(StringUtils.isNoneEmpty(searchDTO.getId()) && StringUtils.isNoneEmpty(abstractArticle) && StringUtils.isNoneEmpty(jpdAbstractArticle)){
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT_ONE);
			}else {
				searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
			}
			
		
			if (StringUtils.isNotBlank(request.getParameter("docType"))) {
				String docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
				docType = docType.replaceAll("\\s+", "");
				searchDTO.setDocumentType(docType);
				request.setAttribute("docType", docType);
			}
			
			/*this.getUserInstSubscritions(sto,subscribedJournalsList, request) ;*/
			if (sto!=null && sto.getUser() != null) {
				Set<Role> roles = sto.getUser().getRoles();
				if (CollectionUtils.isNotEmpty(roles)) {
					for (Role role : roles) {
						if (Constants.READER_ROLE.equals(role.getRoleCode())) {
							subscribedJournalsList = journalService.getJournalSubscriptionList(sto.getUser().getUserId());
							break;
						}
						else if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
				           subscribedJournalsList=journalService.getJournalUserSubscriptionList(sto.getUser().getUserId());
				           if(subscribedJournalsList != null && subscribedJournalsList.size() > 0) {
				           request.setAttribute("instUser", "true");
				          }
				       
			             }  
					}
				}
			}
	
			if (sto != null && sto.getUser() != null) {
				if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))
			{
				searchDTO.setCiplaGroup(Constants.ENDOCRINE);
			}
			else if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())){
				searchDTO.setCiplaGroup(Constants.ENTPHARMA);
			}			
			else if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())){
				searchDTO.setCiplaGroup(Constants.ORGANSPHARMA); 
			}
			else if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())){
				searchDTO.setCiplaGroup(Constants.ORTHOSEARCH); 
			}
			else if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())){
				searchDTO.setCiplaGroup(Constants.IMEDOCRINE); 
			}
			else if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())){
				searchDTO.setCiplaGroup(Constants.OBGYNCRINE); 
			}	
			
				request.setAttribute("user",sto.getUser());	
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			}
			
			else if(sto != null && (sto.getUser()!= null) ) {
				Set<Role> roles = sto.getUser().getRoles();
				if (CollectionUtils.isEmpty(roles)) {
					for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
				request.setAttribute("user",sto.getUser());	
			}
				}
				}
			}else if(!sto.getInstitutes().isEmpty()) {
				request.setAttribute("institute", sto.getInstitutes());
				
			}

			if (StringUtils.isNotBlank(searchTypeFlag) && !searchTypeFlag.equalsIgnoreCase("all")) {
				documentType = StringEscapeUtils.escapeHtml4(searchTypeFlag.trim());
				if (searchTypeFlag.equalsIgnoreCase("Case")) {
					searchTypeFlag = "Bookcase";
				}

				searchDTO.setDocumentType(searchTypeFlag);
				request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(searchTypeFlag.trim()));
			}
			else if (StringUtils.isNotEmpty(journalFlag) || (StringUtils.isNotEmpty(searchTypeFlag) && searchTypeFlag.equalsIgnoreCase("Journal"))) {
				searchDTO.setDocumentType("Article");
				request.setAttribute("documentType", "Article");
			} else {
				searchDTO.setDocumentCode(journalCode);
			}
		}
		if (StringUtils.isNotEmpty(bookCode)) {
			searchDTO.setDocumentCode(bookCode);
		}

		//Temporary setting the status
		if ("no".equals(getEnvironmentTypeStaging())) {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_LIVE);
		} else {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_STAGING);
		}
		//	searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_STAGING);
		if (CollectionUtils.isNotEmpty(getSearchResult())) {
			getSearchResult().clear();
		}

		SearchResultResponse searchResponse = contentBrowseService.getSearchResult(request, searchDTO, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		setSearchResult(searchResponse.getRes());
		
		searchResult.forEach(a -> {
			if (a.getArticleId() != null) {
				List<SubscriptionContent> pubMets = ISubscriptionService
						.getPubMetCitationTypeAndLogo(a.getArticleId().toString());
				List<SupplementaryFileInformation> suppFileinfoList =  contentBrowseService.getArticleSuppFileInformation(a.getArticleId());
				Map<String, String> pubMetLogo = new LinkedHashMap<>();
				String pubMetRedirectionUrl = null;
				if (pubMets != null) {
					for (SubscriptionContent pubMet : pubMets) {

						if ((pubMet.getPubCitationLogo() != null && !pubMet.getPubCitationLogo().isEmpty())
								&& (pubMet.getPubCitationType() != null && !pubMet.getPubCitationType().isEmpty())) {
							String logo = ScholarStorResourceAccessUtil.getpubMetLogoUrl(pubMet.getPubCitationLogo(),
									pubMet.getPubCitationType(), getPublisherCode(), useAWSS3, cloudfrontURL);

							if(pubMet.getPubCitationCode() !=null && !pubMet.getPubCitationCode().isEmpty() ) {
								pubMetRedirectionUrl = pubMet.getPubBaseUrl()+ pubMet.getPubCitationCode();
								}else {
									pubMetRedirectionUrl = pubMet.getPubBaseUrl()+ pubMet.getPubCitationId();
								}
							pubMetLogo.put(logo, pubMetRedirectionUrl);
						}
					}
					a.setPubCitationLogoUrls(pubMetLogo);
				}
				
				StringBuilder supplementarySecureCommonPaths = new StringBuilder();
				Article articleDetails = contentBrowseService.getArticleDetails(a.getArticleId());
				Issue articleVolumeIssue = journalService.getArticleVolumeIssueByArticleId(a.getArticleId());
				
				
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
		
		
		List<SearchResultFacet> searchFacetList;

		//	List<SearchResultFacet> searchFacteList = searchResponse.getKeywordFacet();
		//java.util.Iterator<SearchResultFacet> searchFacteiterator = searchFacteList.iterator();
		/*if ("keyword".equals(searchType)) {
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().equalsIgnoreCase(searchTerm)) {
					searchFacteiterator.remove();
					break;
				}
			}
		}*/
		if ("author".equals(searchType)) {
			searchFacetList = searchResponse.getAuthorFacet();
			java.util.Iterator<SearchResultFacet> searchFacteiterator = searchFacetList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchTerm.trim())) {
					searchFacteiterator.remove();
					break;
				}
			}
		}

		String[] documentTypeArray = documentType.split(",");
		List<SearchResultFacet> searchDocumentFacteList = searchResponse.getDocumentTypeFacet();
		for (String keys : documentTypeArray) {
			if (StringUtils.isNotBlank(keys.trim())) {
				searchDocumentFacteList.clear();
				break;
			}
		}

		List<SearchResultFacet> documetTypeFacet = searchResponse.getDocumentTypeFacet();

		Iterator<SearchResultFacet> documetTypeFacetIterator = documetTypeFacet.iterator();
		while (documetTypeFacetIterator.hasNext()) {
			SearchResultFacet searchFacet = documetTypeFacetIterator.next();
			if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase("VideoAtlas")) {
				searchFacet.setFacetDisplayValue(Constants.INFO_TYPE_VIDEOATLAS);
			}

		}

		Collections.sort(searchResponse.getAuthorFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getDocumentTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getBookTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getSubjectCategoryFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getSubjectFacet(), new SearchResultComparator());
		//setKeyWordFacetList(searchResponse.getKeywordFacet());
		Comparator<SearchResultFacet> pubYear = Collections.reverseOrder(new SearchResultComparator());
		Collections.sort(searchResponse.getPubYearFacet(), pubYear);
		setAuthorFacetList(searchResponse.getAuthorFacet());
		setMainTitleFacetList(searchResponse.getMainTitleFacet());
		setSubjectFacetList(searchResponse.getSubjectFacet());
		setDocumentTypeFacetList(searchResponse.getDocumentTypeFacet());
		setSubjectCategoryFacetList((searchResponse.getSubjectCategoryFacet()));
		setBookTypeFacetList(searchResponse.getBookTypeFacet());
		setPubYearFacetList(searchResponse.getPubYearFacet());
		int sizeResult = searchResponse.getNumFound();
		request.setAttribute("journalSearch", journalName);
		int loopNumber=0;
		if(StringUtils.isNoneEmpty(searchDTO.getId()) && StringUtils.isNoneEmpty(abstractArticle) && StringUtils.isNoneEmpty(jpdAbstractArticle)){
		   loopNumber = Constants.LOOP_INT_1;
		   request.setAttribute("numberResult", Constants.LOOP_INT_1);
		if (sizeResult < Constants.LOOP_INT_1) {
			loopNumber = sizeResult;
			
		}
		}else {
			   loopNumber = Constants.LOOP_INT_10;
			if (sizeResult < Constants.LOOP_INT_10) {
				loopNumber = sizeResult;
			}
		}
			
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > loopNumber) {
			int count = (int) Math.ceil((float) sizeResult / loopNumber);
			if (count > loopNumber) {
				count = loopNumber;
			} 
			if(!StringUtils.isNoneEmpty(abstractArticle) && (!StringUtils.isNoneEmpty(jpdAbstractArticle))) {
				for (int i = Constants.LOOP_INT_1; i <= count; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}
				if (paginateValue < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
			}else {
				
				if (paginateValue < count) {
					paginationMap.put(Constants.ABS_PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.ABS_PAGINATION_LAST, String.valueOf(count));
				}
			}
			
			request.setAttribute("sizeResult", paginationMap);
		}
		// for abstractArticle size 1 pagination
		else if (StringUtils.isNoneEmpty(searchDTO.getId())) {
			int count = (int) Math.ceil((float) sizeResult / loopNumber);
			if (count > loopNumber) {
				count = loopNumber;
			} 
			 if (paginateValue <= count  ) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
			 }
			request.setAttribute("sizeResult", paginationMap);
		}

		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		request.setAttribute("lastArticleNumber", loopNumber);
		request.setAttribute("articleSize", sizeResult);
		request.setAttribute("articleSize", sizeResult);
		request.setAttribute("jCode", journalCode);
		request.setAttribute("bCode", bookCode);
		if (searchType.equals("author")) {
			request.setAttribute("author", searchTerm);
		} else if (searchType.equals("keyword")) {
			request.setAttribute("keyword", searchTerm);
		} else {
			request.setAttribute("searchValue", encodedSearchTerm);
		}
		/*fetchCommonData(request)*/;
		request.setAttribute("sortType", sortType);
		// check its a journal code available or not if available then check domain name and journal code Association
		if(!((journalCode != null && journalCode.equalsIgnoreCase("all") )|| (journalCode != null && journalCode.equalsIgnoreCase("journalAll")))) {
		if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {
			String url = request.getServerName();
			if( !( (url.contains("sunrisegenxlibrary") || url.contains("entdigitallibrary") || url.contains("respiratorydigitallibrary") || url.contains("digitallibrary") || url.contains("physicianlibrary") || url.contains("ortholibrary") || url.contains("obgynhub") || url.contains("jaypeedigital") ))){
					if (StringUtils.isNoneBlank(journalService.getJournalDomainDetail(journalCode, url, sto)) || journalCode.equalsIgnoreCase("all") ) {
						if(StringUtils.isNoneEmpty(abstractArticle)) {
							abstractArticle();
							request.setAttribute("abstractArticle", abstractArticle);
							return ABSTRACTARTICLE;
						}else {
							if(StringUtils.isNoneEmpty(jpdAbstractArticle)) {
								abstractArticle();
								request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
								return JPDABSTRACTARTICLE;
							}
						}
						return SUCCESS;
					}else {
						try {
							response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
						} catch (IOException e) {
							getLogger().debug("Search Action : Journal Code Not Available Exception:==>"+e.getMessage());
						}
						return null;
					}
				} 
			}
		}
		if(StringUtils.isNoneEmpty(abstractArticle)) {
			abstractArticle();
			request.setAttribute("abstractArticle", abstractArticle);
			return ABSTRACTARTICLE;
		}else {
			if(StringUtils.isNoneEmpty(jpdAbstractArticle)) {
				abstractArticle();
				request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
				return JPDABSTRACTARTICLE;
			}
		}
		
		return SUCCESS;
	}

	@Action(value = "advSearchAction", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/advSearch.ftl"), @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl") })
	public String advSearch() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);//added sto for sunpharma specific
		List<String> subscribedJournalsList = new ArrayList<String>();
		String journalCode = request.getParameter("jCode");
		request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);
		String journalFlag = request.getParameter("journalFlag");
		if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
			request.setAttribute("journalFlag", journalFlag);
		}
		fetchCommonDetails(request, journalCode);
		/*fetchCommonData(request);*/

		//set sto in request
	
		if (sto != null && sto.getUser() != null) {
		  if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				request.setAttribute("customerType", sto.getUser().getCustomerType());
				List<SubjectCategoryData> subjectList = subjectCategoryService.getSunPharmaSubjectCategories(false, Constants.INFO_TYPE_BOOK, sto);
				getRequest().setAttribute("subjectList", subjectList);
				request.setAttribute("user",sto.getUser());	
			} else {
				List<SubjectCategoryData> subjectList = subjectCategoryService.getSecondLevelSubjectCategories(true);
				getRequest().setAttribute("subjectList", subjectList);
			}
		} else {
			List<SubjectCategoryData> subjectList = subjectCategoryService.getSecondLevelSubjectCategories(true);
			getRequest().setAttribute("subjectList", subjectList);
		}
		// check its a journal code available or not if available then check domain name and journal code Association
		if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {
			/*if(!journalCode.equals("all")) {
				request.setAttribute("jCode", journalCode);	
			}*/
			String url = request.getServerName();
			if (StringUtils.isNoneBlank(journalService.getJournalDomainDetail(journalCode, url, sto)) || journalCode.equalsIgnoreCase("all")) {
				return SUCCESS;
			}else {
				HttpServletResponse response = ServletActionContext.getResponse();
				try {
					response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
				} catch (IOException e) {
					getLogger().debug("advSearchAction : Journal Code Not Available Exception:==>"+e.getMessage());
				}
				return null;
			}
		} 

		return SUCCESS;
	}

	@Action(value = "advanceSearchResult", interceptorRefs = { @InterceptorRef("searchAnalytics") }, results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/search/advSearch.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl") })
	public String advanceSearchResult() throws UnsupportedEncodingException {

		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);//added sto for sunpharma specific
		List<String> subscribedJournalsList = new ArrayList<String>();
		String urlQueryString = request.getQueryString();
		String journalCode = request.getParameter("jCode");
		request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);
		
		String volJrName = null;
		fetchCommonDetails(request, journalCode);
		searchDTO = new SearchDTO();
		String journalFlag = request.getParameter("journalFlag");
		if (StringUtils.isNotBlank(journalCode) && journalCode.equalsIgnoreCase("journalAll")) {
			journalFlag = journalCode;
		}

		if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
			request.setAttribute("journalFlag", journalFlag);
			if (StringUtils.isNotBlank(request.getParameter("docType"))) {
				String docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
				docType = docType.replaceAll("\\s+", "");
				if(docType.equals("Video")) {
					searchDTO.setJournalFlag(journalFlag);
				}
			}
		}
		if (StringUtils.isNotBlank(request.getParameter("searchKey"))) {
			searchDTO.setSearchKey(URLDecoder.decode(request.getParameter("searchKey"), Constants.DEFAULT_CHARSET));
			request.setAttribute("searchValue", StringEscapeUtils.escapeHtml4(searchDTO.getSearchKey()));
		}
		if (StringUtils.isNotEmpty(journalFlag)) {
			searchDTO.setDocumentType("Article");
		} else if (StringUtils.isNotBlank(journalCode)) {
			searchDTO.setDocumentCode(journalCode);
			//request.setAttribute("checkJournalCode", searchDTO.getJournalCode());
		}
		if (StringUtils.isNotBlank(request.getParameter("authors"))) {
			searchDTO.setAuthors(URLDecoder.decode(request.getParameter("authors"), Constants.DEFAULT_CHARSET));
			request.setAttribute("author", StringEscapeUtils.escapeHtml4(searchDTO.getAuthors()));
		}

		if (StringUtils.isNotBlank(request.getParameter("articletitle"))) {
			searchDTO.setArticletitle(URLDecoder.decode(request.getParameter("articletitle"), Constants.DEFAULT_CHARSET));
			request.setAttribute("articletitle", StringEscapeUtils.escapeHtml4(request.getParameter("articletitle")));
		}

		if (StringUtils.isNotBlank(request.getParameter("subject"))) {
			String specilitySubject = urlQueryString.substring(urlQueryString.indexOf("subject") + 8);
			searchDTO.setSubject(URLDecoder.decode(specilitySubject, Constants.DEFAULT_CHARSET));
			request.setAttribute("subject", StringEscapeUtils.escapeHtml4(searchDTO.getSubject()));
			}
		
		/*if (StringUtils.isNotBlank(request.getParameter("subject"))) {
			searchDTO.setSubject(URLDecoder.decode(request.getParameter("subject"), Constants.DEFAULT_CHARSET));
			request.setAttribute("subject", StringEscapeUtils.escapeHtml4(searchDTO.getSubject()));
		}*/
		
		if (sto != null && sto.getUser() != null) {
			if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENDOCRINE);
			}
		else if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENTPHARMA);
			}
		else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			searchDTO.setCiplaGroup(Constants.ORGANSPHARMA);
		}
		else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			searchDTO.setCiplaGroup(Constants.ORTHOSEARCH);
		}
		else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			searchDTO.setCiplaGroup(Constants.IMEDOCRINE);
		}else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			searchDTO.setCiplaGroup(Constants.OBGYNCRINE);
		}
			request.setAttribute("customerType", sto.getUser().getCustomerType());
		}
		
		
		// Support all parameter name variations (including typos)
		String documentType = request.getParameter("documentType");  // Correct: documentType
		if (documentType == null) {
			documentType = request.getParameter("docmentType");  // Typo: docmentType (missing 'u')
		}
		if (documentType == null) {
			documentType = request.getParameter("docType");  // Legacy: docType
		}
		if (documentType == null) {
			documentType = request.getParameter("documenttype");  // Lowercase: documenttype
		}
		if (documentType == null) {
			documentType = request.getParameter("doctype");  // Lowercase: doctype
		}
		
		if (StringUtils.isBlank(documentType)) {
			getLogger().warn("documentType parameter missing in advance search request");
			// Continue without documentType - allow search by other criteria
		} else {
			String docType = URLDecoder.decode(documentType, Constants.DEFAULT_CHARSET);
			docType = docType.replaceAll("\\s+", "");
			searchDTO.setDocumentType(docType);
			request.setAttribute("docType", docType);
			request.setAttribute("documentType", docType);
			if(journalCode!= null && !journalCode.equalsIgnoreCase("journalAll") && docType.equals("Video")) {
				searchDTO.setJournalFlag("journal");
			}
		}

		if (StringUtils.isNotBlank(request.getParameter("subCategory"))) {
			searchDTO.setSubjectCategory(URLDecoder.decode(request.getParameter("subCategory"), Constants.DEFAULT_CHARSET));
			request.setAttribute("subCategory", StringEscapeUtils.escapeHtml4(searchDTO.getSubjectCategory()));
		}

		if (StringUtils.isNotBlank(request.getParameter("sections"))) {
			searchDTO.setSubjectCategory(URLDecoder.decode(request.getParameter("sections"), Constants.DEFAULT_CHARSET));
			request.setAttribute("sections", StringEscapeUtils.escapeHtml4(searchDTO.getSubjectCategory()));
		}

		String keyWord = "";
		if (StringUtils.isNotBlank(request.getParameter("keyword"))) {
			keyWord = URLDecoder.decode(request.getParameter("keyword"), Constants.DEFAULT_CHARSET);
			searchDTO.setKeyword(keyWord);
			request.setAttribute("keyword", StringEscapeUtils.escapeHtml4(keyWord.trim()));
		}

		if (StringUtils.isNotBlank(request.getParameter("bookType"))) {
			searchDTO.setBookType(URLDecoder.decode(request.getParameter("bookType"), Constants.DEFAULT_CHARSET));
			request.setAttribute("bookType", StringEscapeUtils.escapeHtml4(searchDTO.getBookType()));
		}

		if (StringUtils.isNotBlank(request.getParameter("type"))) {
			searchDTO.setBookType(URLDecoder.decode(request.getParameter("type"), Constants.DEFAULT_CHARSET));
			request.setAttribute("type", StringEscapeUtils.escapeHtml4(searchDTO.getBookType()));
		}
		String pubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("frmPubYear"))) {
			searchDTO.setPubYear(request.getParameter("frmPubYear"));
			pubYear = request.getParameter("frmPubYear");
		}
		String toPubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("toPubYear"))) {
			searchDTO.setToPubYear(request.getParameter("toPubYear"));
			toPubYear = request.getParameter("toPubYear");
		}

		if (StringUtils.isNotBlank(request.getParameter("volume"))) {
			searchDTO.setVolume(request.getParameter("volume"));
		}

		if (StringUtils.isNotBlank(request.getParameter("issue"))) {
			searchDTO.setIssue(request.getParameter("issue"));
		}

		if (StringUtils.isNotBlank(request.getParameter("firstPage"))) {
			searchDTO.setFirstPage(request.getParameter("firstPage"));
		}

		if (StringUtils.isNotBlank(request.getParameter("isbn"))) {
			searchDTO.setIssn(request.getParameter("isbn"));
			request.setAttribute("isbn", request.getParameter("isbn"));
		}
		if (StringUtils.isNotBlank(request.getParameter("id"))) {
			searchDTO.setId(request.getParameter("id"));
			request.setAttribute("id", request.getParameter("id"));
		}

		if (StringUtils.isNotBlank(request.getParameter("journalCode"))) {
			volJrName = request.getParameter("journalCode");
			request.setAttribute("checkJournalCode", volJrName);
		}

		String sortType = request.getParameter("sortType");
		request.setAttribute("sortType", sortType);

		if (StringUtils.isNotBlank(request.getParameter("priorityType"))) {
			searchDTO.setSort(request.getParameter("priorityType"));
			request.setAttribute("priorityType", request.getParameter("priorityType"));
		}

		/*if (StringUtils.isNotEmpty(request.getParameter("searchJournal")) || StringUtils.isNotEmpty(volJrName)) {
			String[] searchJournal = new String[1];
			if (StringUtils.isNotEmpty(volJrName)) {
				searchJournal[0] = volJrName;
			} else {
				searchJournal = request.getParameter("searchJournal").split(",");
			}
			String[] tempSearchJournal = searchJournal;
			StringBuilder filterJournalBuilder = new StringBuilder();

			List<String> relatedJournals = new ArrayList<>();
			Long journalId = 0L;
			LabelValue journalIds;

			if ("all".equals(searchJournal[0])) {
				List<Journal> allJournals = journalService.getAllJournal();
				for (Journal jrName : allJournals) {
					filterJournalBuilder.append(jrName.getJournalTitle()).append("!");
				}
			} else {
				for (int index = 0; index < searchJournal.length; index++) {
					journalIds = journalService.getChangedJournalIdByTitle(searchJournal[index]);
					if (journalIds != null) {
						if (Integer.parseInt(journalIds.getValue()) != 0) {
							journalId = Long.parseLong(journalIds.getValue());
						} else {
							journalId = Long.parseLong(journalIds.getLabel());
						}
					}

					relatedJournals = journalService.getRelatedJournalTitles(journalId);
					for (String jrName : relatedJournals) {
						filterJournalBuilder.append(jrName).append("!");
					}
				}
			}

			if (StringUtils.isNotEmpty(filterJournalBuilder)) {
				String[] jrArray = { filterJournalBuilder.toString() };
				searchJournal = jrArray;
			}
		
			if ("all".equals(tempSearchJournal[0])) {
				request.setAttribute("journalname", Constants.ALL_JOURNALS);
			} else if (request.getParameter("searchJournal") != null) {
				request.setAttribute("journalname", ScholarStorUtilities.ignoreBracketsCharacter(Arrays.toString(request.getParameter("searchJournal").split(","))));
			}
			searchDTO.setSearchJournal(searchJournal);
		
		} else if (StringUtils.isEmpty(request.getParameter("searchJournal"))) {
			String[] searchJournal = new String[1];
			StringBuilder filterJournalBuilder = new StringBuilder();
			List<Journal> allJournals = journalService.getAllJournal();
			for (Journal jrName : allJournals) {
				filterJournalBuilder.append(jrName.getJournalTitle()).append("!");
			}
		
			if (StringUtils.isNotEmpty(filterJournalBuilder)) {
				String[] jrArray = { filterJournalBuilder.toString() };
				searchJournal = jrArray;
			}
			searchDTO.setSearchJournal(searchJournal);
		}
		*/
		/*String dateOption = request.getParameter("dateOptions");
		if (StringUtils.isNotBlank(dateOption)) {
			request.setAttribute("dateOption", searchDTO.getDateOptions());
			if (Constants.FILTER_BY_DATE_RANGE.equals(dateOption)) {
				if (StringUtils.isNotEmpty(request.getParameter("frmDate"))) {
					LocalDate fromDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, request.getParameter("frmDate"));
					searchDTO.setFrmDate(fromDate + Constants.HOUR_MINUTES_SECONDS);
					request.setAttribute("fromDate", request.getParameter("frmDate"));
				}
				if (StringUtils.isNotEmpty(request.getParameter("toDate"))) {
					LocalDate toDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, request.getParameter("toDate"));
					searchDTO.setToDate(toDate + Constants.HOUR_MINUTES_SECONDS);
					request.setAttribute("toDate", request.getParameter("toDate"));
				}
			} else {
				searchDTO.setDateOptions(request.getParameter("dateOptions"));
				request.setAttribute("dateOption", searchDTO.getDateOptions());
			}
		}
		*/

		/*if (StringUtils.isNotBlank(journalCode)) {
			searchDTO.setDocumentCode(journalCode);
			//request.setAttribute("checkJournalCode", searchDTO.getJournalCode());
		}
		*/
		searchDTO.setUrl(this.url);
		searchDTO.setSearchType(SolrSearchType.ADVANCED.name());
		if ("no".equals(getEnvironmentTypeStaging())) {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_LIVE);
		} else {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_STAGING);
		}
		searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
		searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		getSearchResult().clear();

		SearchResultResponse searchResponse = contentBrowseService.getSearchResult(request, searchDTO, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		Iterator<SearchResultFacet> searchFacteiterator = null;
		List<SearchResultFacet> documetTypeFacet = searchResponse.getDocumentTypeFacet();

		Iterator<SearchResultFacet> documetTypeFacetIterator = documetTypeFacet.iterator();
		while (documetTypeFacetIterator.hasNext()) {
			SearchResultFacet searchFacet = documetTypeFacetIterator.next();
			if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase("VideoAtlas")) {
				searchFacet.setFacetDisplayValue(Constants.INFO_TYPE_VIDEOATLAS);
			}

		}

		Collections.sort(searchResponse.getAuthorFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getDocumentTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getBookTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getSubjectCategoryFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getSubjectFacet(), new SearchResultComparator());
		//setKeyWordFacetList(searchResponse.getKeywordFacet());
		Comparator<SearchResultFacet> pubYearFacet = Collections.reverseOrder(new SearchResultComparator());
		Collections.sort(searchResponse.getPubYearFacet(), pubYearFacet);

		setMainTitleFacetList(searchResponse.getMainTitleFacet());
		setKeyWordFacetList(searchResponse.getKeywordFacet());
		setSubjectFacetList(searchResponse.getSubjectFacet());
		searchResult = searchResponse.getRes();

		if (StringUtils.isNotEmpty(searchDTO.getAuthors())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getAuthorFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getAuthors().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}
		}

		if (!StringUtils.isBlank(searchDTO.getDocumentType())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getDocumentTypeFacet();
			searchFacteiterator = searchFacteList.iterator();

			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getDocumentType().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}

		}
		if (!StringUtils.isBlank(searchDTO.getSubject())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getSubjectFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {

				searchFacteList.clear();
				break;

			}
		}

		if (!StringUtils.isBlank(searchDTO.getSubjectCategory())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getSubjectCategoryFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getSubjectCategory().trim())) {
					searchFacteiterator.remove();
					searchFacteList.clear();
					break;
				}
			}

		}
		if (!StringUtils.isBlank(searchDTO.getPubYear())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getPubYearFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getPubYear().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}
		}
		setAuthorFacetList(searchResponse.getAuthorFacet());
		setDocumentTypeFacetList(searchResponse.getDocumentTypeFacet());
		setSubjectCategoryFacetList(searchResponse.getSubjectCategoryFacet());
		setSubjectFacetList(searchResponse.getSubjectFacet());
		setPubYearFacetList(searchResponse.getPubYearFacet());
		setBookTypeFacetList(searchResponse.getBookTypeFacet());
		int sizeResult = searchResponse.getNumFound();
		Set<String> filteringRecord = new LinkedHashSet<>();
		int loopNumber = Constants.LOOP_INT_9;
		int lastArticleNumber = Constants.LOOP_INT_10;
		int paginateValue = Constants.LOOP_INT_1;
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult <= Constants.LOOP_INT_10) {
			lastArticleNumber = sizeResult;
		}

		else if (sizeResult > loopNumber) {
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
		}

		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		request.setAttribute("lastArticleNumber", lastArticleNumber);
		request.setAttribute("articleSize", sizeResult);
		request.setAttribute("filterType", filteringRecord);
		request.setAttribute("searchfilterRecord", searchDTO);
		request.setAttribute("frmPubYear", pubYear);
		request.setAttribute("toPubYear", toPubYear);
		request.setAttribute("jCode", journalCode);
		request.setAttribute("journalCode", journalCode);

		//set sto in request
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("user",sto.getUser());
		}else if(!sto.getInstitutes().isEmpty()) {
		request.setAttribute("institute", sto.getInstitutes());
	}
		/*fetchCommonData(request)*/;
		// check its a journal code available or not if available then check domain name and journal code Association
				if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {
					/*if(!journalCode.equals("all")) {
						request.setAttribute("jCode", journalCode);	
					}*/
					String url = request.getServerName();
					if (StringUtils.isNoneBlank(journalService.getJournalDomainDetail(journalCode, url, sto)) || journalCode.equalsIgnoreCase("all")) {
						return SUCCESS;
					}else {
						HttpServletResponse response = ServletActionContext.getResponse();
						try {
							response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
						} catch (IOException e) {
							getLogger().debug(" advanceSearchResult  : Journal Code Not Available Exception:==>"+e.getMessage());
						}
						return null;
					}
				} 
		return SUCCESS;
	}

	@Action(value = "booleanSearchResult", interceptorRefs = { @InterceptorRef("searchAnalytics") }, results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/search/advSearch.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl") })

	public String booleanSearchResult() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);		//added sto for sunpharma specific
		List<String> subscribedJournalsList = new ArrayList<String>();
		String journalCode = request.getParameter("jCode");
		request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);
		fetchCommonDetails(request, journalCode);
		searchDTO = new SearchDTO();
		String journalFlag = request.getParameter("journalFlag");
		if (StringUtils.isNotBlank(journalCode) && journalCode.equalsIgnoreCase("journalAll")) {
			journalFlag = journalCode;
		}

		if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
			request.setAttribute("journalFlag", journalFlag);
			if (StringUtils.isNotBlank(request.getParameter("docType"))) {
				String docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
				docType = docType.replaceAll("\\s+", "");
				if(docType.equals("Video")) {
					searchDTO.setJournalFlag(journalFlag);
				}
			}
			//searchDTO.setJournalFlag(journalFlag);
		}
		
		if (StringUtils.isNotBlank(request.getParameter("searchKey"))) {
			searchDTO.setSearchKey(URLDecoder.decode(request.getParameter("searchKey"), Constants.DEFAULT_CHARSET));
			request.setAttribute("searchValue", StringEscapeUtils.escapeHtml4(searchDTO.getSearchKey()));
		}

		if (sto != null && sto.getUser() != null) {
			if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENDOCRINE);
			}
		
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENTPHARMA);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ORGANSPHARMA);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ORTHOSEARCH);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				searchDTO.setCiplaGroup(Constants.IMEDOCRINE);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.OBGYNCRINE);
			}
			request.setAttribute("user",sto.getUser());	
			request.setAttribute("customerType", sto.getUser().getCustomerType());
		}
		if (StringUtils.isNotEmpty(journalFlag)) {
			searchDTO.setDocumentType("Article");
		} else if (StringUtils.isNotBlank(journalCode)) {
			searchDTO.setDocumentCode(journalCode);
			//request.setAttribute("checkJournalCode", searchDTO.getJournalCode());
		}
		if (StringUtils.isNotBlank(request.getParameter("authors"))) {
			searchDTO.setAuthors(URLDecoder.decode(request.getParameter("authors"), Constants.DEFAULT_CHARSET));
			request.setAttribute("author", StringEscapeUtils.escapeHtml4(searchDTO.getAuthors()));
		}

		if (StringUtils.isNotBlank(request.getParameter("articletitle"))) {
			searchDTO.setArticletitle(URLDecoder.decode(request.getParameter("articletitle"), Constants.DEFAULT_CHARSET));
			request.setAttribute("articletitle", StringEscapeUtils.escapeHtml4(request.getParameter("articletitle")));
		}

		if (StringUtils.isNotBlank(request.getParameter("subject"))) {
			searchDTO.setSubject(URLDecoder.decode(request.getParameter("subject"), Constants.DEFAULT_CHARSET));
			request.setAttribute("subject", StringEscapeUtils.escapeHtml4(searchDTO.getSubject()));
		}

		String keyWord = "";
		if (StringUtils.isNotBlank(request.getParameter("keyword"))) {
			keyWord = URLDecoder.decode(request.getParameter("keyword"), Constants.DEFAULT_CHARSET);
			searchDTO.setKeyword(keyWord);
			request.setAttribute("keyword", StringEscapeUtils.escapeHtml4(keyWord.trim()));
		}

		// Support all parameter name variations (including typos)
		String documentType = request.getParameter("documentType");  // Correct: documentType
		if (documentType == null) {
			documentType = request.getParameter("docmentType");  // Typo: docmentType (missing 'u')
		}
		if (documentType == null) {
			documentType = request.getParameter("docType");  // Legacy: docType
		}
		if (documentType == null) {
			documentType = request.getParameter("documenttype");  // Lowercase: documenttype
		}
		if (documentType == null) {
			documentType = request.getParameter("doctype");  // Lowercase: doctype
		}
		
		if (StringUtils.isBlank(documentType)) {
			getLogger().warn("documentType parameter missing in boolean search request");
			// Continue without documentType - allow search by other criteria
		} else {
			String docType = URLDecoder.decode(documentType, Constants.DEFAULT_CHARSET);
			docType = docType.replaceAll("\\s+", "");
			searchDTO.setDocumentType(docType);
			request.setAttribute("docType", docType);
			request.setAttribute("documentType", docType);
			if(journalCode!= null && !journalCode.equalsIgnoreCase("journalAll") && docType.equals("Video")) {
				searchDTO.setJournalFlag("journal");
			}
		}

		if (StringUtils.isNotBlank(request.getParameter("subCategory"))) {
			searchDTO.setSubjectCategory(URLDecoder.decode(request.getParameter("subCategory"), Constants.DEFAULT_CHARSET));
			request.setAttribute("subCategory", StringEscapeUtils.escapeHtml4(searchDTO.getSubjectCategory()));
		}
		if (StringUtils.isNotBlank(request.getParameter("bookType"))) {
			searchDTO.setBookType(URLDecoder.decode(request.getParameter("bookType"), Constants.DEFAULT_CHARSET));
			request.setAttribute("bookType", StringEscapeUtils.escapeHtml4(request.getParameter("bookType")));		//SCHOLARSTOR-1150
		}
		if (StringUtils.isNotBlank(request.getParameter("type"))) {
			searchDTO.setBookType(URLDecoder.decode(request.getParameter("type"), Constants.DEFAULT_CHARSET));
			request.setAttribute("type", StringEscapeUtils.escapeHtml4(searchDTO.getBookType()));
		}
		String pubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("frmPubYear"))) {
			searchDTO.setPubYear(request.getParameter("frmPubYear"));
			pubYear = request.getParameter("frmPubYear");
		}
		String toPubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("toPubYear"))) {
			searchDTO.setToPubYear(request.getParameter("toPubYear"));
			toPubYear = request.getParameter("toPubYear");
		}

		if (StringUtils.isNotBlank(request.getParameter("volume"))) {
			searchDTO.setVolume(request.getParameter("volume"));
		}

		if (StringUtils.isNotBlank(request.getParameter("issue"))) {
			searchDTO.setIssue(request.getParameter("issue"));
		}

		if (StringUtils.isNotBlank(request.getParameter("firstPage"))) {
			searchDTO.setFirstPage(request.getParameter("firstPage"));
		}

		if (StringUtils.isNotBlank(request.getParameter("isbn"))) {
			searchDTO.setIssn(request.getParameter("isbn"));
			request.setAttribute("isbn", request.getParameter("isbn"));
		}
		if (StringUtils.isNotBlank(request.getParameter("id"))) {
			searchDTO.setId(request.getParameter("id"));
			request.setAttribute("id", request.getParameter("id"));
		}

		if (StringUtils.isNotBlank(request.getParameter("documentTypeOption"))) {
			String documentTypeOption = URLDecoder.decode(request.getParameter("documentTypeOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setDocumentTypeOption(URLDecoder.decode(documentTypeOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("documentTypeOption", documentTypeOption);
		}

		if (StringUtils.isNotBlank(request.getParameter("keywordOption"))) {
			String keywordOption = URLDecoder.decode(request.getParameter("keywordOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setKeywordOption(URLDecoder.decode(keywordOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("keywordOption", keywordOption);
		}

		if (StringUtils.isNotBlank(request.getParameter("specialityOption"))) { 
			String specialityOption = URLDecoder.decode(request.getParameter("specialityOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setSpecialityOption(URLDecoder.decode(specialityOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("specialityOption", specialityOption);

		}

		if (StringUtils.isNotBlank(request.getParameter("isbnOption"))) {
			String isbnOption = URLDecoder.decode(request.getParameter("isbnOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setIsbnOption(URLDecoder.decode(isbnOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("isbnOption", isbnOption);

		}

		if (StringUtils.isNotBlank(request.getParameter("articleTitleOption"))) {
			String articleTitleOption = URLDecoder.decode(request.getParameter("articleTitleOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setArticleTitleOption(URLDecoder.decode(articleTitleOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("articleTitleOption", articleTitleOption);
		}

		if (StringUtils.isNotBlank(request.getParameter("authorsOption"))) {
			String authorsOption = URLDecoder.decode(request.getParameter("authorsOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setAuthorsOption(URLDecoder.decode(authorsOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("authorsOption", authorsOption);

		}

		if (StringUtils.isNotBlank(request.getParameter("doiOption"))) {
			String doiOption = URLDecoder.decode(request.getParameter("doiOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setDoiOption(URLDecoder.decode(doiOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("doiOption", doiOption);

		}

		if (StringUtils.isNotBlank(request.getParameter("volumeOption"))) {
			String volumeOption = URLDecoder.decode(request.getParameter("volumeOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setVolumeOption(URLDecoder.decode(volumeOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("volumeOption", volumeOption);
		}

		if (StringUtils.isNotBlank(request.getParameter("pubYearOption"))) {
			String pubYearOption = URLDecoder.decode(request.getParameter("pubYearOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setPubYearOption(URLDecoder.decode(pubYearOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("pubYearOption", pubYearOption);

		}

		String sortType = request.getParameter("sortType");
		request.setAttribute("sortType", sortType);

		/*if (StringUtils.isNotEmpty(request.getParameter("searchJournal")) || StringUtils.isNotEmpty(volJrName)) {
			String[] searchJournal = new String[1];
			if (StringUtils.isNotEmpty(volJrName)) {
				searchJournal[0] = volJrName;
			} else {
				searchJournal = request.getParameter("searchJournal").split(",");
			}
			String[] tempSearchJournal = searchJournal;
			StringBuilder filterJournalBuilder = new StringBuilder();
		
			List<String> relatedJournals = new ArrayList<>();
			Long journalId = 0L;
			LabelValue journalIds;
		
			if ("all".equals(searchJournal[0])) {
				List<Journal> allJournals = journalService.getAllJournal();
				for (Journal jrName : allJournals) {
					filterJournalBuilder.append(jrName.getJournalTitle()).append("!");
				}
			} else {
				for (int index = 0; index < searchJournal.length; index++) {
					journalIds = journalService.getChangedJournalIdByTitle(searchJournal[index]);
					if (journalIds != null) {
						if (Integer.parseInt(journalIds.getValue()) != 0) {
							journalId = Long.parseLong(journalIds.getValue());
						} else {
							journalId = Long.parseLong(journalIds.getLabel());
						}
					}
		
					relatedJournals = journalService.getRelatedJournalTitles(journalId);
					for (String jrName : relatedJournals) {
						filterJournalBuilder.append(jrName).append("!");
					}
				}
			}
		
			if (StringUtils.isNotEmpty(filterJournalBuilder)) {
				String[] jrArray = { filterJournalBuilder.toString() };
				searchJournal = jrArray;
			}
		
			if ("all".equals(tempSearchJournal[0])) {
				request.setAttribute("journalname", Constants.ALL_JOURNALS);
			} else if (request.getParameter("searchJournal") != null) {
				request.setAttribute("journalname", ScholarStorUtilities.ignoreBracketsCharacter(Arrays.toString(request.getParameter("searchJournal").split(","))));
			}
			searchDTO.setSearchJournal(searchJournal);
		
		} else if (StringUtils.isEmpty(request.getParameter("searchJournal"))) {
			String[] searchJournal = new String[1];
			StringBuilder filterJournalBuilder = new StringBuilder();
			List<Journal> allJournals = journalService.getAllJournal();
			for (Journal jrName : allJournals) {
				filterJournalBuilder.append(jrName.getJournalTitle()).append("!");
			}
		
			if (StringUtils.isNotEmpty(filterJournalBuilder)) {
				String[] jrArray = { filterJournalBuilder.toString() };
				searchJournal = jrArray;
			}
			searchDTO.setSearchJournal(searchJournal);
		}
		*/
		searchDTO.setUrl(this.url);
		searchDTO.setSearchType(SolrSearchType.BOOLEAN.name());
		request.setAttribute("searchType", SolrSearchType.BOOLEAN.name());
		if ("no".equals(getEnvironmentTypeStaging())) {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_LIVE);
		} else {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_STAGING);
		}
		searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
		searchDTO.setRowCount(Constants.SEARCH_END_COUNT);
		getSearchResult().clear();

		SearchResultResponse searchResponse = contentBrowseService.getSearchResult(request, searchDTO, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		Iterator<SearchResultFacet> searchFacteiterator = null;
		List<SearchResultFacet> documetTypeFacet = searchResponse.getDocumentTypeFacet();

		Iterator<SearchResultFacet> documetTypeFacetIterator = documetTypeFacet.iterator();
		while (documetTypeFacetIterator.hasNext()) {
			SearchResultFacet searchFacet = documetTypeFacetIterator.next();
			if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase("VideoAtlas")) {
				searchFacet.setFacetDisplayValue(Constants.INFO_TYPE_VIDEOATLAS);
			}

		}

		Collections.sort(searchResponse.getAuthorFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getDocumentTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getBookTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getSubjectCategoryFacet(), new SearchResultComparator());
		Collections.sort(searchResponse.getSubjectFacet(), new SearchResultComparator());
		//setKeyWordFacetList(searchResponse.getKeywordFacet());
		Comparator<SearchResultFacet> pubYearFacet = Collections.reverseOrder(new SearchResultComparator());
		Collections.sort(searchResponse.getPubYearFacet(), pubYearFacet);

		setMainTitleFacetList(searchResponse.getMainTitleFacet());
		setKeyWordFacetList(searchResponse.getKeywordFacet());
		setSubjectFacetList(searchResponse.getSubjectFacet());
		searchResult = searchResponse.getRes();

		if (StringUtils.isNotEmpty(searchDTO.getAuthors())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getAuthorFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getAuthors().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}
		}

		if (!StringUtils.isBlank(searchDTO.getDocumentType())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getDocumentTypeFacet();
			searchFacteiterator = searchFacteList.iterator();

			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getDocumentType().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}

		}
		if (!StringUtils.isBlank(searchDTO.getSubject())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getSubjectFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getSubject().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}
		}

		if (!StringUtils.isBlank(searchDTO.getSubjectCategory())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getSubjectCategoryFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getSubjectCategory().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}

		}
		if (!StringUtils.isBlank(searchDTO.getPubYear())) {

			List<SearchResultFacet> searchFacteList = searchResponse.getPubYearFacet();
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getPubYear().trim())) {
					searchFacteiterator.remove();
					break;
				}
			}
		}
		setAuthorFacetList(searchResponse.getAuthorFacet());
		setDocumentTypeFacetList(searchResponse.getDocumentTypeFacet());
		setSubjectCategoryFacetList(searchResponse.getSubjectCategoryFacet());
		setSubjectFacetList(searchResponse.getSubjectFacet());
		setPubYearFacetList(searchResponse.getPubYearFacet());
		setBookTypeFacetList(searchResponse.getBookTypeFacet());
		int sizeResult = searchResponse.getNumFound();
		Set<String> filteringRecord = new LinkedHashSet<>();
		int loopNumber = Constants.LOOP_INT_9;
		int lastArticleNumber = Constants.LOOP_INT_10;
		int paginateValue = Constants.LOOP_INT_1;
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult <= Constants.LOOP_INT_10) {
			lastArticleNumber = sizeResult;
		}

		else if (sizeResult > loopNumber) {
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
		}

		request.setAttribute("paginationCount", Constants.LOOP_INT_1);
		request.setAttribute("FirstArticleNumber", Constants.LOOP_INT_1);
		request.setAttribute("lastArticleNumber", lastArticleNumber);
		request.setAttribute("articleSize", sizeResult);
		request.setAttribute("filterType", filteringRecord);
		request.setAttribute("searchfilterRecord", searchDTO);
		request.setAttribute("frmPubYear", pubYear);
		request.setAttribute("toPubYear", toPubYear);
		request.setAttribute("jCode", journalCode);
		request.setAttribute("journalCode", journalCode);
		// SCHOLARSTOR-1098 for Search Content
		if(sto != null && (sto.getUser()!= null)) {
			request.setAttribute("user",sto.getUser());
		}else if(!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		/*fetchCommonData(request)*/;
		// check its a journal code available or not if available then check domain name and journal code Association
		if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {
			/*if(!journalCode.equals("all")) {
				request.setAttribute("jCode", journalCode);	
			}*/
			String url = request.getServerName();
			if (StringUtils.isNoneBlank(journalService.getJournalDomainDetail(journalCode, url, sto)) || journalCode.equalsIgnoreCase("all")) {
				return SUCCESS;
			}else {
				HttpServletResponse response = ServletActionContext.getResponse();
				try {
					response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
				} catch (IOException e) {
					getLogger().debug("Boolean Search : Journal Code Not Available Exception:==>"+e.getMessage());
				}
				return null;
			}
		} 
		return SUCCESS;

	}

	private void fetchCommonDetails(HttpServletRequest request, String journalCode) {

		if (StringUtils.isNotEmpty(journalCode) && !"journalAll".equalsIgnoreCase(journalCode)) {
			request.setAttribute("jCode", journalCode);
			Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
			Long journalId = journalDetails.getJournalId();
			request.setAttribute("jid", journalId);
			if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
				String imgUrl = ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL());
				journalDetails.setJournalLogo(imgUrl);
			}
			String volNumber = journalDetails.getVolume();
			String issueNumber = journalDetails.getNumber();
			String issueMonth = "";
			String issueCoverPageName = "";
			Issue issueDetails = null;
			/*if (StringUtils.isNotEmpty(request.getParameter("vol"))) {
				volNumber = request.getParameter("vol");
				issueNumber = request.getParameter("issue");
			} else {
				Issue issue = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
				volNumber = issue.getVolumeNumber();
				issueNumber = issue.getNumber();
			}*/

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
					journalDetails = journalService.getJournalDetailByCode(request.getParameter("jCode"));
					issueDetails = journalService.getIssueDetailByJournalVolumeIssue(journalId, volNumber, issueNumber);
				}
			}

			journalDetails.setVolume(volNumber);
			journalDetails.setNumber(issueNumber);
			request.setAttribute("journal", journalDetails);
			
			if (StringUtils.isNotBlank(journalDetails.getLicenseLogo())) {
				getRequest().setAttribute("licenseLogo", ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL()) + journalDetails.getLicenseLogo());
			}
			
			journalName = journalDetails.getJournalTitle();

			if (issueDetails != null) {
				issueCoverPageName = journalService.getIssueCoverPage(issueDetails.getIssueId());
				request.setAttribute("issuePublishDate", LocalDateUtil.formatDate(issueDetails.getPublishDate(), DateTimeFormatter.ofPattern("dd MMMM yyyy")));
				journalDetails.setIssueCoverPage(issueCoverPageName);
				String issueCoverPageImage = ScholarStorResourceAccessUtil.getIssueCoverImageUrl(journalDetails, journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
				request.setAttribute("issueCoverPageImage", issueCoverPageImage);

				if (StringUtils.isNotEmpty(issueDetails.getDigitalUrl())) {
					request.setAttribute("digitalUrl", issueDetails.getDigitalUrl());
				}

			}

			// Journal Menu
			List<MenuDetail> menuList = iBrowseService.getMenuList(journalId);
			Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
			Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
			request.setAttribute("parentMenuMap", parentMenuMap);
			request.setAttribute("menuListMap", menuListMap);

			request.setAttribute("prevVolumeNo", volNumber);

			// Top 5 Articles
			/*TopArticleSearchDTO topArticleSearchDTO = new TopArticleSearchDTO();
			topArticleSearchDTO.setUrl(piwikUrl);
			topArticleSearchDTO.setAuthToken(piwikAuthToken);
			topArticleSearchDTO.setSiteId(piwikSiteId);
			topArticleSearchDTO.setModuleName(Constants.SEARCH_MODULE_API);
			topArticleSearchDTO.setMethodName(Constants.SEARCH_METHOD_URL);
			StringBuilder segmentString = new StringBuilder("pageUrl=^");
			segmentString.append(staticUrl);
			segmentString.append("/" + journalDetails.getJournalCodeAlias() + "/");
			segmentString.append(","); // , denotes the OR operator for segment.
			segmentString.append("pageUrl=^");
			segmentString.append(staticUrl);
			segmentString.append("/doi/full/" + Constants.DOI_PREFIX + journalDetails.getJournalCode());
			topArticleSearchDTO.setSearchSegment(segmentString.toString());
			topArticleSearchDTO.setResponseFormat(Constants.JSON);
			topArticleSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
			topArticleSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
			topArticleSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
			topArticleSearchDTO.setRecordCount("20");
			List<Article> topArticles = iBrowseService.getMostViewed(topArticleSearchDTO);
			request.setAttribute("topArticles", topArticles);*/

			List<Article> featuredArticles = contentBrowseService.getFeaturedArticles(5);

			if (featuredArticles != null && !featuredArticles.isEmpty()) {
				Issue articleVolumeIssue = null;
				StringBuilder highFigPath;
				String imgCompleteName = "";
				HighlightedFigure highlightedFigure = null;
				for (Article featuredArticle : featuredArticles) {
					articleVolumeIssue = journalService.getArticleVolumeNoIssueNo(featuredArticle.getJournalId(), featuredArticle.getArticleDoi());
					highlightedFigure = contentBrowseService.getHighlightedFigure(featuredArticle.getArticleDoi());
					highFigPath = new StringBuilder("/");
					highFigPath.append(getPublisherCode()).append("/static/journals/").append(featuredArticle.getJournalCode()).append("/").append(articleVolumeIssue.getVolumeNumber()).append("/");
					highFigPath.append(articleVolumeIssue.getNumber()).append("/").append(StringUtils.replace(featuredArticle.getArticleDoi(), "/", "_")).append("/graphic/");
					imgCompleteName = "";
					if (highlightedFigure != null) {
						imgCompleteName = ScholarStorUtilities.getImageName(highlightedFigure.getImage(), "");
						featuredArticle.setImageAbsPath(highFigPath + imgCompleteName);
					} else {
						featuredArticle.setImageAbsPath("/assets/img/featured-icon.png");
					}
				}
				request.setAttribute("topArticles", featuredArticles);
			}

			Map<String, String> journalSettingMap = journalService.getJournalSettings(journalId);
			request.setAttribute("journalSettingMap", journalSettingMap);
		} else {
			/*TopArticleSearchDTO topArticleSearchDTO = new TopArticleSearchDTO();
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
			segmentString.append("/doi/full/");
			topArticleSearchDTO.setSearchSegment(segmentString.toString());
			topArticleSearchDTO.setResponseFormat(Constants.JSON);
			topArticleSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
			topArticleSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
			topArticleSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
			topArticleSearchDTO.setRecordCount("20");
			List<Article> topArticles = iBrowseService.getMostViewed(topArticleSearchDTO);
			request.setAttribute("topArticles", topArticles);*/

			List<Article> featuredArticles = contentBrowseService.getFeaturedArticles(5);
			if (featuredArticles != null && !featuredArticles.isEmpty()) {
				Issue articleVolumeIssue = null;
				StringBuilder highFigPath;
				String imgCompleteName = "";
				HighlightedFigure highlightedFigure = null;
				for (Article featuredArticle : featuredArticles) {
					articleVolumeIssue = journalService.getArticleVolumeNoIssueNo(featuredArticle.getJournalId(), featuredArticle.getArticleDoi());
					highlightedFigure = contentBrowseService.getHighlightedFigure(featuredArticle.getArticleDoi());
					highFigPath = new StringBuilder("/");
					highFigPath.append(getPublisherCode()).append("/static/journals/").append(featuredArticle.getJournalCode()).append("/").append(articleVolumeIssue.getVolumeNumber()).append("/");
					highFigPath.append(articleVolumeIssue.getNumber()).append("/").append(StringUtils.replace(featuredArticle.getArticleDoi(), "/", "_")).append("/graphic/");
					imgCompleteName = "";
					if (highlightedFigure != null) {
						imgCompleteName = ScholarStorUtilities.getImageName(highlightedFigure.getImage(), "");
						featuredArticle.setImageAbsPath(highFigPath + imgCompleteName);
					} else {
						featuredArticle.setImageAbsPath("/assets/img/featured-icon.png");
					}
				}
				request.setAttribute("topArticles", featuredArticles);
			}

			//Show search side panel
			request.setAttribute("search", "yes");
			String appUrl = getHomePageUrl().split("//")[1];
			request.setAttribute("appUrl", appUrl);
		}

		//Show search side panel
		request.setAttribute("search", "yes");

		String appUrl = getHomePageUrl().split("//")[1];
		request.setAttribute("appUrl", appUrl);

	}

	@Action(value = "filterSearch", results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl" ), @Result(name = ABSTRACTARTICLE, type = FREEMARKER, location = "ftl/journal/abstractArticle.ftl"),@Result(name = JPDABSTRACTARTICLE, type = FREEMARKER, location = "ftl/journal/abstractArticle.ftl") })
	public String filterSearch() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();
		HttpServletResponse response = ServletActionContext.getResponse();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<String> subscribedJournalsList = new ArrayList<String>();
		//Data from advance search form
		searchDTO = new SearchDTO();
		if(sto != null && (sto.getUser()!= null)) {
			request.setAttribute("user",sto.getUser());
		}else if(!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		String journalname = "";
		String jCode = request.getParameter("jCode");
		if (StringUtils.isNotEmpty(request.getParameter("journalname"))) {
			journalname = request.getParameter("journalname").trim();
			request.setAttribute("journalname", journalname);
		}
		
		//Abstract page 
		String abstractArticle ="";
		String jpdAbstractArticle = "";
		String flag = "";
		if(flag!=null && (flag.equalsIgnoreCase("jpdAbstractArticle"))) {
			jpdAbstractArticle = "jpdAbstractArticle";
			request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
		}else {
			if(flag!=null && (flag.equalsIgnoreCase("abstractArticle"))) {
				abstractArticle = "abstractArticle";
				request.setAttribute("abstractArticle", abstractArticle);
			}
		}
		if (StringUtils.isNotEmpty(request.getParameter("abstractArticle"))) {
			abstractArticle = request.getParameter("abstractArticle");
			request.setAttribute("abstractArticle", abstractArticle);
			flag = "abstractArticle";
			request.setAttribute("flag", flag);
		}else {
			if (StringUtils.isNotEmpty(request.getParameter("jpdAbstractArticle"))) {
				jpdAbstractArticle = request.getParameter("jpdAbstractArticle");
				request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
				flag = "jpdAbstractArticle";
				request.setAttribute("flag", flag);
			}
		}
		String redirectUrl = "/browseJournal/" + jCode;
		if (StringUtils.isNoneEmpty(jpdAbstractArticle)) {
			if (sto == null || sto.getUser() == null && sto.getInstitutes().isEmpty() &&  !sto.isReferrelVal()) {
				try {
					response.sendRedirect(redirectUrl);
					return redirectUrl;
				} catch (IOException e) {
					getLogger().debug("user is null" + e.getMessage());
				}
			}
		}
		String bookName = "";
		if (StringUtils.isNotEmpty(request.getParameter("bookName"))) {
			bookName = request.getParameter("bookName").trim();
			request.setAttribute("bookName", bookName);
		}

		String journalFlag = request.getParameter("journalFlag");
		if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
			request.setAttribute("journalFlag", journalFlag);
			if (StringUtils.isNotBlank(request.getParameter("docType"))) {
				String docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
				docType = docType.replaceAll("\\s+", "");
				if(docType.equals("Video")) {
					searchDTO.setJournalFlag(journalFlag);
				}
			}

		}

		String searchValue = "";
		if (StringUtils.isNotEmpty(request.getParameter("searchValue"))) {
			searchValue = URLDecoder.decode(request.getParameter("searchValue"), Constants.DEFAULT_CHARSET).trim();
		} else if (StringUtils.isNotEmpty(request.getParameter("searchTerm"))) {
			searchValue = URLDecoder.decode(request.getParameter("searchTerm"), Constants.DEFAULT_CHARSET).trim();
		}

		String searchWithinResult = "";
		if (StringUtils.isNotEmpty(request.getParameter("searchWithinResult"))) {
			searchWithinResult = URLDecoder.decode(request.getParameter("searchWithinResult"), Constants.DEFAULT_CHARSET).trim();
		}

		String authors = "";
		if (StringUtils.isNotEmpty(request.getParameter("authors"))) {
			authors = URLDecoder.decode(request.getParameter("authors"), Constants.DEFAULT_CHARSET);
			request.setAttribute("author", StringEscapeUtils.escapeHtml4(authors.trim()));
		}

		String articletitle = "";
		if (StringUtils.isNotEmpty(request.getParameter("articletitle"))) {
			articletitle = URLDecoder.decode(request.getParameter("articletitle"), Constants.DEFAULT_CHARSET);
			request.setAttribute("articletitle", StringEscapeUtils.escapeHtml4(request.getParameter("articletitle")));
		}

		// search page side filter panel
		String journals = "";
		if (StringUtils.isNotEmpty(request.getParameter("journals"))) {
			journals = URLDecoder.decode(request.getParameter("journals"), Constants.DEFAULT_CHARSET);
		}
		String sections = "";
		if (StringUtils.isNotEmpty(request.getParameter("sections"))) {
			sections = URLDecoder.decode(request.getParameter("sections"), Constants.DEFAULT_CHARSET);
		}

		String docType = "";
		if (StringUtils.isNotBlank(request.getParameter("docType"))) {
			docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
			docType = docType.replaceAll("\\s+", "");
			request.setAttribute("docType", StringEscapeUtils.escapeHtml4(request.getParameter("docType")));
		}
		String subject = "";
		String paramSubject = request.getParameter("subject");

		if (StringUtils.isNotBlank(paramSubject)) {
		    if (paramSubject.equals("Pulmonary ")) {
		        subject = URLDecoder.decode("Pulmonary & Respiratory Medicine", Constants.DEFAULT_CHARSET);
		        request.setAttribute("subject", "Pulmonary & Critical Care Medicine");
		    } else if (paramSubject.equals("Diabetes ")) {
				subject = URLDecoder.decode("Diabetes & Endocrinology", Constants.DEFAULT_CHARSET);
				request.setAttribute("subject", "Diabetes & Endocrinology");
			}else {
		        subject = URLDecoder.decode(paramSubject, Constants.DEFAULT_CHARSET);
		        request.setAttribute("subject", paramSubject);
			}
		}
		/*
		 * String subject = ""; if
		 * (StringUtils.isNotBlank(request.getParameter("subject"))) { subject =
		 * URLDecoder.decode(request.getParameter("subject"),
		 * Constants.DEFAULT_CHARSET); request.setAttribute("subject",
		 * request.getParameter("subject")); }
		 */
		String frmPubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("frmPubYear"))) {
			frmPubYear = request.getParameter("frmPubYear");
			request.setAttribute("frmPubYear", frmPubYear);
		}

		String toPubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("toPubYear"))) {

			toPubYear = request.getParameter("toPubYear");
			request.setAttribute("toPubYear", toPubYear);
		}
		String speciality = "";
		if (StringUtils.isNotEmpty(request.getParameter("speciality"))) {
			if (request.getParameter("speciality").equals(" Radiology & Nuclear Medicine")) {
				speciality = URLDecoder.decode(request.getParameter("speciality"), Constants.DEFAULT_CHARSET).trim();
			}else {
				speciality = URLDecoder.decode(request.getParameter("speciality"), Constants.DEFAULT_CHARSET);
			}
		}
		String filterAuthor = "";
		if (StringUtils.isNotEmpty(request.getParameter("authorList"))) {
			filterAuthor = URLDecoder.decode(request.getParameter("authorList"), Constants.DEFAULT_CHARSET);
			request.setAttribute("filterAuthor", filterAuthor);
		}

		String bookType = "";
		if (StringUtils.isNotEmpty(request.getParameter("bookType"))) {
			bookType = URLDecoder.decode(request.getParameter("bookType"), Constants.DEFAULT_CHARSET);
			request.setAttribute("bookType", StringEscapeUtils.escapeHtml4(request.getParameter("bookType")));
		}

// bolean search searchSpecific options 		
		String searchType = "";
		if (StringUtils.isNotEmpty(request.getParameter("searchType"))) {
			searchType =request.getParameter("searchType");
			searchType = searchType.replaceAll("\\s+", "");
			request.setAttribute("searchType", StringEscapeUtils.escapeHtml4(request.getParameter("searchType")));
		}

		String documentTypeOption = "";
		if (StringUtils.isNotBlank(request.getParameter("documentTypeOption"))) {
			documentTypeOption = URLDecoder.decode(request.getParameter("documentTypeOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setDocumentTypeOption(URLDecoder.decode(documentTypeOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("documentTypeOption", documentTypeOption);
		}
		String specialityOption = "";
		if (StringUtils.isNotBlank(request.getParameter("specialityOption"))) { 
			specialityOption = URLDecoder.decode(request.getParameter("specialityOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setSpecialityOption(URLDecoder.decode(specialityOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("specialityOption", specialityOption);

		}
		String isbnOption = "";
		if (StringUtils.isNotBlank(request.getParameter("isbnOption"))) {
			isbnOption = URLDecoder.decode(request.getParameter("isbnOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setIsbnOption(URLDecoder.decode(isbnOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("isbnOption", isbnOption);

		}
		String keywordOption = "";
		if (StringUtils.isNotBlank(request.getParameter("keywordOption"))) {
			keywordOption = URLDecoder.decode(request.getParameter("keywordOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setKeywordOption(URLDecoder.decode(keywordOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("keywordOption", keywordOption);
		}
		String articleTitleOption = "";
		if (StringUtils.isNotBlank(request.getParameter("articleTitleOption"))) {
			articleTitleOption = URLDecoder.decode(request.getParameter("articleTitleOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setArticleTitleOption(URLDecoder.decode(articleTitleOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("articleTitleOption", articleTitleOption);
		}
		String authorsOption = "";
		if (StringUtils.isNotBlank(request.getParameter("authorsOption"))) {
			authorsOption = URLDecoder.decode(request.getParameter("authorsOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setAuthorsOption(URLDecoder.decode(authorsOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("authorsOption", authorsOption);

		}
		String doiOption = "";
		if (StringUtils.isNotBlank(request.getParameter("doiOption"))) {
			doiOption = URLDecoder.decode(request.getParameter("doiOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setDoiOption(URLDecoder.decode(doiOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("doiOption", doiOption);

		}
		String volumeOption = "";
		if (StringUtils.isNotBlank(request.getParameter("volumeOption"))) {
			volumeOption = URLDecoder.decode(request.getParameter("volumeOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setVolumeOption(URLDecoder.decode(volumeOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("volumeOption", volumeOption);
		}
		String pubYearOption = "";
		if (StringUtils.isNotBlank(request.getParameter("pubYearOption"))) {
			pubYearOption = URLDecoder.decode(request.getParameter("pubYearOption"), Constants.DEFAULT_CHARSET);
			searchDTO.setPubYearOption(URLDecoder.decode(pubYearOption, Constants.DEFAULT_CHARSET));
			request.setAttribute("pubYearOption", pubYearOption);

		}
		/*	String filterDocumentType = "";
		
			if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
				filterDocumentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
				filterDocumentType = filterDocumentType.replaceAll("\\s+", "");
				request.setAttribute("documentType", filterDocumentType);
			}*/

		String keyWord = "";
		if (StringUtils.isNotEmpty(request.getParameter("keyword"))) {
			keyWord = URLDecoder.decode(request.getParameter("keyword"), Constants.DEFAULT_CHARSET);
			request.setAttribute("keyword", StringEscapeUtils.escapeHtml4(keyWord.trim()));
		}

		String pubYear = "";
		if (StringUtils.isNotEmpty(request.getParameter("pubYear"))) {
			pubYear = URLDecoder.decode(request.getParameter("pubYear"), Constants.DEFAULT_CHARSET);
			request.setAttribute("pubYear", StringEscapeUtils.escapeHtml4(pubYear.trim()));
		}
		String isbn = "";
		if (StringUtils.isNotEmpty(request.getParameter("isbn"))) {
			isbn = URLDecoder.decode(request.getParameter("isbn"), Constants.DEFAULT_CHARSET);
			request.setAttribute("isbn", StringEscapeUtils.escapeHtml4(isbn.trim()));
		}
		String documentType = "";
		if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
			documentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
			documentType = documentType.replaceAll("\\s+", "");
			request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(documentType.trim()));
		} else if (StringUtils.isNotEmpty(request.getParameter("searchTypeFlag"))) {
			documentType = URLDecoder.decode(request.getParameter("searchTypeFlag"), Constants.DEFAULT_CHARSET);
			documentType = documentType.replaceAll("\\s+", "");
			request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(documentType.trim()));

			if (request.getParameter("searchTypeFlag").equalsIgnoreCase("Journal")) {
				searchDTO.setDocumentType("Article");
				request.setAttribute("documentType", "Article");
			}

		}
		String type = "";
		if (StringUtils.isNotEmpty(request.getParameter("type"))) {
			type = URLDecoder.decode(request.getParameter("type"), Constants.DEFAULT_CHARSET);
			request.setAttribute("type", StringEscapeUtils.escapeHtml4(type.trim()));
		}

		String documentCode = "";
		if ((StringUtils.isNotEmpty(jCode)) && !("journalAll".equalsIgnoreCase(jCode))) {
			documentCode = URLDecoder.decode(request.getParameter("jCode"), Constants.DEFAULT_CHARSET);
			request.setAttribute("jCode", StringEscapeUtils.escapeHtml4(documentCode.trim()));
		} else if (StringUtils.isNotEmpty(request.getParameter("bCode"))) {
			documentCode = URLDecoder.decode(request.getParameter("bCode"), Constants.DEFAULT_CHARSET);
			request.setAttribute("bCode", StringEscapeUtils.escapeHtml4(documentCode.trim()));
		}

		/*else if (StringUtils.isNotEmpty(request.getParameter("documentCode"))) {
			documentCode = URLDecoder.decode(request.getParameter("documentCode"), Constants.DEFAULT_CHARSET);
			request.setAttribute("documentCode", StringEscapeUtils.escapeHtml4(documentType.trim()));
		}*/

		String priority = "";
		if (StringUtils.isNotBlank(request.getParameter("priorityType"))) {
			priority=request.getParameter("priorityType");
			request.setAttribute("priorityType", request.getParameter("priorityType"));
		}

		String dateOption = request.getParameter("dateOption");
		String frmdate = request.getParameter("frmDate");
		String todate = request.getParameter("toDate");
		String volume = request.getParameter("volume");
		String issue = request.getParameter("issue");
		String firstPage = request.getParameter("firstPage");
		String journalName = request.getParameter("journalCode");
		String doi = request.getParameter("doi");
		request.setAttribute("jaypeedigitalArticleUrl", jaypeedigitalArticleUrl);
		//end of advance search form

		String filterDateOption = request.getParameter("filterDateOption");
		String filterFrmDate = request.getParameter("filterFromDate");
		String filterToDate = request.getParameter("filterToDate");
		//end of search page side filter panel
		String sortType = request.getParameter("sortType");

		String filterJournal = journals;
		if (StringUtils.isEmpty(filterJournal) && StringUtils.isNotEmpty(journalName)) {
			filterJournal = journalName;
		}

		//for pagination and number of records
		String numberOfResults = request.getParameter("numberResult");
		int numberResult = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			numberResult = Integer.parseInt(numberOfResults);
			request.setAttribute("numberResult", Constants.LOOP_INT_1);
		}

		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;

		if (request.getParameter("paginateValue") != null) {
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;
			}
		}

		
		searchDTO.setUrl(url);
		searchDTO.setSearchKey(searchValue);
		searchDTO.setFilterSearchKey(searchWithinResult);
		searchDTO.setId(doi);
		searchDTO.setAuthors(authors);
		searchDTO.setDateOptions(dateOption);
		if (StringUtils.isNotEmpty(filterDateOption)) {
			searchDTO.setDateOptions(filterDateOption);
		}
		searchDTO.setArticletitle(articletitle);

		/*if (StringUtils.isNotBlank(sortType) || StringUtils.isNotBlank(numberOfResults)) {
			if (searchJournal[0].split("!").length == 2) {
			searchDTO.setJournalCode(request.getParameter("jrcode"));
			searchDTO.setSearchJournal(null);
			} else {
				searchDTO.setSearchJournal(searchJournal);
			}
		} else {
		searchDTO.setSearchJournal(searchJournal);
		}*/
		searchDTO.setDocumentType(documentType);
		searchDTO.setFirstPage(firstPage);
		searchDTO.setVolume(volume);
		searchDTO.setIssue(issue);
		searchDTO.setIssn(isbn);
		if (StringUtils.isNotEmpty(type)) {
			searchDTO.setBookType(type);
		} else {
			searchDTO.setBookType(bookType);

		}
		if (StringUtils.isNotEmpty(todate)) {
			LocalDate toDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, todate);
			searchDTO.setToDate(toDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(filterToDate)) {
			LocalDate toDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, filterToDate);
			searchDTO.setToDate(toDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(frmdate)) {
			LocalDate fromDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, frmdate);
			searchDTO.setFrmDate(fromDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(filterFrmDate)) {
			LocalDate fromDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, filterFrmDate);
			searchDTO.setFrmDate(fromDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(journalFlag)) {
			searchDTO.setDocumentType(Constants.INFO_TYPE_ARTICLE);
		}

		if (sto != null && sto.getUser() != null) {
			if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENDOCRINE);
			}
			
			else if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENTPHARMA);
			}
			else if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ORGANSPHARMA);
			}
			else if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ORTHOSEARCH);
			}
			else if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				searchDTO.setCiplaGroup(Constants.IMEDOCRINE);
			}
			else if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.OBGYNCRINE);
			}
			request.setAttribute("customerType", sto.getUser().getCustomerType());
		}

		if (StringUtils.isNotEmpty(subject)) {
			searchDTO.setSubject(subject);
		} else if (StringUtils.isNotEmpty(speciality)) {
			searchDTO.setSubject(speciality);
		}
		if (StringUtils.isNotEmpty(sections)) {
			searchDTO.setSubjectCategory(sections);
		}
		if (StringUtils.isNotEmpty(docType)) {
			searchDTO.setDocumentType(docType);
		}
		if (StringUtils.isNotEmpty(frmPubYear)) {
			searchDTO.setPubYear(frmPubYear);
		}
		if (StringUtils.isNotEmpty(toPubYear)) {
			searchDTO.setToPubYear(toPubYear);
		}
		if (StringUtils.isNotEmpty(pubYear)) {
			searchDTO.setPubYear(pubYear);
		}
		if (StringUtils.isNotEmpty(toPubYear)) {
			searchDTO.setToPubYear(toPubYear);
		}
		searchDTO.setKeyword(keyWord);
		searchDTO.setStartCount(String.valueOf(startCount));
		searchDTO.setRowCount(String.valueOf(numberResult));

		if(StringUtils.isNotBlank(priority)) {
			searchDTO.setSort(priority);
		}else {
			searchDTO.setSort(sortType);
		}
		
		searchDTO.setFilterSubject(speciality);
		searchDTO.setFilterSubjectCategory(sections);
		searchDTO.setFilterAuthor(filterAuthor);
		//searchDTO.setPubYear(pubYear);
		//	searchDTO.setToPubYear(toPubYear);

		searchDTO.setDocumentCode(documentCode);
		//searchDTO.setDocumentType(documentType);
		if ("no".equals(getEnvironmentTypeStaging())) {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_LIVE);
		} else {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_STAGING);
		} 
		
		
		if(searchType.equalsIgnoreCase(SolrSearchType.BOOLEAN.name())) {
			searchDTO.setSearchType(SolrSearchType.BOOLEAN.name());
		}else {
			searchDTO.setSearchType(SolrSearchType.ADVANCED.name());	
		}
		getSearchResult().clear();
		SearchResultResponse searchResp = contentBrowseService.getSearchResult(request, searchDTO, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		setSearchResult(searchResp.getRes());
		
		searchResult.forEach(a -> {
			if (a.getArticleId() != null) {
				List<SubscriptionContent> pubMets = ISubscriptionService
						.getPubMetCitationTypeAndLogo(a.getArticleId().toString());
				Map<String, String> pubMetLogo = new LinkedHashMap<>();
				String pubMetRedirectionUrl = null;
				if (pubMets != null) {
					for (SubscriptionContent pubMet : pubMets) {

						if ((pubMet.getPubCitationLogo() != null && !pubMet.getPubCitationLogo().isEmpty())
								&& (pubMet.getPubCitationType() != null && !pubMet.getPubCitationType().isEmpty())) {
							String logo = ScholarStorResourceAccessUtil.getpubMetLogoUrl(pubMet.getPubCitationLogo(),
									pubMet.getPubCitationType(), getPublisherCode(), useAWSS3, cloudfrontURL);

							if(pubMet.getPubCitationCode() !=null && !pubMet.getPubCitationCode().isEmpty() ) {
								pubMetRedirectionUrl = pubMet.getPubBaseUrl()+ pubMet.getPubCitationCode();
								}else {
									pubMetRedirectionUrl = pubMet.getPubBaseUrl()+ pubMet.getPubCitationId();
								}
							pubMetLogo.put(logo, pubMetRedirectionUrl);
						}
					}
					a.setPubCitationLogoUrls(pubMetLogo);
				}
			}
		});
		java.util.Iterator<SearchResultFacet> searchFacteiterator = null;
		setMainTitleFacetList(searchResp.getMainTitleFacet());

		String[] documentTypeArray = documentType.split(",");
		List<SearchResultFacet> searchDocumentFacteList = searchResp.getDocumentTypeFacet();
		for (String keys : documentTypeArray) {
			if (StringUtils.isNotBlank(keys.trim())) {
				searchDocumentFacteList.clear();
				break;
			}
		}

		String[] subjectArray = speciality.split(",");
		List<SearchResultFacet> searchFacteList = searchResp.getSubjectFacet();
		for (String specialities : subjectArray) {

			if (StringUtils.isNotBlank(specialities.trim())) {

				searchFacteList.clear();
				break;
			}

			/*			searchFacteiterator = searchFacteList.iterator();
						while (searchFacteiterator.hasNext()) {
							SearchResultFacet searchFacet = searchFacteiterator.next();
							if (searchFacet.getFacetDisplayValue().equalsIgnoreCase(subject)) {
								searchFacteiterator.remove();
								break;
							}
						}*/
		}

		String[] subjectCategoryArray = sections.split(",");
		List<SearchResultFacet> searchCategoryFacteList = searchResp.getSubjectCategoryFacet();
		for (String subjectCategory : subjectCategoryArray) {
			if (StringUtils.isNoneBlank(subjectCategory.trim())) {

				searchCategoryFacteList.clear();
				break;
			}
			/*searchFacteiterator = searchCategoryFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().equalsIgnoreCase(subjectCategory)) {
					searchFacteiterator.remove();
					break;
				}
			}*/
		}

		String[] bookTypeArray = type.split(",");
		List<SearchResultFacet> bookTypeFacetList = searchResp.getBookTypeFacet();
		for (String booksType : bookTypeArray) {
			if (StringUtils.isNotEmpty(booksType.trim())) {

				bookTypeFacetList.clear();
				break;
			}
			/*searchFacteiterator = searchCategoryFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().equalsIgnoreCase(subjectCategory)) {
					searchFacteiterator.remove();
					break;
				}
			}*/

		}

		/* if (StringUtils.isNotEmpty(searchDTO.getAuthors())) {
			filterAuthor += "," + searchDTO.getAuthors();
		}
		String[] authorArray = filterAuthor.split(",");
		searchFacteList = searchResp.getAuthorFacet();

		for (String author : authorArray) {
			if (StringUtils.isNotBlank(author.trim())) {

				searchFacteList.clear();
				break;
			}
		} */
		List<SearchResultFacet> searchFacteList1 = searchResp.getAuthorFacet();
			searchFacteiterator = searchFacteList1.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(searchDTO.getAuthors().trim())) {
					searchFacteiterator.remove();
				}
				 if(searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(filterAuthor.trim())) {
					 searchFacteiterator.remove();
				 }
			}

		String[] pubYearArray = pubYear.split(",");
		searchFacteList = searchResp.getPubYearFacet();
		for (String pYear : pubYearArray) {
			searchFacteiterator = searchFacteList.iterator();
			while (searchFacteiterator.hasNext()) {
				SearchResultFacet searchFacet = searchFacteiterator.next();
				if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase(pYear.trim())) {
					searchFacteiterator.remove();
					break;
				}
			}
		}
		List<SearchResultFacet> documetTypeFacet = searchResp.getDocumentTypeFacet();

		Iterator<SearchResultFacet> documetTypeFacetIterator = documetTypeFacet.iterator();
		while (documetTypeFacetIterator.hasNext()) {
			SearchResultFacet searchFacet = documetTypeFacetIterator.next();
			if (searchFacet.getFacetDisplayValue().trim().equalsIgnoreCase("VideoAtlas")) {
				searchFacet.setFacetDisplayValue(Constants.INFO_TYPE_VIDEOATLAS);
			}

		}

		Collections.sort(searchResp.getAuthorFacet(), new SearchResultComparator());

		Collections.sort(searchResp.getDocumentTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResp.getBookTypeFacet(), new SearchResultComparator());
		Collections.sort(searchResp.getSubjectCategoryFacet(), new SearchResultComparator());
		Collections.sort(searchResp.getSubjectFacet(), new SearchResultComparator());
		//setKeyWordFacetList(searchResponse.getKeywordFacet());
		Comparator<SearchResultFacet> pubYearFacet = Collections.reverseOrder(new SearchResultComparator());
		Collections.sort(searchResp.getPubYearFacet(), pubYearFacet);
		setAuthorFacetList(searchResp.getAuthorFacet());
		setSubjectFacetList(searchResp.getSubjectFacet());
		setKeyWordFacetList(searchResp.getKeywordFacet());
		setPubYearFacetList(searchResp.getPubYearFacet());
		setBookTypeFacetList(searchResp.getBookTypeFacet());
		setSubjectCategoryFacetList(searchResp.getSubjectCategoryFacet());

		setDocumentTypeFacetList(searchResp.getDocumentTypeFacet());
		int sizeResult = searchResp.getNumFound();

		String journalCode = request.getParameter("jCode");
		fetchCommonDetails(request, journalCode);

		int loopNumber = Constants.LOOP_INT_10;
		if (StringUtils.isNotEmpty(numberOfResults)) {
			loopNumber = Integer.parseInt(numberOfResults);
		}

		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (sizeResult > loopNumber) {
			
			if (!StringUtils.isNoneEmpty(abstractArticle) && (!StringUtils.isNoneEmpty(jpdAbstractArticle))) {
				if (paginateValue > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}

			}else {
				if (paginateValue > 1) {
					paginationMap.put(Constants.ABS_PAGINATION_FIRST, "1");
					paginationMap.put(Constants.ABS_PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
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
			
			if(!StringUtils.isNoneEmpty(abstractArticle) && (!StringUtils.isNoneEmpty(jpdAbstractArticle))) {
					for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopArticle; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}
				if (paginateValue < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
			}else {
				if (paginateValue < count) {
					paginationMap.put(Constants.ABS_PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.ABS_PAGINATION_LAST, String.valueOf(count));
				}
			}			request.setAttribute("sizeResult", paginationMap);
		}

		//Check advance search filters
		if (StringUtils.isNotEmpty(dateOption)) {
			request.setAttribute("dateOption", dateOption);
		}
		if (StringUtils.isNotEmpty(frmdate) && StringUtils.isNotEmpty(todate)) {
			request.setAttribute("fromDate", frmdate);
			request.setAttribute("toDate", todate);
		}

		if (StringUtils.isNotEmpty(journalName)) {
			request.setAttribute("checkJournalCode", journalName);
		}
		if (searchDTO.getSearchKey() != null) {
			request.setAttribute("searchValue", StringEscapeUtils.escapeHtml4(searchValue));
		}
		int lastArtNumber = startCount + searchResult.size();
		startCount += Constants.LOOP_INT_1;

		request.setAttribute("dateOption", dateOption);
		request.setAttribute("todate", todate);
		request.setAttribute("frmdate", frmdate);
		request.setAttribute("filterDateOption", filterDateOption);
		request.setAttribute("filterFrmDate", filterFrmDate);
		request.setAttribute("filterToDate", filterToDate);
		request.setAttribute("FirstArticleNumber", startCount);
		request.setAttribute("lastArticleNumber", lastArtNumber);
		request.setAttribute("articleSize", sizeResult);
		request.setAttribute("searchfilterRecord", searchDTO);
		request.setAttribute("paginationCount", paginateValue);
		request.setAttribute("pagenos", numberOfResults);
		request.setAttribute("sortType", sortType);
		request.setAttribute("speciality", speciality);
		request.setAttribute("subject", subject);
		request.setAttribute("sections", sections);
		request.setAttribute("pubYear", pubYear);
		request.setAttribute("filterSearch", searchWithinResult);
		request.setAttribute("toPubYear", toPubYear);
		request.setAttribute("bookType", bookType);
		request.setAttribute("type", type);
		request.setAttribute("documentType", documentType);
		/*fetchCommonData(request)*/;
		// check its a journal code available or not if available then check domain name and journal code Association
		if(!((journalCode != null && journalCode.equalsIgnoreCase("all") )|| (journalCode != null && journalCode.equalsIgnoreCase("journalAll")))) {
		if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {
			/*if(!journalCode.equals("all")) {
				request.setAttribute("jCode", journalCode);	
			}*/
			String url = request.getServerName();
			if( !( (url.contains("sunrisegenxlibrary") || url.contains("entdigitallibrary") || url.contains("respiratorydigitallibrary") || url.contains("digitallibrary") || url.contains("physicianlibrary") || url.contains("ortholibrary") || url.contains("obgynhub")))){
			if (StringUtils.isNoneBlank(journalService.getJournalDomainDetail(journalCode, url, sto)) || journalCode.equalsIgnoreCase("all")) {
				if(StringUtils.isNoneEmpty(abstractArticle)) {
					abstractArticle();
					request.setAttribute("abstractArticle", abstractArticle);
					return ABSTRACTARTICLE;
				}else {
					if(StringUtils.isNoneEmpty(jpdAbstractArticle)) {
						abstractArticle();
						request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
						return JPDABSTRACTARTICLE;
					}	
				}
				return SUCCESS;
			}else {
				try {
					response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
				} catch (IOException e) {
					getLogger().debug("Filter Search : Journal Code Not Available Exception:==>"+e.getMessage());
				}
				return null;
					}
				}
			} 
		}
		if(StringUtils.isNoneEmpty(abstractArticle)) {
			abstractArticle();
			request.setAttribute("abstractArticle", abstractArticle);
			return ABSTRACTARTICLE;
		}else {
			if(StringUtils.isNoneEmpty(jpdAbstractArticle)) {
				abstractArticle();
				request.setAttribute("jpdAbstractArticle", jpdAbstractArticle);
				return JPDABSTRACTARTICLE;
			}	
		}
		return SUCCESS;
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

	public String exportSearchResults() throws UnsupportedEncodingException {
		HttpServletResponse responseObject = getResponse();
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		searchDTO = new SearchDTO();
		//Data from advance search form
		String journalname = "";
		String jCode = request.getParameter("jCode");
		if (StringUtils.isNotEmpty(request.getParameter("journalname"))) {
			journalname = request.getParameter("journalname").trim();
			request.setAttribute("journalname", journalname);
		}
		String bookName = "";
		if (StringUtils.isNotEmpty(request.getParameter("bookName"))) {
			bookName = request.getParameter("bookName").trim();
			request.setAttribute("bookName", bookName);
		}

		String journalFlag = request.getParameter("journalFlag");
		if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
			request.setAttribute("journalFlag", journalFlag);

		}

		String searchValue = "";
		if (StringUtils.isNotEmpty(request.getParameter("searchValue"))) {
			searchValue = URLDecoder.decode(request.getParameter("searchValue"), Constants.DEFAULT_CHARSET).trim();
		}

		String searchWithinResult = "";
		if (StringUtils.isNotEmpty(request.getParameter("searchWithinResult"))) {
			searchWithinResult = URLDecoder.decode(request.getParameter("searchWithinResult"), Constants.DEFAULT_CHARSET).trim();
		}

		String authors = "";
		if (StringUtils.isNotEmpty(request.getParameter("authors"))) {
			authors = URLDecoder.decode(request.getParameter("authors"), Constants.DEFAULT_CHARSET);
			request.setAttribute("author", StringEscapeUtils.escapeHtml4(authors.trim()));
		}

		String articletitle = "";
		if (StringUtils.isNotEmpty(request.getParameter("articletitle"))) {
			articletitle = URLDecoder.decode(request.getParameter("articletitle"), Constants.DEFAULT_CHARSET);
			request.setAttribute("articletitle", StringEscapeUtils.escapeHtml4(request.getParameter("articletitle")));
		}

		// search page side filter panel
		String journals = "";
		if (StringUtils.isNotEmpty(request.getParameter("journals"))) {
			journals = URLDecoder.decode(request.getParameter("journals"), Constants.DEFAULT_CHARSET);
		}
		String sections = "";
		if (StringUtils.isNotEmpty(request.getParameter("sections"))) {
			sections = URLDecoder.decode(request.getParameter("sections"), Constants.DEFAULT_CHARSET);
		}

		String docType = "";
		if (StringUtils.isNotBlank(request.getParameter("docType"))) {
			docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
			docType = docType.replaceAll("\\s+", "");
			request.setAttribute("docType", StringEscapeUtils.escapeHtml4(request.getParameter("docType")));
		}
		String subject = "";
		if (StringUtils.isNotBlank(request.getParameter("subject"))) {
			subject = URLDecoder.decode(request.getParameter("subject"), Constants.DEFAULT_CHARSET);
			request.setAttribute("subject", request.getParameter("subject"));
		}
		String frmPubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("frmPubYear"))) {
			frmPubYear = request.getParameter("frmPubYear");
			request.setAttribute("frmPubYear", frmPubYear);
		}

		String toPubYear = "";
		if (StringUtils.isNotBlank(request.getParameter("toPubYear"))) {

			toPubYear = request.getParameter("toPubYear");
			request.setAttribute("toPubYear", toPubYear);
		}
		String speciality = "";
		if (StringUtils.isNotEmpty(request.getParameter("speciality"))) {
			speciality = URLDecoder.decode(request.getParameter("speciality"), Constants.DEFAULT_CHARSET);
		}
		String filterAuthor = "";
		if (StringUtils.isNotEmpty(request.getParameter("authorList"))) {
			filterAuthor = URLDecoder.decode(request.getParameter("authorList"), Constants.DEFAULT_CHARSET);
			request.setAttribute("filterAuthor", filterAuthor);
		}

		String bookType = "";
		if (StringUtils.isNotEmpty(request.getParameter("bookType"))) {
			bookType = URLDecoder.decode(request.getParameter("bookType"), Constants.DEFAULT_CHARSET);
			request.setAttribute("bookType", StringEscapeUtils.escapeHtml4(request.getParameter("bookType")));
		}

		String filterDocumentType = "";

		if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
			filterDocumentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
			filterDocumentType = filterDocumentType.replaceAll("\\s+", "");
			request.setAttribute("documentType", filterDocumentType);
		}

		String keyWord = "";
		if (StringUtils.isNotEmpty(request.getParameter("keyword"))) {
			keyWord = URLDecoder.decode(request.getParameter("keyword"), Constants.DEFAULT_CHARSET);
			request.setAttribute("keyword", StringEscapeUtils.escapeHtml4(keyWord.trim()));
		}

		String pubYear = "";
		if (StringUtils.isNotEmpty(request.getParameter("pubYear"))) {
			pubYear = URLDecoder.decode(request.getParameter("pubYear"), Constants.DEFAULT_CHARSET);
			request.setAttribute("pubYear", StringEscapeUtils.escapeHtml4(pubYear.trim()));
		}
		String isbn = "";
		if (StringUtils.isNotEmpty(request.getParameter("isbn"))) {
			isbn = URLDecoder.decode(request.getParameter("isbn"), Constants.DEFAULT_CHARSET);
			request.setAttribute("isbn", StringEscapeUtils.escapeHtml4(isbn.trim()));
		}
		String documentType = "";
		if (StringUtils.isNotEmpty(request.getParameter("documentType"))) {
			documentType = URLDecoder.decode(request.getParameter("documentType"), Constants.DEFAULT_CHARSET);
			documentType = documentType.replaceAll("\\s+", "");
			request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(documentType.trim()));
		}
		String type = "";
		if (StringUtils.isNotEmpty(request.getParameter("type"))) {
			type = URLDecoder.decode(request.getParameter("type"), Constants.DEFAULT_CHARSET);
			request.setAttribute("type", StringEscapeUtils.escapeHtml4(type.trim()));
		}

		String documentCode = "";
		if ((StringUtils.isNotEmpty(jCode)) && !("journalAll".equalsIgnoreCase(jCode))) {
			documentCode = URLDecoder.decode(request.getParameter("jCode"), Constants.DEFAULT_CHARSET);
			request.setAttribute("jCode", StringEscapeUtils.escapeHtml4(documentCode.trim()));
		} else if (StringUtils.isNotEmpty(request.getParameter("bCode"))) {
			documentCode = URLDecoder.decode(request.getParameter("bCode"), Constants.DEFAULT_CHARSET);
			request.setAttribute("bCode", StringEscapeUtils.escapeHtml4(documentCode.trim()));
		}

		else if (StringUtils.isNotEmpty(request.getParameter("documentCode"))) {
			documentCode = URLDecoder.decode(request.getParameter("documentCode"), Constants.DEFAULT_CHARSET);
			request.setAttribute("documentCode", StringEscapeUtils.escapeHtml4(documentType.trim()));
		}

		
		// bolean search searchSpecific options 		
				String searchType = "";
				if (StringUtils.isNotEmpty(request.getParameter("searchType"))) {
					searchType =request.getParameter("searchType");
					searchType = searchType.replaceAll("\\s+", "");
					request.setAttribute("searchType", StringEscapeUtils.escapeHtml4(request.getParameter("searchType")));
				}

				String documentTypeOption = "";
				if (StringUtils.isNotBlank(request.getParameter("documentTypeOption"))) {
					documentTypeOption = URLDecoder.decode(request.getParameter("documentTypeOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setDocumentTypeOption(URLDecoder.decode(documentTypeOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("documentTypeOption", documentTypeOption);
				}
				String specialityOption = "";
				if (StringUtils.isNotBlank(request.getParameter("specialityOption"))) { 
					specialityOption = URLDecoder.decode(request.getParameter("specialityOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setSpecialityOption(URLDecoder.decode(specialityOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("specialityOption", specialityOption);

				}
				String isbnOption = "";
				if (StringUtils.isNotBlank(request.getParameter("isbnOption"))) {
					isbnOption = URLDecoder.decode(request.getParameter("isbnOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setIsbnOption(URLDecoder.decode(isbnOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("isbnOption", isbnOption);

				}
				String keywordOption = "";
				if (StringUtils.isNotBlank(request.getParameter("keywordOption"))) {
					keywordOption = URLDecoder.decode(request.getParameter("keywordOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setKeywordOption(URLDecoder.decode(keywordOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("keywordOption", keywordOption);
				}
				String articleTitleOption = "";
				if (StringUtils.isNotBlank(request.getParameter("articleTitleOption"))) {
					articleTitleOption = URLDecoder.decode(request.getParameter("articleTitleOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setArticleTitleOption(URLDecoder.decode(articleTitleOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("articleTitleOption", articleTitleOption);
				}
				String authorsOption = "";
				if (StringUtils.isNotBlank(request.getParameter("authorsOption"))) {
					authorsOption = URLDecoder.decode(request.getParameter("authorsOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setAuthorsOption(URLDecoder.decode(authorsOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("authorsOption", authorsOption);

				}
				String doiOption = "";
				if (StringUtils.isNotBlank(request.getParameter("doiOption"))) {
					doiOption = URLDecoder.decode(request.getParameter("doiOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setDoiOption(URLDecoder.decode(doiOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("doiOption", doiOption);

				}
				String volumeOption = "";
				if (StringUtils.isNotBlank(request.getParameter("volumeOption"))) {
					volumeOption = URLDecoder.decode(request.getParameter("volumeOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setVolumeOption(URLDecoder.decode(volumeOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("volumeOption", volumeOption);
				}
				String pubYearOption = "";
				if (StringUtils.isNotBlank(request.getParameter("pubYearOption"))) {
					pubYearOption = URLDecoder.decode(request.getParameter("pubYearOption"), Constants.DEFAULT_CHARSET);
					searchDTO.setPubYearOption(URLDecoder.decode(pubYearOption, Constants.DEFAULT_CHARSET));
					request.setAttribute("pubYearOption", pubYearOption);

				}

		
		String dateOption = request.getParameter("dateOption");
		String frmdate = request.getParameter("frmDate");
		String todate = request.getParameter("toDate");
		String volume = request.getParameter("volume");
		String issue = request.getParameter("issue");
		String firstPage = request.getParameter("firstPage");
		String journalName = request.getParameter("journalCode");
		String doi = request.getParameter("doi");
		//end of advance search form

		String filterDateOption = request.getParameter("filterDateOption");
		String filterFrmDate = request.getParameter("filterFromDate");
		String filterToDate = request.getParameter("filterToDate");
		//end of search page side filter panel
		String sortType = request.getParameter("sortType");

		String filterJournal = journals;
		if (StringUtils.isEmpty(filterJournal) && StringUtils.isNotEmpty(journalName)) {
			filterJournal = journalName;
		}

		String numberOfResults = request.getParameter("numberResult");
		String urls = request.getServerName();
		int numberResult;
		if(urls.contains("jaypeedigital")) {
			numberResult = 1000;
		}else {
			numberResult = 100;
		}
		 
		if (StringUtils.isNotEmpty(numberOfResults)) {
			numberResult = Integer.parseInt(numberOfResults);
		}

		int paginateValue = Constants.LOOP_INT_1;
		int startCount = Constants.LOOP_INT_0;

		if (request.getParameter("paginateValue") != null) {
			paginateValue = Integer.parseInt(request.getParameter("paginateValue"));
			if (paginateValue > Constants.LOOP_INT_1) {
				startCount = (paginateValue - Constants.LOOP_INT_1) * numberResult;
			}
		}

		
		searchDTO.setUrl(url);
		searchDTO.setSearchKey(searchValue);
		searchDTO.setFilterSearchKey(searchWithinResult);
		searchDTO.setId(doi);
		searchDTO.setAuthors(authors);
		searchDTO.setDateOptions(dateOption);
		if (StringUtils.isNotEmpty(filterDateOption)) {
			searchDTO.setDateOptions(filterDateOption);
		}
		searchDTO.setArticletitle(articletitle);

		searchDTO.setDocumentType(documentType);
		searchDTO.setFirstPage(firstPage);
		searchDTO.setVolume(volume);
		searchDTO.setIssue(issue);
		searchDTO.setIssn(isbn);
		if (StringUtils.isNotEmpty(type)) {
			searchDTO.setBookType(type);
		} else {
			searchDTO.setBookType(bookType);

		}
		if (sto != null && sto.getUser() != null) {
			if (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENDOCRINE);
			}
		
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ENTPHARMA);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ORGANSPHARMA);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.ORTHOSEARCH);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				searchDTO.setCiplaGroup(Constants.IMEDOCRINE);
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				searchDTO.setCiplaGroup(Constants.OBGYNCRINE);
			}
			request.setAttribute("customerType", sto.getUser().getCustomerType());
		}
		if (StringUtils.isNotEmpty(todate)) {
			LocalDate toDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, todate);
			searchDTO.setToDate(toDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(filterToDate)) {
			LocalDate toDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, filterToDate);
			searchDTO.setToDate(toDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(frmdate)) {
			LocalDate fromDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, frmdate);
			searchDTO.setFrmDate(fromDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(filterFrmDate)) {
			LocalDate fromDate = LocalDateUtil.convertStringToDate(Constants.DATE_FORMAT_1, filterFrmDate);
			searchDTO.setFrmDate(fromDate + Constants.HOUR_MINUTES_SECONDS);
		}
		if (StringUtils.isNotEmpty(journalFlag)) {
			searchDTO.setDocumentType(Constants.INFO_TYPE_ARTICLE);
		}

		if (StringUtils.isNotEmpty(subject)) {
			searchDTO.setSubject(subject);
		} else if (StringUtils.isNotEmpty(speciality)) {
			searchDTO.setSubject(speciality);
		}
		if (StringUtils.isNotEmpty(sections)) {
			searchDTO.setSubjectCategory(sections);
		}
		if (StringUtils.isNotEmpty(docType)) {
			searchDTO.setDocumentType(docType);
		}
		if (StringUtils.isNotEmpty(frmPubYear)) {
			searchDTO.setPubYear(frmPubYear);
		}
		if (StringUtils.isNotEmpty(toPubYear)) {
			searchDTO.setToPubYear(toPubYear);
		}
		if (StringUtils.isNotEmpty(pubYear)) {
			searchDTO.setPubYear(pubYear);
		}
		if (StringUtils.isNotEmpty(toPubYear)) {
			searchDTO.setToPubYear(toPubYear);
		}
		searchDTO.setKeyword(keyWord);
		searchDTO.setStartCount(String.valueOf(startCount));
		searchDTO.setRowCount(String.valueOf(numberResult));		
		searchDTO.setSort(sortType);
		searchDTO.setFilterSubject(speciality);
		searchDTO.setFilterSubjectCategory(sections);
		searchDTO.setFilterAuthor(filterAuthor);
		//searchDTO.setPubYear(pubYear);
		//	searchDTO.setToPubYear(toPubYear);

		searchDTO.setDocumentCode(documentCode);
		//searchDTO.setDocumentType(documentType);
		if ("no".equals(getEnvironmentTypeStaging())) {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_LIVE);
		} else {
			searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_STAGING);
		}
		if(searchType.equalsIgnoreCase(SolrSearchType.BOOLEAN.name())) {
			searchDTO.setSearchType(SolrSearchType.BOOLEAN.name());
		}else {
			searchDTO.setSearchType(SolrSearchType.ADVANCED.name());	
		}

		getSearchResult().clear();
		SearchResultResponse searchResp = contentBrowseService.getSearchResult(request, searchDTO, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		List<SearchResultDTO> searchResults = searchResp.getRes();
		try {
			@SuppressWarnings("resource")
			Workbook workbook = new HSSFWorkbook();
			String excelName = "SearchResultsFor_" + searchValue;
			setContentType("application/vnd.ms-excel");
			//	responseObject.setHeader("Content-Disposition", "attachment;filename = " + excelName + ".xls");

			responseObject.setCharacterEncoding("utf-8");
			//workbook.createName();
			Sheet sheet = workbook.createSheet();
			// create style for header cells
			//HSSFCellStyle style = (HSSFCellStyle) workbook.createCellStyle();
			Font font = workbook.createFont();
			CellStyle style = workbook.createCellStyle();
			font.setFontName("Arial");
			//	style.setFillBackgroundColor((short) 10);
			//style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			//	style.setFillBackgroundColor((short) 0);
			font.setBold(true);
			font.setColor(IndexedColors.BLACK.getIndex());
			style.setAlignment(HorizontalAlignment.CENTER);

			// create header row
			Row header = sheet.createRow(0);
			//	style = header.getRowStyle();
			style.setFont(font);
			header.createCell(0).setCellValue("ISBN/ISSN");
			header.getCell(0).setCellStyle(style);

			header.createCell(1).setCellValue("Content Type");
			header.getCell(1).setCellStyle(style);

			header.createCell(2).setCellValue("Title");
			header.getCell(2).setCellStyle(style);

			header.createCell(3).setCellValue("SubTitle");
			header.getCell(3).setCellStyle(style);

			header.createCell(4).setCellValue("PubYear");
			header.getCell(4).setCellStyle(style);

			header.createCell(5).setCellValue("DOI");
			header.getCell(5).setCellStyle(style);
			header.createCell(6).setCellValue("Type");
			header.getCell(6).setCellStyle(style);
			header.createCell(7).setCellValue("AuthorName");
			header.getCell(7).setCellStyle(style);

			int rowCount = 1;
			for (SearchResultDTO searchResponse : searchResults) {
				Row aRow = sheet.createRow(rowCount++);
				if(searchResponse.getIsbn()!= null) {
					aRow.createCell(0).setCellValue(searchResponse.getIsbn());	
				}else if(searchResponse.getIssn() != null) {
					aRow.createCell(0).setCellValue(searchResponse.getIssn());
				}else {
					aRow.createCell(0).setCellValue("");
				}
				aRow.createCell(1).setCellValue(searchResponse.getDocumentType());
				aRow.createCell(2).setCellValue(searchResponse.getTitle());
				aRow.createCell(3).setCellValue(searchResponse.getMainTitle());

				aRow.createCell(4).setCellValue(searchResponse.getPubYear());
				aRow.createCell(5).setCellValue(searchResponse.getDoi());
				aRow.createCell(6).setCellValue(searchResponse.getType());
				if (searchResponse.getAuthor() != null) {
					aRow.createCell(7).setCellValue(StringUtils.join(searchResponse.getAuthor(), ", "));
				}

			}
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			workbook.write(baos);
			setInputStream(new ByteArrayInputStream(baos.toByteArray()));
			setFileName(excelName + ".xls");
		} catch (Exception e) {
			getLogger().debug("Class: SearchAction Method: ExportSearchResult(): ");
		}

		return SUCCESS;

	}

	@Action(value = "saveSearchResult", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}"), @Result(name = INPUT, type = FREEMARKER, location = "ftl/search.ftl") })
	public String saveSearchResult() {
		HttpServletRequest request = getRequest();

		UserSavedSearch userSavedSearch = new UserSavedSearch();
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			userSavedSearch.setUserId(user.getUserId());
		}
		PublisherDTO publisher = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		String filterSearch = request.getParameter("facet");
		String searchKeyword = request.getParameter("searchValue");
		userSavedSearch.setSearchFilter(filterSearch);
		userSavedSearch.setSearchKeyword(searchKeyword);
		userSavedSearch.setPublisherId(Long.valueOf(publisher.getPublisherId()));

		if (sto != null && sto.getUser() != null) {

			request.setAttribute("customerType", sto.getUser().getCustomerType());
		}

		if (userAccountService.userSavedSearch(userSavedSearch) > 0) {
			setRedirectionUrl("myAccount/savedSearches");
		} else {
			getLogger().debug("Class: SearchActionAction Method: saveUserSearchResult(): ");
			setAjaxResponse("Un-Successful");
			return INPUT;
		}
		return SUCCESS;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	public InputStream getInputStream() {
		return inputStream;
	}

	public void setInputStream(InputStream inputStream) {
		this.inputStream = inputStream;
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


	public String abstractArticle() {
		HttpServletRequest request = getRequest();
		String serverName = request.getServerName();
		String journalCode = "";
		String result = request.getParameter("jCode").trim();
		journalCode = result.split("/")[0];
		request.setAttribute("jCode", journalCode);

		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		Long journalId = journalDetails.getJournalId();
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(
					ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);
		List<LabelValue> volumeList = journalService.fetchVolumeList(journalId);
		List<Integer> volumeYear = new ArrayList<Integer>();
		List<Integer> volumeLabel = new ArrayList<Integer>();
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
			volIssueList.put(forVol, issueList);
		}
		request.setAttribute("volIssue", volIssueList);
		request.setAttribute("volumeList", volumeLabel);
		request.setAttribute("issueList", issueList);
		Issue issueVolumeDetails = getLatestIssueDetails(journalCode);
		List<Article> articleList = null;
		ArrayList<Long> articleIdList = null;
		if (issueVolumeDetails != null) {
			articleList = contentBrowseService.getPublicationArticlesList(issueVolumeDetails.getIssueId());
			String commaSeparatedIDs = ScholarStorUtilities.convertToArticleIDs(articleList);
			Map<Long, String> articleKeywordsMap = contentBrowseService.getArticleKewords(commaSeparatedIDs);
			if (CollectionUtils.isNotEmpty(articleList)) {
				articleIdList = new ArrayList<>();
				StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
				secureCommonPath.append(journalDetails.getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(journalCode).append(FILE_SEP);
				secureCommonPath.append(issueVolumeDetails.getVolumeNumber()).append(FILE_SEP).append(issueVolumeDetails.getNumber()).append(FILE_SEP);
				articleList.forEach(a -> {
					HighlightedFigure highlightedFigure = contentBrowseService.getHighlightedFigure(a.getArticleDoi());
					a.setImageAbsPath(highlightedFigure != null	? ScholarStorResourceAccessUtil.getArticleAbsImage(highlightedFigure.getImage(),getUseAWSS3(), getCloudfrontURL()) : "/assets/img/featured-icon.png");
					List<ArticleRefData> articleRefDataList = contentBrowseService.getArticleReferenceDataByArticleId(a.getArticleId());
					a.setReferenceData(articleRefDataList);
					a.setDisplayTitle(a.getTitle());
					if (articleKeywordsMap != null) {
						a.setArticleKeywords(articleKeywordsMap.get(a.getArticleId()));
					}
					a.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(a.getTitle().replaceAll("\\\\", ""),900000, ' ', ' ', Constants.ELLIPSIS));
					a.setPdfExist(false);
					boolean pdfExist = ScholarStorResourceAccessUtil.getArticlePDFFileExist(getTemplatePath(),secureCommonPath.toString() + a.getFolderName() + FILE_SEP, "", a.getFileNamePrefix(),".pdf", getUseAWSS3(), getS3Detail());
					if (pdfExist) {
						a.setPdfExist(true);
					}
				});
			}
			request.setAttribute("articleList", articleList);
			request.setAttribute("issueDetails", issueVolumeDetails);
		}
		List<Editor> editorsList = journalService.getAllEditors(journalCode);
		request.setAttribute("editorsList", editorsList);

		return SUCCESS;
	}
 }