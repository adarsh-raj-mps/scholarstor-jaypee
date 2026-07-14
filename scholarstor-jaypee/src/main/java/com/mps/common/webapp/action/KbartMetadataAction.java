package com.mps.common.webapp.action;

import static com.mps.common.Constants.CITATION_BUFFER_SIZE;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.model.Advertisement;
import com.mps.common.model.MenuDetail;
import com.mps.common.service.KbartMetadataService;
import com.mps.journal.model.Journal;
import com.mps.journal.service.ArticleService;
import com.mps.journal.service.JournalService;

@InterceptorRef("struts-minimal")
public class KbartMetadataAction extends BaseAction {
	private static final long serialVersionUID = -1564754013759121611L;

	@Autowired
	private KbartMetadataService kbartMetadataService;

	@Autowired
	JournalService journalService;

	@Autowired
	ArticleService articleService;

	private InputStream inputStream;
	private String fileName;

	public InputStream getInputStream() {
		return inputStream;
	}

	public void setInputStream(InputStream inputStream) {
		this.inputStream = inputStream;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	@Action(value = "kbartMetadata")
	public void kbartMetadata() throws IOException {
		String jCode = getRequest().getParameter("jCode");

		String kbartMetadata = kbartMetadataService.getKbartMetadata(jCode);
		writeKbartFile(getResponse(), kbartMetadata, jCode);
	}

	private void writeKbartFile(HttpServletResponse response, String kbartMetadata, String jCode) throws IOException {
		response.setContentType("application/octet-stream");
		response.setHeader("Content-Disposition", "attachment;filename=KBart-" + jCode + ".txt");

		InputStream fis = new ByteArrayInputStream(kbartMetadata.getBytes("UTF8"));

		OutputStream out = response.getOutputStream();

		byte[] outputByte = new byte[CITATION_BUFFER_SIZE];

		while (fis.read(outputByte, 0, CITATION_BUFFER_SIZE) != -1) {
			out.write(outputByte, 0, CITATION_BUFFER_SIZE);
		}
	}

	@Action(value = "webKbartMetadata", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/webKbartMetadata.ftl") })
	public String journalKbartMetadata() {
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
