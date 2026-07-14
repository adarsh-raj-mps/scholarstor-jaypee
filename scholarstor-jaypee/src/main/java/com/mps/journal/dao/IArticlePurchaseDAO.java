package com.mps.journal.dao;

import java.util.List;

import org.springframework.dao.DataAccessException;

import com.mps.common.dao.GenericDao;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionOrderDTO;

public interface IArticlePurchaseDAO extends GenericDao<SubscriptionDTO, Long> {

	List<SubscriptionDTO> getArticlePurchaseDetails(String jcode, String countryCode);

	List<SubscriptionDTO> getArticlePurchaseDetailsByPubId(long articlePubId, long regionId);

	List<SubscriptionDTO> getArticlePurchaseDetailsBySubjectId(long journalId, long regionId);

	List<SubscriptionDTO> getArticlePurchaseDetailsByJournalId(long journalId, long regionId);

	List<SubscriptionDTO> getArticlePurchaseDetailsByArticleId(long articleId, long regionId);

	List<UserArticlePurchaseDTO> getUserArticlePurchase(Long user_id);

	List<SubscriptionOrderDTO> showOrders(Long userId) throws DataAccessException;

	List<SubscriptionDTO> showOrderDetail(int orderId);

	int getExistenceArticlePurchase(String articleDoi, Long userId);

	List<SubscriptionDTO> getArticlePurchaseDetailsByArticleIdAndType(SubscriptionDTO articlePurchaseDTO, String priceType, int accessPeriod);

	List<SubscriptionDTO> getArticlePurchaseDetailsByJournalIdAndType(SubscriptionDTO articlePurchaseDTO, String priceType, int accessPeriod);

	List<SubscriptionDTO> getArticlePurchaseDetailsByPublisherIdAndType(SubscriptionDTO articlePurchaseDTO, String priceType, int accessPeriod);

	List<String> getUserSubscriptionList(Long userId);

	int getJournalPurchaseDetail(String journalCode, Long userId);

	List<String> getInstitutionSubscriptionList(String instituteId);

	List<String> getCiplaUserSubscriptionList(Long userId);

	List<String> getInstitutionalUserSubscriptionList(Long userId);
}
