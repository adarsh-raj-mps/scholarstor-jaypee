package com.mps.common.bo.impl;

import static com.mps.common.Constants.AND;
import static com.mps.common.Constants.OR;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.bo.ISearchBO;
import com.mps.common.enums.CustomerType;
import com.mps.common.enums.SolrSearchType;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.util.SolarSearchCntrl;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Journal;
import com.mps.journal.model.Subscription;
import com.mps.journal.service.JournalService;

@Service("SearchBO")
public class SearchBOImpl implements ISearchBO {

	@Autowired
	private JournalService journalService;

	private final JSONObject resultData = new JSONObject();

	@Override
	public String toAddLegends(String result) throws JSONException {
		JSONObject resp = (JSONObject) new JSONObject(result).get("response");
		JSONArray data = resp.getJSONArray("docs");

		return resultData.put("res", data).toString();
	}

	@Override
	public List<SearchResultDTO> toAddSubsType(List<SearchResultDTO> result, List<Subscription> subsList) throws JSONException {
		StringBuilder strCsv = new StringBuilder();
		for (Iterator<SearchResultDTO> iterator = result.iterator(); iterator.hasNext();) {
			strCsv.append("'").append(iterator.next().getId()).append("'").append(iterator.hasNext() ? "," : "");
		}

		List<SearchResultDTO> searchResultDtoList = new ArrayList<>();

		if (StringUtils.isNotEmpty(strCsv)) {
			List<SearchResultDTO> resultWithType = new ArrayList<>();
			Journal journal;
			LabelValue journalIds;
			Long journalId = 0L;
			for (SearchResultDTO searchs : result) {
				//Change old Journal Title to new Journal Title and Access type
				journalIds = journalService.getChangedJournalIdByTitle(searchs.getDocumentCode());
				if (journalIds != null) {
					if (Integer.parseInt(journalIds.getValue()) != 0) {
						journalId = Long.parseLong(journalIds.getValue());
					} else {
						journalId = Long.parseLong(journalIds.getLabel());
					}
				}
				journal = journalService.getJournalDetailById(journalId);
				if (journal != null && !journal.getJournalTitle().equals(searchs.getMainTitle())) {
					searchs.setMainTitle(journal.getJournalTitle());
				}
				resultWithType.add(searchs);
			}

			if (CollectionUtils.isNotEmpty(result)) {
				for (SearchResultDTO search : resultWithType) {
					searchResultDtoList.add(search);
				}
			} else if (CollectionUtils.isNotEmpty(subsList)) {
				for (SearchResultDTO search : resultWithType) {
					/*for (Subscription sub : subsList) {
						if (articleMap.get(search.getId()) != null && articleMap.get(search.getId()).equalsIgnoreCase(Constants.ARTICLE_STRATEGY_TYPE_PAID) && sub.getJournalCode().equalsIgnoreCase(search.getDocumentCode())) {
							search.setAccessType("SUBSCRIBED");
							break;
						}
					}*/
					searchResultDtoList.add(search);
				}
			} else {
				searchResultDtoList = resultWithType;
			}
		} else {
			searchResultDtoList = result;
		}

		return searchResultDtoList;
	}

	@Override
	public String advanceSearch(SearchDTO searchDTO) {
		/* "subject" -> SubjectCategoryAction
		   "all"     -> PublicationAction
		   "id"      -> ContentRenderAction
		 */
		if (StringUtils.isNotEmpty(searchDTO.getKeywordOpt())) {
			if (searchDTO.getKeywordOpt().equals("subject") || searchDTO.getKeywordOpt().equals("id") || searchDTO.getKeywordOpt().equals("authors") || searchDTO.getKeywordOpt().equals("keywords") /*|| searchDTO.getKeywordOpt().equals("all")*/) {
				final String colon = "\"";
				String searchOption = searchDTO.getSearchOpt();
				StringBuilder searchTerm = new StringBuilder(searchDTO.getSearchKey());
				String searchTerm1 = searchTerm.toString();
				StringBuilder splittedSearchTerm = new StringBuilder();

				if (searchOption.equalsIgnoreCase("any")) {
					if (searchTerm.toString().contains(" ")) {
						String[] searchTerms = searchTerm1.split(" ");
						for (int i = 0; i < searchTerms.length; i++) {
							splittedSearchTerm = splittedSearchTerm.append(colon).append(searchTerms[i]).append(colon);
							if (i != searchTerms.length - 1) {
								splittedSearchTerm.append(OR);
							}
						}
					}
				} else if (searchOption.equalsIgnoreCase("phrasearticle")) {
					splittedSearchTerm = splittedSearchTerm.append(colon).append(searchTerm1).append(colon);
				} else if (searchOption.equalsIgnoreCase("phrase")) {
					splittedSearchTerm = splittedSearchTerm.append(searchTerm1);
				} else {
					if (searchTerm.toString().contains(" ")) {
						String[] searchTerms = searchTerm1.split(" ");
						for (int i = 0; i < searchTerms.length; i++) {
							splittedSearchTerm = splittedSearchTerm.append(searchTerms[i]);
							if (i != searchTerms.length - 1) {
								splittedSearchTerm.append(AND);
							}
						}
					} else {
						splittedSearchTerm = searchTerm;
					}
				}
				searchDTO.setAllWords(splittedSearchTerm.toString());
			}
		}

		String queryString = createSolrQuery(searchDTO);
		return queryString;

	}

	/**
	 * Method Name : createSolrQuery Description : method creates Solr complete
	 * query
	 *
	 * @author :
	 * @param SearchDetailDTO
	 *            searchDTO
	 * @return String
	 */
	private static String createSolrQuery(SearchDTO searchDTO) {
		String returnStr = null;

		if (searchDTO != null) {
			SolrSearchType solrSearchType = SolrSearchType.valueOf(SolrSearchType.class, searchDTO.getSearchType());

			switch (solrSearchType) {
			case SIMPLE: {
				returnStr = simpleSearch(searchDTO);
				break;
			}
			case ADVANCED: {
				returnStr = advancedSearch(searchDTO);
				break;
			}

			case BOOLEAN: {
				returnStr = booleanSearch(searchDTO);
				break;
			}

			case SUBJECT: {
				returnStr = subjectSearch(searchDTO);
				break;
			}
			case SUBJECTCATEGORY: {
				returnStr = subjectCategorySearch(searchDTO);
				break;
			}
			case DOCUMENTTYPE: {
				returnStr = documentTypeSearch(searchDTO);
				break;
			}
			case PUBYEAR: {
				returnStr = pubYearSearch(searchDTO);
				break;
			}
			case TYPE: {
				returnStr = typeSearch(searchDTO);
				break;
			}
			case KEYWORD: {
				returnStr = keywordSearch(searchDTO);
				break;
			}
			case AUTHOR: {
				returnStr = authorSearch(searchDTO);
				break;
			}
			case OPENURL: {
				returnStr = openurlSearch(searchDTO);
				break;
			}
			}
		}

		return returnStr;
	}

	private static String simpleSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		if (searchDTO.getSearchKey().contains("/") && searchDTO.getSearchKey().contains(".")) {
			completeQuery.append("( id:(" + searchDTO.getSearchKey() + ")" + OR);
			completeQuery.append(" doi:(" + searchDTO.getSearchKey() + ")" + OR);
			completeQuery.append(" issn:(" + searchDTO.getSearchKey() + ")" + OR);
			completeQuery.append(" isbn:(" + searchDTO.getSearchKey() + ") ) " + AND);
		} else {
			completeQuery.append("(" + searchDTO.getSearchKey() + OR);
			completeQuery.append(" id:(" + searchDTO.getSearchKey() + ")" + OR);
			completeQuery.append(" doi:(" + searchDTO.getSearchKey() + ")" + OR);
			completeQuery.append(" issn:(" + searchDTO.getSearchKey() + ")" + OR);
			completeQuery.append(" title:(" + searchDTO.getSearchKey() + ")" + OR);		//adding title: to search specifically 
			completeQuery.append(" author:(" + searchDTO.getSearchKey() + ")" + OR);   //adding Author to search by author name JAYPEE-1707
			completeQuery.append(" isbn:(" + searchDTO.getSearchKey() + ") )" + AND);

		}
		if (searchDTO.getDocumentCode() != null && !searchDTO.getDocumentCode().equalsIgnoreCase("")) {
			completeQuery.append(Constants.SOLR_DOCUMENT_CODE + ":(" + searchDTO.getDocumentCode() + ")" + AND);
		}
		
		  if (searchDTO.getCiplaGroup() != null &&  !searchDTO.getCiplaGroup().equalsIgnoreCase("")) {
		  completeQuery.append(Constants.SOLR_CIPLASPECIALITY_GROUP + ":(" +  searchDTO.getCiplaGroup() + ")" + AND); 
		  }
		 

		if (searchDTO.getArticleStatus() != null && !searchDTO.getArticleStatus().equalsIgnoreCase("")) {
			completeQuery.append(Constants.SOLR_DOCUMENT_STATUS + ":(" + searchDTO.getArticleStatus() + ")" + AND);
		}
		
		
		//1268	-solar
		if (searchDTO.getCiplaGroup()!=null) {
			if((!searchDTO.getCiplaGroup().equalsIgnoreCase("ENTPHARMA")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("ORGANSPHARMA")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("ORTHOPHARMA")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("IMEDICINE")) && (!searchDTO.getCiplaGroup().equalsIgnoreCase("OBGYNPHARMA"))) {
				if(SolarSearchCntrl.isbookCaseNonCiplaEnabled) {
					bookCaseForNonCiplaAndOnlyBookCase(completeQuery, searchDTO); 
				}
			}
		}
		else {
			if(SolarSearchCntrl.isbookCaseNonCiplaEnabled) {
				bookCaseForNonCiplaAndOnlyBookCase(completeQuery, searchDTO); 
			}
		}
		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String authorSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		String searchWords = searchDTO.getAllWords();
		searchWords = wildCardCorrection(searchWords);
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("id")) {
			completeQuery.append("id:(" + searchWords + ")" + AND);
		}
		//search for authors
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("authors")) {
			completeQuery.append("author:(" + searchWords + ")" + AND);
		}
		//Cipla Group
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append("ciplaGroup :(" + searchDTO.getCiplaGroup() + ")" + AND);
		}
		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_STATUS + ":(" + searchDTO.getArticleStatus() + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String keywordSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		String searchWords = searchDTO.getAllWords();
		searchWords = wildCardCorrection(searchWords);
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("id")) {
			completeQuery.append("id:(" + searchWords + ")" + AND);
		}

		//search for keywords
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("keywords")) {
			completeQuery.append("keywords:(" + searchWords + ")" + AND);
		}
		//Cipla Group
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append("ciplaGroup :(" + searchDTO.getCiplaGroup() + ")" + AND);
		}
		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_STATUS + ":(" + searchDTO.getArticleStatus() + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String documentTypeSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		String searchWords = searchDTO.getAllWords();
		searchWords = wildCardCorrection(searchWords);
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("id")) {
			completeQuery.append("id:(" + searchWords + ")" + AND);
		}
		//search for authors
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("documentType")) {
			completeQuery.append("documentType:(" + searchWords + ")" + AND);
		}
		//Cipla Group
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append("ciplaGroup :(" + searchDTO.getCiplaGroup() + ")" + AND);
		}
		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(" article_status:(" + searchDTO.getArticleStatus() + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String pubYearSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		String searchWords = searchDTO.getAllWords();
		searchWords = wildCardCorrection(searchWords);
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("id")) {
			completeQuery.append("id:(" + searchWords + ")" + AND);
		}
		//search for authors
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("pubYear")) {
			completeQuery.append("pubyear:(" + searchWords + ")" + AND);
		}
		//Cipla Group
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append("ciplaGroup :(" + searchDTO.getCiplaGroup() + ")" + AND);
		}
		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(" article_status:(" + searchDTO.getArticleStatus() + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String typeSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		String searchWords = searchDTO.getAllWords();
		searchWords = wildCardCorrection(searchWords);
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("id")) {
			completeQuery.append("isbn:(" + searchWords + ")" + AND);
		}
		//search for authors
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("type")) {
			completeQuery.append("type:(" + searchWords + ")" + AND);
		}

		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append("ciplaGroup :(" + searchDTO.getCiplaGroup() + ")" + AND);
		}
		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(" article_status:(" + searchDTO.getArticleStatus() + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String subjectCategorySearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		String searchWords = searchDTO.getAllWords();
		searchWords = wildCardCorrection(searchWords);
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("id")) {
			completeQuery.append("id:(" + searchWords + ")" + AND);
		}
		//search for authors
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("subjectCategory")) {
			completeQuery.append("subjectCategory:(" + searchWords + ")" + AND);
		}
		//Cipla
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append("ciplaGroup :(" + searchDTO.getCiplaGroup() + ")" + AND);
		}

		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(" article_status:(" + searchDTO.getArticleStatus() + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String advancedSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();

		final String colon = "\"";
		/*
		String frmDate = searchDTO.getFrmDate();
		String toDate = searchDTO.getToDate();
		String dateOption = null;
		String[] searchJournal = searchDTO.getSearchJournal();*/
		String[] keyword = null;

		String[] authors = null;
		String[] title = null;

		if (StringUtils.isNotBlank(searchDTO.getKeyword())) {
			keyword = searchDTO.getKeyword().split(",");
		}

		if (StringUtils.isNotBlank(searchDTO.getKeyword())) {
			keyword = searchDTO.getKeyword().split(",");
		}
		if (StringUtils.isNotBlank(searchDTO.getAuthors())) {
			authors = searchDTO.getAuthors().trim().split(",");
		}
		if (StringUtils.isNotBlank(searchDTO.getArticletitle())) {
			title = searchDTO.getArticletitle().split(" or ");
		}
		/*if (StringUtils.isNotBlank(searchDTO.getDateOptions())) {
			dateOption = searchDTO.getDateOptions().replaceAll(",", "").trim();
		}*/
		//Search By Search Key

		if (StringUtils.isNotBlank(searchDTO.getSearchKey())) {
			if (searchDTO.getSearchKey().contains("/") && searchDTO.getSearchKey().contains(".")) {
				searchDTO.setId(searchDTO.getSearchKey());
				searchDTO.setSearchKey("");
			} else {
				completeQuery.append("(" + searchDTO.getSearchKey().trim() + OR);
				completeQuery.append(" id:(" + searchDTO.getSearchKey() + ")" + OR);
				completeQuery.append(" doi:(" + searchDTO.getSearchKey() + ")" + OR);
				completeQuery.append(" issn:(" + searchDTO.getSearchKey() + ")" + OR);
				completeQuery.append(" title:(" + searchDTO.getSearchKey() + ")" + OR);		//adding title: to search specifically
				completeQuery.append(" author:(" + searchDTO.getSearchKey() + ")" + OR);   //adding Author to search by author name JAYPEE-1707
				completeQuery.append(" isbn:(" + searchDTO.getSearchKey() + ") )" + AND);
			}
		}

		//Search By DOI
		if (StringUtils.isNotBlank(searchDTO.getId())) {
			completeQuery.append("( id:(\"" + searchDTO.getId() + "\")" + OR);
			completeQuery.append(" doi:(" + searchDTO.getId() + ")" + OR);
			completeQuery.append(" issn:(" + searchDTO.getId() + ")" + OR);
			completeQuery.append(" isbn:(" + searchDTO.getId() + ") )" + AND);
		}
		//Search By Author
		if (ArrayUtils.isNotEmpty(authors)) {
			StringBuilder appendAuthors = new StringBuilder();
			if (authors.length > 1) {
				for (int i = 0; i < authors.length; i++) {
					appendAuthors.append(colon + authors[i] + colon);
				}
				completeQuery.append(" author:(" + StringUtils.removeEnd(appendAuthors.toString(), AND) + ")" + AND);
			} else {
				completeQuery.append(" author:(" + colon + authors[0] + colon + ")" + AND);
			}
		}

		//Search By Volume
		if (StringUtils.isNotBlank(searchDTO.getVolume())) {
			completeQuery.append(" volume:(" + searchDTO.getVolume() + ")" + AND);
		}
		//Search By Issue
		if (StringUtils.isNotBlank(searchDTO.getIssue())) {
			completeQuery.append(" issue:(" + searchDTO.getIssue() + ")" + AND);
		}

		if (StringUtils.isNotBlank(searchDTO.getIssn())) {
			completeQuery.append(" isbn:(" + searchDTO.getIssn() + OR + " issn :" + searchDTO.getIssn() + ")" + AND);
		}
		//Search By First Page
		if (StringUtils.isNotBlank(searchDTO.getFirstPage())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_FIRSTPAGE + ":(" + searchDTO.getFirstPage() + ")" + AND);
		}
		//Search By Journal Code
		if (StringUtils.isNotBlank(searchDTO.getDocumentCode())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_CODE + ":(" + colon + searchDTO.getDocumentCode() + colon + ")" + AND);
		}

		//Search by speciality

		if (StringUtils.isNotBlank(searchDTO.getSubject())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_SUBJECT_STRING + ":(" + colon + searchDTO.getSubject() + colon + ")" + AND);
		}
		if (StringUtils.isNotBlank(searchDTO.getBookType())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_BOOK_TYPE + ":(" + searchDTO.getBookType() + ")" + AND);
		}
		//Search By Article Title
		if (ArrayUtils.isNotEmpty(title)) {
			StringBuilder appendTitle = new StringBuilder();
			if (title.length > 1) {
				for (String articleTitle : title) {
					appendTitle.append(colon + articleTitle.trim() + colon + " OR ");
				}
				completeQuery.append(" title:(" + StringUtils.removeEnd(appendTitle.toString(), " OR ") + ")" + AND);
			} else {
				completeQuery.append(" title:(" + colon + title[0] + colon + ")" + AND);
			}
		}

		// Search By Journal
		/*if (ArrayUtils.isNotEmpty(searchDTO.getSearchJournal())) {
		
			String[] searchJournal = searchDTO.getSearchJournal()[0].split("!");
		
			if (searchJournal.length != 14) {
				if (searchJournal.length == 1) {
					completeQuery.append(Constants.SOLR_DOCUMENT_MAINTITLE + ":(" + colon + searchJournal[0] + colon + ")" + AND);
				} else {
					StringBuilder appendJcode = new StringBuilder();
					for (String jrn : searchJournal) {
						appendJcode.append(colon + jrn + colon + ",");
					}
					completeQuery.append(Constants.SOLR_DOCUMENT_MAINTITLE + ":(" + StringUtils.removeEnd(appendJcode.toString(), ",") + ")" + AND);
				}
			}
		
					StringBuilder appendJcode = new StringBuilder();
						if (searchJournal[0] != "" && searchJournal[0].split("!").length > 2) {
							completeQuery.append(" jtitle:(" + "*:*" + ")" + AND);
						} else if (searchJournal.length > 1) {
							for (int i = 0; i < searchJournal.length; i++) {
								appendJcode.append(colon + searchJournal[i] + colon + ",");
							}
							completeQuery.append(" jtitle:(" + StringUtils.removeEnd(appendJcode.toString(), ",") + ")" + AND);
						} else {
							completeQuery.append(" jtitle:(" + colon + searchJournal[0] + colon + ")" + AND);
						}
		}*/

		//Search By Publication Date
		//search for last week
		/*	if (dateOption != null && dateOption.equalsIgnoreCase(Constants.LAST_WEEK)) {
				completeQuery.append(Constants.SOLR_DOCUMENT_ONLINEPUBDATE + ":[NOW-7DAY/DAY TO NOW]" + AND);
			}
			//search for last month
			else if (dateOption != null && dateOption.equalsIgnoreCase(Constants.LAST_MONTH)) {
				completeQuery.append(Constants.SOLR_DOCUMENT_ONLINEPUBDATE + ":[NOW-1MONTHS/DAY TO NOW]" + AND);
			}
			//search for last 6 month
			else if (dateOption != null && dateOption.equalsIgnoreCase(Constants.LAST_SIX_MONTH)) {
				completeQuery.append(Constants.SOLR_DOCUMENT_ONLINEPUBDATE + ":[NOW-6MONTHS/DAY TO NOW]" + AND);
			}
			//search for last 1 year
			else if (dateOption != null && dateOption.equalsIgnoreCase(Constants.LAST_YEAR)) {
				completeQuery.append(Constants.SOLR_DOCUMENT_ONLINEPUBDATE + ":[NOW-1YEAR/DAY TO NOW/DAY+1DAY]" + AND);
			} else if (StringUtils.isNotBlank(frmDate) && StringUtils.isBlank(toDate)) {
				completeQuery.append(Constants.SOLR_DOCUMENT_ONLINEPUBDATE + ":[" + frmDate + " TO *]" + AND);
			} else if (StringUtils.isBlank(frmDate) && StringUtils.isNotBlank(toDate)) {
				completeQuery.append(Constants.SOLR_DOCUMENT_ONLINEPUBDATE + ":[* TO " + toDate + "] " + AND);
			} else if (StringUtils.isNotBlank(frmDate) && StringUtils.isNotBlank(toDate)) {
				completeQuery.append(Constants.SOLR_DOCUMENT_ONLINEPUBDATE + ":[" + frmDate + " TO " + toDate + "]" + AND);
			}*/

		//Search by keyword
		if (ArrayUtils.isNotEmpty(keyword)) {
			StringBuilder appendKeyword = new StringBuilder();
			if (keyword.length > 1) {
				for (int i = 0; i < keyword.length; i++) {
					appendKeyword.append(colon + keyword[i] + colon);
				}
				completeQuery.append(" keywords:(" + StringUtils.removeEnd(appendKeyword.toString(), AND) + ")" + AND);
			} else {
				completeQuery.append(" keywords:(" + colon + keyword[0] + colon + ")" + AND);
			}
		}
		
		//1268
		if((SolarSearchCntrl.isOnlyCiplaEnabled)) {//As well disable all SolarSearchCntrl check
			nonBlankAndBlankBookCases(completeQuery, searchDTO);				
		}
		
		//orignal
		//Document Type
		if(!(SolarSearchCntrl.isOnlyCiplaEnabled)) {//As well disable all SolarSearchCntrl check
		if (StringUtils.isNotBlank(searchDTO.getDocumentType())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + searchDTO.getDocumentType() + ")" + AND);
		}
		}
		//Cipla Group
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append(Constants.SOLR_CIPLASPECIALITY_GROUP + ":(" + searchDTO.getCiplaGroup() + ")" + AND);
		}

		//SubjectCategory
		if (StringUtils.isNotBlank(searchDTO.getSubjectCategory())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_SUBJECTCATEGORY + ":(" + searchDTO.getSubjectCategory() + ")" + AND);
		}

		if (StringUtils.isNotBlank(searchDTO.getPubYear()) && StringUtils.isNotBlank(searchDTO.getToPubYear())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_PUBYEAR + ":[" + searchDTO.getPubYear() + " TO " + searchDTO.getToPubYear() + "]" + AND);
		} else if (StringUtils.isNotBlank(searchDTO.getPubYear())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_PUBYEAR + ":(" + searchDTO.getPubYear() + ")" + AND);
		}

		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_STATUS + ":(" + searchDTO.getArticleStatus() + ")" + AND);
		}
		if (StringUtils.isNotBlank(searchDTO.getJournalFlag())) {
			completeQuery.append("contentType" + ":(" + Constants.ALERT_TYPE_JOURNAL + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String booleanSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();

		final String colon = "\"";

		String[] keyword = null;
		String[] authors = null;
		String[] title = null;

		if (StringUtils.isNotBlank(searchDTO.getKeyword())) {
				keyword = searchDTO.getKeyword().split(",");
		}
		if (StringUtils.isNotBlank(searchDTO.getAuthors())) {
			authors = searchDTO.getAuthors().trim().split(",");
		}
		if (StringUtils.isNotBlank(searchDTO.getArticletitle())) {
			title = searchDTO.getArticletitle().split(" or ");
		}

		//Search By Search Key

		// Search By Journal
		/*if (ArrayUtils.isNotEmpty(searchDTO.getSearchJournal())) {
		
			String[] searchJournal = searchDTO.getSearchJournal()[0].split("!");
		
			if (searchJournal.length != 14) {
				if (searchJournal.length == 1) {
					completeQuery.append(Constants.SOLR_DOCUMENT_MAINTITLE + ":(" + colon + searchJournal[0] + colon + ")" + AND);
				} else {
					StringBuilder appendJcode = new StringBuilder();
					for (String jrn : searchJournal) {
						appendJcode.append(colon + jrn + colon + ",");
					}
					completeQuery.append(Constants.SOLR_DOCUMENT_MAINTITLE + ":(" + StringUtils.removeEnd(appendJcode.toString(), ",") + ")" + AND);
				}
			}
			//Search By Journal Code
			if (StringUtils.isNotBlank(searchDTO.getJournalCode())) {
				completeQuery.append(Constants.SOLR_DOCUMENT_CODE + ":(" + colon + searchDTO.getJournalCode() + colon + ")" + AND);
			}
		
					StringBuilder appendJcode = new StringBuilder();
						if (searchJournal[0] != "" && searchJournal[0].split("!").length > 2) {
							completeQuery.append(" jtitle:(" + "*:*" + ")" + AND);
						} else if (searchJournal.length > 1) {
							for (int i = 0; i < searchJournal.length; i++) {
								appendJcode.append(colon + searchJournal[i] + colon + ",");
							}
							completeQuery.append(" jtitle:(" + StringUtils.removeEnd(appendJcode.toString(), ",") + ")" + AND);
						} else {
							completeQuery.append(" jtitle:(" + colon + searchJournal[0] + colon + ")" + AND);
						}
		}*/

		//Search By Publication Date
		//search for last week

		//completeQuery.append(" ( ");	//SCHOLARSTOR-1150
		
		//1268
		if((SolarSearchCntrl.isOnlyCiplaEnabled)) {//As well disable all SolarSearchCntrl check
			nonBlankAndBlankBookCases(completeQuery, searchDTO);				
		}		
		
		 // orignal
		//Document Type
		if(!(SolarSearchCntrl.isOnlyCiplaEnabled)) {//As well disable all SolarSearchCntrl check
		if (StringUtils.isNotBlank(searchDTO.getDocumentType())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + searchDTO.getDocumentType() + ")" + searchDTO.getDocumentTypeOption() + " ");
		}
		}
		
		
		//Search by category

		if (StringUtils.isNotBlank(searchDTO.getSubject())) {
					completeQuery.append(" " + Constants.SOLR_FILTER_QUERY_SUBJECT + ":(" + searchDTO.getSubject() + ")" + (searchDTO.getSpecialityOption() !=null ? searchDTO.getSpecialityOption():AND));
		}

		//Search By ISBN
		if (StringUtils.isNotBlank(searchDTO.getIssn())) {
			completeQuery.append(" isbn:(" + searchDTO.getIssn() + OR + " issn :" + searchDTO.getIssn() + ")" + searchDTO.getIsbnOption() + " ");
		}
		//Search by keyword
				if (ArrayUtils.isNotEmpty(keyword)) {
					StringBuilder appendKeyword = new StringBuilder();
					if (keyword.length > 1) {
						for (int i = 0; i < keyword.length; i++) {
							appendKeyword.append(colon + keyword[i] + colon);
						}
						completeQuery.append(" keywords:(" + StringUtils.removeEnd(appendKeyword.toString(), searchDTO.getKeywordOption()) + ")" + searchDTO.getKeywordOption() + " ");
					} else {
						completeQuery.append(" keywords:(" + colon + keyword[0] + colon + ")" + searchDTO.getKeywordOption() + " ");
					}
				}

		//Search By Article Title
		if (ArrayUtils.isNotEmpty(title)) {
			StringBuilder appendTitle = new StringBuilder();
			if (title.length > 1) {
				for (String articleTitle : title) {
					appendTitle.append(colon + articleTitle.trim() + colon + " OR ");
				}
				completeQuery.append(" title:(" + StringUtils.removeEnd(appendTitle.toString(), " OR ") + ")" + searchDTO.getArticleTitleOption());
			} else {
				completeQuery.append(" title:(" + colon + title[0] + colon + ")" + searchDTO.getArticleTitleOption());
			}
		}
		//Search By Author
		if (ArrayUtils.isNotEmpty(authors)) {
			StringBuilder appendAuthors = new StringBuilder();
			if (authors.length > 1) {
				for (int i = 0; i < authors.length; i++) {
					appendAuthors.append(colon + authors[i] + colon);
				}
				completeQuery.append(" author:(" + StringUtils.removeEnd(appendAuthors.toString(), searchDTO.getAuthorsOption()) + ")" + searchDTO.getAuthorsOption() + "");
			} else {
				completeQuery.append(" author:(" + colon + authors[0] + colon + ")" + searchDTO.getAuthorsOption() + " ");
			}
		}

		//Search By DOI
		if (StringUtils.isNotBlank(searchDTO.getId())) {
			completeQuery.append("( id:(\"" + searchDTO.getId() + "\")" + OR);
			completeQuery.append(" doi:(" + searchDTO.getId() + ")" + OR);
			completeQuery.append(" issn:(" + searchDTO.getId() + ")" + OR);
			completeQuery.append(" isbn:(" + searchDTO.getId() + ") )" + searchDTO.getDoiOption() + " ");
		}
		//Search By Volume
		if (StringUtils.isNotBlank(searchDTO.getVolume())) {
			completeQuery.append(" volume:(" + searchDTO.getVolume() + ")" + searchDTO.getVolumeOption() + " ");
		}
		//Search By Issue
		if (StringUtils.isNotBlank(searchDTO.getIssue())) {
			completeQuery.append(" issue:(" + searchDTO.getIssue() + ")" + AND);
		}
		if (StringUtils.isNotBlank(searchDTO.getPubYear()) && StringUtils.isNotBlank(searchDTO.getToPubYear())) {
			completeQuery.append(" " + Constants.SOLR_FILTER_QUERY_PUBYEAR + ":[" + searchDTO.getPubYear() + " TO " + searchDTO.getToPubYear() + "]" + searchDTO.getPubYearOption() + "");
		}else if (StringUtils.isNotBlank(searchDTO.getPubYear())) {
			completeQuery.append(" " + Constants.SOLR_FILTER_QUERY_PUBYEAR + ":(" + searchDTO.getPubYear() + ")" + searchDTO.getPubYearOption() + "");
		}


		StringBuilder  openParanthesis = new StringBuilder();
		openParanthesis.append("( ");
		String checkEndIndex = completeQuery.toString().trim();
		if (checkEndIndex.endsWith("AND")) {
			completeQuery = openParanthesis.append(completeQuery);
			int index = completeQuery.lastIndexOf("AND");
			completeQuery.replace(index, completeQuery.length() + index, ") AND ");
		} else if (checkEndIndex.endsWith("OR")) {
			completeQuery = openParanthesis.append(completeQuery);
			int index = completeQuery.lastIndexOf("OR");
			completeQuery.replace(index, completeQuery.length() + index, ") OR ");
		} else if (checkEndIndex.endsWith("AND NOT")) {
			completeQuery = openParanthesis.append(completeQuery);
			int index = completeQuery.lastIndexOf("AND NOT");
			completeQuery.replace(index, completeQuery.length() + index, ") AND ");

		}

		//Search By First Page
		if (StringUtils.isNotBlank(searchDTO.getFirstPage())) {
			completeQuery.append(" " + Constants.SOLR_DOCUMENT_FIRSTPAGE + ":(" + searchDTO.getFirstPage() + ")" + AND);

		}

		//Cipla Group
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append(" " + Constants.SOLR_CIPLASPECIALITY_GROUP + ":(" + searchDTO.getCiplaGroup() + ")" + AND);

		}
			if (StringUtils.isNotBlank(searchDTO.getBookType())) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_BOOK_TYPE + ":(" + searchDTO.getBookType() + ")" + AND);
		}
	
		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			//completeQuery.append(" " + Constants.SOLR_DOCUMENT_STATUS + ":(" + searchDTO.getArticleStatus() + ")" + AND);
			completeQuery.append(" " + Constants.SOLR_DOCUMENT_STATUS + ":(" + StringUtils.removeEnd(searchDTO.getArticleStatus(), ",") + ")" + AND);

		}
		if (StringUtils.isNotBlank(searchDTO.getJournalFlag())) {
			completeQuery.append("contentType" + ":(" + Constants.ALERT_TYPE_JOURNAL + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String subjectSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();

		String searchWords = searchDTO.getAllWords();
		searchWords = wildCardCorrection(searchWords);
		if (searchDTO.getKeywordOpt().equalsIgnoreCase("subject")) {
			completeQuery.append("subject:(" + searchWords + ")" + AND);
		}

		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append(Constants.SOLR_CIPLASPECIALITY_GROUP + ":(" + searchDTO.getCiplaGroup() + ")" + AND);

		}
		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_STATUS + ":(" + searchDTO.getArticleStatus() + ")" + AND);

		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	private static String openurlSearch(SearchDTO searchDTO) {
		StringBuilder completeQuery = new StringBuilder();
		//Search By Id
		if (StringUtils.isNotBlank(searchDTO.getId())) {
			completeQuery.append("id:(" + searchDTO.getId() + ")" + AND);
		}

		// Issn
		if (StringUtils.isNotBlank(searchDTO.getIssn())) {
			completeQuery.append("id:(" + searchDTO.getIssn() + ")" + AND);
		}

		// Article Title
		if (StringUtils.isNotBlank(searchDTO.getArticletitle())) {
			completeQuery.append("title:(\"" + searchDTO.getArticletitle() + "\")" + AND);
		}
		//Cipla Group
		if (StringUtils.isNotBlank(searchDTO.getCiplaGroup())) {
			completeQuery.append(Constants.SOLR_CIPLASPECIALITY_GROUP + ":(\"" + searchDTO.getCiplaGroup() + "\")" + AND);
		}
		// Journal Title
		if (StringUtils.isNotBlank(searchDTO.getMainTitle())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_MAINTITLE + ":(\"" + searchDTO.getMainTitle() + "\")" + AND);
		}

		// Author
		if (StringUtils.isNotBlank(searchDTO.getAuthors())) {
			completeQuery.append("author:(\"" + searchDTO.getAuthors() + "\")" + AND);
		}

		// Volume
		if (StringUtils.isNotBlank(searchDTO.getVolume())) {
			completeQuery.append("volume:(" + searchDTO.getVolume() + ")" + AND);
		}

		// Issue
		if (StringUtils.isNotBlank(searchDTO.getIssue())) {
			completeQuery.append("issue:(" + searchDTO.getIssue() + ")" + AND);
		}

		// First Page
		if (StringUtils.isNotBlank(searchDTO.getFirstPage())) {
			completeQuery.append("first_page:(" + searchDTO.getFirstPage() + ")" + AND);
		}

		// Last Page
		if (StringUtils.isNotBlank(searchDTO.getLastPage())) {
			completeQuery.append("last_page:(" + searchDTO.getLastPage() + ")" + AND);
		}

		//Article Status
		if (StringUtils.isNotBlank(searchDTO.getArticleStatus())) {
			completeQuery.append(Constants.SOLR_DOCUMENT_STATUS + ":(" + searchDTO.getArticleStatus() + ")" + AND);
		}

		return ScholarStorUtilities.clearSolrQuery(completeQuery);
	}

	public static String wildCardCorrection(String searchTerm) {
		StringBuilder correctedTerm = new StringBuilder();
		if (searchTerm != null) {
			if (searchTerm.contains(" ")) {
				String[] searchTerms = searchTerm.split(" ");
				for (String term : searchTerms) {
					if (term.endsWith("*")) {
						String[] splitTerm = term.split("\\*");
						if (splitTerm != null && splitTerm.length > 0) {
							term = splitTerm[0] + OR + splitTerm[0] + "*?";
						}
						correctedTerm.append(" ").append(term);
					} else {
						correctedTerm.append(" ").append(term);
					}
				}
			} else if (searchTerm.endsWith("*")) {
				String[] splitTerm = searchTerm.split("\\*");
				if (splitTerm != null && splitTerm.length > 0) {
					correctedTerm = correctedTerm.append(splitTerm[0] + OR + splitTerm[0] + "*?");
				} else {
					correctedTerm = correctedTerm.append(searchTerm);
				}
			} else {
				correctedTerm = correctedTerm.append(searchTerm);
			}
		}
		return correctedTerm.toString();
	}

	@Override
	public List<SearchResultFacet> readFacets(String resultList, String facet) throws JSONException {
		JSONObject facetCounts = (JSONObject) new JSONObject(resultList).get("facet_counts");
		JSONObject facetFieldObject = facetCounts.getJSONObject("facet_fields");
		JSONArray facetJsonArray = facetFieldObject.getJSONArray(facet);

		List<SearchResultFacet> facetList = new ArrayList<>();
		SearchResultFacet facetObject;

		for (int i = 0; i < facetJsonArray.length(); i++) {
			if (i % 2 == 0 && StringUtils.isNotBlank(facetJsonArray.getString(i))) {
				facetObject = new SearchResultFacet();
				facetObject.setFacetDisplayValue(facetJsonArray.getString(i));
				facetObject.setFacetCount(facetJsonArray.getInt(i + 1));
				facetList.add(facetObject);

			}
		}

		return facetList;

	}
	
	//1268-solar
	private static void bookCaseForNonCipla(StringBuilder completeQuery,SearchDTO searchDTO) {
		if (("NonCipla".equalsIgnoreCase(searchDTO.getCustomerType()) || "NoOneLogin".equalsIgnoreCase(searchDTO.getCustomerType())) && searchDTO.getDocumentType()==null) {
			completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "Case OR VideoAtlas OR Video OR Journal OR Article OR Book OR Chapter OR Issue OR MCQ" + ")" + AND);			
			//completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "NoDocResult" + ")" + AND);
			//completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "Video OR Journal OR Article" + ")" + AND);
			//completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "VideoAtlas OR Video OR Journal OR Article OR Chapter OR Issue OR MCQ" + ")" + AND);
			//completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "VideoAtlas OR Video OR Journal OR Article OR Book OR Chapter OR Issue OR MCQ" + ")" + AND);
			
		}
	}
	
	//1268-solar
	private static void bookCaseForNonCiplaAndOnlyBookCase(StringBuilder completeQuery,SearchDTO searchDTO) {
		if (("NonCipla".equalsIgnoreCase(searchDTO.getCustomerType()) || "NoOneLogin".equalsIgnoreCase(searchDTO.getCustomerType())) ) {
			if (searchDTO.getDocumentType()==null) {	
				completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "VideoAtlas OR Video OR Journal OR Article OR Book OR Chapter OR Issue OR MCQ" + ")" + AND);			
			}//null
			else {
				//else if(searchDTO.getDocumentType()!=null && "Bookcase".equalsIgnoreCase(searchDTO.getDocumentType())) {
				if(SolarSearchCntrl.isOnlyBookCasaEnabled)
				{
					if("Bookcase".equalsIgnoreCase(searchDTO.getDocumentType()))
					{					
						completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "NoDocResult" + ")" + AND);	
					}//Bookcase				
					else {
						completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + searchDTO.getDocumentType() + ")" + AND);
						}
				}//flag
			}//else
		}
	}
	
	//1268-solar
		private static void nonBlankAndBlankBookCases(StringBuilder completeQuery,SearchDTO searchDTO) {		
			if (StringUtils.isNotBlank(searchDTO.getDocumentType())) {
				if (("NonCipla".equalsIgnoreCase(searchDTO.getCustomerType()) || "NoOneLogin".equalsIgnoreCase(searchDTO.getCustomerType())) ) {
					if("Bookcase".equalsIgnoreCase(searchDTO.getDocumentType()))
					{
						completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "NoDocResult" + ")" + (searchDTO.getDocumentTypeOption() !=null ? searchDTO.getDocumentTypeOption(): AND));;
					}//Bookcase
					else
					{
						completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + searchDTO.getDocumentType() + ")" + (searchDTO.getDocumentTypeOption() !=null ? searchDTO.getDocumentTypeOption(): AND));
					}				
				}//Non Cipla
				else {//For Cipla Login
					completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + searchDTO.getDocumentType() + ")" + (searchDTO.getDocumentTypeOption() !=null ? searchDTO.getDocumentTypeOption(): AND));
				}
				
			}//StringUtils.isNotBlank(searchDTO.getDocumentType()
			else {//For blank or null
				if (("NonCipla".equalsIgnoreCase(searchDTO.getCustomerType()) || "NoOneLogin".equalsIgnoreCase(searchDTO.getCustomerType())) ) {
					completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "VideoAtlas OR Video OR Journal OR Article OR Book OR Chapter OR Issue OR MCQ" + ")" + AND);
				}
				//For Cipla nothing required as documentType not append i.e null
			}	
		}//nonBlankAndBlankBokCases

}
