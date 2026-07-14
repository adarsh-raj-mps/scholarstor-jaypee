package com.mps.book.dao;

import java.util.List;

import com.mps.book.model.Book;
import com.mps.book.model.BookReview;
import com.mps.book.model.BookSettings;
import com.mps.book.model.BookVolumes;
import com.mps.common.model.Contributor;
import com.mps.common.model.ImageBank;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.video.model.Video;

public interface BookDao {

	long getPublishedBookCount();
// 	SCHOLARSTOR-1350
	List<Book> getAllBooks(String publisherCode, String category, String contentType, int startCount, int total, String sortByColumn, String childCategory, SessionTrackingObject sto, String sortType);

	int getBooksCount(String publisherCode, String category, String contentType, String childCategory, SessionTrackingObject sto);
// 	SCHOLARSTOR-1350
	List<Book> getSeriesBooks(Long collectionId, int startCount, int itemPerPage, String sortByColumn, SessionTrackingObject sto,  String sortType);

	int getSeriesBooksCount(Long collectionId, SessionTrackingObject sto);

	List<BookReview> getBookReviewList(String publisherCode, String reviewType, int startCount, int itemPerPage, String sortByColumn);

	int getBookReviewCount(String publisherCode, String reviewType);

	Book getBookDetails(SessionTrackingObject sto, String isbn, String publisherCode);

	List<BookSettings> getBookSettings(Long bookId);

	List<Contributor> getBookAuthors(Long bookId);

	List<Contributor> getBookEditors(Long bookId);

	List<Society> getBookSociety(Long bookId);

	List<Book> getRecentBookByPubCode(String publisherCode, boolean featured, Integer count, String catagoryName, SessionTrackingObject sto);

	List<Book> getBookByCollection(Long collectionId, Integer count);

	List<LabelValue> getBookBySubjectId(Long id);

	List<Book> getRelatedBooksBySpecialty(Long bookId, int limit, SessionTrackingObject sto);

	List<Book> getBookDetailsByIsbn(String isbn);

	List<BookVolumes> getBookVolumes(Long bookId);

	BookReview getBookReviewDetail(String publisherCode, String reviewType, String isbn);

	List<Book> getBookDetailsBySelectedContent(String selectedContent);

	List<Book> getRecentBookByPubCodeCIPLA(String publisherCode, String specialityGroup, boolean featured,String categoty, Integer count);
// 	SCHOLARSTOR-1350
	List<Book> getAllCiplaBooks(String publisherCode, String category, String contentType, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType);

	int getAllCiplaBooksCount(String publisherCode, String category, String contentType, String childCategory);

	List<Book> getRelatedCiplaBooksBySpecialty(Long bookId, String category, int limit);
// 	SCHOLARSTOR-1350
	List<Book> getCiplaSeriesBooks(Long collectionId, String category, int startCount, int itemPerPage, String sortByColumn, String sortType);

	int getCiplaSeriesBooksCount(Long collectionId, String category);

	List<Book> getCiplaBookDetailsByIsbn(String isbn, String category);

	List<Book> getCiplaBookDetailsBySpecility(String category);

	Integer getBookReviewRatingDetails(Long artifactId, String artifactType);

	int getCiplaVideoAtlasCount(String publisherCode, String category, String contentType, String childCategory);
// 	SCHOLARSTOR-1350	
	List<Book> getCiplaVideoAtlasList(String publisherCode, String category, String contentType, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType);

	Integer getIsbnAccessCheck(String isbn, String category);

	List<Book> getBookDetailsByBookId(List<TopArtifactSearchResult> mostViewedArtifacts);

	Integer getRelatedBooksRating(Long bookId, String contentType);

	List<Book> getMostViewedBookDetails(String infoType, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto);

	List<String> getIsbnNumber(String allBookIsbnList);

	List<Book> getMostViewedCiplaBookDetails(String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup);
// 	SCHOLARSTOR-1350
	List<Book> getSeriesBookBrowse(Long collectionId, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto, String sortType);

	List<Book> getBookDetailsByVideoId(List<Video> allVideoList);

	Integer getSubjectId(String category);
// 	SCHOLARSTOR-1350
	List<Book> getCiplaSeriesBooksBrowse(Long collectionId, String category, int startCount, int itemPerPage, String sortByColumn, Integer subjectId, String sortType);

	List<Book> getCiplaSeriesBooksBrowseCount(Long collectionId, String category, int startCount, int itemPerPage, String sortByColumn, Integer subjectId);

	List<Book> getSeriesBookBrowseCount(Long collectionId, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto);

	Integer getCaseIsbnAccessCheck(String isbn, String category, long bookId);
	
	Book getBookContributors(long bookId,String isbn);
	
	Book getChapterContributors(long chapterId,String isbn);
	
	Book getArticleContributors(long articleId,String isbn);

	List<ImageBank> getAllCiplaImages(String publisherCode, String category, String contentType, int startCount, int itemPerPage, String sortByColumn, String childCategory);

	Integer getAllCiplaImagesCount(String publisherCode, String category, String contentType, String childCategory);

	String getBookReview(long bookId); 
	//JAYPEE-1761
	String checkBookExist(String isbn); 
}
