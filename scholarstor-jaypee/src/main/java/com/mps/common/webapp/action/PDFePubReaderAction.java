package com.mps.common.webapp.action;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.SessionTrackingObject;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

@InterceptorRef("struts-minimal")
public class PDFePubReaderAction extends BaseAction {
	private static final long serialVersionUID = -22410994774533843L;

	@Autowired
	JournalService journalService;

	@Action(value = "pdfReader", interceptorRefs = { @InterceptorRef("pdfAccessCheck") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/pdfViewer.ftl") })
	public String pdfReader() {
		HttpServletRequest request = getRequest();
		String bkReview = "false";
		if (request.getParameter("bkReview") != null) {
			bkReview = request.getParameter("bkReview");
		}
		String articleDOI = request.getParameter("doi");
		Journal journal = journalService.getJournalDetailByArticleDOI(articleDOI);

		String baseURL = getHomePageUrl();
		if (StringUtils.isNotBlank(journal.getJournalUrl())) {
			baseURL = journal.getJournalUrl();
		}

		StringBuilder pdfFilePath = new StringBuilder(baseURL);
		pdfFilePath.append("/doi/pdf/");
		pdfFilePath.append(articleDOI);

		request.setAttribute("bkReview", bkReview);
		request.setAttribute("file", pdfFilePath.toString());
		request.setAttribute("pdfFilePath", pdfFilePath.toString());

		return SUCCESS;
	}

	@Action(value = "ePubReader", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/epubReader.ftl") })
	public String ePubReader() {
		HttpServletRequest request = getRequest();
		String isbn = request.getParameter("isbn");

		StringBuilder ePubURL = new StringBuilder(getHomePageUrl());
		ePubURL.append("/book/epub/download/");
		ePubURL.append(isbn);

		request.setAttribute("ePubURL", ePubURL.toString());

		return SUCCESS;
	}

	@Action(value = "pdfReaderForBookReview", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/pdfViewer.ftl") })
	public String pdfReaderForBookReview() {
		HttpServletRequest request = getRequest();
		String bkReview = "false";
		if (request.getParameter("bkReview") != null) {
			bkReview = request.getParameter("bkReview");
		}
		String articleDOI = request.getParameter("isbn");
		String reviewType = request.getParameter("reviewType");
		String baseURL = getHomePageUrl();

		StringBuilder pdfFilePath = new StringBuilder(baseURL);
		pdfFilePath.append("/isbn/pdf/");
		pdfFilePath.append(articleDOI);
		pdfFilePath.append("/" + reviewType);
		request.setAttribute("bkReview", bkReview);
		request.setAttribute("file", pdfFilePath.toString());
		request.setAttribute("pdfFilePath", pdfFilePath.toString());

		return SUCCESS;
	}
	
	/**
	 * Article Doi Pdf Without Download , Print and Right Click Desabled.
	 */
	@Action(value = "articlePdfReader", interceptorRefs = { @InterceptorRef("pdfAccessCheck")}, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/pdfViewer.ftl") })
	public String articlePdfReader() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String journalCode = StringUtils.isEmpty(request.getParameter("jCode")) ? journalService.getJournalCodeByArtDOI(request.getParameter("doi")) : request.getParameter("jCode");
		String bkReview = "false";
		if (request.getParameter("bkReview") != null) {
			bkReview = request.getParameter("bkReview");
		}
		String articleDOI = request.getParameter("doi");
		Journal journal = journalService.getJournalDetailByArticleDOI(articleDOI);
		String  serverName= request.getServerName(); 
		String hostname=request.getScheme();
		StringBuilder url = new StringBuilder();
		String baseURL =null;
		if((serverName.contains("jaypeedigital")|| serverName.contains("ciplamed") || serverName.contains("digitallibrary")|| serverName.contains("entdigitallibrary")|| serverName.contains("sunrisegenxlibrary")|| serverName.contains("respiratorydigitallibrary")|| serverName.contains("obgynhub")|| serverName.contains("jaypee")) && (!serverName.contains("jaypeejournals"))) {
			if(serverName.contains("ciplamed")) {
				url.append("https").append("://");
				url.append(serverName);
				baseURL = url.toString();
			}else if(serverName.contains("entdigitallibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getEntPharmaHomePageUrl();
			}else if(serverName.contains("respiratorydigitallibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getOrgansPharmaHomePageUrl();
			}else if(serverName.contains("ortholibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getOrthocrineReferPageUrl();
			}else if(serverName.contains("physicianlibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getImedicineReferPageUrl();
			}else if(serverName.contains("obgynhub") && !serverName.contains("jaypeejournals")) {
				baseURL = getObgynPharmaHomePageurl();
			}else {
				baseURL = getHomePageUrl();	
			}
		}else {
				if (StringUtils.isNotBlank(journal.getJournalUrl())) {
				baseURL = journal.getJournalUrl();
			}
		}
		StringBuilder pdfFilePath = new StringBuilder(baseURL);
		pdfFilePath.append("/doi/pdf/");
		pdfFilePath.append(articleDOI);

		request.setAttribute("bkReview", bkReview);
		request.setAttribute("file", pdfFilePath.toString());
		request.setAttribute("pdfFilePath", pdfFilePath.toString());

		return SUCCESS;
	}
	/**
	 * Article Doi Pdf Without Download , Print and Right Click Desabled For JPD Search Article .
	 */
	@Action(value = "renderSearchArticlePdfReader", interceptorRefs = { @InterceptorRef("accessCheck"),@InterceptorRef("articlePdfAccessCheckInterceptor")}, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/pdfViewer.ftl") })
	public String renderSearchArticlePdfReader() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String journalCode = StringUtils.isEmpty(request.getParameter("jCode")) ? journalService.getJournalCodeByArtDOI(request.getParameter("doi")) : request.getParameter("jCode");
		String bkReview = "false";
		if (request.getParameter("bkReview") != null) {
			bkReview = request.getParameter("bkReview");
		}
		String articleDOI = request.getParameter("doi");
		Journal journal = journalService.getJournalDetailByArticleDOI(articleDOI);
		String  serverName= request.getServerName(); 
		String hostname=request.getScheme();
		StringBuilder url = new StringBuilder();
		String baseURL =null;
		if((serverName.contains("jaypeedigital")|| serverName.contains("ciplamed") || serverName.contains("digitallibrary")|| serverName.contains("entdigitallibrary")|| serverName.contains("sunrisegenxlibrary")||serverName.contains("respiratorydigitallibrary") || serverName.contains("obgynhub") || serverName.contains("jaypee")) && (!serverName.contains("jaypeejournals"))) {
			if(serverName.contains("ciplamed")) {
				url.append("https").append("://");
				url.append(serverName);
				baseURL = url.toString();
			}else if(serverName.contains("entdigitallibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getEntPharmaHomePageUrl();
			}else if(serverName.contains("respiratorydigitallibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getOrgansPharmaHomePageUrl();
			}else if(serverName.contains("ortholibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getOrthocrineReferPageUrl();
			}else if(serverName.contains("physicianlibrary") && !serverName.contains("jaypeejournals")) {
				baseURL = getImedicineReferPageUrl();
			}else if(serverName.contains("obgynhub") && !serverName.contains("jaypeejournals")) {
				baseURL = getObgynPharmaHomePageurl();
			}else {
				baseURL = getHomePageUrl();	
			}
		}else {
				if (StringUtils.isNotBlank(journal.getJournalUrl())) {
				baseURL = journal.getJournalUrl();
			}
		}

		StringBuilder pdfFilePath = new StringBuilder(baseURL);
		pdfFilePath.append("/doi/pdf/");
		pdfFilePath.append(articleDOI);

		request.setAttribute("bkReview", bkReview);
		request.setAttribute("file", pdfFilePath.toString());
		request.setAttribute("pdfFilePath", pdfFilePath.toString());

		return SUCCESS;
	}
}
