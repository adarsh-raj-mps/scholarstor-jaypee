package com.mps.common.model;

import java.io.Serializable;
import java.util.List;

public class SearchResultResponse implements Serializable {
	private static final long serialVersionUID = 3240302277498518445L;
	private int numFound;
	private List<SearchResultDTO> res;
	private List<SearchResultFacet> mainTitleFacet;
	private List<SearchResultFacet> keywordFacet;
	private List<SearchResultFacet> authorFacet;
	private List<SearchResultFacet> subjectFacet;
	private List<SearchResultFacet> subjectCategoryFacet;
	private List<SearchResultFacet> documentTypeFacet;
	private List<SearchResultFacet> bookTypeFacet;
	private List<SearchResultFacet> pubYearFacet;

	public int getNumFound() {
		return numFound;
	}

	public void setNumFound(int numFound) {
		this.numFound = numFound;
	}

	public List<SearchResultDTO> getRes() {
		return res;
	}

	public void setRes(List<SearchResultDTO> res) {
		this.res = res;
	}

	public List<SearchResultFacet> getKeywordFacet() {
		return keywordFacet;
	}

	public void setKeywordFacet(List<SearchResultFacet> keywordFacet) {
		this.keywordFacet = keywordFacet;
	}

	public List<SearchResultFacet> getAuthorFacet() {
		return authorFacet;
	}

	public void setAuthorFacet(List<SearchResultFacet> authorFacet) {
		this.authorFacet = authorFacet;
	}

	public List<SearchResultFacet> getSubjectFacet() {
		return subjectFacet;
	}

	public void setSubjectFacet(List<SearchResultFacet> subjectFacet) {
		this.subjectFacet = subjectFacet;
	}

	public List<SearchResultFacet> getSubjectCategoryFacet() {
		return subjectCategoryFacet;
	}

	public void setSubjectCategoryFacet(List<SearchResultFacet> subjectCategoryFacet) {
		this.subjectCategoryFacet = subjectCategoryFacet;
	}

	public List<SearchResultFacet> getMainTitleFacet() {
		return mainTitleFacet;
	}

	public void setMainTitleFacet(List<SearchResultFacet> mainTitleFacet) {
		this.mainTitleFacet = mainTitleFacet;
	}

	public List<SearchResultFacet> getDocumentTypeFacet() {
		return documentTypeFacet;
	}

	public void setDocumentTypeFacet(List<SearchResultFacet> documentTypeFacet) {
		this.documentTypeFacet = documentTypeFacet;
	}

	public List<SearchResultFacet> getBookTypeFacet() {
		return bookTypeFacet;
	}

	public void setBookTypeFacet(List<SearchResultFacet> bookTypeFacet) {
		this.bookTypeFacet = bookTypeFacet;
	}

	public List<SearchResultFacet> getPubYearFacet() {
		return pubYearFacet;
	}

	public void setPubYearFacet(List<SearchResultFacet> pubYearFacet) {
		this.pubYearFacet = pubYearFacet;
	}

}
