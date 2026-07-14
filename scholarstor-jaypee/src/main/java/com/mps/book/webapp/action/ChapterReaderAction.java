package com.mps.book.webapp.action;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.model.Book;
import com.mps.book.model.Chapter;
import com.mps.book.service.BookService;
import com.mps.book.service.ChapterService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.model.Author;
import com.mps.common.model.AuthorNotes;
import com.mps.common.model.Contributor;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.ReaderAnnotation;
import com.mps.common.model.ReaderNotes;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.ReaderService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Article;

public class ChapterReaderAction extends BaseAction {
	private static final long serialVersionUID = -22410994774533843L;

	@Autowired
	BookService bookService;

	@Autowired
	ChapterService chapterService;

	@Autowired
	ReaderService readerService;

	@Autowired
	FavouriteService favouriteService;

	private boolean saveSuccess;
	private boolean deleteSuccess;
	private String ajaxResponse;

	public boolean isSaveSuccess() {
		return saveSuccess;
	}

	public void setSaveSuccess(boolean saveSuccess) {
		this.saveSuccess = saveSuccess;
	}

	public boolean isDeleteSuccess() {
		return deleteSuccess;
	}

	public void setDeleteSuccess(boolean deleteSuccess) {
		this.deleteSuccess = deleteSuccess;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "chapterReader", interceptorRefs = { @InterceptorRef("readerAccessCheck"),@InterceptorRef("chapterAccessAnalyticsInterceptor")}, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/htmlReader.ftl") })
	public String chapterReader() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		 HttpServletResponse response = getResponse();
		   if(GoogleIndexingNonDoiAndJCodeValidation.eRederChapterUrlCheck(request, response, getLogger())==null) {
		   return null;
		   }

		String isbn = request.getParameter("isbn");
		Book book = bookService.getBookDetails(sto, isbn, getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("book", book);

		Chapter chapter = null;
		String chapterNo = request.getParameter("chapterNo");
		if (StringUtils.isNotBlank(chapterNo)) {
			chapter = chapterService.getChapterDetails(book.getBookId(), chapterNo);
		} else {
			String pageNoString = request.getParameter("pageNo");
			String pageNo = pageNoString.replace("page", "");

			chapter = chapterService.getChapterDetailsByPage(book.getBookId(), pageNo);
		}
		List<Contributor> contributers = chapterService.getChapterContributors(chapter.getChapterId());
		List<String> keywordList = new ArrayList<String>();
		if(!ArrayUtils.isEmpty(chapter.getKeywords())){
			keywordList = Arrays.asList(chapter.getKeywords());
		}

		request.setAttribute("chapter", chapter);
		request.setAttribute("contributers", contributers);
		request.setAttribute("identifier", getHomePageUrl() + "/eReader/chapter/" + book.getIsbn() + "/" + chapter.getFileNamePrefix());
		request.setAttribute("keywordList", keywordList);

		
		if (sto != null && sto.getUser() != null) {
			List<ReaderNotes> notes = readerService.getNotesList(chapter.getChapterId(), sto.getUser().getUserId());
			request.setAttribute("readerNotes", notes);

			String readerAnnotations = readerService.getAnnotationList(chapter.getChapterId(), sto.getUser().getUserId(), Constants.ANNOTATION_TYPE_HIGHLIGHT);
			request.setAttribute("annotationData", readerAnnotations);
		}

		String templatePath = getTemplatePath();

		// Index 
		StringBuilder tocFilePath = new StringBuilder(FILE_SEP);
		tocFilePath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books");
		tocFilePath.append(FILE_SEP).append(isbn).append(FILE_SEP).append("toc.html");
		String tocData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, tocFilePath.toString(), getUseAWSS3(), getS3Detail());
		request.setAttribute("tocData", tocData);

		// Index 
		StringBuilder indexFilePath = new StringBuilder(FILE_SEP);
		indexFilePath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books");
		indexFilePath.append(FILE_SEP).append(isbn).append(FILE_SEP).append("index.html");
		String indexData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, indexFilePath.toString(), getUseAWSS3(), getS3Detail());
		request.setAttribute("indexData", indexData);

		// Chapter full text
		StringBuilder secureCommonPath = new StringBuilder(FILE_SEP);
		secureCommonPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.SECURE_CONTENT_FOLDER).append(FILE_SEP).append("books");
		secureCommonPath.append(FILE_SEP).append(isbn).append(FILE_SEP).append("Chapters").append(FILE_SEP).append("fulltext").append(FILE_SEP);
		secureCommonPath.append(chapter.getFileNamePrefix()).append(".html");
		String chapterFullTextData = ScholarStorBookResourceAccessUtil.getChapterHTMLContent(templatePath, secureCommonPath.toString(), getUseAWSS3(), getS3Detail());
		request.setAttribute("chapterFullTextData", chapterFullTextData);

		return SUCCESS;
	}

	public String saveNotes() {
		setSaveSuccess(false);
		HttpServletRequest request = getRequest();

		String chapterId = request.getParameter("chapterId");
		Long noteId = StringUtils.isNotBlank(request.getParameter("noteId")) ? Long.valueOf(request.getParameter("noteId")) : 0;
		String notesTitle = null;
		String notesDescription = null;
		try {
			notesTitle = URLDecoder.decode(request.getParameter("notesTitle"), Constants.DEFAULT_CHARSET);
			notesDescription = URLDecoder.decode(request.getParameter("notesDesc"), Constants.DEFAULT_CHARSET);
		} catch (UnsupportedEncodingException e1) {
			getLogger().info("ChapterAction - saveNotes() -  Error while decoding notes text " + e1.getMessage());
		}

		ReaderNotes notes = new ReaderNotes();
		notes.setContentType(Constants.CONTENT_TYPE_NOTE);
		notes.setNoteType(Constants.INFO_TYPE_CHAPTER);
		notes.setGenericId(Long.valueOf(chapterId));

		boolean update = false;
		if (noteId != 0) {
			update = true;
			notes.setNoteId(noteId);
		}

		if (!update) {
			SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
			if (sto != null && sto.getUser() != null) {
				User user = sto.getUser();
				notes.setUserId(user.getUserId());
			}
		}

		notes.setNotesTitle(notesTitle);
		notes.setNotesData(notesDescription);

		try {
			readerService.saveNotes(notes, update);
			setSaveSuccess(true);
		} catch (Exception e) {
			getLogger().info("Error while saving reader notes for chaper : " + chapterId);
			setSaveSuccess(false);
		}

		return SUCCESS;
	}

	@Action(value = "fetchSavedNotes", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/reader/fetchSavedNotes.ftl") })
	public String fetchSavedNotes() {
		HttpServletRequest request = getRequest();
		String chapterId = request.getParameter("chapterId");

		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		if (sto != null && sto.getUser() != null) {
			List<ReaderNotes> notes = readerService.getNotesList(Long.valueOf(chapterId), sto.getUser().getUserId());
			request.setAttribute("readerNotes", notes);
		}

		return SUCCESS;
	}

	public String deleteNotes() {
		setDeleteSuccess(false);
		HttpServletRequest request = getRequest();
		String noteId = request.getParameter("noteId");

		try {
			readerService.deleteNote(Long.valueOf(noteId));
			setDeleteSuccess(true);
		} catch (Exception e) {
			getLogger().info("Erro while deleting reader note : " + noteId);
			setDeleteSuccess(false);
		}

		return SUCCESS;
	}

	public String saveAnnotation() {
		setSaveSuccess(false);
		HttpServletRequest request = getRequest();

		String chapterId = request.getParameter("chapterId");
		String divId = request.getParameter("divId");
		String selectedText = null;
		try {
			selectedText = URLDecoder.decode(request.getParameter("html"), Constants.DEFAULT_CHARSET);
		} catch (UnsupportedEncodingException e1) {
			getLogger().info("ChapterAction - saveAnnotation() -  Error while decoding text " + e1.getMessage());
		}

		ReaderAnnotation annotation = new ReaderAnnotation();
		annotation.setAnnotationFor(Constants.INFO_TYPE_CHAPTER);
		annotation.setAnnotationType(Constants.ANNOTATION_TYPE_HIGHLIGHT);
		annotation.setGenericId(Long.valueOf(chapterId));
		annotation.setDivId(divId);

		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			annotation.setUserId(user.getUserId());
		}

		annotation.setSelectedText(selectedText);

		try {
			readerService.saveAnnotation(annotation);
			/*setSaveSuccess(true);*/
			String readerAnnotations = readerService.getAnnotationList(Long.parseLong(chapterId), sto.getUser().getUserId(), Constants.ANNOTATION_TYPE_HIGHLIGHT);
			request.setAttribute("annotationData", readerAnnotations);
			setAjaxResponse(readerAnnotations);
		} catch (Exception e) {
			getLogger().info("Error while saving reader annotation for chaper : " + chapterId);
			/*setSaveSuccess(false);*/
			setAjaxResponse("Error");
		}

		return SUCCESS;
	}

	public String removeAnnotation() {
		setSaveSuccess(false);
		HttpServletRequest request = getRequest();

		String chapterId = request.getParameter("chapterId");
		String divId = request.getParameter("divId");
		String selectedText = null;
		try {
			selectedText = URLDecoder.decode(request.getParameter("html"), Constants.DEFAULT_CHARSET);
		} catch (UnsupportedEncodingException e1) {
			getLogger().info("ChapterAction - saveAnnotation() -  Error while decoding text " + e1.getMessage());
		}

		ReaderAnnotation annotation = new ReaderAnnotation();
		annotation.setAnnotationFor(Constants.INFO_TYPE_CHAPTER);
		annotation.setAnnotationType(Constants.ANNOTATION_TYPE_HIGHLIGHT);
		annotation.setGenericId(Long.valueOf(chapterId));
		annotation.setDivId(divId);

		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			annotation.setUserId(user.getUserId());
		}

		annotation.setSelectedText(selectedText);

		try {
			List<ReaderAnnotation> readerAnnotationIds = readerService.getAnnotationIds(annotation);
			if (CollectionUtils.isNotEmpty(readerAnnotationIds)) {
				for (int i = 0; i < readerAnnotationIds.size(); i++) {
					readerService.removeAnnotation(readerAnnotationIds.get(i).getAnnotationId());
				}
				String readerAnnotations = readerService.getAnnotationList(Long.parseLong(chapterId), sto.getUser().getUserId(), Constants.ANNOTATION_TYPE_HIGHLIGHT);
				request.setAttribute("annotationData", readerAnnotations);
				setAjaxResponse(readerAnnotations);
			} else {
				setAjaxResponse("Empty");
			}

		} catch (Exception e) {
			getLogger().info("Error while saving reader annotation for chaper : " + chapterId);
			/*setSaveSuccess(false);*/
			setAjaxResponse("Error");
		}

		return SUCCESS;
	}

	public String fetchChapterFileName() {
		HttpServletRequest request = getRequest();

		String isbn = request.getParameter("isbn");
		int pageNo = Integer.parseInt(request.getParameter("pageNo"));

		try {
			setAjaxResponse(readerService.fetchChapterFileName(isbn, pageNo));
		} catch (Exception e) {
			setAjaxResponse("un");
		}

		return SUCCESS;

	}

	public String saveBookmark() {
		setSaveSuccess(false);
		HttpServletRequest request = getRequest();

		FavouriteDTO favourite = new FavouriteDTO();

		String chapterId = request.getParameter("chapterId");
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			favourite.setUserId(user.getUserId());
		}

		PublisherDTO publisher = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		favourite.setPublisherId(Long.valueOf(publisher.getPublisherId()));
		favourite.setFavouriteType(Constants.INFO_TYPE_CHAPTER);
		favourite.setFavouriteTypeId(Long.valueOf(chapterId));

		try {
			favouriteService.saveFavorite(favourite);
			setSaveSuccess(true);
		} catch (Exception e) {
			getLogger().info("Error while saving bookmark for chapter : " + chapterId);
			setSaveSuccess(false);
		}

		return SUCCESS;
	}

}
