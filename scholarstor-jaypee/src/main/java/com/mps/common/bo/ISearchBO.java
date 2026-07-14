package com.mps.common.bo;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONException;

import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.journal.model.Subscription;

public interface ISearchBO {
	String advanceSearch(SearchDTO searchDTO);

	String toAddLegends(String resultList) throws JSONException;

	List<SearchResultFacet> readFacets(String resultList, String facet) throws JSONException;

	List<SearchResultDTO> toAddSubsType(List<SearchResultDTO> result, List<Subscription> subsList) throws JSONException;

}
