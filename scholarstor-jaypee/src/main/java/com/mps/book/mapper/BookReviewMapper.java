package com.mps.book.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;

import com.mps.book.model.BookReview;

public class BookReviewMapper implements RowMapper<BookReview> {

	@Override
	public BookReview mapRow(ResultSet rs, int rowNum) throws SQLException {
		BookReview bookReview = new BookReview();
		bookReview.setBookId(rs.getLong("book_id"));
		bookReview.setIsbn(rs.getString("isbn"));
		bookReview.setDoi(rs.getString("doi"));
		bookReview.setBookTitle(rs.getString("book_title"));
		bookReview.setBookLogo(rs.getString("book_logo"));
		bookReview.setEdition(rs.getString("edition"));
		bookReview.setYear(rs.getString("publishing_year"));
		if (StringUtils.isNotBlank(rs.getString("authors"))) {
			bookReview.setContributors(rs.getString("authors"));
		} else {
			bookReview.setEditedBook(true);
			bookReview.setContributors(rs.getString("editors"));
		}
		bookReview.setBookDescription(rs.getString("overview"));
		bookReview.setPublisherCode(rs.getString("publisher_code"));
		bookReview.setReviewBy(rs.getString("review_by"));
		bookReview.setReviewFileName(rs.getString("file_name"));

		return bookReview;
	}

}
