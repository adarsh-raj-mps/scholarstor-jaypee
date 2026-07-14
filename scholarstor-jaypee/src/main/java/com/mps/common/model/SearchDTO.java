package com.mps.common.model;

import java.io.Serializable;

public class SearchDTO implements Serializable {

	private static final long serialVersionUID = 1863878277343837942L;
	//1268
	private String customerType;
	
	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

	private String articletitle;
	private String articleContent;
	private String searchKey;
	private String filterSearchKey;
	private String url;
	private String keywordOpt;
	private String searchOpt;
	private String searchType;
	private String allWords = "";
	private String id;
	private String authors;
	private String volume;
	private String issue;
	private String firstPage;
	private String lastPage;
	private String frmDate;
	private String toDate;
	private String type;
	private String pubDate;
	private String publisherId;
	private String journalCode;
	private String pages;
	private String articleStatus;
	private String articleType;
	private String searchJournal;
	private String filterSubject;
	private String filterkeyword;
	private String filterAuthor;
	private String filterDocumentType;
	private String filterSubjectCategory;
	private String filterPubYear;
	private String filterBookType;
	private String dateOptions;
	private String rowCount;
	private String keyword;
	private String startCount;
	private String sort;
	private String issn;
	private String eissn;
	private String mainTitle;
	private String subject;
	private String subjectCategory;
	private String documentType;
	private String bookType;
	private String pubYear;
	private String toPubYear;
	private String documentTypeOption;
	private String specialityOption;
	private String isbnOption;
	private String articleTitleOption;
	private String authorsOption;
	private String doiOption;
	private String pubYearOption;
	private String volumeOption;
	private String keywordOption;
	private String documentCode;
	private String ciplaGroup;
	private String journalFlag;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getAuthors() {
		return authors;
	}

	public void setAuthors(String authors) {
		this.authors = authors;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public String getIssue() {
		return issue;
	}

	public void setIssue(String issue) {
		this.issue = issue;
	}

	public String getFirstPage() {
		return firstPage;
	}

	public void setFirstPage(String firstPage) {
		this.firstPage = firstPage;
	}

	public String getLastPage() {
		return lastPage;
	}

	public void setLastPage(String lastPage) {
		this.lastPage = lastPage;
	}

	public String getFrmDate() {
		return frmDate;
	}

	public void setFrmDate(String frmDate) {
		this.frmDate = frmDate;
	}

	public String getToDate() {
		return toDate;
	}

	public void setToDate(String toDate) {
		this.toDate = toDate;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getPubDate() {
		return pubDate;
	}

	public void setPubDate(String pubDate) {
		this.pubDate = pubDate;
	}

	public String getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(String publisherId) {
		this.publisherId = publisherId;
	}

	public String getArticletitle() {
		return articletitle;
	}

	public void setArticletitle(String articletitle) {
		this.articletitle = articletitle;
	}

	public String getArticleContent() {
		return articleContent;
	}

	public void setArticleContent(String articleContent) {
		this.articleContent = articleContent;
	}

	public String getSearchKey() {
		return searchKey;
	}

	public void setSearchKey(String searchKey) {
		this.searchKey = searchKey;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getKeywordOpt() {
		return keywordOpt;
	}

	public void setKeywordOpt(String keywordOpt) {
		this.keywordOpt = keywordOpt;
	}

	public String getSearchOpt() {
		return searchOpt;
	}

	public void setSearchOpt(String searchOpt) {
		this.searchOpt = searchOpt;
	}

	public String getSearchType() {
		return searchType;
	}

	public void setSearchType(String searchType) {
		this.searchType = searchType;
	}

	public String getAllWords() {
		return allWords;
	}

	public void setAllWords(String allWords) {
		this.allWords = allWords;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getPages() {
		return pages;
	}

	public void setPages(String pages) {
		this.pages = pages;
	}

	public String getArticleStatus() {
		return articleStatus;
	}

	public void setArticleStatus(String articleStatus) {
		this.articleStatus = articleStatus;
	}

	public String getArticleType() {
		return articleType;
	}

	public void setArticleType(String articleType) {
		this.articleType = articleType;
	}

	public String getDateOptions() {
		return dateOptions;
	}

	public void setDateOptions(String dateOptions) {
		this.dateOptions = dateOptions;
	}

	public String getRowCount() {
		return rowCount;
	}

	public void setRowCount(String rowCount) {
		this.rowCount = rowCount;
	}

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public String getStartCount() {
		return startCount;
	}

	public void setStartCount(String startCount) {
		this.startCount = startCount;
	}

	public String getSort() {
		return sort;
	}

	public void setSort(String sort) {
		this.sort = sort;
	}

	public String getFilterSubject() {
		return filterSubject;
	}

	public void setFilterSubject(String filterSubject) {
		this.filterSubject = filterSubject;
	}

	public String getFilterkeyword() {
		return filterkeyword;
	}

	public void setFilterkeyword(String filterkeyword) {
		this.filterkeyword = filterkeyword;
	}

	public String getFilterAuthor() {
		return filterAuthor;
	}

	public void setFilterAuthor(String filterAuthor) {
		this.filterAuthor = filterAuthor;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getEissn() {
		return eissn;
	}

	public void setEissn(String eissn) {
		this.eissn = eissn;
	}

	public String getMainTitle() {
		return mainTitle;
	}

	public void setMainTitle(String mainTitle) {
		this.mainTitle = mainTitle;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getSubjectCategory() {
		return subjectCategory;
	}

	public void setSubjectCategory(String subjectCategory) {
		this.subjectCategory = subjectCategory;
	}

	public String getDocumentType() {
		return documentType;
	}

	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}

	public String getBookType() {
		return bookType;
	}

	public void setBookType(String bookType) {
		this.bookType = bookType;
	}

	public String getPubYear() {
		return pubYear;
	}

	public void setPubYear(String pubYear) {
		this.pubYear = pubYear;
	}

	public String getFilterDocumentType() {
		return filterDocumentType;
	}

	public void setFilterDocumentType(String filterDocumentType) {
		this.filterDocumentType = filterDocumentType;
	}

	public String getFilterSubjectCategory() {
		return filterSubjectCategory;
	}

	public void setFilterSubjectCategory(String filterSubjectCategory) {
		this.filterSubjectCategory = filterSubjectCategory;
	}

	public String getFilterPubYear() {
		return filterPubYear;
	}

	public void setFilterPubYear(String filterPubYear) {
		this.filterPubYear = filterPubYear;
	}

	public String getFilterBookType() {
		return filterBookType;
	}

	public void setFilterBookType(String filterBookType) {
		this.filterBookType = filterBookType;
	}

	public String getDocumentTypeOption() {
		return documentTypeOption;
	}

	public void setDocumentTypeOption(String documentTypeOption) {
		this.documentTypeOption = documentTypeOption;
	}

	public String getSpecialityOption() {
		return specialityOption;
	}

	public void setSpecialityOption(String specialityOption) {
		this.specialityOption = specialityOption;
	}

	public String getIsbnOption() {
		return isbnOption;
	}

	public void setIsbnOption(String isbnOption) {
		this.isbnOption = isbnOption;
	}

	public String getArticleTitleOption() {
		return articleTitleOption;
	}

	public void setArticleTitleOption(String articleTitleOption) {
		this.articleTitleOption = articleTitleOption;
	}

	public String getAuthorsOption() {
		return authorsOption;
	}

	public void setAuthorsOption(String authorsOption) {
		this.authorsOption = authorsOption;
	}

	public String getDoiOption() {
		return doiOption;
	}

	public void setDoiOption(String doiOption) {
		this.doiOption = doiOption;
	}

	public String getPubYearOption() {
		return pubYearOption;
	}

	public void setPubYearOption(String pubYearOption) {
		this.pubYearOption = pubYearOption;
	}

	public String getVolumeOption() {
		return volumeOption;
	}

	public void setVolumeOption(String volumeOption) {
		this.volumeOption = volumeOption;
	}

	public String getToPubYear() {
		return toPubYear;
	}

	public void setToPubYear(String toPubYear) {
		this.toPubYear = toPubYear;
	}

	public String getSearchJournal() {
		return searchJournal;
	}

	public void setSearchJournal(String searchJournal) {
		this.searchJournal = searchJournal;
	}

	public String getDocumentCode() {
		return documentCode;
	}

	public void setDocumentCode(String documentCode) {
		this.documentCode = documentCode;
	}

	public String getFilterSearchKey() {
		return filterSearchKey;
	}

	public void setFilterSearchKey(String filterSearchKey) {
		this.filterSearchKey = filterSearchKey;
	}

	public String getCiplaGroup() {
		return ciplaGroup;
	}

	public void setCiplaGroup(String ciplaGroup) {
		this.ciplaGroup = ciplaGroup;
	}

	public String getKeywordOption() {
		return keywordOption;
	}

	public void setKeywordOption(String keywordOption) {
		this.keywordOption = keywordOption;
	}

	public String getJournalFlag() {
		return journalFlag;
	}

	public void setJournalFlag(String journalFlag) {
		this.journalFlag = journalFlag;
	}



}
