package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.bo.ISearchBO;
import com.mps.common.comparator.SearchResultComparator;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.enums.CustomerType;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.common.service.webservice.ISearchService;
import com.mps.common.util.SolarSearchCntrl;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.SubscriptionScope;
import com.mps.common.webapp.util.SubscriptionSource;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionSet;

@Service("searchService")
public class SearchServiceImpl implements ISearchService {
	private static final Logger log = LogManager.getLogger(SearchServiceImpl.class);

	@Autowired
	private ISearchBO searchBo;

	@Autowired
	private HttpGateway httpGatewayImpl;

	@Autowired
	private ISubscriptionDao ISubscriptionDao;

	@Override
	public SearchResultResponse getSearchResults(HttpServletRequest request, SearchDTO searchDTO) {
		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		//1268-Solar
		if (sto != null && sto.getUser()!= null) {
			if((!sto.getUser().getCustomerType().equalsIgnoreCase("ENTPHARMA")) && (!sto.getUser().getCustomerType().equalsIgnoreCase("ORGANSPHARMA")) && (!sto.getUser().getCustomerType().equalsIgnoreCase("ORTHOPHARMA")) && (!sto.getUser().getCustomerType().equalsIgnoreCase("IMEDICINE")) && (!sto.getUser().getCustomerType().equalsIgnoreCase("OBGYNPHARMA"))) {
				if(SolarSearchCntrl.isbookCaseNonCiplaEnabled) {
			  setUserType(sto, searchDTO);
					}
				  }
				}
		else {
					if(SolarSearchCntrl.isbookCaseNonCiplaEnabled) {
						  setUserType(sto, searchDTO);
								}
				}
		
		List<Subscription> listOfSubscription = null;

		if (sto != null && sto.getUser() == null) {
			if (sto.getSubscriptionSet() != null) {
				for (SubscriptionSet subSet : sto.getSubscriptionSet()) {
					listOfSubscription = subSet.getSubscriptions(SubscriptionSource.All, SubscriptionScope.All);
					if (listOfSubscription != null && !listOfSubscription.isEmpty()) {
						break;
					}
				}
			}
		} else {
			if (sto != null && sto.getSubscriptionSet() != null) {
				for (SubscriptionSet subSet : sto.getSubscriptionSet()) {
					listOfSubscription = subSet.getSubscriptions(SubscriptionSource.User, SubscriptionScope.Journal);
					if (listOfSubscription != null && !listOfSubscription.isEmpty()) {
						break;
					}
				}
			}
		}

		JsonTransformer jsontransformer = new JsonTransformer();
		String queryString = null;
		SearchResultResponse searchResp = null;

		try {
			queryString = searchBo.advanceSearch(searchDTO);
			/*if (queryString.contains("*")) {
				queryString = queryString.replace("\"", "");
			}*/

			log.info("Query String : " + queryString);
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(queryString, searchDTO.getUrl(), searchDTO);

			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			//		log.info("Query String : " + jsonResultString);

			String resultList = searchBo.toAddLegends(jsonResultString);
//						log.info("Query String : " + resultList);

			searchResp = new SearchResultResponse();
			searchResp = jsontransformer.fromJson(resultList, SearchResultResponse.class);

			JSONObject resp = (JSONObject) new JSONObject(jsonResultString).get("response");
			int count = resp.getInt("numFound");
			searchResp.setNumFound(count);

		//	searchResp.setRes(searchBo.toAddSubsType(searchResp.getRes(), listOfSubscription));

			List<SearchResultFacet> mainTitleFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_TITLE);
			//List<SearchResultFacet> keywordFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_KEYWORD);
			List<SearchResultFacet> authorFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_AUTHOR);
			List<SearchResultFacet> subjectFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_SUBJECT);
			List<SearchResultFacet> subjectCategoryFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_SUBJECT_CATEGORY);
			List<SearchResultFacet> documentTypeFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_DOCUMENT_TYPE);
			List<SearchResultFacet> pubYearFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_PUB_YEAR);
			List<SearchResultFacet> bookTypeFacetList = searchBo.readFacets(jsonResultString, Constants.SOLR_FACET_BOOK_TYPE);
			searchResp.setMainTitleFacet(mainTitleFacetList);
			//searchResp.setKeywordFacet(keywordFacetList);
			searchResp.setAuthorFacet(authorFacetList);
			searchResp.setSubjectFacet(subjectFacetList);
			searchResp.setSubjectCategoryFacet(subjectCategoryFacetList);
			searchResp.setDocumentTypeFacet(documentTypeFacetList);
			searchResp.setPubYearFacet(pubYearFacetList);
			searchResp.setBookTypeFacet(bookTypeFacetList);
			if (StringUtils.isNotEmpty(searchDTO.getSearchKey())) {
				JSONObject highlitedJsonContent = new JSONObject(jsonResultString).getJSONObject("highlighting");
				SearchResultDTO searchResult = null;

				List<SearchResultDTO> searchResultList = searchResp.getRes();
				JSONArray hContentJsonArray = null;
				for (Iterator<SearchResultDTO> iterator = searchResultList.iterator(); iterator.hasNext();) {
					searchResult = iterator.next();
					if (!highlitedJsonContent.getJSONObject(searchResult.getId()).isNull("content")) {
						hContentJsonArray = highlitedJsonContent.getJSONObject(searchResult.getId()).getJSONArray("content");
						searchResult.setHighlightedContents(hContentJsonArray.get(0).toString());
					}
				}
			}
			return searchResp;

		} catch (HttpCommunicationException | JsonTransformerException | JSONException e) {
			log.error(e);
		}

		return searchResp;
	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo(String queryString, final String url, SearchDTO searchDTO) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(url);
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameteres(queryString, searchDTO));
		return requestInfo;
	}

	private List<NameValuePair> buildParameteres(String queryString, SearchDTO searchDTO) {
		String[] subject = null;
		String[] keyword = null;
		String[] author = null;
		String[] subjectCategory = null;
		/*
		String documentType = null;
		String pubYear = null;
		String toPubYear = null;
		*/
		String[] type = null;
		final String colon = "\"";
		if (StringUtils.isNotEmpty(searchDTO.getFilterSubject())) {
			subject = searchDTO.getFilterSubject().split(",");
		}
		if (StringUtils.isNotEmpty(searchDTO.getFilterkeyword())) {
			keyword = searchDTO.getFilterkeyword().split(",");
		}
		/*
		if (StringUtils.isNotEmpty(searchDTO.getPubYear())) {
			pubYear = searchDTO.getPubYear();
		}

		if (StringUtils.isNotEmpty(searchDTO.getToPubYear())) {
			toPubYear = searchDTO.getToPubYear();
		}

		if (StringUtils.isNotEmpty(searchDTO.getDocumentType())) {
			documentType = searchDTO.getDocumentType();
		}
		*/
		if (StringUtils.isNotEmpty(searchDTO.getFilterBookType())) {
			type = searchDTO.getFilterBookType().split(",");
		}

		if (StringUtils.isNotEmpty(searchDTO.getSubjectCategory())) {
			subjectCategory = searchDTO.getSubjectCategory().split(",");
		}

		if (StringUtils.isNotEmpty(searchDTO.getFilterAuthor())) {
			author = searchDTO.getFilterAuthor().split(",");
			author = StringUtils.stripAll(author);
		}

		List<NameValuePair> nameValuePairs = new ArrayList<>();
		if (!StringUtils.isEmpty(searchDTO.getFilterSearchKey())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, searchDTO.getFilterSearchKey()));

		}
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLAR_QUERY_CONSTANT, queryString));
		nameValuePairs.add(new BasicNameValuePair(Constants.JASON_RETURN_CONSTANT, Constants.JSON));
		if (StringUtils.isNoneEmpty(searchDTO.getFilterSubject())) {
			for (String subjects : subject) {
				nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_SUBJECT_STRING + ":" + colon + subjects + colon));
			}
		}
		if (StringUtils.isNotBlank(searchDTO.getFilterkeyword())) {
			for (String keywords : keyword) {
				nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_KEYWORD + ":" + colon + keywords + colon));
			}
		}
		if (StringUtils.isNotBlank(searchDTO.getFilterAuthor())) {
			for (String authors : author) {
				nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_AUTHOR + ":" + colon + authors + colon));
			}
		}
		if (StringUtils.isNotBlank(searchDTO.getFilterBookType())) {
			for (String types : type) {
				nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_BOOK_TYPE + ":" + colon + types + colon));
			}
		}

		if (StringUtils.isNotBlank(searchDTO.getPubYear()) && StringUtils.isNotBlank(searchDTO.getToPubYear())) {

			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_PUBYEAR + ":" + "[" + searchDTO.getPubYear() + " TO " + searchDTO.getToPubYear() + "]"));

		}

		else if (StringUtils.isNotBlank(searchDTO.getPubYear())) {

			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_PUBYEAR + ":" + colon + searchDTO.getPubYear() + colon));

		} else if (StringUtils.isNotBlank(searchDTO.getPubYear())) {

			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_DOCUMENT_CODE + ":" + colon + searchDTO.getDocumentCode() + colon));

		}

		if (StringUtils.isNotBlank(searchDTO.getDocumentType())) {

			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":" + colon + searchDTO.getDocumentType() + colon));

		}

		if (StringUtils.isNotBlank(searchDTO.getSubjectCategory())) {
			for (String subjectCat : subjectCategory) {
				nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, Constants.SOLR_FILTER_QUERY_SUBJECTCATEGORY + ":" + colon + subjectCat + colon));
			}
		}
		/*if (ArrayUtils.isNotEmpty(searchDTO.getSearchJournal())) {
			String[] jTitle = searchDTO.getSearchJournal();
			String[] jTitles = jTitle[0].split("!");
		
			if (jTitles.length != 14) {
				StringBuilder jTitleNameValuePair = new StringBuilder(Constants.SOLR_FACET_TITLE + ": ");
				if (jTitles.length == 1) {
					jTitleNameValuePair.append("(" + colon + jTitles[0] + colon + ")");
				} else {
					for (String tempTitle : jTitles) {
						if (jTitles[jTitles.length - 1].equals(tempTitle)) {
							jTitleNameValuePair.append(colon + tempTitle + colon + ")");
						} else {
							if (jTitleNameValuePair.toString().contains("(")) {
								jTitleNameValuePair.append(colon + tempTitle + colon + " OR ");
							} else {
								jTitleNameValuePair.append("(" + colon + tempTitle + colon + " OR ");
							}
						}
					}
				}
				if (StringUtils.isNotEmpty(jTitleNameValuePair.toString()) && !(Constants.SOLR_FACET_TITLE + ": ").equals(jTitleNameValuePair.toString())) {
					nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FILTER_QUERY_CONSTANT, jTitleNameValuePair.toString()));
				}
			}
		}*/

		if (StringUtils.isNotBlank(searchDTO.getStartCount())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.ROW_START_CONSTANT, searchDTO.getStartCount()));
		}
		if (StringUtils.isNotBlank(searchDTO.getRowCount())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.ROW_RETURN_CONSTANT, searchDTO.getRowCount()));
		} else {
			nameValuePairs.add(new BasicNameValuePair(Constants.ROW_RETURN_CONSTANT, Constants.ROW_COUNT));
		}
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET, Constants.SOLR_FACET_ACTIVE));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_TITLE));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_SUBJECT));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_KEYWORD));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_AUTHOR));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_SUBJECT_CATEGORY));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_SUBJECT));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_BOOK_TYPE));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_DOCUMENT_TYPE));
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_FIELD, Constants.SOLR_FACET_PUB_YEAR));
		/*
		 * if (!(Constants.SOLR_SORT_RELEVENCE).equalsIgnoreCase(searchDTO.getSort())) {
		 * //nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_SORT,
		 * searchDTO.getSort()));
		 * 
		 * //added Constants.SOLR_SORT_PUBYEAR_DESC to sort the result in descending
		 * order (JAYP-51) nameValuePairs.add(new
		 * BasicNameValuePair(Constants.SOLR_SORT, Constants.SOLR_SORT_PUBYEAR_ASC)); }
		 */
		if (StringUtils.isNotEmpty(searchDTO.getSort())
				&& !(Constants.SOLR_SORT_RELEVENCE).equalsIgnoreCase(searchDTO.getSort())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_SORT, searchDTO.getSort()));
		} else {
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_SORT, Constants.SOLR_SORT_PUBYEAR_DESC));
		}
		nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_FACET_MIN_COUNT, Constants.SOLR_FACET_MIN_VALUE));
		if (StringUtils.isNotEmpty(searchDTO.getSearchKey())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_HL_CONSTANT, Constants.SOLR_HL_CONSTANT_VALUE_TRUE));
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_HL_CONSTANT_FL, Constants.SOLR_HL_CONSTANT_FL_VALUE));
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_HL_CONSTANT_FRAG, Constants.SOLR_HL_CONSTANT_FRAG_VALUE_500));
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_HL_CONSTANT_SNIP, Constants.SOLR_HL_CONSTANT_SNIP_VALUE_5));
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_HL_CONSTANT_PRE, Constants.SOLR_HL_CONSTANT_PRE_VALUE));
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_HL_CONSTANT_POST, Constants.SOLR_HL_CONSTANT_POST_VALUE));
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_QF_CONSTANT, Constants.SOLR_QF_CONSTANT_VALUE));
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_PF_CONSTANT, Constants.SOLR_PF_CONSTANT_VALUE));
			//	nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_DEFTYPE_CONSTANT, Constants.SOLR_EDISMAX_CONSTANT_VALUE));
		}

		nameValuePairs.add(new BasicNameValuePair(Constants.JASON_RETURN_CONSTANT, Constants.JSON));

		return nameValuePairs;
	}

	private HttpGatewayRequestInfo getHttpOpenUrlGatewayRequestInfo(String queryString, final String url, SearchDTO searchDTO) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(url);
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildOpenUrlParameteres(queryString, searchDTO));
		return requestInfo;
	}

	private List<NameValuePair> buildOpenUrlParameteres(String queryString, SearchDTO searchDTO) {

		List<NameValuePair> nameValuePairs = new ArrayList<>();

		nameValuePairs.add(new BasicNameValuePair(Constants.SOLAR_QUERY_CONSTANT, queryString));
		nameValuePairs.add(new BasicNameValuePair(Constants.JASON_RETURN_CONSTANT, Constants.JSON));

		if (StringUtils.isNotBlank(searchDTO.getStartCount())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.ROW_START_CONSTANT, searchDTO.getStartCount()));
		}
		if (StringUtils.isNotBlank(searchDTO.getRowCount())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.ROW_RETURN_CONSTANT, searchDTO.getRowCount()));
		}
		if (StringUtils.isNotEmpty(searchDTO.getSort()) && !(Constants.SOLR_SORT_RELEVENCE).equalsIgnoreCase(searchDTO.getSort())) {
			nameValuePairs.add(new BasicNameValuePair(Constants.SOLR_SORT, searchDTO.getSort()));
		}

		return nameValuePairs;
	}

	@Override
	public SearchResultResponse getSimpleSearchResults(HttpServletRequest request, SearchDTO searchDTO) {
		//1268-Solar
		if (searchDTO.getCiplaGroup()!=null) {
			if((!searchDTO.getCiplaGroup().equalsIgnoreCase("ENTPHARMA")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("ORGANSPHARMA")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("ORTHOPHARMA")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("IMEDICINE")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("OBGYNPHARMA"))) {
				if(SolarSearchCntrl.isbookCaseNonCiplaEnabled) {
				SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
				setUserType(sto, searchDTO);	
			 }	
		  }
		}
		else {
			if(SolarSearchCntrl.isbookCaseNonCiplaEnabled) {
				SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
				setUserType(sto, searchDTO);	
			}	
		}
		JsonTransformer jsontransformer = new JsonTransformer();
		String queryString = null;
		SearchResultResponse searchResp = null;

		try {
			queryString = searchBo.advanceSearch(searchDTO);

			HttpGatewayRequestInfo requestInfo = getHttpOpenUrlGatewayRequestInfo(queryString, searchDTO.getUrl(), searchDTO);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);

			String resultList = searchBo.toAddLegends(jsonResultString);

			searchResp = new SearchResultResponse();
			searchResp = jsontransformer.fromJson(resultList, SearchResultResponse.class);

			//Set result count
			JSONObject resp = (JSONObject) new JSONObject(jsonResultString).get("response");
			int count = resp.getInt("numFound");
			searchResp.setNumFound(count);

			//Change Online publish date format
			List<SearchResultDTO> searchResultDTOs = searchResp.getRes();
			SearchResultDTO searchResultDTO;
			if (searchResultDTOs != null) {
				Iterator<SearchResultDTO> searchResultItr = searchResultDTOs.iterator();
				while (searchResultItr.hasNext()) {
					searchResultDTO = searchResultItr.next();
					if (StringUtils.isNotEmpty(searchResultDTO.getAopDate())) {
						searchResultDTO.setAopDate(LocalDateUtil.formatPartialDate(searchResultDTO.getAopDate().replace("T00:00:00Z", "")));
					}
					if (StringUtils.isNotEmpty(searchResultDTO.getOnlinePubDate())) {
						searchResultDTO.setOnlinePubDate(LocalDateUtil.formatPartialDate(searchResultDTO.getOnlinePubDate().replace("T00:00:00Z", "")));
					}
					if (StringUtils.isNotEmpty(searchResultDTO.getPrintPubDate())) {
						searchResultDTO.setPrintPubDate(LocalDateUtil.formatPartialDate(searchResultDTO.getPrintPubDate().replace("T00:00:00Z", "")));
					}
				}
			}

			return searchResp;
		} catch (HttpCommunicationException | JsonTransformerException | JSONException e) {
			log.error(e);
		}

		return searchResp;
	}
	//1268-Solar
	public void setUserType(SessionTrackingObject sto, SearchDTO searchDTO) {
			if ((sto != null && sto.getUser() != null)) {
				if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
					searchDTO.setCustomerType("Cipla");
				}
				else {
					searchDTO.setCustomerType("NonCipla");
				}
			}
			else {
				searchDTO.setCustomerType("NoOneLogin");
			}
		}

}
