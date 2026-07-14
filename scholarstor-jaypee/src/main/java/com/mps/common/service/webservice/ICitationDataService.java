package com.mps.common.service.webservice;

import com.mps.common.model.CrossrefData;

public interface ICitationDataService {

	CrossrefData getCrossRefData(String url);

	String getCrossrefCitationCount(String url);

	String getScopusCitationCount(String url, String doi, String scopusApiKey);

	String getReferenceLinkingInfo(String url, String link);

}
