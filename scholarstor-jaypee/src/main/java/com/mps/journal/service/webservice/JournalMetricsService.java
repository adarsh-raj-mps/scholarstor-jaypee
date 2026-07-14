package com.mps.journal.service.webservice;

import java.util.List;
import java.util.Map;

import javax.servlet.ServletContext;

import com.mps.journal.model.JournalMetricsImpactFactor;
import com.mps.journal.model.JournalMetricsSearchDTO;

public interface JournalMetricsService {

	Map<String, List<JournalMetricsImpactFactor>> getJournalMetricsData(JournalMetricsSearchDTO jmSearchDTO, ServletContext servletContext);

}
