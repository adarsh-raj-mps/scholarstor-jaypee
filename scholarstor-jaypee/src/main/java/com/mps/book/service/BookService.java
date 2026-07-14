package com.mps.book.service;

import java.util.List;
import java.util.Map;

import com.mps.book.model.Book;
import com.mps.book.model.BookReview;
import com.mps.book.model.BookVolumes;
import com.mps.book.model.Section;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.Contributor;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.TopArtifactSearchDTO;

public interface BookService {

	List<Book> getBooksList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int total, String sortByColumn, String childCategory, SessionTrackingObject sto, String sortType);

	int getBooksCount(String publisherCode, String category, String contentType, String childCategory, SessionTrackingObject sto);

	List<Book> getSeriesBooks(Long collectionId, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, SessionTrackingObject sto, String sortType);

	int getSeriesBooksCount(Long collectionId, SessionTrackingObject sto);

	List<ArtifactCollection> getBookSeriesList(String useAWSS3, String cloudFrontUrl, SessionTrackingObject sto);

	List<BookReview> getBookReviewList(String publisherCode, String reviewType, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String sortByColumn);

	int getBookReviewCount(String publisherCode, String reviewType);

	List<Book> getBookDetailsByIsbn(String isbn);

	List<Book> getMostViewedBooks(TopArtifactSearchDTO searchDTO);

	//	Map<String, Book> getBookMap(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl);

	Book getBookDetails(SessionTrackingObject sto, String isbn, String publisherCode, String useAWSS3, String cloudFrontUrl);

	Book getBookDetailsForReader(SessionTrackingObject sto, String isbn, String publisherCode, String useAWSS3, String cloudFrontUrl);

	Map<String, String> getBookSettings(Long bookId);

	List<Contributor> getBookContributors(Long bookId);

	List<Society> getBookSociety(Long bookId);

	List<Book> getRecentBookByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName, SessionTrackingObject sto);

	List<Book> getBookByCollection(Long collectionId, Integer count, String useAWSS3, String cloudfrontURL);

	List<LabelValue> getBookBySubjectId(Long id);

	List<String> getAllBookSubjects(String category, SessionTrackingObject sto);

	List<Section> getBookSections(Long bookId, String bookContentType);

	List<Section> getBookSectionsByVolume(Long bookId, String bookContentType, Long volumeId);

	List<Book> getRelatedBooksBySpecialty(Long bookId, int limit, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto);

	List<BookVolumes> getBookVolume(Long bookId);

	List<Book> getMostViewedBookByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL);

	BookReview getBookReviewDetail(String publisherCode, String reviewType, String isbn);

	List<Book> getRecentBookByPubCodeCIPLA(String publisherCode, String specialityGroup, boolean featured, Integer count, String useAWSS3, String category, String cloudfrontURL);

	List<Book> getBookDetailsBySelectedContent(String selectedContent);

	Integer getBookReviewRatingDetails(Long artifactId, String artifactType);

	public Integer getIsbnAccessCheck(String isbn, String category);

	Integer getRelatedBooksRating(Long bookId, String contentType);

	List<String> getAllBookSeriesSubjects(Long categoryId, SessionTrackingObject sto);

	List<Book> getSeriesBookBrowse(Long collectionId, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto, String sortType);

	List<Book> getSeriesBookBrowseCount(Long collectionId, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto);

	Integer getSubjectId(String category);

	public Integer getCaseIsbnAccessCheck(String isbn, String category, long bookId);
	

}
