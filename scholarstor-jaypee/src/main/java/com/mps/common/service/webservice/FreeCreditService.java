package com.mps.common.service.webservice;

public interface FreeCreditService {
	public String updateUsedFreeToken(String uid, String doi, String token);

	public String getFreeTokenDetail(String uid, String token);

}
