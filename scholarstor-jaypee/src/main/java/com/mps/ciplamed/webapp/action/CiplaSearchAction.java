package com.mps.ciplamed.webapp.action;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.book.service.BookService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.comparator.SearchResultComparator;
import com.mps.common.enums.SolrSearchType;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.User;
import com.mps.common.model.UserSavedSearch;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.service.UserAccountService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

/*@InterceptorRef("ciplaAuthenticationInterceptor")*/
public class CiplaSearchAction extends BaseAction {
	/**
	 *
	 */
	private static final Logger log = LogManager.getLogger(CiplaSearchAction.class);
	private static final long serialVersionUID = 5868901345396900092L;

	@Autowired
	private ContentBrowseService contentBrowseService;
	@Autowired
	private UserAccountService userAccountService;
	@Autowired
	SubjectCategoryService subjectCategoryService;
	@Autowired
	CiplaBrowseService ciplaBrowseService;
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

	@Action(value = "ciplaSearchAction",
			interceptorRefs = { @InterceptorRef("searchAnalyticsInterceptor") },
			results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl"), @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl") })
	public String ciplaSearchAction() {

		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(getRequest());

		int paginateValue = 1;
		String journalCode = request.getParameter("jCode");
		String bookCode = request.getParameter("bCode");
		fetchCommonDetails(request, journalCode);
		String journalFlag = request.getParameter("journalFlag");
		String searchTypeFlag = request.getParameter("searchTypeFlag");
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
		if (StringUtils.isNotEmpty(request.getParameter("searchTerm"))) {
			try {
				encodedSearchTerm = StringEscapeUtils.escapeHtml4(request.getParameter("searchTerm"));
				searchTerm = URLDecoder.decode(request.getParameter("searchTerm"), Constants.DEFAULT_CHARSET);
			} catch (UnsupportedEncodingException e) {
				log.debug("Class: searchAction   Method: searchAction()" + e);
			}
		}

		searchDTO = new SearchDTO();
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
			searchDTO.setSearchType(SolrSearchType.SIMPLE.name());
			searchDTO.setSearchOpt(" ");
			searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
			searchDTO.setRowCount(Constants.SEARCH_END_COUNT);

			if (StringUtils.isNotBlank(searchTypeFlag) && !searchTypeFlag.equalsIgnoreCase("all")) {

				if (searchTypeFlag.equalsIgnoreCase("Case")) {
					searchTypeFlag = "Bookcase";
				}
				documentType = StringEscapeUtils.escapeHtml4(searchTypeFlag.trim());
				searchDTO.setDocumentType(searchTypeFlag);
				request.setAttribute("documentType", StringEscapeUtils.escapeHtml4(searchTypeFlag.trim()));
			}
			if (StringUtils.isNotEmpty(journalFlag) || (StringUtils.isNotEmpty(searchTypeFlag) && searchTypeFlag.equalsIgnoreCase("Journal"))) {
				searchDTO.setDocumentType("Article");
				request.setAttribute("documentType", "Article");
			} else {
				searchDTO.setDocumentCode(journalCode);
			}
		}
		if (StringUtils.isNotEmpty(bookCode)) {
			searchDTO.setDocumentCode(bookCode);
		}
		searchDTO.setCiplaGroup(sto.getUser().getSpeciality());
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
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		request.setAttribute("user",sto.getUser());//SCHOLARSTOR-1098 (User Access Checked)
		return SUCCESS;
	}

	@Action(value = "ciplaSearchAdvanceAction", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/advSearch.ftl"), @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl") })
	public String ciplaSearchAdvanceAction() {
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			String journalCode = request.getParameter("jCode");
			List<SubjectCategoryData> subjectList = ciplaBrowseService.getSecondLevelSubjectCategories(false, sto.getUser().getSpeciality());
			getRequest().setAttribute("subjectList", subjectList);
			String journalFlag = request.getParameter("journalFlag");
			if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
				request.setAttribute("journalFlag", journalFlag);
			}
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			fetchCommonDetails(request, journalCode);
			/*fetchCommonData(request)*/;
		}
		return SUCCESS;
	}

	@Action(value = "ciplaSearchAdvanceResult",
			interceptorRefs = {@InterceptorRef("searchAnalyticsInterceptor") },
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/search/advSearch.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl") })
	public String advanceSearchResult() throws UnsupportedEncodingException {

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(getRequest());
		HttpServletRequest request = ServletActionContext.getRequest();

		String journalCode = request.getParameter("jCode");
		String volJrName = null;
		fetchCommonDetails(request, journalCode);

		String journalFlag = request.getParameter("journalFlag");
		if (StringUtils.isNotBlank(journalCode) && journalCode.equalsIgnoreCase("journalAll")) {
			journalFlag = journalCode;
		}

		if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
			request.setAttribute("journalFlag", journalFlag);
		}
		searchDTO = new SearchDTO();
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
			searchDTO.setSubject(URLDecoder.decode(request.getParameter("subject"), Constants.DEFAULT_CHARSET));
			request.setAttribute("subject", StringEscapeUtils.escapeHtml4(searchDTO.getSubject()));
		}

		if (StringUtils.isNotBlank(request.getParameter("docType"))) {
			String docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
			docType = docType.replaceAll("\\s+", "");
			searchDTO.setDocumentType(docType);
			request.setAttribute("docType", docType);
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
		searchDTO.setCiplaGroup(sto.getUser().getSpeciality());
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
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		request.setAttribute("user",sto.getUser());// for Adv Search SCHOLARSTOR-1098
		/*fetchCommonData(request)*/;
		return SUCCESS;

	}

	@Action(value = "ciplaSearchBooleanSearchResult",
			interceptorRefs = { @InterceptorRef("searchAnalyticsInterceptor") },
			results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/search/advSearch.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl") })

	public String ciplaSearchBooleanSearchResult() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String journalCode = request.getParameter("jCode");
		fetchCommonDetails(request, journalCode);

		String journalFlag = request.getParameter("journalFlag");
		if (StringUtils.isNotBlank(journalCode) && journalCode.equalsIgnoreCase("journalAll")) {
			journalFlag = journalCode;
		}

		if (StringUtils.isNotBlank(journalFlag) && "journalAll".equalsIgnoreCase(journalFlag.trim())) {
			request.setAttribute("journalFlag", journalFlag);
		}
		searchDTO = new SearchDTO();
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
			searchDTO.setSubject(URLDecoder.decode(request.getParameter("subject"), Constants.DEFAULT_CHARSET));
			request.setAttribute("subject", StringEscapeUtils.escapeHtml4(searchDTO.getSubject()));
		}

		if (StringUtils.isNotBlank(request.getParameter("docType"))) {
			String docType = URLDecoder.decode(request.getParameter("docType"), Constants.DEFAULT_CHARSET);
			docType = docType.replaceAll("\\s+", "");
			searchDTO.setDocumentType(docType);
			request.setAttribute("docType", docType);
		}
		String keyWord = "";
		if (StringUtils.isNotBlank(request.getParameter("keyword"))) {
			keyWord = URLDecoder.decode(request.getParameter("keyword"), Constants.DEFAULT_CHARSET);
			searchDTO.setKeyword(keyWord);
			request.setAttribute("keyword", StringEscapeUtils.escapeHtml4(keyWord.trim()));
		}

		if (StringUtils.isNotBlank(request.getParameter("subCategory"))) {
			searchDTO.setSubjectCategory(URLDecoder.decode(request.getParameter("subCategory"), Constants.DEFAULT_CHARSET));
			request.setAttribute("subCategory", StringEscapeUtils.escapeHtml4(searchDTO.getSubjectCategory()));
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

		if (StringUtils.isNotBlank(request.getParameter("documentTypeOption"))) {
			searchDTO.setDocumentTypeOption(URLDecoder.decode(request.getParameter("documentTypeOption"), Constants.DEFAULT_CHARSET));

		}

		if (StringUtils.isNotBlank(request.getParameter("specialityOption"))) {
			searchDTO.setSpecialityOption(URLDecoder.decode(request.getParameter("specialityOption"), Constants.DEFAULT_CHARSET));

		}
		if (StringUtils.isNotBlank(request.getParameter("keywordOption"))) {
			searchDTO.setKeywordOption(URLDecoder.decode(request.getParameter("keywordOption"), Constants.DEFAULT_CHARSET));

		}
		if (StringUtils.isNotBlank(request.getParameter("isbnOption"))) {
			searchDTO.setIsbnOption(URLDecoder.decode(request.getParameter("isbnOption"), Constants.DEFAULT_CHARSET));

		}

		if (StringUtils.isNotBlank(request.getParameter("articleTitleOption"))) {
			searchDTO.setArticleTitleOption(URLDecoder.decode(request.getParameter("articleTitleOption"), Constants.DEFAULT_CHARSET));
		}

		if (StringUtils.isNotBlank(request.getParameter("authorsOption"))) {
			searchDTO.setAuthorsOption(URLDecoder.decode(request.getParameter("authorsOption"), Constants.DEFAULT_CHARSET));

		}

		if (StringUtils.isNotBlank(request.getParameter("doiOption"))) {
			searchDTO.setDoiOption(URLDecoder.decode(request.getParameter("doiOption"), Constants.DEFAULT_CHARSET));

		}

		if (StringUtils.isNotBlank(request.getParameter("volumeOption"))) {
			searchDTO.setVolumeOption(URLDecoder.decode(request.getParameter("volumeOption"), Constants.DEFAULT_CHARSET));
		}

		if (StringUtils.isNotBlank(request.getParameter("pubYearOption"))) {
			searchDTO.setPubYearOption(URLDecoder.decode(request.getParameter("pubYearOption"), Constants.DEFAULT_CHARSET));

		}
		searchDTO.setCiplaGroup(sto.getUser().getSpeciality());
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

		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		request.setAttribute("user",sto.getUser());// for Adv Search SCHOLARSTOR-1098
		/*fetchCommonData(request)*/;

		return SUCCESS;

	}

	private void fetchCommonDetails(HttpServletRequest request, String journalCode) {

		if (StringUtils.isNotEmpty(journalCode) && !"journalAll".equalsIgnoreCase(journalCode)) {
			request.setAttribute("jCode", journalCode);
			Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
			Long journalId = journalDetails.getJournalId();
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

	@Action(value = "ciplaSearchFilterSearch",results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/home.ftl"), @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/search/search.ftl") })
	public String ciplaSearchfilterSearch() throws UnsupportedEncodingException {
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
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

			//for pagination and number of records
			String numberOfResults = request.getParameter("numberResult");
			int numberResult = Constants.LOOP_INT_10;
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

			searchDTO = new SearchDTO();
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchValue);
			searchDTO.setFilterSearchKey(searchWithinResult);
			searchDTO.setCiplaGroup(sto.getUser().getSpeciality());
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
			searchDTO.setSearchType(SolrSearchType.ADVANCED.name());

			getSearchResult().clear();
			SearchResultResponse searchResp = contentBrowseService.getSearchResult(request, searchDTO, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			setSearchResult(searchResp.getRes());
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

			if (StringUtils.isNotEmpty(searchDTO.getAuthors())) {
				filterAuthor += "," + searchDTO.getAuthors();
			}
			String[] authorArray = filterAuthor.split(",");
			searchFacteList = searchResp.getAuthorFacet();

			for (String author : authorArray) {
				if (StringUtils.isNotBlank(author.trim())) {

					searchFacteList.clear();
					break;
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

			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user",sto.getUser());//SCHOLARSTOR-1098 (User Access Checked)
			/*fetchCommonData(request)*/;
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

	public String ciplaSearchExportResults() throws UnsupportedEncodingException {
		HttpServletResponse responseObject = getResponse();
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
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
			int numberResult = 2000;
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

			searchDTO = new SearchDTO();
			searchDTO.setUrl(url);
			searchDTO.setSearchKey(searchValue);
			searchDTO.setFilterSearchKey(searchWithinResult);
			searchDTO.setCiplaGroup(sto.getUser().getSpeciality());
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
			searchDTO.setSearchType(SolrSearchType.ADVANCED.name());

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
					aRow.createCell(0).setCellValue(searchResponse.getIsbn());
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
				request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
				setInputStream(new ByteArrayInputStream(baos.toByteArray()));
				setFileName(excelName + ".xls");
			} catch (Exception e) {
				getLogger().debug("Class: SearchAction Method: ExportSearchResult(): ");
			}
		}
		return SUCCESS;

	}

	@Action(value = "ciplaSaveSearchResult", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}"), @Result(name = INPUT, type = FREEMARKER, location = "ftl/search.ftl") })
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
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		if (userAccountService.userSavedSearch(userSavedSearch) > 0) {
			setRedirectionUrl("ciplaUserAccount/savedSearches");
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

}
