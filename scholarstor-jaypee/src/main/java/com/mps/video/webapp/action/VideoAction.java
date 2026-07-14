package com.mps.video.webapp.action;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;

import com.mps.book.model.Book;
import com.mps.book.model.BookResourceBean;
import com.mps.book.model.BookVolumes;
import com.mps.book.model.Section;
import com.mps.book.service.BookService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.DownloadAccessAnalytics;
import com.mps.common.model.DownloadRules;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.RatingReview;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.PageAccessAnalyticsService;
import com.mps.common.service.RatingReviewService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.service.JournalService;
import com.mps.video.model.Range;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;
import com.mps.video.util.VideoResourceUtil;

public class VideoAction extends BaseAction {

	private static final long serialVersionUID = -1140449798850335945L;

	@Autowired
	private VideoService videoService;

	@Autowired
	private BookService bookService;

	@Autowired
	IBrowseService browseService;
	
	@Resource
	private JournalService journalService;

	@Autowired
	PageAccessAnalyticsService pageAccessAnalyticsService;

	@Autowired
	private RatingReviewService ratingReviewService;

	@Autowired
	FavouriteService favouriteService;

	@Autowired
	private CiplaBrowseService ciplaBrowseService;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	@Value("${page.no.of.videos}")
	private int defaultNoOfVideos;

	@Value("${recent.no.of.videos}")
	private String recentCount;

	@Value("${cipla.my.page.url}")
	private String ciplaUrlHomePage;

	@Value("${app.videoReport.email}")
	private String videoReport;

	private String contentType;
	private String fileName;
	private InputStream inputStream;
	private String downloadFile;
	private String targetUrl;
	private String redirectionUrl;
	private String ajaxResponse;

	private Long userId;
	private String userType;
	private String ipAddress;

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

	public String getDownloadFile() {
		return downloadFile;
	}

	public void setDownloadFile(String downloadFile) {
		this.downloadFile = downloadFile;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "videoList", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoList.ftl") })
	public String videoList() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		if(GoogleIndexingNonDoiAndJCodeValidation.videoListUrlCheck(request, response, getLogger())==null) {
			return null;
		}
		
		String url = request.getServerName();

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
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
		}else if(sto.getUser()==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		else if(sto.getUser()==null && url.contains("ciplamed")) {
			request.setAttribute("cipla",true);
		}
		User user = sto.getUser();

		String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
		request.setAttribute("category", category);

		List<Video> recentVideos = videoService.getRecentVideos(getPublisherCode(), Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL(), sto);
		request.setAttribute("recentVideos", recentVideos);

		List<Video> mostViewedVideos = videoService.getMostViewedVideos(getPublisherCode(), defaultNoOfVideos, getUseAWSS3(), getCloudfrontURL(), sto);
		request.setAttribute("mostViewedVideos", mostViewedVideos);

		List<String> specialities = videoService.getAllVideoSubjects(category, sto);
		Set<String> specialitie = new HashSet<>(specialities);
		TreeSet myTreeSet = new TreeSet();
		myTreeSet.addAll(specialitie);
		request.setAttribute("specialities", myTreeSet);
		//request.setAttribute("specialities", specialitie);

		List<Video> allVideos = videoService.getVideosByCount(getPublisherCode(), Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL(), sto);
		request.setAttribute("allVideos", allVideos);

		List<Long> favouriteVideos = null;
		if (user != null) {
			favouriteVideos = favouriteService.fetchFavouriteListByUserId(user.getUserId(), Constants.INFO_TYPE_VIDEO);
			request.setAttribute("user", user);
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

	@Action(value = "videoListings", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videos.ftl") })
	public String videoListings() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response =getResponse();
		String url=request.getServerName();
		
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing			
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"events","EventSeminarAction.java","showEvents()")==null) {
	   return null;
	   }
		
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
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
		}else if(sto.getUser()==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		else if(sto.getUser()==null && url.contains("ciplamed")) {
			request.setAttribute("cipla",true);
		}
		
		List<Long> favouriteList = null;
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_VIDEO);
			request.setAttribute("user", sto.getUser());
		}
		String searchKey = StringUtils.isNotBlank(request.getParameter("searchKey")) ? request.getParameter("searchKey") : "";
		request.setAttribute("searchKey", searchKey);

		String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
		request.setAttribute("category", category);

		List<String> specialities = videoService.getAllVideoSubjects(category, sto);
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

		List<Video> videos = videoService.getVideoList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, category, bookContentType, searchKey, sto);

		if (CollectionUtils.isNotEmpty(videos)) {
			if (CollectionUtils.isNotEmpty(favouriteList)) {
				for (Video video : videos) {
					if (favouriteList.contains(video.getVideoId())) {
						video.setIsFavourite("Y");
					}
				}
			}

			request.setAttribute("videos", videos);
			int total = videoService.getVideoListCount(getPublisherCode(), category, bookContentType, searchKey, sto);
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
			//	SCHOLARSTOR-1353
				int loopArticle = Constants.LOOP_INT_10 + pageNo;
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
		return SUCCESS;

	}

	@Action(value = "videosBrowse", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videosBrowse.ftl") })
	public String videosBrowse() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url=request.getServerName();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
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
		}else if(sto.getUser()==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		else if(sto.getUser()==null && url.contains("ciplamed")) {
			request.setAttribute("cipla",true);
		}
		

		String contentType = StringUtils.isNotBlank(request.getParameter("contentType")) ? ("Book".equals(request.getParameter("contentType")) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(request.getParameter("contentType")) ? "Video Atlas" : ("Journal".equals(request.getParameter("contentType")) ? "Journal" : "all")) : "all";
		request.setAttribute("contentType", contentType);

		String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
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

		List<Video> videos = videoService.getVideoList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, category, contentType, searchKey, sto);
		//List<Video> getRecentVideos = videoService.getRecentVideos(getPublisherCode(), Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL());

		//	List<Video> getMostViewedVideos = videoService.getMostViewedVideos(getPublisherCode(), Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL());
		/*request.setAttribute("mostViewedVideos", getMostViewedVideos);*/

		List<Long> favouriteList = null;
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), "Video");
			request.setAttribute("user", sto.getUser());
		}

		if (CollectionUtils.isNotEmpty(videos)) {

			if (CollectionUtils.isNotEmpty(favouriteList)) {
				for (Video video : videos) {
					if (favouriteList.contains(video.getVideoId())) {
						video.setIsFavourite("Y");
					}
				}
				/*if (CollectionUtils.isNotEmpty(getRecentVideos)) {
					for (Video video : getRecentVideos) {
						if (favouriteList.contains(video.getVideoId())) {
							video.setIsFavourite("Y");
						}
					}
				}
				if (CollectionUtils.isNotEmpty(getMostViewedVideos)) {
					for (Video video : getMostViewedVideos) {
						if (favouriteList.contains(video.getVideoId())) {
							video.setIsFavourite("Y");
						}
					}
				}*/
			}

			request.setAttribute("videos", videos);
			//request.setAttribute("recentVideos", getRecentVideos);
			//	request.setAttribute("mostViewedVideos", getMostViewedVideos);
			int total = videoService.getVideoListCount(getPublisherCode(), category, contentType, searchKey, sto);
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
				//SCHOLARSTOR-1353
				int loopArticle = Constants.LOOP_INT_10 + pageNo;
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

	@Action(value = "videoDetails",
			interceptorRefs = { @InterceptorRef("bookAccessCheck"), @InterceptorRef("videosAccessAnalyticsInterceptor") },
			results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoDetails.ftl"), @Result(name = "cipla", type = "redirect", location = "${redirectionUrl}") })
	public String videoDetails() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		if(GoogleIndexingNonDoiAndJCodeValidation.videoUrlCheck(request, response, getLogger())==null) {
			return null;
			}
		String url = request.getServerName();
		int isbnAccessCount = 0;
		String category = null;
		String isbn = request.getParameter("isbn");
		Long videoId = Long.valueOf(request.getParameter("videoId"));
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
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
		}else if(sto.getUser()==null && url.contains("digitallibrary")) {
			try {
			response.sendRedirect("/sunPharmaHome");
			}catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
			}
		}
		
		/*if (url.contains("ciplamed")) {
			request.setAttribute("ciplamed", "Y");
		} else {
			request.setAttribute("ciplamed", "N");
		}*/
		/*if (url.contains("ciplamed")) {
			request.setAttribute("ciplamed", "Y");
			if (sto != null) {
				if (sto.getUser() != null) {
					request.setAttribute("ciplamedUserLogged", "Y");
				}
			}
		} else {
			request.setAttribute("ciplamed", "N");
			request.setAttribute("ciplamedUserLogged", "N");
		}*/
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
		if (sto.getUser() != null) {
			request.setAttribute("user", sto.getUser());
		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}

		Video video = videoService.getVideoDetails(isbn, videoId);
		request.setAttribute("video", video);
		if (StringUtils.isNotBlank(video.getAuthors())) {
			String[] authorArray = video.getAuthors().split(",");
			request.setAttribute("authorList", Arrays.asList(authorArray));
		}
		request.setAttribute("identifier", getHomePageUrl() + "/video/" + isbn + "/" + videoId);

		String authorNames = videoService.getVideoAuthors(videoId);
		request.setAttribute("authorNames", authorNames);

		List<Video> relatedVideos = videoService.getRelatedVideos(getPublisherCode(), isbn, videoId, 10, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("relatedVideos", relatedVideos);

		BookResourceBean rb = (BookResourceBean) request.getAttribute("bookResourceBean");
		request.setAttribute("strategyType", rb.getStrategyType());
		
		if(sto.getUser()!=null &&(rb.getStrategyType().equalsIgnoreCase("Paid"))) {
			String customerType = sto.getUser().getCustomerType();
			try {
				if (customerType!=null && (customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()))) {
					response.sendRedirect("/iMedicineHome");
				} else if (customerType!=null && (customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()))) {
					response.sendRedirect("/orthoPharmaHome");
				} else if (customerType!=null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()))) {
					response.sendRedirect("/entPharmaHome");
				} else if (customerType!=null && (customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()))) {
					response.sendRedirect("/organsPharmaHome");
				}else if (customerType!=null && (customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
					response.sendRedirect("/obgynPharmaHome");
				} else if (customerType!=null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {
					response.sendRedirect("/sunPharmaHome");
				}  else if (customerType!=null && (customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
					response.sendRedirect("/guidermHome");
				} 
			} catch (Exception e) {
				getLogger().debug(" Error Exception in Sto Level for Redirect : " + e.getMessage());
			}
		}
		
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/books/").append(video.getIsbn()).append(FILE_SEP).append("video").append(FILE_SEP).append(video.getFileName());
		if (VideoResourceUtil.checkVideoExist(secureVideoPath.toString(), getUseAWSS3(), getS3Detail())) {
			request.setAttribute("videoAvailable", Constants.VIDEO_AVAILABILITY);
		} else {
			request.setAttribute("videoAvailable", Constants.VIDEO_NOT_AVAILABILITY);
		}
		
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	public String renderVideo() {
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

		Video video = videoService.getVideoDetails(isbn, videoId);

		String videoFileName = video.getFileName();
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/books/").append(video.getIsbn()).append(FILE_SEP).append("video").append(FILE_SEP).append(video.getFileName());
		setFileName(isbn + "_" + videoFileName);
		setContentType("video/mp4");
		long videoSize = video.getFileSize();

		String status = processRequest(request, response, secureVideoPath.toString(), videoSize);

		return status;
	}
	public String renderSelectedJournalVideo() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String jCode = request.getParameter("isbn");
		Long videoId = Long.valueOf(request.getParameter("videoId"));
		String volumeId = request.getParameter("isbn");
		Long issueNumber = Long.valueOf(request.getParameter("videoId"));
		String downloadYN = StringUtils.isNotBlank(request.getParameter("download")) ? request.getParameter("download") : "N";
		if ("Y".equals(downloadYN)) {
			setDownloadFile("attachment");
		} else {
			setDownloadFile("inline");
		}

		Video video = videoService.getJournalVideoDetails(jCode, videoId);

		String videoFileName = video.getFileName();
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(video.getIsbn()).append("/"+volumeId+"/"+issueNumber+"/").append(FILE_SEP).append("Video").append(FILE_SEP).append(video.getFileName());
		setFileName(jCode + "_" + videoFileName);
		setContentType("video/mp4");
		long videoSize = video.getFileSize();

		String status = processRequest(request, response, secureVideoPath.toString(), videoSize);

		return status;
	}

	public String downloadAccessCount() throws UnsupportedEncodingException {
		getLogger().debug("-------------------------downloadAccessCount Action ----------------------------");
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		request.setCharacterEncoding("UTF-8");
		String videoId = request.getParameter("videoId");
		int videoDownloadCountResult = 0;
		String status = "Fail";
		Long instituteId = 0l;
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		try {
			if (sto != null) {

				if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
					userId = sto.getUser().getUserId();
					instituteId = videoService.getInstituteId(userId);
					if (instituteId > 0) {
						userId = instituteId.longValue();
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
				getLogger().debug(" Get Under sto User Id: ===> " + userId + ": UserType ===>" + userType);
				String tableName = tableName();
				int result = 0;
				if(sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
					getLogger().debug("Going to Referrel ");
						status = "Success";	
						setAjaxResponse(status);
				}else {
				DownloadRules downloadrules = videoService.getDownloadrulesDetails(getPublisherCode(), userId, Constants.INFO_TYPE_VIDEO, userType);
				if (downloadrules != null) {
					int checkInsertCount = videoService.getDownloadCount(Long.toString(userId), userId, userType, Constants.INFO_TYPE_VIDEO, tableName, downloadrules.getDownloadInterval());
					if (downloadrules.getDownloadLimit() > checkInsertCount) {
						getLogger().debug("Going for Insert User Id: ===> " + userId + ": UserType ===>" + userType + ": Table Name -->" + tableName);
						downloadTracking(Long.toString(userId), Constants.INFO_TYPE_VIDEO, userId, userType);
						status = "Success";
					} else if (downloadrules.getDownloadLimit() <= checkInsertCount) {
						if (downloadrules.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEO) && downloadrules.getDownloadInterval().equals("DAILY")) {
							status = "DailyFail";
						} else if (downloadrules.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEO) && downloadrules.getDownloadInterval().equals("WEEKLY")) {
							status = "WeeklyFail";
						} else if (downloadrules.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEO) && downloadrules.getDownloadInterval().equals("MONTHLY")) {
							status = "MonthlyFail";
						} else {
							status = "YearlyFail";
						}
					} else {
						downloadTracking(Long.toString(userId), Constants.INFO_TYPE_VIDEO, userId, userType);
						status = "Success";
					}
					getLogger().debug("User Id: ===> " + userId + ": UserType ===>" + userType);

					setAjaxResponse(status);
				} else {//SCHOLARSTOR-1195
					//downloadTracking(Long.toString(userId), Constants.INFO_TYPE_VIDEO, userId, userType);
					setAjaxResponse("dLimitNoExist");
				}
			 }
			}
		} catch (Exception e) {
			getLogger().debug("Error Message under Download Counrt " + e.getMessage());
			setAjaxResponse(status);
		}
		return SUCCESS;
	}

	public String downloadVideo() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String isbn = request.getParameter("isbn");
		Long videoId = Long.valueOf(request.getParameter("videoId"));

		String downloadYN = StringUtils.isNotBlank(request.getParameter("download")) ? request.getParameter("download") : "N";
		//int videoDownloadCountResult = 0;
		if ("Y".equals(downloadYN)) {
			setDownloadFile("attachment");
			//videoDownloadCountResult = downloadTracking(videoId, Constants.INFO_TYPE_VIDEO);
		} else {
			setDownloadFile("inline");
		}

		Video video = videoService.getVideoDetails(isbn, videoId);

		String videoFileName = video.getFileName();
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/books/").append(video.getIsbn()).append(FILE_SEP).append("video").append(FILE_SEP).append(video.getFileName());
		setFileName(isbn + "_" + videoFileName);
		setContentType("video/mp4");
		long videoSize = video.getFileSize();

		String status = processRequest(request, response, secureVideoPath.toString(), videoSize);
		setAjaxResponse("success");
		return status;
	}
	
	/* Scholarstor-1264 */		

	public String journalDownloadVideo() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String jCode = request.getParameter("jCode");
		Long videoId = Long.valueOf(request.getParameter("videoId"));

		String downloadYN = StringUtils.isNotBlank(request.getParameter("download")) ? request.getParameter("download") : "N";
		//int videoDownloadCountResult = 0;
		if ("Y".equals(downloadYN)) {
			setDownloadFile("attachment");
			//videoDownloadCountResult = downloadTracking(videoId, Constants.INFO_TYPE_VIDEO);
		} else {
			setDownloadFile("inline");
		}
		
		Video videoDetail = journalService.getLockedVideoDetails(jCode,videoId);
		request.setAttribute("video", videoDetail);
		
		String videoFileName = videoDetail.getFileName();
		
		StringBuilder secureVideoPath = new StringBuilder(FILE_SEP);
		
			//secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(videoDetail.getIsbn()).append(FILE_SEP).append("video").append(FILE_SEP).append(videoDetail.getFileName());
		secureVideoPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append("/journals/").append(videoDetail.getIsbn()).append(FILE_SEP).append(videoDetail.getVolumeNumber()).append(FILE_SEP).append(videoDetail.getIssueNumber()).append(FILE_SEP).append("Video").append(FILE_SEP).append(videoDetail.getFileName());
		setFileName(jCode + "_" + videoFileName);
		setContentType("video/mp4");
		long videoSize = videoDetail.getFileSize();

		String status = processRequest(request, response, secureVideoPath.toString(), videoSize);
		setAjaxResponse("success");
		return status;
	}
	/*End*/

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
				setInputStream(videoStream);
			} else if (ranges.get(0) == full) {
				getLogger().debug("...INSIDE processRequest ranges empty...");
				response.setHeader("Accept-Ranges", "bytes");
				response.setHeader("Content-Range", "bytes " + full.getStart() + "-" + full.getEnd() + "/" + full.getTotal());
				response.setHeader("Content-Length", String.valueOf(videoSize));
				InputStream videoStream = VideoResourceUtil.getVideoFileContent(templatePath, secureVideoPath, full, getUseAWSS3(), getS3Detail());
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

	@Action(value = "videoAtlas", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videosAtlas.ftl") })
	public String videoAtlas() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		  HttpServletResponse response = getResponse();
		   if(GoogleIndexingNonDoiAndJCodeValidation.videosUrlCheck(request, response, getLogger())==null) {
		   return null;
		   }
		 
		   // Get CustomerType
		   String url = request.getServerName();
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				request.setAttribute("customerType", sto.getUser().getCustomerType());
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
				}else if(sto.getUser()==null && url.contains("digitallibrary")) {
					try {
					response.sendRedirect("/sunPharmaHome");
					}catch (Exception e) {
						getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
					}
				}

		//	List<GenericArtifact> recentArtifactList = new ArrayList<>();
		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
		
//	 	SCHOLARSTOR-1350 
		String sortType = request.getParameter("sortType"); 
		request.setAttribute("sortType", sortType);
		String sortTypeAsc = request.getParameter("sortTypeAsc"); 
		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfVideos();
		request.setAttribute("itemPerPage", itemPerPage);

		/*List<Book> mostViewedVideoAtlas = bookService.getMostViewedVideoAtlasByPubCode(getPublisherCode(), Integer.parseInt(Constants.SEARCH_END_COUNT_FIVE), getUseAWSS3(), getCloudfrontURL());
		if (CollectionUtils.isNotEmpty(mostViewedVideoAtlas)) {
			mostViewedVideoAtlas.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
		}
		
		request.setAttribute("mostViewedBooks", recentArtifactList);
		*/
		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
//		SCHOLARSTOR-1350 
		List<Book> videoAtlasList = videoService.getVideoAtlasList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, sortType, sto, sortTypeAsc);
		if (CollectionUtils.isNotEmpty(videoAtlasList)) {
			request.setAttribute("videoAtlasList", videoAtlasList);

			int total = videoService.getVideoAtlasCount(getPublisherCode(), sto);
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

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "videoAtlasDetails", interceptorRefs = { @InterceptorRef("bookAccessCheck"), @InterceptorRef("videoAtlasAccessAnalyticsInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoAtlasDetails.ftl") })
	public String videoAtlasDetails() {
		getLogger().debug("Inside VideoAction.videoAtlasDetails()");

		HttpServletRequest request = getRequest();
		String url = request.getServerName();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		  HttpServletResponse response = getResponse();
		   if(GoogleIndexingNonDoiAndJCodeValidation.videosUrlCheck(request, response, getLogger())==null) {
		   return null;
		   }
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		   // Get CustomerType
		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				request.setAttribute("customerType", sto.getUser().getCustomerType());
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
				}else if(sto.getUser()==null && url.contains("digitallibrary")) {
					try {
					response.sendRedirect("/sunPharmaHome");
					}catch (Exception e) {
						getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
					}
				}

		List<Long> favouriteList = null;
		if (sto.getUser() != null) {
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_VIDEOATLAS);
			request.setAttribute("user", sto.getUser());
		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}
		else if(sto.getUser()==null && url.contains("ciplamed")) {
			request.setAttribute("cipla",true);
		}
		String isbn = request.getParameter("isbn");
		request.setAttribute("isbn", request.getParameter("isbn"));

		Book bookDetail = bookService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		Long bookId = bookDetail.getBookId();
		String bookContentType = bookDetail.getContentType();
		if (bookContentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {

			/*
			Map<String, String> bookSettingMap = bookService.getBookSettings(bookId);
			request.setAttribute("bookSettingMap", bookSettingMap);
			
			List<Society> bookSociety = bookService.getBookSociety(bookId);
			request.setAttribute("bookSociety", bookSociety);
			
			List<Contributor> bookContributors = bookService.getBookContributors(bookId);
			request.setAttribute("bookContributors", bookContributors);
			*/

			List<BookVolumes> bookVolumeMap = bookService.getBookVolume(bookId);

			List<Section> sectionList = null;
			if (CollectionUtils.isNotEmpty(bookVolumeMap) && bookContentType.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sectionList = bookService.getBookSectionsByVolume(bookId, bookContentType, bookVolumeMap.get(0).getVolumeId());
				request.setAttribute("volumeList", bookVolumeMap);
			} else {
				sectionList = bookService.getBookSections(bookId, bookContentType);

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
				List<Video> videoList = videoService.getVideosByBookAndVolumeId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, bookVolumeMap.get(0).getVolumeId(), request);
				request.setAttribute("videoList", videoList);
			} else {
				List<Video> videoList = videoService.getVideosByBookId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, request);
				request.setAttribute("videoList", videoList);
			}

			//Showing related books instead of related Video Atlas
			List<Book> relatedVideoAtlas = bookService.getRelatedBooksBySpecialty(bookId, 10, getUseAWSS3(), getCloudfrontURL(), sto);
			//List<Book> relatedVideoAtlas = videoService.getRelatedVideoAtlasList(bookId, 10, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			if (!CollectionUtils.isEmpty(relatedVideoAtlas)) {
				for (Book videoAtlasRating : relatedVideoAtlas) {
					Integer vdoAtlReview = bookService.getRelatedBooksRating(videoAtlasRating.getBookId(), Constants.INFO_TYPE_VIDEOATLAS);
					if (vdoAtlReview != null) {
						videoAtlasRating.setRating(vdoAtlReview.toString());
					}
				}
			}
			request.setAttribute("relatedVideoAtlas", relatedVideoAtlas);
			if (sto != null && sto.getUser() != null || !sto.getInstitutes().isEmpty()) {
				/*Video Atlas pagination in rating review */
				request.setAttribute("startCount", defaultNoOfItems);

				int itemPerPage = getDefaultNoOfItems();
				request.setAttribute("itemPerPage", itemPerPage);

				int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

				int startCount = Constants.LOOP_INT_0;
				if (pageNumber > Constants.LOOP_INT_1) {
					startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
				}
				List<RatingReview> submitReview = ratingReviewService.getReviewStatusDetails(bookId, Constants.INFO_TYPE_BOOK, startCount, itemPerPage);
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
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	/*Browsing the RatingReview  */

	@Action(value = "fetchVideoRatingDetails", results = { @Result(name = SUCCESS, location = "ftl/book/fetchReviewRatingDetails.ftl") })
	public String saveVideoRatingDetails() {
		HttpServletRequest request = getRequest();

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		String bkId = request.getParameter("bookId");
		Long bookId = Long.parseLong(bkId);
		List<RatingReview> submitReview = ratingReviewService.getReviewStatusDetails(bookId, Constants.INFO_TYPE_BOOK, startCount, itemPerPage);
		if (CollectionUtils.isNotEmpty(submitReview)) {
			request.setAttribute("submitReviewDetails", submitReview);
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

		/* Ending pagination */
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	/*	List<GenericArtifact> recentArtifacts = contentBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), 9, getUseAWSS3(), getCloudfrontURL());
	request.setAttribute("recentArtifacts", recentArtifacts);*/
	@Action(value = "videoAtlasBrowse", results = { @Result(name = SUCCESS, location = "ftl/videos/videoAtlasBrowse.ftl") })
	public String videoAtlasBrowse() {

		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";
//	 	SCHOLARSTOR-1350 
		String sortType = request.getParameter("sortType"); 
		request.setAttribute("sortType", sortType);
		String sortTypeAsc = request.getParameter("sortTypeAsc"); 

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfVideos();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
//	 	SCHOLARSTOR-1350 
		List<Book> videoAtlasList = videoService.getVideoAtlasList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, sortType, sto, sortTypeAsc);
		if (CollectionUtils.isNotEmpty(videoAtlasList)) {
			request.setAttribute("videoAtlasList", videoAtlasList);

			int total = videoService.getVideoAtlasCount(getPublisherCode(), sto);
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

			savePropertiesInSession(request);

		} else {
			request.setAttribute("pageNumber", 0);
			request.setAttribute("startCount", 0);
			request.setAttribute("endCount", 0);
			request.setAttribute("total", 0);
		}

		return SUCCESS;
	}

	@Action(value = "addVideoToFavourites", interceptorRefs = { @InterceptorRef("videosAccessAnalyticsInterceptor") }, results = { @Result(name = SUCCESS, type = "redirect", location = "authenticate") })
	public String addToFavourites() {
		HttpServletRequest request = getRequest();
		targetUrl = request.getHeader("referer");
		if (targetUrl == null) {
			targetUrl = getHomePageUrl();
		}
		setRedirectionUrl(targetUrl);
		return SUCCESS;
	}

	public String addVideoToFavourite() {
		HttpServletRequest request = getRequest();

		try {
			FavouriteDTO favouriteDTO = new FavouriteDTO();
			favouriteDTO.setUserId(Long.valueOf(request.getParameter("userId")));
			PublisherDTO publisher = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			favouriteDTO.setPublisherId(Long.valueOf(publisher.getPublisherId()));
			favouriteDTO.setFavouriteTypeId(Long.valueOf(request.getParameter("favTypeId")));
			favouriteDTO.setFavouriteType(request.getParameter("favType"));
			int countVideo = favouriteService.favouriteAvailableCount(favouriteDTO);
			if (countVideo == 0) {
				favouriteService.addToFavourite(favouriteDTO);
			}

			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class VideoAction : addVideoToFavourite " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}

	public String addVideoAtlasToFavourite() {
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
			favouriteDTO.setFavouriteType(Constants.INFO_TYPE_VIDEOATLAS);
			favouriteDTO.setFavouriteTypeId(favTypeId);

			favouriteService.addToFavourite(favouriteDTO);
			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class VideoAction : addVideoAtlasToFavourite " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;

		//		try {
		//			FavouriteDTO favouriteDTO = new FavouriteDTO();
		//			favouriteDTO.setUserId(Long.valueOf(request.getParameter("userId")));
		//			favouriteDTO.setPublisherId(Long.valueOf(request.getParameter("pubId")));
		//			favouriteDTO.setFavouriteTypeId(Long.valueOf(request.getParameter("favTypeId")));
		//			favouriteDTO.setFavouriteType(request.getParameter("favType"));
		//			contentBrowseService.addToFavourite(favouriteDTO);
		//			setAjaxResponse("successfull");
		//		} catch (Exception e) {
		//			getLogger().error("Class VideoAction : addVideoAtlasToFavourite " + e.getMessage());
		//			setAjaxResponse("unsuccessfull");
		//		}
		//
		//		return SUCCESS;
	}

	@Action(value = "fetchVideosByBookAndVolumeId", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/videos/fetchVideos.ftl") })
	public String fetchVideosByBookAndVolumeId() {
		getLogger().debug("Inside VideoAction.fetchVideosByBookAndVolumeId()");

		HttpServletRequest request = getRequest();
		String bkId = request.getParameter("bookId");
		String vlmId = request.getParameter("volumeId");
		Long bookId = Long.parseLong(bkId);
		Long volumeId = Long.parseLong(vlmId);
		List<Video> videoList = videoService.getVideosByBookAndVolumeId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, volumeId, request);
		request.setAttribute("videoList", videoList);
		request.setAttribute("isbn", request.getParameter("isbn"));

		return SUCCESS;
	}

	@Action(value = "fetchVideoSection", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/fetchVideos.ftl") })
	public String fetchVideoSection() {
		getLogger().info("Inside VideoAction.fetchVideoSection() to fetch section of perticular volume");
		HttpServletRequest request = getRequest();

		Long bookId = Long.parseLong(request.getParameter("bookId"));
		Long bookVolumeId = Long.parseLong(request.getParameter("volumeId"));

		List<Section> sectionList = bookService.getBookSectionsByVolume(bookId, Constants.INFO_TYPE_VIDEOATLAS, bookVolumeId);
		request.setAttribute("sectionList", sectionList);

		return SUCCESS;
	}

	@Action(value = "fetchVideosBySectionId", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/fetchVideos.ftl") })
	public String fetchVideosByBookAndSectionId() {
		getLogger().debug("Inside VideoAction.fetchVideosBySectionId()");

		HttpServletRequest request = getRequest();
		String bkId = request.getParameter("bookId");
		String secId = request.getParameter("sectionId");
		Long bookId = Long.parseLong(bkId);
		Long sectionId = Long.parseLong(secId);
		List<Video> videoList = videoService.getVideosByBookAndSectionId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, sectionId, request);
		request.setAttribute("videoList", videoList);
		request.setAttribute("isbn", request.getParameter("isbn"));

		return SUCCESS;
	}

	//all Video on the basis of content type
	@Action(value = "fetchAllVideosList", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoListBrowse.ftl") })
	public String browseAllVideosList() {
		getLogger().debug("Inside VideoAction.browseAllVideosList()");
		try {
			HttpServletRequest request = getRequest();
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			String url=request.getServerName();
			if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			}
			String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
			request.setAttribute("category", category);
			String contentTypeParam = request.getParameter("contentType");
			String bookContentType = StringUtils.isNotBlank(contentTypeParam) ? ("Book".equals(contentTypeParam) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(contentTypeParam) ? "Video Atlas" : ("Journal".equals(contentTypeParam) ? "Journal" : "all")) : "all";
			request.setAttribute("contentType", bookContentType);
			int startCount = Constants.LOOP_INT_0;
			List<Video> allVideos = videoService.getVideoList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, Integer.parseInt(recentCount), category, bookContentType, null, sto);

			request.setAttribute("allVideos", allVideos);
			request.setAttribute("isbn", request.getParameter("isbn"));

			List<Long> favouriteVideos = null;
			User user = sto.getUser();
			if (user != null) {
				favouriteVideos = favouriteService.fetchFavouriteListByUserId(user.getUserId(), Constants.INFO_TYPE_VIDEO);
				request.setAttribute("user", user);
			}
			
			else if(sto.getUser()==null && url.contains("ciplamed")) {
				request.setAttribute("cipla",true);
			}
			if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(allVideos)) {
				for (Video video : allVideos) {
					if (favouriteVideos.contains(video.getVideoId())) {
						video.setIsFavourite("Y");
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

	//Latest Video on the basis of content type
	@Action(value = "fetchLatestVideosList", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoLatestListBrowse.ftl") })
	public String fetchLatestVideosList() {
		getLogger().debug("Inside VideoAction.fetchLatestVideos()");

		HttpServletRequest request = getRequest();
		String url = request.getServerName();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
		request.setAttribute("category", category);
		/*	String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
			request.setAttribute("childCategory", childCategory);*/
		String contentTypeParam = request.getParameter("contentType");
		String bookContentType = StringUtils.isNotBlank(contentTypeParam) ? ("Book".equals(contentTypeParam) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(contentTypeParam) ? "Video Atlas" : ("Journal".equals(contentTypeParam) ? "Journal" : "all")) : "all";
		request.setAttribute("contentType", bookContentType);
		request.setAttribute("isbn", request.getParameter("isbn"));

		List<Video> recentVideos = videoService.getRecentVideosByCategory(getPublisherCode(), Integer.parseInt(recentCount), getUseAWSS3(), getCloudfrontURL(), bookContentType, category, sto);
		request.setAttribute("recentVideos", recentVideos);
		List<Long> favouriteVideos = null;

		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			if (user != null) {
				favouriteVideos = favouriteService.fetchFavouriteListByUserId(user.getUserId(), Constants.INFO_TYPE_VIDEO);
				request.setAttribute("user", user);
			}
		}
		else if(sto.getUser()==null && url.contains("ciplamed")) {
			request.setAttribute("cipla",true);
		}
		

		if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(recentVideos)) {
			for (Video video : recentVideos) {
				if (favouriteVideos.contains(video.getVideoId())) {
					video.setIsFavourite("Y");
				}
			}
		}

		return SUCCESS;
	}

	@Action(value = "fetchLatestSpecialityList", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoLatestListBrowse.ftl") })
	public String fetchLatestSpecialityList() {
		getLogger().debug("Inside VideoAction.fetchLatestSpecialityList()");
		fetchSpecialityList();
		return SUCCESS;
	}

	@Action(value = "fetchAllSpecialityList", results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/videoLatestListBrowse.ftl") })
	public String fetchAllSpecialityList() {
		getLogger().debug("Inside VideoAction.fetchAllSpecialityList()");
		fetchSpecialityList();
		return SUCCESS;
	}

	@Action(value = "fetchLatestVideoByBookId", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/videos/fetchVideos.ftl") })
	public String fetchLatestVideoByBookId() {
		HttpServletRequest request = getRequest();
		String bkId = request.getParameter("bookId");
		Long bookId = Long.parseLong(bkId);
		request.setAttribute("isbn", request.getParameter("isbn"));

		List<Video> videoList = videoService.getVideosByBookId(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), bookId, request);
		request.setAttribute("videoList", videoList);
		return SUCCESS;
	}

	public String videoReport() {
		getLogger().info("Inside VideoAction.videoReport()");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		try {
			String vidReport = request.getParameter("videoReport");
			String videoId = request.getParameter("videoId");
			String videoTitle = request.getParameter("videoTitle");
			String videoName = request.getParameter("videoName");
			String videoIsbn = request.getParameter("videoIsbn");
			String journalCode = request.getParameter("jCode");
			
			Long vdId = Long.parseLong(videoId);
			videoService.videoReport(vdId, vidReport);
			String videoReportTemplate = "videoReportTemplate.ftl";
			Map<String, Object> model = new HashMap<>();
			model.put("videoName", videoName);
			model.put("videoTitle", videoTitle);
			model.put("videoReport", vidReport);
			if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))
			{
				model.put("domainLink", getSunPharmaHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()))
			{
				model.put("domainLink", getEntPharmaHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()))
			{
				model.put("domainLink", getOrgansPharmaHomePageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()))
			{
				model.put("domainLink",  getOrthocrineReferPageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()))
			{
				model.put("domainLink",  getImedicineReferPageUrl());
				model.put("customerType", sto.getUser().getCustomerType());
			}else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))
			{
				model.put("domainLink",  getObgynPharmaHomePageurl());
				model.put("customerType", sto.getUser().getCustomerType());
			}
			else if(sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))
			{
				model.put("domainLink",  getObgynPharmaHomePageurl());
				model.put("customerType", sto.getUser().getCustomerType());
			}
			else {
				model.put("domainLink", getHomePageUrl());
			}
			model.put("videoIsbn", videoIsbn);
			model.put("journalCode", journalCode);
			model.put("videoId", videoId);
			Properties properties = getMailProperties();
			getMailEngine().sendEmail(properties, getAppFromEmail(), videoReport, "Video-Report", videoReportTemplate, model);
			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class VideoAction : videoReport " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}
		return SUCCESS;
	}

	private int downloadTracking(String id, String type, Long userId, String userType) {
		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? "0" : "") + month;
		int year = currentDate.getYear();
		int result = 0;
		String tableName = "download_tracking" + "_" + currentMonth + "_" + year;
		HttpServletRequest request = ServletActionContext.getRequest();

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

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
			/*downloadAccessAnalytics.setDownloadId(id);*/
			downloadAccessAnalytics.setDownloadId(videoId);
			downloadAccessAnalytics.setDownloadType(Constants.INFO_TYPE_VIDEO);
			downloadAccessAnalytics.setCreatedDate(LocalDateTime.now());
			downloadAccessAnalytics.setRefererUrl(referrerUrl);
			result = pageAccessAnalyticsService.insertDownloadAccessAnalytics(downloadAccessAnalytics, tableName);
		}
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

	public String fetchSpecialityList() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		String contentTypeParam = request.getParameter("contentType");
		if (request.getParameter("specialityCategory") != null && !(request.getParameter("specialityCategory").equalsIgnoreCase("undefined"))) {
			request.setAttribute("selectedSpeciality", request.getParameter("specialityCategory"));
		} else {
			request.setAttribute("selectedSpeciality", null);
		}
		String bookContentType = StringUtils.isNotBlank(contentTypeParam) ? ("Book".equals(contentTypeParam) ? Constants.INFO_TYPE_BOOK : "Atlas".equals(contentTypeParam) ? "Video Atlas" : ("Journal".equals(contentTypeParam) ? "Journal" : "all")) : "all";
		List<String> specialities = videoService.getAllVideoSubjects(bookContentType, sto);
		request.setAttribute("specialities", specialities);
		request.setAttribute("contentType", bookContentType);
		request.setAttribute("isbn", request.getParameter("isbn"));

		return SUCCESS;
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

}
