package com.mps.journal.dao;

import java.util.List;

import org.springframework.dao.DataAccessException;

import com.mps.journal.model.ArticleType;

public interface ArticleTypeDao {
	public List<ArticleType> getAlArticleType() throws DataAccessException;
}
