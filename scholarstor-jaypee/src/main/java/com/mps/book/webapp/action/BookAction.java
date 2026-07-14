package com.mps.book.webapp.action;

import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.book.model.Book;
import com.mps.book.model.BookFormat;
import com.mps.book.model.BookVolumes;
import com.mps.book.model.Chapter;
import com.mps.book.model.Section;
import com.mps.book.service.BookService;
import com.mps.book.service.ChapterService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.Contributor;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.PriceType;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.RatingReview;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.User;
import com.mps.common.service.CollectionService;
import com.mps.common.service.ISubscriptionPriceService;
import com.mps.common.service.RatingReviewService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;

public class BookAction extends BaseAction {

	private static final long serialVersionUID = 2033556249853750003L;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	@Value("${ciplamed.home.page.url}")
	private String ciplaUrlHomePage;

	@Value("${home.page.url}")
	private String ciplaHomePage;

	@Autowired
	private BookService bookService;

	@Autowired
	private ChapterService chapterService;

	@Autowired
	private VideoService videoService;

	@Autowired
	private CollectionService collectionService;

	@Autowired
	private ISubscriptionPriceService subscriptionPriceService;

	@Autowired
	private RatingReviewService ratingReviewService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Autowired
	FavouriteService favouriteService;

	private String contentType;
	private String fileName;
	private InputStream inputStream;
	private String ajaxResponse;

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

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "bookDetails", interceptorRefs = { @InterceptorRef("bookAccessCheck"), @InterceptorRef("bookAccessAnalyticsInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/bookDetails.ftl") })
	public String bookDetails() {
		getLogger().debug("Inside BookAction.bookDetails()");

		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		if(GoogleIndexingNonDoiAndJCodeValidation.singBookUrlCheck(request, response, getLogger())==null) {
			return null;
			}
		String url = request.getServerName();
		String isbn = request.getParameter("isbn");
		request.setAttribute("isbn", isbn);
		List<Long> favouriteList = null;
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Book");
			request.setAttribute("user", sto.getUser());
			request.setAttribute("customerType", sto.getUser().getCustomerType());
		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
			/*SCHOLARSTOR-985*/
		}else if(sto.getUser()==null && url.contains("entdigitallibrary")) {
			try {
			response.sendRedirect("/entPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("sunrisegenxlibrary")) {
			try {
			response.sendRedirect("/organsPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}else if(sto.getUser()==null && url.contains("respiratorydigitallibrary")) {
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
		}
		else if(sto.getUser()==null && url.contains("guiderm")) {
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
		else if(sto.getUser()==null && url.contains("ciplamed")) {
			request.setAttribute("cipla",true);
		}
			
		

		Book bookDetail = bookService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		
		if(bookDetail!=null) {
		bookDetail.setIsPdfExist(false);
		StringBuilder secureCommonPath = new StringBuilder();
		if(bookDetail.getReviewType()!=null) {
			secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append("/books/").append(isbn).append(FILE_SEP).append("review").append(FILE_SEP).append(bookDetail.getReviewType().toLowerCase()).append(FILE_SEP).append(isbn).append(".pdf");
			System.out.println("IF Condition :"+secureCommonPath);
		}else {
			secureCommonPath.append(FILE_SEP).append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append("/books/").append(isbn).append(FILE_SEP).append("review").append(FILE_SEP).append(bookDetail.getReviewType()).append(FILE_SEP).append(isbn).append(".pdf");
			System.out.println("ELSE Condition :"+secureCommonPath);
		}
		boolean availability = ScholarStorBookResourceAccessUtil.checkPDFFileExist(secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
		if (availability) {
			bookDetail.setIsPdfExist(true);
			}
		}
		
		//		Integer bookReview = bookService.getBookRatingDetails(bookDetail.getBookId());
		//		if (bookReview != null) {
		//			bookDetail.setStarRating(bookReview.toString());
		//		}
		if (bookDetail == null) {
			String customerType = sto.getUser().getCustomerType();
			try {
				if (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
					response.sendRedirect("/entPharmaHome");
				} else if (customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
					response.sendRedirect("/organsPharmaHome");
				} else if (customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
					response.sendRedirect("/orthoPharmaHome");
				}else if (customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
					response.sendRedirect("/iMedicineHome");
				}else if (customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
					response.sendRedirect("/obgynPharmaHome");
				}else if (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
					response.sendRedirect("/sunPharmaHome");
				}
			} catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : " + e.getMessage());
			}
		}
		
		String bookContentType = bookDetail.getContentType();

		if (bookContentType.equals(Constants.INFO_TYPE_BOOK)) {
			if (bookDetail != null && CollectionUtils.isNotEmpty(favouriteList)) {
				if (favouriteList.contains(bookDetail.getBookId())) {
					bookDetail.setIsFavourite("Y");
				}
			}

			request.setAttribute("book", bookDetail);
			request.setAttribute("identifier", getHomePageUrl() + "/book/" + bookDetail.getIsbn());

			Long bookId = bookDetail.getBookId();

			Map<String, String> bookSettingMap = bookService.getBookSettings(bookId);
			request.setAttribute("bookSettingMap", bookSettingMap);

			ArtifactCollection bookSeries = collectionService.getCollectionDetailsByArtifactId(bookContentType, bookId, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("bookSeries", bookSeries);

			List<BookVolumes> bookVolumeList = bookService.getBookVolume(bookId);
			List<Section> sectionList = null;

			if (CollectionUtils.isNotEmpty(bookVolumeList)) {
				sectionList = bookService.getBookSectionsByVolume(bookId, bookContentType, bookVolumeList.get(0).getVolumeId());
				request.setAttribute("bookVolumeList", bookVolumeList);
			} else {
				sectionList = bookService.getBookSections(bookId, bookContentType);

			}
			request.setAttribute("sectionList", sectionList);

			List<Contributor> bookContributors = bookService.getBookContributors(bookId);
			request.setAttribute("bookContributors", bookContributors);
			List<Chapter> chapterList = null;
			if (CollectionUtils.isNotEmpty(bookVolumeList)) {
				 chapterList = chapterService.getChaptersByVolume(bookId, bookVolumeList.get(0).getVolumeId(), request);
				//checkS3PdfAvailability(chapterList);
				request.setAttribute("chapterList", chapterList);
			} else {
				 chapterList = chapterService.getChapterList(bookId, request);
				//checkS3PdfAvailability(chapterList);
				request.setAttribute("chapterList", chapterList);
			}
			request.setAttribute("isReferrel", sto.isReferrelVal());
			List<Video> videoList = null;
			if (CollectionUtils.isNotEmpty(bookVolumeList)) {
				videoList = videoService.getVideosByBookAndVolumeId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, bookVolumeList.get(0).getVolumeId(), request);
				request.setAttribute("videoList", videoList);
			} else {
				videoList = videoService.getVideosByBookId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, request);
				request.setAttribute("videoList", videoList);
			}

			List<Book> relatedBooks = bookService.getRelatedBooksBySpecialty(bookId, 10, getUseAWSS3(), getCloudfrontURL(), sto);
			/*if (!CollectionUtils.isEmpty(relatedBooks)) {
				for (Book bookRating : relatedBooks) {
					Integer bookReview = bookService.getRelatedBooksRating(bookRating.getBookId(), Constants.INFO_TYPE_BOOK);
					if (bookReview != null) {
						bookRating.setRating(bookReview.toString());
					}
				}
			}*/
			request.setAttribute("relatedBooks", relatedBooks);
			if (sto != null && sto.getUser() != null || !sto.getInstitutes().isEmpty()) {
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
				List<RatingReview> submitReview = ratingReviewService.getReviewStatusDetails(bookId, reviewType, startCount, itemPerPage);
				if (CollectionUtils.isNotEmpty(submitReview)) {
					getRequest().setAttribute("submitReviewDetails", submitReview);
					int total = ratingReviewService.getRatingReviewCount(bookId, Constants.INFO_TYPE_BOOK);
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
		}
		//		savePropertiesInSession(getRequest());
		//		fetchCommonData(getRequest());
		return SUCCESS;
	}
	/*Browsing the RatingReview  */

	@Action(value = "fetchBookReviewRatingBrowse", results = { @Result(name = SUCCESS, location = "ftl/book/fetchReviewRatingDetails.ftl") })
	public String fetchBookReviewRatingBrowse() {
		HttpServletRequest request = getRequest();
		String reviewType = Constants.INFO_TYPE_BOOK;
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		Long bookId = Long.parseLong(request.getParameter("bookId"));
		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<RatingReview> submitReview = ratingReviewService.getReviewStatusDetails(bookId, reviewType, startCount, itemPerPage);
		if (CollectionUtils.isNotEmpty(submitReview)) {
			request.setAttribute("submitReviewDetails", submitReview);

			int total = ratingReviewService.getRatingReviewCount(bookId, reviewType);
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
		/* Ending pagination */

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "chapterTOC", results = { @Result(name = "success", type = "freemarker", location = "ftl/book/chapterTOC.ftl") })
	public String chapterTOC() {

		getLogger().debug("Inside BookAction.chapterTOC()");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		
		String isbn = request.getParameter("isbn");

		Book bookDetail = bookService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("book", bookDetail);

		List<Chapter> chapterList = chapterService.getChapterList(bookDetail.getBookId(), request);
		request.setAttribute("chapters", chapterList);

		return SUCCESS;

	}

	@Action(value = "bookEditorDetails", results = { @Result(name = "success", type = "freemarker", location = "ftl/book/bookEditorialInfo.ftl") })
	public String bookEditorDetails() {

		return SUCCESS;
	}

	public String downloadBookEpub() {
		HttpServletRequest request = getRequest();

		String isbn = request.getParameter("isbn");
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
		secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books").append(FILE_SEP).append(isbn).append(FILE_SEP).append(isbn).append(".epub");

		String templatePath = getTemplatePath();

		setInputStream(ScholarStorBookResourceAccessUtil.getBookEpubFileContent(templatePath, secureCommonPath.toString(), getUseAWSS3(), getS3Detail()));

		setContentType("application/epub+zip");
		setFileName(isbn + ".epub");
		return SUCCESS;
	}

	@Action(value = "addBookInCart", results = { @Result(name = "success", type = "freemarker", location = "ftl/book/addBookInCart.ftl") })
	public String addBookInCart() {

		HttpServletRequest request = getRequest();

		List<SubjectCategoryData> subjectCategories = subjectCategoryService.getFirstLevelSubjectCategories();
		request.setAttribute("subjectCategoriesList", subjectCategories);

		List<PriceType> priceTypeList = subscriptionPriceService.getPriceType();
		request.setAttribute("priceTypeList", priceTypeList);

		List<BookFormat> bookFormatList = subscriptionPriceService.getBookFormat();
		request.setAttribute("bookFormatList", bookFormatList);

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		request.setAttribute("sto", sto);

		return SUCCESS;
	}

	public String referToFriend() {

		HttpServletRequest request = getRequest();
		String domainName = request.getServerName();
		getLogger().debug("In BookAction  - **********************>" + domainName);
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
		}
		String senderName = request.getParameter("senderNameNew");
		String senderEmail = request.getParameter("senderEmailNew");
		String recipientName = request.getParameter("recipientNameNew");
		String recipientEmail = request.getParameter("recipientEmailNew");
		String message = request.getParameter("messageNew");
		String subject = request.getParameter("subjectNew");
		String isbn = request.getParameter("isbn");
		String bookTitle = request.getParameter("title");
		String caseBook = request.getParameter("caseBook");
		String cType = "";
		if (request.getParameter("cType") != null && !request.getParameter("cType").isEmpty()) {
			cType = request.getParameter("cType").trim();
			cType = cType.replaceAll("\\s", "");
		}
		String rid = request.getParameter("rid");
		try {
			// Customer Service
			String customerServiceTemplateName = "referToFriend.ftl";
			Map<String, Object> model = new HashMap<>();
			model.put("senderName", senderName);
			model.put("senderEmail", senderEmail);
			model.put("recipientName", recipientName);
			model.put("recipientEmail", recipientEmail);
			model.put("message", message);
			model.put("subject", subject);
			model.put("isbn", isbn);
			model.put("bookTitle", bookTitle);
			model.put("caseBook", caseBook);
			if (sto != null && (sto.getUser() != null) && (sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y"))) {
				model.put("jaypeeportal", getCiplaHomePageUrl());
				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "ciplaBooks");
				} else if (cType.equalsIgnoreCase((Constants.INFO_TYPE_VIDEOATLAS).replaceAll("\\s", ""))) {
					model.put("cType", "ciplaVideoAtlasDetail");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "ciplaVideo");
				}
				model.put("isCiplaUser", "Y");
				if (domainName.contains("ciplamed")) {
					model.put("jaypeedigitalportal", ciplaUrlHomePage);
				} else {
					model.put("jaypeedigitalportal", ciplaHomePage);
				}

				String ciplaDetailsPage = getCiplaHomePageUrl();
				//ciplaDetailsPage = ciplaDetailsPage.replace(ciplaDetailsPage.substring(ciplaDetailsPage.length() - 10), "");
				ciplaDetailsPage = ciplaDetailsPage.replace("/ciplaMyPage", "");
				model.put("ciplaDetailsPage", ciplaDetailsPage);
				//String replaceString=getCiplaHomePageUrl().replace("ciplaPage","");
			} else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("sunpharmaportal", getSunPharmaHomePageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("entpharmaportal", getEntPharmaHomePageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("organspharmaportal", getOrgansPharmaHomePageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("orthopharmaportal", getOrthocrineReferPageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("imedicineportal", getImedicineReferPageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("obgynpharmaportal", getObgynPharmaHomePageurl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else {
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("sunpharmaportal", getSunPharmaHomePageUrl());
				model.put("entpharmaportal", getEntPharmaHomePageUrl());
				model.put("organspharmaportal", getOrgansPharmaHomePageUrl());
				model.put("orthopharmaportal", getOrthocrineReferPageUrl());
				model.put("imedicineportal", getImedicineReferPageUrl());
				model.put("obgynpharmaportal", getObgynPharmaHomePageurl());
				//model.put("customerType", sto.getUser().getCustomerType());
				model.put("cType", cType);
			}

			model.put("rid", rid);
			Properties properties = getMailProperties();
			if(!senderName.trim().isEmpty() || senderName!=null && !senderEmail.trim().isEmpty() || senderEmail!=null && !recipientName.trim().isEmpty() || recipientName!=null && !recipientEmail.trim().isEmpty() || recipientEmail!=null && !message.trim().isEmpty() || message!=null && !subject.trim().isEmpty() || subject!=null ) {
				getMailEngine().sendEmail(properties, getAppFromEmail(), recipientEmail, "Refer to friend", customerServiceTemplateName, model);
				setAjaxResponse("successfull");
			}else {
				setAjaxResponse("unsuccessfull");
			}
			

		} catch (Exception e) {
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}

	public String recommendToLibrarian() {
		HttpServletRequest request = getRequest();
		String domainName = request.getServerName();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			request.setAttribute("isCiplaUser", sto.getUser().getIsCiplaUser());
		}
		String bookTitle = request.getParameter("title");
		String isbn = request.getParameter("isbn");
		String caseBook = request.getParameter("caseBook");
		String libName = request.getParameter("libName");
		String libEmail = request.getParameter("libEmail");
		String pName = request.getParameter("pName");
		String pEmail = request.getParameter("pEmail");
		String pOrg = request.getParameter("pOrg");
		String pDept = request.getParameter("pDept");
		String pCountry = request.getParameter("pCountry");
		String recReason = request.getParameter("recReason");
		String cType = "";
		if (request.getParameter("cType") != null && !request.getParameter("cType").isEmpty()) {
			cType = request.getParameter("cType").trim();
			cType = cType.replaceAll("\\s", "");
		}
		String rid = request.getParameter("rid");

		try {
			// Customer Service
			String customerServiceTemplateName = "recommendToLibrarian.ftl";
			Map<String, Object> model = new HashMap<>();
			model.put("libName", libName);
			model.put("libEmail", libEmail);
			model.put("pName", pName);
			model.put("pEmail", pEmail);
			model.put("pOrg", pOrg);
			model.put("pDept", pDept);
			model.put("isbn", isbn);
			model.put("bookTitle", bookTitle);
			model.put("pCountry", pCountry);
			model.put("recReason", recReason);
			model.put("caseBook", caseBook);
			if (sto != null && (sto.getUser() != null) && (sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y"))) {
				model.put("jaypeeportal", getCiplaHomePageUrl());
				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "ciplaBooks");
				} else if (cType.equalsIgnoreCase((Constants.INFO_TYPE_VIDEOATLAS).replaceAll("\\s", ""))) {
					model.put("cType", "ciplaVideoAtlasDetail");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "ciplaVideo");
				}
				model.put("isCiplaUser", "Y");
				if (domainName.contains("ciplamed")) {
					model.put("jaypeedigitalportal", ciplaUrlHomePage);
				} else {
					model.put("jaypeedigitalportal", ciplaHomePage);
				}
				String ciplaDetailsPage = getCiplaHomePageUrl();
				ciplaDetailsPage = ciplaDetailsPage.replace("/ciplaMyPage", "");
				model.put("ciplaDetailsPage", ciplaDetailsPage);
			}
			/*SunPharma changes*/
			else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("sunpharmaportal", getSunPharmaHomePageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("entpharmaportal", getEntPharmaHomePageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("organspharmaportal", getOrgansPharmaHomePageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("orthopharmaportal", getOrthocrineReferPageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("imedicineportal", getImedicineReferPageUrl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {

				if (cType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					model.put("cType", "Book");
				} else if (cType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					model.put("cType", "Video");
				}
				model.put("obgynpharmaportal", getObgynPharmaHomePageurl());
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else {
				model.put("jaypeedigitalportal", getHomePageUrl());
				model.put("jaypeeportal", getHomePageUrl());
				model.put("sunpharmaportal", getSunPharmaHomePageUrl());
				model.put("entpharmaportal", getEntPharmaHomePageUrl());
				model.put("organspharmaportal", getOrgansPharmaHomePageUrl());
				model.put("orthopharmaportal", getOrthocrineReferPageUrl());
				model.put("imedicineportal", getImedicineReferPageUrl());
				model.put("obgynpharmaportal", getObgynPharmaHomePageurl());
				//model.put("customerType", sto.getUser().getCustomerType());
				model.put("cType", cType);
			}

			model.put("rid", rid);

			Properties properties = getMailProperties();
			if(StringUtils.isNotBlank(bookTitle) && StringUtils.isNotBlank(isbn) && StringUtils.isNotBlank(recReason) && StringUtils.isNotBlank(libName) && StringUtils.isNotBlank(libEmail) && StringUtils.isNotBlank(pName) && StringUtils.isNotBlank(pEmail)) {
				getMailEngine().sendEmail(properties, getAppFromEmail(), libEmail, "Recommend To Librarian", customerServiceTemplateName, model);
				setAjaxResponse("successfull");
			}else {
				setAjaxResponse("unsuccessfull");
			}
		
		} catch (Exception e) {
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}

	/*@Action(value = "addBookToFavourites", results = { @Result(name = "success", type = "freemarker", location = "ftl/userAccount/myAccount.ftl") })*/
	public String addBookToFavourite() {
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

			PublisherDTO publisher = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			favouriteDTO.setPublisherId(Long.valueOf(publisher.getPublisherId()));
			favouriteDTO.setFavouriteType(favType);
			favouriteDTO.setFavouriteType(Constants.INFO_TYPE_BOOK);
			favouriteDTO.setFavouriteTypeId(favTypeId);

			favouriteService.addToFavourite(favouriteDTO);
			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class BookAction : addBookToFavourite " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}

	@Action(value = "fetchChapterDetails", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String fetchChapterDetails() {
		getLogger().info("Inside BookAction.fetchChapterDetails() to fetch chapters of perticular section");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			//favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Book");
			request.setAttribute("user", sto.getUser());
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		String bookIdString = request.getParameter("bookId");
		String sectionIdString = request.getParameter("selectionId");

		Long bookId = Long.parseLong(bookIdString);
		Long sectionId = Long.parseLong(sectionIdString);

		List<Chapter> chapterList = chapterService.getChaptersBySection(bookId, sectionId, request);
		request.setAttribute("chapterList", chapterList);

		request.setAttribute("isbn", request.getParameter("isbn"));

		return SUCCESS;
	}

	@Action(value = "fetchSection", results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String fetchSection() {
		getLogger().info("Inside BookAction.fetchSection() to fetch section of perticular volume");
		HttpServletRequest request = getRequest();
		String volumeId = request.getParameter("volumeId");
		String bookkId = request.getParameter("bookId");
		String bookContentType = request.getParameter("contentType");
		Long bookVolumeId = Long.parseLong(volumeId);
		Long bookId = Long.parseLong(bookkId);
		List<Section> sectionList = bookService.getBookSectionsByVolume(bookId, bookContentType, bookVolumeId);
		request.setAttribute("sectionList", sectionList);

		return SUCCESS;
	}

	@Action(value = "fetchChapterByVolumeId", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String fetchChapterByVolumeId() {
		getLogger().info("Inside BookAction.getChaptersVolumeId() to fetch all chapters of a perticular volume");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String volumeId = request.getParameter("volumeId");
		String bkId = request.getParameter("bookId");
		Long bookVolumeId = Long.parseLong(volumeId);
		Long bookId = Long.parseLong(bkId);
		if (sto.getUser() != null) {
			request.setAttribute("user", sto.getUser());
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		List<Chapter> chapterList = chapterService.getChaptersByVolume(bookId, bookVolumeId, request);
		request.setAttribute("chapterList", chapterList);
		request.setAttribute("isbn", request.getParameter("isbn"));
		return SUCCESS;
	}

	@Action(value = "fetchChapters", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/fetchChapterList.ftl") })
	public String fetchChapters() {
		getLogger().info("Inside BookAction.getChapters() to fetch all chapters of book when volume not available");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getUser() != null) {
			request.setAttribute("user", sto.getUser());
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			request.setAttribute("isCipla", sto.getUser().getIsCiplaUser());

		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		String bkId = request.getParameter("bookId");
		Long bookId = Long.parseLong(bkId);
		List<Chapter> chapterList = chapterService.getChapterList(bookId, request);
		request.setAttribute("chapterList", chapterList);
		request.setAttribute("isbn", request.getParameter("isbn"));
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
}
