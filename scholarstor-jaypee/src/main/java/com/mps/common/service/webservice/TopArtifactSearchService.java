package com.mps.common.service.webservice;

import java.util.List;

import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.journal.model.TopArtifactSearchResult;

public interface TopArtifactSearchService {

	List<TopArtifactSearchResult> getSearchResults(TopArtifactSearchDTO topArticleSearchDTO);

	List<TopArtifactSearchResult> getMergedTopArticles(List<TopArtifactSearchResult> topArticleSearchResultResultList, String jCode);

	List<TopArtifactSearchResult> getMergedTopArticlesForCipla(List<TopArtifactSearchResult> topArticleSearchResultResultList, String ciplaCategry);

	List<TopArtifactSearchResult> getMostViewedSearchResults(int numberOfRecords, String infoTypeBook, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto);

	List<TopArtifactSearchResult> getMostViewedCiplaSearchResults(int numberOfRecords, String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup);

	//List<TopArtifactSearchResult> getMostSearchResults(int count, String infoTypeVideo);

}
