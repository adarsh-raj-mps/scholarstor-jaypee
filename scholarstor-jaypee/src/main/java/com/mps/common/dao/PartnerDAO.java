package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.Partner;

public interface PartnerDAO extends GenericDao<Partner, Long> {

	public List<Partner> getPartners(String countryCode, int startCount, int total);

	public List<String> getPartnersRegion();

	public int getPartnerCount(String countryCode);

}
