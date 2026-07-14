package com.mps.common.webapp.action;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import com.mps.common.model.PublisherDTO;
import com.mps.common.model.RatingReview;
import com.mps.common.service.RatingReviewService;

public class RatingReviewAction extends BaseAction {

	private static final long serialVersionUID = 2033556249853750003L;

	@Autowired
	private RatingReviewService ratingReviewService;

	private String ajaxResponse;

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public String saveSubmitUserReview() {

		HttpServletRequest request = getRequest();
		String referrerUrl = request.getHeader(HttpHeaders.REFERER);
		try {
			RatingReview ratingReview = new RatingReview();
			ratingReview.setReviewerName(request.getParameter("reviewerName"));
			ratingReview.setReviewerEmail(request.getParameter("reviewerEmail"));
			ratingReview.setReviewerFeedback(request.getParameter("reviewerFeedback"));
			ratingReview.setReviewerStar(request.getParameter("reviewerStar"));
			ratingReview.setReviewPage(request.getParameter("review_page"));
			ratingReview.setReviewStatus(request.getParameter("reviewStatus"));
			ratingReview.setUrl(referrerUrl);

			
			if (request.getParameter("chapterId") != null) {
				ratingReview.setGenericId(Long.parseLong(request.getParameter("chapterId")));
			} else if (request.getParameter("bookId") != null) {
				ratingReview.setGenericId(Long.parseLong(request.getParameter("bookId")));
			}

			PublisherDTO publisher = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			if (publisher != null) {
				Long publisherId = Long.parseLong(publisher.getPublisherId());
				ratingReview.setPublisherId(publisherId);
			}

			ratingReviewService.saveSubmitUserReview(ratingReview);

			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class BookAction : saveSubmitUserReview " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}
		return SUCCESS;
	}

}
