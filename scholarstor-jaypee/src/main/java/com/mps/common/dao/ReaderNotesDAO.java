package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.ReaderNotes;

public interface ReaderNotesDAO extends GenericDao<ReaderNotes, Long> {

	List<ReaderNotes> getNotesList(Long genericId, Long userId);

	int saveNotes(ReaderNotes readerNote);

	int updateNotes(ReaderNotes readerNotes);

	void deleteNote(Long noteId);

	//List<ReaderNotes> getUserReaderNotes(Long userId);

	List<ReaderNotes> getUserReaderJournalNotes(Long userId);

	String fetchChapterFileName(String isbn, int pageNo);

	List<ReaderNotes> getUserReaderNotes(Long userId, int startCount, int itemPerPage);

	List<ReaderNotes> getReaderNotesBookCount(Long userId);

}
