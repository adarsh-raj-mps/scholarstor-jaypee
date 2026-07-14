package com.mps.cases.dao;

import java.util.List;

import com.mps.cases.model.BookCase;
import com.mps.common.model.SessionTrackingObject;

public interface CaseDao {

	List<BookCase> getAllCases(String publisherCode, int startCount, int total, String sortByColumn, Long taxonomyId,SessionTrackingObject sto);

	int getCasesCount(String publisherCode, Long taxonomyId,SessionTrackingObject sto);

	BookCase getCaseDetails(Long bookCaseId, String publisherCode, String isbn);

	BookCase getCaseKeys(Long bookCaseId);

	List<BookCase> getCiplaAllCases(String publisherCode, int startCount, int itemPerPage, String sortByColumn, Long taxonomyId, String category);

	int getCiplaCasesCount(String publisherCode, Long taxonomyId, String category);

	List<BookCase> getCaseDetailsById(String commaSeparatedDOis);

	long getCasesCount();

}
