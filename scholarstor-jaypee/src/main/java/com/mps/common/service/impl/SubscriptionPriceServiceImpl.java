package com.mps.common.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.book.model.BookFormat;
import com.mps.book.model.BookResourceBean;
import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.model.LabelValue;
import com.mps.common.model.PriceType;
import com.mps.common.model.ResourceBean;
import com.mps.common.service.ISubscriptionPriceService;
import com.mps.journal.dao.SubscriptionPriceDAO;
import com.mps.journal.model.SubscriptionPriceDTO;

@Service("subscriptionPriceService")
public class SubscriptionPriceServiceImpl implements ISubscriptionPriceService {

	private static final Logger log = LogManager.getLogger(SubscriptionPriceServiceImpl.class);

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Autowired
	private SubscriptionPriceDAO subscriptionPriceDAO;

	@Override
	public List<SubscriptionPriceDTO> getArticlePriceDetails(ResourceBean resourceBean) {

		List<SubscriptionPriceDTO> subscriptionPriceDTOList;
		long regionId = resourceBean.getRegionId();

		subscriptionPriceDTOList = subscriptionPriceDAO.getArticlePriceByTypes(Constants.INFO_TYPE_ARTICLE, resourceBean.getArticleId(), regionId);

		if (subscriptionPriceDTOList == null) {
			subscriptionPriceDTOList = subscriptionPriceDAO.getArticlePriceByTypes(Constants.INFO_TYPE_JOURNAL, resourceBean.getJournalId(), regionId);
		}
		if (subscriptionPriceDTOList == null) {
			subscriptionPriceDTOList = subscriptionPriceDAO.getArticlePriceByTypes(Constants.INFO_TYPE_PUBLISHER, resourceBean.getArticlePubId(), regionId);
		}

		if (subscriptionPriceDTOList != null && !subscriptionPriceDTOList.isEmpty()) {
			for (SubscriptionPriceDTO subscriptionPriceDTO : subscriptionPriceDTOList) {
				subscriptionPriceDTO.setArtifactTitle(resourceBean.getTitle());
				subscriptionPriceDTO.setArtifactId(resourceBean.getArticleId());
				subscriptionPriceDTO.setSubscriptionCategory(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL);
				subscriptionPriceDTO.setSubscriptionCategoryId(subscriptionDaoImpl.getSubscriptionCategoryId(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL));
				subscriptionPriceDTO.setCountryCode(resourceBean.getAcountry());
				subscriptionPriceDTO.setArtifactCode(resourceBean.getJournalCode());
				subscriptionPriceDTO.setArtifactType(Constants.INFO_TYPE_ARTICLE);
			}
		}

		return subscriptionPriceDTOList;

	}

	@Override
	public Map<String, String> getJournalPriceDetails(ResourceBean resourceBean) {

		List<SubscriptionPriceDTO> subscriptionPriceDTOList;
		Map<String, String> subscriptionPriceDTOMap = null;
		subscriptionPriceDTOList = subscriptionPriceDAO.getJournalPriceByType(resourceBean.getJournalId());

		if (CollectionUtils.isNotEmpty(subscriptionPriceDTOList)) {
			if (subscriptionPriceDTOList != null && !subscriptionPriceDTOList.isEmpty()) {
				subscriptionPriceDTOList = subscriptionPriceDTOList.stream().filter(a -> "Print".equals(a.getArtifactFormat())).collect(Collectors.toList());

				subscriptionPriceDTOList.forEach(subscriptionPriceDTO -> {
					subscriptionPriceDTO.setArtifactId(Long.valueOf(resourceBean.getJournalId()));
					subscriptionPriceDTO.setArtifactCode(resourceBean.getJournalCode());
					subscriptionPriceDTO.setArtifactTitle(resourceBean.getJournalTitle());
					subscriptionPriceDTO.setArtifactType(Constants.INFO_TYPE_JOURNAL);
				});
				subscriptionPriceDTOMap = new HashMap<>();
				for (SubscriptionPriceDTO subscriptionPriceDTO : subscriptionPriceDTOList) {
					subscriptionPriceDTOMap.put(subscriptionPriceDTO.getSubscriptionCategory() + "(" + subscriptionPriceDTO.getCurrencyCode() + ")", String.valueOf(subscriptionPriceDTO.getPrice()));
				}
			}
		}
		return subscriptionPriceDTOMap;
	}

	@Override
	public List<SubscriptionPriceDTO> getBookPriceDetails(BookResourceBean bookResourceBean) {

		List<SubscriptionPriceDTO> subscriptionPriceDTOList = subscriptionPriceDAO.getBookPrice(bookResourceBean.getBookId(), bookResourceBean.getRegionId());

		if (subscriptionPriceDTOList != null && !subscriptionPriceDTOList.isEmpty()) {
			for (SubscriptionPriceDTO subscriptionPriceDTO : subscriptionPriceDTOList) {
				subscriptionPriceDTO.setArtifactId(bookResourceBean.getBookId());
				subscriptionPriceDTO.setArtifactTitle(bookResourceBean.getBookTitle());
				subscriptionPriceDTO.setCountryCode(bookResourceBean.getCountry());
			}
		}

		return subscriptionPriceDTOList;
	}

	@Override
	public List<PriceType> getPriceType() {
		return subscriptionPriceDAO.getPriceType();
	}

	@Override
	public List<BookFormat> getBookFormat() {
		return subscriptionPriceDAO.getBookFormat();
	}

	@Override
	public LabelValue fetchBookPrice(String isbn, long regionId, long subTypeId, long bookFormatId, long priceTypeId) {
		LabelValue price = null;
		try {
			price = subscriptionPriceDAO.fetchBookPrice(isbn, regionId, bookFormatId, priceTypeId, subTypeId);
		} catch (Exception e) {
			log.error("");
			price = null;
		}

		return price;
	}

	@Override
	public Map<String, String> getIssuePriceDetails(ResourceBean resourceBean) {

		List<SubscriptionPriceDTO> subscriptionPriceDTOList = null;
		HashMap<String, String> subscriptionPriceDTOMap = new HashMap<>();
		try {
			subscriptionPriceDTOList = subscriptionPriceDAO.getIssuePriceByType(resourceBean.getJournalId());
			if (subscriptionPriceDTOList != null && !subscriptionPriceDTOList.isEmpty()) {
				subscriptionPriceDTOList = subscriptionPriceDTOList.stream().filter(a -> "Print".equals(a.getArtifactFormat())).collect(Collectors.toList());

				subscriptionPriceDTOList.forEach(subscriptionPriceDTO -> {
					subscriptionPriceDTO.setArtifactId(Long.valueOf(resourceBean.getJournalId()));
					subscriptionPriceDTO.setArtifactCode(resourceBean.getJournalCode());
					subscriptionPriceDTO.setArtifactTitle(resourceBean.getJournalTitle());
					subscriptionPriceDTO.setArtifactType(Constants.INFO_TYPE_ISSUE);
				});

				for (SubscriptionPriceDTO subscriptionPriceDTO : subscriptionPriceDTOList) {
					subscriptionPriceDTOMap.put(subscriptionPriceDTO.getSubscriptionCategory() + "(" + subscriptionPriceDTO.getCurrencyCode() + ")", String.valueOf(subscriptionPriceDTO.getPrice()));
				}
			}
		} catch (Exception e) {
			log.error("Class SubscriptionPriceServiceImpl : getIssuePriceDetails() : " + e.getMessage());
		}

		return subscriptionPriceDTOMap;
	}

	@Override
	public LabelValue fetchJournalPrice(String jCode, long regionId, long subTypeId, long formatId, String years) {
		LabelValue journalPrice = null;
		try {
			String yearArray[] = years.replace("0,", "").split(",");

			if (ArrayUtils.isNotEmpty(yearArray)) {
				List<SubscriptionPriceDTO> subscriptionList = new ArrayList<>();
				for (String year : yearArray) {
					subscriptionList.add(subscriptionPriceDAO.fetchJournalPrice(jCode, regionId, subTypeId, formatId, year));
				}

				if (CollectionUtils.isNotEmpty(subscriptionList)) {
					float price = 0.0f;
					StringBuilder sb = new StringBuilder();
					for (SubscriptionPriceDTO sub : subscriptionList) {
						price = price + sub.getPrice();
						sb.append(sub.getArtifactId() + ",");
					}
					journalPrice = new LabelValue(sb.toString().substring(0, sb.toString().length() - 1), subscriptionList.get(0).getCurSymbol() + price);
				}
			}
		} catch (Exception e) {
			log.error("");
			journalPrice = null;
		}
		return journalPrice;
	}

	@Override
	public LabelValue fetchIssuePrice(Long journalId, long regionId, long subTypeId, long formatId, String years) {
		LabelValue issuePrice = null;
		try {
			issuePrice = subscriptionPriceDAO.fetchIssuePrice(journalId, regionId, subTypeId, formatId, years);
		} catch (Exception e) {
			log.error("");
			issuePrice = null;
		}
		return issuePrice;
	}
}
