package com.mps.common.util;

public class SearchClass {
	private String search_text;

	public SearchClass(String searchText) {
		this.search_text = searchText;
	}

	public String getSearch_text() {
		return search_text;
	}

	public void setSearch_text(String search_text) {
		this.search_text = search_text;
	}

	@Override
	public String toString() {
		return "SearchClass [search_text=" + search_text + "]";
	}

}
