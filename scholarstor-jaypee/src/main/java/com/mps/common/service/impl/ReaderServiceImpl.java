package com.mps.common.service.impl;

import java.net.URLEncoder;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.dao.ReaderAnnotationDAO;
import com.mps.common.dao.ReaderNotesDAO;
import com.mps.common.model.ReaderAnnotation;
import com.mps.common.model.ReaderNotes;
import com.mps.common.service.ReaderService;
import com.mps.common.service.webservice.impl.JsonTransformer;
import com.mps.common.webapp.util.ScholarStorUtilities;

@Service("readerService")
public class ReaderServiceImpl implements ReaderService {

	private static final Logger log = LogManager.getLogger(ReaderServiceImpl.class);

	@Autowired
	ReaderNotesDAO readerNotesDAO;

	@Autowired
	ReaderAnnotationDAO readerAnnotationDAO;

	@Override
	public List<ReaderNotes> getNotesList(Long genericId, Long userId) {
		List<ReaderNotes> notes = null;
		try {
			notes = readerNotesDAO.getNotesList(genericId, userId);
			if (CollectionUtils.isNotEmpty(notes)) {
				notes.forEach(note -> {
					if (StringUtils.isNotBlank(note.getNotesTitle())) {
						note.setNotesDisplayTitle(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(note.getNotesTitle()), 50, ' ', ' ', Constants.ELLIPSIS));
					}
					if (StringUtils.isNotBlank(note.getNotesData())) {
						note.setNotesDisplayData(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(note.getNotesData()), 250, ' ', ' ', Constants.ELLIPSIS));
					}
				});
			}
		} catch (Exception e) {
			log.error("Class ReaderServiceImpl Method:getNotesList() " + e.getMessage());
		}

		return notes;
	}

	@Override
	public int saveNotes(ReaderNotes notes, boolean update) {
		int status;
		if (update) {
			status = readerNotesDAO.updateNotes(notes);
		} else {
			status = readerNotesDAO.saveNotes(notes);
		}

		return status;
	}

	@Override
	public void deleteNote(Long noteId) {
		readerNotesDAO.deleteNote(noteId);
	}

	@Override
	public void saveAnnotation(ReaderAnnotation annotation) {
		readerAnnotationDAO.saveAnnotation(annotation);
	}

	@Override
	public String getAnnotationList(Long chpaterId, Long userId, String annotationType) {
		String annotationData = null;
		try {
			List<ReaderAnnotation> annotationList = readerAnnotationDAO.getAnnotations(chpaterId, userId, annotationType);

			JsonTransformer jsontransformer = new JsonTransformer();
			String annotationString = jsontransformer.toJson(annotationList);
			annotationData = URLEncoder.encode(annotationString, Constants.DEFAULT_CHARSET);

		} catch (Exception e) {
			log.error("Class ReaderServiceImpl getAnnotationList() " + e.getMessage());
		}
		return annotationData;
	}

	/* MyNotes*/
	@Override
	public List<ReaderNotes> getUserReaderNotes(Long userId, int startCount, int itemPerPage) {
		List<ReaderNotes> notesList = null;
		try {
			notesList = readerNotesDAO.getUserReaderNotes(userId, startCount, itemPerPage);
		} catch (Exception e) {
			log.error("Class ReaderServiceImpl getUserReaderNotes() " + e.getMessage());
		}
		return notesList;
	}

	@Override
	public List<ReaderNotes> getReaderNotesBookCount(Long userId) {
		List<ReaderNotes> countList = null;
		try {
			countList = readerNotesDAO.getReaderNotesBookCount(userId);

		} catch (Exception e) {
			log.error("Class ReaderServiceImpl getReaderNotesBookCount() " + e.getMessage());
		}
		return countList;
	}

	@Override
	public List<ReaderNotes> getUserReaderJournalNotes(Long userId) {
		List<ReaderNotes> noteList = null;
		try {
			noteList = readerNotesDAO.getUserReaderJournalNotes(userId);
		} catch (Exception e) {
			log.error("Class ReaderServiceImpl getUserReaderJournalNotes() " + e.getMessage());
		}
		return noteList;
	}

	@Override
	public String fetchChapterFileName(String isbn, int pageNo) {
		String chapterFileName = null;
		try {
			chapterFileName = readerNotesDAO.fetchChapterFileName(isbn, pageNo);
		} catch (Exception e) {
			log.error("Class ReaderServiceImpl fetchChapterFileName(,) " + e.getMessage());
		}
		return chapterFileName;
	}

	@Override
	public List<ReaderAnnotation> getAnnotationIds(ReaderAnnotation annotation) {
		return readerAnnotationDAO.getAnnotationsIds(annotation);
	}

	@Override
	public void removeAnnotation(long annotationIds) {
		readerAnnotationDAO.deleteAnnotation(annotationIds);
	}

}
