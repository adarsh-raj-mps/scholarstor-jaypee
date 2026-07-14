package com.mps.video.service.impl;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.book.dao.BookDao;
import com.mps.book.model.Book;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.dao.IAuthorDao;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.model.DownloadRules;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.service.webservice.TopArtifactSearchService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.video.dao.VideoDAO;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;
import com.mps.video.util.VideoResourceUtil;

@Service("videoService")
public class VideoServiceImpl implements VideoService {

	private static final Logger log = LogManager.getLogger(VideoServiceImpl.class);

	@Value("${publisher.code}")
	private String pubCode;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Value("${home.page.url}")
	private String staticUrl;

	@Autowired
	private MemcacheClientImpl memcacheClient;

	@Autowired
	private TopArtifactSearchService topArtifactSearchService;

	@Autowired
	private VideoDAO videoDAO;

	@Autowired
	private BookDao bookDAO;

	@Autowired
	private IAuthorDao iAuthorDao;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Autowired
	private InstituteDAO insDao;

	@Override
	public List<Video> getVideosByCount(String publisherCode, int count, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto) {
		List<Video> videos = null;
		try {
			videos = videoDAO.getVideosByCount(publisherCode, count, sto);

			videos.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
			});

		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getVideosByCount() : " + e.getMessage());
		}
		return videos;
	}

	@Override
	public List<Video> getVideoList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String category, String contentType, String searchKey, SessionTrackingObject sto) {
		List<Video> videos = null;
		try {
			videos = videoDAO.getVideoList(publisherCode, startCount, itemPerPage, category, contentType, searchKey, sto);

			videos.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setBookTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getBookTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				if (StringUtils.isNotBlank(video.getBookContributors())) {
					video.setBookContributors(ScholarStorUtilities.abbreviateStringByCharacters(video.getBookContributors(), 25, ' ', ' ', Constants.ELLIPSIS));
				}
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {

					if(contentType!=null && contentType.equalsIgnoreCase(Constants.ALERT_TYPE_JOURNAL)) {
						video.setThumbnailName(VideoResourceUtil.getJournalVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
					}else {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
					
				}
			});

		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getVideos() : " + e.getMessage());
		}
		return videos;
	}

	@Override
	public int getVideoCount(String publisherCode, String contentType, String category, String searchKey) {
		return videoDAO.getVideoCount(publisherCode, contentType, category, searchKey);
	}

	@Override
	public List<Book> getVideoAtlasList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String sortByColumn, String sortType, SessionTrackingObject sto, String sortTypeAsc) {
//	 	SCHOLARSTOR-1350 
		List<Book> bookList = bookDAO.getAllBooks(publisherCode, "all", Constants.INFO_TYPE_VIDEOATLAS, startCount, itemPerPage, sortByColumn, "all", sto, sortType);

		bookList.stream().forEach(book -> {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookLogo())) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
			}
		});

		return bookList;
	}

	@Override
	public int getVideoAtlasCount(String publisherCode, SessionTrackingObject sto) {
		return bookDAO.getBooksCount(publisherCode, "all", Constants.INFO_TYPE_VIDEOATLAS, "all", sto);
	}

	@Override
	public List<Video> getVideosByBookId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, HttpServletRequest request) {
		List<Video> videoList = null;
		try {
			videoList = videoDAO.getVideosByBookId(bookId);

			String strategyType = (String) request.getAttribute("strategyType");

			videoList.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
				if ("Subscribed".equals(strategyType) || "Open".equals(strategyType) || "Free".equals(strategyType)) {
					video.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}
			});

		} catch (Exception e) {
			log.error("Class VideoServiceImpl : getVideosByBookId()" + e.getMessage());
		}
		return videoList;
	}

	@Override
	public Video getVideoDetails(String isbn, Long videoId) {
		return videoDAO.getVideoDetails(isbn, videoId);
	}


	@Override
	public Video getJournalVideoDetails(String jCode, Long videoId) {
		return videoDAO.getJournalVideoDetails(jCode, videoId);
	}
	
	@Override
	public String getVideoAuthors(Long videoId) {
		return iAuthorDao.getVideoAuthors(videoId);
	}

	@Override
	public List<Video> getRelatedVideos(String publisherCode, String isbn, Long videoId, int count, String useAWSS3, String cloudfrontURL) {
		List<Video> videos = null;
		try {
			videos = videoDAO.getRelatedVideos(isbn, videoId, count);

			videos.stream().forEach(video -> {
				video.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
			});

		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getRelatedVideos() : " + e.getMessage());
		}
		return videos;

	}

	@Override
	public List<Video> getRecentVideos(String publisherCode, int count, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto) {
		List<Video> videos = null;
		try {
			videos = videoDAO.getRecentVideosByPubCode(publisherCode, count, sto);

			videos.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
			});

		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getRelatedVideos() : " + e.getMessage());
		}
		return videos;

	}

	@Override
	public List<Video> getVideosByBookAndVolumeId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long volumeId, HttpServletRequest request) {

		List<Video> videoList = null;
		try {
			videoList = videoDAO.getVideosByBookAndVolumeId(bookId, volumeId);

			String strategyType = (String) request.getAttribute("strategyType");

			videoList.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
				if ("Subscribed".equals(strategyType) || "Open".equals(strategyType) || "Free".equals(strategyType)) {
					video.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}
			});

		} catch (Exception e) {
			log.error("Class VideoServiceImpl : getVideosByBookAndVolumeId()" + e.getMessage());
		}
		return videoList;

	}

	@Override
	public List<Video> getMostViewedVideos(String publisherCode, int count, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto) {
		List<Video> videos = null;
		try {
			videos = getMostlyViewedVideos(count, sto);

			videos.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
			});

		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getMostViewedVideos() : " + e.getMessage());
		}
		return videos;

	}

	@Override
	public List<Video> getVideosByBookAndSectionId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long sectionId, HttpServletRequest request) {
		List<Video> videoList = null;
		try {
			videoList = videoDAO.getVideosByBookAndSectionId(bookId, sectionId);

			String strategyType = (String) request.getAttribute("strategyType");

			videoList.stream().forEach(video -> {
				video.setPublisherCode(publisherCode);
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));

				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
				if ("Subscribed".equals(strategyType) || "Open".equals(strategyType) || "Free".equals(strategyType)) {
					video.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}
			});

		} catch (Exception e) {
			log.error("Class VideoServiceImpl : getVideosByBookAndVolumeId()" + e.getMessage());
		}
		return videoList;

	}

	@Override
	public List<Book> getRelatedVideoAtlasList(Long bookId, int limit, String publisherCode, String useAWSS3, String cloudfrontURL) {
		List<Book> bookList = videoDAO.getRelatedVideoAtlasBySpecialty(bookId, limit);
		bookList = bookList.stream().filter(ScholarStorUtilities.distinctByKey(book -> book.getBookId())).collect(Collectors.toList());

		bookList.stream().forEach(book -> {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookLogo())) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
			}
		});

		return bookList;
	}

	@Override
	public List<Video> getRecentVideosByCategory(String publisherCode, int count, String useAWSS3, String cloudfrontURL, String contentType, String category, SessionTrackingObject sto) {
		List<Video> videos = null;
		try {
			videos = videoDAO.getRecentVideosByCategory(publisherCode, count, contentType, category, sto);

			videos.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}
			});

		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getRelatedVideos() : " + e.getMessage());
		}
		return videos;

	}

	@Override
	public void videoReport(Long videoId, String videoReport) {
		try {
			videoDAO.videoReport(videoId, videoReport);
		} catch (Exception e) {
			log.error("Class VideosServiceImpl: videoReport() : " + e.getMessage());
		}

	}

	@Override
	public List<String> getAllVideoSubjects(String category, SessionTrackingObject sto) {
		try {
			return iSubjectCategoryDAO.getAllVideoSubjects(category, sto);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<Video> getVideoDetailsById(String id) {
		List<Video> videos = null;
		try {
			StringBuffer articleOnlyDois = new StringBuffer();
			String[] article = id.split(",");

			for (String s : article) {

				String[] type = s.split("type:");
				if (type[1].equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					articleOnlyDois.append(type[0]);
					articleOnlyDois.append(",");
				}

			}
			videos = videoDAO.getVideoDetailsById(articleOnlyDois.toString());
		} catch (Exception e) {
			log.error("Class: ContentBrowseServiceImpl   Method: getbookDeatil() " + e);

		}
		return videos;
	}

	@Override
	public List<Book> getMostViewedVideoAtlasByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL) {
		TopArtifactSearchDTO topArtifactSearchDTO = new TopArtifactSearchDTO();

		topArtifactSearchDTO.setUrl(piwikUrl);
		topArtifactSearchDTO.setAuthToken(piwikAuthToken);
		topArtifactSearchDTO.setSiteId(piwikSiteId);
		topArtifactSearchDTO.setModuleName(Constants.SEARCH_MODULE_API);
		topArtifactSearchDTO.setMethodName(Constants.SEARCH_METHOD_URL);
		StringBuilder segmentString = new StringBuilder("pageUrl=@");
		segmentString.append("/video");
		topArtifactSearchDTO.setSearchSegment(segmentString.toString());
		topArtifactSearchDTO.setResponseFormat(Constants.JSON);
		topArtifactSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
		topArtifactSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
		topArtifactSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
		topArtifactSearchDTO.setRecordCount("20");
		List<Video> topArticles = getMostViewedVideos(topArtifactSearchDTO, Integer.parseInt(Constants.SEARCH_END_COUNT_FIVE));

		List<Book> topVideoAtlas = null;
		if (CollectionUtils.isNotEmpty(topArticles)) {
			topVideoAtlas = bookDAO.getBookDetailsByIsbn(topArticles.stream().map(Video::getIsbn).collect(Collectors.joining(",")));
		}
		if (CollectionUtils.isNotEmpty(topVideoAtlas)) {
			topVideoAtlas.stream().forEach(book -> {
				book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
				if (StringUtils.isNotBlank(book.getBookLogo())) {
					book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
				}
			});
		}
		return topVideoAtlas;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Video> getMostViewedVideos(TopArtifactSearchDTO searchDTO, int numberOfRecords) {

		List<Video> mostViewedList = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("TopVideos", String.valueOf(searchDTO.hashCode()));
			mostViewedList = (List<Video>) memcacheClient.get(cacheKey);

			if (mostViewedList == null) {
				try {
					List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getSearchResults(searchDTO);
					String topArticleDois = ScholarStorUtilities.convertToVideoList(mostViewedArticle);

					if (topArticleDois != null && !topArticleDois.isEmpty()) {
						mostViewedList = videoDAO.getVideoDetailsById(topArticleDois);
						if (mostViewedList != null && !mostViewedList.isEmpty()) {
							if (mostViewedList.size() < numberOfRecords) {
								for (Video video : mostViewedList) {
									video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
								}
							} else {
								int count = 0;
								Iterator<Video> itr = mostViewedList.iterator();
								while (itr.hasNext()) {
									Video video = itr.next();
									if (count < numberOfRecords) {
										video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
										count++;
									} else {
										itr.remove();
									}
								}
							}
							memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, mostViewedList);
						}
					}
				} catch (Exception e) {
					log.error("Class: VideoServiceImpl   Method: getMostViewed() " + e);
				}
			}
		} else {
			try {
				List<TopArtifactSearchResult> mostViewedVideos = topArtifactSearchService.getSearchResults(searchDTO);
				String topVideoDois = ScholarStorUtilities.convertToVideoList(mostViewedVideos);

				if (topVideoDois != null && !topVideoDois.isEmpty()) {
					mostViewedList = videoDAO.getVideoDetailsById(topVideoDois);
					if (mostViewedList != null && !mostViewedList.isEmpty()) {
						if (mostViewedList.size() < numberOfRecords) {
							for (Video video : mostViewedList) {
								video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
							}
						} else {
							int count = 0;
							Iterator<Video> itr = mostViewedList.iterator();
							while (itr.hasNext()) {
								Video video = itr.next();
								if (count < numberOfRecords) {
									video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
									count++;
								} else {
									itr.remove();
								}
							}
						}
					}
				}
			} catch (Exception e) {
				log.error("Class: VideoServiceImpl   Method: getMostViewed() " + e);
			}
		}

		return mostViewedList;
	}

	@Override
	public List<Video> getVideoList(String publisherCode) {
		List<Video> videos = null;
		try {
			videos = videoDAO.getVideoList(publisherCode);
		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getRelatedVideos() : " + e.getMessage());
		}
		return videos;

	}

	@SuppressWarnings("unchecked")
	private List<Video> getMostlyViewedVideos(int numberOfRecords, SessionTrackingObject sto) {

		List<Video> mostViewedList = null;
		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("mostViewedVideos", "mostViewedVideos");
			mostViewedList = (List<Video>) memcacheClient.get(cacheKey);
		try {
			if(mostViewedList == null ) {
			List<String> monthList = getFullYearTableList();
			List<TopArtifactSearchResult> mostViewedVideos = topArtifactSearchService.getMostViewedSearchResults(numberOfRecords, Constants.INFO_TYPE_VIDEO, null, monthList, sto);
			List<TopArtifactSearchResult> topCountMostViewedVideos = mostViewedVideos.stream().sorted(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed()).limit(numberOfRecords).collect(Collectors.toList());
			mostViewedList = videoDAO.getVideoDetails(topCountMostViewedVideos);
			if (mostViewedList != null && !mostViewedList.isEmpty()) {
				if (mostViewedList.size() < numberOfRecords) {
					for (Video video : mostViewedList) {
						video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
					}
				} else {
					int count = 0;
					Iterator<Video> itr = mostViewedList.iterator();
					while (itr.hasNext()) {
						Video video = itr.next();
						if (count < numberOfRecords) {
							video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
							count++;
						} else {
							itr.remove();
						}
					}
				}
				memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, mostViewedList);
			}
		}
		} catch (Exception e) {
			log.error("Class: VideoServiceImpl   Method: getMostViewed() " + e);
		}
		}else {
			List<String> monthList = getFullYearTableList();
			List<TopArtifactSearchResult> mostViewedVideos = topArtifactSearchService.getMostViewedSearchResults(numberOfRecords, Constants.INFO_TYPE_VIDEO, null, monthList, sto);
			List<TopArtifactSearchResult> topCountMostViewedVideos = mostViewedVideos.stream().sorted(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed()).limit(numberOfRecords).collect(Collectors.toList());
			mostViewedList = videoDAO.getVideoDetails(topCountMostViewedVideos);
			if (mostViewedList != null && !mostViewedList.isEmpty()) {
				if (mostViewedList.size() < numberOfRecords) {
					for (Video video : mostViewedList) {
						video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
					}
				} else {
					int count = 0;
					Iterator<Video> itr = mostViewedList.iterator();
					while (itr.hasNext()) {
						Video video = itr.next();
						if (count < numberOfRecords) {
							video.setDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(video.getDescription()), Constants.TEXT_LENGTH_60));
							count++;
						} else {
							itr.remove();
						}
					}
				}
			}
		}
		return mostViewedList;
	}

	private List<String> getFullYearTableList() {
		List<String> listOfMonths = new ArrayList<String>();
		try {
			LocalDate currentDate = LocalDate.now();
			int month = currentDate.getMonthValue();
			String currentMonth = (month < 10 ? "0" : "") + month;
			int year = currentDate.getYear();
			SimpleDateFormat monthDate = new SimpleDateFormat("MM_yyyy");
			Calendar cal = Calendar.getInstance();
			cal.setTime(monthDate.parse(month + "_" + year));
			for (int i = 1; i <= 3; i++) {
				String month_name1 = monthDate.format(cal.getTime());
				listOfMonths.add(month_name1);
				cal.add(Calendar.MONTH, -1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return listOfMonths;
	}

	@Override
	public DownloadRules getDownloadrulesDetails(String publisherCode, long userId, String contentType, String userType) {
		DownloadRules downloadRules = null;
		try {
			downloadRules = videoDAO.getDownloadRulesList(publisherCode, userId, contentType, userType);

		} catch (Exception e) {
			log.error("Class VideosServiceImpl: getVideos() : " + e.getMessage());
		}
		return downloadRules;
	}

	@Override
	public int getDownloadCount(String videoId, long userId, String userType, String contentType, String tableName, String downloadInterval) {
		return videoDAO.getDownloadCount(videoId, userId, userType, contentType, tableName, downloadInterval);
	}

	@Override
	public Long getInstituteId(Long userId) {
		try {
			return insDao.getSiteIdByInstituteAdmin(userId);
		} catch (Exception e) {
			log.error("getInstituteId() Exception ---> : " + e);
		}
		return null;

	}

	@Override
	public int getVideoListCount(String publisherCode, String category, String contentType, String searchKey, SessionTrackingObject sto) {
		return videoDAO.getVideoListCount(publisherCode, category, contentType, searchKey, sto).size();

	}
}
