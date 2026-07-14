package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.NewsFeature;
import com.mps.common.model.NewsFeatureDTO;

public interface IBrowseNewsFeatureDao extends GenericDao<NewsFeature, Long> {
	List<NewsFeature> getNews(int limit);

	List<NewsFeature> getJournalNews(Long jid, int limit);

	NewsFeature getCurrentNews(Long newsId);

	List<NewsFeature> getNewsFeatureAction(NewsFeatureDTO newsFeatureDTO, int limit);

	List<NewsFeatureDTO> getNewsArchive(String jCode);

}
