package com.mps.common.service;

public interface ICitationService {

	String generateArticleCitation(Long articleId, String format);

	String generateChapterCitation(Long chapterId, String format);

}
