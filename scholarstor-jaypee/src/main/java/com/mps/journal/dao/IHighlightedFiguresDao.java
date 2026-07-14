package com.mps.journal.dao;

import java.util.List;

import com.mps.common.dao.GenericDao;
import com.mps.common.model.HighlightedFigure;

public interface IHighlightedFiguresDao extends GenericDao<HighlightedFigure, Long> {

	List<HighlightedFigure> getHighlightedFigure(String doi, int limit);

	List<HighlightedFigure> getHighlightedFigureForArticle(String doi, int limit);

	List<HighlightedFigure> highlightedFigureFolderPath(List<String> doi);

}
