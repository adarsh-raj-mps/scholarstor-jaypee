package com.mps.common.comparator;

import java.util.Comparator;

import com.mps.common.model.SearchResultFacet;

public class SearchResultComparator implements Comparator<SearchResultFacet> {

	@Override
	public int compare(SearchResultFacet o1, SearchResultFacet o2) {
		// TODO Auto-generated method stub
		return o1.getFacetDisplayValue().compareTo(o2.getFacetDisplayValue());
	}

}
