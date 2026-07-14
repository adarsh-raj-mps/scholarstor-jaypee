package com.mps.common.webapp.action;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.enums.SolrSearchType;
import com.mps.common.model.Advertisement;
import com.mps.common.model.LabelValue;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.webservice.ISearchService;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

@InterceptorRef("struts-minimal")
public class OpenUrlAction extends BaseAction {

	private static final long serialVersionUID = -4611202817550269923L;

	private static final Logger log = LogManager.getLogger(OpenUrlAction.class);

	@Autowired
	private ISearchService searchService;

	@Autowired
	private ContentBrowseService contentBrowseService;

	@Resource
	JournalService journalService;

	@Value("${solr.url}")
	private String url;

	private String redirectUrl;

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	String articleRedirect = "articleRedirect";

	@Action(value = "openurl", results = { @Result(name = "articleRedirect", type = "redirect", location = "${redirectUrl}"), @Result(name = "success", type = "freemarker", location = "ftl/openurl.ftl") })
	public String openurl() {

		HttpServletRequest request = getRequest();
		SearchDTO searchDTO = null;

		int flag = 0;
		String genre = request.getParameter("genre");

		if (StringUtils.isBlank(genre)) {
			genre = request.getParameter("rft.genre");
		}

		if (!StringUtils.isBlank(genre)) {
			if ("journal".equals(genre)) {
				String issn = ScholarStorUtilities.getRequestParameterValues(request, "rft.issn", "issn");
				String jTitle = ScholarStorUtilities.getRequestParameterValues(request, "rft.jtitle", "jtitle");
				String volume = ScholarStorUtilities.getRequestParameterValues(request, "rft.volume", "volume");
				String issue = ScholarStorUtilities.getRequestParameterValues(request, "rft.issue", "issue");

				Journal journalDetails = null;
				if (!StringUtils.isBlank(issn)) {
					journalDetails = journalService.getJournalCodeByIssn(issn);
				}
				if (journalDetails == null && !StringUtils.isBlank(jTitle)) {
					journalDetails = journalService.getJournalDetailsByJournalTitle(jTitle);
				}

				if (StringUtils.isBlank(volume) && StringUtils.isBlank(issue)) {
					this.setRedirectUrl("/" + journalDetails.getJournalCodeAlias());
					return articleRedirect;
				} else if (!StringUtils.isBlank(volume) && !StringUtils.isBlank(issue)) {
					this.setRedirectUrl("/toc/" + journalDetails.getJournalCode() + "/" + volume + "/" + issue);
					return articleRedirect;
				} else {
					Issue issueVolumeList = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
					this.setRedirectUrl("/lov/" + journalDetails.getJournalCode() + "/" + issueVolumeList.getVolumeNumber());
					return articleRedirect;
				}
			} else if ("article".equals(genre)) {
				searchDTO = getRequestAttribute(request);
			}
		} else {
			searchDTO = getRequestAttribute(request);
		}

		if (ScholarStorUtilities.isValidForOpenURL(searchDTO)) {
			flag = 1;
		}

		request.setAttribute("flag", flag);

		// Article List From Solr
		if (flag == 1) {

			SearchResultResponse searchResponse = searchService.getSimpleSearchResults(request, searchDTO);
			List<SearchResultDTO> searchResultDTOs = searchResponse.getRes();

			request.setAttribute("totalSize", searchResponse.getNumFound());

			if (searchResultDTOs != null && !searchResultDTOs.isEmpty()) {

				String commaSeperatedDois = ScholarStorUtilities.convertToArticleDOIs(searchResultDTOs);
				List<Article> articleList = contentBrowseService.getArticleDetailForOpenUrl(commaSeperatedDois);

				if (searchResultDTOs.size() == 1) {
					if (!StringUtils.isEmpty(request.getParameter("redirect")) && "false".equals(request.getParameter("redirect"))) {
						for (SearchResultDTO searchResultDTO : searchResultDTOs) {
							for (Article article : articleList) {
								if (article.getArticleDoi().equals(searchResultDTO.getId())) {
									searchResultDTO.setPrintPubDate(article.getPubDate());
									log.info("Article Access Url : " + article.getArticleAccessUrl());
									searchResultDTO.setArticleAccessUrl(article.getArticleAccessUrl());
								}
							}
						}
						request.setAttribute("articleList", searchResultDTOs);
						return SUCCESS;
					} else {
						LabelValue jCodeAliasArticleUrl = journalService.getJournalCodeAliasArticleUrlByDoi(searchResultDTOs.get(0).getId());
						this.setRedirectUrl("/" + jCodeAliasArticleUrl.getLabel() + "/" + jCodeAliasArticleUrl.getValue());
						return "articleRedirect";
					}
				} else {
					for (SearchResultDTO searchResultDTO : searchResultDTOs) {
						for (Article article : articleList) {
							if (article.getArticleDoi().equals(searchResultDTO.getId())) {
								//searchResultDTO.setPub_date(article.getPubDate());
								log.info("Article Access Url : " + article.getArticleAccessUrl());
								searchResultDTO.setArticleAccessUrl(article.getArticleAccessUrl());
							}
						}
					}
					request.setAttribute("articleList", searchResultDTOs);
					return SUCCESS;
				}
			}
		}

		// Other Menu
		List<MenuDetail> menuList = iBrowseService.getMenuList(0L);
		Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
		Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
		request.setAttribute("parentMenuMap", parentMenuMap);
		request.setAttribute("menuListMap", menuListMap);

		Advertisement advertisementData = journalService.getAdvertisement(0L);
		request.setAttribute("advertisementData", advertisementData);

		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);

		// get all journal names
		List<Journal> journals = journalService.getJournalSideList();
		request.setAttribute("journals", journals);

		return SUCCESS;
	}

	private SearchDTO getRequestAttribute(HttpServletRequest request) {
		SearchDTO searchDTO = new SearchDTO();
		searchDTO.setUrl(url);
		searchDTO.setSearchOpt("");
		searchDTO.setSearchKey("");
		searchDTO.setSearchType(SolrSearchType.OPENURL.name());
		searchDTO.setArticleStatus(Constants.ARTIFACT_STATUS_LIVE);
		searchDTO.setStartCount(Constants.SEARCH_START_COUNT);
		searchDTO.setRowCount(Constants.SEARCH_END_COUNT_FIVE);

		String id = request.getParameter("id");
		if (id != null && id.startsWith("doi:")) {
			searchDTO.setId(id.substring(4));
		}
		id = request.getParameter("rft_id");
		if (id != null && id.startsWith("info:doi/")) {
			searchDTO.setId(id.substring(9));
		}

		if (StringUtils.isBlank(request.getParameter("url_ver"))) {
			searchDTO.setArticleType(request.getParameter("genre"));
			searchDTO.setMainTitle(request.getParameter("jtitle"));
			searchDTO.setEissn(request.getParameter("eissn"));
			searchDTO.setIssn(request.getParameter("issn"));
			searchDTO.setVolume(request.getParameter("volume"));
			searchDTO.setIssue(request.getParameter("issue"));
			searchDTO.setFirstPage(request.getParameter("spage"));
			searchDTO.setLastPage(request.getParameter("epage"));
			searchDTO.setArticletitle(request.getParameter("atitle"));
			searchDTO.setAuthors(request.getParameter("aufirst"));
			searchDTO.setPubDate(request.getParameter("date"));
		} else {
			searchDTO.setArticleType(request.getParameter("rft.genre"));
			searchDTO.setMainTitle(request.getParameter("rft.jtitle"));
			searchDTO.setEissn(request.getParameter("rft.eissn"));
			searchDTO.setIssn(request.getParameter("rft.issn"));
			searchDTO.setVolume(request.getParameter("rft.volume"));
			searchDTO.setIssue(request.getParameter("rft.issue"));
			searchDTO.setFirstPage(request.getParameter("rft.spage"));
			searchDTO.setLastPage(request.getParameter("rft.epage"));
			searchDTO.setArticletitle(request.getParameter("rft.atitle"));
			searchDTO.setAuthors(request.getParameter("rft.aufirst"));
			searchDTO.setPubDate(request.getParameter("rft.date"));
		}

		return searchDTO;
	}

	@Action(value = "action/quickLink", results = { @Result(name = "articleRedirect", type = "redirect", location = "${redirectUrl}") })
	public String quickLink() {

		HttpServletRequest request = getRequest();

		String jTitle = request.getParameter("quickLinkJournal");
		String volume = request.getParameter("quickLinkVolume");
		String issue = request.getParameter("quickLinkIssue");
		String page = request.getParameter("quickLinkPage");

		Journal journalDetails = null;
		if (!StringUtils.isBlank(jTitle)) {
			journalDetails = journalService.getJournalDetailsByJournalTitle(jTitle);
		}

		if (journalDetails != null) {
			if (StringUtils.isBlank(volume) && StringUtils.isBlank(issue)) {
				this.setRedirectUrl("/" + journalDetails.getJournalCodeAlias());
				return articleRedirect;
			} else if (!StringUtils.isBlank(volume) && !StringUtils.isBlank(issue) && !StringUtils.isBlank(page)) {
				String articleUrl = contentBrowseService.getArticleUrlForQuickLink(journalDetails.getJournalId(), volume, issue, Integer.valueOf(page));
				this.setRedirectUrl(articleUrl);
				return articleRedirect;
			} else if (!StringUtils.isBlank(volume) && !StringUtils.isBlank(issue)) {
				this.setRedirectUrl("/toc/" + journalDetails.getJournalCode() + "/" + volume + "/" + issue);
				return articleRedirect;
			} else {
				Issue issueVolumeList = journalService.getLatestVolumeIssue(journalDetails.getJournalId());
				if (!StringUtils.isBlank(volume)) {
					this.setRedirectUrl("/lov/" + journalDetails.getJournalCode() + "/" + volume);
				} else {
					this.setRedirectUrl("/lov/" + journalDetails.getJournalCode() + "/" + issueVolumeList.getVolumeNumber());
				}
				return articleRedirect;
			}
		}
		return null;
	}

}