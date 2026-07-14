package com.mps.book.bo;

import com.mps.book.model.BookResourceBean;
import com.mps.common.model.SessionTrackingObject;

public interface IBookChecker {
	int execute(SessionTrackingObject sto, BookResourceBean bookResourceBean);
}
