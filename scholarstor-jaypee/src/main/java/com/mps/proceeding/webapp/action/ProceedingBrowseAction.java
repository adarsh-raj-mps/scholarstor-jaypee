package com.mps.proceeding.webapp.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.model.BookNameInfo;
import com.mps.common.Constants;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

public class ProceedingBrowseAction extends BaseAction {
	private static final long serialVersionUID = -6470932522304217068L;

	@Resource
	private JournalService journalService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Override
	public String execute() {
		return SUCCESS;
	}

	@Action(value = "proceedings", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/proceeding/proceedings.ftl") })
	public String fetchProceedings() {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();

		Map<String, Journal> proceedingNameIdMap = journalService.getJournalDetailsSub(getUseAWSS3(), getCloudfrontURL(), Constants.PUB_TYPE_PROCEEDING);
		request.setAttribute("proceedingNameIdMap", proceedingNameIdMap);

		Map<String, String> bookSubtitleMap = new HashMap<>(); //BrowseService.getAllJournalSubtitle();
		request.setAttribute("journalSubtitleMap", bookSubtitleMap);

		List<SubjectCategoryData> subjectCategories = subjectCategoryService.getFirstLevelSubjectCategories();
		session.setAttribute("subjectCategoriesList", subjectCategories);

		// To Get Featured Journals List
		List<BookNameInfo> featuredProceedings = new ArrayList<>();
		/*List<BookNameInfo> featuredBooks = iBrowseService.getFeaturedJournals(3);
		for (BookNameInfo bookDetail : featuredBooks) {
			if (StringUtils.isNotEmpty(bookDetail.getBookLogoPath())) {
				bookDetail.setJournalLogoPath(FILE_SEP + bookDetail.getPublisherCode() + FILE_SEP + Constants.STATIC_CONTENT_FOLDER + FILE_SEP + FILE_SEP + "journals" + FILE_SEP + bookDetail.getJournalCode() + FILE_SEP + bookDetail.getJournalLogoPath());
			}
		}*/
		request.setAttribute("featuredProceedings", featuredProceedings);

		return SUCCESS;
	}

	@Action(value = "proceedingsBrowse", results = { @Result(name = SUCCESS, location = "ftl/proceeding/proceedingsBrowse.ftl") })
	public String proceedingsBrowse() {
		return SUCCESS;
	}
}