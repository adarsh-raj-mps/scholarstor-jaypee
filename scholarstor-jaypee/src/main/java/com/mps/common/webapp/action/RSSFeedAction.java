package com.mps.common.webapp.action;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.model.Advertisement;
import com.mps.common.model.MenuDetail;
import com.mps.common.service.RSSFeedService;
import com.mps.journal.model.Journal;
import com.mps.journal.service.ArticleService;
import com.mps.journal.service.JournalService;

@InterceptorRef("struts-minimal")
public class RSSFeedAction extends BaseAction {
	private static final long serialVersionUID = -1564754013759121611L;

	@Autowired
	private RSSFeedService rssFeedService;

	@Resource
	JournalService journalService;

	@Resource
	ArticleService articleService;

	@Action(value = "rssFeed")
	public void serveRSS() throws IOException {
		String jCode = getRequest().getParameter("jCode");

		String feedData = rssFeedService.getRSSFeed(jCode);
		writeFeedData(getResponse(), feedData);
	}

	private void writeFeedData(ServletResponse response, String feedData) throws IOException {
		response.setContentType("application/xml;charset=UTF-8");
		PrintWriter printWriter = response.getWriter();
		printWriter.print(feedData);
		printWriter.flush();
	}

	@Action(value = "webFeedsRss", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/webRssFeeds.ftl") })
	public String journalRSSFeeds() {
		HttpServletRequest request = getRequest();

		Map<String, String> journalNameArticleCountMap = new LinkedHashMap<>();
		String count = "0";

		// get all journal names
		List<Journal> journals = journalService.getJournalSideList();
		for (Journal journal : journals) {
			count = String.valueOf(articleService.getNoOfArticleByJournalId(journal.getJournalId()));
			journalNameArticleCountMap.put(journal.getJournalTitle(), count);
			request.setAttribute("journalNameArticleCountMap", journalNameArticleCountMap);
		}
		request.setAttribute("journals", journals);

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

		return SUCCESS;
	}

}
