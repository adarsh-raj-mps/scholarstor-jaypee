package com.mps.common.service;

import javax.servlet.http.HttpServletRequest;

import com.mps.book.model.BookResourceBean;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;

public interface IResourceStrategyService {
	ResourceBean getStrategy(SessionTrackingObject sto, HttpServletRequest request, String articleId, String articleUrl);

	BookResourceBean getBookStrategy(SessionTrackingObject sto, HttpServletRequest request, String isbn);

	BookResourceBean getChapterStrategy(SessionTrackingObject sto, HttpServletRequest request, String isbn, String chapterNo);

}
