package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.Recommendation;

public interface RecommendationDAO extends GenericDao<Recommendation, Long> {

	public List<Recommendation> getRecommendations(boolean featured);

	public List<Recommendation> getpaginationRecommendations(boolean featured, int startCount, int itemPerPage);

	public int getRecommendationsCount(boolean featured);

}
