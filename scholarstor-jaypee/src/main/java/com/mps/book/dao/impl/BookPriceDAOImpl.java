package com.mps.book.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.book.dao.BookPriceDAO;
import com.mps.book.model.BookPriceDTO;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;

@Repository("bookPriceDAO")
public class BookPriceDAOImpl extends GenericDaoImpl<BookPriceDTO, Long> implements BookPriceDAO, RowMapper<BookPriceDTO> {

	public BookPriceDAOImpl() {
		super(BookPriceDTO.class);
	}

	@Override
	public String getTableName() {
		return null;
	}

	@Override
	public String getPrimaryKey() {
		return null;
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return null;
	}

	@Override
	public BookPriceDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
		return null;
	}

	@Override
	public int getBookPurchaseDetail(String isbn, Long userId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(1) FROM user_artifact_purchase uap, book bk WHERE bk.book_id = uap.artifact_id ");
		sb.append("AND uap.artifact_type = '" + Constants.INFO_TYPE_BOOK + "' AND bk.isbn = ? AND uap.user_id = ? AND uap.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new Object[] { isbn, userId }, new SingleColumnRowMapper<Integer>(Integer.class));
	}

}
