package com.mps.common.service;

import java.util.List;

import com.mps.common.model.ReaderAnnotation;
import com.mps.common.model.ReaderNotes;

public interface ReaderService {

	List<ReaderNotes> getNotesList(Long genericId, Long userId);

	int saveNotes(ReaderNotes notes, boolean update);

	void deleteNote(Long noteId);

	String getAnnotationList(Long chpaterId, Long userId, String annotationType);

	void saveAnnotation(ReaderAnnotation annotation);

	List<ReaderNotes> getUserReaderNotes(Long userId, int startCount, int itemPerPage);

	List<ReaderNotes> getUserReaderJournalNotes(Long userId);

	String fetchChapterFileName(String isbn, int pageNo);

	List<ReaderNotes> getReaderNotesBookCount(Long userId);

	//List<ReaderNotes> getUserBookFav(long userid);
	List<ReaderAnnotation> getAnnotationIds(ReaderAnnotation annotation);

	void removeAnnotation(long parseLong);

}
