package com.mps.journal.model;

import java.io.Serializable;

public class ArchiveJournal implements Serializable {
	private static final long serialVersionUID = 4861322510964675481L;
	private String jCode;
	private String volume;
	private String issue;
	private String pub_date;
	private int first_page;

	private int last_page;

	public String getjCode() {
		return jCode;
	}

	public void setjCode(String jCode) {
		this.jCode = jCode;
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

	public int getFirst_page() {
		return first_page;
	}

	public void setFirst_page(int first_page) {
		this.first_page = first_page;
	}

	public int getLast_page() {
		return last_page;
	}

	public void setLast_page(int last_page) {
		this.last_page = last_page;
	}

	public String getPub_date() {
		return pub_date;
	}

	public void setPub_date(String pub_date) {
		this.pub_date = pub_date;
	}

}
