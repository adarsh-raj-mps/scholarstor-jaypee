package com.mps.cases.service;

import java.util.List;

import com.mps.cases.model.BookCase;
import com.mps.cases.model.BookOSCEs;
import com.mps.common.model.SessionTrackingObject;


public interface OSCEsService {

	List<BookOSCEs> getOscessList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount,
			int itemPerPage, String sortByColumn, Long taxonomyId, SessionTrackingObject sto);

	int getOscesCount(String publisherCode, Long taxonomyId, SessionTrackingObject sto);

	BookOSCEs getOSCEsDetails(Long bookOSCEsId, String publisherCode, String useAWSS3, String cloudfrontURL,
			String isbn);

	BookOSCEs getOSCEsKeys(Long bookOSCEsId);
    
	int getOsceCount();
	
}

