package com.mps.journal.model;

import java.io.Serializable;

public class JournalMetricsSearchDTO implements Serializable {
	private static final long serialVersionUID = 328691553758808425L;

	private String url;
	private String apiKey;
	private String issn;
	private String view;
	private String field;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getApiKey() {
		return apiKey;
	}

	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getView() {
		return view;
	}

	public void setView(String view) {
		this.view = view;
	}

	public String getField() {
		return field;
	}

	public void setField(String field) {
		this.field = field;
	}

}
