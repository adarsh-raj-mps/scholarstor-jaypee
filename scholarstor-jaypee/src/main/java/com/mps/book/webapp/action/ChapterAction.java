package com.mps.book.webapp.action;

import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.codehaus.plexus.util.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;

import com.mps.book.model.Book;
import com.mps.book.model.BookResourceBean;
import com.mps.book.model.Chapter;
import com.mps.book.service.BookService;
import com.mps.book.service.ChapterService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Contributor;
import com.mps.common.model.DownloadAccessAnalytics;
import com.mps.common.model.DownloadRules;
import com.mps.common.model.RatingReview;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.PageAccessAnalyticsService;
import com.mps.common.service.RatingReviewService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Article;
import com.mps.journal.service.ArticleService;
import com.mps.video.service.VideoService;

import nl.captcha.Captcha;

public class ChapterAction extends BaseAction {
	private static final long serialVersionUID = -1826517862725896275L;

	private static final Logger log = LogManager.getLogger(ChapterAction.class);

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;
	@Value("${app.temp.filepath}")
	private String tempFilePathLocation;
	@Autowired
	private BookService bookService;

	@Autowired
	private ChapterService chapterService;

	@Autowired
	private RatingReviewService ratingReviewService;

	@Autowired
	PageAccessAnalyticsService pageAccessAnalyticsService;

	@Autowired
	private VideoService videoService;

	@Autowired
	IBrowseService browseService;
// JAYP-128
	@Autowired
	private ContentBrowseService contentBrowseService;
	
	@Autowired
	private CiplaBrowseService ciplaBrowseService;
	
	@Resource
	private ArticleService articleService;

	@Value("${cipla.my.page.url}")
	private String ciplaUrlHomePage;

	private String contentType;
	private String fileName;
	private InputStream inputStream;

	private Long userId;
	private String userType;
	private String ipAddress;

	private String ajaxResponse;

	private String redirectionUrl;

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

	@Action(value = "chapterDetails", interceptorRefs = { @InterceptorRef("chapterAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/book/chapterDetails.ftl"), @Result(name = "cipla", type = "redirect", location = "${redirectionUrl}") })
	public String chapterDetails() {

		log.debug("Inside ChapterAction.chapterDetails()");

		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		if(GoogleIndexingNonDoiAndJCodeValidation.singChapterUrlCheck(request, response, getLogger())==null) {
			return null;
			}
		
		String url = request.getServerName();
		String category = null;
		int isbnAccessCount = 0;
		String isbn = request.getParameter("isbn");
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null) {

			if (sto.getUser() != null) {
				request.setAttribute("user", sto.getUser());
			} else if (!sto.getInstitutes().isEmpty()) {
				request.setAttribute("institute", sto.getInstitutes());
			}
		}
		if (url.contains("ciplamed")) {
			request.setAttribute("ciplamed", "Y");
			if (sto != null) {
				if (sto.getUser() != null) {
					category = sto.getUser().getSpeciality();
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.CIPLA);
					isbnAccessCount = ciplaBrowseService.getIsbnAccessCheck(isbn, category);
					if (isbnAccessCount < 1) {
						request.setAttribute("ciplamedUserLogged", "Y");
					} else {
						request.setAttribute("ciplamedUserLogged", "LY");
					}
				} else {
					isbnAccessCount = ciplaBrowseService.getIsbnAccessCheck(isbn, category);
					if (isbnAccessCount < 1) {
						request.setAttribute("ciplamedUserLogged", "Y");
					} else {
						request.setAttribute("ciplamedUserLogged", "LY");
					}
				}
			}
		} else {
			request.setAttribute("ciplamed", "N");
			request.setAttribute("ciplamedUserLogged", "N");
		}
		BookResourceBean bookResourceBean = (BookResourceBean) request.getAttribute("chapterResourceBean");

		Book bookDetail = bookService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("book", bookDetail);

		String chapterNo = request.getParameter("chapterNo");
		Chapter chapterDetail = chapterService.getChapterDetails(bookDetail.getBookId(), chapterNo);

		if (bookResourceBean != null && isbn.equals(bookResourceBean.getIsbn()) && chapterNo.equals(bookResourceBean.getChapterFileName())) {
			chapterDetail.setChapterAccessType(bookResourceBean.getStrategyType());
		}

		request.setAttribute("chapter", chapterDetail);

		List<Contributor> contributors = chapterService.getChapterContributors(chapterDetail.getChapterId());
		request.setAttribute("chapterContributors", contributors);

		List<Book> relatedBooks = bookService.getRelatedBooksBySpecialty(bookDetail.getBookId(), 10, getUseAWSS3(), getCloudfrontURL(), sto);
		request.setAttribute("relatedBooks", relatedBooks);
		//pagination Code For Rating Review
		if (sto != null && sto.getUser() != null || !sto.getInstitutes().isEmpty()) {
		getRequest().setAttribute("startCount", defaultNoOfItems);
		Long chapterId = chapterDetail.getChapterId();
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<RatingReview> submitReview = ratingReviewService.getReviewStatusDetails(chapterId, Constants.INFO_TYPE_CHAPTER, startCount, itemPerPage);
		if (CollectionUtils.isNotEmpty(submitReview)) {
			getRequest().setAttribute("submitReviewDetails", submitReview);
			int total = ratingReviewService.getRatingReviewCount(chapterId, Constants.INFO_TYPE_CHAPTER);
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

		/*
		 * savePropertiesInSession(getRequest()); fetchCommonData(getRequest());
		 */

		return SUCCESS;
	}

	@Action(value = "fetchChapterRatingBrowse", results = { @Result(name = SUCCESS, location = "ftl/book/fetchReviewRatingDetails.ftl") })
	public String fetchChapterRatingBrowse() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		String isbn = request.getParameter("isbn");
		Long chapterId = Long.parseLong(request.getParameter("chapterId"));

		Book bookDetail = bookService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("book", bookDetail);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<RatingReview> fetchReview = ratingReviewService.getReviewStatusDetails(chapterId, Constants.INFO_TYPE_CHAPTER, startCount, itemPerPage);

		if (CollectionUtils.isNotEmpty(fetchReview)) {
			request.setAttribute("submitReviewDetails", fetchReview);

			int total = ratingReviewService.getRatingReviewCount(chapterId, Constants.INFO_TYPE_CHAPTER);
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

		/*
		 * savePropertiesInSession(request); fetchCommonData(request);
		 */

		return SUCCESS;
	}

	public String downloadChapterPdf() {
		HttpServletRequest request = getRequest();
		log.info("*********************:downloadChapterPdf  for PDF Download **************");
		Long chapterId = Long.valueOf(request.getParameter("chapterId"));
		String pdfPath = chapterService.getChapterPdfPath(chapterId);
		StringBuilder securePDFPath = new StringBuilder();
		securePDFPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books").append(FILE_SEP).append(pdfPath).append(".pdf");
		String templatePath = getTemplatePath();

		setInputStream(ScholarStorBookResourceAccessUtil.getChapterPDFFileContent(templatePath, securePDFPath.toString(), getUseAWSS3(), getS3Detail()));

		return SUCCESS;

	}

	public String validateCaptcha() throws UnsupportedEncodingException {
		// For Checking Captcha
		log.info("*********************:validateCaptcha  for PDF Download **************");
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		Captcha captcha = (Captcha) session.getAttribute(Captcha.NAME);
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		request.setCharacterEncoding("UTF-8");
		String answer = request.getParameter("captchaValue");
		String isbn = request.getParameter("isbn");
		String chapterId = request.getParameter("chapterId");
		String articleDoi = request.getParameter("articleDoi");

		int videoDownloadCountResult = 0;
		String status = null;
		Long instituteId = 0L;
		boolean chapterAvailabili=false;
		String downloadType=null;
		boolean isValidCaptcha=true;
		try {
			if (sto != null) {
				/*if (captcha.isCorrect(answer))*/
				// SCHOLARSTOR-1357
					if (isValidCaptcha){
					if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
						userId = sto.getUser().getUserId();
						instituteId = videoService.getInstituteId(userId);
						if (instituteId != null && instituteId != 0) {
							userId = instituteId;
							userType = Constants.SUBSCRIPTION_TYPE_INSTITUTIONAL;
						} else {
							userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
						}
					} else if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getInstitutes().get(0).getInstituteId() != null) {
						userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
						userType = Constants.SUBSCRIPTION_TYPE_INSTITUTIONAL;
					}else if(sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) { 
						userId = (long) 0;
						userType = Constants.REFERREL;
					}else {
						userId = (long) 0;
						userType = Constants.ANONYMOUS;
					}
					String tableName = tableName();
					int result = 0;
					log.info(":userId   ===========>" + userId + ": userType-------------->" + userType);
					if (chapterId != null || articleDoi != null) {
						if(articleDoi != null) {
							chapterId="0";
							chapterAvailabili = checkS3PdfAvailability(Long.parseLong(chapterId), articleDoi);		
							downloadType=Constants.INFO_TYPE_ARTICLE;
						}else {
							chapterAvailabili = checkS3PdfAvailability(Long.parseLong(chapterId),articleDoi);
							downloadType=Constants.INFO_TYPE_BOOK;
						}
						
						if (chapterAvailabili) {
							if(sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
								status = "success";	
								setAjaxResponse(status);
							}else {
							DownloadRules downloadrules = videoService.getDownloadrulesDetails(getPublisherCode(), userId,downloadType, userType);
							if (downloadrules != null) {
								int checkInsertCount = videoService.getDownloadCount(Long.toString(userId), userId, userType, downloadType, tableName, downloadrules.getDownloadInterval());
								if (downloadrules.getDownloadLimit() > checkInsertCount) {
									downloadTracking(Long.toString(userId), downloadType, userId, userType);
									status = "success";
								}
								//result = videoService.getDownloadCount(isbn, userId, userType, Constants.INFO_TYPE_BOOK, tableName, downloadrules.getDownloadInterval());
								else if (downloadrules.getDownloadLimit() <= checkInsertCount) {
									if (downloadrules.getContentType().equalsIgnoreCase(downloadType) && downloadrules.getDownloadInterval().equals("DAILY")) {
										status = "DailyFail";
									} else if (downloadrules.getContentType().equalsIgnoreCase(downloadType) && downloadrules.getDownloadInterval().equals("WEEKLY")) {
										status = "WeeklyFail";
									} else if (downloadrules.getContentType().equalsIgnoreCase(downloadType) && downloadrules.getDownloadInterval().equals("MONTHLY")) {
										status = "MonthlyFail";
									} else {
										status = "YearlyFail";
									}
								} else {
									status = "success";
								}

								setAjaxResponse(status);
							} else {//SCHOLARSTOR-1195
								log.info(":downloadrules ids  ===========>" + downloadrules);
								//downloadTracking(Long.toString(userId), Constants.INFO_TYPE_BOOK, userId, userType);
								setAjaxResponse("dLimitNoExist");
							}
							}
						} else {
							setAjaxResponse("PdfNoExist");
						}
					}// chapterIdCheck 
						//setAjaxResponse("fail");
				} else {
					setAjaxResponse("fail");
				}
			}
		} catch (Exception e) {
			log.error("Error Message under Download Counrt " + e.getMessage());
			setAjaxResponse("error");
		}
		/*if (captcha.isCorrect(answer)) {
			setAjaxResponse("success");
		} else {
			setAjaxResponse("fail");
		}*/

		return SUCCESS;
	}

	public String downloadPDF(Long chId, String chFileName,String articleDoi) throws FileNotFoundException, IOException {
		StringBuilder pathUrl = new StringBuilder();
		String filePath = tempFilePathLocation + FILE_SEP;
		final int arraySize = 8192;
		setContentType("application/pdf");
		Long chapterId = chId;
		String chapterName = null;
		
		String pdfPath=null;
		if(articleDoi!= null) {
			pdfPath = articleService.getArticlePdfPath(articleDoi);
			chapterName = chFileName.replace("/", "_");
			
		}else {
			pdfPath = chapterService.getChapterPdfPath(chapterId);	
			chapterName = chFileName;
			
		}
		 
		StringBuilder securePDFPath = new StringBuilder();
		String directoryName = filePath.concat("chapterPdf");
		File directory = new File(directoryName);
		if (directory.exists()) {
			FileUtils.cleanDirectory(directory);
			FileUtils.forceDelete(directory); // delete directory
			FileUtils.forceMkdir(directory); // create directory
		} else {
			FileUtils.forceMkdir(directory); // create directory
		}
		pathUrl.append(directoryName + FILE_SEP + chapterName + ".pdf");
		File file = new File(pathUrl.toString());
		try (OutputStream bos = new FileOutputStream(file);) {
			if(articleDoi != null) {
				securePDFPath.append(FILE_SEP).append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("journals").append(FILE_SEP).append(pdfPath).append(".pdf");	
			}else {
				securePDFPath.append(FILE_SEP).append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books").append(FILE_SEP).append(pdfPath).append(".pdf");	
			}
			
			String templatePath = getTemplatePath();
			InputStream stream = ScholarStorBookResourceAccessUtil.getChapterPDFFileContent(templatePath, securePDFPath.toString(), getUseAWSS3(), getS3Detail());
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

	public String downloadChapterPdfWithName() throws IOException {
		log.debug("Inside downloadChapterPdfWithId............");
		HttpServletRequest request = getRequest();
		HttpServletResponse responseObject = getResponse();
		setContentType("application/pdf");
		StringBuilder pathUrl = new StringBuilder();
		String chapterName = request.getParameter("chapterFileName");
		Long chapterId =0L;
		if(StringUtils.isNotBlank(request.getParameter("chapterId"))) {
			 chapterId = Long.valueOf(request.getParameter("chapterId"));	
		}
		String articleDoi = request.getParameter("articleDoi");

		// For Downloading PDF
		this.downloadPDF(chapterId, chapterName,articleDoi);
		
		int keyLength = 128;
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String filePath = tempFilePathLocation + FILE_SEP + "chapterPdf";
		if(articleDoi!= null) {
			String  journalPath =chapterName.replace("/", "_");
			pathUrl.append(filePath + FILE_SEP + journalPath + ".pdf");
		}else {
			pathUrl.append(filePath + FILE_SEP + chapterName + ".pdf");
		}
		
		File file = new File(pathUrl.toString());
		OutputStream out = null;
		try {
			if (file.exists()) {
				PDDocument doc = PDDocument.load(file);
				PDPageContentStream contentStream;
				LocalDateTime localDate = LocalDateTime.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMMM-yyyy hh:mm:ss");
				String formattedString = localDate.format(formatter);

				AccessPermission ap = new AccessPermission();
				ap = new AccessPermission();
				ap.setCanPrint(true);
				ap.setCanExtractContent(false);
				ap.setCanModify(false);
				ap.setCanExtractForAccessibility(false);
				StandardProtectionPolicy spp = new StandardProtectionPolicy("Mps%$1234$", "", ap);
				spp.setEncryptionKeyLength(keyLength);
				spp.setPermissions(ap);

				for (PDPage page : doc.getPages()) {
					contentStream = new PDPageContentStream(doc, page, AppendMode.APPEND, true, true);
					contentStream.beginText();
					contentStream.setFont(PDType1Font.TIMES_ROMAN, 10);
					contentStream.setNonStrokingColor(Color.DARK_GRAY);
					contentStream.newLineAtOffset(80, 30);
					if (sto.getUser() != null) {
						contentStream.showText(sto.getUser().getEmail() + " - " + formattedString);
					} else if (!sto.getInstitutes().isEmpty()) {
						contentStream.showText(sto.getIpAddr() + " - " + formattedString);
					}
					contentStream.endText();
					contentStream.saveGraphicsState();
					contentStream.close();
				}

				doc.protect(spp);
				doc.save(file);
				inputStream = new FileInputStream(file);
				out = responseObject.getOutputStream();
				responseObject.setHeader("Content-Disposition", "attachment;filename=" + chapterName + ".pdf");
				out = responseObject.getOutputStream();
				byte[] buffer = new byte[1024];
				int bytesRead = 0;
				while ((bytesRead = inputStream.read(buffer)) != -1) {
					out.write(buffer, 0, bytesRead);
				}
				doc.close();
			}

		} catch (Exception e) {
			log.debug("" + e.getMessage());
		} finally {
			if (out != null) {
				out.flush();
			}
		}
		setAjaxResponse("successfull");
		return SUCCESS;
	}

	private int downloadTracking(String id, String type, Long userId, String userType) {
		log.debug("***********************Go for Insert Download tracking Table ************************");
		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? "0" : "") + month;
		int year = currentDate.getYear();
		int result = 0;
		
		
		String tableName = "download_tracking" + "_" + currentMonth + "_" + year;
		HttpServletRequest request = ServletActionContext.getRequest();
		
		String isbn=request.getParameter("isbn");
		String chNo=request.getParameter("chapterNo");
		
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		//String chapterId = request.getParameter("chapterId");
		String articleDoi = request.getParameter("articleDoi");
		
		if(articleDoi != null) {
			//jayp-128
			int articleId = contentBrowseService.getArticleId(articleDoi);
			id=String.valueOf(articleId);
			type=Constants.INFO_TYPE_ARTICLE;
			System.out.println("<<  TYPE  >> :: "+ type);
			System.out.println("<<   ID  >> :: "+ id);
		}else {
			
			id = request.getParameter("chapterId");
			//downloadType=Constants.INFO_TYPE_BOOK;
			type=Constants.INFO_TYPE_CHAPTER;
			System.out.println("<<  TYPE  >> :: "+ type);
			System.out.println("<<   ID  >> :: "+ id);
		}
		if (sto != null) {
			if (userType.equals(Constants.SUBSCRIPTION_TYPE_INSTITUTIONAL)) {
				userType = Constants.INSTITUTION_FOLDER;
			} else if (userType.equals(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL)) {
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
			} else {
				userType = Constants.ANONYMOUS;
			}
			String videoId = request.getParameter("videoId");
			request = ServletActionContext.getRequest();
			HttpSession session = request.getSession();
			String sessionId = session.getId();
			long publisherId = browseService.getPublisherIdByCode(getPublisherCode());
			if (request.getHeader("X-FORWARDED-FOR") != null) {
				ipAddress = request.getHeader("X-FORWARDED-FOR");
				String[] ips = ipAddress.split(",");
				if (ips.length > 1) {
					ipAddress = ips[ips.length - 2].trim();
				} else if (ips.length == 1) {
					ipAddress = ips[0].trim();
				}
			}
			if (StringUtils.isBlank(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = request.getRemoteAddr();
			}

			String referrerUrl = request.getHeader(HttpHeaders.REFERER);
			DownloadAccessAnalytics downloadAccessAnalytics = new DownloadAccessAnalytics();
			downloadAccessAnalytics.setPublisherId(publisherId);
			downloadAccessAnalytics.setUserId(userId);
			downloadAccessAnalytics.setUserType(userType);
			downloadAccessAnalytics.setSessionId(sessionId);
			downloadAccessAnalytics.setRemoteIp(ipAddress);
			downloadAccessAnalytics.setDownloadId(id);
			//downloadAccessAnalytics.setDownloadId(chapterId);
			downloadAccessAnalytics.setDownloadType(type);
			//downloadAccessAnalytics.setDownloadType(Constants.INFO_TYPE_CHAPTER);
			downloadAccessAnalytics.setCreatedDate(LocalDateTime.now());
			downloadAccessAnalytics.setRefererUrl(referrerUrl);
			result = pageAccessAnalyticsService.insertDownloadAccessAnalytics(downloadAccessAnalytics, tableName);
		}
		log.debug("After Insert Download Tracking Table  : ===>" + result + ": Table Name is : " + tableName);
		return result;
	}

	public String tableName() {
		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? "0" : "") + month;
		int year = currentDate.getYear();
		int result = 0;
		String tableName = "download_tracking" + "_" + currentMonth + "_" + year;

		return tableName;
	}

	public boolean checkS3PdfAvailability(Long chapterId , String articleDoi) {
		boolean availability = false;
		StringBuilder securePDFPath = new StringBuilder();
		if (chapterId != null && articleDoi == null) {
			securePDFPath = new StringBuilder();
			String pdfPath = chapterService.getChapterPdfPath(chapterId);
			securePDFPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books").append(FILE_SEP).append(pdfPath).append(".pdf");
			availability = ScholarStorBookResourceAccessUtil.checkPDFFileExist(securePDFPath.toString(), getUseAWSS3(), getS3Detail());
			if (availability) {
				availability = true;
			}
		}else if(articleDoi != null) {
			String articlePdf = articleService.getArticlePdfPath(articleDoi);
			securePDFPath = new StringBuilder();
			securePDFPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("journals").append(FILE_SEP).append(articlePdf).append(".pdf");
			availability = ScholarStorBookResourceAccessUtil.checkPDFFileExist(securePDFPath.toString(), getUseAWSS3(), getS3Detail());
			if (availability) {
				availability = true;
			}	
		}
		return availability;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

}
