package com.mps.common.service.webservice;

import javax.servlet.http.HttpServletRequest;

import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultResponse;

public interface ISearchService {

	SearchResultResponse getSearchResults(HttpServletRequest request, SearchDTO searchDTO);

	SearchResultResponse getSimpleSearchResults(HttpServletRequest request, SearchDTO searchDTO);

}
