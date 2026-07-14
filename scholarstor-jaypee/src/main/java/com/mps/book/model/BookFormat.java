package com.mps.book.model;

import java.io.Serializable;

public class BookFormat implements Serializable {

	private static final long serialVersionUID = 4702329398090567302L;

	private int bookFormatId;
	private String bookFormat;

	public int getBookFormatId() {
		return bookFormatId;
	}

	public void setBookFormatId(int bookFormatId) {
		this.bookFormatId = bookFormatId;
	}

	public String getBookFormat() {
		return bookFormat;
	}

	public void setBookFormat(String bookFormat) {
		this.bookFormat = bookFormat;
	}

}
