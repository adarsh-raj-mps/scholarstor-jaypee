package com.mps.common.service.webservice.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import com.mps.common.model.APIUser;
import com.mps.common.service.PersonalisationService;

@Service("personalisationService")
public class PersonalisationServiceImpl implements PersonalisationService {
	private static final Logger log = LogManager.getLogger(PersonalisationServiceImpl.class);

	@Override
	public String saveUserKeyword(String email, String doi, String keywordBody, APIUser apiUser) {
		return null;
	}

}
