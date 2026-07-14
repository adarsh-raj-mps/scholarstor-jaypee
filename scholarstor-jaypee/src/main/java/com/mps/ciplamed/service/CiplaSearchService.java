package com.mps.ciplamed.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.mps.book.model.Book;
import com.mps.book.model.Chapter;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.UserSavedSearch;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.video.model.Video;

public interface CiplaSearchService {

	List<Video> getVideoDetailsById(String id, String category);

	List<Article> getArticleByArticleId(String articledoi);

	SearchResultResponse getSearchResult(HttpServletRequest request, SearchDTO searchDTO, String publisherCode, String useAWSS3, String cloudFrontUrl);

	List<Chapter> getChapterByChapterDOI(String doi, String category);

	List<Journal> getJournalDetailsByJournalCodes(String commaSeparatedJournalCodes, String category);

	List<Book> getBookDetailsByIsbn(String isbn, String category);

	int userSavedSearch(UserSavedSearch userSaveSearch);

	String getParentJournalCode(String journalCode);

	Journal getJournalDetailByCode(String jCode, String... pubType);

	List<Article> getFeaturedArticles(int i);

	Issue getArticleVolumeNoIssueNo(Long journalId, String articleDoi);

	HighlightedFigure getHighlightedFigure(String articleDoi);

	List<Book> getCiplaBookDetailsBySpecility(String speciality);

	Issue getIssueDetailByJournalVolumeIssue(Long journalId, String volNumber, String issueNumber);

	Map<String, String> getJournalSettings(Long journalId);

	Issue getLatestVolumeIssue(Long journalId);

	String getIssueCoverPage(Long issueId);

	List<SubjectCategoryData> getSecondLevelSubjectCategories(boolean featured);

}
