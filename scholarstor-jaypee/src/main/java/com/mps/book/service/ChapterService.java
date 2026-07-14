package com.mps.book.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.mps.book.model.Chapter;
import com.mps.common.model.Contributor;
import com.mps.common.model.SessionTrackingObject;

public interface ChapterService {

	List<Chapter> getChapterList(Long bookId, HttpServletRequest request);

	List<Chapter> getChapterByChapterDOI(String doi);

	Chapter getChapterDetailById(Long chapterId);

	Chapter getChapterDetails(Long bookId, String chapterNo);

	Chapter getChapterDetailsByPage(Long bookId, String pageNo);

	String getChapterPdfPath(Long chapterId);

	List<Contributor> getChapterContributors(Long chapterId);

	List<Chapter> getChaptersBySection(Long bookId, Long sectionId, HttpServletRequest request);

	List<Chapter> getFavBookMarksDetails(Long userId, int startCount, int itemPerPage, SessionTrackingObject sto);

	void deleteBookMarks(Long bkId, Long userId);

	List<Chapter> getChaptersByVolume(Long bookId, Long volumeId, HttpServletRequest request);

	List<Chapter> getBookMarksCount(Long userId, SessionTrackingObject sto);

}
