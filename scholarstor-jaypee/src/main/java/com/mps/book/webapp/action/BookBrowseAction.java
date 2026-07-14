package com.mps.book.webapp.action;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.book.model.Book;
import com.mps.book.model.BookReview;
import com.mps.book.service.BookService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.CollectionService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;

public class BookBrowseAction extends BaseAction {
	private static final long serialVersionUID = 2127503960458740802L;

	@Autowired
	private BookService bookService;

	@Autowired
	CollectionService collectionService;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;
	private String redirectURL;
	private String contentType;
	private String fileName;
	private InputStream inputStream;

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

	@Action(value = "books", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/book/books.ftl") })
	public String fetchBooks() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		// Prevent browser from caching authenticated book pages (fixes green lock persisting after logout)
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		if(GoogleIndexingNonDoiAndJCodeValidation.booksUrlCheck(request, response, getLogger())==null) {
		  return null;
		 }

		String url = request.getServerName();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());	
			/*SCHOLARSTOR-985*/
		}else if(sto.getUser()==null && url.contains("entdigitallibrary")) {
			try {
			response.sendRedirect("/entPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("respiratorydigitallibrary")) {
			try {
			response.sendRedirect("/organsPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("ortholibrary")) {
			try {
			response.sendRedirect("/orthoPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("physicianlibrary")) {
			try {
			response.sendRedirect("/iMedicineHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("obgynhub")) {
			try {
			response.sendRedirect("/obgynPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("guiderm")) {
			try {
			response.sendRedirect("/guidermHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		else if(sto.getUser()==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
	}
		/*List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);*/

		String category = request.getParameter("category");
		request.setAttribute("selectedCategory", category);

		List<String> bookSpecialities = bookService.getAllBookSubjects(category, sto);
		request.setAttribute("bookSpecialities", bookSpecialities);

		String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
		request.setAttribute("childCategory", childCategory);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
//	 	SCHOLARSTOR-1350 
		String sortType = request.getParameter("sortType");
		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
//	 	SCHOLARSTOR-1350 
		List<Book> books = bookService.getBooksList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sto, sortType);
			if (CollectionUtils.isNotEmpty(books)) {
				request.setAttribute("books", books);

		int total = bookService.getBooksCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory, sto);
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

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		} else {
			request.setAttribute("pageNumber", 0);
			request.setAttribute("startCount", 0);
			request.setAttribute("endCount", 0);
			request.setAttribute("total", 0);
		}
		return SUCCESS;
	}

	@Action(value = "booksBrowse", results = { @Result(name = SUCCESS, location = "ftl/book/booksBrowse.ftl") })
	public String booksBrowse() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		// Prevent browser from caching authenticated book pages (fixes green lock persisting after logout)
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		String url = request.getServerName();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			/*SCHOLARSTOR-985*/
		}else if(sto.getUser()==null && url.contains("entdigitallibrary")) {
			try {
			response.sendRedirect("/entPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("respiratorydigitallibrary")) {
			try {
			response.sendRedirect("/organsPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("ortholibrary")) {
			try {
			response.sendRedirect("/orthoPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("physicianlibrary")) {
			try {
			response.sendRedirect("/iMedicineHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("obgynhub")) {
			try {
			response.sendRedirect("/obgynPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("guiderm")) {
			try {
			response.sendRedirect("/guidermHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		else if(sto.getUser()==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
	}

		String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
		request.setAttribute("selectedCategory", category);

		String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
		request.setAttribute("childCategory", childCategory);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
//	 	SCHOLARSTOR-1350 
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
//	 	SCHOLARSTOR-1350 
		List<Book> books = bookService.getBooksList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sto ,sortType);
		request.setAttribute("books", books);

		if (CollectionUtils.isNotEmpty(books)) {
			request.setAttribute("books", books);

			int total = bookService.getBooksCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory, sto);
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

		return SUCCESS;
	}

	@Action(value = "bookSeries", results = { @Result(name = "success", type = "freemarker", location = "ftl/book/bookSeries.ftl") })
	public String bookSeriesList() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		if(GoogleIndexingNonDoiAndJCodeValidation.bookSeriesUrlCheck(request, response, getLogger())==null) {
		  return null;
		 }
		
		String url = request.getServerName();

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<ArtifactCollection> bookSeries = bookService.getBookSeriesList(getUseAWSS3(), getCloudfrontURL(), sto);
		
		String sortBy = request.getParameter("sortBy");
		String sortByColumn = StringUtils.isNotBlank(sortBy) ? sortBy : "publishing_year";
		
//	 	SCHOLARSTOR-1350 
		String sortType = request.getParameter("sortType"); 

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		
		List<ArtifactCollection> filteredBookSeries = new ArrayList<ArtifactCollection>();
		for(ArtifactCollection artifactCollection : bookSeries) {
			List<Book> books = bookService.getSeriesBooks(artifactCollection.getCollectionId(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, sto, sortType);
			if(CollectionUtils.isNotEmpty(books) && books.size()>0) {
				filteredBookSeries.add(artifactCollection);
			}
		}
		
		request.setAttribute("bookSeriesList", filteredBookSeries);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			/*SCHOLARSTOR-985*/
		}else if(sto.getUser()==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("sunrisegenxlibrary")) {
			try {
			response.sendRedirect("/organsPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("entdigitallibrary")) {
			try {
			response.sendRedirect("/entPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("ortholibrary")) {
			try {
			response.sendRedirect("/orthoPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("physicianlibrary")) {
			try {
			response.sendRedirect("/iMedicineHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("obgynhub")) {
			try {
			response.sendRedirect("/obgynPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("guiderm")) {
			try {
			response.sendRedirect("/guidermHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}

		return SUCCESS;
	}

	@Action(value = "seriesBooks", interceptorRefs = { @InterceptorRef("fetchCommonData"), @InterceptorRef("bookAccessAnalyticsInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/books.ftl") })
	public String seriesBookList() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		if(GoogleIndexingNonDoiAndJCodeValidation.bookSeriesUrlCheck(request, response, getLogger())==null) {
		  return null;
		 }		                

		String url = request.getServerName();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);

		Long collectionId = StringUtils.isNotBlank(request.getParameter("collectionId")) ? Long.valueOf(request.getParameter("collectionId")) : 0;
		request.setAttribute("collectionId", collectionId);

		ArtifactCollection bookSeries = collectionService.getCollectionDetailsById(collectionId, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("bookSeriesTitle", bookSeries.getCollectionTitle());

		List<String> bookSpecialities = bookService.getAllBookSeriesSubjects(collectionId, sto);
		request.setAttribute("bookSpecialities", bookSpecialities);

		String sortBy = request.getParameter("sortBy");
		String sortByColumn = StringUtils.isNotBlank(sortBy) ? sortBy : "publishing_year";
//	 	SCHOLARSTOR-1350 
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

		List<Book> books = bookService.getSeriesBooks(collectionId, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, sto, sortType);
		request.setAttribute("books", books);

		int total = bookService.getSeriesBooksCount(collectionId, sto);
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

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			/*SCHOLARSTOR-985*/
		}else if(sto==null && url.contains("entdigitallibrary")) {
			try {
			response.sendRedirect("/entPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto==null && url.contains("sunrisegenxlibrary")) {
			try {
			response.sendRedirect("/organsPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto==null && url.contains("respiratorydigitallibrary")) {
			try {
			response.sendRedirect("/orthoPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto==null && url.contains("physicianlibrary")) {
			try {
			response.sendRedirect("/iMedicineHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("obgynhub")) {
			try {
			response.sendRedirect("/obgynPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("guiderm")) {
			try {
			response.sendRedirect("/guidermHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		
		else if(sto==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}

		return SUCCESS;
	}

	@Action(value = "seriesBookBrowse", results = { @Result(name = SUCCESS, location = "ftl/book/booksBrowse.ftl") })
	public String seriesBookBrowse() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			/*SCHOLARSTOR-985*/
		}else if(sto==null && url.contains("entdigitallibrary")) {
			try {
			response.sendRedirect("/entPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto==null && url.contains("sunrisegenxlibrary")) {
			try {
			response.sendRedirect("/organsPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto==null && url.contains("respiratorydigitallibrary")) {
			try {
			response.sendRedirect("/orthoPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto==null && url.contains("physicianlibrary")) {
			try {
			response.sendRedirect("/iMedicineHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("obgynhub")) {
			try {
			response.sendRedirect("/obgynPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("guiderm")) {
			try {
			response.sendRedirect("/guidermHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		else if(sto==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}		
		
		Long collectionId = StringUtils.isNotBlank(request.getParameter("collectionId")) ? Long.valueOf(request.getParameter("collectionId")) : 0;

		String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
		request.setAttribute("childCategory", childCategory);

		String sortBy = request.getParameter("sortBy");
		sortBy =sortBy.trim();
		request.setAttribute("sortBy", sortBy); 
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
//	 	SCHOLARSTOR-1350 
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
		int total = 0;
		if (!childCategory.equalsIgnoreCase("All")) {
//		 	SCHOLARSTOR-1350 
			books = bookService.getSeriesBookBrowse(collectionId, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, subjectId, sto, sortType);
			booksCount = bookService.getSeriesBookBrowseCount(collectionId, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, subjectId, sto);
			total = booksCount.size();

		} else {
			// 	SCHOLARSTOR-1350 
			books = bookService.getSeriesBooks(collectionId, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, sto, sortType);
			total = bookService.getSeriesBooksCount(collectionId, sto);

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

		return SUCCESS;
	}

	@Action(value = "bookReview", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/book/bookReview.ftl") })
	public String fetchBookReview() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		  if(GoogleIndexingNonDoiAndJCodeValidation.bookReviewUrlCheck(request, response, getLogger())==null) {
		  return null;
		  }

		String reviewType =request.getParameter("reviewType");
		request.setAttribute("reviewType", reviewType);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
		}

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		

		List<BookReview> bookReviews = bookService.getBookReviewList(getPublisherCode(), reviewType, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn);
		bookReviews.stream().forEach(bReview -> {
			bReview.setIsPdfExist(false);
			if(bReview.getReviewFileName() != null) {
				StringBuilder secureCommonPath = new StringBuilder();
				secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append("/books/").append(bReview.getIsbn()).append(FILE_SEP).append("review").append(FILE_SEP).append(reviewType).append(FILE_SEP).append(bReview.getReviewFileName());
				boolean availability = ScholarStorBookResourceAccessUtil.checkPDFFileExist(secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
				if (availability) {
					bReview.setIsPdfExist(true);
				}
			}else {
				bReview.setIsPdfExist(false);
			}
		});
		request.setAttribute("bookReviews", bookReviews);

		int total = bookService.getBookReviewCount(getPublisherCode(), reviewType);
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
		if (total > 0) {
			startCount = (pageNumber * itemPerPage - itemPerPage + 1);
		} else {
			startCount = 0;
		}

		request.setAttribute("startCount", startCount);

		int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
		request.setAttribute("endCount", endCount);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "bookReviewBrowse", results = { @Result(name = SUCCESS, location = "ftl/book/bookReviewBrowse.ftl") })
	public String bookReviewBrowse() {
		HttpServletRequest request = getRequest();

		String reviewType = request.getParameter("reviewType");
		request.setAttribute("reviewType", reviewType);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
		}

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<BookReview> bookReviews = bookService.getBookReviewList(getPublisherCode(), reviewType, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn);
		bookReviews.stream().forEach(bReview -> {
			bReview.setIsPdfExist(false);
			if(bReview.getReviewFileName() != null) {
			StringBuilder secureCommonPath = new StringBuilder();
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append("/books/").append(bReview.getIsbn()).append(FILE_SEP).append("review").append(FILE_SEP).append(reviewType).append(FILE_SEP).append(bReview.getReviewFileName());
			boolean availability = ScholarStorBookResourceAccessUtil.checkPDFFileExist(secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
			if (availability) {
				bReview.setIsPdfExist(true);
			}
			}else {
					bReview.setIsPdfExist(false);
			}
		});
		
		request.setAttribute("bookReviews", bookReviews);

		if (CollectionUtils.isNotEmpty(bookReviews)) {

			int total = bookService.getBookReviewCount(getPublisherCode(), reviewType);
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

		return SUCCESS;
	}

	public String renderBookPdf() {
		HttpServletRequest request = getRequest();

		String isbn = request.getParameter("isbn");
		String reviewType = request.getParameter("reviewType").toLowerCase();
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
		BookReview bookReviewDetail = bookService.getBookReviewDetail(getPublisherCode(), reviewType, isbn);
		secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append("/books/").append(isbn).append(FILE_SEP).append("review").append(FILE_SEP).append(reviewType).append(FILE_SEP);

		String templatePath = getTemplatePath();
		String contentDoiFile = bookReviewDetail.getReviewFileName();
		String fileNameWithOutExt = FilenameUtils.removeExtension(contentDoiFile);

		setInputStream(ScholarStorResourceAccessUtil.getArticlePDFFileContent(templatePath, secureCommonPath.toString(), "", fileNameWithOutExt, ".pdf", getUseAWSS3(), getS3Detail()));

		setContentType("application/pdf");
		setFileName(contentDoiFile + ".pdf");

		return SUCCESS;
	}

	@Action(value = "renderReviewHTMLFile", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/reviewHTMLReader.ftl") })
	public String renderReviewHTMLFile() {
		HttpServletRequest request = getRequest();

		String isbn = request.getParameter("isbn");
		String reviewType = request.getParameter("reviewType");
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
		BookReview bookReviewDetail = bookService.getBookReviewDetail(getPublisherCode(), reviewType, isbn);
		secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.BOOK_FOLDER).append(FILE_SEP).append(isbn).append(FILE_SEP).append(Constants.REVIIEW_FOLDER).append(FILE_SEP).append(reviewType.toLowerCase()).append(FILE_SEP);

		String templatePath = getTemplatePath();
		secureCommonPath.append(bookReviewDetail.getReviewFileName());

		String otherReviewHtmlContent = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, secureCommonPath.toString(), getUseAWSS3(), getS3Detail());

		request.setAttribute("bkReview", reviewType);

		request.setAttribute("otherReviewHtmlContent", otherReviewHtmlContent);
		return SUCCESS;

	}
}