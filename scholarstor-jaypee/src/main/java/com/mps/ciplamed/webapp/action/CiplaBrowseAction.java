package com.mps.ciplamed.webapp.action;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.WordUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.book.model.Book;
import com.mps.book.model.BookResourceBean;
import com.mps.book.model.BookVolumes;
import com.mps.book.model.Chapter;
import com.mps.book.model.Section;
import com.mps.book.service.BookService;
import com.mps.book.service.ChapterService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.cases.model.BookCase;
import com.mps.cases.service.CaseService;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.Contributor;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Editor;
import com.mps.common.model.ImageBank;
import com.mps.common.model.LabelValue;
import com.mps.common.model.RatingReview;
import com.mps.common.model.ReaderNotes;
import com.mps.common.model.Role;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.User;
import com.mps.common.service.SubjectService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.mcq.model.MCQ;
import com.mps.mcq.model.MCQExamQuestion;
import com.mps.mcq.model.MCQExamResult;
import com.mps.mcq.model.MCQSubject;
import com.mps.mcq.service.MCQService;
import com.mps.video.model.Range;
import com.mps.video.model.Video;
import com.mps.video.util.VideoResourceUtil;

/*@InterceptorRef("ciplaAuthenticationInterceptor")*/
public class CiplaBrowseAction extends BaseAction {

	private static final long serialVersionUID = -5756262554792376216L;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	@Value("${recent.no.of.videos}")
	private String recentCount;

	@Value("${solr.url}")
	private String url;

	@Value("${use.aws.s3}")
	private String useAWSS3;
	
	@Value("${cloudfront.url}")
	private String cloudfrontURL;

	@Autowired
	private ChapterService chapterService;

	@Autowired
	private CiplaBrowseService ciplaBrowseService;

	@Autowired
	FavouriteService favouriteService;
	@Autowired
	private SubjectService subjectService;
	@Autowired
	private MCQService mcqService;

	@Autowired
	private BookService bookService;

	public static final String FILE_SEP = "/";

	@Autowired
	private CaseService caseService;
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
	private User user;

	private String id;
	private String downloadFile;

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

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	public List<SearchResultDTO> getSearchResult() {
		return searchResult;
	}

	public void setSearchResult(List<SearchResultDTO> searchResult) {
		this.searchResult = searchResult;
	}

	public List<SearchResultFacet> getMainTitleFacetList() {
		return mainTitleFacetList;
	}

	public void setMainTitleFacetList(List<SearchResultFacet> mainTitleFacetList) {
		this.mainTitleFacetList = mainTitleFacetList;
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

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	private List<SearchResultFacet> pubYearFacetList = new ArrayList<>();
	private List<SearchResultFacet> bookTypeFacetList = new ArrayList<>();

	@Action(value = "ciplaBooks", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/book/books.ftl") })
	public String fetchCiplaBooks() {
		HttpServletRequest request = getRequest();

		/*List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);*/
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();
			request.setAttribute("selectedCategory", category);

			List<String> bookSpecialities = ciplaBrowseService.getAllBookSubjects(category);
			request.setAttribute("bookSpecialities", bookSpecialities);

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";	
//		 	SCHOLARSTOR-1350		
			String sortType = request.getParameter("sortType"); 
			request.setAttribute("sortType", sortType);

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
//		 	SCHOLARSTOR-1350
			List<Book> books = ciplaBrowseService.getCiplaBooksList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType);
			if (CollectionUtils.isNotEmpty(books)) {
			request.setAttribute("books", books);

			int total = ciplaBrowseService.getCiplaBooksCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory);
			request.setAttribute("total", total);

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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
			request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	@Action(value = "ciplaBooksSeries", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/bookSeries.ftl") })
	public String ciplaBooksSeriesList() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			List<ArtifactCollection> bookSeries = ciplaBrowseService.getCiplaBookSeriesList(sto.getUser().getSpeciality(), getUseAWSS3(), getCloudfrontURL());

			request.setAttribute("bookSeriesList", bookSeries);
			request.setAttribute("isCipla", "Y");
			/*savePropertiesInSession(request);
			fetchCommonData(request);*/
		}
		return SUCCESS;
	}

	@Action(value = "ciplaBooksBrowse", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/book/booksBrowse.ftl") })
	public String ciplaBooksBrowse() {
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();
			request.setAttribute("selectedCategory", category);

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
			
			String sortType = request.getParameter("sortType"); 
			request.setAttribute("sortType", sortType);
			
			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
//		 	SCHOLARSTOR-1350
	    	List<Book> books = ciplaBrowseService.getCiplaBooksList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType);
			request.setAttribute("books", books);

			if (CollectionUtils.isNotEmpty(books)) {
				request.setAttribute("books", books);

				int total = ciplaBrowseService.getCiplaBooksCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory);
				request.setAttribute("total", total);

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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	@Action(value = "ciplaJournals", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/journals.ftl") })
	public String fetchCiplaJournals() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {

			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			String category = sto.getUser().getSpeciality();
			request.setAttribute("selectedCategory", category);
			List<String> journalSpecialities = ciplaBrowseService.getAllCiplaJournalSubjects(category);
			request.setAttribute("journalSpecialities", journalSpecialities);

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "Editor";	
			
//		 	SCHOLARSTOR-1350 
			String sortType = request.getParameter("sortType"); 
			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
//		 	SCHOLARSTOR-1350 
			List<Journal> journalListByCategory = ciplaBrowseService.getCiplaJournalListByCategory(category, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType);
			request.setAttribute("journals", journalListByCategory);
			if (CollectionUtils.isNotEmpty(journalListByCategory)) {
			int total = ciplaBrowseService.getCiplaJournalListByCategoryCount(category, childCategory);
			request.setAttribute("total", total);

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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
			/*savePropertiesInSession(request);
			fetchCommonData(request);*/
		}
		return SUCCESS;
	}

	@Action(value = "ciplaJournalsBrowse", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/journal/journalsBrowse.ftl") })
	public String fetchCiplaJournalsBrowse() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {

			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
			request.setAttribute("selectedCategory", category);

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "editors"; 
//		 	SCHOLARSTOR-1350 
			String sortType = request.getParameter("sortType"); 
			request.setAttribute("sortType", sortType);
			
			

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
//		 	SCHOLARSTOR-1350 
			List<Journal> journals = ciplaBrowseService.getCiplaJournalListByCategory(category, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType);
			request.setAttribute("journals", journals);

			if (CollectionUtils.isNotEmpty(journals)) {
				int total = ciplaBrowseService.getCiplaJournalListByCategoryCount(category, childCategory);
				request.setAttribute("total", total);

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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		return SUCCESS;
	}

	@Action(value = "ciplaBooksDetail",
			interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor"), @InterceptorRef("bookAccessAnalyticsInterceptor") },
			results = { @Result(name = "success", type = "freemarker", location = "ftl/book/bookDetails.ftl"), @Result(name = ERROR, location = "webapp/error.jsp") })
	public String ciplaBooksDetail() {
		getLogger().debug("Inside CiplaBrowseAction.bookDetails()");
		int isbnAccessCount = 0;
		HttpServletRequest request = getRequest();
		String isbn = request.getParameter("isbn");
		List<Long> favouriteList = null;
		String category = null;
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Book");
			request.setAttribute("user", sto.getUser());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			category = sto.getUser().getSpeciality();
		
		isbnAccessCount = ciplaBrowseService.getIsbnAccessCheck(isbn, category);
		if (isbnAccessCount < 1) {
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			getLogger().debug(" This ISBN =>:" + isbn + " haven't Access Permission");
				return ERROR;
		} else {
			getLogger().debug(" This ISBN =>:" + isbn + " have a Access Permission");
		Book bookDetail = ciplaBrowseService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		if (bookDetail != null) {
			if (CollectionUtils.isNotEmpty(favouriteList)) {

				if (favouriteList.contains(bookDetail.getBookId())) {
					bookDetail.setIsFavourite("Y");
				}
			}
		}

		request.setAttribute("book", bookDetail);
			request.setAttribute("identifier", getHomePageUrl() + "/ciplaBooks/" + bookDetail.getIsbn());
		String bookContentType = bookDetail.getContentType();

		Long bookId = bookDetail.getBookId();

		Map<String, String> bookSettingMap = ciplaBrowseService.getBookSettings(bookId);
		request.setAttribute("bookSettingMap", bookSettingMap);

		ArtifactCollection bookSeries = ciplaBrowseService.getCollectionDetailsByArtifactId(bookContentType, bookId, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("bookSeries", bookSeries);

		List<BookVolumes> bookVolumeList = ciplaBrowseService.getBookVolume(bookId);
		List<Section> sectionList = null;

		if (CollectionUtils.isNotEmpty(bookVolumeList)) {
			sectionList = ciplaBrowseService.getBookSectionsByVolume(bookId, bookContentType, bookVolumeList.get(0).getVolumeId());
			request.setAttribute("bookVolumeList", bookVolumeList);
		} else {
			sectionList = ciplaBrowseService.getBookSections(bookId, bookContentType);

		}
		request.setAttribute("sectionList", sectionList);

		List<Contributor> bookContributors = ciplaBrowseService.getBookContributors(bookId);
		request.setAttribute("bookContributors", bookContributors);

				if (CollectionUtils.isNotEmpty(bookVolumeList)) {
			List<Chapter> chapterList = ciplaBrowseService.getChaptersByVolume(bookId, bookVolumeList.get(0).getVolumeId(), request);
					//checkS3PdfAvailability(chapterList);
			request.setAttribute("chapterList", chapterList);
		} else {
			List<Chapter> chapterList = ciplaBrowseService.getChapterList(bookId, request);
					//checkS3PdfAvailability(chapterList);
			request.setAttribute("chapterList", chapterList);
		}
		List<Video> videoList = null;
		if (CollectionUtils.isNotEmpty(sectionList) && CollectionUtils.isNotEmpty(bookVolumeList)) {
			videoList = ciplaBrowseService.getVideosByBookAndVolumeId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, bookVolumeList.get(0).getVolumeId(), request);
			request.setAttribute("videoList", videoList);
		} else {
			videoList = ciplaBrowseService.getVideosByBookId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, request);
			request.setAttribute("videoList", videoList);
		}

		List<Book> relatedBooks = ciplaBrowseService.getRelatedBooksBySpecialty(bookId, sto.getUser().getSpeciality(), 10, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("relatedBooks", relatedBooks);

		String reviewType = Constants.INFO_TYPE_BOOK;
		/* Pagination For Rating Review Details. */

		getRequest().setAttribute("startCount", defaultNoOfItems);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<RatingReview> submitReview = ciplaBrowseService.getReviewStatusDetails(bookId, reviewType, startCount, itemPerPage);
		request.setAttribute("submitReviewDetails", submitReview);

		if (CollectionUtils.isNotEmpty(submitReview)) {
			getRequest().setAttribute("submitReviewDetails", submitReview);
			int totalsize = ciplaBrowseService.getRatingReviewCount(bookId, reviewType);
			int total = totalsize;
			request.setAttribute("total", total);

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
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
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
		} else {
			request.setAttribute("pageNumber", 0);
			request.setAttribute("startCount", 0);
			request.setAttribute("endCount", 0);
			request.setAttribute("total", 0);
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		}
		}
			return SUCCESS;
		

		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		//	return null;
	}

	@Action(value = "ciplaBooksSeriesBooks", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/books.ftl") })
	public String seriesBookList() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {

			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			Long collectionId = StringUtils.isNotBlank(request.getParameter("collectionId")) ? Long.valueOf(request.getParameter("collectionId")) : 0;
			request.setAttribute("collectionId", collectionId);

			String category = sto.getUser().getSpeciality();
			request.setAttribute("selectedCategory", category);

			ArtifactCollection bookSeries = ciplaBrowseService.getCiplaCollectionDetailsById(collectionId, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("bookSeriesTitle", bookSeries.getCollectionTitle());

			List<String> bookSpecialities = ciplaBrowseService.getAllCiplaBookSeriesSubjects(collectionId, category);
			request.setAttribute("bookSpecialities", bookSpecialities);

			String sortBy = request.getParameter("sortBy");
			String sortByColumn = StringUtils.isNotBlank(sortBy) ? sortBy : "publishing_year";
			
//		 	SCHOLARSTOR-1350
			String sortType = request.getParameter("sortType"); 
			request.setAttribute("sortType", sortType);


			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}

			List<Book> books = ciplaBrowseService.getCiplaSeriesBooks(collectionId, sto.getUser().getSpeciality(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, sortType);
			request.setAttribute("books", books);

			int total = ciplaBrowseService.getCiplaSeriesBooksCount(collectionId, sto.getUser().getSpeciality());
			request.setAttribute("total", total);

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
		}

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "ciplaBooksSeriesBrowse", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/book/booksBrowse.ftl") })
	public String seriesBookBrowse() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {

			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			Long collectionId = StringUtils.isNotBlank(request.getParameter("collectionId")) ? Long.valueOf(request.getParameter("collectionId")) : 0;

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
//		 	SCHOLARSTOR-1350
			String sortType = request.getParameter("sortType"); 
			request.setAttribute("sortType", sortType);

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}

			Integer subjectId = bookService.getSubjectId(childCategory);
			List<Book> books = new ArrayList<Book>();
			List<Book> booksCount = new ArrayList<Book>();
			int total = ciplaBrowseService.getCiplaSeriesBooksCount(collectionId, sto.getUser().getSpeciality());

			if (!childCategory.equalsIgnoreCase("All")) {
//			 	SCHOLARSTOR-1350
				books = ciplaBrowseService.getCiplaSeriesBooksBrowse(collectionId, sto.getUser().getSpeciality(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, subjectId, sortType);
				booksCount = ciplaBrowseService.getCiplaSeriesBooksBrowseCount(collectionId, sto.getUser().getSpeciality(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, subjectId);
				total = booksCount.size();
			} else {  
//			 	SCHOLARSTOR-1350
				books = ciplaBrowseService.getCiplaSeriesBooks(collectionId, sto.getUser().getSpeciality(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, sortType);
				total = ciplaBrowseService.getCiplaSeriesBooksCount(collectionId, sto.getUser().getSpeciality());
			}
			if (CollectionUtils.isNotEmpty(books)) {
				request.setAttribute("books", books);

				request.setAttribute("total", total);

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

				savePropertiesInSession(request);
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}

		return SUCCESS;
	}

	@Action(value = "ciplaBooksChapterDetails", interceptorRefs = { @InterceptorRef("chapterAccessCheck"), @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/chapterDetails.ftl") })
	public String ciplaBooksChapterDetails() {

		getLogger().debug("Inside ChapterAction.chapterDetails()");

		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			request.setAttribute("user", sto.getUser());
		}
		BookResourceBean bookResourceBean = (BookResourceBean) request.getAttribute("chapterResourceBean");

		String isbn = request.getParameter("isbn");

		Book bookDetail = ciplaBrowseService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("book", bookDetail);

		String chapterNo = request.getParameter("chapterNo");

		Chapter chapterDetail = ciplaBrowseService.getChapterDetails(bookDetail.getBookId(), chapterNo);

		if (bookResourceBean != null && isbn.equals(bookResourceBean.getIsbn()) && chapterNo.equals(bookResourceBean.getChapterFileName())) {
			chapterDetail.setChapterAccessType(bookResourceBean.getStrategyType());
		}

		request.setAttribute("chapter", chapterDetail);

		List<Contributor> contributors = ciplaBrowseService.getChapterContributors(chapterDetail.getChapterId());
		request.setAttribute("chapterContributors", contributors);

		List<Book> relatedBooks = ciplaBrowseService.getRelatedBooksBySpecialty(bookDetail.getBookId(), sto.getUser().getSpeciality(), 10, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("relatedBooks", relatedBooks);
		//pagination Code For Rating Review
		String reviewType = Constants.INFO_TYPE_CHAPTER;

		getRequest().setAttribute("startCount", defaultNoOfItems);
		Long chapterId = chapterDetail.getChapterId();
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<RatingReview> submitReview = ciplaBrowseService.getReviewStatusDetails(chapterId, reviewType, startCount, itemPerPage);
		if (CollectionUtils.isNotEmpty(submitReview)) {
			getRequest().setAttribute("submitReviewDetails", submitReview);
			int totalsize = ciplaBrowseService.getRatingReviewCount(chapterId, reviewType);
			int total = totalsize;
			request.setAttribute("total", total);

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
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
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
		} else {
			request.setAttribute("pageNumber", 0);
			request.setAttribute("startCount", 0);
			request.setAttribute("endCount", 0);
			request.setAttribute("total", 0);
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/

		return SUCCESS;
	}

	@Action(value = "ciplaBooksFetchChapterDetails", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String fetchChapterDetails() {
		getLogger().info("Inside BookAction.fetchChapterDetails() to fetch chapters of perticular section");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String bookIdString = request.getParameter("bookId");
		String sectionIdString = request.getParameter("selectionId");

		Long bookId = Long.parseLong(bookIdString);
		Long sectionId = Long.parseLong(sectionIdString);
		if (sto.getUser() != null) {
			//favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Book");
			request.setAttribute("user", sto.getUser());
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		List<Chapter> chapterList = ciplaBrowseService.getChaptersBySection(bookId, sectionId, request);
		request.setAttribute("chapterList", chapterList);
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		request.setAttribute("isbn", request.getParameter("isbn"));

		return SUCCESS;
	}

	@Action(value = "ciplaBooksFetchSection", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String ciplaBooksfetchSection() {
		getLogger().info("Inside BookAction.fetchSection() to fetch section of perticular volume");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {

			String volumeId = request.getParameter("volumeId");
			String bkId = request.getParameter("bookId");
			String contentType = request.getParameter("contentType");
			Long bookVolumeId = Long.parseLong(volumeId);
			Long bookId = Long.parseLong(bkId);
			if (sto.getUser() != null) {
				//favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Book");
				request.setAttribute("user", sto.getUser());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
				request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

			} else if (!sto.getInstitutes().isEmpty()) {
				request.setAttribute("institute", sto.getInstitutes());
			}
			List<Section> sectionList = ciplaBrowseService.getBookSectionsByVolume(bookId, contentType, bookVolumeId);
			request.setAttribute("sectionList", sectionList);
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		return SUCCESS;
	}

	@Action(value = "ciplaBooksFetchChapterByVolumeId", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String ciplaBooksfetchChapterByVolumeId() {
		getLogger().info("Inside BookAction.getChaptersVolumeId() to fetch all chapters of a perticular volume");
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {

			String volumeId = request.getParameter("volumeId");
			String bkId = request.getParameter("bookId");
			Long bookVolumeId = Long.parseLong(volumeId);
			Long bookId = Long.parseLong(bkId);
			if (sto.getUser() != null) {
				//favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Book");
				request.setAttribute("user", sto.getUser());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
				request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

			} else if (!sto.getInstitutes().isEmpty()) {
				request.setAttribute("institute", sto.getInstitutes());
			}
			List<Chapter> chapterList = ciplaBrowseService.getChaptersByVolume(bookId, bookVolumeId, request);
			request.setAttribute("chapterList", chapterList);
			request.setAttribute("isbn", request.getParameter("isbn"));
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		return SUCCESS;
	}

	@Action(value = "ciplaBooksFetchChapters", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String ciplaBooksfetchChapters() {
		getLogger().info("Inside BookAction.getChapters() to fetch all chapters of book when volume not available");
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			String bkId = request.getParameter("bookId");
			Long bookId = Long.parseLong(bkId);
			if (sto.getUser() != null) {
				//favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Book");
				request.setAttribute("user", sto.getUser());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
				request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

			} else if (!sto.getInstitutes().isEmpty()) {
				request.setAttribute("institute", sto.getInstitutes());
			}
			List<Chapter> chapterList = ciplaBrowseService.getChapterList(bookId, request);
			request.setAttribute("chapterList", chapterList);
			request.setAttribute("isbn", request.getParameter("isbn"));
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		return SUCCESS;
	}

	@Action(value = "ciplaVideoes", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoList.ftl") })
	public String fetchCiplaVideoes() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

		String category = sto.getUser().getSpeciality();
		request.setAttribute("category", category);
		List<Video> recentVideos = ciplaBrowseService.getRecentVideos(getPublisherCode(), category, Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("recentVideos", recentVideos);

		List<Video> mostViewedVideos = ciplaBrowseService.getMostViewedVideos(getPublisherCode(), Integer.parseInt(recentCount), category, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("mostViewedVideos", mostViewedVideos);

		List<String> specialities = ciplaBrowseService.getAllVideoSubjects(category);
		Set<String> specialitie = new HashSet<>(specialities);
		TreeSet myTreeSet = new TreeSet();
		myTreeSet.addAll(specialitie);
		request.setAttribute("specialities", myTreeSet);

		List<Video> allVideos = ciplaBrowseService.getVideosByCount(getPublisherCode(), category, Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("allVideos", allVideos);

		List<Long> favouriteVideos = null;
		if (sto.getUser() != null) {
			favouriteVideos = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_VIDEO);
			request.setAttribute("user", sto.getUser());
		}

		if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(recentVideos)) {
			for (Video video : recentVideos) {
				if (favouriteVideos.contains(video.getVideoId())) {
					video.setIsFavourite("Y");
				}
			}
		}

		if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(mostViewedVideos)) {
			for (Video video : mostViewedVideos) {
				if (favouriteVideos.contains(video.getVideoId())) {
					video.setIsFavourite("Y");
				}
			}
		}
		if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(allVideos)) {
			for (Video video : allVideos) {
				if (favouriteVideos.contains(video.getVideoId())) {
					video.setIsFavourite("Y");
				}
			}
		}
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "fetchLatestCiplaSpecialityList", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoLatestListBrowse.ftl") })
	public String fetchLatestCiplaSpecialityList() {
		getLogger().debug("Inside VideoAction.fetchLatestCiplaSpecialityList()");
		fetchCiplaSpecialityList();
		return SUCCESS;
	}

	@Action(value = "fetchAllCiplaSpecialityList", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoLatestListBrowse.ftl") })
	public String fetchAllCiplaSpecialityList() {
		getLogger().debug("Inside VideoAction.fetchAllCiplaSpecialityList()");
		fetchCiplaSpecialityList();
		return SUCCESS;
	}

	@Action(value = "ciplaVideoListings", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videos.ftl") })
	public String videoListings() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<Long> favouriteList = null;
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_VIDEO);
			request.setAttribute("user", sto.getUser());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String searchKey = StringUtils.isNotBlank(request.getParameter("searchKey")) ? request.getParameter("searchKey") : "";
			request.setAttribute("searchKey", searchKey);
			String category = sto.getUser().getSpeciality();
			request.setAttribute("category", category);
			List<String> specialities = ciplaBrowseService.getAllVideoSubjects(category);
			Set<String> specialitie = new HashSet<>(specialities);
			TreeSet myTreeSet = new TreeSet();
			myTreeSet.addAll(specialitie);
			request.setAttribute("specialities", myTreeSet);

			String contentTypeParam = request.getParameter("contentType");
			String bookContentType = StringUtils.isNotBlank(contentTypeParam) ? ("Book".equals(contentTypeParam) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(contentTypeParam) ? "Video Atlas" : ("Journal".equals(contentTypeParam) ? "Journal" : "all")) : "all";
			request.setAttribute("contentType", bookContentType);

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfVideos();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}

			List<Video> videos = ciplaBrowseService.getVideoList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, category, childCategory, bookContentType, searchKey);

			if (CollectionUtils.isNotEmpty(videos)) {
				if (CollectionUtils.isNotEmpty(favouriteList)) {
					for (Video video : videos) {
						if (favouriteList.contains(video.getVideoId())) {
							video.setIsFavourite("Y");
						}
					}
				}

				request.setAttribute("videos", videos);
				int total = ciplaBrowseService.getVideoListCount(getPublisherCode(), category, childCategory, bookContentType, searchKey);
				request.setAttribute("total", total);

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
					int loopArticle = Constants.LOOP_INT_11 + pageNo;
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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;

	}

	@Action(value = "ciplaVideosBrowse", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videosBrowse.ftl") })
	public String videosBrowse() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<Long> favouriteList = null;
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Video");
			request.setAttribute("user", sto.getUser());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String contentType = StringUtils.isNotBlank(request.getParameter("contentType")) ? ("Book".equals(request.getParameter("contentType")) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(request.getParameter("contentType")) ? "Video Atlas" : ("Journal".equals(request.getParameter("contentType")) ? "Journal" : "all")) : "all";
			request.setAttribute("contentType", contentType);

			String category = sto.getUser().getSpeciality();
			request.setAttribute("category", category);

			String searchKey = StringUtils.isNotBlank(request.getParameter("searchKey")) ? request.getParameter("searchKey") : "";
			request.setAttribute("searchKey", searchKey);

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfVideos();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}

			List<Video> videos = ciplaBrowseService.getVideoList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, category, childCategory, contentType, searchKey);
			if (CollectionUtils.isNotEmpty(videos)) {

				if (CollectionUtils.isNotEmpty(favouriteList)) {
					for (Video video : videos) {
						if (favouriteList.contains(video.getVideoId())) {
							video.setIsFavourite("Y");
						}
					}
				}

				request.setAttribute("videos", videos);
				int total = ciplaBrowseService.getVideoListCount(getPublisherCode(), category, childCategory, contentType, searchKey);
				request.setAttribute("total", total);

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
					int loopArticle = Constants.LOOP_INT_11 + pageNo;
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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		return SUCCESS;
	}

	@Action(value = "fetchAllCiplaVideosList", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoListBrowse.ftl") })
	public String browseAllVideosList() {
		getLogger().debug("Inside VideoAction.browseAllVideosList()");
		try {
			HttpServletRequest request = getRequest();
			SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
			List<Long> favouriteVideos = null;
			if (sto.getUser() != null) {
				favouriteVideos = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_VIDEO);
				request.setAttribute("user", sto.getUser());
				String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
				request.setAttribute("childCategory", childCategory);
				String contentTypeParam = request.getParameter("contentType");
				String bookContentType = StringUtils.isNotBlank(contentTypeParam) ? ("Book".equals(contentTypeParam) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(contentTypeParam) ? "Video Atlas" : ("Journal".equals(contentTypeParam) ? "Journal" : "all")) : "all";
				request.setAttribute("contentType", bookContentType);
				request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
				String category = sto.getUser().getSpeciality();
				request.setAttribute("category", category);

				List<Video> allVideos = ciplaBrowseService.getVideoList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), 0, Integer.parseInt(recentCount), category, childCategory, bookContentType, null);

				request.setAttribute("allVideos", allVideos);

				if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(allVideos)) {
					for (Video video : allVideos) {
						if (favouriteVideos.contains(video.getVideoId())) {
							video.setIsFavourite("Y");
						}
					}
				}
			}
			setAjaxResponse("Successful");
		} catch (Exception e) {
			getLogger().error("Class VideoAction : browseAllVideosList " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}
		return SUCCESS;
	}

	@Action(value = "fetchLatestCiplaVideosList", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoLatestListBrowse.ftl") })
	public String fetchLatestVideosList() {
		getLogger().debug("Inside VideoAction.fetchLatestVideos()");

		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<Long> favouriteVideos = null;
		if (sto.getUser() != null) {
			favouriteVideos = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_VIDEO);
			request.setAttribute("user", sto.getUser());
			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);
			String contentTypeParam = request.getParameter("contentType");
			String bookContentType = StringUtils.isNotBlank(contentTypeParam) ? ("Book".equals(contentTypeParam) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(contentTypeParam) ? "Video Atlas" : ("Journal".equals(contentTypeParam) ? "Journal" : "all")) : "all";
			request.setAttribute("contentType", bookContentType);
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			String category = sto.getUser().getSpeciality();
			request.setAttribute("category", category);

			List<Video> recentVideos = ciplaBrowseService.getRecentVideosByCategory(getPublisherCode(), Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL(), bookContentType, category, childCategory);
			request.setAttribute("recentVideos", recentVideos);

			if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(recentVideos)) {
				for (Video video : recentVideos) {
					if (favouriteVideos.contains(video.getVideoId())) {
						video.setIsFavourite("Y");
					}
				}
			}
		}
		return SUCCESS;
	}

	@Action(value = "ciplaVideoDetails", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor"), @InterceptorRef("videosAccessAnalyticsInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoDetails.ftl") })
	public String videoDetails() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			request.setAttribute("user", sto.getUser());
		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		if (sto.getUser() != null) {
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			String category = sto.getUser().getSpeciality();
			request.setAttribute("category", category);

			String isbn = request.getParameter("isbn");
			Long videoId = Long.valueOf(request.getParameter("videoId"));

			Video video = ciplaBrowseService.getVideoDetails(isbn, videoId);
			request.setAttribute("video", video);
			if(StringUtils.isNotBlank(video.getBookContributors())) {
				String[] authorArray = video.getBookContributors().split(",");
				request.setAttribute("authorList", Arrays.asList(authorArray));
			}
			request.setAttribute("identifier", getHomePageUrl() + "/ciplaVideo/" + isbn + "/" + videoId);

			String authorNames = ciplaBrowseService.getVideoAuthors(videoId);
			request.setAttribute("authorNames", authorNames);

			List<Video> relatedVideos = ciplaBrowseService.getRelatedVideos(getPublisherCode(), isbn, videoId, 10, category, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("relatedVideos", relatedVideos);

			request.setAttribute("strategyType", Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
			StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
			secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/books/").append(video.getIsbn()).append(FILE_SEP).append("video").append(FILE_SEP).append(video.getFileName());
			if (VideoResourceUtil.checkVideoExist(secureVideoPath.toString(), getUseAWSS3(), getS3Detail())) {
				request.setAttribute("videoAvailable", Constants.VIDEO_AVAILABILITY);
			} else {
				request.setAttribute("videoAvailable", Constants.VIDEO_NOT_AVAILABILITY);
			}
			/*savePropertiesInSession(request);
			fetchCommonData(request);*/
		}
		return SUCCESS;
	}

	/*Video Atlas List*/
	@Action(value = "ciplaVideoAtlas", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videosAtlas.ftl") })
	public String videoAtlas() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();
			request.setAttribute("selectedCategory", category);

			List<String> bookSpecialities = ciplaBrowseService.getAllBookSubjects(category);
			Set<String> specialitie = new HashSet<>(bookSpecialities);
			request.setAttribute("bookSpecialities", specialitie);

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
//		 	SCHOLARSTOR-1350		
			String sortType = request.getParameter("sortType"); 
			request.setAttribute("sortType", sortType);


			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfVideos();
			request.setAttribute("itemPerPage", itemPerPage);
			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
//		 	SCHOLARSTOR-1350
			List<Book> videoAtlasList = ciplaBrowseService.getCiplaVideoAtlasList(getPublisherCode(), category, Constants.INFO_TYPE_VIDEOATLAS, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType);
			if (CollectionUtils.isNotEmpty(videoAtlasList)) {
				request.setAttribute("videoAtlasList", videoAtlasList);

				int total = ciplaBrowseService.getCiplaVideoAtlasCount(getPublisherCode(), category, Constants.INFO_TYPE_VIDEOATLAS, childCategory);
				request.setAttribute("total", total);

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
					int loopArticle = Constants.LOOP_INT_11 + pageNo;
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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	@Action(value = "ciplaVideoAtlasBrowse", results = { @Result(name = SUCCESS, location = "ftl/videos/videoAtlasBrowse.ftl") })
	public String ciplaVideoAtlasBrowse() {
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();
			request.setAttribute("selectedCategory", category);

			List<String> bookSpecialities = ciplaBrowseService.getAllBookSubjects(category);
			Set<String> specialitie = new HashSet<>(bookSpecialities);
			request.setAttribute("bookSpecialities", specialitie);

			String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
//		 	SCHOLARSTOR-1350		
			String sortType = request.getParameter("sortType"); 
			request.setAttribute("sortType", sortType);

			

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfVideos();
			request.setAttribute("itemPerPage", itemPerPage);
			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
//		 	SCHOLARSTOR-1350
			List<Book> videoAtlasList = ciplaBrowseService.getCiplaVideoAtlasList(getPublisherCode(), category, Constants.INFO_TYPE_VIDEOATLAS, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType);
			if (CollectionUtils.isNotEmpty(videoAtlasList)) {
				request.setAttribute("videoAtlasList", videoAtlasList);

				int total = ciplaBrowseService.getCiplaVideoAtlasCount(getPublisherCode(), category, Constants.INFO_TYPE_VIDEOATLAS, childCategory);
				request.setAttribute("total", total);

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
					int loopArticle = Constants.LOOP_INT_11 + pageNo;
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
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	@Action(value = "ciplaVideoAtlasDetails",
			interceptorRefs = { @InterceptorRef("bookAccessCheck"), @InterceptorRef("videoAtlasAccessAnalyticsInterceptor") },
			results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoAtlasDetails.ftl"), @Result(name = ERROR, location = "webapp/error.jsp") })
	public String ciplaVideoAtlasDetails() {
		getLogger().debug("Inside CiplaBrowseAction.CiplaVideoAtlasDetails()");
		int isbnAccessCount = 0;
		String category = "";
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<Long> favouriteList = null;
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_VIDEOATLAS);
			request.setAttribute("user", sto.getUser());
			category = sto.getUser().getSpeciality();
		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		String isbn = request.getParameter("isbn");
		request.setAttribute("isbn", request.getParameter("isbn"));
		isbnAccessCount = ciplaBrowseService.getIsbnAccessCheck(isbn, category);
		if (isbnAccessCount < 1) {
			//setRedirectionUrl(FILE_SEP + "ciplaVideoAtlasError" + FILE_SEP + isbn);
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			getLogger().debug(" This ISBN =>:" + isbn + " haven't Access Permission");
			return ERROR;
		} else {
			getLogger().debug(" This ISBN =>:" + isbn + " have Access Permission");
			Book bookDetail = ciplaBrowseService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			Long bookId = bookDetail.getBookId();
			String bookContentType = bookDetail.getContentType();
			if (bookContentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {

				List<BookVolumes> bookVolumeMap = ciplaBrowseService.getBookVolume(bookId);

				List<Section> sectionList = null;
				if (CollectionUtils.isNotEmpty(bookVolumeMap) && bookContentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
					sectionList = ciplaBrowseService.getBookSectionsByVolume(bookId, bookContentType, bookVolumeMap.get(0).getVolumeId());
					request.setAttribute("volumeList", bookVolumeMap);
				} else {
					sectionList = ciplaBrowseService.getBookSections(bookId, bookContentType);

				}
				//	List<Section> sectionList = bookService.getBookSections(bookId, Constants.INFO_TYPE_VIDEOATLAS);
				request.setAttribute("sectionList", sectionList);

				if (CollectionUtils.isNotEmpty(bookVolumeMap)) {
					bookDetail.setVolumeCount(String.valueOf(bookVolumeMap.size()));
				}
				if (bookDetail != null && CollectionUtils.isNotEmpty(favouriteList)) {
					if (favouriteList.contains(bookDetail.getBookId())) {
						bookDetail.setIsFavourite("Y");
					}
				}

				request.setAttribute("book", bookDetail);
				request.setAttribute("volumeList", bookVolumeMap);

				if (CollectionUtils.isNotEmpty(bookVolumeMap)) {
					List<Video> videoList = ciplaBrowseService.getVideosByBookAndVolumeId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, bookVolumeMap.get(0).getVolumeId(), request);
					request.setAttribute("videoList", videoList);
				} else {
					List<Video> videoList = ciplaBrowseService.getVideosByBookId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, request);
					request.setAttribute("videoList", videoList);
				}

				//Showing related books instead of related Video Atlas

				List<Book> relatedVideoAtlas = ciplaBrowseService.getRelatedBooksBySpecialty(bookId, sto.getUser().getSpeciality(), 10, getUseAWSS3(), getCloudfrontURL());
				request.setAttribute("relatedVideoAtlas", relatedVideoAtlas);

				/*Video Atlas pagination in rating review */
				request.setAttribute("startCount", defaultNoOfItems);

				int itemPerPage = getDefaultNoOfItems();
				request.setAttribute("itemPerPage", itemPerPage);

				int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

				int startCount = Constants.LOOP_INT_0;
				if (pageNumber > Constants.LOOP_INT_1) {
					startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
				}
				List<RatingReview> submitReview = ciplaBrowseService.getReviewStatusDetails(bookId, Constants.INFO_TYPE_BOOK, startCount, itemPerPage);
				if (CollectionUtils.isNotEmpty(submitReview)) {
					getRequest().setAttribute("submitReviewDetails", submitReview);
					int total = ciplaBrowseService.getRatingReviewCount(bookId, Constants.INFO_TYPE_BOOK);
					request.setAttribute("total", total);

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
						int loopResult = Constants.LOOP_INT_9 + pageNo;
						if ((loopResult) > count) {
							loopResult = count;
						}
						for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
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
				} else {
					request.setAttribute("pageNumber", 0);
					request.setAttribute("startCount", 0);
					request.setAttribute("endCount", 0);
					request.setAttribute("total", 0);
				}
			}
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			return SUCCESS;
		}

	}

	@Action(value = "ciplaVideoAtlasFetchVideosBySectionId", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/fetchVideos.ftl") })
	public String ciplaVideoAtlasFetchVideosBySectionId() {
		getLogger().debug("Inside CiplaBrowseAction.ciplaVideoAtlasFetchVideosBySectionId()");
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {

			//String category = sto.getUser().getSpeciality();
			String bkId = request.getParameter("bookId");
			String secId = request.getParameter("sectionId");
			Long bookId = Long.parseLong(bkId);
			Long sectionId = Long.parseLong(secId);
			List<Video> videoList = ciplaBrowseService.getVideosByBookAndSectionId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, sectionId, request);
			request.setAttribute("videoList", videoList);
			request.setAttribute("isbn", request.getParameter("isbn"));
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		return SUCCESS;
	}

	@Action(value = "ciplaVideoAtlasFetchVideosByBookAndVolumeId", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/videos/fetchVideos.ftl") })
	public String ciplaVideoAtlasFetchVideosByBookAndVolumeId() {
		getLogger().debug("Inside CiplaBrowseAction.ciplaVideoAtlasFetchVideosByBookAndVolumeId()");

		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			//String category = sto.getUser().getSpeciality();
			String bkId = request.getParameter("bookId");
			String vlmId = request.getParameter("volumeId");
			Long bookId = Long.parseLong(bkId);
			Long volumeId = Long.parseLong(vlmId);
			List<Video> videoList = ciplaBrowseService.getVideosByBookAndVolumeId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, volumeId, request);
			request.setAttribute("videoList", videoList);
			request.setAttribute("isbn", request.getParameter("isbn"));
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		return SUCCESS;
	}

	@Action(value = "CiplaVideoAtlasFetchLatestVideoByBookId", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/fetchVideos.ftl") })
	public String CiplaVideoAtlasFetchLatestVideoByBookId() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			//String category = sto.getUser().getSpeciality();
			String bkId = request.getParameter("bookId");
			Long bookId = Long.parseLong(bkId);
			request.setAttribute("isbn", request.getParameter("isbn"));

			List<Video> videoList = ciplaBrowseService.getVideosByBookId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, request);
			request.setAttribute("videoList", videoList);
		}
		request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
		return SUCCESS;
	}

	/*End*/
	@Action(value = "ciplaChapterReader",
			interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor"), @InterceptorRef("chapterAccessAnalyticsInterceptor") },
			results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/htmlReader.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String ciplaChapterReader() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		Integer isbnAccessCount = 0;
		String isbn = request.getParameter("isbn");
		Book book = ciplaBrowseService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("book", book);

		Chapter chapter = null;
		String chapterNo = request.getParameter("chapterNo");
		if (StringUtils.isNotBlank(chapterNo)) {
			chapter = ciplaBrowseService.getChapterDetails(book.getBookId(), chapterNo);
		} else {
			String pageNoString = request.getParameter("pageNo");
			String pageNo = pageNoString.replace("page", "");

			chapter = ciplaBrowseService.getChapterDetailsByPage(book.getBookId(), pageNo);
		}
		List<Contributor> contributers = chapterService.getChapterContributors(chapter.getChapterId());
		List<String> keywordList = new ArrayList<String>();
		if(!ArrayUtils.isEmpty(chapter.getKeywords())){
			keywordList = Arrays.asList(chapter.getKeywords());
		}

		request.setAttribute("chapter", chapter);
		request.setAttribute("contributers", contributers);
		request.setAttribute("identifier", getHomePageUrl() + "/ciplaEReader/chapter/" + book.getIsbn() + "/" + chapter.getFileNamePrefix());
		request.setAttribute("keywordList", keywordList);

		if (sto != null && sto.getUser() != null) {
			String category = sto.getUser().getSpeciality();
			isbnAccessCount = ciplaBrowseService.getIsbnAccessCheck(isbn, category);
			List<ReaderNotes> notes = ciplaBrowseService.getNotesList(chapter.getChapterId(), sto.getUser().getUserId());
			request.setAttribute("readerNotes", notes);

			String readerAnnotations = ciplaBrowseService.getAnnotationList(chapter.getChapterId(), sto.getUser().getUserId(), Constants.ANNOTATION_TYPE_HIGHLIGHT);
			request.setAttribute("annotationData", readerAnnotations);
			if (isbnAccessCount < 1) {
				setRedirectionUrl(FILE_SEP + "book" + FILE_SEP + isbn + FILE_SEP + "chapter" + FILE_SEP + chapter.getFileNamePrefix());
				return INPUT;
			} else {
			String templatePath = getTemplatePath();
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			// Index
			StringBuilder tocFilePath = new StringBuilder(FILE_SEP);
			tocFilePath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books");
			tocFilePath.append(FILE_SEP).append(isbn).append(FILE_SEP).append("toc.html");
			String tocData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, tocFilePath.toString(), getUseAWSS3(), getS3Detail());
			request.setAttribute("tocData", tocData);

			// Index
			StringBuilder indexFilePath = new StringBuilder(FILE_SEP);
			indexFilePath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books");
			indexFilePath.append(FILE_SEP).append(isbn).append(FILE_SEP).append("index.html");
			String indexData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, indexFilePath.toString(), getUseAWSS3(), getS3Detail());
			request.setAttribute("indexData", indexData);

			// Chapter full text
			StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books");
			secureCommonPath.append(FILE_SEP).append(isbn).append(FILE_SEP).append("Chapters").append(FILE_SEP).append("fulltext").append(FILE_SEP);
			secureCommonPath.append(chapter.getFileNamePrefix()).append(".html");
			String chapterFullTextData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
			request.setAttribute("chapterFullTextData", chapterFullTextData);
		return SUCCESS;
	}
	}
		return null;
	}

	public String renderCiplaVideo() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String isbn = request.getParameter("isbn");
		Long videoId = Long.valueOf(request.getParameter("videoId"));
		String downloadYN = StringUtils.isNotBlank(request.getParameter("download")) ? request.getParameter("download") : "N";

		if ("Y".equals(downloadYN)) {
			setDownloadFile("attachment");
		} else {
			setDownloadFile("inline");
		}

		Video video = ciplaBrowseService.getVideoDetails(isbn, videoId);

		String videoFileName = video.getFileName();
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/books/").append(video.getIsbn()).append(FILE_SEP).append("video").append(FILE_SEP).append(video.getFileName());
		setFileName(videoFileName);
		setContentType("video/mp4");
		long videoSize = video.getFileSize();
		String status = processRequest(request, response, secureVideoPath.toString(), videoSize);
		getLogger().debug("... after processing Request Status  ..." + status);

		return status;
	}

	private String processRequest(HttpServletRequest request, HttpServletResponse response, String secureVideoPath, long videoSize) {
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
				// Range header should match format "bytes=n-n,n-n,n-n...". If not, then return 416.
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
						long end = ScholarStorUtilities.extractLongFromString(part, part.indexOf("-") + 1, part.length());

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
				InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, full, getUseAWSS3(), getS3Detail());
				getLogger().debug("...INSIDE processRequest videoStream is null ...");
				setInputStream(videoStream);
			} else if (ranges.get(0) == full) {
				getLogger().debug("...INSIDE processRequest ranges empty...");
				response.setHeader("Accept-Ranges", "bytes");
				response.setHeader("Content-Range", "bytes " + full.getStart() + "-" + full.getEnd() + "/" + full.getTotal());
				response.setHeader("Content-Length", String.valueOf(videoSize));
				InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, full, getUseAWSS3(), getS3Detail());
				getLogger().debug("...INSIDE processRequest videoStream is null ..." + videoStream);
				setInputStream(videoStream);
			} else if (ranges.size() == 1) {
				getLogger().debug("...INSIDE processRequest single range...");
				// Return single part of file.
				Range range = ranges.get(0);
				response.setContentType(contentType);
				response.setHeader("Content-Range", "bytes " + range.getStart() + "-" + range.getEnd() + "/" + range.getTotal());
				response.setHeader("Content-Length", String.valueOf(range.getLength()));
				response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
				InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, range, getUseAWSS3(), getS3Detail());
				getLogger().debug("...INSIDE processRequest videoStream is null ..." + videoStream);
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
					response.setHeader("Content-Range", "bytes " + range.getStart() + "-" + range.getEnd() + "/" + range.getTotal());
					InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, range, getUseAWSS3(), getS3Detail());
					getLogger().debug("...INSIDE processRequest videoStream is null ..." + videoStream);
					setInputStream(videoStream);
				}
				output.println();
				output.println("--MULTIPART_BYTERANGES--");
			}
		} catch (IOException e) {
			getLogger().debug("Excpetion in class - VideoAction, mehtod - processRequest ", e.getMessage());
			return ERROR;
		}

		getLogger().debug("...INSIDE processRequest END...");
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/editProfile", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = "success", location = "ftl/userAccount/userProfile.ftl"), @Result(name = "error", location = "ftl/userAccount/myAccount.ftl") })
	//@SkipValidation
	public String editCiplaAccount() throws IOException {
		HttpServletRequest request = getRequest();
		request.setAttribute("isCipla", "Y");
		boolean editProfile = request.getRequestURI().contains("editProfile");
		List<CountryDTO> countryDetails = ciplaBrowseService.getCountryDetail();
		request.setAttribute("AllCountryDetails", countryDetails);
		// if URL is "editProfile" - make sure it's the current user
		if (editProfile && ((request.getParameter("userId") != null) || (request.getParameter("from") != null))) {
			ServletActionContext.getResponse().sendError(HttpServletResponse.SC_FORBIDDEN);
			getLogger().warn("User '" + request.getRemoteUser() + "' is trying to edit user '" + request.getParameter("userId") + "'");
			return null;
		}

		// if a user's id is passed in
		if (id != null) {
			// lookup the user using that id
			user = getUserManager().getUser(id);
		} else if (editProfile) {
			user = ciplaBrowseService.getUserByUsername(request.getRemoteUser());
			request.setAttribute("user", user);
		} else {
			user = new User();
			user.addRole(new Role(Constants.READER_ROLE));
		}

		/*if (user.getUsername() != null) {
			user.setConfirmPassword(user.getPassword());
		
			// if user logged in with remember me, display a warning that they
			// can't change passwords
			getLogger().debug("checking for remember me login...");
		
			AuthenticationTrustResolver resolver = new AuthenticationTrustResolverImpl();
			SecurityContext ctx = SecurityContextHolder.getContext();
		
			if (ctx != null) {
				Authentication auth = ctx.getAuthentication();
		
				if (resolver.isRememberMe(auth)) {
					getSession().setAttribute("cookieLogin", "true");
					saveMessage(getText("userProfile.cookieLogin"));
				}
			}
		}*/

		/*fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "ciplaMcqs", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/mcq/mcqSubjects.ftl") })
	public String fetchCiplaMCQCategories() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();
			List<MCQSubject> specialities = ciplaBrowseService.getMCQSubjects(category);
			request.setAttribute("specialities", specialities);
			request.setAttribute("isCipla", "Y");
		}
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "ciplaQuesSelection", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/mcq/questionSelection.ftl") })
	public String quesSelection() {
		HttpServletRequest request = getRequest();
       
		String categoryId = request.getParameter("categoryId");
		String specialityId = request.getParameter("specialityId");
		request.setAttribute("categoryId", categoryId);
		request.setAttribute("specialityId", specialityId);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserExamInstructions", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/mcq/examInstructions.ftl") })
	public String examInstructionsCipla() {
		HttpServletRequest request = getRequest();

		String categoryId = request.getParameter("categoryId");
		String specialityId = request.getParameter("specialityId");
		String numberOfQues = request.getParameter("numberOfQues");
		String subName = subjectService.getSubjectNameById(specialityId);
		request.setAttribute("isCipla", "Y");
		long timeInMillies = Long.valueOf(numberOfQues) * 30 * 1000;
		long minutesPart = TimeUnit.MILLISECONDS.toMinutes(timeInMillies);
		long secondsPart = TimeUnit.MILLISECONDS.toSeconds(timeInMillies) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeInMillies));

		StringBuilder timerValue = new StringBuilder();
		timerValue.append(minutesPart);
		if (secondsPart != 0) {
			timerValue.append(".");
			timerValue.append(secondsPart);
		}

		request.setAttribute("subName", subName);
		request.setAttribute("categoryId", categoryId);
		request.setAttribute("specialityId", specialityId);
		request.setAttribute("numberOfQues", numberOfQues);
		request.setAttribute("timerValue", timerValue);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "ciplaMcqQuestion", results = { @Result(name = SUCCESS, location = "ftl/mcq/mcqQuestion.ftl") })
	public String mcqQuestion() {
		HttpServletRequest request = getRequest();

		long categoryId = Long.parseLong(request.getParameter("categoryId"));
		long specialityId = Long.parseLong(request.getParameter("specialityId"));
		long numberOfQues = Integer.valueOf(request.getParameter("numberOfQues"));
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(getRequest());
		
		List<MCQ> questionList = mcqService.getQuestionList(specialityId, numberOfQues, getUseAWSS3(), getCloudfrontURL(), sto);
		request.setAttribute("questionList", questionList);

		request.setAttribute("categoryId", categoryId);
		request.setAttribute("specialityId", specialityId);
		request.setAttribute("numberOfQues", numberOfQues);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "ciplaMcqExamResult",interceptorRefs = { @InterceptorRef("mCQAccessAnalyticsInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/mcq/mcqExamResult.ftl") })
	public String mcqExamResult() {
		HttpServletRequest request = getRequest();
		String category = "";
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(getRequest());
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
			request.setAttribute("isCipla", "Y");
			category = sto.getUser().getSpeciality();
			/*List<MCQSubject> specialities = ciplaBrowseService.getMCQSubjects(category);*/

		}

		long examId = Long.parseLong(request.getParameter("examResultId"));

		MCQExamResult mcqExamResult = mcqService.getMCQExamResultDetails(examId);
		request.setAttribute("examResult", mcqExamResult);

		List<MCQExamQuestion> examMCQList = mcqService.getMCQExamQuestions(examId, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("questionList", examMCQList);
		request.getSession().setAttribute("isCiplaH", "N");
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "ciplaCaseSpecialities", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/case/caseSpecialities.ftl") })
	public String caseSpecialities() {
		getLogger().debug("Inside CaseAction.caseSpecialitiesAction()::");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();

			List<SubjectCategoryData> subjectCaseList = ciplaBrowseService.getCiplaSubjectCategoriesForCase(category);
			request.setAttribute("subjectCaseList", subjectCaseList);
		}
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "ciplaCaseList", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/case/cases.ftl") })
	public String caseList() {
		getLogger().debug("Inside CaseAction.bookCase()*****************************");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		Long taxonomyId = Long.parseLong(request.getParameter("taxonomyId"));
		request.setAttribute("taxonomyId", taxonomyId);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "Title";

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<BookCase> casesList = ciplaBrowseService.getCasesList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, taxonomyId, sto.getUser().getSpeciality());
		request.setAttribute("caseList", casesList);
		int total = ciplaBrowseService.getCiplaCasesCount(getPublisherCode(), taxonomyId, sto.getUser().getSpeciality());
		request.setAttribute("total", total);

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
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		getLogger().debug("Case List Action Successfull:***********");
		return SUCCESS;
	}

	@Action(value = "ciplaCaseBrowse", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/case/caseBrowse.ftl") })
	public String ciplaCaseListBrowse() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		Long taxonomyId = Long.parseLong(request.getParameter("taxonomyId"));
		request.setAttribute("taxonomyId", taxonomyId);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "Title";

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<BookCase> caseList = ciplaBrowseService.getCasesList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, taxonomyId, sto.getUser().getSpeciality());
		request.setAttribute("caseList", caseList);

		if (CollectionUtils.isNotEmpty(caseList)) {
			request.setAttribute("caseList", caseList);

			int total = ciplaBrowseService.getCiplaCasesCount(getPublisherCode(), taxonomyId, sto.getUser().getSpeciality());
			request.setAttribute("total", total);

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
		} else {
			request.setAttribute("pageNumber", 0);
			request.setAttribute("startCount", 0);
			request.setAttribute("endCount", 0);
			request.setAttribute("total", 0);
		}
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	@Action(value = "ciplaCaseDetails",
			interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor"), @InterceptorRef("caseAccessAnalyticsInterceptor") },
			results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/case/caseDetails.ftl"), @Result(name = ERROR, location = "webapp/error.jsp") })
	public String ciplaCaseDetail() {
		getLogger().debug("Inside CaseAction.caseDetails()");
		HttpServletRequest request = getRequest();
		Long bookCaseId = Long.parseLong(request.getParameter("id"));
		Long bookId = Long.parseLong(request.getParameter("bookId"));
		List<Long> favouriteList = null;
		int isbnAccessCount = 0;
		String category = null;
		String isbn = request.getParameter("isbn");
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_CASE);
			request.setAttribute("user", sto.getUser());

			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			category = sto.getUser().getSpeciality();

			isbnAccessCount = ciplaBrowseService.getCaseIsbnAccessCheck(isbn, category, bookId);
			if (isbnAccessCount < 1) {
				request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
				getLogger().debug(" This ISBN =>:" + isbn + " haven't Access Permission");
				return ERROR;
			} else {
				BookCase caseDetail = caseService.getCaseDetails(bookCaseId, getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), isbn);
		request.setAttribute("caseDetail", caseDetail);
		request.setAttribute("identifier", getHomePageUrl() + "/ciplaCaseDetail/" + caseDetail.getIsbn() + "/" + caseDetail.getCaseId());

		BookCase caseKeys = caseService.getCaseKeys(bookCaseId);
		request.setAttribute("caseKeys", caseKeys);
		if (caseDetail != null) {
			if (CollectionUtils.isNotEmpty(favouriteList) && favouriteList.contains(caseDetail.getCaseId())) {
				caseDetail.setIsFavourite("Y");
			}
			String strategyType = (String) request.getAttribute("strategyType");
			getLogger().debug("Book Case strategyType ===>" + strategyType);
			if (sto.getUser() != null || (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty())) {
				if ((Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_OPEN.equals(strategyType) || Constants.ARTICLE_STRATEGY_TYPE_FREE.equals(strategyType))) {
					caseDetail.setAccessType(strategyType);
					String templatePath = getTemplatePath();
					StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
					secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("bookcase");
					secureCommonPath.append(FILE_SEP).append(caseDetail.getIsbn()).append(FILE_SEP).append("fulltext").append(FILE_SEP);
					secureCommonPath.append(caseDetail.getFileName()).append(".html");
					String caseFullTextData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
					request.setAttribute("caseFullTextData", caseFullTextData);
				} else {
					caseDetail.setAccessType(strategyType);
					request.setAttribute("caseFullTextData", "");
				}

			} else {
				caseDetail.setAccessType(strategyType);
				request.setAttribute("caseFullTextData", "");
			}
		}
			}
		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		request.setAttribute("isCipla", "Y");
		request.setAttribute("ciplamedUserLogged", "N");
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/saveUser",
			interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") },
			results = { @Result(name = "success", location = "ftl/userAccount/userProfile.ftl"), @Result(name = "input", location = "ftl/userAccount/userProfile.ftl"), @Result(name = "cancel", location = "ftl/userAccount/myAccount.ftl") })
	//	@SkipValidation
	public String saveCipla() {

		user = getUser();
		getRequest().setAttribute("isCipla", "Y");
		if (getUserManager().ciplaEditProfile(user) == true) {
			saveMessage(getText("user.saved"));
			return SUCCESS;
		} else {
			getRequest().setAttribute("user", user);
			List<CountryDTO> countryDetails = ciplaBrowseService.getCountryDetail();
			getRequest().setAttribute("AllCountryDetails", countryDetails);
			List<Object> args = new ArrayList<Object>();
			args.add(user.getEmail());
			addActionError(getText("errors.existing.email", args));
			return INPUT;
		}
	}

	private String showUserExistsException() {
		List<Object> args = new ArrayList<Object>();
		args.add(user.getUsername());
		args.add(user.getEmail());
		addActionError(getText("errors.existing.user", args));

		// reset the version # to what was passed in
		// redisplay the unencrypted passwords
		return INPUT;
	}

	@Action(value = "ciplaSpeciality", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/subject/allSubjects.ftl") })
	public String subCategoryAction() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equals('Y')) {
			List<SubjectCategoryData> subjectList = ciplaBrowseService.getSecondLevelSubjectCategories(true, sto.getUser().getSpeciality());

			request.setAttribute("subjectList", subjectList);
		}
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	public void checkS3PdfAvailability(List<Chapter> chapterList) {
		if (CollectionUtils.isNotEmpty(chapterList)) {
			for (Chapter chapter : chapterList) {
				StringBuilder securePDFPath = new StringBuilder();
				String pdfPath = chapterService.getChapterPdfPath(chapter.getChapterId());
				securePDFPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books").append(FILE_SEP).append(pdfPath).append(".pdf");
				boolean availability = ScholarStorBookResourceAccessUtil.checkPDFFileExist(securePDFPath.toString(), getUseAWSS3(), getS3Detail());
				if (availability) {
					chapter.setChapterPdfAvailability("Y");
				}
			}
		}
	}

	public String fetchCiplaSpecialityList() {
		getLogger().debug("Inside VideoAction.fetchCiplaSpecialityList()");

		HttpServletRequest request = getRequest();
		String contentTypeParam = request.getParameter("contentType");
		String ciplaSpeciality = request.getParameter("category");
		if (request.getParameter("specialityCategory") != null && !(request.getParameter("specialityCategory").equalsIgnoreCase("undefined"))) {
			request.setAttribute("selectedSpeciality", request.getParameter("specialityCategory"));
		} else {
			request.setAttribute("selectedSpeciality", null);
		}

		String bookContentType = StringUtils.isNotBlank(contentTypeParam) ? ("Book".equals(contentTypeParam) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(contentTypeParam) ? "Video Atlas" : ("Journal".equals(contentTypeParam) ? "Journal" : "all")) : "all";
		List<String> specialities = ciplaBrowseService.getAllCiplaVideoSubjects(bookContentType, ciplaSpeciality);
		Set<String> specialitie = new HashSet<>(specialities);
		TreeSet myTreeSet = new TreeSet();
		myTreeSet.addAll(specialitie);
		request.setAttribute("specialities", myTreeSet);
		//request.setAttribute("specialities", specialitie);
		request.setAttribute("contentType", bookContentType);
		request.setAttribute("isbn", request.getParameter("isbn"));

		return SUCCESS;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public String getDownloadFile() {
		return downloadFile;
	}

	public void setDownloadFile(String downloadFile) {
		this.downloadFile = downloadFile;
	}

	@Action(value = "ciplaBrowseJournal", interceptorRefs = { @InterceptorRef("fetchCommonData"),@InterceptorRef("journalAccessAnalyticsInterceptor")}, results = { @Result(name = "success", type = "freemarker", location = "ftl/journal/journalDetails.ftl") })
	public String ciplaBrowseJournal() {
		getLogger().debug("In PublicationAction  - browseJournal"); 
		
		HttpServletRequest request = getRequest();
		String jCode = request.getParameter("jCode");
		
		List<String> subscribedJournalsList = new ArrayList<String>();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		
		if (sto != null && sto.getUser() != null) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());
			request.setAttribute("user", sto.getUser());
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
		}
		
		request.setAttribute("jCode", jCode);
		request.setAttribute("ciplamed", "Y");
		Journal journalDetails = ciplaBrowseService.getJournalDetailByCode(jCode);
		if(journalDetails!=null) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, useAWSS3, cloudfrontURL));
			//journalDetails.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalDetails.getDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
			journalDetails.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(journalDetails.getDescription(), 900000, ' ', ' ', Constants.ELLIPSIS));
		}
		Long journalId = null;
		if(journalDetails!=null) {
			journalId = journalDetails.getJournalId();
			request.setAttribute("journalTitle", journalDetails.getJournalTitle());
		}
		
		/*SCHOLARSTOR-1362*/
		if(sto.getUser()!= null) {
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

		List<LabelValue> volumeList = ciplaBrowseService.fetchVolumeList(journalId);
		List<Integer> volumeLabel = new ArrayList<Integer>();
		List<Issue> issueList = new ArrayList<Issue>();
		List<Video> videoList = null;
		
		if(CollectionUtils.isNotEmpty(volumeList)) {
			volumeLabel = volumeList.stream().map(i->Integer.parseInt(i.getLabel())).collect(Collectors.toList());
			issueList = ciplaBrowseService.getIsueDetails(journalId, volumeLabel.get(0).toString());
			request.setAttribute("volumeList", volumeLabel);
		}
		request.setAttribute("issueList", issueList);
		
		if(CollectionUtils.isNotEmpty(volumeLabel) && CollectionUtils.isNotEmpty(issueList)) {
			Long getLatestIssue = issueList.get(0).getIssueId();
			List<Article> articleList = ciplaBrowseService.fetchArticleList(journalId, volumeLabel.get(0).toString(), issueList.get(0).getIssueId().toString());
			request.setAttribute("articleList", articleList);
			request.setAttribute("latestIssue", getLatestIssue);
			
			videoList = ciplaBrowseService.getJournalVideosDetail(issueList.get(0).getIssueId(), getUseAWSS3(), getCloudfrontURL(), getS3Detail());
			request.setAttribute("videoList", videoList);
		}
		
			
		List<Editor> editorsList = ciplaBrowseService.getAllEditors(jCode);
		request.setAttribute("editorsList", editorsList);
		
		return SUCCESS;
	}
	@Action(value = "ciplaJournalVideoDetails", interceptorRefs = { @InterceptorRef("fetchCommonData"), @InterceptorRef("videosAccessAnalyticsInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/journal/ciplaJournalVideoDetails.ftl") })
	public String ciplaJournalVideoDetails() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		getLogger().debug("In PublicationAction  - jaypeeJournalVideoDetails");
		String journalCode = request.getParameter("jCode");
		request.setAttribute("jCode", journalCode);
		Long videoId = Long.valueOf(request.getParameter("videoId"));
		Journal journalDetails = ciplaBrowseService.getJournalDetailByCode(journalCode);
		Video video = ciplaBrowseService.getRelatedJournalVideoDetails(journalCode, videoId);
		request.setAttribute("video", video);
		request.setAttribute("jaypeeDigital", "Y");
		String authorNames = ciplaBrowseService.getVideoAuthors(videoId);
		request.setAttribute("authorNames", authorNames);
		request.setAttribute("journal", journalDetails);
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(video.getIsbn()).append(FILE_SEP).append(video.getVolumeNumber()).append(FILE_SEP).append(video.getIssueNumber()).append(FILE_SEP).append("Video").append(FILE_SEP).append(video.getFileName());
		if (VideoResourceUtil.checkVideoExist(secureVideoPath.toString(), getUseAWSS3(), getS3Detail())) {
			request.setAttribute("videoAvailable", Constants.VIDEO_AVAILABILITY);
		} else {
			request.setAttribute("videoAvailable", Constants.VIDEO_NOT_AVAILABILITY);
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
			getRequest().setAttribute("licenseLogo", ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL()) + journalDetails.getLicenseLogo());
		}

		return SUCCESS;
	}
// for Image Bank POC 	
	@Action(value = "ciplaImageBank", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/imagebank/ciplaImageBank.ftl") })
	public String ciplaImageBank() {
		List<ImageBank> imageBankFirst = new ArrayList<>();
		List<ImageBank> imageBankSecound = new ArrayList<>();
		List<ImageBank> imageBankThird = new ArrayList<>();
		List<ImageBank> imageBankfourth = new ArrayList<>();
		List<ImageBank> imageBankFifth = new ArrayList<>();
		List<ImageBank> imageBankSixth = new ArrayList<>();
		//List<ImageBank> imageBankseventh = new ArrayList<>();
		
		List<String> keys = new ArrayList<>();
		ImageBank m= new ImageBank();
		HttpServletRequest request = getRequest();
		String[] elements= null;
		getLogger().debug("In CiplaBrowseAction  - CiplaImageBank -------------->");

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();
			if(category.equals("ENT")) {
				category=category.toLowerCase();
			}
			request.setAttribute("selectedCategory", category);
			String keywordSearch = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
			if(!keywordSearch.equals("all")) {
				request.setAttribute("keyword", keywordSearch);	
				request.setAttribute("speciality", convert(keywordSearch));
			}else {
				request.setAttribute("speciality", convert(category));
			}
			request.setAttribute("noheaderSearch", "Y");
			List<String> keySpecialities = ciplaBrowseService.getAllCiplaKewords(category);
			if(CollectionUtils.isNotEmpty(keySpecialities)) {
				String keysCommaSeparated = String.join(",", keySpecialities);
				for(int s=0;s<keysCommaSeparated.length();s++) {
					elements = keysCommaSeparated.split(",");
					
				}
				/*TreeSet<String> sorted = new TreeSet<String>();
				for(String ss:elements) {
					sorted.add(ss.trim());
				}*/
				List<String> fixedLenghtList = Arrays.asList(elements);
				fixedLenghtList.remove("ca2+ channel blocker");
				request.setAttribute("keyValue", fixedLenghtList);
			}
			request.setAttribute("bookSpecialities", keySpecialities);

			String childCategory = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : 24;
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
			request.setAttribute("nextPage", pageNumber+1);
			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}

			List<ImageBank> imageBank = ciplaBrowseService.getImageList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory);
			
			if (CollectionUtils.isNotEmpty(imageBank)) {
				request.setAttribute("books", imageBank);
				
				int total = ciplaBrowseService.getCiplaImagesCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory);
				request.setAttribute("total", total);
				if(imageBank.size()>3) {
					for(int i=0 ;i<4 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankFirst.add(m);
					}
				}else {
					for(int i=0 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankFirst.add(m);
					}
				}
				if(imageBank.size()>3 && imageBank.size()>7) {
					for(int i=4 ;i<8 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankSecound.add(m);
					}
				}else {
					for(int i=4 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankSecound.add(m);
					}
				}
				if(imageBank.size()>7 && imageBank.size()>11) {
					for(int i=8 ;i<12 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankThird.add(m);
					}
				}else {
					for(int i=7 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankThird.add(m);
					}
				}
				if(imageBank.size()>11 && imageBank.size()>15) {
					for(int i=12 ;i<16 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankfourth.add(m);
					}
				}else {
					for(int i=11 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankfourth.add(m);
					}
				}
				if(imageBank.size()>15 && imageBank.size()>19) {
					for(int i=16 ;i<20 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankFifth.add(m);
					}
				}else {
					for(int i=15 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankFifth.add(m);
					}
				}
				if(imageBank.size()>19 && imageBank.size()>23) {
					for(int i=20 ;i<24 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankSixth.add(m);
					}
				}else {
					for(int i=19 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankSixth.add(m);
					}
				}
				request.setAttribute("imageBankFirst", imageBankFirst);
				request.setAttribute("imageBankSecound", imageBankSecound);
				request.setAttribute("imageBankThird", imageBankThird);
				request.setAttribute("imageBankfourth", imageBankfourth);
				request.setAttribute("imageBankFifth", imageBankFifth);
				request.setAttribute("imageBankSixth", imageBankSixth);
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
					int loopArticle = Constants.LOOP_INT_1 + pageNo;
					if ((loopArticle) > count) {
						loopArticle = count;
					}
					/*for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopArticle; i++) {
						paginationMap.put(String.valueOf(i), String.valueOf(i));
					}*/
					paginationMap.put(String.valueOf(pageNumber), String.valueOf(pageNumber));
					request.setAttribute("totalPageCount", count);
					if (pageNumber < count) {
						paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
						paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
					}
					request.setAttribute("sizeResult", paginationMap);
					
					if(pageNumber == count) {
						request.setAttribute("nextPage", count);
					}else {
						request.setAttribute("nextPage", pageNumber+1);
					}
				}
				
				request.setAttribute("pageNumber", pageNumber);
				
				startCount = (pageNumber * itemPerPage - itemPerPage + 1);
				request.setAttribute("startCount", startCount);

				int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
				request.setAttribute("endCount", endCount);
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}
	@Action(value = "browseCiplaImageBank", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS,type = FREEMARKER, location = "ftl/imagebank/imagesBrowse.ftl") })
	public String browseCiplaImageBank() {
		List<ImageBank> imageBankFirst = new ArrayList<>();
		List<ImageBank> imageBankSecound = new ArrayList<>();
		List<ImageBank> imageBankThird = new ArrayList<>();
		ImageBank m= new ImageBank();
		String[] elements= null;
		HttpServletRequest request = getRequest();
		getLogger().debug("In CiplaBrowseAction  - browseCiplaImageBank -------------->");
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			String category = sto.getUser().getSpeciality();
			request.setAttribute("selectedCategory", category);
			String keywordSearch = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
			if(!keywordSearch.equals("all")) {
				request.setAttribute("keyword", keywordSearch);	
				request.setAttribute("speciality", convert(keywordSearch));
			}else {
				request.setAttribute("keyword", keywordSearch);	
				request.setAttribute("speciality", convert(category));
			}
			request.setAttribute("noheaderSearch", "Y");
			List<String> keySpecialities = ciplaBrowseService.getAllCiplaKewords(category);
			if(CollectionUtils.isNotEmpty(keySpecialities)) {
				String keysCommaSeparated = String.join(",", keySpecialities);
				for(int s=0;s<keysCommaSeparated.length();s++) {
					elements = keysCommaSeparated.split(",");
					
				}
				// step two : convert String array to list of String
				List<String> fixedLenghtList = Arrays.asList(elements);
				Collections.sort(fixedLenghtList);
				request.setAttribute("keyValue", fixedLenghtList);
			}
			
			String childCategory = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
			request.setAttribute("childCategory", childCategory);

			String sortBy = request.getParameter("sortBy");
			request.setAttribute("sortBy", sortBy);
			String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";

			String items = request.getParameter("items");
			int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
			request.setAttribute("itemPerPage", itemPerPage);

			int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
			int startCount = Constants.LOOP_INT_0;
			if (pageNumber > Constants.LOOP_INT_1) {
				startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
			
			List<ImageBank> imageBank = ciplaBrowseService.getImageList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory);
			getLogger().debug("In imageBank Length  - imageBank -------------->");
			if (CollectionUtils.isNotEmpty(imageBank)) {
				getLogger().debug("In imageBank Length  - imageBank not null -------------->");
				request.setAttribute("books", imageBank);
				request.setAttribute("size", imageBank.size());
				if(imageBank.size()>3) {
					for(int i=0 ;i<4 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankFirst.add(m);
					}
				}else {
					for(int i=0 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankFirst.add(m);
					}
				}
				if(imageBank.size()>3 && imageBank.size()>7) {
					for(int i=4 ;i<8 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankSecound.add(m);
					}
				}else {
					for(int i=4 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankSecound.add(m);
					}
				}
				if(imageBank.size()>7 && imageBank.size()>11) {
					for(int i=8 ;i<12 ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankThird.add(m);
					}
				}else {
					for(int i=7 ;i<imageBank.size() ;i++) {
						m= new ImageBank();
						m.setImageLogo(imageBank.get(i).getImageLogo());
						m.setCaption(imageBank.get(i).getCaption());
						imageBankThird.add(m);
					}
				}
				request.setAttribute("imageBankFirst", imageBankFirst);
				request.setAttribute("imageBankSecound", imageBankSecound);
				request.setAttribute("imageBankThird", imageBankThird);
				int total = ciplaBrowseService.getCiplaImagesCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory);
				request.setAttribute("total", total);

				int nextValue = pageNumber + Constants.LOOP_INT_1;
				int previousValue = pageNumber - Constants.LOOP_INT_1;
				Map<String, String> paginationMap = new LinkedHashMap<>();
				if (total > itemPerPage) {
					if (pageNumber > 1) {
						paginationMap.put(Constants.PAGINATION_FIRST, "1");
						paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
					}
					int count = (int) Math.ceil((float) total / itemPerPage);
					request.setAttribute("totalPageCount", count);
					int pageNo = Constants.LOOP_INT_0;
					if (pageNumber >= Constants.LOOP_INT_1) {
						pageNo = pageNumber - Constants.LOOP_INT_0;
					}
					int loopArticle = Constants.LOOP_INT_1 + pageNo;
					if ((loopArticle) > count) {
						loopArticle = count;
					}
					paginationMap.put(String.valueOf(pageNumber), String.valueOf(pageNumber));
					/*for (int i = pageNumber + pageNo; i <= loopArticle; i++) {
						paginationMap.put(String.valueOf(i), String.valueOf(i));
					}*/

					if (pageNumber < count) {
						paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
						paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
					}
					request.setAttribute("sizeResult", paginationMap);
					if(pageNumber == count) {
						request.setAttribute("nextPage", count);
					}else {
						request.setAttribute("nextPage", pageNumber+1);
					}
				}

				request.setAttribute("pageNumber", pageNumber);

				startCount = (pageNumber * itemPerPage - itemPerPage + 1);
				request.setAttribute("startCount", startCount);

				int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
				request.setAttribute("endCount", endCount);
			} else {
				request.setAttribute("pageNumber", 0);
				request.setAttribute("startCount", 0);
				request.setAttribute("endCount", 0);
				request.setAttribute("total", 0);
			}
		}
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}
	 public String convert(String str) 
	    { 
	        char ch[] = str.toCharArray(); 
	        for (int i = 0; i < str.length(); i++) { 
	        	if (i == 0 && ch[i] != ' ' ||  
	                ch[i] != ' ' && ch[i - 1] == ' ') { 
	        		if (ch[i] >= 'a' && ch[i] <= 'z') { 
	        			ch[i] = (char)(ch[i] - 'a' + 'A'); 
	                } 
	            } 
	        	else if (ch[i] >= 'A' && ch[i] <= 'Z')  
	        		ch[i] = (char)(ch[i] + 'a' - 'A');             
	        } 
	        String st = new String(ch); 
	        return st; 
	    } 
}
