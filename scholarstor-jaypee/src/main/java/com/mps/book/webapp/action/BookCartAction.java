package com.mps.book.webapp.action;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.service.BookService;
import com.mps.common.model.LabelValue;
import com.mps.common.webapp.action.BaseAction;

public class BookCartAction extends BaseAction {

	private static final long serialVersionUID = 608666472995094081L;

	@Autowired
	private BookService bookService;

	private List<LabelValue> bookList;

	public List<LabelValue> getBookList() {
		return bookList;
	}

	public void setBookList(List<LabelValue> bookList) {
		this.bookList = bookList;
	}

	public String fetchBookList() {
		HttpServletRequest request = getRequest();
		String id = request.getParameter("id");
		setBookList(bookService.getBookBySubjectId(Long.valueOf(id)));
		return SUCCESS;
	}

}
