package com.mps.common.dao;

import com.mps.common.model.CitationDTO;

public interface ICitationDao {
	public CitationDTO getArticleCitation(Long articleId);

	public CitationDTO getChapterCitation(Long chapterId);
}
