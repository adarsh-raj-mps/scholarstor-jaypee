package com.mps.journal.model;

import java.io.Serializable;

public class JournalMetricsImpactFactor implements Serializable {
	private static final long serialVersionUID = 3292794410783223198L;

	private String year;
	private String value;

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

}
