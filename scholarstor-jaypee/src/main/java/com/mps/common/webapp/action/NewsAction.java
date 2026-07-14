package com.mps.common.webapp.action;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.NewsFeature;
import com.mps.common.model.NewsFeatureDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.StarRating;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

public class NewsAction extends BaseAction {

	private static final long serialVersionUID = -4727673085639873817L;

	@Resource
	JournalService journalService;

	@Value("${facebook.posts.url}")
	private String facebookPostsUrl;

	@Value("${facebook.api.key}")
	private String facebookAppId;

	private String loggedIn;
	private String avgRate;
	private String review;

	@Action(value = "newsAction", results = { @Result(name = "success", type = "freemarker", location = "ftl/newsFeatures.ftl") })
	public String getNewsAction() {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();

		String userLogin = "N";
		SessionTrackingObject sto = (SessionTrackingObject) session.getAttribute("STO");
		if (sto.getUser() != null) {
			userLogin = "Y";
		}
		request.setAttribute("user_login", userLogin);
		request.setAttribute("staticUrl", getHomePageUrl() + "/authenticate");

		// Static Path For Images n rating 
		StringBuilder staticPath = new StringBuilder();
		staticPath = staticPath.append("/").append(getPublisherCode());
		int[] rateReview;
		String ratingtype = Constants.RATING_TYPE_NEWS;
		String baseStaticPath = ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.NEWS.getFolderName(), getUseAWSS3(), getCloudfrontURL());

		String jCode = request.getParameter("jCode");
		String[] jCodeString = jCode.split("/");
		int jCodeLength = jCodeString.length;
		String publishedDate = "";
		String currentDate = "";
		String newsFeatureId = "";

		List<NewsFeature> listNewsFeature = null;
		List<NewsFeature> recentNewsList = new ArrayList<>();
		NewsFeatureDTO newsFeatureDTO = new NewsFeatureDTO();

		Map<String, String> newsArchive = journalService.getNewsArchive(jCodeString[0]);
		if (!newsArchive.isEmpty()) {
			request.setAttribute("newsArchive", newsArchive);
		}

		Calendar now = Calendar.getInstance();
		if (jCodeLength == 1) {
			// Only Company or Journal News
			jCode = jCodeString[0];

			if ((now.get(Calendar.MONTH) + 1) < 10) {
				currentDate = now.get(Calendar.YEAR) + "-0" + (now.get(Calendar.MONTH) + 1);
			} else {
				currentDate = now.get(Calendar.YEAR) + "-" + (now.get(Calendar.MONTH) + 1);
			}
			newsFeatureDTO.setjCode(jCode);
			newsFeatureDTO.setPublishedDate(currentDate);
			listNewsFeature = iBrowseService.getNewsAction(newsFeatureDTO, 0);
			if (CollectionUtils.isEmpty(listNewsFeature)) {
				if (!newsArchive.isEmpty()) {
					List<String> keys = newsArchive.keySet().stream().sorted(Collections.reverseOrder()).collect(Collectors.toList());
					String monthDate = keys.get(0);

					publishedDate = monthDate.substring(2, monthDate.length()) + "-" + monthDate.substring(0, 2);
					newsFeatureDTO.setPublishedDate(publishedDate);

					listNewsFeature = iBrowseService.getNewsAction(newsFeatureDTO, 0);
				}
			}
		} else if (jCodeLength == 2) {
			// Journal News Archive
			jCode = jCodeString[0];
			if (jCode.equals(Constants.NEWS_FEATURE_COMPANY)) {
				jCode = "";
			}
			publishedDate = jCodeString[1];
			int dateLength = publishedDate.length();
			if (dateLength == 6) {
				publishedDate = publishedDate.substring(2, publishedDate.length()) + "-" + publishedDate.substring(0, 2);
			} else {
				publishedDate = publishedDate.substring(4, publishedDate.length()) + "-" + publishedDate.substring(0, 2) + "-" + publishedDate.substring(2, 4);
			}
			newsFeatureDTO.setjCode(jCode);
			newsFeatureDTO.setPublishedDate(publishedDate);

			listNewsFeature = iBrowseService.getNewsAction(newsFeatureDTO, 0);
		} else {
			// Individual News
			jCode = jCodeString[0];
			if (jCode.equals(Constants.NEWS_FEATURE_COMPANY)) {
				jCode = "";
			}
			newsFeatureId = jCodeString[2];
			newsFeatureDTO.setNewsFeatureId(newsFeatureId);
			newsFeatureDTO.setjCode(jCode);
			listNewsFeature = iBrowseService.getNewsAction(newsFeatureDTO, 0);
		}

		if (!CollectionUtils.isEmpty(listNewsFeature)) {
			for (NewsFeature newsFeature : listNewsFeature) {
				newsFeature.setShowDate(LocalDateUtil.formatDate(newsFeature.getPublishedDate(), dateFormat));
				if (!StringUtils.isEmpty(newsFeature.getImage())) {
					newsFeature.setImageURL(baseStaticPath + newsFeature.getImage());
				}
				rateReview = iBrowseService.getRateAndReviews(Long.valueOf(newsFeature.getNewsFeatureId()), ratingtype);
				newsFeature.setNewsRating(rateReview[0]);
				newsFeature.setNewsReview(rateReview[1]);
				newsFeature.setNewsUrlDate(LocalDateUtil.newsUrlFormatForUrl(String.valueOf(newsFeature.getPublishedDate())));
				recentNewsList.add(newsFeature);
			}
		}
		request.setAttribute("newsfeatures", recentNewsList);
		request.setAttribute("facebookAppId", facebookAppId);

		if (!StringUtils.isBlank(jCode)) {
			Journal journalDetails = journalService.getJournalDetailByCode(jCode);
			Map<String, String> journalSettingMap = journalService.getJournalSettings(journalDetails.getJournalId());
			request.setAttribute("journalSettingMap", journalSettingMap);
			request.setAttribute("newsJournalName", journalDetails);
		}

		Map<String, String> journalMap = journalService.getJournalCodeNameMap();

		if (!journalMap.isEmpty()) {
			request.setAttribute("journalMap", journalMap);
		}

		request.setAttribute("jCode", jCode);

		/*Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);
		savePropertiesInSession(request);
		publisherSocialLinks(getPublisherCode());*/

		return SUCCESS;

	}

	@Action(value = "journalNews", results = { @Result(name = "success", type = "freemarker", location = "ftl/newsFeatures.ftl") })
	public String getJournalNews() {

		HttpServletRequest request = getRequest();

		String user_login = "N";
		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		if (sto.getUser() != null) {
			user_login = "Y";
		}
		request.setAttribute("user_login", user_login);
		String jCode = request.getParameter("jCode").trim();
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		Long jid = journalDetails.getJournalId();

		Map<String, String> journalSettingMap = journalService.getJournalSettings(jid);
		request.setAttribute("journalSettingMap", journalSettingMap);

		int[] rateReview;
		String ratingtype = Constants.RATING_TYPE_NEWS;
		List<NewsFeature> recentNewsList = new ArrayList<>();
		List<NewsFeature> listNewsFeature = journalService.getJournalNews(jid, 0);
		String baseStaticPath = ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.NEWS.getFolderName(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("staticUrl", getHomePageUrl() + "authenticate");
		if (!CollectionUtils.isEmpty(listNewsFeature)) {
			for (NewsFeature newsFeature : listNewsFeature) {
				newsFeature.setShowDate(LocalDateUtil.formatDate(newsFeature.getPublishedDate(), dateFormat));
				if (!StringUtils.isEmpty(newsFeature.getImage())) {
					newsFeature.setImageURL(baseStaticPath + newsFeature.getImage());
				}
				rateReview = iBrowseService.getRateAndReviews(Long.valueOf(newsFeature.getNewsFeatureId()), ratingtype);
				newsFeature.setNewsRating(rateReview[0]);
				newsFeature.setNewsReview(rateReview[1]);
				recentNewsList.add(newsFeature);
			}
		}
		request.setAttribute("newsfeatures", recentNewsList);
		return SUCCESS;
	}

	// method for getting single news info	
	@Action(value = "singleNews", results = { @Result(name = "success", type = "freemarker", location = "ftl/individualNews.ftl") })
	public String getCurrentNews() {

		HttpServletRequest request = getRequest();
		Long newsId = Long.getLong(request.getParameter("nid"));
		String baseStaticPath = ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.NEWS.getFolderName(), getUseAWSS3(), getCloudfrontURL());
		NewsFeature currentNews = iBrowseService.getCurrentNews(newsId);
		if (currentNews != null) {
			currentNews.setShowDate(LocalDateUtil.formatDate(currentNews.getPublishedDate(), dateFormat));
			if (currentNews.getImage() != null && !currentNews.getImage().isEmpty()) {
				currentNews.setImageURL(baseStaticPath + currentNews.getImage());
			}
		}
		request.setAttribute("staticUrl", getHomePageUrl() + "authenticate");
		request.setAttribute("newsfeature", currentNews);

		//		publisherSocialLinks(getPublisherCode());

		return SUCCESS;

	}

	//method for saving/updating star Rating for news
	//@Action(value = "saveNewsRating", results = { @Result(name = "success", type="json")})
	public String saveRating() {

		HttpServletRequest request = getRequest();
		int[] rateReview;
		String ratingtype = Constants.RATING_TYPE_NEWS;
		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		if (sto.getUser() != null) {
			String nid = request.getParameter("nid");
			String pid = request.getParameter("pid");
			String rating = request.getParameter("rating");
			setLoggedIn("Y");
			try {
				StarRating starRating = new StarRating();
				starRating.setUserId(new Long(ScholarStorUtilities.getUserId(request)).intValue());
				starRating.setPublisherId(new Integer(pid));
				starRating.setGenericId(new Long(nid));
				starRating.setRatingValue(rating);
				starRating.setRatingType(Constants.RATING_TYPE_NEWS);
				starRating.setCreatedBy(0);
				starRating.setUpdatedBy(0);
				iBrowseService.saveUpdateRating(starRating);
				rateReview = iBrowseService.getRateAndReviews(Long.valueOf(nid), ratingtype);
				setAvgRate(String.valueOf(rateReview[0]));
				setReview(String.valueOf(rateReview[1]));
			} catch (Exception e) {
				getLogger().error("NewsAction.saveUpdateRating: " + e);
			}
			return SUCCESS;
		}
		setLoggedIn("N");
		return SUCCESS;

	}

	public String getLoggedIn() {
		return loggedIn;
	}

	public void setLoggedIn(String loggedIn) {
		this.loggedIn = loggedIn;
	}

	public String getAvgRate() {
		return avgRate;
	}

	public void setAvgRate(String avgRate) {
		this.avgRate = avgRate;
	}

	public String getReview() {
		return review;
	}

	public void setReview(String review) {
		this.review = review;
	}

}