package com.mps.common.dao;

import com.mps.common.model.ContactUs;

public interface ContactUsDAO extends GenericDao<ContactUs, Long> {

	public int saveContactUsForm(ContactUs contactUs);

}
