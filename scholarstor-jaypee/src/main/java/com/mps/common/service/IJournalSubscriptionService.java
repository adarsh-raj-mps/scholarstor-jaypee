package com.mps.common.service;

import java.util.List;
import java.util.Map;

import com.mps.common.model.CountryDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.journal.model.SubscriptionDTO;

public interface IJournalSubscriptionService {
	List<CountryDTO> setCountryDetail();

	Map<String, List<SubscriptionDTO>> getSubscriptionTypeDTO(String journalCode, String country);

	List<PublisherDTO> getPublisherDetail();

	List<CountryDTO> getCountryDetails(String countryCode);

	SubscriptionDTO getSubscriptionDetails(String journalCode, String country, String type, int duration);

}
