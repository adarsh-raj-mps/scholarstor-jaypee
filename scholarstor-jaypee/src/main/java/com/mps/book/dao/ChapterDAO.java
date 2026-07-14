package com.mps.book.dao;

import java.util.List;

import com.mps.book.model.Chapter;
import com.mps.common.model.Contributor;
import com.mps.common.model.SessionTrackingObject;

public interface ChapterDAO {

	List<Chapter> getChapterList(Long bookId);

	Chapter getChapterDetails(Long bookId, String chapterNo);

	Chapter getChapterDetailsByPage(Long bookId, String pageNo);

	Chapter getChapterDetailsById(Long chapterId);

	List<Chapter> getSearchChapterDataByDoi(String doi);

	String getChapterPdfPath(Long chapterId);

	List<Contributor> getChapterContributors(Long chapterId);

	List<Chapter> getChapters(Long bookId, Long selectionId);

	List<Chapter> getFavBookMarksDetails(Long userId, int startCount, int itemPerPage, SessionTrackingObject sto);

	void deleteBookMarks(Long bkId, Long userId);

	List<Chapter> getChaptersByVolume(Long bookId, Long volumeId);

	List<Chapter> getBookMarksCount(Long userId, SessionTrackingObject sto);

	List<Chapter> getSearchCiplaChapterDataByDoi(String doi, String category);

}
