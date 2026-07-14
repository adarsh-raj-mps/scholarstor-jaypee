package com.mps.cases.service.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.cases.dao.CaseDao;
import com.mps.cases.model.BookCase;
import com.mps.cases.service.CaseService;
import com.mps.common.Constants;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorUtilities;

@Service("caseService")
public class CaseServiceImpl implements CaseService {

	private static final Logger log = LogManager.getLogger(CaseServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Value("${home.page.url}")
	private String staticUrl;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Autowired
	private CaseDao caseDAO;

	@Override
	public List<String> getAllBookCaseSubjects(String category) {
		try {
			return iSubjectCategoryDAO.getAllBookCaseSubjects(category);
		} catch (Exception e) {
			log.error("BookCaseService.getAllBookSubjects() : " + e);

		}

		return null;
	}

	@Override
	public List<BookCase> getCasesList(String publisherCode, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, Long taxonomyId,SessionTrackingObject sto) {
		List<BookCase> caseList = caseDAO.getAllCases(publisherCode, startCount, itemPerPage, sortByColumn, taxonomyId,sto);

		caseList.stream().forEach(cases -> {
			cases.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(cases.getDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
		});

		return caseList;
	}

	@Override
	public int getCasesCount(String publisherCode, Long taxonomyId,SessionTrackingObject sto) {
		return caseDAO.getCasesCount(publisherCode, taxonomyId,sto);
	}

	@Override
	public BookCase getCaseDetails(Long bookCaseId, String publisherCode, String useAWSS3, String cloudFrontUrl, String isbn) {
		BookCase cases = null;
		try {
			cases = caseDAO.getCaseDetails(bookCaseId, publisherCode, isbn);

		} catch (Exception e) {
			log.error("Error BookCaseServiceImpl : getBookCaseDetails " + e.getMessage());
		}

		return cases;
	}

	@Override
	public BookCase getCaseKeys(Long bookCaseId) {
		BookCase cases = null;
		try {
			cases = caseDAO.getCaseKeys(bookCaseId);

		} catch (Exception e) {
			log.error("Error BookCaseServiceImpl : getCaseKeys " + e.getMessage());
		}

		return cases;
	}

	@Override
	public List<BookCase> getCaseDetailsById(String commaSeparatedIds) {

		String[] article = commaSeparatedIds.split(",");
		StringBuffer articleOnlyDois = new StringBuffer();
		for (String s : article) {

			String[] type = s.split("type:");
			if (type[1].equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {

				String[] caseIds = type[0].split("-");

				articleOnlyDois.append(caseIds[1]);
				articleOnlyDois.append(",");
			}

		}

		List<BookCase> caseList = caseDAO.getCaseDetailsById(articleOnlyDois.toString());
		caseList.stream().forEach(cases -> {
			cases.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(cases.getDescription()), 350, ' ', ' ', Constants.ELLIPSIS));

		});

		return caseList;
	}
}
