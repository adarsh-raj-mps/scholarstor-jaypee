package com.mps.journal.model;

import java.io.Serializable;

public class ArticlePathParam implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -3668496474498569211L;
	private String pubCode;
	private String jCode;
	private String volume;
	private String issue;

	public String getPubCode() {
		return pubCode;
	}

	public void setPubCode(String pubCode) {
		this.pubCode = pubCode;
	}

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

}
