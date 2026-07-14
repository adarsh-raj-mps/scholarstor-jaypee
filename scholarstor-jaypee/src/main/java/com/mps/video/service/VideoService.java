package com.mps.video.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.mps.book.model.Book;
import com.mps.common.model.DownloadRules;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.video.model.Video;

public interface VideoService {

	List<Video> getVideosByCount(String publisherCode, int count, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto);

	List<Video> getVideoList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String category, String contentType, String searchKey, SessionTrackingObject sto);

	int getVideoCount(String publisherCode, String contentType, String category, String searchKey);
//	SCHOLARSTOR-1350 
	List<Book> getVideoAtlasList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String sortByColumn, String sortType, SessionTrackingObject sto, String sortTypeAsc);

	int getVideoAtlasCount(String publisherCode, SessionTrackingObject sto);

	List<Video> getVideosByBookId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, HttpServletRequest request);

	Video getVideoDetails(String isbn, Long videoId);

	List<Video> getRelatedVideos(String publisherCode, String isbn, Long videoId, int count, String useAWSS3, String cloudfrontURL);

	String getVideoAuthors(Long videoId);

	List<Video> getRecentVideos(String publisherCode, int count, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto);

	List<Video> getVideosByBookAndVolumeId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long volumeId, HttpServletRequest request);

	List<Video> getMostViewedVideos(String publisherCode, int count, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto);

	List<Video> getVideosByBookAndSectionId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long sectionId, HttpServletRequest request);

	List<Book> getRelatedVideoAtlasList(Long bookId, int count, String publisherCode, String useAWSS3, String cloudfrontURL);

	List<Video> getRecentVideosByCategory(String publisherCode, int count, String useAWSS3, String cloudfrontURL, String contentType, String category, SessionTrackingObject sto);

	void videoReport(Long videoId, String videoReport);

	List<String> getAllVideoSubjects(String category, SessionTrackingObject sto);

	List<Video> getVideoDetailsById(String id);

	List<Book> getMostViewedVideoAtlasByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL);

	List<Video> getMostViewedVideos(TopArtifactSearchDTO searchDTO, int numberOfRecords);
	
	List<Video> getVideoList(String publisherCode);

	DownloadRules getDownloadrulesDetails(String publisherCode, long userId, String contentType, String userType);

	int getDownloadCount(String videoId, long userId, String userType, String contentType, String tableName, String downloadInterval);

	Long getInstituteId(Long userId);

	int getVideoListCount(String publisherCode, String category, String contentType, String searchKey, SessionTrackingObject sto);

	Video getJournalVideoDetails(String jCode, Long videoId);
}
