package com.mps.common.service.impl;

import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.service.KbartMetadataService;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Article;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

@Service("kbartMetadataService")
public class KbartMetadataServiceImpl implements KbartMetadataService {

	private static final Logger log = LogManager.getLogger(KbartMetadataServiceImpl.class);

	@Autowired
	private JournalDao journalDao;

	@Autowired
	private JournalService journalService;

	@Value("${home.page.url}")
	private String pageUrl;

	@Value("${solr.url}")
	private String url;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Autowired
	private ArticleDao articleDao;

	@Override
	public String getKbartMetadata(String jCode) {
		StringBuilder sb = new StringBuilder("publication_title	print_identifier\tonline_identifier\tdate_first_issue_online\tnum_first_vol_online\tnum_first_issue_online\tdate_last_issue_online\tnum_last_vol_online\tnum_last_issue_online\ttitle_url\tfirst_author\ttitle_id\tembargo_info\tcoverage_depth\tnotes\tpublisher_name\tpublication_type\tdate_monograph_published_print\tdate_monograph_published_online\tmonograph_volume\tmonograph_edition\tfirst_editor\tparent_publication_title_id\tpreceding_publication_title_id\taccess_type");
		sb.append(System.getProperty("line.separator"));

		try {
			Journal journalDetails = journalService.getJournalDetailByCode(jCode);

			/*Long journalId = journalDetails.getJournalId();
			List<Long> journalIdList = journalDao.getChangedJournalId(journalDetails.getJournalId());
			if (journalIdList != null && !journalIdList.isEmpty() && journalIdList.get(0).longValue() != 0) {
				journalId = journalIdList.get(0);
			}
			*/

			List<String> articleList = articleDao.getKbartArticleListForJournal(journalDetails.getJournalId());
			if (CollectionUtils.isNotEmpty(articleList)) {
				for (String abc : articleList) {
					sb.append(abc).append(System.getProperty("line.separator"));
				}
				log.info(sb.toString());
			}
		} catch (Exception e) {
			log.error("Class: KbartMetadataServiceImpl   Method: getKbartMetadata() " + e);

		}
		return sb.toString();
	}

	protected String generateKbartMetadata(List<Article> articleList, Journal journalDetails) {
		String jCode = journalDetails.getJournalCode();

		// Journal Url 
		String journalURL = pageUrl + "/" + journalDetails.getJournalCodeAlias();
		String journalFeedUrl = pageUrl + "/feeds/" + jCode;

		// Journal Title
		String journalDesc = "Latest research in journal " + journalDetails.getJournalTitle();

		StringBuilder feedDataBuilder = new StringBuilder();
		feedDataBuilder.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>");
		feedDataBuilder.append("<rss version=\"2.0\" xmlns:atom=\"http://www.w3.org/2005/Atom\">");
		feedDataBuilder.append("<channel>");
		feedDataBuilder.append("<atom:link href=\"");
		feedDataBuilder.append(journalFeedUrl);
		feedDataBuilder.append("\" rel=\"self\" type=\"application/rss+xml\" />");
		feedDataBuilder.append("<title>" + journalDetails.getJournalTitle() + "</title>");
		feedDataBuilder.append("<link>" + journalURL + "</link>");
		feedDataBuilder.append("<description>" + journalDesc + "</description>");
		String desc = "";

		for (Article article : articleList) {
			feedDataBuilder.append("<item>");
			feedDataBuilder.append("<title>" + article.getTitle().replace("&", "&amp;") + "</title>");
			//feedDataBuilder.append("<pubDate>" + article.getPubDate() + "</pubDate>");
			feedDataBuilder.append("<link>");
			feedDataBuilder.append(pageUrl);
			feedDataBuilder.append(article.getArticleAccessUrl());
			feedDataBuilder.append("</link>");
			// Article Description
			desc = article.getAbstractData();
			if (StringUtils.isNotEmpty(desc)) {
				desc = ScholarStorUtilities.html2text(article.getAbstractData()).replace("&", "&amp;");
				log.info(desc);
				if (desc.length() > 200) {
					String[] arr = desc.split("\\s+");
					StringBuilder nWords = new StringBuilder("");
					// concatenating number of words that you required
					if (arr.length > 50) {
						for (int i = 0; i < 50; i++) {
							nWords.append(arr[i] + " ");
						}
					} else {
						for (int i = 0; i < arr.length; i++) {
							nWords.append(arr[i] + " ");
						}
					}
					feedDataBuilder.append("<description>" + nWords.toString() + "</description>");
				} else {
					feedDataBuilder.append("<description>" + desc + "</description>");
				}
				feedDataBuilder.append("<doi>" + article.getArticleDoi() + "</doi>");
				feedDataBuilder.append("</item>");
			} else {
				feedDataBuilder.append("<doi>" + article.getArticleDoi() + "</doi>");
				feedDataBuilder.append("</item>");
			}
		}
		feedDataBuilder.append("</channel>");
		feedDataBuilder.append("</rss>");

		return feedDataBuilder.toString();
	}

	@Override
	public List<Journal> getJournalDetailsForKbart() {
		List<Journal> journalDetailsFeedList = null;
		try {
			journalDetailsFeedList = journalDao.getJournalDetailsByTitle();
		} catch (Exception e) {
			log.error("Class: RSSFeedServiceImpl   Method: getJournalDetailsForFeed() " + e);
		}
		return journalDetailsFeedList;
	}

}