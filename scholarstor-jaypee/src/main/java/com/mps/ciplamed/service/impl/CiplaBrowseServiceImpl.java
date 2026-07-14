package com.mps.ciplamed.service.impl;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.mps.book.dao.BookDao;
import com.mps.book.dao.ChapterDAO;
import com.mps.book.dao.SectionDAO;
import com.mps.book.model.Book;
import com.mps.book.model.BookSettings;
import com.mps.book.model.BookVolumes;
import com.mps.book.model.Chapter;
import com.mps.book.model.Section;
import com.mps.book.service.BookService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.cases.dao.CaseDao;
import com.mps.cases.model.BookCase;
import com.mps.ciplamed.dao.SpecialityDAO;
import com.mps.ciplamed.model.Speciality;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.dao.CollectionDAO;
import com.mps.common.dao.IAuthorDao;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.ICountryDAO;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.dao.RatingReviewDAO;
import com.mps.common.dao.ReaderAnnotationDAO;
import com.mps.common.dao.ReaderNotesDAO;
import com.mps.common.dao.UserDao;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.Contributor;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Editor;
import com.mps.common.model.GenericArtifact;
import com.mps.common.model.ImageBank;
import com.mps.common.model.LabelValue;
import com.mps.common.model.RatingReview;
import com.mps.common.model.ReaderAnnotation;
import com.mps.common.model.ReaderNotes;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.model.User;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.service.webservice.TopArtifactSearchService;
import com.mps.common.service.webservice.impl.JsonTransformer;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.S3Detail;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.journal.service.JournalService;
import com.mps.mcq.dao.MCQDao;
import com.mps.mcq.model.MCQSubject;
import com.mps.video.dao.VideoDAO;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;
import com.mps.video.util.VideoResourceUtil;

@Service("ciplaBrowseService")
public class CiplaBrowseServiceImpl implements CiplaBrowseService {

	private static final Logger log = LogManager.getLogger(CiplaBrowseServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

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
	private IBrowseDao iBrowseDao;

	@Autowired
	private ChapterDAO chapterDao;

	@Autowired
	private JournalDao journalDao;

	@Autowired
	private BookDao bookDao;

	@Autowired
	private CaseDao caseDAO;

	@Autowired
	private TopArtifactSearchService topArtifactSearchService;

	@Autowired
	private JournalService journalService;

	@Autowired
	private BookService bookService;

	@Autowired
	private VideoService videoService;

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Autowired
	private VideoDAO videoDao;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Autowired
	private CollectionDAO collectionDAO;
	@Autowired
	private SectionDAO sectionDAO;
	@Autowired
	private RatingReviewDAO ratingReviewDAO;
	@Autowired
	ReaderNotesDAO readerNotesDAO;

	@Autowired
	ReaderAnnotationDAO readerAnnotationDAO;

	@Autowired
	private IAuthorDao iAuthorDao;
	@Autowired
	private ICountryDAO countryDAO;
	@Autowired
	private UserDao userDao;
	@Autowired
	private MCQDao mcqDAO;

	@Autowired
	private SpecialityDAO specialityDAO;
	
	@Autowired
	private ContentBrowseService contentBrowseService;

	@Override
	public String getUserSpeciality(Long userId) {
		return iBrowseDao.getUserSpeciality(userId);
	}

	@Override
	public List<GenericArtifact> getFeaturedArtifactsByPubCode(String publisherCode, String specialityGroup, Integer count, String useAWSS3,String category, String cloudfrontURL) {
		List<GenericArtifact> featuredArtifactList = new ArrayList<>();
		List<GenericArtifact> finalFeaturedArtifactList = new ArrayList<>();

		try {

			List<Journal> recentJournals = journalService.getRecentJournalByPubCodeCIPLA(publisherCode, specialityGroup, true, count, useAWSS3,category, cloudfrontURL);
			int featuredJournalCount = recentJournals.size();
			int createdJournalCountExceptFJournal= 12-featuredJournalCount;
			if(createdJournalCountExceptFJournal>0) {
				List<Journal> recentcreatedJournals = journalService.getRecentJournalByPubCodeCIPLA(publisherCode, specialityGroup, false, createdJournalCountExceptFJournal, useAWSS3,category, cloudfrontURL);
				recentcreatedJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> featuredArtifactList));
				recentJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> featuredArtifactList));
			}else {
				recentJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> featuredArtifactList));
			}
			if (count != 0) {
				finalFeaturedArtifactList = featuredArtifactList.stream().limit(count).collect(Collectors.toList());
			} else {
				finalFeaturedArtifactList = featuredArtifactList;
			}

			Set<GenericArtifact> hashSet = new LinkedHashSet(finalFeaturedArtifactList);
	        finalFeaturedArtifactList = new ArrayList(hashSet);
			
		} catch (Exception e) {
			log.error("CiplaBrowseServiceImpl.getRecentArtifactsByPubCode() : " + e);
		}
		return finalFeaturedArtifactList;
	}

	/*New Release Books*/
	@Override
	public List<GenericArtifact> getFeaturedBookArtfactsByPubCode(String publisherCode, String specialityGroup, Integer count, String useAWSS3,String categoryName, String cloudfrontURL) {
		List<GenericArtifact> featuredArtifactList = new ArrayList<>();
		List<GenericArtifact> finalFeaturedArtifactList = new ArrayList<>();
		try {
			List<Book> recentBooks = bookService.getRecentBookByPubCodeCIPLA(publisherCode, specialityGroup, true, count, useAWSS3,categoryName, cloudfrontURL);
			int featuredBookCount = recentBooks.size();
			int createdBookCountExceptFBook= 12-featuredBookCount;
			if(createdBookCountExceptFBook >0) {
			List<Book> recentCreatedBooks =bookService.getRecentBookByPubCodeCIPLA(publisherCode, specialityGroup, false, createdBookCountExceptFBook, useAWSS3,categoryName, cloudfrontURL);
			recentBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> featuredArtifactList));
			recentCreatedBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(()->featuredArtifactList));
			}else {
				recentBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> featuredArtifactList));
			}
			if (count != 0) {
				finalFeaturedArtifactList = featuredArtifactList.stream().limit(count).collect(Collectors.toList());
			} else {
				finalFeaturedArtifactList = featuredArtifactList;
			}
			Set<GenericArtifact> hashSet = new LinkedHashSet(finalFeaturedArtifactList);
			finalFeaturedArtifactList = new ArrayList(hashSet);
		} catch (Exception e) {
			log.error("CiplaBrowseServiceImpl.getFeaturedBookArtfactsByPubCode() : " + e);
		}
		return finalFeaturedArtifactList;
	}

	@Override
	public List<GenericArtifact> getRecentArtifactsByPubCode(String publisherCode, String specialityGroup, Integer count, String useAWSS3, String category, String cloudfrontURL) {
		List<GenericArtifact> recentArtifactList = new ArrayList<>();
		List<GenericArtifact> finalRecentArtifactList = new ArrayList<>();
		try {
			List<Journal> recentJournals = journalService.getRecentJournalByPubCodeCIPLA(publisherCode, specialityGroup, false, count, useAWSS3,category, cloudfrontURL);
			recentJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));

			List<Book> recentBooks = bookService.getRecentBookByPubCodeCIPLA(publisherCode, specialityGroup, false, count, useAWSS3,category, cloudfrontURL);
			recentBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			count = recentJournals.size();
			if (count != 0) {
				finalRecentArtifactList = recentArtifactList.stream().limit(count).collect(Collectors.toList());
			} else {
				finalRecentArtifactList = recentArtifactList;
			}

		} catch (Exception e) {
			log.error("CiplaCiplaBrowseServiceImpl.getRecentArtifactsByPubCode() : " + e);
		}
		return finalRecentArtifactList;
	}

	@Override
	public List<GenericArtifact> getMostViewedArtifactsByPubCode(String publisherCode, String specialityGroup, int count, String useAWSS3, String cloudfrontURL) {
		List<GenericArtifact> recentArtifactList = new ArrayList<>();
		List<GenericArtifact> finalRecentArtifactList = new ArrayList<>();
		try {
			List<Journal> mostViewedJournals = journalService.getMostViewedJournalByPubCode(publisherCode, count, useAWSS3, cloudfrontURL);
			if (CollectionUtils.isNotEmpty(mostViewedJournals)) {
				mostViewedJournals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			List<Book> mostViewedBooks = bookService.getMostViewedBookByPubCode(publisherCode, count, useAWSS3, cloudfrontURL);
			if (CollectionUtils.isNotEmpty(mostViewedBooks)) {
				mostViewedBooks.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			List<Book> mostViewedAtlas = videoService.getMostViewedVideoAtlasByPubCode(publisherCode, count, useAWSS3, cloudfrontURL);
			if (CollectionUtils.isNotEmpty(mostViewedAtlas)) {
				mostViewedAtlas.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			if (count != 0) {
				finalRecentArtifactList = recentArtifactList.stream().limit(count).collect(Collectors.toList());
			} else {
				finalRecentArtifactList = recentArtifactList;
			}

		} catch (Exception e) {
			log.error("CiplaBrowseServiceImpl.getRecentArtifactsByPubCode() : " + e);
		}
		return finalRecentArtifactList;

	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Book> getMostViewedBooks(TopArtifactSearchDTO searchDTO) {

		List<Book> mostViewedList = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("TopFiveArticles", String.valueOf(searchDTO.hashCode()));
			mostViewedList = (List<Book>) memcacheClient.get(cacheKey);

			if (mostViewedList == null) {
				try {
					List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getSearchResults(searchDTO);
					String topArticleDois = ScholarStorUtilities.convertToBookList(mostViewedArticle);

					if (topArticleDois != null && !topArticleDois.isEmpty()) {
						mostViewedList = bookDao.getBookDetailsByIsbn(topArticleDois);
						if (mostViewedList != null && !mostViewedList.isEmpty()) {
							if (mostViewedList.size() < 5) {
								for (Book book : mostViewedList) {
									book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
								}
							} else {
								int count = 0;
								Iterator<Book> itr = mostViewedList.iterator();
								while (itr.hasNext()) {
									Book book = itr.next();
									if (count < 5) {
										book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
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
					log.error("Class: ContentCiplaBrowseServiceImpl   Method: getMostViewed() " + e);
				}
			}
		} else {
			try {
				List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getSearchResults(searchDTO);
				String topArticleDois = ScholarStorUtilities.convertToBookList(mostViewedArticle);

				if (topArticleDois != null && !topArticleDois.isEmpty()) {
					mostViewedList = bookDao.getBookDetailsByIsbn(topArticleDois);
					if (mostViewedList != null && !mostViewedList.isEmpty()) {
						if (mostViewedList.size() < 5) {
							for (Book book : mostViewedList) {
								book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
							}
						} else {
							int count = 0;
							Iterator<Book> itr = mostViewedList.iterator();
							while (itr.hasNext()) {
								Book book = itr.next();
								if (count < 5) {
									book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
									count++;
								} else {
									itr.remove();
								}
							}
						}
					}
				}
			} catch (Exception e) {
				log.error("Class: ContentCiplaBrowseServiceImpl   Method: getMostViewed() " + e);
			}
		}

		return mostViewedList;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Video> getCiplaMostViewedVideos(TopArtifactSearchDTO searchDTO, int numberOfRecords, String category) {

		List<Video> mostViewedList = null;

		if (cacheEnabled) {
			String cacheKey = CacheUtil.createCacheKey("TopFiveArticles", String.valueOf(searchDTO.hashCode()));
			mostViewedList = (List<Video>) memcacheClient.get(cacheKey);

			if (mostViewedList == null) {
				try {
					List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getSearchResults(searchDTO);
					String topArticleDois = ScholarStorUtilities.convertToVideoList(mostViewedArticle);

					if (topArticleDois != null && !topArticleDois.isEmpty()) {
						mostViewedList = videoDao.getCiplaVideoDetailsById(topArticleDois, category);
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
					log.error("Class: ContentCiplaBrowseServiceImpl   Method: getMostViewed() " + e);
				}
			}
		} else {
			try {
				List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getSearchResults(searchDTO);
				String topArticleDois = ScholarStorUtilities.convertToVideoList(mostViewedArticle);

				if (topArticleDois != null && !topArticleDois.isEmpty()) {
					mostViewedList = videoDao.getCiplaVideoDetailsById(topArticleDois, category);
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
				log.error("Class: ContentCiplaBrowseServiceImpl   Method: getMostViewed() " + e);
			}
		}

		return mostViewedList;
	}					
	@Override																																																																			
	public List<GenericArtifact> getMostViewedArtifacts(String publisherCode, String specialityGroup, int numberOfRecords, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto) {
		Set<GenericArtifact> recentArtifactList = new HashSet<>();
		List<GenericArtifact> finalFeaturedArtifactList = new ArrayList<>();

		List<Book> bookList = new ArrayList<>();
		List<Journal> journalList = new ArrayList<>();
		List<Book> topVideoAtlas = new ArrayList<>();
		try {
			List<String> prevTwelveMonths = getFullYearTableList();
			List<TopArtifactSearchResult> mostViewedArtifacts = topArtifactSearchService.getMostViewedCiplaSearchResults(numberOfRecords, Constants.INFO_TYPE_BOOK, null, prevTwelveMonths, specialityGroup);
			List<TopArtifactSearchResult> topCountMostVisitedArtifact = mostViewedArtifacts.stream().sorted(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed()).limit(numberOfRecords).collect(Collectors.toList());
			if (CollectionUtils.isNotEmpty(topCountMostVisitedArtifact)) {
				bookList = bookDao.getBookDetailsByBookId(topCountMostVisitedArtifact);
				journalList = journalDao.getJournalDetailsByDoiCodes(topCountMostVisitedArtifact, sto);

				if (bookList != null && !bookList.isEmpty()) {
					if (bookList.size() < numberOfRecords) {
						for (Book book : bookList) {
							if (StringUtils.isNotBlank(book.getBookLogo())) {
								book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
							}
							book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
						}
					} else {
						int count = 0;
						Iterator<Book> itr = bookList.iterator();
						while (itr.hasNext()) {
							Book book = itr.next();
								book.setBookDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(book.getBookDescription()), Constants.TEXT_LENGTH_60));
								if (StringUtils.isNotBlank(book.getBookLogo())) {
									book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
								}
							}
						}
					}
				}

			if (CollectionUtils.isNotEmpty(journalList)) {
				for (Journal journalDetail : journalList) {
					if (StringUtils.isNotBlank(journalDetail.getJournalLogo())) {
						journalDetail.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetail, useAWSS3, cloudfrontURL));
					}
					journalDetail.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalDetail.getDescription()), 65, ' ', ' ', Constants.ELLIPSIS));
					journalDetail.setJournalType(Constants.PUB_TYPE_JOURNAL);
				}
			}
			if (CollectionUtils.isNotEmpty(journalList)) {
				journalList.stream().distinct().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			if (CollectionUtils.isNotEmpty(bookList)) {
				bookList.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			if (CollectionUtils.isNotEmpty(topVideoAtlas)) {
				topVideoAtlas.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> recentArtifactList));
			}

			if (numberOfRecords != 0) {
				finalFeaturedArtifactList = recentArtifactList.stream().limit(numberOfRecords).distinct().collect(Collectors.toList());
			} else {
				finalFeaturedArtifactList = recentArtifactList.stream().collect(Collectors.toList());

			}

		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getMostViewed() " + e);
		}

		return finalFeaturedArtifactList;

	}

	@Override
	public List<String> getAllBookSubjects(String category) {
		try {
			return iSubjectCategoryDAO.getAllCiplaBookSubjects(category);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<Book> getCiplaBooksList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType) {
		List<Book> bookList = bookDao.getAllCiplaBooks(publisherCode, category, contentType, startCount, itemPerPage, sortByColumn, childCategory, sortType);

		bookList.stream().forEach(book -> {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookLogo())) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			}
			Book b = bookDao.getBookContributors(book.getBookId(),"");
			book.setContributors(b.getContributors());
		});

		return bookList;
	}

	@Override
	public int getCiplaBooksCount(String publisherCode, String category, String contentType, String childCategory) {
		return bookDao.getAllCiplaBooksCount(publisherCode, category, contentType, childCategory);
	}

	@Override
	public List<String> getAllCiplaJournalSubjects(String category) {
		try {
			return iSubjectCategoryDAO.getAllCiplaJournalSubjects(category);
		} catch (Exception e) {
			log.error("JournalService.getAllJournalSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<ArtifactCollection> getCiplaBookSeriesList(String category, String useAWSS3, String cloudFrontUrl) {
		List<ArtifactCollection> artifactCollectionListCipla = null;
		try {
			artifactCollectionListCipla = collectionDAO.getCiplaBookSeriesList(category);
			if (CollectionUtils.isNotEmpty(artifactCollectionListCipla)) {
				for (ArtifactCollection artifactCollectionCipla : artifactCollectionListCipla) {
					if (StringUtils.isNotBlank(artifactCollectionCipla.getCollectionLogo())) {
						artifactCollectionCipla.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollectionCipla, useAWSS3, cloudFrontUrl));
					}
						if(StringUtils.isNotBlank(artifactCollectionCipla.getCollectionDescription())) {
							artifactCollectionCipla.setCollectionDescription(ScholarStorUtilities.abbreviateStringByCharacters(artifactCollectionCipla.getCollectionDescription().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
						}
					}
		        }
		    }
		catch(Exception e){
			log.error("Error getCiplaBookSeriesList : getCiplaBookSeriesList " + e.getMessage());
		}
		
		return artifactCollectionListCipla;
	}

	@Override
	public List<Journal> getCiplaJournalListByCategory(String category, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType) {

		List<Journal> journalList = null;
		try {
			journalList = journalDao.getCiplaJournalListByCategory(category, startCount, itemPerPage, sortByColumn, childCategory, sortType);
			if (journalList != null && !journalList.isEmpty()) {
				journalList.stream().forEach(journal -> {
					journal.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journal, useAWSS3, cloudfrontURL));
					journal.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journal.getDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
				});
			}
		} catch (Exception e) {
			log.error("JournalServiceImpl.getJournalListByCategory() :" + e);
		}
		return journalList;
	}

	@Override
	public int getCiplaJournalListByCategoryCount(String category, String childCategory) {
		int count = 0;
		try {
			count = journalDao.getCiplaJournalListByCategoryCount(category, childCategory);
		} catch (Exception e) {
			log.error("Class: JournalServiceImpl   Method: getJournalListByCategoryCount() " + e);
		}
		return count;
	}

	@Override
	public Book getBookDetails(SessionTrackingObject sto, String isbn, String publisherCode, String useAWSS3, String cloudFrontUrl) {
		Book book = null;
		try {
			book = bookDao.getBookDetails(sto, isbn, publisherCode);
			if (book != null) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			}
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookDetails " + e.getMessage());
		}

		return book;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<String, String> getBookSettings(Long bookId) {
		String cacheKey = null;
		Map<String, String> bookSettingMap = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("bookSettingMap", String.valueOf(bookId));
				bookSettingMap = (Map<String, String>) memcacheClient.get(cacheKey);
			}
			if (bookSettingMap == null) {
				bookSettingMap = new HashMap<>();
				List<BookSettings> bookSettings = bookDao.getBookSettings(bookId);
				if (CollectionUtils.isNotEmpty(bookSettings)) {
					for (BookSettings book : bookSettings) {
						bookSettingMap.put(book.getSettingName(), book.getSettingValue());
					}
				}
				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, bookSettingMap);
				}
			}
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookSettings() " + e);
		}

		return bookSettingMap;
	}

	@Override
	public List<BookVolumes> getBookVolume(Long bookId) {
		List<BookVolumes> bookVolumes = null;
		try {
			bookVolumes = bookDao.getBookVolumes(bookId);
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookVolume() " + e);
		}

		return bookVolumes;
	}

	@Override
	public ArtifactCollection getCollectionDetailsByArtifactId(String artifactType, Long artifactId, String useAWSS3, String cloudfrontURL) {

		ArtifactCollection artifactCollection = collectionDAO.getCollectionDetailsByArtifactId(artifactType, artifactId);
		if (artifactCollection != null && StringUtils.isNotEmpty(artifactCollection.getCollectionLogo())) {
			artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudfrontURL));
		}

		return artifactCollection;
	}

	@Override
	public List<Section> getBookSectionsByVolume(Long bookId, String bookContentType, Long volumeId) {
		List<Section> sectionList = null;
		try {

			sectionList = sectionDAO.getBookSectionsByVolume(bookId, bookContentType, volumeId);
		} catch (Exception e) {
			log.error("Class BookServiceImpl : getBookSections(): " + e.getMessage());
		}
		return sectionList;

	}

	@Override
	public List<Section> getBookSections(Long bookId, String bookContentType) {
		return sectionDAO.getBookSections(bookId, bookContentType);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Society> getBookSociety(Long bookId) {
		String cacheKey = null;
		List<Society> societyData = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("societyBook", String.valueOf(bookId));
				societyData = (List<Society>) memcacheClient.get(cacheKey);
			}
			if (CollectionUtils.isEmpty(societyData)) {
				societyData = bookDao.getBookSociety(bookId);

				if (CollectionUtils.isNotEmpty(societyData)) {
					for (Society society : societyData) {
						society.setSocietyLogo(Constants.FILE_SEP + publisherCode + Constants.FILE_SEP + Constants.STATIC_CONTENT_FOLDER + Constants.FILE_SEP + Constants.IMG_FOLDER + Constants.FILE_SEP + "society" + Constants.FILE_SEP + society.getSocietyLogo());
					}
				}

				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, societyData);
				}
			}
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookSociety() " + e);
		}

		return societyData;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Contributor> getBookContributors(Long bookId) {

		String cacheKey = null;
		List<Contributor> contributors = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("authorBookId", String.valueOf(bookId));
				contributors = (List<Contributor>) memcacheClient.get(cacheKey);
			}
			if (CollectionUtils.isEmpty(contributors)) {
				contributors = bookDao.getBookAuthors(bookId);

				if (CollectionUtils.isEmpty(contributors)) {
					contributors = bookDao.getBookEditors(bookId);
				}

				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, contributors);
				}
			}
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookContributors() " + e);
		}

		return contributors;
	}

	@Override
	public List<Chapter> getChaptersByVolume(Long bookId, Long volumeId, HttpServletRequest request) {
		List<Chapter> chapterList = null;
		try {

			chapterList = chapterDao.getChaptersByVolume(bookId, volumeId);
			if (CollectionUtils.isNotEmpty(chapterList)) {
				chapterList = getChapterListWithAccessType(chapterList, request, bookId);
			}
		} catch (Exception e) {
			log.error("Class ChapterServiceImpl : getChaptersByVolume(): " + e.getMessage());
		}
		return chapterList;
	}

	private List<Chapter> getChapterListWithAccessType(List<Chapter> chapterList, HttpServletRequest request, Long bookId) {

		if (CollectionUtils.isNotEmpty(chapterList)) {
			chapterList.forEach(a -> a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED));
		} else {
			String instituteId = ScholarStorUtilities.getInstituteId(request);

			if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId)) {
				List<Long> chapterPurchaseList = subscriptionDaoImpl.getChapterPurchaseList(bookId, Long.valueOf(instituteId));
				if (CollectionUtils.isNotEmpty(chapterPurchaseList)) {
					chapterList.forEach(a -> {
						if (chapterPurchaseList.contains(a.getChapterId())) {
							a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
						}
					});
				}
			} else {
				long userId = ScholarStorUtilities.getUserId(request);
				if (userId != 0) {
					List<Long> chapterPurchaseList = subscriptionDaoImpl.getUserChapterPurchaseList(bookId, userId);
					if (CollectionUtils.isNotEmpty(chapterPurchaseList)) {
						chapterList.forEach(a -> {
							if (chapterPurchaseList.contains(a.getChapterId())) {
								a.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
							}
						});
					}
				}
			}
		}

		return chapterList;
	}

	@Override
	public List<Chapter> getChapterList(Long bookId, HttpServletRequest request) {
		String cacheKey = null;
		List<Chapter> chapterList = null;
		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapterList", String.valueOf(bookId));
				chapterList = (List<Chapter>) memcacheClient.get(cacheKey);
			}
			if (CollectionUtils.isEmpty(chapterList)) {
				chapterList = chapterDao.getChapterList(bookId);
				if (CollectionUtils.isNotEmpty(chapterList)) {
					chapterList = getChapterListWithAccessType(chapterList, request, bookId);

					if (cacheEnabled) {
						memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapterList);
					}
				}
			}
		} catch (Exception e) {
			log.error("Error ChapterServiceImpl : getChapterList() " + e);
		}

		return chapterList;
	}

	@Override
	public List<Video> getVideosByBookAndVolumeId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long volumeId, HttpServletRequest request) {

		List<Video> videoList = null;
		try {
			videoList = videoDao.getVideosByBookAndVolumeId(bookId, volumeId);

			videoList.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}

				video.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);

			});

		} catch (Exception e) {
			log.error("Class VideoServiceImpl : getVideosByBookAndVolumeId()" + e.getMessage());
		}
		return videoList;

	}

	@Override
	public List<Video> getVideosByBookId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, HttpServletRequest request) {
		List<Video> videoList = null;
		try {
			videoList = videoDao.getVideosByBookId(bookId);

			request.getAttribute("strategyType");

			videoList.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setPublisherCode(publisherCode);
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
					video.setThumbnailName(VideoResourceUtil.getVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
				}

				video.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);

			});

		} catch (Exception e) {
			log.error("Class VideoServiceImpl : getVideosByBookId()" + e.getMessage());
		}
		return videoList;
	}

	@Override
	public List<RatingReview> getReviewStatusDetails(long genericId, String reviewType, int startCount, int itemPerPage) {
		List<RatingReview> reviewDTOs = null;
		try {
			reviewDTOs = ratingReviewDAO.getReviewStatusDetails(genericId, reviewType, startCount, itemPerPage);
		} catch (Exception e) {
			log.error("Class RatingReviewServiceImpl : getReviewStatusDetails(): " + e.getMessage());
		}
		return reviewDTOs;
	}

	@Override
	public int getRatingReviewCount(long bookId, String reviewType) {
		int countReviewDTOs = 0;
		try {
			countReviewDTOs = ratingReviewDAO.getRatingReviewCount(bookId, reviewType);
		} catch (Exception e) {
			log.error("Class RatingReviewServiceImpl : getRatingReviewCount(): " + e.getMessage());
		}
		return countReviewDTOs;
	}

	@Override
	public List<Book> getRelatedBooksBySpecialty(Long bookId, String speciality, int limit, String useAWSS3, String cloudfrontURL) {
		List<Book> bookList = bookDao.getRelatedCiplaBooksBySpecialty(bookId, speciality, limit);
		bookList = bookList.stream().filter(ScholarStorUtilities.distinctByKey(book -> book.getBookId())).collect(Collectors.toList());
		if (CollectionUtils.isNotEmpty(bookList)) {
			bookList.stream().forEach(book -> {
				//				book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
				if (StringUtils.isNotBlank(book.getBookLogo())) {
					book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
				}
			});
		}

		return bookList;
	}

	@Override
	public ArtifactCollection getCiplaCollectionDetailsById(Long collectionId, String useAWSS3, String cloudfrontURL) {
		ArtifactCollection artifactCollection = null;
		try {
			artifactCollection = collectionDAO.getCollectionDetailsById(collectionId);
			if (artifactCollection != null && StringUtils.isNotEmpty(artifactCollection.getCollectionLogo())) {
				artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudfrontURL));
			}
		} catch (Exception e) {
			log.error("Class CollectionServiceImpl: getCollectionDetailsById() " + e.getMessage());
		}
		return artifactCollection;
	}

	@Override
	public List<Book> getCiplaSeriesBooks(Long collectionId, String category, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String sortType) {
		List<Book> bookList = bookDao.getCiplaSeriesBooks(collectionId, category, startCount, itemPerPage, sortByColumn, sortType);

		bookList.stream().forEach(book -> {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookLogo())) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			}
		});

		return bookList;
	}

	@Override
	public int getCiplaSeriesBooksCount(Long collectionId, String category) {
		return bookDao.getCiplaSeriesBooksCount(collectionId, category);
	}

	@Override
	public List<Video> getRecentVideos(String publisherCode, String category, int count, String useAWSS3, String cloudfrontURL) {
		List<Video> videos = null;
		try {
			videos = videoDao.getCiplaRecentVideosByPubCode(publisherCode, category, count);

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
	public List<Video> getVideosByCount(String publisherCode, String category, int count, String useAWSS3, String cloudfrontURL) {
		List<Video> videos = null;
		try {
			videos = videoDao.getCiplaVideosByCount(publisherCode, category, count);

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
	public List<String> getAllVideoSubjects(String category) {
		try {
			return iSubjectCategoryDAO.getAllCiplaVideoSubjects(category, category);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<Video> getMostViewedVideos(String publisherCode, int count, String category, String useAWSS3, String cloudfrontURL) {
		List<Video> videos = null;
		try {

			videos = getCiplaMostlyViewedVideos(count, category);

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
	public List<Video> getVideoList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount, int itemPerPage, String category, String childCategory, String contentType, String searchKey) {
		List<Video> videos = null;
		try {
			videos = videoDao.getCiplaVideoList(publisherCode, startCount, itemPerPage, category, childCategory, contentType, searchKey);

			videos.stream().forEach(video -> {
				video.setDisplayFileSize(FileUtils.byteCountToDisplaySize(video.getFileSize()));
				video.setBookTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getBookTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				video.setJournalTitle(ScholarStorUtilities.abbreviateStringByCharacters(video.getJournalTitle(), 30, ' ', ' ', Constants.ELLIPSIS));
				if(video.getBookContributors() != null) {
					video.setBookContributors(ScholarStorUtilities.abbreviateStringByCharacters(video.getBookContributors(), 25, ' ', ' ', Constants.ELLIPSIS));
				}
				
				video.setPublisherCode(publisherCode);
				if(StringUtils.isNotBlank(contentType) && contentType.equalsIgnoreCase(Constants.ALERT_TYPE_JOURNAL)) {
					if (StringUtils.isNotBlank(video.getThumbnailName())) {
						video.setThumbnailName(VideoResourceUtil.getJournalVideoThumbnailUrl(video, useAWSS3, cloudfrontURL));
					}
				}else {
				if (StringUtils.isNotBlank(video.getThumbnailName())) {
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
	public List<Video> getRecentVideosByCategory(String publisherCode, int count, String useAWSS3, String cloudfrontURL, String contentType, String category, String childCategory) {
		List<Video> videos = null;
		try {
			videos = videoDao.getRecentCiplaVideosByCategory(publisherCode, count, contentType, category, childCategory);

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
	public List<Chapter> getChaptersBySection(Long bookId, Long sectionId, HttpServletRequest request) {
		List<Chapter> chapterList = null;
		try {

			chapterList = chapterDao.getChapters(bookId, sectionId);
			if (CollectionUtils.isNotEmpty(chapterList)) {
				chapterList = getChapterListWithAccessType(chapterList, request, bookId);
			}
		} catch (Exception e) {
			log.error("Class ChapterServiceImpl : getChaptersBySection(): " + e.getMessage());
		}
		return chapterList;
	}

	@Override
	public int getVideoCount(String publisherCode, String contentType, String category, String childCategory, String searchKey) {
		return videoDao.getCiplaVideoCount(publisherCode, contentType, category, childCategory, searchKey);
	}

	@Override
	public Chapter getChapterDetails(Long bookId, String chapterNo) {

		String cacheKey = null;
		Chapter chapter = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapter", String.valueOf(bookId + ":" + chapterNo));
				chapter = (Chapter) memcacheClient.get(cacheKey);
			}
			if (chapter == null) {
				chapter = chapterDao.getChapterDetails(bookId, chapterNo);

				/*int count = subscriptionDaoImpl.getChapterPurchaseCount(chapter.getChapterId());
				if (count != 0) {
					chapter.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}*/

				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapter);
				}
			}
		} catch (Exception e) {
			log.error("Error ChapterServiceImpl : getChapterDetails() " + e);
		}

		return chapter;
	}

	@Override
	public List<ReaderNotes> getNotesList(Long genericId, Long userId) {
		List<ReaderNotes> notes = null;
		try {
			notes = readerNotesDAO.getNotesList(genericId, userId);
			if (CollectionUtils.isNotEmpty(notes)) {
				notes.forEach(note -> {
					if (StringUtils.isNotBlank(note.getNotesTitle())) {
						note.setNotesDisplayTitle(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(note.getNotesTitle()), 50, ' ', ' ', Constants.ELLIPSIS));
					}
					if (StringUtils.isNotBlank(note.getNotesData())) {
						note.setNotesDisplayData(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(note.getNotesData()), 250, ' ', ' ', Constants.ELLIPSIS));
					}
				});
			}
		} catch (Exception e) {
			log.error("Class ReaderServiceImpl Method:getNotesList() " + e.getMessage());
		}

		return notes;
	}

	@Override
	public String getAnnotationList(Long chpaterId, Long userId, String annotationType) {
		String annotationData = null;
		try {
			List<ReaderAnnotation> annotationList = readerAnnotationDAO.getAnnotations(chpaterId, userId, annotationType);

			JsonTransformer jsontransformer = new JsonTransformer();
			String annotationString = jsontransformer.toJson(annotationList);
			annotationData = URLEncoder.encode(annotationString, Constants.DEFAULT_CHARSET);

		} catch (Exception e) {
			log.error("Class ReaderServiceImpl getAnnotationList() " + e.getMessage());
		}
		return annotationData;
	}

	@Override
	public Chapter getChapterDetailsByPage(Long bookId, String pageNo) {

		String cacheKey = null;
		Chapter chapter = null;

		try {
			if (cacheEnabled) {
				cacheKey = CacheUtil.createCacheKey("chapterPage", String.valueOf(bookId + ":" + pageNo));
				chapter = (Chapter) memcacheClient.get(cacheKey);
			}
			if (chapter == null) {
				chapter = chapterDao.getChapterDetailsByPage(bookId, pageNo);

				/*int count = subscriptionDaoImpl.getChapterPurchaseCount(chapter.getChapterId());
				if (count != 0) {
					chapter.setChapterAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}*/

				if (cacheEnabled) {
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, chapter);
				}
			}
		} catch (Exception e) {
			log.error("Error ChapterServiceImpl : getChapterDetailsByPage() " + e);
		}

		return chapter;
	}

	@Override
	public List<Contributor> getChapterContributors(Long chapterId) {
		return chapterDao.getChapterContributors(chapterId);
	}

	@Override

	public Video getVideoDetails(String isbn, Long videoId) {
		return videoDao.getVideoDetails(isbn, videoId);

	}

	@Override
	public String getVideoAuthors(Long videoId) {
		return iAuthorDao.getVideoAuthors(videoId);
	}

	@Override
	public List<Video> getRelatedVideos(String publisherCode, String isbn, Long videoId, int count, String category, String useAWSS3, String cloudfrontURL) {
		List<Video> videos = null;
		try {
			videos = videoDao.getCiplaRelatedVideos(isbn, videoId, count, category);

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

	private String getTopArtifactsByCount(String commonDOIs, int count) {
		StringBuffer strBuffer = new StringBuffer();
		List<String> list = new ArrayList<String>(Arrays.asList(commonDOIs.split(",")));
		for (String str : list) {

			String jCode = journalService.getJournalCodeByArtDOI(str);
			if (!StringUtils.isEmpty(jCode)) {
				if (!strBuffer.toString().contains(jCode)) {
					strBuffer.append(jCode);
					strBuffer.append(',');
				}
			} else {
				strBuffer.append(str);
				strBuffer.append(',');
			}

		}

		return strBuffer.toString();

	}

	@Override
	public List<Book> getBookDetailsByIsbn(String isbn, String category) {
		List<Book> books = null;
		try {
			books = bookDao.getCiplaBookDetailsByIsbn(isbn, category);
		} catch (Exception e) {
			log.error("Class: ContentCiplaBrowseServiceImpl   Method: getbookDeatil() " + e);

		}
		return books;
	}

	@Override
	public List<CountryDTO> getCountryDetail() {
		List<CountryDTO> countryDetailsList = null;
		try {
			countryDetailsList = countryDAO.getCountryDetail();
		} catch (DataAccessException dae) {
			log.error("Class: JournalSubscriptionServiceImpl   Method: setCountryDetail() DataAccessException" + dae.getMessage());
		}
		return countryDetailsList;
	}

	@Override
	public User getUserByUsername(String username) throws UsernameNotFoundException {
		return (User) userDao.loadCiplaUserByUsername(username);
	}

	@Override
	public List<MCQSubject> getMCQSubjects(String category) {
		return mcqDAO.getMCQSubjectsForCipla(category);
	}

	@Override
	public List<SubjectCategoryData> getCiplaSubjectCategoriesForCase(String category) {
		List<SubjectCategoryData> secondLevelSubjectCatList = null;
		try {
			secondLevelSubjectCatList = iSubjectCategoryDAO.getCiplaCategoriesForCase(category);
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSecondLevelSubjectCategoriesBytxId() " + e);
		}
		return secondLevelSubjectCatList;
	}

	@Override
	public List<BookCase> getCasesList(String publisherCode, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, Long taxonomyId, String category) {
		List<BookCase> caseList = caseDAO.getCiplaAllCases(publisherCode, startCount, itemPerPage, sortByColumn, taxonomyId, category);

		caseList.stream().forEach(cases -> {
			cases.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(cases.getDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			Book b = bookDao.getBookContributors(cases.getBookId(),"");
			if(b  != null && b.getContributors()!= null ) {
				cases.setContributors(b.getContributors());	
			}
			
		
		});

		return caseList;
	}

	@Override
	public int getCiplaCasesCount(String publisherCode, Long taxonomyId, String category) {
		return caseDAO.getCiplaCasesCount(publisherCode, taxonomyId, category);
	}

	@Override
	public List<SubjectCategoryData> getSecondLevelSubjectCategories(boolean featured, String category) {
		List<SubjectCategoryData> specialtyList = null;
		try {
			specialtyList = iSubjectCategoryDAO.getAllCiplaSpecialities(featured, category);
			specialtyList = specialtyList.stream().sorted((s1, s2) -> s1.compareTo(s2)).collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSecondLevelSubjectCategories() " + e);
		}
		return specialtyList;
	}

	@Override
	public Integer getCommonRatingDetails(Long artifactId, String artifactType) {
		return journalDao.getCommonRatingDetails(artifactId, artifactType);
	}

	@Override
	public Integer getNewReleasesRatingDetails(Long artifactId, String artifactType) {
		int bkJrnDetails = 0;
		try {
			return journalDao.getNewReleasesRatingDetails(artifactId, artifactType);
		} catch (Exception e) {
			log.error("Class CiplaBrowseServiceImpl:getNewReleasesRatingDetails " + e.getMessage());
		}
		return bkJrnDetails;
	}

	@Override //  SCHOLARSTOR-1350
	public List<Book> getCiplaVideoAtlasList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType ) {
		List<Book> bookList = bookDao.getCiplaVideoAtlasList(publisherCode, category, contentType, startCount, itemPerPage, sortByColumn, childCategory, sortType);

		bookList.stream().forEach(book -> {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookLogo())) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			}
		});

		return bookList;
	}

	@Override
	public int getCiplaVideoAtlasCount(String publisherCode, String category, String contentType, String childCategory) {
		return bookDao.getCiplaVideoAtlasCount(publisherCode, category, contentType, childCategory);
	}

	@Override
	public List<Video> getVideosByBookAndSectionId(String publisherCode, String useAWSS3, String cloudfrontURL, Long bookId, Long sectionId, HttpServletRequest request) {
		List<Video> videoList = null;
		try {
			videoList = videoDao.getVideosByBookAndSectionId(bookId, sectionId);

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
			log.error("Class CiplaBrowseServiceImpl : getVideosByBookAndSectionId()" + e.getMessage());
		}
		return videoList;

	}

	@Override
	public Integer getIsbnAccessCheck(String isbn, String category) {
		int bkJrnDetails = 0;
		try {
			return bookService.getIsbnAccessCheck(isbn, category);
		} catch (Exception e) {
			log.error("Class CiplaBrowseServiceImpl:getNewReleasesRatingDetails " + e.getMessage());
		}
		return bkJrnDetails;

	}

	@Override
	public String getCiplaSpecialityLogo(String speciality, String useAWSS3, String cloudFrontUrl) {
		Speciality specialityDetails = specialityDAO.getSpecialityDetail(speciality);

		String specialityLogo = "";
		if (StringUtils.isNotBlank(specialityDetails.getSpecialityLogo())) {
			specialityLogo = ScholarStorResourceAccessUtil.getImagePrefixUrl(publisherCode, ImagePathFolderName.CIPLAMED.getFolderName(), useAWSS3, cloudFrontUrl) + specialityDetails.getSpecialityLogo();
		}

		return specialityLogo;
	}

	private List<Video> getCiplaMostlyViewedVideos(int numberOfRecords, String category) {
		
		List<Video> mostViewedList = null;

		try {
			List<String> monthList = getFullYearTableList();
			List<TopArtifactSearchResult> mostViewedVideos = topArtifactSearchService.getMostViewedCiplaSearchResults(numberOfRecords, Constants.INFO_TYPE_VIDEO, null, monthList, category);
			List<TopArtifactSearchResult> topCountMostViewedVideos = mostViewedVideos.stream().sorted(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed()).limit(numberOfRecords).collect(Collectors.toList());
			mostViewedList = videoDao.getVideoDetails(topCountMostViewedVideos);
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
			//	}
		} catch (Exception e) {
			log.error("Class: VideoServiceImpl   Method: getMostViewed() " + e);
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
	public List<String> getAllCiplaBookSeriesSubjects(Long categoryId, String category) {
		try {
			return iSubjectCategoryDAO.getAllCiplaBookSeriesSubjects(categoryId, category);
		} catch (Exception e) {
			log.error("Class CiplaBrowseServiceImpl.getAllCiplaBookSeriesSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<Book> getCiplaSeriesBooksBrowse(Long collectionId, String category, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, Integer subjectId, String sortType) {
		List<Book> bookList = bookDao.getCiplaSeriesBooksBrowse(collectionId, category, startCount, itemPerPage, sortByColumn, subjectId, sortType);

		bookList.stream().forEach(book -> {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookLogo())) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			}
		});

		return bookList;
	}

	@Override
	public List<Book> getCiplaSeriesBooksBrowseCount(Long collectionId, String category, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, Integer subjectId) {

		List<Book> bookList = bookDao.getCiplaSeriesBooksBrowseCount(collectionId, category, startCount, itemPerPage, sortByColumn, subjectId);

		return bookList;
	}

	@Override
	public List<String> getAllCiplaVideoSubjects(String category, String ciplaSpeciality) {
		try {
			return iSubjectCategoryDAO.getAllCiplaVideoSubjects(category, ciplaSpeciality);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	@Override
	public int getVideoListCount(String publisherCode, String category, String childCategory, String contentType, String searchKey) {

		return videoDao.getCiplaVideoListCount(publisherCode, category, childCategory, contentType, searchKey).size();

	}

	@Override
	public Integer getCaseIsbnAccessCheck(String isbn, String category, long bookId) {
		int bkJrnDetails = 0;
		try {
			return bookService.getCaseIsbnAccessCheck(isbn, category, bookId);
		} catch (Exception e) {
			log.error("Class CiplaBrowseServiceImpl:getNewReleasesRatingDetails " + e.getMessage());
		}
		return bkJrnDetails;

	}
	
	/**
	 * Article Access Check behalf of Article DOI
	 */
	@Override
	public Integer getArticleAccessCheck(String articleDoi, String category) {
		int bkJrnDetails = 0;
		try {
			return journalDao.getArticleAccessCheck(articleDoi, category);
		} catch (Exception e) {
			log.error("Class CiplaBrowseServiceImpl:getNewReleasesRatingDetails " + e.getMessage());
		}
		return bkJrnDetails;

	}
//SCHOLARSTOR-1115
	@Override
	public Integer getJournalAccessCheck(String jCode, String speciality) {
		int journalDetails = 0;
		try {
			return journalDao.getJournalAccessCheck(jCode, speciality);
		} catch (Exception e) {
			log.error("Class CiplaBrowseServiceImpl:getNewReleasesRatingDetails " + e.getMessage());
		}
		return journalDetails;
	}
//SCHOLARSTOR-1115
	@Override
	public Journal getJournalDetailByCode(String jCode) {
		return journalService.getJournalDetailByCode(jCode);
	}

	@Override
	public List<LabelValue> fetchVolumeList(Long journalId) {
		return journalService.fetchVolumeList(journalId);
	}

	@Override
	public List<Issue> getIsueDetails(Long journalId, String volumeNo) {
		// TODO Auto-generated method stub
		return journalService.getIssueDetails(journalId, volumeNo);
	}

	@Override
	public List<Article> fetchArticleList(Long journalId, String volume, String issue) {
		return journalService.fetchArticleList(journalId, volume, issue);
	}

	@Override
	public List<Video> getJournalVideosDetail(Long issueId, String useAWSS3, String cloudfrontURL, S3Detail s3Detail) {
		return contentBrowseService.getJournalVideosDetail(issueId, useAWSS3, cloudfrontURL, s3Detail);
	}

	@Override
	public List<Editor> getAllEditors(String jCode) {
		return journalService.getAllEditors(jCode);
	}

	@Override
	public Video getRelatedJournalVideoDetails(String journalCode, Long videoId) {
		return contentBrowseService.getRelatedJournalVideoDetails(journalCode, videoId);
	}
	
	// Image Bank Changes 
	@Override
	public List<ImageBank> getImageList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory) {
		List<ImageBank> imageList = bookDao.getAllCiplaImages(publisherCode, category, contentType, startCount, itemPerPage, sortByColumn, childCategory);
		if(CollectionUtils.isNotEmpty(imageList)) {
		imageList.stream().forEach(imagebank -> {
			if(imagebank.getCaption().indexOf("<inlinemediaobject>") > -1) {
				imagebank.setCaption(imagebank.getCaption().substring(0, imagebank.getCaption().indexOf("<inlinemediaobject>")));
			}
			imagebank.setImageLogo(ScholarStorBookResourceAccessUtil.getImageLogoUrl(imagebank, useAWSS3, cloudFrontUrl));
			});
		}
		log.debug("getImageList------------------------------->");
		return imageList;
	}
	@Override
	public Integer getCiplaImagesCount(String publisherCode, String category, String contentType, String childCategory) {
		return bookDao.getAllCiplaImagesCount(publisherCode, category, contentType, childCategory);
	}
	
	@Override
	public List<String> getAllCiplaKewords(String category) {
		try {
			return iSubjectCategoryDAO.getAllCiplaKeywords(category);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}
}