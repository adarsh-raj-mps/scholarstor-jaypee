package com.mps.common.service.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.bo.ICitationBO;
import com.mps.common.dao.IAuthorDao;
import com.mps.common.dao.ICitationDao;
import com.mps.common.model.Author;
import com.mps.common.model.CitationDTO;
import com.mps.common.model.Contributor;
import com.mps.common.service.ICitationService;

@Service("iCitationService")
public class CitationServiceImpl implements ICitationService {
	private static final Logger log = LogManager.getLogger(CitationServiceImpl.class);

	@Autowired
	private ICitationDao iCitationDao;

	@Autowired
	private ICitationBO citationBO;

	@Autowired
	private IAuthorDao iAuthorDao;

	@Override
	public String generateArticleCitation(Long articleId, String format) {

		String myCitation = null;
		try {
			CitationDTO citationDTO = iCitationDao.getArticleCitation(articleId);
			List<Author> authors = iAuthorDao.getAuthors(articleId);
			citationDTO.setArtifactAuthor(authors);
			myCitation = citationBO.generateArticleCitation(citationDTO, format);
		} catch (Exception e) {
			log.error("CitationServiceImpl.generateArticleCitation() : " + e);
		}
		return myCitation;
	}

	@Override
	public String generateChapterCitation(Long chapterId, String format) {
		String myCitation = null;
		try {
			CitationDTO citationDTO = iCitationDao.getChapterCitation(chapterId);
			List<Author> authors = iAuthorDao.getChapterAuthors(chapterId);
			citationDTO.setArtifactAuthor(authors);

			List<Contributor> bookAuthors = iAuthorDao.getBookAuthors(citationDTO.getMainId());
			citationDTO.setMainContributors(bookAuthors);

			List<Contributor> bookEditors = iAuthorDao.getBookEditors(citationDTO.getMainId());
			citationDTO.setMainContributors(bookEditors);
			myCitation = citationBO.generateChapterCitation(citationDTO, format);
		} catch (Exception e) {
			log.error("CitationServiceImpl.generateChapterCitation() : " + e);
		}
		return myCitation;
	}

}
