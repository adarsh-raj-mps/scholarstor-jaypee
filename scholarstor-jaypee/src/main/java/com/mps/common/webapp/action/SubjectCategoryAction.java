package com.mps.common.webapp.action;

import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.enums.SolrSearchType;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.service.webservice.ISearchService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.util.LocalDateUtil;

public class SubjectCategoryAction extends BaseAction {

	private static final long serialVersionUID = -217711286808439323L;

	@Autowired
	private ISearchService searchService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Value("${solr.url}")
	private String url;

	private String subjectCode;

	private SearchDTO searchDTO;

	private static Map<String, List<SubjectCategoryData>> nameidMap;

	@SuppressWarnings("unchecked")
	@Action(value = "subjectCategory", results = { @Result(name = "success", type = "freemarker", location = "ftl/subject/allSubjects.ftl") })
	public String subjectCategorySearch() {

		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		ServletContext servletContext = session.getServletContext();
		String subjectCatCode = request.getParameter("searchKey");
		String subjectParentCatCode = subjectCategoryService.getSubjectParentCatCode(subjectCatCode);

		List<SubjectCategoryData> subCatList = null;
		Map<SubjectCategoryData, List<SubjectCategoryData>> subjectCategoryMap = (Map<SubjectCategoryData, List<SubjectCategoryData>>) servletContext.getAttribute("SubjectCategory");

		request.setAttribute("subjectCategoryMap", subjectCategoryMap);

		Collection<List<SubjectCategoryData>> mapIterator = subjectCategoryMap.values();

		Iterator<List<SubjectCategoryData>> subSubCatItr = mapIterator.iterator();

		while (subSubCatItr.hasNext()) {
			subCatList = subSubCatItr.next();
			Iterator<SubjectCategoryData> listIterator = subCatList.iterator();
			while (listIterator.hasNext()) {
				SubjectCategoryData subCatData = listIterator.next();
				if (subCatData.getSubCatCode().equalsIgnoreCase(subjectCatCode)) {
					subjectCatCode = subCatData.getSubCatCode();
					break;
				}
			}
			if (!subjectCatCode.equals("")) {
				break;
			}
		}

		request.setAttribute("subCategoryList", subCatList);
		searchDTO = new SearchDTO();

		searchDTO.setUrl(url);
		searchDTO.setSearchKey(subjectCatCode + " OR " + subjectParentCatCode);
		searchDTO.setKeywordOpt(request.getParameter("keywordOpt"));
		searchDTO.setSearchOpt(request.getParameter("searchOpt"));
		searchDTO.setSearchType(SolrSearchType.SUBJECT.name());
		searchDTO.setArticleStatus("yes".equals(getEnvironmentTypeStaging()) ? Constants.ARTIFACT_STATUS_STAGING : Constants.ARTIFACT_STATUS_LIVE);
		List<SearchResultDTO> searchResultDTOs = null;
		try {
			SearchResultResponse searchResp = searchService.getSearchResults(request, searchDTO);
			searchResultDTOs = searchResp.getRes();
		} catch (Exception e) {
			getLogger().trace("", e);
		}
		if (CollectionUtils.isNotEmpty(searchResultDTOs)) {
			String formattedDate = "";
			for (SearchResultDTO searchResultDTO : searchResultDTOs) {
				formattedDate = LocalDateUtil.formatDateString(searchResultDTO.getPrintPubDate(), DateTimeFormatter.ofPattern("MM-dd-yyyy"), dateFormat);
				searchResultDTO.setPrintPubDate(formattedDate);

			}
		}

		session.setAttribute("articleSearchDTOList", searchResultDTOs);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);

		return SUCCESS;
	}

	public String getSubjectCode() {
		return subjectCode;
	}

	public void setSubjectCode(String subjectCode) {
		this.subjectCode = subjectCode;
	}

	@Action(value = "subjectCategoryBrowse", results = { @Result(name = SUCCESS, location = "ftl/subject/subjectCategoryBrowse.ftl") })
	public String subjectCategoryBrowse() {
		HttpServletRequest request = getRequest();
		String key = request.getParameter("id");
		Map<String, List<SubjectCategoryData>> subjectCategories = new HashMap<>();

		List<SubjectCategoryData> childCategories = null;
		List<SubjectCategoryData> updatedChildCategories = null;
		for (String parentCategoryName : SubjectCategoryAction.nameidMap.keySet()) {
			childCategories = SubjectCategoryAction.nameidMap.get(parentCategoryName);
			updatedChildCategories = childCategories.stream().filter(childCat -> childCat.getSubCatName().startsWith(key)).collect(Collectors.toList());
			subjectCategories.put(parentCategoryName, updatedChildCategories);
		}
		request.getSession().setAttribute("filteredSubjectCategories", subjectCategories);

		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);

		return SUCCESS;
	}

	@Action(value = "speciality", results = { @Result(name = SUCCESS, location = "ftl/subject/allSubjects.ftl") })
	public String subCategoryAction() {
		HttpServletRequest request = getRequest();
		 HttpServletResponse response = getResponse();
		 //SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"speciality","SubjectCategoryAction.java","speciality()")==null) {
		   return null;
		   }


		List<SubjectCategoryData> subjectList = subjectCategoryService.getSecondLevelSubjectCategories(true);
		request.setAttribute("subjectList", subjectList);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

}