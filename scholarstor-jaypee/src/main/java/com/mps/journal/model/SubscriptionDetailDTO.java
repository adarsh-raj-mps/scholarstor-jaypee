package com.mps.journal.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.mps.common.model.CountryDTO;

public class SubscriptionDetailDTO implements Serializable {

	private static final long serialVersionUID = 5882477177523016487L;

	private SubscriptionDTO journalSubsciptionDTO;
	private SubscriptionDTO articlePurchaseDTO;
	private List<CountryDTO> countryDTOList;
	private List<SubscriptionDurationDTO> subscriptionDurationDTO;
	private Map<String, List<SubscriptionDTO>> subscriptionTypeDTO;

	private Map<String, List<SubscriptionDTO>> articlePurchaseTypeDTO;

	/* Added: Journal List */
	private List<Journal> journalList;

	public List<Journal> getJournalList() {
		return journalList;
	}

	public void setJournalList(List<Journal> journalList) {
		this.journalList = journalList;
	}

	/* Ended: Journal List */

	public SubscriptionDTO getJournalSubsciptionDTO() {
		return journalSubsciptionDTO;
	}

	public void setJournalSubsciptionDTO(SubscriptionDTO journalSubsciptionDTO) {
		this.journalSubsciptionDTO = journalSubsciptionDTO;
	}

	public SubscriptionDTO getArticlePurchaseDTO() {
		return articlePurchaseDTO;
	}

	public void setArticlePurchaseDTO(SubscriptionDTO articlePurchaseDTO) {
		this.articlePurchaseDTO = articlePurchaseDTO;
	}

	public List<CountryDTO> getCountryDTOList() {
		return countryDTOList;
	}

	public void setCountryDTOList(List<CountryDTO> countryDTOList) {
		this.countryDTOList = countryDTOList;
	}

	public List<SubscriptionDurationDTO> getSubscriptionDurationDTO() {
		return subscriptionDurationDTO;
	}

	public void setSubscriptionDurationDTO(List<SubscriptionDurationDTO> subscriptionDurationDTO) {
		this.subscriptionDurationDTO = subscriptionDurationDTO;
	}

	public Map<String, List<SubscriptionDTO>> getSubscriptionTypeDTO() {
		return subscriptionTypeDTO;
	}

	public void setSubscriptionTypeDTO(Map<String, List<SubscriptionDTO>> subscriptionTypeDTO) {
		this.subscriptionTypeDTO = subscriptionTypeDTO;
	}

	public Map<String, List<SubscriptionDTO>> getArticlePurchaseTypeDTO() {
		return articlePurchaseTypeDTO;
	}

	public void setArticlePurchaseTypeDTO(Map<String, List<SubscriptionDTO>> articlePurchaseTypeDTO) {
		this.articlePurchaseTypeDTO = articlePurchaseTypeDTO;
	}

	@Override
	public String toString() {
		return "SubscriptionDetailDTO [journalSubsciptionDTO=" + journalSubsciptionDTO + ", articlePurchaseDTO=" + articlePurchaseDTO + ", countryDTOList=" + countryDTOList + ", subscriptionDurationDTO=" + subscriptionDurationDTO + ", subscriptionTypeDTO=" + subscriptionTypeDTO
				+ ", articlePurchaseTypeDTO=" + articlePurchaseTypeDTO + ", journalList=" + journalList + "]";
	}
	

}
