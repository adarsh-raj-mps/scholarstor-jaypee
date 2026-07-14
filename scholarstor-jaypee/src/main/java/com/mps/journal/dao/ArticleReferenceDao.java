package com.mps.journal.dao;

import java.util.List;

import com.mps.journal.model.ArticleRefData;

public interface ArticleReferenceDao {
	public List<ArticleRefData> getArticleReferenceDataByArticleId(Long articleId);
}
