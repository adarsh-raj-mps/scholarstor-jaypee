package com.mps.common.bo;

import com.mps.common.model.CitationDTO;

public interface ICitationBO {
	String generateArticleCitation(CitationDTO citationDTO, String format);

	String generateChapterCitation(CitationDTO citationDTO, String format);
}