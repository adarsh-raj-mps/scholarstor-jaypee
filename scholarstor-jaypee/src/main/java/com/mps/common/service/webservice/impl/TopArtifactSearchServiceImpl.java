package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.book.dao.BookDao;
import com.mps.book.model.Book;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.TopArtifactSearchDTO;
import com.mps.common.service.impl.MemcacheClientImpl;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.common.service.webservice.TopArtifactSearchService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleStats;
import com.mps.journal.model.Journal;
import com.mps.journal.model.TopArtifactSearchResult;
import com.mps.video.dao.VideoDAO;
import com.mps.video.model.Video;

@Service("topArtifactSearchService")
public class TopArtifactSearchServiceImpl implements TopArtifactSearchService {

	private static final Logger log = LogManager.getLogger(TopArtifactSearchServiceImpl.class);

	@Autowired
	private HttpGateway httpGatewayImpl;
	@Autowired
	private ArticleDao articleDao;
	@Autowired
	private JournalDao journalDao;
	@Autowired
	private BookDao bookDao;
	@Autowired
	private VideoDAO videoDAO;
	
	@Value("${cache.enabled}")
	private boolean cacheEnabled;
	
	@Autowired
	private MemcacheClientImpl memcacheClient;

	@Override
	public List<TopArtifactSearchResult> getSearchResults(TopArtifactSearchDTO topArticleSearchDTO) {

		JsonTransformer jsontransformer = new JsonTransformer();
		List<TopArtifactSearchResult> topArticleSearchResultResultList = null;
		JSONArray jsonArray;
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(topArticleSearchDTO);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);

			if (jsonResultString.startsWith("[")) {
				jsonArray = new JSONArray(jsonResultString);
				TopArtifactSearchResult[] topArticleSearchResult = jsontransformer.fromJson(jsonArray.toString(), TopArtifactSearchResult[].class);
				if (ArrayUtils.isNotEmpty(topArticleSearchResult)) {
					topArticleSearchResultResultList = Arrays.asList(topArticleSearchResult);
				}
			} else {
				JSONObject jsonObject = new JSONObject(jsonResultString);
				String[] fieldNames = JSONObject.getNames(jsonObject);
				if (ArrayUtils.isNotEmpty(fieldNames)) {
					jsonArray = jsonObject.getJSONArray(fieldNames[0]);

					if (jsonArray.length() != 0) {
						jsonResultString = jsonArray.toString();

						TopArtifactSearchResult[] topArticleSearchResult = jsontransformer.fromJson(jsonResultString, TopArtifactSearchResult[].class);
						if (ArrayUtils.isNotEmpty(topArticleSearchResult)) {
							topArticleSearchResultResultList = Arrays.asList(topArticleSearchResult);
						}
					}
				}
				topArticleSearchResultResultList.stream().forEach(top -> {
					top.setTotalCount(Integer.parseInt(top.getNb_hits()));
				});
			}

		} catch (JsonTransformerException | JSONException | HttpCommunicationException je) {
			log.error(je);
		}

		return topArticleSearchResultResultList;
	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo(TopArtifactSearchDTO topArticleSearchDTO) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(topArticleSearchDTO.getUrl());
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameters(topArticleSearchDTO));
		return requestInfo;
	}

	private List<NameValuePair> buildParameters(TopArtifactSearchDTO topArtifactSearchDTO) {
		List<NameValuePair> nameValuePairs = new ArrayList<>();
		nameValuePairs.add(new BasicNameValuePair("module", topArtifactSearchDTO.getModuleName()));
		nameValuePairs.add(new BasicNameValuePair("method", topArtifactSearchDTO.getMethodName()));
		nameValuePairs.add(new BasicNameValuePair("token_auth", topArtifactSearchDTO.getAuthToken()));
		nameValuePairs.add(new BasicNameValuePair("flat", topArtifactSearchDTO.getFlatSearch()));
		nameValuePairs.add(new BasicNameValuePair("format", topArtifactSearchDTO.getResponseFormat()));
		nameValuePairs.add(new BasicNameValuePair("idSite", topArtifactSearchDTO.getSiteId()));
		nameValuePairs.add(new BasicNameValuePair("segment", topArtifactSearchDTO.getSearchSegment()));
		nameValuePairs.add(new BasicNameValuePair("period", topArtifactSearchDTO.getSearchPeriod()));
		nameValuePairs.add(new BasicNameValuePair("date", topArtifactSearchDTO.getSearchDate()));

		if (!topArtifactSearchDTO.getRecordCount().equals("0")) {
			nameValuePairs.add(new BasicNameValuePair("filter_limit", topArtifactSearchDTO.getRecordCount()));
		}
		return nameValuePairs;
	}

	@Override
	public List<TopArtifactSearchResult> getMergedTopArticles(List<TopArtifactSearchResult> topArticleSearchResultResultList, String jCode) {
		List<TopArtifactSearchResult> topViewedArticles = new ArrayList<>();
		List<ArticleStats> getTopArticleStats = articleDao.getArchiveArticleStats(jCode);

		topArticleSearchResultResultList.stream().forEach(one -> {
			getTopArticleStats.stream().filter(two -> {
				return two.getJournalDoi().equals(one.getDoi());
			}).limit(1).forEach(two -> {
				one.setTotalCount(Integer.parseInt(one.getNb_hits()) + two.getTotal_download());
			});
		});

		for (ArticleStats articlestat : getTopArticleStats) {
			TopArtifactSearchResult topArtifactSearchResult = new TopArtifactSearchResult();
			topArtifactSearchResult.setDoi(articlestat.getJournalDoi());
			topArtifactSearchResult.setTotalCount(articlestat.getTotal_download());
			topArtifactSearchResult.setLabel("stat");
			topViewedArticles.add(topArtifactSearchResult);
		}
		topViewedArticles.addAll(topArticleSearchResultResultList);
		//topViewedArticles.sort(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed());
		return topViewedArticles;

	}

	@Override
	public List<TopArtifactSearchResult> getMergedTopArticlesForCipla(List<TopArtifactSearchResult> topArticleSearchResultResultList, String ciplaCategry) {
		List<TopArtifactSearchResult> topViewedArticles = new ArrayList<>();
		List<ArticleStats> getTopArticleStats = articleDao.getArchiveArticleStatsForCipla(ciplaCategry);

		topArticleSearchResultResultList.stream().forEach(one -> {
			getTopArticleStats.stream().filter(two -> {
				return two.getDoi().equals(one.getDoi());
			}).limit(1).forEach(two -> {
				one.setTotalCount(Integer.parseInt(one.getNb_hits()) + two.getTotal_download());
			});
		});

		for (ArticleStats articlestat : getTopArticleStats) {
			TopArtifactSearchResult topArtifactSearchResult = new TopArtifactSearchResult();
			topArtifactSearchResult.setDoi(articlestat.getDoi());
			topArtifactSearchResult.setTotalCount(articlestat.getTotal_download());
			topArtifactSearchResult.setLabel("stat");
			topViewedArticles.add(topArtifactSearchResult);
		}
		topViewedArticles.addAll(topArticleSearchResultResultList);
		topViewedArticles.sort(Comparator.comparing(TopArtifactSearchResult::getTotalCount).reversed());
		return topViewedArticles;

	}

	@SuppressWarnings("unchecked")
	@Override
	public List<TopArtifactSearchResult> getMostViewedSearchResults(int numberOfRecords, String infoType, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto) {
		List<TopArtifactSearchResult> genericIdList = new ArrayList<TopArtifactSearchResult>();
		List<Book> allBookList = null;
		List<Article> allArticleList = null;
		List<Video> allVideoList = null;
		List<Journal> allJournalList = null;
		try {
			
			if (infoType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			 if(sto!=null && sto.getUser()!=null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))){
					allBookList = bookDao.getMostViewedBookDetails(infoType, jCode, prevTwelveMonths, sto);
			 }	
	
			 else	if(sto!=null && sto.getUser()!=null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				 		allBookList = bookDao.getMostViewedBookDetails(infoType, jCode, prevTwelveMonths, sto);		
				 		allJournalList = journalDao.getMostViewedJournalDetails(Constants.INFO_TYPE_ARTICLE, jCode, prevTwelveMonths, sto);
					}
				else {
					allBookList = bookDao.getMostViewedBookDetails(infoType, jCode, prevTwelveMonths, sto);
					allJournalList = journalDao.getMostViewedJournalDetails(Constants.INFO_TYPE_ARTICLE, jCode, prevTwelveMonths, sto);
				}
			} else if (infoType.equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
				if (cacheEnabled) {
					String cacheKey = CacheUtil.createCacheKey("mostDownloadedArticle", String.valueOf(jCode));
					allArticleList = (List<Article>) memcacheClient.get(cacheKey);
				try {
					if(allArticleList == null ) {
					allArticleList = articleDao.getMostViewedArticleDetails(infoType, jCode, prevTwelveMonths);
					}
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, allArticleList);
					}catch (Exception e) {
						log.error("Class: TopArtifactSearchServiceImpl   Method: getMostViewedSearchResults() " + e);
					}
				}else {
					allArticleList = articleDao.getMostViewedArticleDetails(infoType, jCode, prevTwelveMonths);
				}
			} else if (infoType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
				if (cacheEnabled) {
					String cacheKey = CacheUtil.createCacheKey("mostDownloadedVideo",String.valueOf(jCode));
					allVideoList = (List<Video>) memcacheClient.get(cacheKey);
				try {
					if (allVideoList == null) {
						allVideoList = videoDAO.getMostViewedVideoDetails(infoType, jCode, prevTwelveMonths, sto);
					}	
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, allVideoList);
					}catch (Exception e) {
						log.error("Class: TopArtifactSearchServiceImpl   Method: getMostViewedSearchResults() " + e);
					}	
				}else {
					allVideoList = videoDAO.getMostViewedVideoDetails(infoType, jCode, prevTwelveMonths, sto);
				}
			}
			if (CollectionUtils.isNotEmpty(allVideoList)) {
				for(Video video : allVideoList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setVideoId(Long.toString(video.getVideoId()));
					artifactSearchResult.setTotalCount(video.getCount());
					genericIdList.add(artifactSearchResult);
				}
			}
			if (!CollectionUtils.isEmpty(allBookList)) {
				for(Book book : allBookList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setIsbn(book.getIsbn());
					artifactSearchResult.setTotalCount(book.getCount());
					genericIdList.add(artifactSearchResult);
				}
			}
			if (!CollectionUtils.isEmpty(allArticleList)) {
				for(Article article : allArticleList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setDoi(article.getArticleDoi());
					artifactSearchResult.setTotalCount(article.getCount());
					genericIdList.add(artifactSearchResult);
				}
			}
			if (!CollectionUtils.isEmpty(allJournalList)) {
				for(Journal journal : allJournalList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setDoi(journal.getJournalDOI());
					artifactSearchResult.setTotalCount(journal.getCount());
					artifactSearchResult.setJournalCode(journal.getJournalCode());  //SCHOLARSTOR-1781
					
					genericIdList.add(artifactSearchResult);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return genericIdList;
	}

	@Override
	public List<TopArtifactSearchResult> getMostViewedCiplaSearchResults(int numberOfRecords, String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup) {
		List<TopArtifactSearchResult> genericIdList = new ArrayList<TopArtifactSearchResult>();
		List<Book> allBookList = null;
		List<Article> allArticleList = null;
		List<Video> allVideoList = null;
		List<Journal> allJournalList = null;
		try {
			
			if (infoType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
				allBookList = bookDao.getMostViewedCiplaBookDetails(infoType, jCode, prevTwelveMonths, specialityGroup);
				allJournalList = journalDao.getMostViewedCiplaJournalDetails(Constants.INFO_TYPE_ARTICLE, jCode, prevTwelveMonths, specialityGroup);
			} else if (infoType.equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
				allArticleList = articleDao.getMostViewedArticleDetails(Constants.INFO_TYPE_ARTICLE, jCode, prevTwelveMonths);
			} else if (infoType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
				allVideoList = videoDAO.getMostViewedCiplaVideoDetails(infoType, jCode, prevTwelveMonths, specialityGroup);
			}
			if (CollectionUtils.isNotEmpty(allVideoList)) {
				for(Video video : allVideoList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setVideoId(Long.toString(video.getVideoId()));
					artifactSearchResult.setTotalCount(video.getCount());
					genericIdList.add(artifactSearchResult);
				}
			}
			if (!CollectionUtils.isEmpty(allBookList)) {
				for(Book book : allBookList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setIsbn(book.getIsbn());
					artifactSearchResult.setTotalCount(book.getCount());
					genericIdList.add(artifactSearchResult);
				}
			}
			if (!CollectionUtils.isEmpty(allArticleList)) {
				for(Article article : allArticleList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setDoi(article.getArticleDoi());
					artifactSearchResult.setTotalCount(article.getCount());
					genericIdList.add(artifactSearchResult);
				}
			}
			if (!CollectionUtils.isEmpty(allJournalList)) {
				for(Journal journal : allJournalList) {
					TopArtifactSearchResult artifactSearchResult = new TopArtifactSearchResult();
					artifactSearchResult.setDoi(journal.getJournalDOI());
					artifactSearchResult.setTotalCount(journal.getCount());
					genericIdList.add(artifactSearchResult);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return genericIdList;
	}

	
}
