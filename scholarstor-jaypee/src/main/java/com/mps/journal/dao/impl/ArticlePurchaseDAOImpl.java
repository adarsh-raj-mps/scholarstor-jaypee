package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.journal.dao.IArticlePurchaseDAO;
import com.mps.journal.dao.mapper.ArticlePurchaseInfoMapper;
import com.mps.journal.dao.mapper.OrderDetailMapper;
import com.mps.journal.dao.mapper.OrderMapper;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionOrderDTO;

@Repository("articlePurchaseDAO")
public class ArticlePurchaseDAOImpl extends GenericDaoImpl<SubscriptionDTO, Long> implements IArticlePurchaseDAO, RowMapper<SubscriptionDTO> {

	public ArticlePurchaseDAOImpl() {
		super(SubscriptionDTO.class);
	}

	@Override
	public String getTableName() {
		return "map_article_price";
	}

	@Override
	public String getPrimaryKey() {
		return "article_price_id";
	}

	@Override
	public String getFields() {
		return "article_id, journal_id, publisher_id, region_id, currency_id, price, access_period, access_period_type, effective_period_start_date, effective_period_end_date, currency_symbol, country_name";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetails(String jcode, String countryCode) {
		return null;
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetailsByPubId(long articlePubId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT vsubs.* FROM varticlepurchase vsubs WHERE publisher_id = ? AND region_id = ? AND subject_id IS NULL");
		return getJDBC().query(sb.toString(), new Object[] { articlePubId, regionId }, this);
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetailsBySubjectId(long subjectId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT vsubs.* FROM varticlepurchase vsubs WHERE region_id = ? AND subject_id = ? AND article_id IS NULL");
		return getJDBC().query(sb.toString(), new Object[] { regionId, subjectId }, this);
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetailsByJournalId(long journalId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT vsubs.* FROM varticlepurchase vsubs WHERE region_id = ? AND journal_id = ?");
		return getJDBC().query(sb.toString(), new Object[] { regionId, journalId }, this);
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetailsByArticleId(long articleId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT vsubs.* FROM varticlepurchase vsubs WHERE region_id = ? AND article_id = ?");
		return getJDBC().query(sb.toString(), new Object[] { regionId, articleId }, this);
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetailsByArticleIdAndType(SubscriptionDTO articlePurchaseDTO, String priceType, int accessPeriod) {
		StringBuilder sb = new StringBuilder("SELECT vsubs.* FROM varticlepurchase vsubs WHERE article_id = ? AND price_type = ?  AND access_period = ?");
		return getJDBC().query(sb.toString(), new Object[] { articlePurchaseDTO.getArticleId(), priceType, accessPeriod }, this);
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetailsByJournalIdAndType(SubscriptionDTO articlePurchaseDTO, String priceType, int accessPeriod) {
		StringBuilder sb = new StringBuilder("SELECT vsubs.* FROM varticlepurchase vsubs WHERE journal_id = ? AND price_type = ? AND access_period = ?");
		return getJDBC().query(sb.toString(), new Object[] { articlePurchaseDTO.getJournalId(), priceType, accessPeriod }, this);
	}

	@Override
	public List<SubscriptionDTO> getArticlePurchaseDetailsByPublisherIdAndType(SubscriptionDTO articlePurchaseDTO, String priceType, int accessPeriod) {
		StringBuilder sb = new StringBuilder("SELECT vsubs.* FROM varticlepurchase vsubs WHERE publisher_id = ? AND price_type = ? AND access_period = ?");
		return getJDBC().query(sb.toString(), new Object[] { articlePurchaseDTO.getPublisherId(), priceType, accessPeriod }, this);
	}

	@Override
	public List<UserArticlePurchaseDTO> getUserArticlePurchase(Long user_id) {
		StringBuilder sb = new StringBuilder("SELECT subs.user_id, subs.start_date, subs.end_date, subs.currency, subs.price, subs.expiry_date, art.title, subsCat.subscription_category_name, ");
		sb.append("art.article_id, art.article_doi, subs.purchase_type FROM user_article_purchase subs, article art,`ref_subscription_category` subsCat");
		sb.append("WHERE art.article_id =  subs.article_id AND subsCat.`subscription_category_id` = subs.`subscription_category_id` ");
		sb.append("AND subs.user_id = ? ORDER BY subs.start_date DESC");
		return getJDBC().query(sb.toString(), new Object[] { user_id }, new ArticlePurchaseInfoMapper());

	}

	@Override
	public List<SubscriptionOrderDTO> showOrders(Long userId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT orders.order_id, orders.order_number, orders.transaction_status, orders.amount_paid, orders.order_date, curr.currency_symbol ");
		sb.append("FROM user_article_purchase subsmap, customer_order orders, ref_currency curr WHERE orders.order_id=subsmap.order_id ");
		sb.append("AND curr.currency_id = orders.currency_id AND user_id= ? GROUP BY order_id ORDER BY orders.order_date DESC");
		return getJDBC().query(sb.toString(), new Object[] { userId }, new OrderMapper());

	}

	@Override
	public List<SubscriptionDTO> showOrderDetail(int orderId) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT journ.journal_title journal_name, subCat.subscription_category_name subscription_type, usersub.start_date, usersub.end_date, ");
		sb.append("usersub.currency,usersub.price FROM user_article_purchase usersub, journal journ, ref_subscription_category AS subCat ");
		sb.append("WHERE journ.journal_id = usersub.journal_id AND ");
		sb.append("subCat.subscription_category_id = usersub.subscription_category_id AND usersub.order_id = ?");
		return getJDBC().query(sb.toString(), new Object[] { orderId }, new OrderDetailMapper());
	}

	@Override
	public SubscriptionDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		SubscriptionDTO articlePurchaseDTO = new SubscriptionDTO();
		articlePurchaseDTO.setPublisherId(rs.getLong("publisher_id"));
		articlePurchaseDTO.setRegionId(rs.getLong("region_id"));
		articlePurchaseDTO.setCurrencyId(rs.getInt("currency_id"));

		articlePurchaseDTO.setArticlePriceId(rs.getLong("article_price_id"));
		articlePurchaseDTO.setArticlePrice(rs.getFloat("price"));
		articlePurchaseDTO.setDuration(rs.getInt("access_period"));
		articlePurchaseDTO.setDurationType(rs.getString("access_period_type"));
		articlePurchaseDTO.setEffectivePeriodStartDate(rs.getObject("effective_price_start_date", LocalDate.class));
		articlePurchaseDTO.setEffectivePeriodEndDate(rs.getObject("effective_price_end_date", LocalDate.class));
		articlePurchaseDTO.setCurSymbol(rs.getString("currency_symbol"));

		articlePurchaseDTO.setJournalId(rs.getLong("journal_id"));
		articlePurchaseDTO.setJournalCode(rs.getString("journal_code"));
		articlePurchaseDTO.setPriceType(rs.getString("price_type"));

		articlePurchaseDTO.setSubjectId(rs.getInt("subject_id"));

		articlePurchaseDTO.setArticleId(rs.getLong("article_id"));

		return articlePurchaseDTO;
	}

	@Override
	public int getExistenceArticlePurchase(String articleDoi, Long userId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(1) FROM user_article_purchase artPur, article art ");
		sb.append("WHERE DATEDIFF(artPur.start_date,CURRENT_DATE()) <= 0 AND DATEDIFF(artPur.end_date,CURRENT_DATE()) >= 0 AND ");
		sb.append("artPur.article_id =art.article_id AND art.article_doi = ? AND artPur.user_id = ?");
		return getJDBC().queryForObject(sb.toString(), new Object[] { articleDoi, userId }, new SingleColumnRowMapper<Integer>(Integer.class));
	}

	@Override
	public List<String> getUserSubscriptionList(Long userId) {
		List<String> journalList;
		StringBuilder sb = new StringBuilder("SELECT journ.journal_code FROM map_user_subscription usersubs, subscription subs, map_offer_journal moj, journal journ ");
		sb.append("WHERE usersubs.subscription_id = subs.subscription_id AND DATEDIFF(usersubs.start_date, CURRENT_DATE()) <= 0 AND subs.subscription_id = moj.subscription_id ");
		sb.append("AND moj.journal_id = journ.journal_id AND usersubs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND subs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND usersubs.user_id = ?");
		journalList = getJDBC().query(sb.toString(), new Object[] { userId }, new SingleColumnRowMapper<String>(String.class));
		if (CollectionUtils.isNotEmpty(journalList)) {
			return journalList;
		}
		return journalList;
	}

	@Override
	public int getJournalPurchaseDetail(String journalCode, Long userId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(1) FROM user_artifact_purchase uap, journal j WHERE j.journal_id = uap.artifact_id ");
		sb.append("AND uap.artifact_type = '" + Constants.INFO_TYPE_JOURNAL + "' AND j.journal_code = ? AND uap.user_id = ?");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), journalCode, userId);
	}

	@Override
	public List<String> getInstitutionSubscriptionList(String instituteId) {
		List<String> institutionList;
		StringBuilder sb = new StringBuilder("SELECT journ.journal_code FROM map_institute_subscription instsubs, subscription subs, map_offer_journal moj, journal journ ");
		sb.append("WHERE instsubs.subscription_id = subs.subscription_id AND DATEDIFF(instsubs.start_date, CURRENT_DATE()) <= 0 AND subs.subscription_id = moj.subscription_id ");
		sb.append("AND moj.journal_id = journ.journal_id AND instsubs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND subs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND instsubs.site_id = ?");
		institutionList = getJDBC().query(sb.toString(), new Object[] { instituteId }, new SingleColumnRowMapper<String>(String.class));
		return institutionList;
	}
//SCHOLARSTOR-1115
	@Override
	public List<String> getCiplaUserSubscriptionList(Long userId) {
		List<String> journalList;
		StringBuilder sb = new StringBuilder("SELECT distinct(jr.journal_code) FROM map_user_speciality userspec, speciality_content sc, journal jr ");
		sb.append("WHERE userspec.speciality_id=sc.speciality_id and jr.journal_id=sc.generic_id and userspec.user_id=? and sc.content_type='"+Constants.ALERT_TYPE_JOURNAL+"' ");
		journalList = getJDBC().query(sb.toString(), new Object[] { userId }, new SingleColumnRowMapper<String>(String.class));
		return journalList;
	}


//getInstitutionalUserSubscriptionList
@Override
public List<String> getInstitutionalUserSubscriptionList(Long userId){
	List<String> journalList;
	StringBuilder sb = new StringBuilder("SELECT journ.journal_code FROM map_institute_subscription instsubs,journal journ,map_offer_journal moj,map_site_account_user msu ");
	    sb.append("WHERE instsubs.subscription_id=moj.subscription_id AND DATEDIFF(CURRENT_DATE(), instsubs.end_date) <= 0 AND instsubs.site_id=msu.site_id ");
	    sb.append("AND moj.journal_id=journ.journal_id  AND instsubs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND  msu.user_id=? ");
	    sb.append(" union ");
	    sb.append("SELECT journ.journal_code FROM map_institute_subscription instsubs,journal journ,map_offer_journal moj,map_site_account_user msu ");
	    sb.append("WHERE instsubs.subscription_id=moj.subscription_id  AND instsubs.site_id=msu.site_id ");
	    sb.append("AND moj.journal_id=journ.journal_id  AND instsubs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND msu.user_id=? AND instsubs.end_date is null;");

		journalList = getJDBC().query(sb.toString(), new Object[] { userId,userId }, new SingleColumnRowMapper<String>(String.class));
		if (CollectionUtils.isNotEmpty(journalList)) {
			return journalList;
		}
		return journalList;
	}
	
}  
