package com.mps.video.dao;

import java.util.List;

import com.mps.book.model.Book;
import com.mps.common.model.DownloadRules;
import com.mps.common.model.SessionTrackingObject;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.video.model.Video;

public interface VideoDAO {

	public long getVideoCount();

	public List<Video> getVideosByCount(String publisherCode, int count, SessionTrackingObject sto);

	List<Video> getVideoList(String publisherCode, int startCount, int itemPerPage, String category, String contentType, String searchKey, SessionTrackingObject sto);

	int getVideoCount(String publisherCode, String contentType, String category, String searchKey);

	List<Video> getVideosByBookId(Long bookId);

	Video getVideoDetails(String isbn, Long videoId);

	public List<Video> getRelatedVideos(String isbn, Long videoId, int count);

	List<Video> getVideoDetailsById(String videoId);

	List<Video> getRecentVideosByPubCode(String publisherCode, Integer count, SessionTrackingObject sto);

	List<Video> getVideosByBookAndVolumeId(Long bookId, Long volumeId);

	List<Video> getVideosByBookAndSectionId(Long bookId, Long sectionId);

	List<Book> getRelatedVideoAtlasBySpecialty(Long bookId, int limit);

	List<Video> getRecentVideosByCategory(String publisherCode, Integer count, String contentType, String category, SessionTrackingObject sto);

	void videoReport(Long videoId, String videoReport);

	List<Video> getVideoList(String publisherCode);
	
	List<Video> getCiplaRecentVideosByPubCode(String publisherCode,String category, Integer count);

	public List<Video> getCiplaVideosByCount(String publisherCode,String category, int count);
	
	List<Video> getCiplaVideoList(String publisherCode, int startCount, int itemPerPage, String category,String childCategory, String contentType, String searchKey);
	
	int getCiplaVideoCount(String publisherCode, String contentType, String category,String childCategory, String searchKey);

	List<Video> getCiplaVideoDetailsById(String videoId, String category);
	
	List<Video> getRecentCiplaVideosByCategory(String publisherCode, Integer count, String contentType, String category, String childCategory);
	
	public List<Video> getCiplaRelatedVideos(String isbn, Long videoId, int count,String category);

	public List<Video> getVideoDetails(List<TopArtifactSearchResult> mostViewedVideos);
	
	public Video getRelatedJournalVideoDetails(String journalCode, Long videoId);

	public List<Video> getMostViewedVideoDetails(String infoType, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto);

	public List<Video> getMostViewedCiplaVideoDetails(String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup);

	DownloadRules getDownloadRulesList(String publisherCode, long userId, String contentType, String userType);

	int getDownloadCount(String videoId, long userId, String userType, String contentType, String tableName, String downloadInterval);

	List<Video> getVideoListCount(String publisherCode, String category, String contentType, String searchKey, SessionTrackingObject sto);

	List<Video> getCiplaVideoListCount(String publisherCode, String category, String childCategory, String contentType, String searchKey);

	public Video getJournalVideoDetails(String jCode, Long videoId);
}
