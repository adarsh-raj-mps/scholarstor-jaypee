package com.mps.common.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.dao.ICountryDAO;
import com.mps.common.dao.IPublisherDAO;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.common.service.IJournalSubscriptionService;
import com.mps.journal.model.SubscriptionDTO;

@Service("IJournalSubscriptionService")
public class JournalSubscriptionServiceImpl implements IJournalSubscriptionService {
	private static final Logger log = LogManager.getLogger(JournalSubscriptionServiceImpl.class);

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Autowired
	private IPublisherDAO publisherDAO;

	@Autowired
	private ICountryDAO countryDAO;

	private List<SubscriptionDTO> journalSubsciptionDTOList;

	@Override
	public SubscriptionDTO getSubscriptionDetails(String journalCode, String country, String type, int duration) {

		journalSubsciptionDTOList = new ArrayList<>();

		journalSubsciptionDTOList = getJournalSubsciptionDTOList(journalCode, country);

		// if null - getPublisherCountry
		if (CollectionUtils.isEmpty(journalSubsciptionDTOList)) {
			String countryCode = "";
			journalSubsciptionDTOList = getJournalSubsciptionDTOList(journalCode, countryCode);
		}

		return getUpdatedJournalSubsciptionDTO(journalSubsciptionDTOList, type, duration, country);

	}

	private SubscriptionDTO getUpdatedJournalSubsciptionDTO(List<SubscriptionDTO> journalSubsciptionDTOList, String type, int duration, String country) {
		SubscriptionDTO journalSubsciptionDTO = null;
		for (int i = 0; i < journalSubsciptionDTOList.size(); i++) {

			journalSubsciptionDTO = journalSubsciptionDTOList.get(i);
			if (journalSubsciptionDTO.getDuration() == duration && journalSubsciptionDTO.getSubscriptionCategory().equals(type)) {
				int issueCount = subscriptionDaoImpl.getIssueCount(journalSubsciptionDTO.getJournalCode());

				journalSubsciptionDTO.setPublisher(setPublisherDetail(journalSubsciptionDTO.getPublisherId()));
				journalSubsciptionDTO.setCountry(getCountryDetails(country));

				journalSubsciptionDTO.setIssueCount(issueCount);
				break;

			} else {
				journalSubsciptionDTOList.get(0).setPublisher(setPublisherDetail(journalSubsciptionDTO.getPublisherId()));
				journalSubsciptionDTOList.get(0).setCountry(getCountryDetails(country));
				journalSubsciptionDTO = journalSubsciptionDTOList.get(0);

			}

		}
		return journalSubsciptionDTO;
	}

	private List<SubscriptionDTO> getJournalSubsciptionDTOList(String journalCode, String country) {
		if (CollectionUtils.isEmpty(journalSubsciptionDTOList)) {
			try {
				journalSubsciptionDTOList = subscriptionDaoImpl.getSubscriptionDetails(journalCode, country);
				log.info("Size of List is : " + journalSubsciptionDTOList.size());
			} catch (DataAccessException e) {
				log.error("DataAccessException", e);
			}
		}
		return journalSubsciptionDTOList;
	}

	public PublisherDTO setPublisherDetail(long pubId) {
		List<PublisherDTO> publisherDetails = publisherDAO.getPublisherDetail(pubId);
		return publisherDetails.get(0);
	}

	@Override
	public List<CountryDTO> setCountryDetail() {
		List<CountryDTO> countryDetailsList = null;
		try {
			countryDetailsList = countryDAO.getCountryDetail();
		} catch (DataAccessException dae) {
			log.error("Class: JournalSubscriptionServiceImpl   Method: setCountryDetail() DataAccessException" + dae.getMessage());
		}
		return countryDetailsList;
	}

	@Override
	public Map<String, List<SubscriptionDTO>> getSubscriptionTypeDTO(String journalCode, String country) {
		if (CollectionUtils.isEmpty(journalSubsciptionDTOList)) {
			String countryCode = "";
			journalSubsciptionDTOList = getJournalSubsciptionDTOList(journalCode, countryCode);
		}

		Map<String, List<SubscriptionDTO>> journalSubsciptionMap = new HashMap<String, List<SubscriptionDTO>>();
		if (!CollectionUtils.isEmpty(journalSubsciptionDTOList)) {

			journalSubsciptionMap.put(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL, new ArrayList<SubscriptionDTO>());
			journalSubsciptionMap.put(Constants.SUBSCRIPTION_TYPE_INSTITUTIONAL, new ArrayList<SubscriptionDTO>());

			for (SubscriptionDTO journalSubsciptionDTO : journalSubsciptionDTOList) {
				journalSubsciptionMap.get(journalSubsciptionDTO.getSubscriptionCategory()).add(journalSubsciptionDTO);
			}

			for (Iterator<Map.Entry<String, List<SubscriptionDTO>>> journalSubsciptionItr = journalSubsciptionMap.entrySet().iterator(); journalSubsciptionItr.hasNext();) {
				Map.Entry<String, List<SubscriptionDTO>> entry = journalSubsciptionItr.next();
				if (entry.getValue().size() == 0) {
					journalSubsciptionItr.remove();

				}
			}
		}

		return journalSubsciptionMap;

	}

	@Override
	public List<CountryDTO> getCountryDetails(String countryCode) {
		List<CountryDTO> countryDetails = null;

		try {
			countryDetails = countryDAO.getCountryDetailByCode(countryCode);
			return countryDetails;
		} catch (DataAccessException dae) {

			log.error("SubscriptionServiceImpl.getCountryDetails() : " + dae.getMessage());
			return null;
		}

	}

	@Override
	public List<PublisherDTO> getPublisherDetail() {
		try {
			return publisherDAO.getPublisherDetail();
		} catch (DataAccessException dae) {

			log.error("PublisherDetails : " + dae.getMessage());
			return null;
		}

	}

}
