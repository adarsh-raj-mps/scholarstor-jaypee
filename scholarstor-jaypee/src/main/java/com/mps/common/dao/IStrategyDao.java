package com.mps.common.dao;

import java.util.List;

import com.mps.book.model.BookResourceBean;
import com.mps.common.model.ResourceBean;
import com.mps.journal.model.JournalResourceBean;

public interface IStrategyDao extends GenericDao<ResourceBean, Long> {
	//List<String> getStrategy(String articleId);
	List<ResourceBean> getStrategyByArtId(String articleId);

	List<BookResourceBean> getStrategyByIsbn(String isbn);

	List<BookResourceBean> getStrategyByChapter(String isbn, String chapterNo);

	List<BookResourceBean> getCaseStrategyByIsbn(String isbn, Long caseId);


	List<JournalResourceBean> getStrategyByjCode(String jCode);

}
