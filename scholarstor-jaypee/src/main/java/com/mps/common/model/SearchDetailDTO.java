package com.mps.common.model;

import java.io.Serializable;
import java.util.Collection;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchDetailDTO implements Serializable {
	private static final long serialVersionUID = -1133189352648677683L;
	private String articletitle;
	private String doiId;
	private String Authors;
	private String volume;
	private String issue;
	private String firstPage;
	private String lastPage;
	private String jtitle;
	private String searchKey;
	private String url;
	private String keywordOpt;
	private String searchOpt;
	private String journalList;
	private String frmDate;
	private String toDate;
	private String allWords = "";
	private String type;
	private String pubDate;
	private String publisherId;

	private Collection<SearchDetail> res;

	public Collection<SearchDetail> getRes() {
		return res;
	}

	public void setRes(Collection<SearchDetail> res) {
		this.res = res;
	}

	public String getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(String publisherId) {
		this.publisherId = publisherId;
	}

	/**
	 * @return the articletitle
	 */
	public String getArticletitle() {
		return articletitle;
	}

	/**
	 * @param articletitle
	 *            the articletitle to set
	 */
	public void setArticletitle(String articletitle) {
		this.articletitle = articletitle;
	}

	/**
	 * @return the doiId
	 */
	public String getDoiId() {
		return doiId;
	}

	/**
	 * @param doiId
	 *            the doiId to set
	 */
	public void setDoiId(String doiId) {
		this.doiId = doiId;
	}

	/**
	 * @return the authors
	 */
	public String getAuthors() {
		return Authors;
	}

	/**
	 * @param authors
	 *            the authors to set
	 */
	public void setAuthors(String authors) {
		Authors = authors;
	}

	/**
	 * @return the volume
	 */
	public String getVolume() {
		return volume;
	}

	/**
	 * @param volume
	 *            the volume to set
	 */
	public void setVolume(String volume) {
		this.volume = volume;
	}

	/**
	 * @return the issue
	 */
	public String getIssue() {
		return issue;
	}

	/**
	 * @param issue
	 *            the issue to set
	 */
	public void setIssue(String issue) {
		this.issue = issue;
	}

	/**
	 * @return the pubDate
	 */
	public String getPubDate() {
		return pubDate;
	}

	/**
	 * @param pubDate
	 *            the pubDate to set
	 */
	public void setPubDate(String pubDate) {
		this.pubDate = pubDate;
	}

	/**
	 * @return the firstPage
	 */
	public String getFirstPage() {
		return firstPage;
	}

	/**
	 * @param firstPage
	 *            the firstPage to set
	 */
	public void setFirstPage(String firstPage) {
		this.firstPage = firstPage;
	}

	/**
	 * @return the lastPage
	 */
	public String getLastPage() {
		return lastPage;
	}

	/**
	 * @param lastPage
	 *            the lastPage to set
	 */
	public void setLastPage(String lastPage) {
		this.lastPage = lastPage;
	}

	/**
	 * @return the jtitle
	 */
	public String getJtitle() {
		return jtitle;
	}

	/**
	 * @param jtitle
	 *            the jtitle to set
	 */
	public void setJtitle(String jtitle) {
		this.jtitle = jtitle;
	}

	/**
	 * @return the searchKey
	 */
	public String getSearchKey() {
		return searchKey;
	}

	/**
	 * @param searchKey
	 *            the searchKey to set
	 */
	public void setSearchKey(String searchKey) {
		this.searchKey = searchKey;
	}

	/**
	 * @return the url
	 */
	public String getUrl() {
		return url;
	}

	/**
	 * @param url
	 *            the url to set
	 */
	public void setUrl(String url) {
		this.url = url;
	}

	/**
	 * @return the keywordOpt
	 */
	public String getKeywordOpt() {
		return keywordOpt;
	}

	/**
	 * @param keywordOpt
	 *            the keywordOpt to set
	 */
	public void setKeywordOpt(String keywordOpt) {
		this.keywordOpt = keywordOpt;
	}

	/**
	 * @return the searchOpt
	 */
	public String getSearchOpt() {
		return searchOpt;
	}

	/**
	 * @param searchOpt
	 *            the searchOpt to set
	 */
	public void setSearchOpt(String searchOpt) {
		this.searchOpt = searchOpt;
	}

	/**
	 * @return the journalList
	 */
	public String getJournalList() {
		return journalList;
	}

	/**
	 * @param journalList
	 *            the journalList to set
	 */
	public void setJournalList(String journalList) {
		this.journalList = journalList;
	}

	/**
	 * @return the frmDate
	 */
	public String getFrmDate() {
		return frmDate;
	}

	/**
	 * @param frmDate
	 *            the frmDate to set
	 */
	public void setFrmDate(String frmDate) {
		this.frmDate = frmDate;
	}

	/**
	 * @return the toDate
	 */
	public String getToDate() {
		return toDate;
	}

	/**
	 * @param toDate
	 *            the toDate to set
	 */
	public void setToDate(String toDate) {
		this.toDate = toDate;
	}

	/**
	 * @return the allWords
	 */
	public String getAllWords() {
		return allWords;
	}

	/**
	 * @param allWords
	 *            the allWords to set
	 */
	public void setAllWords(String allWords) {
		this.allWords = allWords;
	}

	/**
	 * @return the searchType
	 */
	public String getType() {
		return type;
	}

	/**
	 * @param searchType
	 *            the searchType to set
	 */
	public void setType(String type) {
		this.type = type;
	}

}
