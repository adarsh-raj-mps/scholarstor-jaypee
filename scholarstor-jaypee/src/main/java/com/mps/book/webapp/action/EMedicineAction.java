package com.mps.book.webapp.action;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.model.Book;
import com.mps.book.service.BookService;
import com.mps.common.Constants;
import com.mps.common.model.Banner;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.webapp.action.BaseAction;

public class EMedicineAction extends BaseAction {
	private static final long serialVersionUID = 2162081408918941160L;

	@Autowired
	private BookService bookService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Action(value = "eMedicineHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/eMedicine/eMedicineHome.ftl") })
	public String eMedicineHome() {
		getLogger().debug("Start eMedicineHome");
		HttpServletRequest request = getRequest();

		List<Book> recentBooks = bookService.getRecentBookByPubCode(getPublisherCode(), false, 9, getUseAWSS3(), getCloudfrontURL(), "", null);
		request.setAttribute("recentBooks", recentBooks);

		List<Book> bookList = bookService.getRecentBookByPubCode(getPublisherCode(), false, 0, getUseAWSS3(), getCloudfrontURL(), "", null);
		request.setAttribute("bookList", bookList);

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);

		return SUCCESS;
	}

}
