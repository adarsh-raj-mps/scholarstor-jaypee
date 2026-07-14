package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.ReaderAnnotation;

public interface ReaderAnnotationDAO extends GenericDao<ReaderAnnotation, Long> {

	List<ReaderAnnotation> getAnnotations(Long userId, Long chapterId, String annotationType);

	int saveAnnotation(ReaderAnnotation readerAnnotation);

	void deleteAnnotation(Long annotationId);

	public List<ReaderAnnotation> getAnnotationsIds(ReaderAnnotation readerAnnotation);

	void deleteAnnotation(List<ReaderAnnotation> annotationIds);

}
