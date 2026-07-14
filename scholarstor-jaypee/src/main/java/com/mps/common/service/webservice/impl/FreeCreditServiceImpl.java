package com.mps.common.service.webservice.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import com.mps.common.service.webservice.FreeCreditService;

@Service("freeCreditService")
public class FreeCreditServiceImpl implements FreeCreditService {

	private static final Logger log = LogManager.getLogger(FreeCreditServiceImpl.class);

	@Override
	public String updateUsedFreeToken(String uid, String doi, String token) {
		return null;
	}

	@Override
	public String getFreeTokenDetail(String uid, String token) {
		return null;
	}

}
