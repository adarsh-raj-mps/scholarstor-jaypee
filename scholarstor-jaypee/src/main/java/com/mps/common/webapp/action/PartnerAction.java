package com.mps.common.webapp.action;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.model.Partner;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;

public class PartnerAction extends BaseAction {
	private static final long serialVersionUID = -8724229406222117170L;

	@Action(value = "partners", results = { @Result(name = "success", type = "freemarker", location = "ftl/partners.ftl") })
	public String showPartners() {

		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		  if(GoogleIndexingNonDoiAndJCodeValidation.partnersUrlCheck(request, response, getLogger())==null) {
		  return null;
		  }
	
		String countryCode = StringUtils.isNotEmpty(request.getParameter("countryCode")) ? request.getParameter("countryCode") : "all";
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if(sto!=null && sto.getUser()!=null) {
			request.setAttribute("user", sto.getUser());
		}
		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		int total = iBrowseService.getPartnerCount(countryCode);
		request.setAttribute("total", total);

		List<Partner> partners = iBrowseService.getPartners(countryCode, startCount, itemPerPage, getUseAWSS3(), getCloudfrontURL());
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

		request.setAttribute("partnersList", partners);
		request.setAttribute("countryCode", countryCode);
		request.setAttribute("regionList", iBrowseService.getPartnersRegion());

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "partnerBrowse", results = { @Result(name = SUCCESS, location = "ftl/partnerBrowse.ftl") })
	public String partnerBrowse() {
		HttpServletRequest request = getRequest();
		String countryCode = StringUtils.isNotEmpty(request.getParameter("countryCode")) ? request.getParameter("countryCode") : "all";

		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<Partner> partners = iBrowseService.getPartners(countryCode, startCount, itemPerPage, getUseAWSS3(), getCloudfrontURL());

		if (CollectionUtils.isNotEmpty(partners)) {
			request.setAttribute("partnersList", partners);

			int total = iBrowseService.getPartnerCount(countryCode);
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

}
