package com.mps.journal.webapp.action;

import static com.mps.common.Constants.CITATION_BUFFER_SIZE;
import static com.mps.common.Constants.CITATION_FORMAT;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.model.Chapter;
import com.mps.book.service.ChapterService;
import com.mps.common.Constants;
import com.mps.common.service.ICitationService;
import com.mps.common.webapp.action.BaseAction;

@InterceptorRef("struts-minimal")
public class CitationAction extends BaseAction {
	private static final long serialVersionUID = 1L;

	@Autowired
	private ICitationService iCitationService;

	@Autowired
	private ChapterService chapterService;

	@Action(value = "articleCitation")
	public void articleCitation() {
		HttpServletRequest request = getRequest();
		try {
			String format = request.getParameter(CITATION_FORMAT);
			String extension = "";
			Long articleId = Long.valueOf(request.getParameter("articleId"));
			String myCitation = iCitationService.generateArticleCitation(articleId, format);

			switch (format) {
				case "RIS":
				getResponse().setContentType("text/csv");
					extension = ".ris";
					break;
				case "BIB":
				getResponse().setContentType("text/csv");
					extension = ".bib";
					break;
				case "DOC":
				getResponse().setContentType("application/vnd.ms-word");
					extension = ".doc";
					break;
				case "TEXT":
				getResponse().setContentType("text/plain");
					extension = ".txt";
					break;
				default:
				getResponse().setContentType("text/plain");
					extension = ".txt";
					break;
			}

			//	getResponse().setContentType("text/csv");
			getResponse().setHeader("Content-Disposition", "attachment;filename=MyCitation" + extension);

			InputStream fis = new ByteArrayInputStream(myCitation.getBytes("UTF8"));

			OutputStream out = getResponse().getOutputStream();

			byte[] outputByte = new byte[CITATION_BUFFER_SIZE];

			while (fis.read(outputByte, 0, CITATION_BUFFER_SIZE) != -1) {
				out.write(outputByte, 0, CITATION_BUFFER_SIZE);
			}
		} catch (IOException e) {
			getLogger().error("CitationAction.articleCitation() : " + e);
		}
	}

	@Action(value = "chapterCitation")
	public void chapterCitation() {
		HttpServletRequest request = getRequest();
		try {
			String format = request.getParameter(CITATION_FORMAT);
			Long chapterId = Long.valueOf(request.getParameter("chapterId"));

			Chapter chapter = chapterService.getChapterDetailById(chapterId);
			String chapterTitle = chapter != null ? chapter.getTitle() : "myCitation";

			String myCitation = iCitationService.generateChapterCitation(chapterId, format);

			String fileExtension = "";
			switch (format) {
				case "RIS":
				getResponse().setContentType("text/csv");
					fileExtension = ".ris";
					break;
				case "BIB":
				getResponse().setContentType("text/csv");
					fileExtension = ".bib";
					break;
				case "TXT":
				getResponse().setContentType("text/plain");
					fileExtension = ".txt";
					break;
				default:
				getResponse().setContentType("text/plain");
					fileExtension = ".txt";
					break;
			}

			//	getResponse().setContentType("text/csv");
			getResponse().setHeader("Content-Disposition", "attachment;filename=" + chapterTitle + fileExtension);

			InputStream fis = new ByteArrayInputStream(myCitation.getBytes(Constants.DEFAULT_CHARSET));

			OutputStream out = getResponse().getOutputStream();

			byte[] outputByte = new byte[CITATION_BUFFER_SIZE];

			while (fis.read(outputByte, 0, CITATION_BUFFER_SIZE) != -1) {
				out.write(outputByte, 0, CITATION_BUFFER_SIZE);
			}
		} catch (IOException e) {
			getLogger().error("CitationAction.chapterCitation() : " + e);
		}
	}

}
