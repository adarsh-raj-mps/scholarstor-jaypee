package com.mps.cases.service;

import java.util.List;

import com.mps.cases.model.BookCase;
import com.mps.common.model.SessionTrackingObject;

public interface CaseService {

	List<String> getAllBookCaseSubjects(String category);

	List<BookCase> getCasesList(String publisherCode, String useAWSS3, String cloudFrontUrl, int startCount, int total, String sortByColumn, Long taxonomyId,SessionTrackingObject sto);

	int getCasesCount(String publisherCode, Long taxonomyId,SessionTrackingObject sto);

	BookCase getCaseDetails(Long bookCaseId, String publisherCode, String useAWSS3, String cloudFrontUrl, String isbn);

	BookCase getCaseKeys(Long bookCaseId);

	List<BookCase> getCaseDetailsById(String commaSeparatedDOis);

}
