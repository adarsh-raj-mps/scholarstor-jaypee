package com.mps.book.service.impl;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.book.dao.BookDao;
import com.mps.book.dao.SectionDAO;
import com.mps.book.model.Book;
import com.mps.book.model.BookReview;
import com.mps.book.model.BookSettings;
import com.mps.book.model.BookVolumes;
import com.mps.book.model.Section;
import com.mps.book.service.BookService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.book.util.SectionComparator;
import com.mps.book.util.VolumeComparator;
import com.mps.common.Constants;
import com.mps.common.dao.CollectionDAO;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.Contributor;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.service.webservice.TopArtifactSearchService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.TopArtifactSearchResult;

@Service("bookService")
public class BookServiceImpl implements BookService {

	private static final Logger log = LogManager.getLogger(BookServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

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
	private BookDao bookDAO;

	@Autowired
	private SectionDAO sectionDAO;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Autowired
	private TopArtifactSearchService topArtifactSearchService;

	@Autowired
	ContentBrowseService contentBrowseService;

	@Autowired
	private CollectionDAO collectionDAO;

	@Override
	public List<Book> getBooksList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, SessionTrackingObject sto, String sortType) {
		List<Book> bookList = bookDAO.getAllBooks(publisherCode, category, contentType, startCount, itemPerPage, sortByColumn, childCategory, sto, sortType);
		bookList.stream().forEach(book -> {
			book.setBookTitle(ScholarStorUtilities.abbreviateStringByCharacters(book.getBookTitle().replaceAll("\\\\", ""), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookDescription())) {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(book.getBookDescription().replaceAll("\\\\", ""), 350, ' ', ' ', Constants.ELLIPSIS));
			}
		if (StringUtils.isNotBlank(book.getBookLogo())) {
			book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			}
			Book b = bookDAO.getBookContributors(book.getBookId(),"");
			book.setContributors(b.getContributors());
			String bookReview = bookDAO.getBookReview(book.getBookId());
			book.setReviewType(bookReview);
		});

		return bookList;
	}

	@Override
	public int getBooksCount(String publisherCode, String category, String contentType, String childCategory, SessionTrackingObject sto) {
		return bookDAO.getBooksCount(publisherCode, category, contentType, childCategory, sto);
	}

	@Override
	public List<Book> getSeriesBooks(Long collectionId, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, SessionTrackingObject sto,  String sortType) {
		List<Book> bookList = bookDAO.getSeriesBooks(collectionId, startCount, itemPerPage, sortByColumn, sto, sortType);

		bookList.stream().forEach(book -> {
			book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(book.getBookLogo())) {
				book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			}
		});

		return bookList;
	}

	@Override
	public int getSeriesBooksCount(Long collectionId, SessionTrackingObject sto) {
		return bookDAO.getSeriesBooksCount(collectionId, sto);
	}

	@Override
	public List<ArtifactCollection> getBookSeriesList(String useAWSS3, String cloudFrontUrl, SessionTrackingObject sto) {
		List<ArtifactCollection> artifactCollectionList = null;
		try {
			artifactCollectionList = collectionDAO.getBookSeriesList(sto);
			if (CollectionUtils.isNotEmpty(artifactCollectionList)) {
				for (ArtifactCollection artifactCollection : artifactCollectionList) {
					if (StringUtils.isNotBlank(artifactCollection.getCollectionLogo())) {
						artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudFrontUrl));
					}
						if(StringUtils.isNotBlank(artifactCollection.getCollectionDescription())) {
							artifactCollection.setCollectionDescription(ScholarStorUtilities.abbreviateStringByCharacters(artifactCollection.getCollectionDescription().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
						}
					}
		        }
		    }
		catch(Exception e){
			log.error("Error getBookSeriesList : getBookSeriesList " + e.getMessage());
		}
		
		return artifactCollectionList;
	}

	@Override
	public List<BookReview> getBookReviewList(String publisherCode, String reviewType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn) {
		List<BookReview> reviewList = bookDAO.getBookReviewList(publisherCode, reviewType, startCount, itemPerPage, sortByColumn);

		reviewList.stream().forEach(bookReview -> {
			bookReview.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(bookReview.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			if (StringUtils.isNotBlank(bookReview.getBookLogo())) {
				bookReview.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(bookReview, useAWSS3, cloudFrontUrl));
			}
		});

		return reviewList;
	}

	@Override
	public int getBookReviewCount(String publisherCode, String reviewType) {
		return bookDAO.getBookReviewCount(publisherCode, reviewType);
	}

	@Override
	public List<Book> getBookDetailsByIsbn(String isbn) {
		List<Book> books = null;
		try {
			StringBuffer bookIsbn = new StringBuffer();
			String[] article = isbn.split(",");

			for (String s : article) {

				String[] type = s.split("type:");
				if (type.length > 1) {
				if (type[1].equalsIgnoreCase(Constants.INFO_TYPE_BOOK) || type[1].equalsIgnoreCase("VideoAtlas")) {
					bookIsbn.append(type[0]);
					bookIsbn.append(",");
				}
				} else {
					if (type[0].equalsIgnoreCase(Constants.INFO_TYPE_BOOK) || type[0].equalsIgnoreCase("VideoAtlas")) {
						bookIsbn.append(type[0]);
						bookIsbn.append(",");
					} else {
						bookIsbn.append(type[0]);
						bookIsbn.append(",");
					}
				}

			}
			books = bookDAO.getBookDetailsByIsbn(bookIsbn.toString());
		} catch (Exception e) {
			log.error("Class: BookServiceImpl   Method: getbookDeatil() " + e);

		}
		return books;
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
						mostViewedList = bookDAO.getBookDetailsByIsbn(topArticleDois);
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
					log.error("Class: BookServiceImpl   Method: getMostViewed() " + e);
				}
			}
		} else {
			try {
				List<TopArtifactSearchResult> mostViewedArticle = topArtifactSearchService.getSearchResults(searchDTO);
				String topArticleDois = ScholarStorUtilities.convertToBookList(mostViewedArticle);

				if (topArticleDois != null && !topArticleDois.isEmpty()) {
					mostViewedList = bookDAO.getBookDetailsByIsbn(topArticleDois);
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
				log.error("Class: BookServiceImpl   Method: getMostViewed() " + e);
			}
		}

		return mostViewedList;
	}

	/*@Override
	public Map<String, Book> getBookMap(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl) {
		Map<String, Book> bookMap = null;
		try {
			List<Book> bookList = null; // bookDAO.getAllBooks(publisherCode, category, contentType, 0, 0, "book_title");
	
			if (CollectionUtils.isNotEmpty(bookList)) {
				bookMap = new HashMap<>();
				for (Book book : bookList) {
					log.info("Book : " + book.getBookTitle());
					book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
					bookMap.put(book.getBookTitle(), book);
				}
			}
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookMap " + e.getMessage());
		}
	
		return bookMap;
	}*/

	@Override
	public Book getBookDetails(SessionTrackingObject sto, String isbn, String publisherCode, String useAWSS3, String cloudFrontUrl) {
		Book book = null;
		try {
			book = bookDAO.getBookDetails(sto, isbn, publisherCode);
			String bookReview = bookDAO.getBookReview(book.getBookId());
			book.setReviewType(bookReview);
			book.setBookTitle(ScholarStorUtilities.abbreviateStringByCharacters(book.getBookTitle().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
			 if (StringUtils.isNotBlank(book.getBookLogo())) {
					book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
			 }
			 if (StringUtils.isNotBlank(book.getBookDescription())) {
				    book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(book.getBookDescription().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
			 }
				  
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookDetails " + e.getMessage());
		}

		return book;
	}

	@Override
	public Book getBookDetailsForReader(SessionTrackingObject sto, String isbn, String publisherCode, String useAWSS3, String cloudFrontUrl) {
		Book book = null;
		try {
			book = bookDAO.getBookDetails(sto, isbn, publisherCode);
			if (book != null) {
				book.setBookTitle(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 50, ' ', ' ', Constants.ELLIPSIS));
				book.setContributors(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 100, ',', ',', Constants.ELLIPSIS));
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
				List<BookSettings> bookSettings = bookDAO.getBookSettings(bookId);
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
				contributors = bookDAO.getBookAuthors(bookId);

				if (CollectionUtils.isEmpty(contributors)) {
					contributors = bookDAO.getBookEditors(bookId);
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
				societyData = bookDAO.getBookSociety(bookId);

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

	@Override
	public List<Book> getRecentBookByPubCode(String publisherCode, boolean featured, Integer count, String useAWSS3, String cloudfrontURL, String catagoryName, SessionTrackingObject sto) {
		List<Book> recentBookList = null;
		try {
			recentBookList = bookDAO.getRecentBookByPubCode(publisherCode, featured, count, catagoryName, sto);
			if (CollectionUtils.isNotEmpty(recentBookList)) {
				for (Book bookDetail : recentBookList) {
					if (StringUtils.isNotBlank(bookDetail.getBookLogo())) {
						bookDetail.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(bookDetail, useAWSS3, cloudfrontURL));
					}
				}
			}
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getRecentBookByPubCode() : " + e);
		}
		return recentBookList;
	}

	@Override
	public List<Book> getBookByCollection(Long collectionId, Integer count, String useAWSS3, String cloudfrontURL) {
		List<Book> bookList = null;
		try {
			bookList = bookDAO.getBookByCollection(collectionId, count);
			if (CollectionUtils.isNotEmpty(bookList)) {
				bookList.stream().forEach(book -> {
					book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
					if (StringUtils.isNotBlank(book.getBookLogo())) {
						book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
					}
				});
			}
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getRecentBookByPubCode() : " + e);
		}
		return bookList;
	}

	@Override
	public List<LabelValue> getBookBySubjectId(Long id) {
		List<LabelValue> bookList = null;
		try {
			bookList = bookDAO.getBookBySubjectId(id);
		} catch (Exception e) {
			log.error("BookService.getRecentBookByPubCode() : " + e);
		}
		return bookList;
	}

	@Override
	public List<String> getAllBookSubjects(String category, SessionTrackingObject sto) {
		try {
			return iSubjectCategoryDAO.getAllBookSubjects(category, sto);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<Section> getBookSections(Long bookId, String bookContentType) {
		List<Section> sectionList = null;
		try {
			sectionList = sectionDAO.getBookSections(bookId, bookContentType);
			Section[] arr = new Section[sectionList.size()];
			arr = sectionList.toArray(arr);
			Arrays.sort(arr, new SectionComparator<Section>());
			sectionList = Arrays.asList(arr);
		} catch (Exception e) {
			log.error("Class BookServiceImpl : getBookSections(): " + e.getMessage());
		}
		return sectionList;
	}

	@Override
	public List<Section> getBookSectionsByVolume(Long bookId, String bookContentType, Long volumeId) {
		List<Section> sectionList = null;
		try {

			sectionList = sectionDAO.getBookSectionsByVolume(bookId, bookContentType, volumeId);
			Section[] arr = new Section[sectionList.size()];
			arr = sectionList.toArray(arr);
			Arrays.sort(arr, new SectionComparator<Section>());
			sectionList = Arrays.asList(arr);

		} catch (Exception e) {
			log.error("Class BookServiceImpl : getBookSections(): " + e.getMessage());
		}
		return sectionList;

	}

	@Override
	public List<Book> getRelatedBooksBySpecialty(Long bookId, int limit, String useAWSS3, String cloudfrontURL, SessionTrackingObject sto) {
		List<Book> bookList = bookDAO.getRelatedBooksBySpecialty(bookId, limit, sto);
		bookList = bookList.stream().filter(ScholarStorUtilities.distinctByKey(book -> book.getBookId())).collect(Collectors.toList());
		if (CollectionUtils.isNotEmpty(bookList)) {
			bookList.stream().forEach(book -> {
				book.setBookTitle(ScholarStorUtilities.abbreviateStringByCharacters(book.getBookTitle().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
			   	if (StringUtils.isNotBlank(book.getBookLogo())) {
					book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
				}
			});
		}

		return bookList;
	}

	@Override
	public List<BookVolumes> getBookVolume(Long bookId) {
		List<BookVolumes> bookVolumes = null;
		try {
			bookVolumes = bookDAO.getBookVolumes(bookId);
			BookVolumes[] arr = new BookVolumes[bookVolumes.size()];
			arr = bookVolumes.toArray(arr);
			Arrays.sort(arr, new VolumeComparator<BookVolumes>());
			bookVolumes = Arrays.asList(arr);
		} catch (Exception e) {
			log.error("Error BookServiceImpl : getBookVolume() " + e);
		}

		return bookVolumes;
	}

	@Override
	public List<Book> getMostViewedBookByPubCode(String publisherCode, int count, String useAWSS3, String cloudfrontURL) {
		TopArtifactSearchDTO topArtifactSearchDTO = new TopArtifactSearchDTO();
		topArtifactSearchDTO.setUrl(piwikUrl);
		topArtifactSearchDTO.setAuthToken(piwikAuthToken);
		topArtifactSearchDTO.setSiteId(piwikSiteId);
		topArtifactSearchDTO.setModuleName(Constants.SEARCH_MODULE_API);
		topArtifactSearchDTO.setMethodName(Constants.SEARCH_METHOD_URL);
		StringBuilder segmentString = new StringBuilder("pageUrl=@");
		segmentString.append("/eReader/chapter/");
		topArtifactSearchDTO.setSearchSegment(segmentString.toString());
		topArtifactSearchDTO.setResponseFormat(Constants.JSON);
		topArtifactSearchDTO.setSearchPeriod(Constants.SEARCH_PERIOD_YEAR);
		topArtifactSearchDTO.setSearchDate(Constants.SEARCH_DATE_LAST_1);
		topArtifactSearchDTO.setFlatSearch(Constants.SEARCH_FLAT);
		topArtifactSearchDTO.setRecordCount("20");
		List<Book> topArticles = getMostViewedBooks(topArtifactSearchDTO);
		if (CollectionUtils.isNotEmpty(topArticles)) {
			topArticles.stream().forEach(book -> {
				//				book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 200, ' ', ' ', Constants.ELLIPSIS));
				if (StringUtils.isNotBlank(book.getBookLogo())) {
					book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudfrontURL));
				}
			});
		}

		return topArticles;
	}

	@Override
	public BookReview getBookReviewDetail(String publisherCode, String reviewType, String isbn) {
		return bookDAO.getBookReviewDetail(publisherCode, reviewType, isbn);
	}

	@Override
	public List<Book> getRecentBookByPubCodeCIPLA(String publisherCode, String specialityGroup, boolean featured, Integer count, String useAWSS3,String categoryName, String cloudfrontURL) {
		List<Book> recentBookList = null;
		try {
			recentBookList = bookDAO.getRecentBookByPubCodeCIPLA(publisherCode, specialityGroup, featured,categoryName, count);
			if (CollectionUtils.isNotEmpty(recentBookList)) {
				for (Book bookDetail : recentBookList) {
					if (StringUtils.isNotBlank(bookDetail.getBookLogo())) {
						bookDetail.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(bookDetail, useAWSS3, cloudfrontURL));
					}
				}
			}
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getRecentBookByPubCodeCIPLA() : " + e);
		}
		return recentBookList;
	}

	@Override
	public List<Book> getBookDetailsBySelectedContent(String selectedValue) {
		List<Book> recentBookList = null;
		try {
			recentBookList = bookDAO.getBookDetailsBySelectedContent(selectedValue);
		} catch (Exception e) {
			log.error("BrowseServiceImpl.getRecentBookByPubCodeCIPLA() : " + e);
		}
		return recentBookList;
	}

	@Override
	public Integer getBookReviewRatingDetails(Long artifactId, String artifactType) {
		return bookDAO.getBookReviewRatingDetails(artifactId, artifactType);
	}

	@Override
	public Integer getIsbnAccessCheck(String isbn, String category) {
		return bookDAO.getIsbnAccessCheck(isbn, category);
	}

	@Override
	public Integer getRelatedBooksRating(Long bookId, String contentType) {
		return bookDAO.getRelatedBooksRating(bookId, contentType);
	}

	@Override
	public List<String> getAllBookSeriesSubjects(Long categoryId, SessionTrackingObject sto) {
		try {
			return iSubjectCategoryDAO.getAllBookSeriesSubjects(categoryId, sto);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	@Override
	public List<Book> getSeriesBookBrowse(Long collectionId, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto, String sortType) {

		try {
			List<Book> bookList = bookDAO.getSeriesBookBrowse(collectionId, startCount, itemPerPage, sortByColumn, childCategory, subjectId, sto, sortType);

			bookList.stream().forEach(book -> {
				book.setBookDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(book.getBookDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
				if (StringUtils.isNotBlank(book.getBookLogo())) {
					book.setBookLogo(ScholarStorBookResourceAccessUtil.getBookLogoUrl(book, useAWSS3, cloudFrontUrl));
				}
			});

			return bookList;
		} catch (Exception e) {

			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;

	}

	@Override
	public Integer getSubjectId(String category) {
		try {
			return bookDAO.getSubjectId(category);
		} catch (Exception e) {
			log.error("BookService.getSubjectId() : " + e);
		}
		return null;

	}

	@Override
	public List<Book> getSeriesBookBrowseCount(Long collectionId, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory, Integer subjectId, SessionTrackingObject sto) {

		try {
			List<Book> bookList = bookDAO.getSeriesBookBrowseCount(collectionId, startCount, itemPerPage, sortByColumn, childCategory, subjectId, sto);

			return bookList;
		} catch (Exception e) {

			log.error("BookService.getSeriesBookBrowseCount() : " + e);
		}
		return null;

	}

	@Override
	public Integer getCaseIsbnAccessCheck(String isbn, String category, long bookId) {
		return bookDAO.getCaseIsbnAccessCheck(isbn, category, bookId);
	}
}
