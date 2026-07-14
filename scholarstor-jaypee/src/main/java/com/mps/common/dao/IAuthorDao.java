package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.Author;
import com.mps.common.model.AuthorDetails;
import com.mps.common.model.Contributor;

public interface IAuthorDao extends GenericDao<Author, Long> {

	List<Author> getAuthors(Long articleId);

	int getJournalAuthorCount(Long journalId);

	String getVideoAuthors(Long videoId);

	List<Author> getChapterAuthors(Long chapterId);

	List<Contributor> getBookAuthors(Long bookId);

	List<Contributor> getBookEditors(Long bookId);

	List<AuthorDetails> getAuthorDetailsById(Long issueId);//Schoalrstor-1446

}
