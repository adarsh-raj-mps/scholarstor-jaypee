package com.mps.common.model;

import java.io.Serializable;

public class ReaderNotes implements Serializable {
	private static final long serialVersionUID = -2525058675146862051L;

	private Long noteId;
	private String noteType;
	private Long genericId;
	private String contentType;
	private Long userId;
	private String pageNumber;
	private String notesTitle;
	private String notesDisplayTitle;
	private String notesData;
	private String notesDisplayData;
	private String isbn;
	private String chapterFileName;
	private String articleDoi;

	public Long getNoteId() {
		return noteId;
	}

	public void setNoteId(Long noteId) {
		this.noteId = noteId;
	}

	public String getNoteType() {
		return noteType;
	}

	public void setNoteType(String noteType) {
		this.noteType = noteType;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public Long getGenericId() {
		return genericId;
	}

	public void setGenericId(Long genericId) {
		this.genericId = genericId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getPageNumber() {
		return pageNumber;
	}

	public void setPageNumber(String pageNumber) {
		this.pageNumber = pageNumber;
	}

	public String getNotesTitle() {
		return notesTitle;
	}

	public void setNotesTitle(String notesTitle) {
		this.notesTitle = notesTitle;
	}

	public String getNotesDisplayTitle() {
		return notesDisplayTitle;
	}

	public void setNotesDisplayTitle(String notesDisplayTitle) {
		this.notesDisplayTitle = notesDisplayTitle;
	}

	public String getNotesData() {
		return notesData;
	}

	public void setNotesData(String notesData) {
		this.notesData = notesData;
	}

	public String getNotesDisplayData() {
		return notesDisplayData;
	}

	public void setNotesDisplayData(String notesDisplayData) {
		this.notesDisplayData = notesDisplayData;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getChapterFileName() {
		return chapterFileName;
	}

	public void setChapterFileName(String chapterFileName) {
		this.chapterFileName = chapterFileName;
	}

	public String getArticleDoi() {
		return articleDoi;
	}

	public void setArticleDoi(String articleDoi) {
		this.articleDoi = articleDoi;
	}

}
