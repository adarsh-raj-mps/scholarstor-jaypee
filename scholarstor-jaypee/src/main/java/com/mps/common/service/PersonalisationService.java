package com.mps.common.service;

import com.mps.common.model.APIUser;

public interface PersonalisationService {

	public String saveUserKeyword(String email, String doi, String keywordBody, APIUser apiUser);

}
