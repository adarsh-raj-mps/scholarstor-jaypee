package com.mps.common.service.webservice;

import java.util.List;

import com.mps.journal.model.ManuscriptDetail;
import com.mps.journal.model.ManuscriptHeadofPrint;

public interface ManuscriptService {

	public ManuscriptDetail getManuscriptDetail(String manuscriptNumber, String jCode);

	public ManuscriptDetail getManuscriptTotalCountDetail(String jCode);

	public List<ManuscriptHeadofPrint> getManuscriptDetailList(String jCode, int startIndex, int endIndex, String status);

	public int getManuscriptDetailCount(String jCode, int startIndex, int endIndex, String status);

	public int getyetToBeAssignedCount(String jCode, int startCount, int paginationListCount, String status);
}
