package com.mps.cases.webapp.action;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.cases.model.BookCase;
import com.mps.cases.service.CaseService;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.User;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorUtilities;

public class CaseAction extends BaseAction {
	private static final long serialVersionUID = 2127503960458740802L;

	@Autowired
	private CaseService caseService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Autowired
	FavouriteService favouriteService;

	@Autowired
	private CiplaBrowseService ciplaBrowseService;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	private String redirectionUrl;

	@Value("${cipla.my.page.url}")
	private String ciplaUrlHomePage;

	private String ajaxResponse;

	@Action(value = "caseSpecialities", results = { @Result(name = SUCCESS, location = "ftl/case/caseSpecialities.ftl") })
	public String caseSpecialities() {
		getLogger().debug("Inside CaseAction.caseSpecialitiesAction()::");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		List<SubjectCategoryData> subjectCaseList = subjectCategoryService.getSubjectCategoriesForCase(sto);
		request.setAttribute("subjectCaseList", subjectCaseList);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		getLogger().debug("subjectCaseList Size :::" + subjectCaseList.size());
		return SUCCESS;
	}

	@Action(value = "caseList", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/case/cases.ftl") })
	public String caseList() {
		getLogger().debug("Inside CaseAction.bookCase()*****************************");
		HttpServletRequest request = getRequest();
		Long taxonomyId = Long.parseLong(request.getParameter("taxonomyId"));
		request.setAttribute("taxonomyId", taxonomyId);
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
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

		List<BookCase> casesList = caseService.getCasesList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, taxonomyId,sto);
		request.setAttribute("caseList", casesList);
		int total = caseService.getCasesCount(getPublisherCode(), taxonomyId,sto);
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
		if (total < 1) {
			startCount = 0;
		}
		request.setAttribute("startCount", startCount);

		int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
		request.setAttribute("endCount", endCount);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		getLogger().debug("Case List Action Successfull:***********");
		return SUCCESS;
	}

	@Action(value = "caseBrowse", results = { @Result(name = SUCCESS, location = "ftl/case/caseBrowse.ftl") })
	public String caseListBrowse() {
		HttpServletRequest request = getRequest();
		Long taxonomyId = Long.parseLong(request.getParameter("taxonomyId"));
		request.setAttribute("taxonomyId", taxonomyId);
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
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

		List<BookCase> caseList = caseService.getCasesList(getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, taxonomyId,sto);
		request.setAttribute("caseList", caseList);

		if (CollectionUtils.isNotEmpty(caseList)) {
			request.setAttribute("caseList", caseList);

			int total = caseService.getCasesCount(getPublisherCode(), taxonomyId,sto);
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

	@Action(value = "caseDetails", interceptorRefs = { @InterceptorRef("bookAccessCheck") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/case/caseDetails.ftl"), @Result(name = "cipla", type = "redirect", location = "${redirectionUrl}") })
	public String caseDetails() {
		getLogger().debug("Inside CaseAction.caseDetails()");
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"caseDetails","CaseAction.java","caseDetails()")==null) {
	   return null;
	   }

		Long bookCaseId = Long.parseLong(request.getParameter("id"));
		String isbn = request.getParameter("isbn");
		String bookId = request.getParameter("bookId");
		List<Long> favouriteList = null;
		int isbnAccessCount = 0;
		String category = null;
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String url = request.getServerName();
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
			favouriteList = favouriteService.fetchFavouriteListByUserId(sto.getUser().getUserId(), Constants.INFO_TYPE_CASE);
			request.setAttribute("user", sto.getUser());
		} else if (!sto.getInstitutes().isEmpty()) {
			request.setAttribute("institute", sto.getInstitutes());
		}

		BookCase caseDetail = caseService.getCaseDetails(bookCaseId, getPublisherCode(), getUseAWSS3(), getCloudfrontURL(), isbn);
		request.setAttribute("caseDetail", caseDetail);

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

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	public String addBookCaseToFavourite() {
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
			/*favouriteDTO.setFavouriteType(Constants.INFO_TYPE_CASE);*/
			favouriteDTO.setFavouriteTypeId(favTypeId);

			favouriteService.addToFavourite(favouriteDTO);
			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class BookAction : addBookToFavourite " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}
}
