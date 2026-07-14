package com.mps.common.service.webservice;

import java.io.IOException;
import java.util.List;

import com.mps.journal.utils.LensMatricsDetail;

public interface LensMatricsService {
	  
  LensMatricsDetail getDocumnetsCountAndPublicationYear(List<String> journalTitle);
  
  Integer getTotalScholarlyCitationsCount(String journalTitle) throws IOException;
  
}
