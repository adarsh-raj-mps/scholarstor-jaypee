package com.mps.journal.utils;

import java.util.HashMap;
import java.util.Map;

public class AggregateResponse {
	
    private Map<String, YearObject> date_histo = new HashMap<>();
    private Integer year;
    
	public Map<String, YearObject> getDate_histo() {
		return date_histo;
	}

	public void setDate_histo(Map<String, YearObject> date_histo) {
		this.date_histo = date_histo;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}
    
    

}
