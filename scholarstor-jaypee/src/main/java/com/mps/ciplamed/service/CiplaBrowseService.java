package com.mps.ciplamed.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.mps.book.model.Book;
import com.mps.book.model.BookVolumes;
import com.mps.book.model.Chapter;
import com.mps.book.model.Section;
import com.mps.cases.model.BookCase;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.Contributor;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Editor;
import com.mps.common.model.GenericArtifact;
import com.mps.common.model.ImageBank;
import com.mps.common.model.LabelValue;
import com.mps.common.model.RatingReview;
import com.mps.common.model.ReaderNotes;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.model.User;
import com.mps.common.webapp.util.S3Detail;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.mcq.model.MCQSubject;
import com.mps.video.model.Video;

public interface CiplaBrowseService {

	String getUserSpeciality(Long userId);

	List<GenericArtifact> getFeaturedArtifactsByPubCode(String publisherCode, String specialityGroup, Integer count, String useAWSS3,String category, String cloudfrontURL);

	List<GenericArtifact> getRecentArtifactsByPubCode(String publisherCode, String specialityGroup, Integer count, String useAWSS3,String category, String cloudfrontURL);
	List<GenericArtifact> getMostViewedArtifacts(String publisherCode, String specialityGroup, int numberOfRecords, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto);

	List<Book> getBookDetailsByIsbn(String isbn, String category);

	List<GenericArtifact> getMostViewedArtifactsByPubCode(String publisherCode, String specialityGroup, int count, String useAWSS3, String cloudfrontURL);

	List<Book> getMostViewedBooks(TopArtifactSearchDTO searchDTO);

	List<String> getAllBookSubjects(String category);

	List<Book> getCiplaBooksList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType);

	List<ArtifactCollection> getCiplaBookSeriesList(String category, String useAWSS3, String cloudFrontUrl);

	List<String> getAllCiplaJournalSubjects(String category);

	List<Journal> getCiplaJournalListByCategory(String category, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType);

	int getCiplaJournalListByCategoryCount(String category, String childCategory);

	int getCiplaBooksCount(String publisherCode, String category, String contentType, String childCategory);

	Book getBookDetails(SessionTrackingObject sto, String isbn, String publisherCode, String useAWSS3, String cloudFrontUrl);

	Map<String, String> getBookSettings(Long bookId);

	List<BookVolumes> getBookVolume(Long bookId);

	ArtifactCollection getCollectionDetailsByArtifactId(String artifactType, Long artifactId, String useAWSS3, String cloudfrontURL);

	List<Section> getBookSectionsByVolume(Long bookId, String bookContentType, Long volumeId);

	List<Section> getBookSections(Long bookId, String bookContentType);

	List<Society> getBookSociety(Long bookId);

	List<Contributor> getBookContributors(Long bookId);

	List<Chapter> getChaptersByVolume(Long bookId, Long volumeId, HttpServletRequest request);

	List<Chapter> getChapterList(Long bookId, HttpServletRequest request);

	List<Video> getVideosByBookAndVolumeId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long volumeId, HttpServletRequest request);

	List<Video> getVideosByBookId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, HttpServletRequest request);

	List<RatingReview> getReviewStatusDetails(long genericId, String reviewType, int startCount, int itemPerPage);

	int getRatingReviewCount(long bookId, String reviewType);

	List<Book> getRelatedBooksBySpecialty(Long bookId, String speciality, int limit, String useAWSS3, String cloudfrontURL);

	int getCiplaSeriesBooksCount(Long collectionId, String category);

	List<Book> getCiplaSeriesBooks(Long collectionId, String category, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String sortType);

	ArtifactCollection getCiplaCollectionDetailsById(Long collectionId, String useAWSS3, String cloudfrontURL);

	List<Video> getRecentVideos(String publisherCode, String category, int count, String useAWSS3, String cloudfrontURL);

	List<Video> getVideosByCount(String publisherCode, String category, int count, String useAWSS3, String cloudfrontURL);

	List<String> getAllVideoSubjects(String category);

	List<Video> getVideoList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String category, String childCategory, String contentType, String searchKey);

	List<Chapter> getChaptersBySection(Long bookId, Long sectionId, HttpServletRequest request);

	int getVideoCount(String publisherCode, String contentType, String category, String childCategory, String searchKey);

	List<Video> getMostViewedVideos(String publisherCode, int count, String category, String useAWSS3, String cloudfrontURL);

	List<Video> getRecentVideosByCategory(String publisherCode, int count, String useAWSS3, String cloudfrontURL, String contentType, String category, String childCategory);

	Chapter getChapterDetails(Long bookId, String chapterNo);

	List<ReaderNotes> getNotesList(Long genericId, Long userId);

	String getAnnotationList(Long chpaterId, Long userId, String annotationType);

	Chapter getChapterDetailsByPage(Long bookId, String pageNo);

	List<Contributor> getChapterContributors(Long chapterId);

	Video getVideoDetails(String isbn, Long videoId);

	String getVideoAuthors(Long videoId);

	List<Video> getRelatedVideos(String publisherCode, String isbn, Long videoId, int count, String category, String useAWSS3, String cloudfrontURL);

	List<Video> getCiplaMostViewedVideos(TopArtifactSearchDTO searchDTO, int numberOfRecords, String category);

	List<CountryDTO> getCountryDetail();

	User getUserByUsername(String username) throws UsernameNotFoundException;

	List<MCQSubject> getMCQSubjects(String category);

	List<SubjectCategoryData> getCiplaSubjectCategoriesForCase(String category);

	List<SubjectCategoryData> getSecondLevelSubjectCategories(boolean featured, String category);

	List<BookCase> getCasesList(String publisherCode, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, Long taxonomyId, String category);

	int getCiplaCasesCount(String publisherCode, Long taxonomyId, String category);

	Integer getCommonRatingDetails(Long artifactId, String artifactType);

	Integer getNewReleasesRatingDetails(Long artifactId, String artifactType);

	int getCiplaVideoAtlasCount(String publisherCode, String category, String contentType, String childCategory);
// 	SCHOLARSTOR-1350
	List<Book> getCiplaVideoAtlasList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType);

	List<Video> getVideosByBookAndSectionId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long sectionId, HttpServletRequest request);

	Integer getIsbnAccessCheck(String isbn, String category);

	String getCiplaSpecialityLogo(String speciality, String useAWSS3, String cloudFrontUrl);

	List<String> getAllCiplaBookSeriesSubjects(Long categoryId, String category);
// 	SCHOLARSTOR-1350
	List<Book> getCiplaSeriesBooksBrowse(Long collectionId, String category, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, Integer subjectId, String sortType);

	List<Book> getCiplaSeriesBooksBrowseCount(Long collectionId, String category, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, Integer subjectId);

	List<GenericArtifact> getFeaturedBookArtfactsByPubCode(String publisherCode, String specialityGroup, Integer count, String useAWSS3,String category, String cloudfrontURL);

	List<String> getAllCiplaVideoSubjects(String category, String ciplaSpeciality);

	int getVideoListCount(String publisherCode, String category, String childCategory, String contentType, String searchKey);

	Integer getCaseIsbnAccessCheck(String isbn, String category, long bookId);
	
	Integer getArticleAccessCheck(String articleDoi, String category);


	Integer getJournalAccessCheck(String jCode, String speciality);

	Journal getJournalDetailByCode(String jCode);

	List<LabelValue> fetchVolumeList(Long journalId);

	List<Issue> getIsueDetails(Long journalId, String volume);

	List<Article> fetchArticleList(Long journalId, String volume, String issue);

	List<Video> getJournalVideosDetail(Long issueId, String useAWSS3, String cloudfrontURL, S3Detail s3Detail);

	List<Editor> getAllEditors(String jCode);

	Video getRelatedJournalVideoDetails(String journalCode, Long videoId);
	
	List<ImageBank> getImageList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory);
	
	Integer getCiplaImagesCount(String publisherCode, String category, String contentType, String childCategory);

	List<String> getAllCiplaKewords(String category);
}
