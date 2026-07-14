package com.mps.common.service.webservice;

import com.mps.common.model.CIplaUserApi;

public interface CiplaLogin {

	public CIplaUserApi ciplaUserAuthentication(String userName, String password);

}
