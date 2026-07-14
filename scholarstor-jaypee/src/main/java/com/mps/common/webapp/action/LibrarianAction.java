package com.mps.common.webapp.action;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.model.Book;
import com.mps.book.service.BookService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;

public class LibrarianAction extends BaseAction {
	private static final long serialVersionUID = -7739453511906878617L;

	public static final String FILE_SEP = "/";

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Autowired
	protected IBrowseService iBrowseService;

	@Resource
	private JournalService journalService;

	@Autowired
	private BookService bookService;

	@Autowired
	private VideoService videoService;

	private String ajaxResponse;

	private String contentType;
	private String fileName;
	private InputStream inputStream;

	@Action(value = "librarian", results = { @Result(name = SUCCESS, location = "ftl/librarian.ftl") })
	public String subCategoryAction() {
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletRequest request = getRequest();
		  HttpServletResponse response = getResponse();
		  if(GoogleIndexingNonDoiAndJCodeValidation.librarianUrlCheck(request, response, getLogger())==null) {
		  return null;
		  }
			
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		  if (sto.getUser() != null) {
				request.setAttribute("user", sto.getUser());
			}

		List<SubjectCategoryData> subjectList = subjectCategoryService.getSecondLevelSubjectCategories(false);
		getRequest().setAttribute("subjectList", subjectList);
		/*fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "contentList", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/librarian/librarianContentList.ftl") })
	public String contentList() {
		getLogger().debug("LibrarianAction Content List :::");
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateExcludeNonSunPharma(request, response, getLogger(),"contentList","LibrarianAction.java","contentList()")==null) {
	   return null;
	   }

		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;

	}

	public String csvFilterSel() throws IOException {
		getLogger().debug("LibrarianAction CsvFilterSel :::");
		HttpServletRequest request = getRequest();
		HttpServletResponse responseObject = getResponse();
		String selectedValue = request.getParameter("str");
		String[] items = selectedValue.replaceAll("\\[", "").replaceAll("\\]", "").split(",");
		String strType = request.getParameter("strType");
		List<Book> bookjournalList = null;
		List<String> headers = Arrays.asList(selectedValue.split(","));

		if (strType.equals(Constants.MARC_RECORD_SPECIALITY) || strType.equals(Constants.MARC_RECORD_JOURNAL) || strType.equals(Constants.MARC_RECORD_ISBN)) {
			try (Workbook workbook = new HSSFWorkbook();) {
				Sheet sheet = workbook.createSheet();
				Font font = workbook.createFont();
				CellStyle style = workbook.createCellStyle();
				font.setFontName("Arial");
				font.setBold(true);
				font.setColor(IndexedColors.BLACK.getIndex());
				style.setAlignment(HorizontalAlignment.CENTER);
				Row header = sheet.createRow(0);
				style.setFont(font);
				header.createCell(0).setCellValue("ISBN/ISSN");
				header.getCell(0).setCellStyle(style);
				header.createCell(1).setCellValue("Title");
				header.getCell(1).setCellStyle(style);

				header.createCell(2).setCellValue("DOI");
				header.getCell(2).setCellStyle(style);
				header.createCell(3).setCellValue("Type");
				header.getCell(3).setCellStyle(style);

				int rowCount = 1;
				if (strType.equals(Constants.MARC_RECORD_SPECIALITY)) {
					bookjournalList = iBrowseService.getMARCRecordsbySpeciality(items);
					for (Book book : bookjournalList) {
						Row aRow = sheet.createRow(rowCount++);
						aRow.createCell(0).setCellValue(book.getIsbn());
						aRow.createCell(1).setCellValue(book.getBookTitle());
						aRow.createCell(2).setCellValue(book.getDoi());
						aRow.createCell(3).setCellValue(book.getContentType());
					}
				} else if (strType.equals(Constants.MARC_RECORD_JOURNAL)) {
					List<Journal> journalNameList = journalService.getAllJournal();
					for (Journal journal : journalNameList) {
						Row aRow = sheet.createRow(rowCount++);
						aRow.createCell(0).setCellValue(journal.getIssn());
						aRow.createCell(1).setCellValue(journal.getJournalTitle());
						aRow.createCell(2).setCellValue(journal.getJournalDOI());
						aRow.createCell(3).setCellValue(Constants.PUB_TYPE_JOURNAL);
					}
				} else if (strType.equals(Constants.MARC_RECORD_ISBN)) {
					List<Book> books = null;
					try {
						books = bookService.getBookDetailsByIsbn(selectedValue);
					} catch (Exception e) {
						getLogger().error("Class: librarianAction in MARCRecordByISBN  Method: getBookDetailsByIsbn() " + e);

					}
					for (Book book : books) {
						Row aRow = sheet.createRow(rowCount++);
						aRow.createCell(0).setCellValue(book.getIsbn());
						aRow.createCell(1).setCellValue(book.getBookTitle());
						aRow.createCell(2).setCellValue(book.getDoi());
						aRow.createCell(3).setCellValue(book.getContentType());
					}
				}
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				workbook.write(baos);
				setInputStream(new ByteArrayInputStream(baos.toByteArray()));
			}
		} else if (strType.equals(Constants.INFO_TYPE_BOOK)) {
			List<Book> books = null;
			try {
				books = bookService.getBookDetailsBySelectedContent(selectedValue);
			} catch (Exception e) {
				getLogger().error("Class: librarianAction in Book  Method: getbookDeatil() " + e);

			}

			try (Workbook workbook = new HSSFWorkbook();) {
				Sheet sheet = workbook.createSheet();
				Font font = workbook.createFont();
				CellStyle style = workbook.createCellStyle();
				font.setFontName("Arial");
				font.setBold(true);
				font.setColor(IndexedColors.BLACK.getIndex());
				style.setAlignment(HorizontalAlignment.CENTER);
				Row header = sheet.createRow(0);

				style.setFont(font);
				for (int i = 0; i < headers.size(); i++) {
					header.createCell(i).setCellValue(headers.get(i));
					header.getCell(i).setCellStyle(style);
				}
				int rowCount = 1;
				if (CollectionUtils.isNotEmpty(books)) {
					for (Book book : books) {
						int i = 0;
						Row aRow = sheet.createRow(rowCount++);
						aRow.createCell(i).setCellValue(book.getBookTitle());
						aRow.createCell(++i).setCellValue(book.getDoi());
						aRow.createCell(++i).setCellValue(book.getIsbn());
						aRow.createCell(++i).setCellValue(book.getContributors());
						if (selectedValue.contains("Speciality")) {
							aRow.createCell(++i).setCellValue(book.getBookSubjects());
						}
						if (selectedValue.contains("Category")) {
							aRow.createCell(++i).setCellValue(book.getCategory());
						}
						if (selectedValue.contains("Type")) {
							aRow.createCell(++i).setCellValue(book.getBookType());
						}
						if (selectedValue.contains("Edition")) {
							aRow.createCell(++i).setCellValue(book.getEdition());
						}
						if (selectedValue.contains("CopyrightYear")) {
							aRow.createCell(++i).setCellValue(book.getYear());
						}
						if (selectedValue.contains("URL")) {
							aRow.createCell(++i).setCellValue(getHomePageUrl() + FILE_SEP + "book" + FILE_SEP + book.getIsbn());
						}
					}
				}
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				workbook.write(baos);
				setInputStream(new ByteArrayInputStream(baos.toByteArray()));
			}

		} else if (strType.equals(Constants.PUB_TYPE_JOURNAL)) {
			List<Journal> journals = null;
			try {
				journals = journalService.getAllJournal();
			} catch (Exception e) {
				getLogger().error("Class: librarianAction in journal  Method: getAllJournal() " + e);

			}

			try (Workbook workbook = new HSSFWorkbook();) {
				Sheet sheet = workbook.createSheet();
				Font font = workbook.createFont();
				CellStyle style = workbook.createCellStyle();
				font.setFontName("Arial");
				font.setBold(true);
				font.setColor(IndexedColors.BLACK.getIndex());
				style.setAlignment(HorizontalAlignment.CENTER);
				Row header = sheet.createRow(0);

				style.setFont(font);
				for (int i = 0; i < headers.size(); i++) {
					header.createCell(i).setCellValue(headers.get(i));
					header.getCell(i).setCellStyle(style);
				}
				int rowCount = 1;
				if (CollectionUtils.isNotEmpty(journals)) {
					for (Journal journal : journals) {
						int i = 0;
						Row aRow = sheet.createRow(rowCount++);
						aRow.createCell(i).setCellValue(journal.getJournalTitle());
						aRow.createCell(++i).setCellValue(journal.getJournalDOI());
						aRow.createCell(++i).setCellValue(journal.getIssn());
						aRow.createCell(++i).setCellValue(journal.getEditorInChiefList());
						if (selectedValue.contains("Affiliated")) {
							aRow.createCell(++i).setCellValue(journal.getSocietyTitle());
						}
						if (selectedValue.contains("EISSN")) {
							aRow.createCell(++i).setCellValue(journal.getEissn());
						}
						if (selectedValue.contains("Frequency")) {
							aRow.createCell(++i).setCellValue(journal.getNoOfIssues());
						}
						if (selectedValue.contains("Subject")) {
							aRow.createCell(++i).setCellValue(journal.getJournalSubjectName());
						}
						if (selectedValue.contains("URL")) { 
							aRow.createCell(++i).setCellValue(getHomePageUrl() + FILE_SEP + "browseJournal" + FILE_SEP + journal.getJournalCode());
						}
					}
				}
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				workbook.write(baos);
				setInputStream(new ByteArrayInputStream(baos.toByteArray()));
			}

		} else if (strType.equals(Constants.INFO_TYPE_VIDEO)) {
			List<Video> videoes = null;
			try {
				videoes = videoService.getVideoList(getPublisherCode());
			} catch (Exception e) {
				getLogger().error("Class: librarianAction in Video  Method: getVideoList() " + e);

			}

			try (HSSFWorkbook workbook = new HSSFWorkbook();) {
				Sheet sheet = workbook.createSheet();
				Font font = workbook.createFont();
				CellStyle style = workbook.createCellStyle();
				font.setFontName("Arial");
				font.setBold(true);
				font.setColor(IndexedColors.BLACK.getIndex());
				style.setAlignment(HorizontalAlignment.CENTER);
				Row header = sheet.createRow(0);

				style.setFont(font);
				for (int i = 0; i < headers.size(); i++) {
					header.createCell(i).setCellValue(headers.get(i));
					header.getCell(i).setCellStyle(style);
				}
				int rowCount = 1;
				if (CollectionUtils.isNotEmpty(videoes)) {
					for (Video video : videoes) {
						int i = 0;
						Row aRow = sheet.createRow(rowCount++);
						aRow.createCell(i).setCellValue(video.getTitle());
						aRow.createCell(++i).setCellValue(video.getBookTitle());
						aRow.createCell(++i).setCellValue(video.getIsbn());
						aRow.createCell(++i).setCellValue(video.getAuthors());
						if (selectedValue.contains("Speciality")) {
							aRow.createCell(++i).setCellValue(video.getSubjects());
						}
						if (selectedValue.contains("Category")) {
							aRow.createCell(++i).setCellValue(video.getCategory());
						}
						if (selectedValue.contains("URL")) {
							aRow.createCell(++i).setCellValue(getHomePageUrl() + FILE_SEP + "video" + FILE_SEP + video.getIsbn() + FILE_SEP + video.getVideoId());
						}
					}
				}
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				workbook.write(baos);
				setInputStream(new ByteArrayInputStream(baos.toByteArray()));
			}
		}

		setContentType(Constants.CONTENT_TYPE_CSV);
		responseObject.setCharacterEncoding(Constants.DEFAULT_CHARSET);
		setFileName(strType + ".csv");
		getLogger().debug(strType + " Content List Csv File Generated................");
		return SUCCESS;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public InputStream getInputStream() {
		return inputStream;
	}

	public void setInputStream(InputStream inputStream) {
		this.inputStream = inputStream;
	}
}
