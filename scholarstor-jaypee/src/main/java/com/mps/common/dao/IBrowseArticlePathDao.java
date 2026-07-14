package com.mps.common.dao;

import java.util.List;

import com.mps.journal.model.ArticlePathParam;

public interface IBrowseArticlePathDao extends GenericDao<ArticlePathParam, Long> {
	List<ArticlePathParam> getPath(String articleDoi);

}
