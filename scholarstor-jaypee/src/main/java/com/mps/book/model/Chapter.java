package com.mps.book.model;

import java.io.Serializable;

public class Chapter implements Serializable {
	private static final long serialVersionUID = 1235301861261701130L;

	private Long bookId;
	private Long chapterId;
	private String chapterDoi;
	private String chapterNo;
	private String title;
	private String subtitle;
	private String pubDate;
	private String language;
	private Long volEditionId;
	private String firstPage;
	private String lastPage;
	private String chapterAccessType;
	private String fileNamePrefix;
	private String licenseType;
	private String[] keywords;
	private String description;
	private String contributers;
	private Integer pageNo;
	private String isbn;
	private String chapterPdfAvailability;
	private String[] subjectTaxonomy;
	private String downloadable;

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public Long getChapterId() {
		return chapterId;
	}

	public void setChapterId(Long chapterId) {
		this.chapterId = chapterId;
	}

	public String getChapterDoi() {
		return chapterDoi;
	}

	public void setChapterDoi(String chapterDoi) {
		this.chapterDoi = chapterDoi;
	}

	public String getChapterNo() {
		return chapterNo;
	}

	public void setChapterNo(String chapterNo) {
		this.chapterNo = chapterNo;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getSubtitle() {
		return subtitle;
	}

	public void setSubtitle(String subtitle) {
		this.subtitle = subtitle;
	}

	public String getPubDate() {
		return pubDate;
	}

	public void setPubDate(String pubDate) {
		this.pubDate = pubDate;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public Long getVolEditionId() {
		return volEditionId;
	}

	public void setVolEditionId(Long volEditionId) {
		this.volEditionId = volEditionId;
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

	public String getChapterAccessType() {
		return chapterAccessType;
	}

	public void setChapterAccessType(String chapterAccessType) {
		this.chapterAccessType = chapterAccessType;
	}

	public String getFileNamePrefix() {
		return fileNamePrefix;
	}

	public void setFileNamePrefix(String fileNamePrefix) {
		this.fileNamePrefix = fileNamePrefix;
	}

	public String getLicenseType() {
		return licenseType;
	}

	public void setLicenseType(String licenseType) {
		this.licenseType = licenseType;
	}

	public String[] getKeywords() {
		return keywords;
	}

	public void setKeywords(String[] keywords) {
		this.keywords = keywords;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getContributers() {
		return contributers;
	}

	public void setContributers(String contributers) {
		this.contributers = contributers;
	}

	public Integer getPageNo() {
		return pageNo;
	}

	public void setPageNo(Integer pageNo) {
		this.pageNo = pageNo;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getChapterPdfAvailability() {
		return chapterPdfAvailability;
	}

	public void setChapterPdfAvailability(String chapterPdfAvailability) {
		this.chapterPdfAvailability = chapterPdfAvailability;
	}

	public String[] getSubjectTaxonomy() {
		return subjectTaxonomy;
	}

	public void setSubjectTaxonomy(String[] subjectTaxonomy) {
		this.subjectTaxonomy = subjectTaxonomy;
	}

	public String getDownloadable() {
		return downloadable;
	}

	public void setDownloadable(String downloadable) {
		this.downloadable = downloadable;
	}

}
