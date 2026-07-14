package com.mps.cases.dao;

import java.util.List;

import com.mps.cases.model.BookOSCEs;
import com.mps.common.model.SessionTrackingObject;

public interface OSCEsDao {

	List<BookOSCEs> getAllOSCEs(String publisherCode, int startCount, int itemPerPage, String sortByColumn,Long taxonomyId, SessionTrackingObject sto);

	int getOSCEsCount(String publisherCode, Long taxonomyId, SessionTrackingObject sto);

	BookOSCEs getOscesKeys(Long bookOSCEsId);

	BookOSCEs getOscesDetails(Long bookOSCEsId, String publisherCode, String isbn);
	
	int getOsceCount();

}
