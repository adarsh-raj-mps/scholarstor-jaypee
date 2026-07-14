package com.mps.common.dao.impl;

import java.sql.*;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.amazonaws.util.StringUtils;
import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.PaymentDetailsDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.ShoppingCartDTO;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.model.User;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.common.model.UserSubscriptionDTO;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.journal.dao.mapper.ArticlePurchaseInfoMapper;
import com.mps.journal.dao.mapper.JournalSubscriptionMapper;
import com.mps.journal.dao.mapper.OrderDetailMapper;
import com.mps.journal.dao.mapper.OrderMapper;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionOrderDTO;

@Repository("subscriptionDaoImpl")
public class SubscriptionDaoImpl extends GenericDaoImpl<Subscription, Long>
		implements ISubscriptionDao, RowMapper<Subscription> {

	private static final Logger log = LogManager.getLogger(SubscriptionDaoImpl.class);

	public SubscriptionDaoImpl() {
		super(Subscription.class);
	}

	@Override
	public String getTableName() {
		return null;
	}

	@Override
	public String getPrimaryKey() {
		return null;
	}

	@Override
	public String getFields() {

		return null;
	}

	@Override
	public String getAllFields() {

		return null;
	}

	@Override
	public Subscription mapRow(ResultSet rs, int arg1) throws SQLException {

		Subscription subscription = new Subscription();
		subscription.setSubscriptionId(rs.getString("institute_subscription_id"));
		subscription.setInstituteId(rs.getString("site_id"));
		subscription.setJournalId(rs.getString("journal_id"));
		subscription.setSubscriptionType(rs.getString("subscription_type"));
		subscription.setSubscriptionTypeCode(rs.getString("type_code"));
		subscription.setStartDate(rs.getObject("start_date", LocalDate.class));
		if (rs.getDate("end_date") != null) {
			subscription.setEndDate(rs.getObject("end_date", LocalDate.class));
		}
		if (!StringUtils.isNullOrEmpty(rs.getString("journal_code"))) {
			subscription.setJournalCode(rs.getString("journal_code"));
		}
		if (!StringUtils.isNullOrEmpty(rs.getString("journal_title"))) {
			subscription.setJournalName(rs.getString("journal_title"));
		}
		if (rs.getDate("license_start_date") != null) {
			subscription.setLicenseStartDate(rs.getObject("license_start_date", LocalDate.class));
		}
		if (rs.getObject("license_end_date") != null) {
			subscription.setLicenseEndDate(rs.getObject("license_end_date", LocalDate.class));
		}
		subscription.setDuration(rs.getInt("duration"));
		return subscription;

	}

	@Override
	@Transactional
	public List<Subscription> getSubscription(String csinstituteId) throws DataAccessException {
		String institueIdList[] = csinstituteId.split(",");
		StringBuilder sqlQuery = new StringBuilder(
				"SELECT mpsis.institute_subscription_id, mpsis.site_id, jour.journal_id, mpsst.subscription_type, mpsis.start_date, mpsis.license_start_date, mpsis.license_end_date, mpsst.type_code, mpsis.end_date, jour.journal_code, jour.journal_title, subs.duration  ");
		sqlQuery.append(
				" FROM subscription subs INNER JOIN (ref_subscription_type mpsst , map_institute_subscription mpsis) ON (subs.type_id = mpsst.type_id AND mpsis.subscription_id = subs.subscription_id) ");
		sqlQuery.append(
				" JOIN map_offer_journal moj ON moj.subscription_id = subs.subscription_id JOIN journal jour ON jour.journal_id = moj.journal_id  ");
		sqlQuery.append(
				" WHERE mpsis.site_id IN (:instId) AND DATEDIFF(mpsis.license_start_date,CURRENT_DATE()) <= 0 AND CASE WHEN mpsis.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mpsis.license_end_date,CURRENT_DATE()) >= 0 END AND mpsis.display_status = '1' ORDER BY jour.journal_id");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("instId", Arrays.asList(institueIdList));
		return namedParameterJdbcTemplate.query(sqlQuery.toString(), parameters, this);
	}

	@Override
	public List<SubscriptionDTO> getSubscriptionDetails(String jcode, String countryCode) throws DataAccessException {
		List<SubscriptionDTO> journalSubscription = null;
		StringBuilder sqlQuery = new StringBuilder(
				"SELECT vsubs.* FROM vsubscription vsubs where journal_code = ? and country_code = ?");
		journalSubscription = getJDBC().query(sqlQuery.toString(), new Object[] { jcode, countryCode },
				new JournalSubscriptionMapper());
		if (!CollectionUtils.isEmpty(journalSubscription)) {
			return journalSubscription;
		}
		return journalSubscription;
	}

	@Override
	public int getIssueCount(String jcode) throws DataAccessException {
		StringBuilder sqlQuery = new StringBuilder(
				"SELECT COUNT(issue_id) AS TotalIssues FROM issue issue, journal journ WHERE issue.journal_id = journ.journal_id AND journ.journal_code = ?");
		return getJDBC().queryForObject(sqlQuery.toString(), Integer.class, jcode);
	}

	@Override
	public String saveCustomerOrder(User user) {

		Long userId = user.getUserId();
		final SubscriptionOrderDTO subscriptionOrderDTO = user.getSubscriptionOrderDTO();
		final PaymentDetailsDTO paymentDetailsDTO = user.getPaymentDetailsDTO();
		StringBuilder sql = new StringBuilder(
				"INSERT INTO customer_billing_address(billing_address, city, postal_code, country, phone) VALUES(?,?,?,?,?) ");
		getJDBC().update(sql.toString(), new Object[] { paymentDetailsDTO.getAddress(), paymentDetailsDTO.getCity(),
				paymentDetailsDTO.getPostcode(), paymentDetailsDTO.getCountry(), paymentDetailsDTO.getPhone() });

		int id = getJDBC().queryForObject("SELECT MAX(billing_address_id) FROM customer_billing_address",
				new SingleColumnRowMapper<Integer>(Integer.class));

		Long maxCustOrderId = getJDBC().queryForObject("SELECT MAX(order_id) FROM customer_order",
				new SingleColumnRowMapper<Long>(Long.class));

		if (maxCustOrderId == null) {
			maxCustOrderId = 0L;
		}

		String orderNumber = "SS" + String.valueOf(maxCustOrderId + 1);

		int flag = 0;
		if (id != 0) {
			StringBuilder sqlCustomerOrder = new StringBuilder(
					"INSERT INTO customer_order(user_id, billing_address_id, order_number, currency_id, amount_paid) VALUES (?,?,?,?,?)");
			flag = getJDBC().update(sqlCustomerOrder.toString(), new Object[] { userId, id, orderNumber,
					subscriptionOrderDTO.getCurrencyId(), subscriptionOrderDTO.getTotalAmount() });
		}

		if (flag != 0) {
			return orderNumber;
		}
		return "";

	}

	@Override
	public int saveOrderAndSubscriptions(final ShoppingCartDTO shoppingCartDTO,
			final SubscriptionOrderDTO subscriptionOrderDTO, final Long userId, String customerOrderNo,
			String transactionId) throws DataAccessException {

		List<Long> maxId = getJDBC().query("SELECT order_id FROM customer_order where user_id=? and order_number=?",
				new Object[] { userId, customerOrderNo }, new SingleColumnRowMapper<Long>(Long.class));
		Long id = 0L;
		if (maxId != null && !maxId.isEmpty() && maxId.get(0) != null) {
			id = maxId.get(0);
		}
		final Long orderId = id;

		int count = 0;
		/*
		 * for (SubscriptionDTO subscriptionDTO :
		 * shoppingCartDTO.getJournalSubsciptionDTO()) { if
		 * (subscriptionDTO.getArticlePriceId() != 0) { count =
		 * saveArticlePurchase(subscriptionDTO, orderId, userId); } else { //count =
		 * saveJournalSubscription(subscriptionDTO, orderId, userId); } }
		 */

		for (ArticlePriceDTO articlePriceDTO : shoppingCartDTO.getArticlePriceDTO()) {
			if (Constants.INFO_TYPE_ARTICLE.equals(articlePriceDTO.getArtifactType())) {
				// count = saveArticlePurchase(subscriptionDTO, orderId, userId);
				count = saveUserArticlePurchase(articlePriceDTO, orderId, userId, transactionId);
			} else {
				count = saveJournalSubscription(articlePriceDTO, orderId, userId);
			}
		}
		return count;
	}

	@Override
	public List<SubscriptionOrderDTO> showOrders(Long userId) throws DataAccessException {
		StringBuilder sqlQuery = new StringBuilder(
				"SELECT orders.order_id, orders.order_number, orders.transaction_status, orders.amount_paid, orders.order_date, curr.currency_symbol, ");
		sqlQuery.append(
				"orders.purchase_type FROM map_user_subscription subsmap, customer_order orders, ref_currency curr ");
		sqlQuery.append(
				"WHERE orders.order_id IN (SELECT order_id FROM user_article_purchase where user_id = ? UNION SELECT order_id FROM map_user_subscription where user_id=?) ");
		sqlQuery.append("AND curr.currency_id = orders.currency_id GROUP BY order_id ORDER BY orders.order_date DESC");
		return getJDBC().query(sqlQuery.toString(), new Object[] { userId, userId }, new OrderMapper());
	}

	@Override
	public List<SubscriptionDTO> showOrderDetail(String orderNo) throws DataAccessException {
		StringBuilder sql = new StringBuilder();
		sql.append(
				"SELECT DISTINCT journ.journal_title journal_name, subCat.subscription_category_name, subscription_type,usersub.start_date, usersub.end_date,curr.currency_symbol,usersub.price,  subs.duration_type, usersub.purchase_type");
		sql.append(
				" FROM map_user_subscription usersub, ref_currency curr, journal journ, ref_subscription_category AS subCat, subscription subs,customer_order ordr ");
		sql.append(" WHERE journ.journal_id = subs.journal_id");
		sql.append(" AND usersub.currency_id = curr.currency_id ");
		sql.append(" AND subs.subscription_id = usersub.subscription_id ");
		sql.append(" AND subCat.subscription_category_id = usersub.subscription_category_id ");
		sql.append(" AND subs.subscription_id = usersub.subscription_id ");
		sql.append(" AND usersub.order_id = ordr.order_id ");
		sql.append(" AND ordr.order_number = ?");
		sql.append(" UNION ALL ");
		sql.append(
				" SELECT DISTINCT art.title journal_name, subCat.subscription_category_name, subscription_type,usersub.start_date, usersub.end_date,curr.currency_symbol,usersub.price, artPrice.access_period_type, usersub.purchase_type");
		sql.append(
				" FROM user_article_purchase usersub, ref_currency curr, article art, ref_subscription_category AS subCat, map_article_price artPrice,customer_order ordr ");
		sql.append(" WHERE art.article_id = usersub.article_id");
		sql.append(" AND usersub.currency_id = curr.currency_id ");
		sql.append(" AND artPrice.article_price_id = usersub.article_price_id");
		sql.append(" AND subCat.subscription_category_id = usersub.subscription_category_id ");
		sql.append(" AND usersub.order_id = ordr.order_id ");
		sql.append(" AND ordr.order_number = ?");

		return getJDBC().query(sql.toString(), new Object[] { orderNo, orderNo }, new OrderDetailMapper());
	}

	public int saveJournalSubscription(ArticlePriceDTO journalSubsciptionDTO, Long orderId, Long userId) {

		StringBuilder sql = new StringBuilder(
				"UPDATE customer_order SET purchase_type = concat(purchase_type,'Subscription,') WHERE order_id = '"
						+ orderId + "'");
		getJDBC().execute(sql.toString());

		int duration = journalSubsciptionDTO.getDuration();
		String durationType = journalSubsciptionDTO.getDurationType();
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDate now = LocalDate.now(zoneId);

		Date sqlStartDate = Date.valueOf(now);

		if (Constants.ARTICLE_PURCHASE_TYPE_PERIOD_BASED.equals(journalSubsciptionDTO.getPriceType())) {
			switch (durationType) {
			case "Year":
				now = now.plusYears(duration);
				break;

			case "Month":
				now = now.plusMonths(duration);
				break;

			default:
				now = now.plusDays(duration);
				break;
			}
		} else {
			now = now.plusDays(duration);
		}
		Date sqlEndDate = LocalDateUtil.getSQLDate(now);
		Date sqlExpiryDate = LocalDateUtil.getSQLDate(now);

		StringBuilder articlePurchaseSQL = new StringBuilder(
				"INSERT INTO user_journal_purchase(user_id,journal_id,order_id,currency_id,price,subscription_category_id,start_date,end_date,expiry_date,created_by,created_date,updated_by,updated_date,purchase_type) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)");

		getJDBC().update(articlePurchaseSQL.toString(), userId, journalSubsciptionDTO.getJournalId(), orderId,
				journalSubsciptionDTO.getCurrencyId(), journalSubsciptionDTO.getArticlePrice(), 1, sqlStartDate,
				sqlEndDate, sqlExpiryDate, 0, sqlStartDate, 0, sqlStartDate, journalSubsciptionDTO.getPriceType());
		return 1;
	}

	public int saveArticlePurchase(final SubscriptionDTO articlePurchaseDTO, final Long orderId, final Long userId) {
		StringBuilder sql = new StringBuilder("UPDATE customer_order SET purchase_type = ? WHERE order_id = ?");
		getJDBC().update(sql.toString(), new Object[] { articlePurchaseDTO.getPriceType(), orderId });

		int duration = articlePurchaseDTO.getDuration();
		String durationType = articlePurchaseDTO.getDurationType();
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDate now = LocalDate.now(zoneId);

		Date sqlStartDate = Date.valueOf(now);

		if (Constants.ARTICLE_PURCHASE_TYPE_PERIOD_BASED.equals(articlePurchaseDTO.getPriceType())) {
			switch (durationType) {
			case "Year":
				now = now.plusYears(duration);
				break;

			case "Month":
				now = now.plusMonths(duration);
				break;

			case "Days":
				now = now.plusDays(duration);
				break;
			}
		} else {
			now = now.plusDays(duration);
		}
		Date sqlEndDate = LocalDateUtil.getSQLDate(now);
		Date sqlExpiryDate = LocalDateUtil.getSQLDate(now);

		StringBuilder articlePurchaseSQL = new StringBuilder(
				"INSERT INTO user_article_purchase(user_id,article_id,article_price_id,order_id,currency_id,price,subscription_category_id,start_date,end_date,expiry_date,created_by,created_date,updated_by,updated_date,purchase_type) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");

		getJDBC().update(articlePurchaseSQL.toString(),
				new Object[] { userId, articlePurchaseDTO.getArticleId(), articlePurchaseDTO.getArticlePriceId(),
						orderId, articlePurchaseDTO.getCurrencyId(), articlePurchaseDTO.getArticlePrice(), 1,
						sqlStartDate, sqlEndDate, sqlExpiryDate, 0, sqlStartDate, 0, sqlStartDate,
						articlePurchaseDTO.getPriceType() });
		return 1;

	}

	@Override
	public List<UserSubscriptionDTO> getUserSubscriptions(Long userId) {
		StringBuilder sb = new StringBuilder(
				"SELECT j.journal_title AS title, ujp.purchase_type, DATE_FORMAT(ujp.start_date, '%Y-%m-%d') AS start_date, DATE_FORMAT(ujp.end_date , '%Y-%m-%d') AS end_date, ujp.price, rc.currency_symbol ");
		sb.append(
				"FROM user_journal_purchase ujp, journal j, ref_currency rc WHERE rc.currency_id = ujp.currency_id AND j.journal_id = ujp.journal_id AND ujp.user_id = ?");

		return getJDBC().query(sb.toString(), new RowMapper<UserSubscriptionDTO>() {
			@Override
			public UserSubscriptionDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				UserSubscriptionDTO userSubscriptionDTO = new UserSubscriptionDTO();
				userSubscriptionDTO.setJournalName(rs.getString("title"));
				userSubscriptionDTO.setSubscriptionCategoryName(rs.getString("purchase_type"));
				userSubscriptionDTO.setStartDate(rs.getObject("start_date", LocalDate.class));
				userSubscriptionDTO.setEndDate(rs.getObject("end_date", LocalDate.class));
				userSubscriptionDTO.setPrice(rs.getFloat("price"));
				userSubscriptionDTO.setCurrency(rs.getString("currency_symbol"));
				return userSubscriptionDTO;
			}
		}, userId);
	}

	@Override
	public List<UserArticlePurchaseDTO> getUserArticlePurchase(Long userId) {
		StringBuilder query = new StringBuilder(
				"SELECT uap.article_id, uap.start_date, uap.end_date, rc.currency_symbol AS currency, uap.price, uap.expiry_date, art.title, art.article_doi, ");
		query.append(
				"subsCat.subscription_category_name, uap.purchase_type FROM user_article_purchase uap, article art, ref_subscription_category subsCat, ref_currency rc ");
		query.append(
				"WHERE art.article_id = uap.article_id AND subsCat.subscription_category_id = uap.subscription_category_id AND rc.currency_id = uap.currency_id ");
		query.append("AND uap.user_id = ? ORDER BY uap.start_date DESC");
		return getJDBC().query(query.toString(), new Object[] { userId }, new ArticlePurchaseInfoMapper());
	}

	@Override
	public int getSubscriptionCategoryId(String subscriptionCategory) {
		StringBuilder query = new StringBuilder(
				"SELECT subscription_category_id FROM ref_subscription_category WHERE subscription_category_name = ?");
		List<Integer> maxId = getJDBC().query(query.toString(), new Object[] { subscriptionCategory },
				new SingleColumnRowMapper<Integer>(Integer.class));
		if (maxId != null && !maxId.isEmpty() && maxId.get(0) != null) {
			return maxId.get(0);
		}
		return 0;
	}

	@Override
	public boolean updateTransactionStatus(User user, String customerOrderNo, String transactionStatus) {
		boolean updated = false;
		List<Long> maxId = getJDBC().query("SELECT order_id FROM customer_order where user_id=? and order_number=?",
				new Object[] { user.getUserId(), customerOrderNo }, new SingleColumnRowMapper<Long>(Long.class));
		Long id = 0L;
		if (maxId != null && !maxId.isEmpty() && maxId.get(0) != null) {
			id = maxId.get(0);
		}
		final Long orderId = id;

		int flag = 0;
		StringBuilder sql = new StringBuilder("UPDATE customer_order SET transaction_status = ? WHERE order_id = ?");
		flag = getJDBC().update(sql.toString(), new Object[] { transactionStatus, orderId });

		if (flag > 0) {
			updated = true;
		}
		return updated;
	}

	@Override
	public List<String> getUserPurchasedArticleList(Long userId) {
		StringBuilder sql = new StringBuilder(
				"SELECT art.article_doi FROM article art, user_article_purchase uap WHERE uap.article_id = art.article_id AND DATEDIFF(uap.start_date,CURRENT_DATE())<=0 AND DATEDIFF(uap.end_date,CURRENT_DATE())>=0 AND uap.user_id = ?");
		List<String> articleList = getJDBC().query(sql.toString(), new Object[] { userId },
				new SingleColumnRowMapper<String>(String.class));
		if (!articleList.isEmpty()) {
			return articleList;
		}
		return null;
	}

	public int saveUserArticlePurchase(final ArticlePriceDTO articlePriceDTO, final Long orderId, final Long userId,
			String transactionId) {

		StringBuilder sql = new StringBuilder("UPDATE customer_order SET purchase_type = ? WHERE order_id = ?");
		getJDBC().update(sql.toString(), new Object[] { articlePriceDTO.getPriceType(), orderId });

		int duration = articlePriceDTO.getDuration();
		String durationType = articlePriceDTO.getDurationType();
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDate now = LocalDate.now(zoneId);

		Date sqlStartDate = Date.valueOf(now);

		if (Constants.ARTICLE_PURCHASE_TYPE_PERIOD_BASED.equals(articlePriceDTO.getPriceType())) {
			switch (durationType) {
			case "Year":
				now = now.plusYears(duration);
				break;

			case "Month":
				now = now.plusMonths(duration);
				break;

			case "Days":
				now = now.plusDays(duration);
				break;
			}
		} else {
			now = now.plusDays(duration);
		}
		Date sqlEndDate = LocalDateUtil.getSQLDate(now);
		Date sqlExpiryDate = LocalDateUtil.getSQLDate(now);

		StringBuilder articlePurchaseSQL = new StringBuilder(
				"INSERT INTO user_article_purchase(user_id,article_id,order_id,currency_id,price,subscription_category_id,start_date,end_date,expiry_date,created_by,created_date,updated_by,updated_date,purchase_type) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
		getJDBC().update(articlePurchaseSQL.toString(),
				new Object[] { userId, articlePriceDTO.getArticleId(), orderId, articlePriceDTO.getCurrencyId(),
						articlePriceDTO.getArticlePrice(), 1, sqlStartDate, sqlEndDate, sqlExpiryDate, 0, sqlStartDate,
						0, sqlStartDate, articlePriceDTO.getPriceType() });
		return 1;

	}

	@Override
	public List<String> getOpenAccessArticleList() {
		StringBuilder sql = new StringBuilder(
				"SELECT DISTINCT a.article_doi FROM article a, ref_access_type rat WHERE rat.access_type_id = a.access_type_id AND rat.access_type = '"
						+ Constants.ARTICLE_STRATEGY_TYPE_OPEN + "' AND a.display_status = '"
						+ Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<String> articleList = getJDBC().query(sql.toString(), new SingleColumnRowMapper<String>(String.class));
		if (!articleList.isEmpty()) {
			return articleList;
		}
		return null;
	}

	@Override
	public int getBookPurchaseCount(Long bookId, Long instituteId) {
		StringBuilder sb = new StringBuilder("SELECT count(mip.artifact_id) FROM map_institution_purchase mip ");
		sb.append(" JOIN book bk ON (bk.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND ");
		sb.append(
				" CASE WHEN mip.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		// sb.append("AND bk.publishing_year BETWEEN YEAR(mip.content_start_date) AND
		// YEAR(mip.content_end_date) ");
		sb.append(" AND bk.book_id = ? AND mip.institute_id = ? AND bk.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' AND mip.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), bookId,
				instituteId);
	}

	@Override
	public List<Long> getChapterPurchaseList(Long bookId, Long instituteId) {
		StringBuilder sb = new StringBuilder("SELECT mip.artifact_id FROM map_institution_purchase mip ");
		sb.append("JOIN (book bk, chapter ch) ON (mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER
				+ "' AND ch.chapter_id = mip.artifact_id AND ch.book_id = bk.book_id) ");
		sb.append("WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND ");
		sb.append(
				"CASE WHEN mip.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("AND bk.publishing_year BETWEEN YEAR(mip.content_start_date) AND YEAR(mip.content_end_date) ");
		sb.append("AND bk.book_id = ? AND mip.institute_id = ? AND bk.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "'");

		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), bookId, instituteId);
	}

	@Override
	public int getChapterPurchaseCount(Long chapterId, Long instituteId) {
		StringBuilder sb = new StringBuilder("SELECT count(mip.artifact_id) FROM map_institution_purchase mip ");
		sb.append("JOIN (book bk, chapter ch) ON (mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER
				+ "' AND ch.chapter_id = mip.artifact_id AND ch.book_id = bk.book_id) ");
		sb.append("WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND ");
		sb.append(
				"CASE WHEN mip.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("AND bk.publishing_year BETWEEN YEAR(mip.content_start_date) AND YEAR(mip.content_end_date) ");
		sb.append("AND ch.chapter_id = ? AND mip.institute_id = ? AND ch.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "'");

		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), chapterId, instituteId);
	}

	@Override
	public int getUserBookPurchaseCount(Long bookId, long userId) {
		StringBuilder sb = new StringBuilder(
				"SELECT count(uap.user_artifact_purchase_id) AS book_count FROM user_artifact_purchase uap ");
		sb.append("JOIN book bk ON (bk.book_id = uap.artifact_id AND uap.artifact_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append("WHERE DATEDIFF(uap.license_start_date, CURRENT_DATE()) <= 0 AND ");
		sb.append(
				"CASE WHEN uap.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(uap.license_end_date,CURRENT_DATE()) >= 0 END ");
		// sb.append("AND bk.publishing_year BETWEEN YEAR(uap.content_start_date) AND
		// YEAR(uap.content_end_date) ");
		sb.append("AND bk.book_id = ? AND uap.user_id = ? AND bk.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND uap.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), bookId,
				userId);
	}

	@Override
	public List<Long> getUserChapterPurchaseList(Long bookId, long userId) {
		StringBuilder sb = new StringBuilder("SELECT uap.artifact_id FROM user_artifact_purchase uap ");
		sb.append("JOIN (book bk, chapter ch) ON (ch.chapter_id = uap.artifact_id AND uap.artifact_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "' AND ch.chapter_id = uap.artifact_id AND ch.book_id = bk.book_id) ");
		sb.append("WHERE DATEDIFF(uap.license_start_date, CURRENT_DATE()) <= 0 AND ");
		sb.append(
				"CASE WHEN uap.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(uap.license_end_date,CURRENT_DATE()) >= 0 END ");
		// sb.append("AND bk.publishing_year BETWEEN YEAR(uap.content_start_date) AND
		// YEAR(uap.content_end_date) ");
		sb.append("AND bk.book_id = ? AND uap.user_id = ? AND bk.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "'AND uap.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), bookId, userId);
	}

	@Override
	public int getUserChapterPurchaseCount(Long chapterId, long userId) {
		StringBuilder sb = new StringBuilder(
				"SELECT count(uap.user_artifact_purchase_id) AS book_count FROM user_artifact_purchase uap ");
		sb.append("JOIN chapter ch ON (ch.chapter_id = uap.artifact_id AND uap.artifact_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "') ");
		sb.append("WHERE DATEDIFF(uap.license_start_date, CURRENT_DATE()) <= 0 AND ");
		sb.append(
				"CASE WHEN uap.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(uap.license_end_date,CURRENT_DATE()) >= 0 END ");
		// sb.append("AND bk.publishing_year BETWEEN YEAR(uap.content_start_date) AND
		// YEAR(uap.content_end_date) ");
		sb.append("AND ch.chapter_id = ? AND uap.user_id = ? AND ch.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), chapterId,
				userId);
	}

	/*
	 * @Override
	 * 
	 * @Transactional public int getSubscriptionCount(String csinstituteId, String
	 * jCode) throws DataAccessException { String institueIdList[] =
	 * csinstituteId.split(","); StringBuilder sqlQuery = new
	 * StringBuilder("SELECT count(mpsis.institute_subscription_id) FROM subscription subs "
	 * ); sqlQuery.
	 * append("INNER JOIN (ref_subscription_type mpsst , map_institute_subscription mpsis) ON (subs.type_id = mpsst.type_id AND mpsis.subscription_id = subs.subscription_id AND mpsis.site_id = ?   AND DATEDIFF(mpsis.license_start_date,CURRENT_DATE()) <= 0 AND "
	 * ); sqlQuery.
	 * append("CASE WHEN mpsis.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mpsis.license_end_date,CURRENT_DATE()) >= 0 END AND mpsis.display_status = '"
	 * + Constants.DISPLAY_STATUS_ACTIVE +
	 * "') LEFT JOIN map_offer_journal moj ON moj.subscription_id = subs.subscription_id "
	 * ); sqlQuery.
	 * append("LEFT JOIN journal jour ON jour.journal_id = moj.journal_id and jour.journal_code=? ORDER BY jour.journal_id"
	 * );
	 * 
	 * return getJDBC().queryForObject(sqlQuery.toString(), new
	 * SingleColumnRowMapper<Integer>(Integer.class), csinstituteId, jCode); }
	 */

	/*
	 * @Override public List<SubscriptionContent> getBookSubscriptionContent(long
	 * instituteId, int startCount, int itemPerPage) { StringBuilder sb = new
	 * StringBuilder("SELECT book_title,isbn,doi,book_logo,edition,book_type ,content_type,publishing_year,rat.access_type,"
	 * ); sb.
	 * append(" (SELECT GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subject, "
	 * ); sb.
	 * append(" (SELECT GROUP_CONCAT(px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_book_taxonomy mbt WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id) AS speciality, "
	 * ); sb.
	 * append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS AUTHORS, "
	 * ); //sb.
	 * append("AND bk.publishing_year BETWEEN YEAR(uap.content_start_date) AND YEAR(uap.content_end_date) "
	 * ); sb.
	 * append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors "
	 * ); sb.
	 * append(" FROM  map_institution_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = 'Book') JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
	 * + Constants.SETTING_NAME_OVERVIEW + "' ) "); sb.
	 * append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
	 * + Constants.ARTIFACT_STATUS_LIVE +
	 * "') JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND  "
	 * ); sb.
	 * append(" CASE WHEN mip.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END AND mip.institute_id = ? AND b.display_status ='"
	 * + Constants.DISPLAY_STATUS_ACTIVE + "' "); if (itemPerPage != 0) {
	 * sb.append(" LIMIT " + (startCount) + "," + itemPerPage); }
	 * List<SubscriptionContent> subscriptionContentList =
	 * getJDBC().query(sb.toString(), new Object[] { instituteId }, new
	 * RowMapper<SubscriptionContent>() {
	 * 
	 * @Override public SubscriptionContent mapRow(ResultSet rs, int rownumber)
	 * throws SQLException { SubscriptionContent subscriptionContent = new
	 * SubscriptionContent();
	 * subscriptionContent.setDocumentTitle(rs.getString("book_title"));
	 * subscriptionContent.setIsbn(rs.getString("isbn"));
	 * subscriptionContent.setDoi(rs.getString("doi"));
	 * subscriptionContent.setLogo(rs.getString("book_logo"));
	 * subscriptionContent.setEdition(rs.getString("edition"));
	 * subscriptionContent.setDocumentType(rs.getString("content_type"));
	 * subscriptionContent.setPubYear(rs.getString("publishing_year"));
	 * subscriptionContent.setSubject(rs.getString("subject"));
	 * subscriptionContent.setSpeciality(rs.getString("speciality"));
	 * subscriptionContent.setType(rs.getString("book_type"));
	 * subscriptionContent.setAuthor(rs.getString("AUTHORS"));
	 * subscriptionContent.setAccessType(rs.getString("access_type")); return
	 * subscriptionContent; } });
	 * 
	 * if (CollectionUtils.isNotEmpty(subscriptionContentList)) { return
	 * subscriptionContentList; }
	 * 
	 * return Collections.emptyList(); }
	 */
	@Override
	public List<SubscriptionContent> getSubscriptionContent(SubscriptionContent subscribedContent, String sortBy) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder();
		List<SubscriptionContent> subscriptionContentList=null;
		 log.info("Enter in getSubscriptionContent method ");
	
		/*if(subscribedContent.getUserId()!=null && subscribedContent.getInstituteId()==null ) {
			if (subscribedContent.getDocumentType() == null) {
				if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
					sb.append(filterBookContent(subscribedContent, paramList, sortBy));
					sb.append(" UNION ALL ");
					sb.append(filterVideoContent(subscribedContent, paramList));
					sb.append(" UNION ALL ");
					sb.append(filterChapterContent(subscribedContent, paramList));
					sb.append(" UNION  ALL ");
					sb.append(filterVideoAtlasContent(subscribedContent, paramList, sortBy));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc ");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc");

					} else {
						sb.append(" ORDER BY id DESC ");
					}
				}else if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
					sb.append(filterBookContent(subscribedContent, paramList, sortBy));
					sb.append(" UNION ALL ");
					sb.append(filterCaseContent(subscribedContent,paramList,sortBy));
					sb.append("UNION ALL");
					sb.append(filterVideoContent(subscribedContent, paramList));
					sb.append(" UNION ALL ");
					sb.append(filterChapterContent(subscribedContent, paramList));
					if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
						sb.append(" UNION  ALL ");
						sb.append(filterJournalContent(subscribedContent, paramList));
					}
					if (subscribedContent.getType() == null) {
						sb.append(" UNION ALL ");
						sb.append(subscriptionContentArticle(subscribedContent, paramList));
					}
				 if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())||subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
						sb.append(" UNION  ALL ");
						sb.append(filterVideoAtlasContent(subscribedContent, paramList, sortBy));
					}if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc ");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc");

					} else {
						sb.append(" ORDER BY id DESC ");
					}
				} else {
					 log.info("Running the get Subscribed Content code for Individual User... ");


					sb.append(filterBookContent(subscribedContent, paramList, sortBy));
					if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
						sb.append(" UNION  ALL ");
						sb.append(filterJournalContent(subscribedContent, paramList));
					}
					sb.append(" UNION  ALL ");
					sb.append(filterBookSeriesContent(subscribedContent, paramList));
					sb.append(" UNION ALL ");
					sb.append(filterChapterContent(subscribedContent, paramList));
					sb.append(" UNION ALL ");
					sb.append(filterVideoContent(subscribedContent, paramList));
					if (subscribedContent.getType() == null) {
						sb.append(" UNION ALL ");
						sb.append(subscriptionContentArticle(subscribedContent, paramList));
					}
					sb.append(" UNION ALL ");
					sb.append(filterVideoAtlasContent(subscribedContent, paramList, sortBy));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc ");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc");

					} else {
						sb.append(" ORDER BY id DESC ");
					}

				}

				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
			} else {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
					sb.append(filterBookContent(subscribedContent, paramList, sortBy));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc ");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc ");

					} else {
						sb.append(" ORDER BY isbn DESC ");
					}
				}		
				else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOKCASE)) {
					sb.append(filterCaseContent(subscribedContent, paramList, sortBy));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc ");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc ");

					} else {
						sb.append(" ORDER BY id DESC ");
					}
				}
				
				else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
					sb.append(filterVideoAtlasContent(subscribedContent, paramList, sortBy));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc ");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc ");

					} else {
						sb.append(" ORDER BY id DESC ");
					}
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(filterJournalContent(subscribedContent, paramList));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc ");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc ");

					} else {
						sb.append(" ORDER BY isbn DESC ");
					}
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
					sb.append(filterBookSeriesContent(subscribedContent, paramList));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc ");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc ");

					} else {
						sb.append(" ORDER BY id DESC ");
					}

				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
					sb.append(filterChapterContent(subscribedContent, paramList));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc ");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc ");

					} else {
						sb.append(" ORDER BY id DESC ");
					}
					if (subscribedContent.getEndCount() != 0) {
						sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
					}
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append(filterVideoContent(subscribedContent, paramList));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc ");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc ");

					} else {
						sb.append(" ORDER BY id DESC ");
					}
					if (subscribedContent.getEndCount() != 0) {
						sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
					}
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
					sb.append(subscriptionContentArticle(subscribedContent, paramList));
					if (sortBy.equals("titleSort_asc")) {
						sb.append(" ORDER BY title  asc");
					} else if (sortBy.equals("titleSort_desc")) {
						sb.append(" ORDER BY title desc ");

					} else if (sortBy.equals("pubYear_asc")) {
						sb.append(" ORDER BY publishing_year asc");

					} else if (sortBy.equals("pubYear_desc")) {
						sb.append(" ORDER BY publishing_year desc");

					} else {
						sb.append(" ORDER BY id DESC ");
					}
					if (subscribedContent.getEndCount() != 0) {
						sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
					}
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
			}
			arr = paramList.toArray();
			
			subscriptionContentList = getJDBC().query(sb.toString(), arr, new RowMapper<SubscriptionContent>() {

				@Override
				public SubscriptionContent mapRow(ResultSet rs, int rownumber) throws SQLException {
					SubscriptionContent subscriptionContent = new SubscriptionContent();
					subscriptionContent.setId(rs.getString("id"));
					subscriptionContent.setDocumentTitle(rs.getString("title"));
					subscriptionContent.setDocumentCode(rs.getString("scode"));
					subscriptionContent.setIsbn(rs.getString("isbn"));
					subscriptionContent.setDoi(rs.getString("doi"));
					subscriptionContent.setLogo(rs.getString("logo"));
					subscriptionContent.setDocumentType(rs.getString("content_type"));
					subscriptionContent.setPubYear(rs.getString("publishing_year"));
					subscriptionContent.setType(rs.getString("stype"));
					if (StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
					subscriptionContent.setEdition(rs.getString("edition"));
					subscriptionContent.setSubject(rs.getString("subject"));
					subscriptionContent.setSpeciality(rs.getString("speciality"));
					if (rs.getString("AUTHORS") != null) {
						subscriptionContent.setAuthor(rs.getString("AUTHORS"));
					} else {
						subscriptionContent.setAuthor(rs.getString("editors"));
					}
					}
					
					if (!StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
					subscriptionContent.setFolderName(rs.getString("folderName"));
					subscriptionContent.setFileNamePrefix(rs.getString("fileNamePrefix"));
					subscriptionContent.setKeywords(rs.getString("keywords"));
					subscriptionContent.setLicenseType(rs.getString("license_type"));
					subscriptionContent.setCopyrightStmt(rs.getString("copyright_stmt"));
					subscriptionContent.setIssueTitle(rs.getString("issue_title"));
					subscriptionContent.setArticleType(rs.getString("article_type"));
					if (rs.getString("AUTHORS") != null) {
						subscriptionContent.setAuthor(rs.getString("AUTHORS"));
					 }
					}
					subscriptionContent.setAccessType(rs.getString("access_type"));
					subscriptionContent.setContentDescription(rs.getString("overview"));
					subscriptionContent.setMainTitle(rs.getString("mainTitle"));
					subscriptionContent.setContentType(rs.getString("cType"));

					return subscriptionContent;
				}
			});
			
		}else {*/
			 log.info("Running the getSubscribed Content code for Institute... ");

		
			 
			AtomicReference<String> storedProcedureCall = new AtomicReference<>(null);
			if (subscribedContent.getDocumentType() == null) {
				 storedProcedureCall.set("call sp_jaypee_subscribed_content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
			}else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				 storedProcedureCall.set("call sp_jaypee_filter_Book_Content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
			}else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOKCASE)) {
				storedProcedureCall.set("call sp_jaypee_filter_Book_Content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
			}else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				storedProcedureCall.set("call sp_jaypee_filter_video_atlas_content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");				
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				storedProcedureCall.set("call sp_jaypee_filter_Journal_Content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				storedProcedureCall.set("call sp_jaypee_filter_book_series_content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");	
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				storedProcedureCall.set("call sp_jaypee_filter_chapter_content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");	
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				storedProcedureCall.set("call sp_jaypee_filter_video_content(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");	
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				storedProcedureCall.set("call sp_jaypee_subscription_content_article(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");	
			}
			/*
			 * if (subscribedContent.getEndCount() != 0) { sb.append(" LIMIT " +
			 * (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
			 * }
			 */
			 

			subscriptionContentList = getJDBC().execute((ConnectionCallback<List<SubscriptionContent>>) connection -> {
				  try (CallableStatement cstmt = connection.prepareCall(storedProcedureCall.get())) {
			    	cstmt.setString(1, subscribedContent.getSubject());
					cstmt.setString(2, subscribedContent.getSpeciality());
					cstmt.setString(3, subscribedContent.getAuthor());
					cstmt.setString(4, subscribedContent.getPubYear());
					//cstmt.setString(5, subscribedContent.getContentType());
					cstmt.setString(5, subscribedContent.getType());
					cstmt.setString(6, subscribedContent.getDocumentType());
					cstmt.setString(7, subscribedContent.getPublisherCode());
					if (subscribedContent.getUserId() != null) {
						cstmt.setLong(8,   subscribedContent.getUserId());
					} else {
					    cstmt.setString(8,   null);
					}
					if (subscribedContent.getInstituteId() != null) {
						cstmt.setLong(9,    subscribedContent.getInstituteId());
					} else {
					    cstmt.setString(9,   null);
					}	
					cstmt.setString(10, subscribedContent.getUserType());
					cstmt.setString(11, subscribedContent.getJournalId());
					cstmt.setString(12, subscribedContent.getVolume());
					cstmt.setString(13, subscribedContent.getIssue());
					cstmt.setString(14, subscribedContent.getPageNo());
					cstmt.setString(15, subscribedContent.getArticleId());
					cstmt.setInt(16, subscribedContent.getStartCount());
					cstmt.setInt(17, subscribedContent.getEndCount());
					cstmt.setString(18, sortBy);

					log.info("Running Store Procedure :" +cstmt);
			        // If the stored procedure returns a result set, use executeQuery
			        try (ResultSet rs = cstmt.executeQuery()) {
			            List<SubscriptionContent> resultList = new ArrayList<>();
			            while (rs.next()) {
			                SubscriptionContent subscriptionContent = new SubscriptionContent();
			                subscriptionContent.setId(rs.getString("id"));
							subscriptionContent.setDocumentTitle(rs.getString("title"));
							subscriptionContent.setDocumentCode(rs.getString("scode"));
							subscriptionContent.setIsbn(rs.getString("isbn"));
							subscriptionContent.setDoi(rs.getString("doi"));
							subscriptionContent.setLogo(rs.getString("logo"));
							subscriptionContent.setDocumentType(rs.getString("content_type"));
							subscriptionContent.setPubYear(rs.getString("publishing_year"));
							subscriptionContent.setType(rs.getString("stype"));
							if (StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
								subscriptionContent.setEdition(rs.getString("edition"));
								subscriptionContent.setSubject(rs.getString("subject"));
								subscriptionContent.setSpeciality(rs.getString("speciality"));
								if (rs.getString("AUTHORS") != null) {
									subscriptionContent.setAuthor(rs.getString("AUTHORS"));
								} else {
									subscriptionContent.setAuthor(rs.getString("editors"));
								}
							}

							if (!StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
								subscriptionContent.setFolderName(rs.getString("folderName"));
								subscriptionContent.setFileNamePrefix(rs.getString("fileNamePrefix"));
								subscriptionContent.setKeywords(rs.getString("keywords"));
								subscriptionContent.setLicenseType(rs.getString("license_type"));
								subscriptionContent.setCopyrightStmt(rs.getString("copyright_stmt"));
								subscriptionContent.setIssueTitle(rs.getString("issue_title"));
								subscriptionContent.setArticleType(rs.getString("article_type"));
								if (rs.getString("AUTHORS") != null) {
									subscriptionContent.setAuthor(rs.getString("AUTHORS"));
								}
							}
							subscriptionContent.setAccessType(rs.getString("access_type"));
							subscriptionContent.setContentDescription(rs.getString("overview"));
							subscriptionContent.setMainTitle(rs.getString("mainTitle"));
							subscriptionContent.setContentType(rs.getString("cType"));

			                resultList.add(subscriptionContent);
			            }
			            return resultList;
			        }
			    } catch (SQLException ex) {
			        // Handle SQLException or log the exception
			        ex.printStackTrace();
			        return Collections.emptyList(); // Or return null or throw an exception based on your error handling strategy
			    }
			});
			
			/* } */
	if(CollectionUtils.isNotEmpty(subscriptionContentList))

	{
		return subscriptionContentList;
	}

	return Collections.emptyList();
	}

	@Override
	public int getSubscriptionContentCount(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT count(1) from ( ");
		if (subscribedContent.getDocumentType() == null) {
			if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				sb.append(subscriptionContentBookCount(subscribedContent, paramList));
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentVideoCount(subscribedContent, paramList));
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentChapterCount(subscribedContent, paramList));

			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				sb.append(subscriptionContentBookCount(subscribedContent, paramList));
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentVideoCount(subscribedContent, paramList));
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentChapterCount(subscribedContent, paramList));
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentCaseCount(subscribedContent, paramList));
				if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
					sb.append(" UNION ALL ");
					sb.append(subscriptionContentJournalCount(subscribedContent, paramList));
				}
				if (subscribedContent.getType() == null) {
					sb.append(" UNION ALL ");
					sb.append(subscriptionContentArticleCount(subscribedContent, paramList));
				}
			} else {
				sb.append(subscriptionContentBookCount(subscribedContent, paramList));
				if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
					sb.append(" UNION ALL ");
					sb.append(subscriptionContentJournalCount(subscribedContent, paramList));
				}
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentBookSeriesCount(subscribedContent, paramList));
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentChapterCount(subscribedContent, paramList));
				sb.append(" UNION ALL ");
				sb.append(subscriptionContentVideoCount(subscribedContent, paramList));
				if (subscribedContent.getType() == null) {
					sb.append(" UNION ALL ");
					sb.append(subscriptionContentArticleCount(subscribedContent, paramList));
				}
			}
			/*
			 * sb.append(" UNION ALL ");
			 * sb.append(filterVideoAtlasContentCount(subscribedContent, paramList));
			 */
		} else {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(subscriptionContentBookCount(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(subscriptionContentBookCount(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(subscriptionContentJournalCount(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(subscriptionContentBookSeriesCount(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(subscriptionContentChapterCount(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(subscriptionContentVideoCount(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(subscriptionContentArticleCount(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOKCASE)) {
				sb.append(subscriptionContentCaseCount(subscribedContent, paramList));
			}
		}
		sb.append(" ) as subscriptionCount  ");
		arr = paramList.toArray();
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arr);
		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public List<Integer> getAbstractSubscriptionContentCountList(SubscriptionContent subscriptionContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder();
		sb.append(subscriptionContentArticleCount(subscriptionContent, paramList));

		arr = paramList.toArray();
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arr);
		if (!count.isEmpty()) {
			return count;
		}
		return null;
	}

	@Override
	public List<SearchResultFacet> getDocumentFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT *FROM ( ");
		if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(documentTypeWithBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithVideoAtlas(subscribedContent, paramList));

		} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(documentTypeWithBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithCase(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithChapter(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(documentTypeWithJournal(subscribedContent, paramList));
			}
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(documentTypeWithArticle(subscribedContent, paramList));
			}
			if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
					|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				sb.append(" UNION ALL ");
				sb.append(documentTypeWithVideoAtlas(subscribedContent, paramList));
			}
		} else {
			sb.append(documentTypeWithBook(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(documentTypeWithJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithVideo(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(documentTypeWithArticle(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(documentTypeWithVideoAtlas(subscribedContent, paramList));
		}
		sb.append(" ) as SubscriptionContentFacet order by subValue asc");
		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("subValue"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	@Override
	public List<SearchResultFacet> getBookTypeFacetCount(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" select  type ,sum(typeCount) as subCount from ( ");
		if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {

			sb.append(typeForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForChapter(subscribedContent, paramList));
		}

		else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {

			sb.append(typeForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForBookCase(subscribedContent, paramList));
		} else {
			sb.append(typeForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(typeForVideo(subscribedContent, paramList));
		}
		sb.append(" ) as a group by type ");
		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("type"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	@Override
	public List<SearchResultFacet> getSubjectFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" select  subject_name ,sum(subCount) as subCount from  ( ");
		if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(subjectForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(subjectForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(subjectForChapter(subscribedContent, paramList));

		} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(subjectForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(subjectForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(subjectForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(subjectForBookCase(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(subjectForJournal(subscribedContent, paramList));
			}
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(subjectForArticle(subscribedContent, paramList));
			}
		} else {
			sb.append(subjectForBook(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(subjectForJournal(subscribedContent, paramList));
			}
			sb.append(" UNION  ALL ");
			sb.append(subjectForBookSeries(subscribedContent, paramList));
			/*
			 * sb.append(" UNION  ALL "); sb.append(subjectForVideoAtlas(subscribedContent,
			 * paramList));
			 */
			sb.append(" UNION ALL ");
			sb.append(subjectForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(subjectForVideo(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(subjectForArticle(subscribedContent, paramList));
			}
		}
		sb.append(" ) as t group by subject_name ");
		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("subject_name"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	@Override
	public List<SearchResultFacet> getSpecialityFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT subject_name ,sum(subCount) as subCount FROM ( ");
		if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(specialityForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(specialityForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(specialityForChapter(subscribedContent, paramList));

		} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(specialityForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(specialityForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(specialityForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(specialityForBookCase(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(specialityForJournal(subscribedContent, paramList));
			}
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(specialityForArticle(subscribedContent, paramList));
			}
		} else {
			sb.append(specialityForBook(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(specialityForJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(specialityForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(specialityForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(specialityForVideo(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(specialityForArticle(subscribedContent, paramList));
			}
		}
		sb.append(" ) as t group by subject_name ");
		arr = paramList.toArray();

		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("subject_name"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	@Override
	public List<SearchResultFacet> getAuthorFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT DISTINCT author, sum(authorCount) as authorCount FROM (");
		if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(authorForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(authorForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(authorForChapter(subscribedContent, paramList));

		} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(authorForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(authorForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(authorForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(authorForBookCase(subscribedContent, paramList));

			if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(authorForJournal(subscribedContent, paramList));
			}
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(authorForArticle(subscribedContent, paramList));
			}
		} else {
			sb.append(authorForBook(subscribedContent, paramList));
			if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(authorForJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(authorForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(authorForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(authorForVideo(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(authorForArticle(subscribedContent, paramList));
			}
		}
		sb.append("  ) as auCount GROUP BY author ");

		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("authorCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("author"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	@Override
	public List<SearchResultFacet> getYearFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT Jyear, sum(yearCount) as yearCount   FROM ( ");
		if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(yearForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(yearForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(yearForChapter(subscribedContent, paramList));

		} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
				|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(yearForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(yearForVideo(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(yearForBookCase(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(yearForChapter(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(yearForArticle(subscribedContent, paramList));
			}
		} else {
			sb.append(yearForBook(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				// sb.append(" UNION ");
				// sb.append(yearForJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(yearForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(yearForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(yearForVideo(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(yearForArticle(subscribedContent, paramList));
			}
		}
		sb.append(" ) as yearCount GROUP BY Jyear  ");

		arr = paramList.toArray();

		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("yearCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("Jyear"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	public String filterBookContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList, String sortBy) {
		StringBuilder sb = new StringBuilder(
				" SELECT DISTINCT b.book_id as id,book_title as title,'' as mainTitle,'' as cType,b.isbn as  scode,isbn as isbn,doi as doi ,book_logo as logo,concat('Edition :',' ',edition) as edition,book_type as stype,publishing_year ,content_type as content_type,rat.access_type as access_type,bs.setting_value as overview, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subject,");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_book_taxonomy mbt WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id ");
		sb.append("  ) AS speciality, ");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author  ");
		sb.append(
				" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id ");
		sb.append("  ) AS AUTHORS,");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" FROM  user_artifact_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");

		} else {
			sb.append(
					" FROM  map_institution_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		}
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mbaa ON (mbaa.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF( mip.license_end_date,CURRENT_DATE() ) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		if (subscribedContent.getDocumentType() != null
				&& !subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}
		return sb.toString();
	}

	public String filterCaseContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList, String sortBy) {
		StringBuilder sb = new StringBuilder(
				"SELECT bc.book_case_id AS id ,bc.title AS title, b.book_title AS mainTitle,b.content_type AS cType, bc.file_name AS scode, ");
		sb.append(
				" b.isbn AS isbn,b.doi AS doi, b.book_logo AS logo, CONCAT('Edition :',' ',b.edition) AS edition,b.book_type AS stype, ");
		sb.append(
				" b.publishing_year AS publishing_year, 'BookCase' AS content_type, rat.access_type AS access_type, bs.setting_value AS overview, ");

		sb.append(" (SELECT GROUP_CONCAT(DISTINCT tx.subject_name SEPARATOR ',') AS speciality");
		sb.append(
				" FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS SUBJECT,");
		sb.append(
				" (SELECT GROUP_CONCAT(DISTINCT px.subject_name SEPARATOR ',') AS SUBJECT FROM taxonomy px, map_book_taxonomy mbt");
		sb.append(" WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id ) AS speciality,");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author");
		sb.append(
				" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS AUTHORS,");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors FROM book_case bc ");

		sb.append(" LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id");

		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type= '"
					+ Constants.INFO_TYPE_BOOK + "')");
		}
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}

		sb.append(" JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status ='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id");

		if (subscribedContent.getSpeciality() != null) {
			sb.append("  JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
			sb.append("  JOIN taxonomy tx ON (mct.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? ) ");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mba ON (mba.book_case_id = bc.book_case_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");

		}

		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.display_status ='"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			// paramList.add(subscribedContent.getDocumentType());
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "' ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "' ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "' ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "' ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "' ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "' ");
		}

		/*
		 * if (subscribedContent.getDocumentType() != null &&
		 * !subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS +
		 * "'  "); } else { sb.append(" AND b.content_type <> '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "'  "); }
		 */
		return sb.toString();
	}

	public String filterVideoAtlasContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder(
				" SELECT DISTINCT b.book_id as id,book_title as title,'' as mainTitle,'' as cType,b.isbn as  scode,isbn as isbn,doi as doi ,book_logo as logo,concat('Edition :',' ',edition) as edition,book_type as stype,publishing_year ,content_type as content_type,rat.access_type as access_type,bs.setting_value as overview, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subject,");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_book_taxonomy mbt WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id ");
		sb.append("  ) AS speciality, ");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author  ");
		sb.append(
				" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id ");
		sb.append("  ) AS AUTHORS,");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" FROM  user_artifact_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(
					" FROM  map_institution_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		}
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mbaa ON (mbaa.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF( mip.license_end_date,CURRENT_DATE() ) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		/*
		 * if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
		 * if (sortBy.equals("titleSort_asc")) {
		 * sb.append(" ORDER BY book_title  asc "); } else if
		 * (sortBy.equals("titleSort_desc")) { sb.append(" ORDER BY book_title desc ");
		 * 
		 * } else if (sortBy.equals("pubYear_asc ")) {
		 * sb.append(" ORDER BY publishing_year asc ");
		 * 
		 * } else if (sortBy.equals("pubYear_desc ")) {
		 * sb.append(" ORDER BY publishing_year desc ");
		 * 
		 * } }
		 */
		/*
		 * sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS +
		 * "'  ");
		 */
		return sb.toString();
	}

	public String filterVideoAtlasContentCount(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder(" SELECT DISTINCT b.book_id as id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" FROM  user_artifact_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(
					" FROM  map_institution_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mbaa ON (mbaa.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF( mip.license_end_date,CURRENT_DATE() ) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		}
		/*
		 * if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
		 * if (sortBy.equals("titleSort_asc")) {
		 * sb.append(" ORDER BY book_title  asc "); } else if
		 * (sortBy.equals("titleSort_desc")) { sb.append(" ORDER BY book_title desc ");
		 * 
		 * } else if (sortBy.equals("pubYear_asc ")) {
		 * sb.append(" ORDER BY publishing_year asc ");
		 * 
		 * } else if (sortBy.equals("pubYear_desc ")) {
		 * sb.append(" ORDER BY publishing_year desc ");
		 * 
		 * } }
		 */
		/*
		 * sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS +
		 * "'  ");
		 */
		return sb.toString();
	}

	public String filterJournalContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder(
				" SELECT DISTINCT(j.journal_id) as id,  j.journal_title  as title,'' as mainTitle,j.journal_code as cType,j.journal_url as scode,j.journal_code as isbn ,doi as doi,journal_logo as logo, (SELECT CONCAT('Vol:',vol.volume_no,', ', 'Issue:',iss.number) as edition  ");
		sb.append(
				" FROM volume vol, issue iss, article art, ref_article_status ras WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id ");
		sb.append(
				" AND art.journal_id = j.journal_id AND ras.article_status_id = art.article_status_id AND ras.article_status_name ='"
						+ Constants.ARTIFACT_STATUS_LIVE + "'  ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("  AND vol.year =  ?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(
				"  GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC,");

		sb.append(
				" volume_no  LIMIT 1) as edition, pub_type as stype,'0' as publishing_year ,pub_type as content_type,rat.access_type as access_type,");
		sb.append(
				"  bs.setting_value as overview, (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality ");
		sb.append(
				" FROM taxonomy tx, map_journal_taxonomy mbt  WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.journal_id = j.journal_id) AS subject, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_journal_taxonomy mbt WHERE px.taxonomy_id = mbt.parent_taxonomy_id ");
		sb.append("  AND mbt.journal_id = j.journal_id) AS speciality,");
		sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society ");
		sb.append(
				" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = j.journal_id) AS AUTHORS,");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				" FROM map_journal_editor_type mjet,map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = j.journal_id  ");
		sb.append(
				" AND mjet.journal_editor_type_id = mje.journal_editor_type_id  AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '"
						+ Constants.EDITOR_IN_CHIEF + "') AS editors ");

		sb.append("  FROM journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(
					" LEFT JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id)");
		}
		sb.append("  JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append("  JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		sb.append("  JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id = px.taxonomy_id AND px.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			/*
			 * sb.
			 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
			 * ); sb.
			 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) =? )"
			 * ); sb.
			 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
			 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			 * paramList.add(subscribedContent.getAuthor());
			 */
			sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
			sb.append(" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");

		}
		/*
		 * if (subscribedContent.getPubYear() != null) {
		 * sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  "); sb.
		 * append(" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) "
		 * ); sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
		 * sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  "); }
		 */
		if (subscribedContent.getUserId() != null) {
			sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END  ");
			sb.append(" AND mus.user_id =? ");
			paramList.add(subscribedContent.getUserId());

		} else {
			sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(
					"  CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.site_id =? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND  j.pub_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
		}

		/*
		 * if (subscribedContent.getPubYear() != null) { sb.append(" AND vol.year = ?");
		 * paramList.add(subscribedContent.getPubYear()); }
		 */
		/* sb.append(" order by isbn desc "); */

		/*
		 * if (subscribedContent.getEndCount() != 0) { sb.append(" LIMIT " +
		 * (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
		 * }
		 */
		return sb.toString();
	}

	public String filterBookSeriesContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder(
				" SELECT DISTINCT b.book_id as id,b.book_title as title,'' as mainTitle,'' as cType,b.isbn as  scode,  b.isbn as isbn, b.doi as doi , b.book_logo as logo, concat('Edition :',' ',b.edition) as edition, b.book_type as stype , b.publishing_year ,'BookSeries' as content_type,rat.access_type as access_type,bs.setting_value as overview, ");
		sb.append(
				"  (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subject, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_book_taxonomy mbt WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id) AS speciality, ");
		sb.append(
				" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				"  FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");
		sb.append(
				"  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				"  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" FROM  user_artifact_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(
					" FROM  map_institution_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append("  JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append("  JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "')");
		sb.append(
				"  AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append("  WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id )");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name='" + subscribedContent.getSubject() + "' )");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = '" + subscribedContent.getSpeciality() + "' )");
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = '"
					+ subscribedContent.getAuthor() + "' )");
		}
		sb.append("  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 ");
		sb.append("  AND   CASE WHEN mip.license_end_date ");
		sb.append("  IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append("  AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else {
				sb.append("	AND b.content_type ='" + subscribedContent.getDocumentType() + "'");
			}

		}
		/*
		 * sb.append(" order by isbn desc ");
		 * 
		 * if (subscribedContent.getEndCount() != 0) { sb.append(" LIMIT " +
		 * (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
		 * }
		 */
		return sb.toString();
	}

	public String filterChapterContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM ( ");
		sb.append(
				"  SELECT  DISTINCT ch.chapter_id as id,CONCAT(ch.chapter_no ,' ' ,ch.chapter_title) as title,b.book_title as mainTitle,'' as cType,ch.chapter_file_name as scode  ,b.isbn as isbn,ch.doi as doi, ");
		sb.append(
				"  b.book_logo as logo,concat('Edition :',' ',b.edition) as edition,b.book_type as stype,b.publishing_year as publishing_year, ");
		sb.append(" 'Chapter' as content_type,rat.access_type as access_type,bs.setting_value as overview, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_book_taxonomy mbt ");
		sb.append("  WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = b.book_id) AS subject, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_book_taxonomy mbt  ");
		sb.append(" WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id) AS speciality, ");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mca.seq_no   SEPARATOR ', ') AS author ");
		sb.append(
				" FROM map_chapter_author mca, author au WHERE au.author_id = mca.author_id AND mca.chapter_id = ch.chapter_id) AS authors , ");
		sb.append(
				" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no  SEPARATOR ', ') AS editors ");
		sb.append(
				"  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors   ");
		sb.append(" FROM chapter ch  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ");
		}
		sb.append(" ON (ch.chapter_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER
				+ "')  ");
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN book b ON (ch.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbaa ON (mbaa.chapter_id = ch.chapter_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN mip.license_end_date   IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END  ");
		sb.append(" AND ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
		 * sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		 * 
		 * } else { sb.append("	AND b.content_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType());
		 * 
		 * } }
		 */
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" UNION ");
		sb.append(
				" select  DISTINCT chp.chapter_id as id,CONCAT(chp.chapter_no ,' ' ,chp.chapter_title) as title ,bk.book_title as mainTitle,'' as cType,chp.chapter_file_name as scode ,bk.isbn as isbn,chp.doi as doi, ");
		sb.append(
				" bk.book_logo as logo,concat('Edition :',' ',bk.edition) as edition,bk.book_type as stype,bk.publishing_year as publishing_year, ");
		sb.append(" 'Chapter' as content_type,rat.access_type as access_type,bs.setting_value as overview , ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_book_taxonomy mbt ");
		sb.append(" WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.book_id = bk.book_id) AS subject, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_book_taxonomy mbt  ");
		sb.append(" WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = bk.book_id) AS speciality, ");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mcar.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				" FROM map_chapter_author mcar, author au WHERE au.author_id = mcar.author_id AND mcar.chapter_id = chp.chapter_id ");
		/*
		 * if (subscribedContent.getAuthor() != null) {
		 * sb.append(" AND concat(au.first_name,' ',au.last_name) =? ");
		 * paramList.add(subscribedContent.getAuthor()); }
		 */
		sb.append("  ) AS authors , ");
		sb.append(
				" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				"  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = bk.book_id) AS editors   ");
		sb.append(" FROM  chapter chp  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase uapx ");
		} else {
			sb.append(" JOIN map_institution_purchase uapx ");
		}
		sb.append(
				"  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN book bk ON (chp.book_id = bk.book_id) ");
		/*
		 * sb.
		 * append(" JOIN map_chapter_author mba ON (mba.chapter_id = chp.chapter_id)  "
		 * );
		 */
		sb.append(" JOIN ref_access_type rat ON chp.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbaa ON (mbaa.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" JOIN book_settings bs ON (bk.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");

		/*
		 * sb.append(" where chp.book_id in ( ");
		 * sb.append(" select b.book_id from  book b "); sb.
		 * append(" JOIN user_artifact_purchase uap ON (b.book_id = uap.artifact_id AND uap.artifact_type = '"
		 * + Constants.INFO_TYPE_BOOK + "')  "); sb.
		 * append(" JOIN book_settings bsk ON (b.book_id = bsk.book_id AND bsk.setting_name = '"
		 * + Constants.SETTING_NAME_OVERVIEW + "')  "); sb.
		 * append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  "
		 * );
		 * 
		 * if (subscribedContent.getSubject() != null) {
		 * sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
		 * sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
		 * sb.append(" AND tx.subject_name = ? )");
		 * paramList.add(subscribedContent.getSubject()); } if
		 * (subscribedContent.getSpeciality() != null) {
		 * sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		 * sb.
		 * append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		 * sb.append(" AND txx.subject_name = ? )");
		 * paramList.add(subscribedContent.getSpeciality()); } if
		 * (subscribedContent.getAuthor() != null) {
		 * sb.append(" JOIN chapter ch on (b.book_id = ch.book_id)"); sb.
		 * append(" JOIN map_chapter_author mbar ON (mbar.chapter_id = ch.chapter_id  ) "
		 * ); sb.
		 * append(" JOIN author au ON (au.author_id = mbar.author_id AND concat(au.first_name,' ',au.last_name) = ? )"
		 * ); paramList.add(subscribedContent.getAuthor()); }
		 * 
		 * sb.
		 * append(" WHERE DATEDIFF(uap.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN uap.license_end_date   IS NULL THEN 1=1 ELSE DATEDIFF(uap.license_end_date,CURRENT_DATE()) >= 0 END  "
		 * ); sb.append(" AND b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE +
		 * "' "); if (subscribedContent.getPubYear() != null) {
		 * sb.append(" AND  b.publishing_year= ? ");
		 * paramList.add(subscribedContent.getPubYear()); } if
		 * (subscribedContent.getType() != null) { sb.append("	AND b.book_type=? ");
		 * paramList.add(subscribedContent.getType()); } if
		 * (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
		 * sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		 * 
		 * } else if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
		 * sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_CHAPTER + "'"); }
		 * else { sb.append("	AND b.content_type =?");
		 * paramList.add(subscribedContent.getDocumentType()); } } else {
		 * sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'"); } if
		 * (subscribedContent.getUserId() != null) { sb.append(" AND uap.user_id = ? ");
		 * paramList.add(subscribedContent.getUserId()); } else {
		 * sb.append(" AND uap.institute_id = ? ");
		 * paramList.add(subscribedContent.getInstituteId()); } sb.append(" ) ");
		 */
		/*
		 * sb.
		 * append(" AND  DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND    "
		 * );
		 */
		sb.append("  WHERE DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND    ");
		sb.append(
				" CASE WHEN uapx.license_end_date   IS NULL THEN 1=1 ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END  ");
		sb.append(" AND  chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append(" AND  bk.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append(" AND  uapx.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
		 * sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		 * 
		 * } else { sb.append("	AND bk.content_type =?");
		 * paramList.add(subscribedContent.getDocumentType());
		 * 
		 * } }
		 */

		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		/*
		 * if (subscribedContent.getEndCount() != 0) { sb.append(" LIMIT " +
		 * (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
		 * }
		 */
		sb.append(" ) ");
		sb.append("as chapters  ");
		/*
		 * sb.append(" order by isbn asc "); if (subscribedContent.getEndCount() != 0) {
		 * sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," +
		 * subscribedContent.getEndCount()); }
		 */
		return sb.toString();
	}

	public String filterVideoContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM ( ");
		sb.append(
				" SELECT DISTINCT v.video_id as id , v.title as title,b.book_title as mainTitle,b.content_type as cType,v.file_name as  scode ,b.isbn as isbn,b.doi as doi,v.thumbnail_name as logo,(SELECT CONCAT('Edition:',' ',b.edition)) as edition, ");
		sb.append(
				" b.book_type as stype,b.publishing_year as publishing_year,'Video' as content_type,rat.access_type as access_type,  v.description as overview, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_book_taxonomy mbt WHERE tx.taxonomy_id = mbt.taxonomy_id  ");
		sb.append(" AND mbt.book_id = b.book_id) AS subject, ");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_book_taxonomy mbt  ");
		sb.append(" WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.book_id = b.book_id) AS speciality,   ");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author  ");
		sb.append(
				" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id ");
		sb.append("  ) AS AUTHORS,");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM  user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "')  ");
		sb.append(" JOIN  map_book_video mbv ON mbv.book_id =b.book_id  ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id  ");

		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = '" + subscribedContent.getSubject() + "' )");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = '" + subscribedContent.getSpeciality() + "' )");
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = '"
					+ subscribedContent.getAuthor() + "' )");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}

		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND    ");
		sb.append(
				" CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				/*
				 * To Enable "VideoAtlas" to all Institute
				 * 
				 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA
				 * .toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else {
				 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				 * }//sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				 */
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} else {
			if (subscribedContent.getUserId() != null
					&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0  ");
		sb.append(" AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}

		if (subscribedContent.getType() == null
				&& (!subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" UNION ");

			sb.append(
					" SELECT DISTINCT v.video_id as id ,v.title as title ,j.journal_title as mainTitle,j.journal_url as cType,v.file_name as  scode, j.journal_code as isbn,j.doi as doi,v.thumbnail_name as logo, (SELECT CONCAT('Vol:',vol.volume_no,', ', 'Issue:',iss.number,'  ') as edition  ");
			sb.append(
					" FROM volume vol, issue iss, article art, ref_article_status ras WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id  ");
			sb.append(
					" AND art.journal_id = j.journal_id AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('"
							+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
			sb.append(
					" GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no  LIMIT 1) as edition, ");
			sb.append(
					" j.pub_type as stype,'0' as publishing_year,'Video' as content_type,rat.access_type as access_type, v.description as overview, ");
			sb.append(
					" (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_journal_taxonomy mbt  ");
			sb.append(" WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.journal_id = j.journal_id) AS subject,   ");
			sb.append(
					" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_journal_taxonomy mbt  ");
			sb.append(
					" WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.journal_id = j.journal_id) AS speciality, ");
			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society   ");
			sb.append(
					" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");

			sb.append(
					" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");
			sb.append(
					" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = j.journal_id  ");
			sb.append(
					" AND mjet.journal_editor_type_id = mje.journal_editor_type_id  AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id  ");
			sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");

			sb.append("  FROM journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");

			if (subscribedContent.getUserId() != null) {
				sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
				sb.append(
						" LEFT JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
			} else {
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id)");
			}
			sb.append("  JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' )");
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id  ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id)  ");
			sb.append("  JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append("  JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");
			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name=? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name=? )");
				paramList.add(subscribedContent.getSpeciality());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) =? )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN  map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");
			}

			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND  ");
				sb.append(
						" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END  ");
				sb.append(" AND mus.user_id =? ");
				paramList.add(subscribedContent.getUserId());

			} else {
				sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND  ");
				sb.append(
						"  CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.site_id =? ");
				paramList.add(subscribedContent.getInstituteId());
			}

			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
			sb.append(" AND j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.file_size > 0 ");
			sb.append(" AND v.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append("	AND  j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append("	AND  j.pub_type = '" + Constants.INFO_TYPE_VIDEO + "' ");
				} else {
					sb.append("	AND  j.pub_type = ? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
		}
		sb.append(" ) as video  ");
		return sb.toString();
	}

	public String subscriptionContentVideoCount(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT video_id From ( ");
		sb.append(" SELECT DISTINCT v.video_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM  user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		sb.append("  LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "')");

		sb.append(" JOIN  map_book_video mbv ON mbv.book_id =b.book_id ");
		sb.append("  JOIN video v ON ( v.video_id = mbv.video_id) ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )  ");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = '" + subscribedContent.getSubject() + "' )");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = '" + subscribedContent.getSpeciality() + "' )");
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = '"
					+ subscribedContent.getAuthor() + "' )");
		}

		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND    ");
		sb.append(
				" CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				/*
				 * To enable "VIDEOATLAS" to all Institute
				 * 
				 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else {
				 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				 * }//sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				 */
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} else {
			if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0 ");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null
				&& (!subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append("  UNION  ");
			sb.append(" SELECT DISTINCT v.video_id ");
			sb.append(" FROM  journal j JOIN map_offer_journal moj ON ( j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON ( moj.subscription_id= s.subscription_id ) ");
			if (subscribedContent.getUserId() != null) {
				sb.append(" JOIN  map_user_subscription mus ON (s.subscription_id= mus.subscription_id ) ");
				sb.append(
						" JOIN ref_subscription_category rsc ON ( mus.subscription_category_id = rsc.subscription_category_id ) ");
			} else {
				sb.append(" JOIN  map_institute_subscription mus ON (s.subscription_id= mus.subscription_id) ");
			}

			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id  ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' )");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id = px.taxonomy_id AND px.subject_name= ? )");
				paramList.add(subscribedContent.getSpeciality());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ? )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");
			}
			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE DATEDIFF( mus.start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.end_date IS NULL THEN 1 = 1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.user_id = ? ");
				paramList.add(subscribedContent.getUserId());
			} else {
				sb.append(" WHERE DATEDIFF( mus.license_start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.license_end_date IS NULL THEN 1 = 1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.site_id =? ");
				paramList.add(subscribedContent.getInstituteId());
			}
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(" AND  j.pub_type ='" + Constants.INFO_TYPE_VIDEO + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append(" AND  j.pub_type ='" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else {
					sb.append(" AND  j.pub_type=? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
			sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND p.publisher_code = ?  AND v.file_size > 0 ");
			paramList.add(subscribedContent.getPublisherCode());
		}
		sb.append(" ) as video_id ");
		return sb.toString();
	}

	public String subscriptionContentArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {

		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM ( ");
		sb.append(
				" SELECT DISTINCT art.article_id as id ,  art.title as title, j.journal_title as mainTitle,j.journal_url as cType,j.journal_code as scode,  j.journal_code as isbn ,art.article_doi as doi, ");
		sb.append(" j.journal_id as logo, ");

		if (!StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
			sb.append(" ratt.article_type as article_type,");
			sb.append(" art.copyright_stmt, iss.issue_title as issue_title,");
			sb.append(" art.article_folder_name as folderName, ");
			sb.append(" art.article_file_name as fileNamePrefix, ");
			sb.append(
					" vol.volume_no as volumeNo, iss.number as issueNo, art.first_page as firstPage, art.last_page as lastPage, ");
			/*
			 * sb.
			 * append(" j.pub_type as stype,art.print_publish_date as publishing_year ,'Article' as content_type,rat.access_type as access_type, "
			 * );
			 */
			sb.append(
					" j.pub_type as stype,art.online_publish_date as publishing_year ,'Article' as content_type,rat.access_type as access_type, ");
			sb.append(" art.abstract as overview,  ");

		}
		if (StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {

			sb.append(
					" (SELECT CONCAT('Vol:',vol.volume_no,', ', 'Issue:',iss.number,'  ', '(',vol.year,')') as edition  ");
			sb.append(" FROM article art, ref_article_status ras ");
			sb.append(
					" where art.journal_id = j.journal_id AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('"
							+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
			sb.append(
					" GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no  LIMIT 1) as edition, ");
			sb.append(
					" j.pub_type as stype,art.print_publish_date as publishing_year ,'Article' as content_type,rat.access_type as access_type, ");
			sb.append(" art.abstract as overview,  ");
			sb.append(
					" (SELECT GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_article_taxonomy mbt  ");
			sb.append(" WHERE tx.taxonomy_id = mbt.taxonomy_id AND mbt.article_id = art.article_id) AS subject,   ");
			sb.append(
					" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px, map_article_taxonomy mbt  ");
			sb.append(
					" WHERE px.taxonomy_id = mbt.parent_taxonomy_id AND mbt.article_id = art.article_id) AS speciality, ");
		}

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY maa.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				" FROM  map_article_author maa ,author au   WHERE maa.author_id = au.author_id AND maa.article_id = art.article_id) AS AUTHORS, ");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = j.journal_id  ");
		sb.append(
				" AND mjet.journal_editor_type_id = mje.journal_editor_type_id  AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id  ");
		sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");

		if (!StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {

			sb.append(
					" , (SELECT GROUP_CONCAT(distinct k.keyword_value ORDER BY k.keyword_id ASC SEPARATOR ',' )  FROM keywords k ");
			sb.append(" WHERE k.generic_id = art.article_id AND k.keyword_type = '" + Constants.INFO_TYPE_ARTICLE
					+ "') AS keywords ");
			sb.append(" , (SELECT GROUP_CONCAT(DISTINCT rlt.license_type SEPARATOR ',')  FROM ref_license_type rlt");
			sb.append(" WHERE rlt.license_type_id = art.license_type_id) AS license_type ");
		}
		sb.append(" FROM article art  ");
		sb.append(" JOIN issue iss ON(art.issue_id = iss.issue_id) ");
		sb.append(" JOIN volume vol ON (iss.volume_id = vol.volume_id) ");
		sb.append(" JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				" JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = 'Live') ");
		sb.append(" JOIN journal j ON (art.journal_id = j.journal_id) ");

		if (!StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
			sb.append(" JOIN ref_article_type ratt ON (art.article_type_id = ratt.article_type_id) ");
		}
		if (StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
			sb.append(" LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
					+ Constants.SETTING_NAME_OVERVIEW + "')  ");
			sb.append(" JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) ");
			sb.append(" JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
			if (subscribedContent.getUserId() != null) {
				sb.append(
						" JOIN map_user_subscription mus ON (s.subscription_id = mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
				sb.append(
						" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
			} else {
				sb.append(
						" JOIN map_institute_subscription mus ON  (s.subscription_id = mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
			}

			if (subscribedContent.getSubject() != null) {
				sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id) ");
				sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			sb.append(" JOIN  map_article_taxonomy mat ON ( mat.article_id = art.article_id ) ");
			sb.append(" JOIN taxonomy txx ON (mat.parent_taxonomy_id= txx.taxonomy_id   ");

			if (subscribedContent.getSpeciality() != null) {
				/*
				 * sb.
				 * append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id ) "
				 * ); sb.
				 * append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ?) "
				 * );
				 */
				sb.append("  AND txx.subject_name= ?  ");
				paramList.add(subscribedContent.getSpeciality());
			}
			sb.append(" ) ");
			if (subscribedContent.getAuthor() != null) {

				sb.append(" JOIN map_article_author mau ON (mau.article_id = art.article_id )");
				sb.append(
						" JOIN author au ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
				paramList.add(subscribedContent.getAuthor());
			}

			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE mus.user_id = ? ");
				paramList.add(subscribedContent.getUserId());
			} else {
				sb.append(" WHERE mus.site_id = ? ");
				paramList.add(subscribedContent.getInstituteId());
			}
		} else {

			sb.append(" WHERE art.journal_id = ? ");
			paramList.add(subscribedContent.getJournalId());

			if (!StringUtils.isNullOrEmpty(subscribedContent.getVolume())) {
				sb.append(" AND vol.volume_no = ? ");
				paramList.add(subscribedContent.getVolume());
			}

			if (!StringUtils.isNullOrEmpty(subscribedContent.getIssue())) {
				sb.append(" AND iss.number = ? ");
				paramList.add(subscribedContent.getIssue());
			}

			if (!StringUtils.isNullOrEmpty(subscribedContent.getPageNo())) {
				sb.append(" AND art. pages = ? ");
				paramList.add(subscribedContent.getPageNo());
			}
			if (!StringUtils.isNullOrEmpty(subscribedContent.getArticleId())) {
				sb.append(" AND art. article_id = ? ");
				paramList.add(subscribedContent.getArticleId());
			}

		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = ?");
				paramList.add(Constants.INFO_TYPE_JOURNAL);
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type =? ");
				paramList.add(Constants.INFO_TYPE_ARTICLE);
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("	AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
			sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' ORDER BY art.article_doi DESC ) as article ");

		return sb.toString();
	}

	public String subscriptionContentArticleCount(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT art.article_id ");
		sb.append(" FROM  article art ");
		sb.append(" JOIN issue iss ON(art.issue_id = iss.issue_id) ");
		sb.append(" JOIN volume vol ON (iss.volume_id = vol.volume_id) ");
		sb.append(" JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id)");
		sb.append(
				" JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "')");
		sb.append(" JOIN journal j ON (art.journal_id = j.journal_id)");
		if (StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
			sb.append(" LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
					+ Constants.SETTING_NAME_OVERVIEW + "') ");
			sb.append(" JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id )");
			sb.append(" JOIN subscription s ON (moj.subscription_id= s.subscription_id )");

			if (subscribedContent.getUserId() != null) {
				sb.append(
						" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
				sb.append(
						" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
			} else {
				sb.append(
						" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
			}

			if (subscribedContent.getSubject() != null) {
				sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
				sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			sb.append(" JOIN  map_article_taxonomy mat ON ( mat.article_id = art.article_id ) ");
			sb.append(" JOIN taxonomy txx ON (mat.parent_taxonomy_id= txx.taxonomy_id   ");

			if (subscribedContent.getSpeciality() != null) {
				sb.append(" AND txx.subject_name= ? ");
				/*
				 * sb.
				 * append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) "
				 * ); sb.
				 * append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) "
				 * );
				 */
				paramList.add(subscribedContent.getSpeciality());
			}
			sb.append(" ) ");
			if (subscribedContent.getAuthor() != null) {

				sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
				sb.append(
						" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
				paramList.add(subscribedContent.getAuthor());
			}

			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE mus.user_id = ? ");
				paramList.add(subscribedContent.getUserId());
			} else {
				sb.append(" WHERE mus.site_id = ? ");
				paramList.add(subscribedContent.getInstituteId());
			}
		} else {
			sb.append(" WHERE art.journal_id = ? ");
			paramList.add(subscribedContent.getJournalId());

			if (!StringUtils.isNullOrEmpty(subscribedContent.getVolume())) {
				sb.append(" AND vol.volume_no = ? ");
				paramList.add(subscribedContent.getVolume());
			}

			if (!StringUtils.isNullOrEmpty(subscribedContent.getIssue())) {
				sb.append(" AND iss.number = ? ");
				paramList.add(subscribedContent.getIssue());
			}

			if (!StringUtils.isNullOrEmpty(subscribedContent.getPageNo())) {
				sb.append(" AND art. pages = ? ");
				paramList.add(subscribedContent.getPageNo());
			}

		}

		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(Constants.INFO_TYPE_JOURNAL);
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(Constants.INFO_TYPE_ARTICLE);
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (StringUtils.isNullOrEmpty((subscribedContent.getJournalId()))) {
			sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		return sb.toString();
	}

	public String documentTypeWithVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(1) as subCount, 'Video' as subValue from ( ");
		sb.append("  SELECT DISTINCT v.video_id as id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM  user_artifact_purchase mip ");
		} else {
			sb.append(" FROM  map_institution_purchase mip ");
		}
		// sb.append(" FROM user_artifact_purchase mip ");

		sb.append("  LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append("  JOIN  map_book_video mbv ON mbv.book_id =b.book_id ");
		sb.append("  JOIN video v ON ( v.video_id = mbv.video_id) ");
		sb.append("  JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append("  JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id  ");
			sb.append(" AND tx.subject_name = '" + subscribedContent.getSubject() + "' )");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = '" + subscribedContent.getSpeciality() + "' )");
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = '"
					+ subscribedContent.getAuthor() + "' )");
		}

		sb.append("  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   ");
		sb.append(
				"  CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				/*
				 * TO ENABLE "VIDEOATLAS" FOR ALL INSTITUTE
				 * 
				 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); } else {
				 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }
				 * //sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				 */
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} /*
			 * else {
			 * 
			 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
			 * toString())) { sb.append(" AND ( b.content_type <>'" +
			 * Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
			 * toString())) { sb.append(" AND ( b.content_type <>'" +
			 * Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
			 * toString())) { sb.append(" AND ( b.content_type <>'" +
			 * Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
			 * toString())) { sb.append(" AND ( b.content_type <>'" +
			 * Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
			 * toString())) { sb.append(" AND ( b.content_type <>'" +
			 * Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
			 * toString())) { sb.append(" AND ( b.content_type <>'" +
			 * Constants.INFO_TYPE_VIDEOATLAS + "' ) "); } }
			 */else {
			sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
		}

		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}
		sb.append("  AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0 ");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}

		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}

		if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null
				&& (!subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" UNION ");
			sb.append("  SELECT DISTINCT v.video_id as id   ");
			sb.append("  FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append("  LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
			if (subscribedContent.getUserId() != null) {
				sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) ");
				sb.append(
						" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
			} else {
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			}
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id  ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' )");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
				paramList.add(subscribedContent.getSpeciality());
			}
			if (subscribedContent.getAuthor() != null) {

				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ? )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");
			}
			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.user_id = ? ");
				paramList.add(subscribedContent.getUserId());
			} else {
				sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.site_id = ? ");
				paramList.add(subscribedContent.getInstituteId());
			}
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(" AND  j.pub_type='" + Constants.INFO_TYPE_VIDEO + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append(" AND  j.pub_type='" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else {
					sb.append(" AND  j.pub_type= ? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}

			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
			sb.append("  AND mus.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append("  AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append("  AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			paramList.add(subscribedContent.getPublisherCode());
		}
		sb.append("  ) as videoCount ");
		return sb.toString();
	}

	public String documentTypeWithArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(1) as subCount, 'Article' as subValue from ( ");
		sb.append("  SELECT DISTINCT art.article_id ");
		sb.append(" FROM  article art ");
		sb.append(" JOIN issue iss ON(art.issue_id = iss.issue_id) ");
		sb.append(" JOIN volume vol ON (iss.volume_id = vol.volume_id) ");
		sb.append(" JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id)");
		sb.append(
				"  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN journal j ON (art.journal_id = j.journal_id ) ");
		sb.append("  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(
				"  JOIN map_offer_journal moj ON ( moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN  map_article_taxonomy mat ON ( mat.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy txx ON (mat.parent_taxonomy_id= txx.taxonomy_id   ");

		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND txx.subject_name= ? ");
			/*
			 * sb.
			 * append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) "
			 * ); sb.
			 * append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) "
			 * );
			 */
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		/*
		 * if (subscribedContent.getSpeciality() != null) { sb.
		 * append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) "
		 * ); sb.
		 * append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) "
		 * ); paramList.add(subscribedContent.getSpeciality()); }
		 */

		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND  mus.user_id  = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND  mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  ) as articleCount ");
		return sb.toString();
	}

	public String subscriptionContentBookCount(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		if (subscribedContent.getUserId() != null) {
			sb.append(
					" SELECT DISTINCT b.book_id  FROM user_artifact_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "')");
		} else {
			sb.append(
					" SELECT DISTINCT b.book_id FROM map_institution_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "')");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id )");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		/*
		 * if (subscribedContent.getSpeciality() != null) {
		 * sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		 * sb.
		 * append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		 * sb.append(" AND txx.subject_name = ? )");
		 * paramList.add(subscribedContent.getSpeciality()); }
		 */
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date");
		sb.append(
				" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END  AND b.display_status ='"
						+ Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}

		if (subscribedContent.getDocumentType() != null
				&& !subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else {
			if (subscribedContent.getDocumentType() != null) {
				sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
			}
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}
		// sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'
		// ");
		return sb.toString();
	}

	public String subscriptionContentJournalCount(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT DISTINCT j.journal_id FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
		}

		sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher pp ON ( pp.publisher_id = j.publisher_id )  ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			/*
			 * sb.
			 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
			 * ); sb.
			 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
			 * ); sb.
			 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
			 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			 */
			sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
			sb.append(" JOIN society st ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");

		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  ");
			sb.append(
					" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name ='"
							+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
			sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
			sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id ");
		}

		if (subscribedContent.getUserId() != null) {
			sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND ");
			sb.append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND ");
			sb.append(
					" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("  AND vol.year =  ?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND st.society_title like '" + subscribedContent.getAuthor() + "' ");
		}
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		return sb.toString();

	}

	public String subscriptionContentBookSeriesCount(SubscriptionContent subscribedContent,
			ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		if (subscribedContent.getUserId() != null) {
			sb.append(
					" SELECT  DISTINCT b.book_id FROM user_artifact_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "')");
		} else {
			sb.append(
					" SELECT  b.book_id FROM map_institution_purchase mip JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
							+ Constants.INFO_TYPE_BOOK + "')");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON ( b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "')");
		sb.append(
				" AND mcc.artifact_collection_id in ( SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p");
		sb.append(
				" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type ='" + Constants.INFO_TYPE_BOOK + "')");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id )");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? ) ");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF( mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(
				" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END AND b.display_status ='"
						+ Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type =?");
				paramList.add(Constants.INFO_TYPE_BOOK);
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		return sb.toString();
	}

	public String subscriptionContentChapterCount(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM (  ");
		sb.append(" SELECT  DISTINCT ch.chapter_id   as chapter_id ");
		sb.append("  FROM chapter ch   ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ");
		}
		sb.append(
				"  ON (ch.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER + "')   ");
		sb.append("  JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append("  JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		sb.append("  JOIN book b ON (ch.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name =? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				"  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN mip.license_end_date   IS NULL THEN 1=1 ");
		sb.append("  ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END   AND ch.display_status =  '1'");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  UNION ");
		sb.append("  select DISTINCT chp.chapter_id  as chapter_id ");
		sb.append("  FROM  chapter chp  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase uapx ");
		} else {
			sb.append(" JOIN map_institution_purchase uapx ");
		}
		sb.append("  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = 'Book')");
		sb.append("  JOIN book bk ON (chp.book_id = bk.book_id) ");
		sb.append("  JOIN ref_access_type rat ON chp.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN book_settings bsk ON (bk.book_id = bsk.book_id AND bsk.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbar ON (mbar.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbar.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		/*
		 * sb.
		 * append("  JOIN map_chapter_author mbau ON (mbau.chapter_id = chp.chapter_id)  "
		 * );
		 * 
		 * sb.append("  where chp.book_id in (  select b.book_id from  book b  "); if
		 * (subscribedContent.getUserId() != null) {
		 * sb.append(" JOIN user_artifact_purchase uap "); } else {
		 * sb.append(" JOIN map_institution_purchase uap "); }
		 * 
		 * sb.append("  ON (b.book_id = uap.artifact_id AND uap.artifact_type = '" +
		 * Constants.INFO_TYPE_BOOK + "') "); sb.
		 * append("  JOIN book_settings bsk ON (b.book_id = bsk.book_id AND bsk.setting_name = '"
		 * + Constants.SETTING_NAME_OVERVIEW + "')  "); sb.
		 * append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id   "
		 * ); sb.append(" JOIN chapter ch ON (ch.book_id = b.book_id ) "); if
		 * (subscribedContent.getSubject() != null) {
		 * sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
		 * sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
		 * sb.append(" AND tx.subject_name = ? )");
		 * paramList.add(subscribedContent.getSubject()); } if
		 * (subscribedContent.getSpeciality() != null) {
		 * sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		 * sb.
		 * append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		 * sb.append(" AND txx.subject_name = ? )");
		 * paramList.add(subscribedContent.getSpeciality()); } if
		 * (subscribedContent.getAuthor() != null) {
		 * sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) "
		 * ); sb.
		 * append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )"
		 * ); paramList.add(subscribedContent.getAuthor()); }
		 * 
		 * sb.
		 * append("  WHERE DATEDIFF(uap.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN uap.license_end_date   IS NULL THEN 1=1 "
		 * ); sb.
		 * append("  ELSE DATEDIFF(uap.license_end_date,CURRENT_DATE()) >= 0 END   AND b.display_status =  '"
		 * + Constants.DISPLAY_STATUS_ACTIVE + "' "); if (subscribedContent.getPubYear()
		 * != null) { sb.append(" AND  b.publishing_year= ? ");
		 * paramList.add(subscribedContent.getPubYear()); } if
		 * (subscribedContent.getType() != null) { sb.append("	AND b.book_type= ? ");
		 * paramList.add(subscribedContent.getType()); } if
		 * (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
		 * sb.append("	AND b.content_type =?");
		 * paramList.add(Constants.INFO_TYPE_BOOK); } else if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
		 * sb.append("	AND b.content_type = ? ");
		 * paramList.add(Constants.INFO_TYPE_CHAPTER); } else {
		 * sb.append("	AND b.content_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); }
		 * 
		 * } if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
		 * sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		 * 
		 * } else if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
		 * sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'"); }
		 * else { sb.append("	AND b.content_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType());
		 * 
		 * } } else { sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK +
		 * "'"); } if (subscribedContent.getUserId() != null) {
		 * sb.append(" AND uap.user_id = ? ");
		 * paramList.add(subscribedContent.getUserId()); } else {
		 * sb.append(" AND uap.institute_id = ? ");
		 * paramList.add(subscribedContent.getInstituteId()); } sb.append("  ) ");
		 */

		sb.append(
				"  WHERE  DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN uapx.license_end_date   IS NULL THEN 1=1");
		sb.append("  ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END   AND  chp.display_status =  '1'  ");
		sb.append("  AND uapx.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND bk.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
		 * sb.append("	AND bk.content_type = ? ");
		 * paramList.add(Constants.INFO_TYPE_BOOK); } else {
		 * sb.append("	AND bk.content_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); } }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(") as chapter_id ");
		return sb.toString();
	}

	public String documentTypeWithBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT count(1) as subCount, '" + Constants.INFO_TYPE_BOOK
				+ "' as subValue from ( SELECT DISTINCT  b.book_id as id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_BOOK
				+ "')  ");
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");

		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		/*
		 * if (subscribedContent.getSpeciality() != null) {
		 * sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
		 * sb.
		 * append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )"
		 * ); paramList.add(subscribedContent.getSpeciality()); }
		 */
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt  ON (b.book_id = mbt.book_id)");
			sb.append(" JOIN taxonomy px ON (mbt.taxonomy_id = px.taxonomy_id AND px.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append("  AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getDocumentType() != null
				&& !subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}

		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		// sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'
		// ");
		sb.append("  ) as bookCount ");
		return sb.toString();
	}

	public String documentTypeWithCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(1) as subCount, '" + Constants.INFO_TYPE_BOOKCASE
				+ "' as subValue from (SELECT DISTINCT bc.book_case_id AS id FROM book_case bc ");
		sb.append(" LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append("JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type= '"
					+ Constants.INFO_TYPE_BOOK + "')");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append("  JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
		sb.append("  JOIN taxonomy tx ON (mct.parent_taxonomy_id = tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.display_status ='"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			// paramList.add(subscribedContent.getDocumentType());
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb.append(" AND b.content_type =? ");
			paramList.add(Constants.INFO_TYPE_BOOKCASE);
		} else {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		}

		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}

		sb.append("  ) as bookCount ");
		return sb.toString();

	}

	public String documentTypeWithVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT count(1) as subCount, '" + Constants.INFO_TYPE_VIDEOATLAS
				+ "' as subValue from ( SELECT DISTINCT  b.book_id as id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_BOOK
				+ "')  ");
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON (b.book_id = mbtt.book_id)");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id = px.taxonomy_id AND px.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append("  AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}

		sb.append("  ) as videoAtlasCount ");
		return sb.toString();
	}

	public String documentTypeWithJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT count(1) as Jcount, '" + Constants.INFO_TYPE_JOURNAL + "' as subValue from ( ");
		sb.append(
				" SELECT DISTINCT(j.journal_id)  FROM journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id )  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(
					" LEFT JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id)  ");

		} else {
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id)");

		}
		sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id ) ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSpeciality() != null) {
			sb.append("JOIN  map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			/*
			 * sb.
			 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
			 * ); sb.
			 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ? )"
			 * ); sb.
			 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
			 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			 * paramList.add(subscribedContent.getAuthor());
			 */
			sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
			sb.append(" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  ");
			sb.append(
					" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) ");
			sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
			sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END  ");
			sb.append(" AND mus.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(
					"  CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND vol.year = ?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND  j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "') as JournalCount  ");
		return sb.toString();
	}

	public String documentTypeWithBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(1) as bsCount, 'BookSeries' as subValue from ( SELECT DISTINCT  b.book_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON ( mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		sb.append("  ) as bsCount ");
		return sb.toString();
	}

	public String documentTypeWithChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  count(1) as subCount,'Chapter' as subValue FROM  ( ");
		sb.append(" SELECT  DISTINCT ch.chapter_id as chapter_id ");
		sb.append(" FROM chapter ch   ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ");
		}

		sb.append(" ON (ch.book_id = mip.artifact_id AND mip.artifact_type = 'Chapter')  ");
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = 'overview')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN book b ON (ch.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbau ON (mbau.chapter_id = ch.chapter_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbau.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" AND CASE WHEN mip.license_end_date   IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  UNION ");
		sb.append("  select DISTINCT chp.chapter_id as chapter_id ");
		sb.append("  FROM  chapter chp  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase uapx ");
		} else {
			sb.append(" JOIN  map_institution_purchase uapx ");
		}

		sb.append(
				"  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append("  JOIN book bk ON (chp.book_id = bk.book_id)");
		/*
		 * sb.
		 * append(" JOIN map_chapter_author mba ON (mba.chapter_id = chp.chapter_id)    "
		 * );
		 */
		sb.append(" JOIN ref_access_type rat ON chp.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN book_settings bs ON (bk.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbaa ON (mbaa.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE  DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND  ");
		sb.append(
				" CASE WHEN uapx.license_end_date   IS NULL THEN 1=1 ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END  ");
		sb.append(" AND uapx.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND  bk.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append(" AND  chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" ) as chapterCount ");
		return sb.toString();
	}

	public String authorForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,count( DISTINCT b.book_id ) as authorCount ");
		sb.append(" FROM map_book_author mba, author au ,");
		if (subscribedContent.getUserId() != null) {
			sb.append(" user_artifact_purchase mip ");
		} else {
			sb.append(" map_institution_purchase mip ");
		}
		sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_BOOK
				+ "')    ");
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append("	JOIN taxonomy tx ON (tx.taxonomy_id=mbt.parent_taxonomy_id AND  tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND  CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		} /*
			 * To Enable "VideoAtlas" for all institute author else { if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "' ) "); }
			 */
		else {
			sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id= ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id= ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =?");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" and au.author_id = mba.author_id AND mba.book_id = b.book_id ");
		sb.append(" GROUP BY author  ");
		return sb.toString();
	}

	public String authorForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,count(DISTINCT b.book_id ) as authorCount ");
		sb.append(" FROM map_book_author mba, author au ,");
		if (subscribedContent.getUserId() != null) {
			sb.append(" user_artifact_purchase mip ");
		} else {
			sb.append(" map_institution_purchase mip ");
		}
		// sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type
		// = '" + Constants.INFO_TYPE_BOOK + "')");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p   ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append("	JOIN taxonomy tx ON (tx.taxonomy_id=mbt.parent_taxonomy_id AND  tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND  CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(" AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "' ");
			} else {
				sb.append(" AND b.content_type =? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id= ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id= ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =?");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" and au.author_id = mba.author_id AND mba.book_id = b.book_id ");
		sb.append(" GROUP BY author  ");
		return sb.toString();
	}

	public String authorForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT concat(st.society_title)  as  author,count(DISTINCT j.journal_id) as authorCount   ");
		sb.append(" FROM society st ");
		sb.append("  JOIN map_journal_society mjs ON mjs.society_id = st.society_id ");
		sb.append("  JOIN  journal j ON  mjs.journal_id = j.journal_id ");
		sb.append("   JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append("  LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		sb.append("  LEFT JOIN journal_settings js1 ON ( j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}

		/*
		 * if (subscribedContent.getPubYear() != null) {
		 * sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  "); sb.
		 * append(" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) "
		 * ); sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
		 * sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  "); }
		 */
		if (subscribedContent.getUserId() != null) {
			sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END  ");
			sb.append(" AND mus.user_id =? ");
			paramList.add(subscribedContent.getUserId());

		} else {
			sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(
					"  CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.site_id =? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND st.society_title = '" + subscribedContent.getAuthor() + "' ");
		}
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND  j.pub_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		sb.append(" GROUP BY author ");
		return sb.toString();
	}

	public String authorForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("  SELECT DISTINCT author, sum(authorCount) as authorCount FROM ( ");
		sb.append(
				" SELECT  concat(au.first_name,' ',au.last_name)  AS author ,  count(DISTINCT ch.chapter_id ) as authorCount  ");
		sb.append(" FROM author au JOIN map_chapter_author mca ON (au.author_id = mca.author_id )");
		sb.append(" JOIN chapter ch   ON mca.chapter_id =ch.chapter_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ");
		}
		sb.append(" ON (ch.chapter_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER
				+ "')   ");
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		sb.append(" JOIN book b ON (ch.book_id = b.book_id)  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append("	JOIN taxonomy tx ON (tx.taxonomy_id=mbt.parent_taxonomy_id AND  tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" WHERE CASE WHEN mip.license_end_date   IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' 	");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND concat(au.first_name,' ',au.last_name) = ? ");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ?");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ?");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" GROUP BY author ");
		sb.append(" UNION ");
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,  count( DISTINCT chp.chapter_id ) as authorCount ");
		sb.append("  FROM  author au JOIN map_chapter_author mca ON (au.author_id = mca.author_id )");
		sb.append("  JOIN chapter chp  ON mca.chapter_id = chp.chapter_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase uapx ");
		} else {
			sb.append(" JOIN  map_institution_purchase uapx ");
		}
		sb.append(
				"  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append("  JOIN book bk ON (chp.book_id = bk.book_id)");
		sb.append("  JOIN ref_access_type rat ON chp.access_type_id = rat.access_type_id   ");
		sb.append("  JOIN book_settings bs ON (bk.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( bk.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy px ON (px.taxonomy_id=mbtt.parent_taxonomy_id AND  px.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtx ON ( bk.book_id = mbtx.book_id  )");
			sb.append("	JOIN taxonomy pt ON (pt.taxonomy_id=mbtx.taxonomy_id and  pt.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append("  where chp.book_id in (  select b.book_id from  book b  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase uap ");
		} else {
			sb.append(" JOIN map_institution_purchase uap ");
		}
		sb.append("  ON (b.book_id = uap.artifact_id AND uap.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append("  JOIN book_settings bsk ON (b.book_id = bsk.book_id AND bsk.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN chapter ch ON (ch.book_id = b.book_id )  ");
		sb.append(
				"  WHERE DATEDIFF(uap.license_start_date, CURRENT_DATE()) <= 0  AND CASE WHEN uap.license_end_date   IS NULL THEN 1=1  ");
		sb.append("  ELSE DATEDIFF(uap.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND uap.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.content_type = '"
				+ Constants.INFO_TYPE_BOOK + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uap.user_id = ?");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uap.institute_id = ?");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append("  )");
		sb.append("  AND  DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND    ");
		sb.append("  CASE WHEN uapx.license_end_date   IS NULL THEN 1=1 ");
		sb.append("  ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END  ");
		sb.append("  AND  chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append("  AND uapx.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =? ");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  GROUP BY author ");
		sb.append(" ) as author GROUP BY author");

		return sb.toString();
	}

	public String authorForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,count(DISTINCT v.video_id ) as authorCount ");
		sb.append(" FROM author au  ");
		sb.append(" JOIN map_book_author mba ON (au.author_id = mba.author_id ) ");
		sb.append(" JOIN book b ON mba.book_id =b.book_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase mip  ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "')");
		} else {
			sb.append(" JOIN map_institution_purchase mip  ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		/*
		 * sb.
		 * append(" JOIN  user_artifact_purchase mip  ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
		 * + Constants.INFO_TYPE_BOOK + "')"); if
		 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
		 * toString())) { sb.append(" JOIN user u ON (u.user_id = mip.user_id ) "); }
		 */

		sb.append(" JOIN map_book_video mbv ON mbv.book_id = b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id ");

		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
			sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id   ");
			sb.append(" AND  tx.subject_name = ? )  ");
			paramList.add(subscribedContent.getSpeciality());

		}

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND concat(au.first_name,' ',au.last_name) = ? ");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF( mip.license_start_date, CURRENT_DATE()) <= 0 AND     CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year = ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type = ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");

				/*
				 * To enable "VideoAtlas" to all Institute if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); } else {
				 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }
				 * //sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				 */
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ) ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} else {
			if (subscribedContent.getUserId() != null
					&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("GROUP BY author ");
		if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null
				&& (!subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" UNION ");
			sb.append(" SELECT concat(st.society_title)  AS author , ");
			sb.append("  count(DISTINCT v.video_id ) as authorCount  ");
			sb.append(" FROM society st ");
			sb.append(" JOIN map_journal_society mjs ON mjs.society_id = st.society_id ");
			sb.append(" JOIN  journal j ON (j.journal_id = mjs.journal_id ) ");
			sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

			if (subscribedContent.getUserId() != null) {
				sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) ");
				sb.append(
						" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
			} else {
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			}
			sb.append(" JOIN map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'overview' ) ");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			/*
			 * sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  "); sb.
			 * append(" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) "
			 * ); sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
			 * sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");
			 */
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN map_journal_taxonomy mjt  ON (j.journal_id = mjt.journal_id  ) ");
				sb.append(" JOIN taxonomy px ON  ( mjt.parent_taxonomy_id= px.taxonomy_id ");
				sb.append("  AND px.subject_name= ? ) ");
				paramList.add(subscribedContent.getSpeciality());
			}

			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjtt ON (j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON ( mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");
			}

			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.user_id = ? ");
				paramList.add(subscribedContent.getUserId());
			} else {
				sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.site_id = ? ");
				paramList.add(subscribedContent.getInstituteId());
			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append("	AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append("	AND j.pub_type = '" + Constants.INFO_TYPE_VIDEO + "' ");
				} else {
					sb.append("	AND j.pub_type = ? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
			sb.append(" AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND mus.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			paramList.add(subscribedContent.getPublisherCode());
			/*
			 * if (subscribedContent.getPubYear() != null) { sb.append(" AND vol.year = ?");
			 * paramList.add(subscribedContent.getPubYear()); }
			 */
			sb.append("  GROUP BY author ");
		}
		return sb.toString();
	}

	public String authorForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT  concat(au.first_name,' ', au.last_name) as author,count(DISTINCT art.article_id) as authorCount ");
		sb.append(" FROM author au ");
		sb.append("  JOIN map_article_author maa ON maa.author_id = au.author_id ");
		sb.append("  JOIN article art   ON  maa.article_id = art.article_id ");
		sb.append(" JOIN issue iss ON(art.issue_id = iss.issue_id) ");
		sb.append(" JOIN volume vol ON (iss.volume_id = vol.volume_id) ");
		sb.append("  JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				"  JOIN ref_article_status ref ON ( art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN journal j ON ( art.journal_id = j.journal_id) ");
		sb.append("  LEFT JOIN journal_settings js1 ON ( j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(
				"  JOIN map_offer_journal moj ON ( moj.journal_id = j.journal_id ) JOIN subscription s ON ( moj.subscription_id= s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}
		sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name =? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) ");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) ");
			paramList.add(subscribedContent.getSpeciality());
		}

		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND  mus.user_id  = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND  mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND concat(au.first_name,' ',au.last_name) = ? ");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  GROUP BY author ");
		return sb.toString();
	}

	public String typeForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   book_type as type, count(DISTINCT b.book_id) as typeCount  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		// sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type
		// = '" + Constants.INFO_TYPE_BOOK + "') ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id   ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		/*
		 * TO ENABLE "VIDEOATLAS" FOR ALL INSTITUTE else { if
		 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
		 * toString())) { sb.append("	AND ( b.content_type ='" +
		 * Constants.INFO_TYPE_BOOK + "'  ) "); }else if
		 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
		 * toString())) { sb.append("	AND ( b.content_type ='" +
		 * Constants.INFO_TYPE_BOOK + "'  ) "); }else if
		 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
		 * toString())) { sb.append("	AND ( b.content_type ='" +
		 * Constants.INFO_TYPE_BOOK + "'  ) "); }else if
		 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
		 * toString())) { sb.append("	AND ( b.content_type ='" +
		 * Constants.INFO_TYPE_BOOK + "'  ) "); }else if
		 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
		 * toString())) { sb.append("	AND ( b.content_type ='" +
		 * Constants.INFO_TYPE_BOOK + "'  ) "); }else if
		 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
		 * toString())) { sb.append("	AND ( b.content_type ='" +
		 * Constants.INFO_TYPE_BOOK + "'  ) "); }
		 */
		else {
			sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by book_type ");
		return sb.toString();
	}

	public String typeForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT Distinct  book_type as type, count(b.book_id) as typeCount  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		// sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type
		// = '" + Constants.INFO_TYPE_BOOK + "') ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("	AND b.publishing_year = ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'  group by book_type ");

		return sb.toString();
	}

	public String typeForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append("  SELECT DISTINCT stype, sum(typeCount) as typeCount FROM ( ");

		sb.append(" SELECT Distinct  b.book_type as stype, count(b.book_id) as typeCount  ");
		sb.append(" FROM chapter ch  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ");
		}
		sb.append(
				" ON (ch.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER + "')   ");
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		sb.append(" JOIN book b ON (ch.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN mip.license_end_date   IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END   AND ch.display_status =  '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  group by  b.book_type");
		sb.append(" UNION ");
		sb.append(" SELECT  b.book_type AS stype, count(DISTINCT  chp.chapter_id) as typeCount  ");
		sb.append(" FROM  chapter chp  ");
		sb.append(" JOIN book b ON (chp.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase uapx ");
		} else {
			sb.append(" JOIN  map_institution_purchase uapx ");
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_VIDEOATLAS
					+ "')");
		} else {
			sb.append(" ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_BOOK
					+ "')");
		}
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbaa ON (mbaa.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN uapx.license_end_date   IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END   AND b.display_status =  '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append("  AND uapx.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}

		sb.append(" group by  b.book_type");

		sb.append(" ) as stype GROUP BY stype");
		return sb.toString();
	}

	public String typeForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  b.book_type as type  , count(Distinct v.video_id) as subCount ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM  user_artifact_purchase mip ");
		} else {
			sb.append(" FROM  map_institution_purchase mip ");
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN map_book_video mbv ON mbv.book_id =b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id  = rat.access_type_id");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id   ");
			sb.append(" AND tx.subject_name = ?");
			sb.append(" ) ");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND  CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				/*
				 * TO ENABLE "VIDEOATLAS" FOR ALL INSTITUTE
				 * 
				 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); } else {
				 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }
				 */
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' ) ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} else {
			if (subscribedContent.getUserId() != null
					&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" GROUP BY type");
		/*
		 * sb.append(" UNION "); sb.
		 * append(" SELECT px.subject_name as subject_name  , count(v.video_id) as subCount "
		 * ); sb.
		 * append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) "
		 * ); sb.
		 * append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) "
		 * );
		 * 
		 * if (subscribedContent.getUserId() != null) { sb.
		 * append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) "
		 * ); sb.
		 * append(" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) "
		 * ); } else { sb.
		 * append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) "
		 * ); }
		 * sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
		 * sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) "); sb.
		 * append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'overview' ) "
		 * ); sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		 * sb.
		 * append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id "
		 * ); sb.
		 * append(" JOIN map_journal_taxonomy mjt  ON ( j.journal_id = mjt.journal_id  ) "
		 * );
		 * sb.append(" JOIN taxonomy px ON  (mjt.parent_taxonomy_id= px.taxonomy_id ");
		 * if (subscribedContent.getSpeciality() != null) {
		 * sb.append("  AND px.subject_name= ? ");
		 * paramList.add(subscribedContent.getSpeciality()); } sb.append(" ) "); if
		 * (subscribedContent.getSubject() != null) { sb.
		 * append(" JOIN  map_journal_taxonomy mjtt ON ( j.journal_id = mjtt.journal_id  )"
		 * ); sb.
		 * append(" JOIN taxonomy tx ON (mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )"
		 * ); paramList.add(subscribedContent.getSubject()); } if
		 * (subscribedContent.getAuthor() != null) { sb.
		 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
		 * ); sb.
		 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
		 * ); sb.
		 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
		 * ); sb.
		 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
		 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
		 * paramList.add(subscribedContent.getAuthor()); } if
		 * (subscribedContent.getDocumentType() != null) {
		 * sb.append("	AND j.pub_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); } if
		 * (subscribedContent.getUserId() != null) {
		 * sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND "); sb.
		 * append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END "
		 * ); sb.append(" AND mus.user_id = ? ");
		 * paramList.add(subscribedContent.getUserId()); } else {
		 * sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND "
		 * ); sb.
		 * append(" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END "
		 * ); sb.append(" AND mus.site_id = ? ");
		 * paramList.add(subscribedContent.getInstituteId()); }
		 * sb.append(" AND p.publisher_code = ?  AND v.display_status = '" +
		 * Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
		 * paramList.add(subscribedContent.getPublisherCode());
		 * sb.append(" GROUP BY subject_name ");
		 */
		return sb.toString();
	}

	public String yearForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   publishing_year as Jyear, count( DISTINCT b.book_id) as yearCount ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		// sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type
		// = '" + Constants.INFO_TYPE_BOOK + "') ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}

		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		/*
		 * if (subscribedContent.getSpeciality() != null) {
		 * sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
		 * sb.
		 * append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )"
		 * ); paramList.add(subscribedContent.getSpeciality()); }
		 */
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt  ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		} /*
			 * else { if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); }else if
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
			 * toString())) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); }
			 */
		else {
			sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}

		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}

		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by publishing_year ");
		return sb.toString();
	}

	public String yearForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT vol.year  as Jyear  , count(Distinct(vol.year)) as yearCount ");

		sb.append("  FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
		}
		sb.append(" JOIN journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id   ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id ");
			sb.append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) =? )");
			sb.append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id ");
			sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  ");
		sb.append(
				" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) ");
		sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
		sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND ");
			sb.append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND ");
			sb.append(
					" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type =?");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND vol.year = ?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' GROUP BY vol.year  ");

		return sb.toString();
	}

	public String yearForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT publishing_year as Jyear, count(b.book_id) as yearCount ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append("	JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "')  ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN mip.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type =?");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'  group by publishing_year ");
		return sb.toString();
	}

	public String yearForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("  SELECT DISTINCT  cyear , sum(yearCount) as yearCount FROM ( ");
		sb.append(" SELECT   b.publishing_year as cyear, count(ch.book_id) as yearCount  ");
		sb.append("  FROM chapter ch   ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ");
		}
		sb.append(
				"  ON (ch.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER + "')   ");
		sb.append("  JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append("  JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		sb.append("  JOIN book b ON (ch.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				"  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN mip.license_end_date   IS NULL THEN 1=1 ");
		sb.append("  ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END  AND ch.display_status =  '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  group by b.publishing_year ");

		sb.append("  UNION ");
		sb.append("  SELECT  b.publishing_year as cyear, count(DISTINCT  chp.chapter_id) as yearCount ");
		sb.append("  FROM  chapter chp  ");
		sb.append("  JOIN book b ON (chp.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase uapx ");
		} else {
			sb.append(" JOIN map_institution_purchase uapx ");
		}
		sb.append("  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_BOOK + "')");
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				"  WHERE DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN uapx.license_end_date   IS NULL THEN 1=1 ");
		sb.append("  ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END  ");
		sb.append("  AND b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append("  AND uapx.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id = ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		// sb.append(" AND uapx.user_id = 13853 ");
		sb.append("  group by b.publishing_year ");
		sb.append(" ) as cyear GROUP BY cyear ");
		return sb.toString();
	}

	public String yearForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  b.publishing_year as Jyear, count(DISTINCT v.video_id) as yearCount ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM  user_artifact_purchase mip ");
		} else {
			sb.append(" FROM  map_institution_purchase mip ");
		}
		// sb.append(" FROM user_artifact_purchase mip ");

		sb.append(" LEFT JOIN book b ON ( b.book_id = mip.artifact_id AND mip.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN map_book_video mbv ON mbv.book_id = b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id ");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
			sb.append(" JOIN taxonomy tx ON ( mbt.taxonomy_id= tx.taxonomy_id   ");
			sb.append(" AND  tx.subject_name = ? )  ");
			paramList.add(subscribedContent.getSubject());

		}

		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF( mip.license_start_date, CURRENT_DATE()) <= 0 AND     CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year = ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type = ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				/*
				 * TO ENABLE "VIDEOATLAS" FOR ALL INSTITUTE
				 * 
				 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA
				 * .toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else
				 * if(subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); } else {
				 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }
				 * //sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				 */
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ) ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} else {
			if (subscribedContent.getUserId() != null
					&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" GROUP BY Jyear");
		/*
		 * if (subscribedContent.getType() == null) { sb.append(" UNION "); sb.
		 * append(" SELECT vol.year  as Jyear  , count(Distinct(vol.year)) as yearCount "
		 * ); sb.
		 * append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) "
		 * ); sb.
		 * append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) "
		 * );
		 * 
		 * if (subscribedContent.getUserId() != null) { sb.
		 * append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) "
		 * ); sb.
		 * append(" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) "
		 * ); } else { sb.
		 * append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) "
		 * ); }
		 * sb.append(" JOIN map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
		 * sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) "); sb.
		 * append(" JOIN journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'overview' ) "
		 * ); sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		 * sb.
		 * append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id "
		 * ); sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  "); sb.
		 * append(" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) "
		 * ); sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
		 * sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");
		 * 
		 * if (subscribedContent.getSpeciality() != null) { sb.
		 * append(" JOIN map_journal_taxonomy mjt  ON (j.journal_id = mjt.journal_id  ) "
		 * );
		 * sb.append(" JOIN taxonomy px ON  ( mjt.parent_taxonomy_id= px.taxonomy_id ");
		 * sb.append("  AND px.subject_name= ? ) ");
		 * paramList.add(subscribedContent.getSpeciality()); }
		 * 
		 * if (subscribedContent.getSubject() != null) { sb.
		 * append(" JOIN  map_journal_taxonomy mjtt ON (j.journal_id = mjtt.journal_id  )"
		 * ); sb.
		 * append(" JOIN taxonomy tx ON ( mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )"
		 * ); paramList.add(subscribedContent.getSubject()); } if
		 * (subscribedContent.getAuthor() != null) { sb.
		 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
		 * ); sb.
		 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
		 * ); sb.
		 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
		 * ); sb.
		 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
		 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
		 * paramList.add(subscribedContent.getAuthor()); }
		 * 
		 * if (subscribedContent.getUserId() != null) {
		 * sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND "); sb.
		 * append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END "
		 * ); sb.append(" AND mus.user_id = ? ");
		 * paramList.add(subscribedContent.getUserId()); } else {
		 * sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND "
		 * ); sb.
		 * append(" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END "
		 * ); sb.append(" AND mus.site_id = ? ");
		 * paramList.add(subscribedContent.getInstituteId()); } if
		 * (subscribedContent.getDocumentType() != null) {
		 * sb.append("	AND j.pub_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); }
		 * sb.append(" AND p.publisher_code = ? AND v.display_status = '" +
		 * Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
		 * paramList.add(subscribedContent.getPublisherCode()); if
		 * (subscribedContent.getPubYear() != null) { sb.append(" AND vol.year = ?");
		 * paramList.add(subscribedContent.getPubYear()); }
		 * sb.append("  GROUP BY Jyear "); }
		 */
		return sb.toString();
	}

	public String yearForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT YEAR(art.print_publish_date) as Jyear, count(DISTINCT art.article_id) as yearCount ");
		sb.append(" FROM  article art ");
		sb.append(" JOIN issue iss ON(art.issue_id = iss.issue_id) ");
		sb.append(" JOIN volume vol ON (iss.volume_id = vol.volume_id) ");
		sb.append(" JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id)");
		sb.append(
				"  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN journal j ON (art.journal_id = j.journal_id ) ");
		sb.append("  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(
				"  JOIN map_offer_journal moj ON ( moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append("  JOIN  map_article_taxonomy mjtt ON ( mjtt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mjtt.parent_taxonomy_id= txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND txx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		/*
		 * if (subscribedContent.getSpeciality() != null) { sb.
		 * append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) "
		 * ); sb.
		 * append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) "
		 * ); paramList.add(subscribedContent.getSpeciality()); }
		 */

		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND  mus.user_id  = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND  mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND art.print_publish_date like '%" + subscribedContent.getPubYear() + "%'  ");
		}
		sb.append(" GROUP BY Jyear ");
		// sb.append(" ) as articleCount ");
		return sb.toString();
	}

	public String specialityForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT tx.subject_name , count(DISTINCT b.book_id) as subCount  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM user_artifact_purchase mip ");
		} else {
			sb.append(" FROM map_institution_purchase mip ");
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		// sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type
		// = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name=?");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  ) ");
			sb.append(" JOIN taxonomy txx ON (mbtt.parent_taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=  ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			/*
			 * Add "OR b.content_type ='" +
			 * Constants.INFO_TYPE_VIDEOATLAS" to enable "VideoAtlas" for all institute
			 */

			if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
			} else if (subscribedContent.getUserId() != null
					&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
			} else {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}

		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by subject_name ");
		return sb.toString();
	}

	public String specialityForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT DISTINCT txt.subject_name , count( distinct mjtx.journal_id) as subCount ");
		sb.append(" FROM journal j ");

		sb.append(" JOIN journal_settings bs ON ( j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}

		sb.append(" JOIN  map_journal_taxonomy mjtx  ON ( j.journal_id = mjtx.journal_id  )");
		sb.append(" JOIN  taxonomy txt ON (mjtx.taxonomy_id= txt.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			// sb.append(" AND txt.subject_name=?)");
			sb.append(" AND txt.subject_name=?");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
			sb.append(" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");

		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type =?");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END  ");
			sb.append(" AND mus.user_id =? ");
			paramList.add(subscribedContent.getUserId());

		} else {
			sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(
					"  CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.site_id =? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
		}
		sb.append(" AND  mus.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" AND j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by subject_name ");
		return sb.toString();
	}

	public String specialityForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  tx.subject_name , count(DISTINCT b.book_id) as subCount FROM ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" user_artifact_purchase mip ");
		} else {
			sb.append(" map_institution_purchase mip ");
		}
		// sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type
		// = '" + Constants.INFO_TYPE_BOOK + "') ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p   ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name=?");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  ) ");
			sb.append(" JOIN taxonomy txx ON (mbtt.parent_taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		/*
		 * if(subscribedContent.getSubject()!=null) {
		 * sb.append(" JOIN map_book_taxonomy mbtx  ON (b.book_id = mbtx.book_id)"); sb.
		 * append(" JOIN taxonomy px ON (mbtx.taxonomy_id = px.taxonomy_id AND px.subject_name = '"
		 * +subscribedContent.getSubject()+"')"); }
		 */
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append(" AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by subject_name ");
		return sb.toString();
	}

	public String specialityForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("  SELECT DISTINCT subject_name, sum(subCount) as subCount FROM ( ");
		sb.append(" SELECT  tx.subject_name as subject_name , count(ch.book_id) as subCount  ");
		sb.append(" FROM chapter ch   ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN  map_institution_purchase mip ");
		}
		sb.append(" ON (ch.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER + "')");
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		sb.append(" JOIN book b ON (ch.book_id = b.book_id)");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append("  JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append("  JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append("  ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				"  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN mip.license_end_date   IS NULL THEN 1=1 ");
		sb.append("  ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  GROUP BY subject_name");
		sb.append("  UNION ");
		sb.append("  SELECT  tx.subject_name  as subject_name, count(chp.book_id) as subCount ");
		sb.append("  FROM  chapter chp  ");
		sb.append("  JOIN book b ON (chp.book_id = b.book_id) ");
		// sb.append(" JOIN user_artifact_purchase uapx ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase uapx ");
		} else {
			sb.append(" JOIN  map_institution_purchase uapx ");
		}
		// sb.append(" ON (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" +
		// Constants.INFO_TYPE_BOOK + "')");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append("  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')");
		} else {
			sb.append("  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_BOOK
					+ "')");
		}
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		sb.append("  JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append("  JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append("  ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				"  WHERE DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN uapx.license_end_date   IS NULL THEN 1=1 ");
		sb.append("  ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END  ");
		sb.append("  AND uapx.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  GROUP BY subject_name ");
		sb.append(" ) as subject_name GROUP BY subject_name");
		return sb.toString();
	}

	public String specialityForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  tx.subject_name as subject_name  , count(DISTINCT v.video_id) as subCount ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM  user_artifact_purchase mip ");
		} else {
			sb.append(" FROM  map_institution_purchase mip ");
		}
		// sb.append(" FROM user_artifact_purchase mip ");

		// sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND
		// mip.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else {
			sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  map_book_video mbv ON mbv.book_id =b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.taxonomy_id= tx.taxonomy_id   ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND     CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				/*
				 * TO ENABLE "VIDEOATLAS" FOR ALL INSTITUTE
				 * 
				 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); } else {
				 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }
				 */} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
						|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} else {
			if (subscribedContent.getUserId() != null
					&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" GROUP BY subject_name");
		if (subscribedContent.getType() == null && (subscribedContent.getPubYear() == null
				&& !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
				|| subscribedContent.getPubYear() == null
						&& !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						&& !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						&& !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						&& !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()))) {
			sb.append(" UNION ");
			sb.append(" SELECT px.subject_name as subject_name  , count( distinct v.video_id) as subCount ");
			sb.append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

			if (subscribedContent.getUserId() != null) {
				sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) ");
				sb.append(
						" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
			} else {
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			}
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			sb.append(" JOIN map_journal_taxonomy mjt  ON ( j.journal_id = mjt.journal_id  ) ");
			sb.append(" JOIN taxonomy px ON  (mjt.taxonomy_id= px.taxonomy_id ");
			if (subscribedContent.getSubject() != null) {
				sb.append("  AND px.subject_name= ? ");
				paramList.add(subscribedContent.getSubject());
			}
			sb.append(" ) ");
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjtt ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjtt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSpeciality());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");
			}
			/*
			 * if (subscribedContent.getDocumentType() != null) {
			 * sb.append("	AND j.pub_type = ? ");
			 * paramList.add(subscribedContent.getDocumentType()); }
			 */
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(" AND  j.pub_type ='" + Constants.INFO_TYPE_VIDEO + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append(" AND  j.pub_type ='" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else {
					sb.append(" AND  j.pub_type=? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.user_id = ? ");
				paramList.add(subscribedContent.getUserId());
			} else {
				sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.site_id = ? ");
				paramList.add(subscribedContent.getInstituteId());
			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
			sb.append(" AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND mus.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			paramList.add(subscribedContent.getPublisherCode());
			sb.append(" GROUP BY subject_name ");
		}
		return sb.toString();
	}

	public String specialityForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT tx.subject_name,  count( DISTINCT art.article_id) as subCount ");
		sb.append("  FROM article art  JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				"  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = 'Live') ");
		sb.append("  JOIN journal j ON (art.journal_id = j.journal_id) ");
		sb.append(
				"  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='overview') ");
		sb.append(
				"  JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}
		sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name= ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) ");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) ");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND  mus.user_id  = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND  mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  Group by  subject_name ");
		return sb.toString();
	}

	public String subjectForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT  tx.subject_name , count(DISTINCT b.book_id) as subCount FROM  ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" user_artifact_purchase mip ");
		} else {
			sb.append(" map_institution_purchase mip ");
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			if (subscribedContent.getUserId() != null
					&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "') ");
			} else {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' OR b.content_type ='"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" group by subject_name ");
		return sb.toString();
	}

	public String subjectForVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT  tx.subject_name , count(DISTINCT b.book_id) as subCount FROM  ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" user_artifact_purchase mip ");
		} else {
			sb.append(" map_institution_purchase mip ");
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_VIDEOATLAS + "'");
		}
		sb.append(" group by subject_name ");
		return sb.toString();
	}

	public String subjectForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT tx.subject_name , count( distinct tx.taxonomy_id) as subCount  ");
		/*
		 * if (subscribedContent.getUserId() != null) {
		 * sb.append(" user_artifact_purchase mip "); } else {
		 * sb.append(" map_institution_purchase mip "); }
		 */
		sb.append(" FROM journal j ");

		sb.append(" JOIN journal_settings bs ON ( j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}
		sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.parent_taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjtx ON ( j.journal_id = mjtx.journal_id  )");
			sb.append(" JOIN taxonomy txx ON (mjtx.taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			/*
			 * sb.
			 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
			 * ); sb.
			 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) =? )"
			 * ); sb.
			 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
			 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			 */
			sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
			sb.append(" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");

			/* paramList.add(subscribedContent.getAuthor()); */
		}
		/*
		 * sb.
		 * append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   "
		 * ); sb.
		 * append(" CASE WHEN mip.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END  "
		 * );
		 */
		/*
		 * if (subscribedContent.getUserId() != null) {
		 * sb.append(" AND mip.user_id = ? ");
		 * paramList.add(subscribedContent.getUserId()); } else {
		 * sb.append(" AND mip.institute_id = ? ");
		 * paramList.add(subscribedContent.getInstituteId()); }
		 */
		if (subscribedContent.getUserId() != null) {
			sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END  ");
			sb.append(" AND mus.user_id =? ");
			paramList.add(subscribedContent.getUserId());

		} else {
			sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND  ");
			sb.append(
					"  CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
			sb.append(" AND mus.site_id =? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append("  AND j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" AND  mus.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
		}
		sb.append("	group by subject_name  ");
		return sb.toString();
	}

	public String subjectForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT Distinct tx.subject_name , count( Distinct b.book_id ) as subCount FROM ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" user_artifact_purchase mip ");
		} else {
			sb.append(" map_institution_purchase mip ");
		}
		// sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type
		// = '" + Constants.INFO_TYPE_BOOK + "')");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p   ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ?");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ?");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by subject_name ");

		return sb.toString();
	}

	public String subjectForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("  SELECT DISTINCT subject_name, sum(subCount) as subCount FROM ( ");
		sb.append(" SELECT   tx.subject_name , count( ch.chapter_id) as subCount ");
		sb.append(" FROM chapter ch  ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase mip ");
		} else {
			sb.append(" JOIN  map_institution_purchase mip ");
		}
		// sb.append(" JOIN user_artifact_purchase mip ");
		sb.append("  ON (ch.book_id = mip.artifact_id AND mip.artifact_type = '" + Constants.INFO_TYPE_CHAPTER + "') ");
		sb.append("  JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append("  JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN book b ON (ch.book_id = b.book_id) ");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append("  JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append("  JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append("  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0   ");
		sb.append(
				"  AND CASE WHEN mip.license_end_date   IS NULL THEN 1=1   ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id  = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		/*
		 * if (subscribedContent.getDocumentType() != null) {
		 * sb.append("	AND b.content_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  group by subject_name");
		sb.append("  UNION   ");
		sb.append("  SELECT DISTINCT tx.subject_name as subject_name , count(  DISTINCT chp.chapter_id ) as subCount ");
		sb.append("  FROM  chapter chp     JOIN book b ON (chp.book_id = b.book_id)  ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN  user_artifact_purchase uapx  ");
		} else {
			sb.append(" JOIN  map_institution_purchase uapx ");
		}
		// sb.append(" JOIN user_artifact_purchase uapx ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_VIDEOATLAS
					+ "') ");
		} else {
			sb.append("  ON  (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" + Constants.INFO_TYPE_BOOK
					+ "') ");
		}
		// sb.append(" ON (chp.book_id = uapx.artifact_id AND uapx.artifact_type = '" +
		// Constants.INFO_TYPE_BOOK + "') ");
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id    ");
		sb.append("  JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = uapx.user_id ) ");
		}
		sb.append("  JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		/*
		 * sb.
		 * append("  JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id     "
		 * );
		 */
		sb.append("  JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id     ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtx ON ( mbtx.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txs ON ( mbtx.taxonomy_id = txs.taxonomy_id ");
			sb.append(" AND txs.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbax ON (mbax.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author aua ON (aua.author_id = mbax.author_id AND concat(aua.first_name,' ',aua.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				"  WHERE DATEDIFF(uapx.license_start_date, CURRENT_DATE()) <= 0   AND CASE WHEN uapx.license_end_date   IS NULL THEN 1=1   ");
		sb.append("  ELSE DATEDIFF(uapx.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND uapx.user_id  = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND uapx.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
		 * sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "' "); }
		 * else if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
		 * sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' "); }
		 * else { sb.append("	AND b.content_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); } }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");

			paramList.add(subscribedContent.getType());
		}
		sb.append("  AND uapx.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append("  group by subject_name");
		sb.append(" ) as subject_name GROUP BY subject_name");
		return sb.toString();
	}

	public String subjectForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT tx.subject_name as subject_name  , count(DISTINCT v.video_id) as subCount ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" FROM  user_artifact_purchase mip ");
		} else {
			sb.append(" FROM  map_institution_purchase mip ");
		}
		// sb.append(" FROM user_artifact_purchase mip ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else {
			sb.append(" JOIN book b ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		// sb.append(" LEFT JOIN book b ON (b.book_id = mip.artifact_id AND
		// mip.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");

		sb.append(" JOIN  map_book_video mbv ON mbv.book_id =b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id");
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id   ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND     CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ");
		sb.append(" ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
				/*
				 * TO ENABLE "VIDEOATLAS" FOR ALL INSTITUTE CONTENT-TYPE
				 * 
				 * if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }else if
				 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.
				 * toString())) { sb.append(" AND ( b.content_type= '" +
				 * Constants.INFO_TYPE_BOOK + "' ) "); }
				 * 
				 * else { sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK +
				 * "' OR b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); }
				 */
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		} else {
			if (subscribedContent.getUserId() != null
					&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
							|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
				sb.append(" AND ( b.content_type <>'" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			}
		}
		sb.append(" AND  mip.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND  b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" GROUP BY subject_name");
		if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null
				&& (!subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| !subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()))) {
			sb.append(" UNION ALL ");
			sb.append(" SELECT px.subject_name as subject_name  , count( distinct v.video_id) as subCount ");
			sb.append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

			if (subscribedContent.getUserId() != null) {
				sb.append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) ");
				sb.append(
						" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
			} else {
				sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			}
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(
					" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'overview' ) ");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			sb.append(" JOIN map_journal_taxonomy mjt  ON ( j.journal_id = mjt.journal_id  ) ");
			sb.append(" JOIN taxonomy px ON  (mjt.parent_taxonomy_id= px.taxonomy_id ");
			if (subscribedContent.getSpeciality() != null) {
				sb.append("  AND px.subject_name= ? ");
				paramList.add(subscribedContent.getSpeciality());
			}
			sb.append(" ) ");
			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjtt ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");
			}

			if (subscribedContent.getUserId() != null) {
				sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.user_id = ? ");
				paramList.add(subscribedContent.getUserId());
			} else {
				sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND ");
				sb.append(
						" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END ");
				sb.append(" AND mus.site_id = ? ");
				paramList.add(subscribedContent.getInstituteId());
			}
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(" AND  j.pub_type ='" + Constants.INFO_TYPE_VIDEO + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append(" AND  j.pub_type ='" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else {
					sb.append(" AND  j.pub_type=? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
			sb.append(" AND mus.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
			sb.append(" AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			paramList.add(subscribedContent.getPublisherCode());
			sb.append(" GROUP BY subject_name ");
		}
		return sb.toString();
	}

	public String subjectForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT tx.subject_name,  count(DISTINCT art.article_id) as subCount ");
		sb.append(" FROM  article art ");
		sb.append(" JOIN issue iss ON(art.issue_id = iss.issue_id) ");
		sb.append(" JOIN volume vol ON (iss.volume_id = vol.volume_id) ");
		sb.append(" JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id)");
		sb.append(
				"  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN journal j ON (art.journal_id = j.journal_id) ");
		sb.append("  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(
				"  JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
		if (subscribedContent.getUserId() != null) {
			sb.append(
					" JOIN map_user_subscription mus ON (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END)) ");
			sb.append(
					" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) ");
		} else {
			sb.append(
					" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id AND (DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END)) ");
		}
		sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.parent_taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name= ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) ");
			sb.append(" JOIN taxonomy px ON (mjtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) ");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND  mus.user_id  = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND  mus.site_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  Group by  subject_name ");
		return sb.toString();
	}

	@Override
	public List<SubscriptionContent> getCiplaSubscriptionContent(SubscriptionContent subscribedContent, String sortBy) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder();
		if (subscribedContent.getDocumentType() == null) {
			sb.append(filterCiplaBookContent(subscribedContent, paramList, sortBy));
			if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
				sb.append(" UNION  ALL ");
				sb.append(filterCiplaJournalContent(subscribedContent, paramList, sortBy));
			}
			sb.append(" UNION ALL ");
			sb.append(filterCiplaBookSeriesContent(subscribedContent, paramList, sortBy));
			sb.append(" UNION ALL ");
			sb.append(filterCiplaVideoContent(subscribedContent, paramList, sortBy));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaSubscriptionContentArticle(subscribedContent, paramList, sortBy));
			}
			sb.append(" UNION ALL ");
			sb.append(filterCiplaChapterContent(subscribedContent, paramList, sortBy));
			sb.append(" UNION ALL ");
			sb.append(filterCiplaVideoAtlasContent(subscribedContent, paramList, sortBy));
			/*
			 * sb.append(" UNION ALL ");
			 * sb.append(filterCiplaBookCaseContent(subscribedContent, paramList, sortBy));
			 */
			arr = paramList.toArray();
			if (sortBy.equals("titleSort_asc")) {
				sb.append(" ORDER BY title  asc");
			} else if (sortBy.equals("titleSort_desc")) {
				sb.append(" ORDER BY title desc ");

			} else if (sortBy.equals("pubYear_asc")) {
				sb.append(" ORDER BY publishing_year asc ");

			} else if (sortBy.equals("pubYear_desc")) {
				sb.append(" ORDER BY publishing_year desc ");

			} else {
				sb.append(" ORDER BY isbn DESC ");
			}
			if (subscribedContent.getEndCount() != 0) {
				sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
			}

		} else {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(filterCiplaBookContent(subscribedContent, paramList, sortBy));
				if (sortBy.equals("titleSort_asc")) {
					sb.append(" ORDER BY title  asc");
				} else if (sortBy.equals("titleSort_desc")) {
					sb.append(" ORDER BY title desc ");

				} else if (sortBy.equals("pubYear_asc")) {
					sb.append(" ORDER BY publishing_year asc ");

				} else if (sortBy.equals("pubYear_desc")) {
					sb.append(" ORDER BY publishing_year desc ");

				} else {
					sb.append(" ORDER BY isbn DESC ");
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(filterCiplaVideoAtlasContent(subscribedContent, paramList, sortBy));

				if (sortBy.equals("titleSort_asc")) {
					sb.append(" ORDER BY title  asc");
				} else if (sortBy.equals("titleSort_desc")) {
					sb.append(" ORDER BY title desc ");

				} else if (sortBy.equals("pubYear_asc")) {
					sb.append(" ORDER BY publishing_year asc ");

				} else if (sortBy.equals("pubYear_desc")) {
					sb.append(" ORDER BY publishing_year desc ");

				} else {
					sb.append(" ORDER BY isbn DESC ");
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
				// sb.append(filterCiplaVideoContent(subscribedContent, paramList, sortBy));
				/*
				 * if (subscribedContent.getEndCount() != 0) { sb.append(" LIMIT " +
				 * (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				 * }
				 */
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(filterCiplaJournalContent(subscribedContent, paramList, "all"));
				if (sortBy.equals("titleSort_asc")) {
					sb.append(" ORDER BY title  asc");
				} else if (sortBy.equals("titleSort_desc")) {
					sb.append(" ORDER BY title desc ");

				} else if (sortBy.equals("pubYear_asc")) {
					sb.append(" ORDER BY publishing_year asc ");

				} else if (sortBy.equals("pubYear_desc")) {
					sb.append(" ORDER BY publishing_year desc ");

				} else {
					sb.append(" ORDER BY isbn DESC ");
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(filterCiplaBookSeriesContent(subscribedContent, paramList, "all"));
				if (sortBy.equals("titleSort_asc")) {
					sb.append(" ORDER BY title  asc");
				} else if (sortBy.equals("titleSort_desc")) {
					sb.append(" ORDER BY title desc ");

				} else if (sortBy.equals("pubYear_asc")) {
					sb.append(" ORDER BY publishing_year asc ");

				} else if (sortBy.equals("pubYear_desc")) {
					sb.append(" ORDER BY publishing_year desc ");

				} else {
					sb.append(" ORDER BY isbn DESC ");
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(filterCiplaChapterContent(subscribedContent, paramList, "all"));
				if (sortBy.equals("titleSort_asc")) {
					sb.append(" ORDER BY title  asc");
				} else if (sortBy.equals("titleSort_desc")) {
					sb.append(" ORDER BY title desc ");

				} else if (sortBy.equals("pubYear_asc")) {
					sb.append(" ORDER BY publishing_year asc ");

				} else if (sortBy.equals("pubYear_desc")) {
					sb.append(" ORDER BY publishing_year desc ");

				} else {
					sb.append(" ORDER BY isbn DESC ");
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(filterCiplaVideoContent(subscribedContent, paramList, "all"));
				if (sortBy.equals("titleSort_asc")) {
					sb.append(" ORDER BY title  asc");
				} else if (sortBy.equals("titleSort_desc")) {
					sb.append(" ORDER BY title desc ");

				} else if (sortBy.equals("pubYear_asc")) {
					sb.append(" ORDER BY publishing_year asc ");

				} else if (sortBy.equals("pubYear_desc")) {
					sb.append(" ORDER BY publishing_year desc ");

				} else {
					sb.append(" ORDER BY isbn DESC ");
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(ciplaSubscriptionContentArticle(subscribedContent, paramList, "all"));
				if (sortBy.equals("titleSort_asc")) {
					sb.append(" ORDER BY title  asc");
				} else if (sortBy.equals("titleSort_desc")) {
					sb.append(" ORDER BY title desc ");

				} else if (sortBy.equals("pubYear_asc")) {
					sb.append(" ORDER BY publishing_year asc");

				} else if (sortBy.equals("pubYear_desc")) {
					sb.append(" ORDER BY publishing_year desc");

				} else {
					sb.append(" ORDER BY isbn DESC ");
				}
				if (subscribedContent.getEndCount() != 0) {
					sb.append(" LIMIT " + (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				}

			} /*
				 * else if
				 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				 * sb.append(filterCiplaBookCaseContent(subscribedContent, paramList, "all"));
				 * if (sortBy.equals("titleSort_asc")) { sb.append(" ORDER BY title  asc"); }
				 * else if (sortBy.equals("titleSort_desc")) {
				 * sb.append(" ORDER BY title desc ");
				 * 
				 * } else if (sortBy.equals("pubYear_asc")) {
				 * sb.append(" ORDER BY publishing_year asc");
				 * 
				 * } else if (sortBy.equals("pubYear_desc")) {
				 * sb.append(" ORDER BY publishing_year desc");
				 * 
				 * } else { sb.append(" ORDER BY isbn DESC "); } if
				 * (subscribedContent.getEndCount() != 0) { sb.append(" LIMIT " +
				 * (subscribedContent.getStartCount()) + "," + subscribedContent.getEndCount());
				 * } }
				 */
		}
		arr = paramList.toArray();
		List<SubscriptionContent> subscriptionContentList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SubscriptionContent>() {
					@Override
					public SubscriptionContent mapRow(ResultSet rs, int rownumber) throws SQLException {
						SubscriptionContent subscriptionContent = new SubscriptionContent();
						subscriptionContent.setId(rs.getString("id"));
						subscriptionContent.setDocumentTitle(rs.getString("title"));
						subscriptionContent.setDocumentCode(rs.getString("scode"));
						subscriptionContent.setIsbn(rs.getString("isbn"));
						subscriptionContent.setDoi(rs.getString("doi"));
						subscriptionContent.setLogo(rs.getString("logo"));
						subscriptionContent.setEdition(rs.getString("edition"));
						subscriptionContent.setDocumentType(rs.getString("content_type"));
						subscriptionContent.setPubYear(rs.getString("publishing_year"));
						subscriptionContent.setSubject(rs.getString("subject"));
						subscriptionContent.setSpeciality(rs.getString("speciality"));
						subscriptionContent.setType(rs.getString("stype"));
						subscriptionContent.setAuthor(rs.getString("AUTHORS"));
						subscriptionContent.setAccessType(rs.getString("access_type"));
						subscriptionContent.setContentDescription(rs.getString("overview"));
						subscriptionContent.setMainTitle(rs.getString("mainTitle"));
						subscriptionContent.setContentType(rs.getString("cType"));
						return subscriptionContent;
					}
				});

		if (CollectionUtils.isNotEmpty(subscriptionContentList)) {
			return subscriptionContentList;
		}

		return Collections.emptyList();
	}

	public String filterCiplaVideoContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM ( ");
		sb.append(
				" SELECT DISTINCT v.video_id as id , v.title as title,b.book_title as mainTitle,b.content_type as cType ,v.file_name as  scode ,b.isbn as isbn,b.doi as doi,v.thumbnail_name as logo,(SELECT CONCAT('Edition:',' ',b.edition)) as edition, ");
		sb.append(
				" b.content_type as stype,b.publishing_year as publishing_year,'Video' as content_type,rat.access_type as access_type,  v.description as overview, ");

		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND (sc.content_type ='"
						+ Constants.INFO_TYPE_BOOK + "' OR sc.content_type ='" + Constants.INFO_TYPE_VIDEOATLAS
						+ "') ) AS subject,");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_book_taxonomy  mbt on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc on bk.book_id = sc.generic_id inner join speciality spec on  spec.speciality_id=sc.speciality_id");
		sb.append(" where spec.speciality_name= ? AND (sc.content_type ='" + Constants.INFO_TYPE_BOOK
				+ "' OR sc.content_type ='" + Constants.INFO_TYPE_VIDEOATLAS
				+ "') group by tx.subject_name limit 1 ) AS speciality, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (Select GROUP_CONCAT(CONCAT(au.last_name,' ', au.first_name,' ',au.middle_name) ORDER BY mba.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS AUTHORS, ");

		sb.append(
				" (Select GROUP_CONCAT(CONCAT(ed.last_name,' ', ed.first_name,' ',ed.middle_name) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors  ");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors  ");

		sb.append(" FROM  speciality_content sc LEFT JOIN book b ON (sc.generic_id=b.book_id AND  (sc.content_type ='"
				+ Constants.INFO_TYPE_BOOK + "' OR sc.content_type ='" + Constants.INFO_TYPE_VIDEOATLAS
				+ "')) JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(" JOIN  map_book_video mbv ON mbv.book_id =b.book_id ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id) ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id  ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = '" + subscribedContent.getSubject() + "' )");
		}
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			/*
			 * sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			 * sb.
			 * append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			 */
			sb.append(" AND txx.subject_name = '" + subscribedContent.getSpeciality() + "' ");
		}
		sb.append(" ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = '"
					+ subscribedContent.getAuthor() + "' )");
		}

		sb.append(" WHERE p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0  ");
		paramList.add(subscribedContent.getPublisherCode());
		sb.append("  AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}

		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
			sb.append(" UNION ALL ");

			sb.append(
					" SELECT DISTINCT v.video_id as id ,v.title as title ,j.journal_title as mainTitle,j.journal_url as cType ,v.file_name as scode, j.journal_code as isbn,j.doi as doi,v.thumbnail_name as logo, (SELECT CONCAT('Vol:',vol.volume_no,', ', 'Issue:',iss.number,'  ') as edition  ");

			sb.append(
					" FROM volume vol, issue iss, article art, ref_article_status ras WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id  ");
			sb.append(
					" AND art.journal_id = j.journal_id AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('"
							+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
			sb.append(
					" GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no  LIMIT 1) as edition, ");
			sb.append(
					" j.pub_type as stype,'0' as publishing_year,'Video' as content_type,rat.access_type as access_type, v.description as overview, ");

			sb.append(
					" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type ='"
							+ Constants.INFO_TYPE_BOOK + "') AS subject,  ");
			paramList.add(subscribedContent.getCiplaCategorySpeciality());

			sb.append(
					" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_book_taxonomy  mbt ");
			sb.append(
					" on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc ");
			sb.append(
					" on bk.book_id = sc.generic_id inner join speciality spec on spec.speciality_id=sc.speciality_id  ");

			sb.append(" where spec.speciality_name = ? AND sc.content_type ='" + Constants.INFO_TYPE_JOURNAL
					+ "' group by tx.subject_name limit 1) AS speciality, ");

			paramList.add(subscribedContent.getCiplaCategorySpeciality());

			sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society   ");
			sb.append(
					" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = j.journal_id) AS AUTHORS,  ");

			sb.append(
					" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");
			sb.append(
					" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = j.journal_id ");
			sb.append(" AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id");
			sb.append("	AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '"
					+ Constants.EDITOR_IN_CHIEF + "') AS editors ");

			sb.append(
					" FROM  speciality_content sc LEFT JOIN journal j ON (sc.generic_id=j.journal_id AND sc.content_type = '"
							+ Constants.INFO_TYPE_JOURNAL
							+ "') JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
			paramList.add(subscribedContent.getCiplaCategorySpeciality());
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id  ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id)  ");
			sb.append(" JOIN publisher p ON  ( j.publisher_id = p.publisher_id ) ");
			sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id  ");
			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name=? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name=? )");
				paramList.add(subscribedContent.getSpeciality());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) =? )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");

			}
			sb.append(" WHERE p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			sb.append(" AND  j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			paramList.add(subscribedContent.getPublisherCode());
			/*
			 * if (subscribedContent.getDocumentType() != null) {
			 * sb.append("	AND  j.pub_type = ? ");
			 * paramList.add(subscribedContent.getDocumentType()); }
			 */
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append(" AND ( j.pub_type= '" + Constants.INFO_TYPE_JOURNAL + "'  ) ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(" AND j.pub_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
				} else {
					sb.append(" AND  j.pub_type= ? ");
					paramList.add(subscribedContent.getDocumentType());
				}

			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
		}

		sb.append(" ) as video  ");
		return sb.toString();

	}

	public String filterCiplaBookContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT  DISTINCT b.book_id as id,book_title as title,'' as mainTitle,'' as cType ,b.isbn as  scode,isbn as isbn,doi as doi ,book_logo as logo, ");
		sb.append(
				" concat('Edition :',' ',edition) as edition,book_type as stype,publishing_year ,sc.content_type as content_type, rat.access_type as access_type,bs.setting_value as overview,");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE");
		sb.append(" spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type ='"
				+ Constants.INFO_TYPE_BOOK + "') AS subject,");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(
				" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_book_taxonomy  mbt");
		sb.append(
				" on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc ");
		sb.append(" on bk.book_id = sc.generic_id inner join speciality spec on  spec.speciality_id=sc.speciality_id");
		sb.append(" where spec.speciality_name= ? AND sc.content_type ='" + Constants.INFO_TYPE_BOOK
				+ "' group by tx.subject_name limit 1) AS speciality, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author  ");
		sb.append(
				" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS AUTHORS,");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')) ");
		}
		// sb.append(" FROM speciality_content sc JOIN book b ON
		// (sc.generic_id=b.book_id AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
		// + "')) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mbaa ON (mbaa.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}
		/*
		 * sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS +
		 * "'  ");
		 */
		return sb.toString();
	}

	public String filterCiplaVideoAtlasContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT  DISTINCT b.book_id as id,book_title as title,b.book_title as mainTitle,'' as cType ,b.isbn as  scode,isbn as isbn,doi as doi ,book_logo as logo, ");
		sb.append(
				" concat('Edition :',' ',edition) as edition,book_type as stype,publishing_year ,b.content_type as content_type, rat.access_type as access_type,bs.setting_value as overview,");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE");
		sb.append(" spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type ='"
				+ Constants.INFO_TYPE_BOOK + "') AS subject,");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(
				" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_book_taxonomy  mbt");
		sb.append(
				" on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc ");
		sb.append(" on bk.book_id = sc.generic_id inner join speciality spec on  spec.speciality_id=sc.speciality_id");
		sb.append(" where spec.speciality_name= ? AND sc.content_type ='" + Constants.INFO_TYPE_BOOK
				+ "' group by tx.subject_name limit 1) AS speciality, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author  ");
		sb.append(
				" FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS AUTHORS,");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");

		/*
		 * if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
		 * sb.
		 * append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_VIDEOATLAS + "') "); } else if
		 * (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) { sb.
		 * append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "') "); } else { sb.
		 * append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_VIDEOATLAS + "') "); }
		 */
		sb.append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
				+ Constants.INFO_TYPE_VIDEOATLAS + "' OR sc.content_type = '" + Constants.INFO_TYPE_BOOK + "') ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mbaa ON (mbaa.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear().trim());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}
		/*
		 * sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS +
		 * "'  ");
		 */
		return sb.toString();
	}

	public String filterCiplaJournalContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT DISTINCT j.journal_id as id,  j.journal_title  as title,'' as mainTitle,j.journal_code as cType ,j.journal_url as scode,j.journal_code as isbn ,doi as doi,");
		sb.append(" journal_logo as logo, (SELECT CONCAT('Vol:',vol.volume_no,', ', 'Issue:',iss.number) as edition ");

		sb.append(" FROM volume vol, issue iss, article art, ref_article_status ras");

		sb.append(
				" WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id AND art.journal_id = j.journal_id AND ");
		sb.append(" ras.article_status_id = art.article_status_id AND ras.article_status_name IN ("
				+ getPublishStatusByEnvironment() + ") ");

		sb.append(
				" GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no  LIMIT 1) as edition,");

		sb.append(
				" pub_type as stype,'0' as publishing_year ,pub_type as content_type,rat.access_type as access_type,bs.setting_value as overview,");

		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc");
		sb.append("  WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type ='"
				+ Constants.INFO_TYPE_JOURNAL + "') AS subject,");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (SELECT GROUP_CONCAT(distinct px.subject_name SEPARATOR ',') AS subject FROM taxonomy px inner join map_journal_taxonomy  mbt ");
		sb.append(
				" on px.taxonomy_id=mbt.parent_taxonomy_id inner join journal j on j.journal_id=mbt.journal_id join speciality_content sc ");
		sb.append(
				" on j.journal_id = sc.generic_id inner join speciality spec on  spec.speciality_id = sc.speciality_id ");
		sb.append(" where spec.speciality_name= ? AND sc.content_type ='" + Constants.INFO_TYPE_JOURNAL
				+ "' group by px.subject_name limit 1) AS speciality,");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society ");
		sb.append(
				" FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = j.journal_id) AS AUTHORS,");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");

		sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret");
		sb.append(
				" WHERE mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id ");
		sb.append(
				" AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '"
						+ Constants.EDITOR_IN_CHIEF + "') AS editors ");

		sb.append(" FROM  speciality_content sc JOIN journal j ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.INFO_TYPE_JOURNAL + "' ) JOIN");
		sb.append(" speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id ) ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjtt ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy txx ON (mjtt.parent_taxonomy_id= txx.taxonomy_id AND txx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id ");
			sb.append(" JOIN  map_journal_editor mjee ON  mjet.journal_editor_type_id = mjee.journal_editor_type_id ");
			sb.append(" JOIN editor e ON (mjee.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ? )");
			sb.append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id ");
			sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" WHERE j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		return sb.toString();
	}

	public String filterCiplaBookSeriesContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT  DISTINCT b.book_id as id,b.book_title as title,'' as mainTitle,'' as cType ,b.isbn as  scode,  b.isbn as isbn, b.doi as doi , b.book_logo as logo, concat('Edition :',' ',b.edition) as edition, b.book_type as stype , b.publishing_year ,'BookSeries' as content_type,rat.access_type as access_type,bs.setting_value as overview, ");

		sb.append(
				"  (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type = '"
						+ Constants.INFO_TYPE_BOOK + "') AS subject, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_book_taxonomy  mbt on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc on bk.book_id = sc.generic_id inner join speciality spec on  spec.speciality_id=sc.speciality_id where spec.speciality_name= ? AND sc.content_type = '"
						+ Constants.INFO_TYPE_BOOK + "' group by tx.subject_name limit 1 ) AS speciality, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mba.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				"  FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS authors, ");

		sb.append(
				"  (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				"  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");

		sb.append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_BOOK
				+ "') JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append("  JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append("  JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "')");
		sb.append(
				"  AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append("  WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id )");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtx ON ( mbtx.book_id = b.book_id )");
			sb.append(" JOIN taxonomy txx ON ( mbtx.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append("  WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type = ? ");
				paramList.add(Constants.INFO_TYPE_BOOK);
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		return sb.toString();
	}

	public String filterCiplaChapterContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM ( ");
		sb.append(
				"  SELECT DISTINCT ch.chapter_id as id,CONCAT(ch.chapter_no ,' ' ,ch.chapter_title) as title,b.book_title as mainTitle,'' as cType ,ch.chapter_file_name  as scode ,b.isbn as isbn,ch.doi as doi, ");
		sb.append(
				"  b.book_logo as logo,concat('Edition :',' ',b.edition) as edition,b.book_type  as stype,b.publishing_year as publishing_year, ");
		sb.append(" 'Chapter' as content_type,rat.access_type as access_type,bs.setting_value as overview, ");

		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type = '"
						+ Constants.INFO_TYPE_CHAPTER + "') AS subject, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx  inner join  map_book_taxonomy  mbt on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc on bk.book_id = sc.generic_id inner join speciality spec on  spec.speciality_id=sc.speciality_id where spec.speciality_name= ? AND sc.content_type = '"
						+ Constants.INFO_TYPE_CHAPTER + "' group by tx.subject_name  LIMIT 1 ) AS speciality,  ");

		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mca.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				" FROM map_chapter_author mca, author au WHERE au.author_id = mca.author_id AND mca.chapter_id = ch.chapter_id) AS authors , ");

		sb.append(
				" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				"  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors   ");

		sb.append(
				" FROM  speciality_content sc JOIN chapter ch ON (sc.generic_id=ch.chapter_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_CHAPTER
						+ "') JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN book b ON (ch.book_id = b.book_id) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtx ON ( mbtx.book_id = b.book_id )");
			sb.append(" JOIN taxonomy txx ON ( mbtx.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" WHERE ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year= ?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}

		sb.append(" UNION ");
		sb.append(
				" select DISTINCT  chp.chapter_id as id,CONCAT(chp.chapter_no ,' ' ,chp.chapter_title) as title ,bk.book_title as mainTitle,'' as cType ,chp.chapter_file_name as scode ,bk.isbn as isbn,chp.doi as doi, ");
		sb.append(
				" bk.book_logo as logo,concat('Edition :',' ',bk.edition) as edition,bk.book_type as stype,bk.publishing_year as publishing_year, ");
		sb.append(" 'Chapter' as content_type,rat.access_type as access_type,bs.setting_value as overview , ");

		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc ");
		sb.append(" WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type ='"
				+ Constants.INFO_TYPE_BOOK + "') AS subject, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_book_taxonomy ");
		sb.append(
				" mbt on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc on bk.book_id = sc.generic_id ");
		sb.append(" inner join speciality spec on  spec.speciality_id=sc.speciality_id where spec.speciality_name= ? ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
				+ "' group by tx.subject_name limit 1 ) AS speciality, ");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) ORDER BY mcar.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				" FROM map_chapter_author mcar, author au WHERE au.author_id = mcar.author_id AND mcar.chapter_id = chp.chapter_id ");
		sb.append("  ) AS authors , ");

		sb.append(
				" (Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) ORDER BY mbe.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = bk.book_id) AS editors   ");
		sb.append(" FROM speciality_content sc  ");

		sb.append(" JOIN chapter chp ON  (sc.generic_id= chp.book_id AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book bk ON (chp.book_id = bk.book_id) ");

		sb.append(" JOIN ref_access_type rat ON chp.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtx ON ( mbtx.book_id = bk.book_id )");
			sb.append(" JOIN taxonomy txx ON ( mbtx.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbaa ON (mbaa.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" JOIN book_settings bs ON (bk.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");

		sb.append(" WHERE  chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append(" AND  bk.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}

		sb.append(" ) ");
		sb.append(" as chapters  ");
		return sb.toString();
	}

	public String ciplaSubscriptionContentArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM ( ");
		sb.append(
				" SELECT DISTINCT art.article_id as id ,  art.title as title,j.journal_title as mainTitle,j.journal_url as cType ,j.journal_code as scode,  j.journal_code as isbn ,art.article_doi as doi, ");
		sb.append(" j.journal_id as logo, ");
		sb.append(
				" (SELECT CONCAT('Vol:',vol.volume_no,', ', 'Issue:',iss.number,'  ', '(',vol.year,')') as edition  ");
		sb.append(" FROM article art, ref_article_status ras ");
		sb.append(
				" WHERE art.journal_id = j.journal_id AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('"
						+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(
				" GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no  LIMIT 1) as edition, ");
		sb.append(
				" j.pub_type as stype,art.print_publish_date as publishing_year ,'Article' as content_type,rat.access_type as access_type, ");
		sb.append(" art.abstract as overview,  ");

		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type = '"
						+ Constants.INFO_TYPE_JOURNAL + "') AS subject,  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				"  (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_article_taxonomy  mat   ");
		sb.append(
				" on tx.taxonomy_id=mat.parent_taxonomy_id inner join article ak on ak.article_id=mat.article_id join speciality_content sc on  ");
		sb.append(
				" ak.article_id = sc.generic_id inner join speciality spec on  spec.speciality_id=sc.speciality_id where spec.speciality_name= ? AND sc.content_type = '"
						+ Constants.INFO_TYPE_JOURNAL + "'  group by tx.subject_name limit 1 ) AS speciality, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name))))  ORDER BY maa.seq_no SEPARATOR ', ') AS author ");
		sb.append(
				" FROM  map_article_author maa ,author au   WHERE maa.author_id = au.author_id AND maa.article_id = art.article_id) AS AUTHORS, ");

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) ORDER BY mje.seq_no SEPARATOR ', ') AS editors ");
		sb.append(
				" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = j.journal_id  ");
		sb.append(
				" AND mjet.journal_editor_type_id = mje.journal_editor_type_id  AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id  ");
		sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		sb.append(" FROM article art  ");
		sb.append(" JOIN issue iss ON(art.issue_id = iss.issue_id) ");
		sb.append(" JOIN volume vol ON (iss.volume_id = vol.volume_id) ");
		sb.append(" JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				" JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN journal j ON (art.journal_id = j.journal_id) ");
		sb.append(" LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) ");
		sb.append(" JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

		sb.append(" JOIN speciality_content sc  ON sc.generic_id=j.journal_id AND sc.content_type = '"
				+ Constants.ALERT_TYPE_JOURNAL + "' ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		if (subscribedContent.getSubject() != null) {
			sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id) ");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_article_taxonomy mbt ON ( mbt.article_id = art.article_id) ");
			sb.append(" JOIN taxonomy txx ON ( mbt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON (mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append(" WHERE art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = ?");
				paramList.add(Constants.INFO_TYPE_JOURNAL);
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type =? ");
				paramList.add(Constants.INFO_TYPE_ARTICLE);
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		sb.append(" ORDER BY art.article_doi DESC ) as article ");
		return sb.toString();
	}

	@Override
	public int getCiplaSubscriptionContentCount(SubscriptionContent subscribedContent) {

		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT count(1) from ( ");
		if (subscribedContent.getDocumentType() == null) {
			sb.append(filterCiplaBookContent(subscribedContent, paramList, "all"));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(filterCiplaJournalContent(subscribedContent, paramList, "all"));
			}
			sb.append(" UNION ALL ");
			sb.append(filterCiplaBookSeriesContent(subscribedContent, paramList, "all"));
			sb.append(" UNION ALL ");
			sb.append(filterCiplaVideoContent(subscribedContent, paramList, "all"));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaSubscriptionContentArticle(subscribedContent, paramList, "all"));
			}
			sb.append(" UNION ALL ");
			sb.append(filterCiplaChapterContent(subscribedContent, paramList, "all"));

			sb.append(" UNION ALL ");
			sb.append(filterCiplaVideoAtlasContent(subscribedContent, paramList, "all"));
			/*
			 * sb.append(" UNION ALL ");
			 * sb.append(filterCiplaBookCaseContent(subscribedContent, paramList, "all"));
			 */

		} else {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(filterCiplaBookContent(subscribedContent, paramList, "all"));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(filterCiplaVideoAtlasContent(subscribedContent, paramList, "all"));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(filterCiplaJournalContent(subscribedContent, paramList, "all"));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(filterCiplaBookSeriesContent(subscribedContent, paramList, "all"));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(filterCiplaChapterContent(subscribedContent, paramList, "all"));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(filterCiplaVideoContent(subscribedContent, paramList, "all"));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(ciplaSubscriptionContentArticle(subscribedContent, paramList, "all"));
			} /*
				 * else if
				 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				 * sb.append(filterCiplaBookCaseContent(subscribedContent, paramList, "all")); }
				 */
		}
		sb.append(" ) as subscriptionCount  ");
		arr = paramList.toArray();
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arr);
		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;

	}

	@Override
	public List<SearchResultFacet> getCiplaDocumentFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT *FROM ( ");
		if (subscribedContent.getDocumentType() == null) {
			sb.append(ciplaDocumentTypeWithBook(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaDocumentTypeWithJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaDocumentTypeWithBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaDocumentTypeWithChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaDocumentTypeWithVideo(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaDocumentTypeWithArticle(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaDocumentTypeWithVideoAtlas(subscribedContent, paramList));
			/*
			 * sb.append(" UNION ALL ");
			 * sb.append(ciplaDocumentTypeWithBookCase(subscribedContent, paramList));
			 */
		} else {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(ciplaDocumentTypeWithBook(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(ciplaDocumentTypeWithBookSeries(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(ciplaDocumentTypeWithChapter(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(ciplaDocumentTypeWithVideo(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
					sb.append(ciplaDocumentTypeWithJournal(subscribedContent, paramList));
				}
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(ciplaDocumentTypeWithVideoAtlas(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(ciplaDocumentTypeWithArticle(subscribedContent, paramList));
			}

		}
		sb.append(" ) as SubscriptionContentFacet order by subValue asc");
		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("subValue"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	public String ciplaDocumentTypeWithBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT count(1) as subCount, '" + Constants.INFO_TYPE_BOOK
				+ "' as subValue from ( SELECT DISTINCT  b.book_id as id ");
		sb.append(" FROM  speciality_content sc  ");
		sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
				+ "')  ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt  ON (b.book_id = mbt.book_id)");
			sb.append(" JOIN taxonomy px ON (mbt.taxonomy_id = px.taxonomy_id AND px.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// paramList.add(subscribedContent.getAuthor());
		}

		sb.append("  WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}

		sb.append("  ) as bookCount ");
		return sb.toString();
	}

	public String ciplaDocumentTypeWithJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT count(1) as Jcount, '" + Constants.INFO_TYPE_JOURNAL + "' as subValue from ( ");
		sb.append(" SELECT DISTINCT(j.journal_id)  ");

		sb.append(" FROM  speciality_content sc JOIN journal j ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id ) ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("JOIN  map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id ");
			sb.append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ? )");
			sb.append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id ");
			sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  ");
			sb.append(
					" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) ");
			sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
			sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");
		}
		sb.append(" WHERE  j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "') as JournalCount  ");

		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND vol.year = ?");
			paramList.add(subscribedContent.getPubYear());
		}
		return sb.toString();
	}

	public String ciplaDocumentTypeWithBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(1) as bsCount, 'BookSeries' as subValue from ( SELECT  DISTINCT b.book_id ");

		sb.append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_BOOK + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in ( SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");

		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON ( mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		sb.append("  ) as bsCount ");
		return sb.toString();
	}

	public String ciplaDocumentTypeWithChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  count(1) as subCount,'Chapter' as subValue FROM  ( ");
		sb.append(" SELECT DISTINCT ch.chapter_id as chapter_id ");
		sb.append(" FROM chapter ch   ");
		sb.append(" JOIN  speciality_content sc JOIN book b ON (sc.generic_id=ch.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "' AND ch.book_id = b.book_id ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbau ON (mbau.chapter_id = ch.chapter_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbau.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	WHERE b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	WHERE b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	WHERE b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	WHERE b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  UNION ");
		sb.append("  select DISTINCT chp.chapter_id as chapter_id ");
		sb.append("  FROM  chapter chp  ");
		sb.append(" JOIN  speciality_content sc ON (sc.generic_id=chp.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_BOOK + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN book bk ON (chp.book_id = bk.book_id)");
		sb.append(" JOIN ref_access_type rat ON chp.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN book_settings bs ON (bk.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbaa ON (mbaa.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE  chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		sb.append(" AND  bk.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");

		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}

		sb.append(" ) as chapterCount ");
		return sb.toString();
	}

	public String ciplaDocumentTypeWithVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(1) as subCount, 'Video' as subValue from ( ");
		sb.append("  SELECT DISTINCT v.video_id as id ");
		sb.append(" FROM  speciality_content sc LEFT JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
				+ Constants.INFO_TYPE_BOOK + "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "') ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN  map_book_video mbv ON mbv.book_id =b.book_id ");
		sb.append("  JOIN video v ON ( v.video_id = mbv.video_id) ");
		sb.append("  JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append("  JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id ");
		sb.append(" JOIN  map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id= txx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  txx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" )");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id  ");
			sb.append(" AND tx.subject_name = '" + subscribedContent.getSubject() + "' )");
		}
		/*
		 * if (subscribedContent.getSpeciality() != null) {
		 * sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		 * sb.
		 * append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		 * sb.append(" AND txx.subject_name = '" + subscribedContent.getSpeciality() +
		 * "' )"); }
		 */
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = '"
					+ subscribedContent.getAuthor() + "' )");
		}
		sb.append("  WHERE p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0 ");
		paramList.add(subscribedContent.getPublisherCode());
		sb.append(" AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year='" + subscribedContent.getPubYear() + "'");
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type='" + subscribedContent.getType() + "'");
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
			sb.append(" UNION ");
			sb.append("  SELECT DISTINCT v.video_id as id   ");
			sb.append("  FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append("  LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=j.journal_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
			paramList.add(subscribedContent.getCiplaCategorySpeciality());
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id  ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' )");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
				paramList.add(subscribedContent.getSpeciality());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ? )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");

			}
			sb.append("  WHERE p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			sb.append("  AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
			paramList.add(subscribedContent.getPublisherCode());
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(" AND  j.pub_type='" + Constants.INFO_TYPE_VIDEO + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append(" AND  j.pub_type='" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else {
					sb.append(" AND  j.pub_type= ? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
		}

		sb.append("  ) as videoCount ");
		return sb.toString();
	}

	public String ciplaDocumentTypeWithVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT count(1) as subCount, '" + Constants.INFO_TYPE_VIDEOATLAS
				+ "' as subValue from ( SELECT DISTINCT  b.book_id as id ");
		sb.append("  FROM book_settings bs, publisher p ,book b  ");
		sb.append(" INNER JOIN speciality_content specon  ON (specon.generic_id=b.book_id AND ( specon.content_type = '"
				+ Constants.INFO_TYPE_VIDEOATLAS + "' OR specon.content_type = '" + Constants.INFO_TYPE_BOOK
				+ "') )  ");
		sb.append(
				" INNER JOIN speciality spec  ON ( spec.speciality_id=specon.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		/*
		 * sb.append(" FROM  speciality_content sc  "); sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  "); sb.
		 * append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  "
		 * ); paramList.add(subscribedContent.getCiplaCategorySpeciality()); sb.
		 * append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
		 * + Constants.SETTING_NAME_OVERVIEW + "' )   "); sb.
		 * append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
		 * + Constants.ARTIFACT_STATUS_LIVE + "')  "); sb.
		 * append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  "
		 * );
		 */

		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON (b.book_id = mbtt.book_id)");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id = px.taxonomy_id AND px.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE p.publisher_id = b.publisher_id  AND (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" AND p.publisher_code = ?  AND b.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' ");
		paramList.add(subscribedContent.getPublisherCode());
		sb.append("  AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}

		sb.append("  ) as videoAtlasCount ");
		return sb.toString();
	}

	public String ciplaDocumentTypeWithArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(1) as subCount, 'Article' as subValue from ( ");

		/*
		 * sb.
		 * append("  SELECT DISTINCT art.article_id  FROM article art  JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) "
		 * ); sb.
		 * append("  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
		 * + Constants.ARTIFACT_STATUS_LIVE + "') ");
		 * sb.append("  JOIN journal j ON (art.journal_id = j.journal_id ) "); sb.
		 * append("  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
		 * + Constants.SETTING_NAME_OVERVIEW + "') "); sb.
		 * append("  JOIN map_offer_journal moj ON ( moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) "
		 * ); sb.
		 * append(" JOIN  speciality_content sc  ON (sc.generic_id = j.journal_id AND sc.content_type = '"
		 * + Constants.INFO_TYPE_JOURNAL + "' ) "); sb.
		 * append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) "
		 * );
		 */
		sb.append(" SELECT DISTINCT art.article_id as id  FROM article art ");
		sb.append(" JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				" JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "' )  ");
		sb.append(" JOIN journal j ON (art.journal_id = j.journal_id)  ");
		sb.append("  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append("   JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) ");
		sb.append("   JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
		sb.append("   JOIN speciality_content sc  ON (sc.generic_id=j.journal_id AND sc.content_type = '"
				+ Constants.INFO_TYPE_JOURNAL + "') ");
		sb.append("   JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");

		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		if (subscribedContent.getSubject() != null) {
			sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_article_taxonomy mjtt ON ( mjtt.article_id = art.article_id ) ");
			sb.append(" JOIN taxonomy txx ON (mjtt.parent_taxonomy_id= txx.taxonomy_id   ");

			sb.append(" AND txx.subject_name= ? ");
			paramList.add(subscribedContent.getSpeciality());
			sb.append(" ) ");
		}

		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("  AND  j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  ) as articleCount ");
		return sb.toString();
	}

	@Override
	public List<SearchResultFacet> getCiplaBookTypeFacetCount(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" select  type ,sum(typeCount) as subCount from ( ");
		if (subscribedContent.getDocumentType() == null) {

			sb.append(ciplaTypeForBook(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaTypeForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaTypeForChapter(subscribedContent, paramList));
			// if (subscribedContent.getDocumentType() != null &&
			// subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
			sb.append(" UNION ALL ");
			sb.append(ciplaTypeForVideo(subscribedContent, paramList));

			sb.append(" UNION ALL ");
			sb.append(ciplaTypeForVideoAtlas(subscribedContent, paramList));

			/*
			 * sb.append(" UNION ALL "); sb.append(ciplaTypeForBookCase(subscribedContent,
			 * paramList));
			 */
			// }

		} else {

			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(ciplaTypeForBook(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(ciplaTypeForBookSeries(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(ciplaTypeForChapter(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(ciplaTypeForVideo(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(ciplaTypeForVideoAtlas(subscribedContent, paramList));
			} /*
				 * else if
				 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				 * sb.append(ciplaTypeForBookCase(subscribedContent, paramList)); }
				 */

		}
		sb.append(" ) as a group by type ");
		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("type"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	public String ciplaTypeForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  DISTINCT book_type as type, count(DISTINCT  b.book_id) as typeCount  ");
		/*
		 * if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.
		 * append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_VIDEOATLAS + "') "); } else { sb.
		 * append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "') "); }
		 */

		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

			/*
			 * } else { sb.
			 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
			 * Constants.INFO_TYPE_BOOK + "')  ");
			 * 
			 * }
			 */
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' ))  ");

		}
		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id   ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" group by book_type  ");
		return sb.toString();
	}

	public String ciplaTypeForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  DISTINCT book_type as type, count(DISTINCT  bc.book_case_id) as typeCount  ");

		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "' ))  ");

		}
		sb.append(" JOIN book_case bc ON (mbc.book_case_id = bc.book_case_id)");
		sb.append(" JOIN book b ON (b.book_id = mbc.book_id)");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id   ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  )");
			sb.append(" JOIN taxonomy tx ON (mct.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_case_taxonomy mctt  ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append(" JOIN taxonomy px ON (mctt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mbca ON (mbca.book_case_id = bc.book_case_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbca.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND bc.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		} else {
			sb.append("	AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" group by book_type  ");
		return sb.toString();
	}

	public String ciplaTypeForVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  DISTINCT book_type as type, count(DISTINCT  b.book_id) as typeCount  ");
		/*
		 * if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.
		 * append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_VIDEOATLAS + "') "); } else { sb.
		 * append(" FROM  speciality_content sc JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "') "); }
		 */

		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "'  OR sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "'))  ");

			/*
			 * } else { sb.
			 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
			 * Constants.INFO_TYPE_BOOK + "')  ");
			 * 
			 * }
			 */
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "'  OR sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "'))  ");

		}
		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id   ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" group by book_type  ");
		return sb.toString();
	}

	public String ciplaTypeForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  book_type as type, count(DISTINCT b.book_id) as typeCount  ");
		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");
		}
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  group by book_type ");
		return sb.toString();
	}

	public String ciplaTypeForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT type , sum(typeCount) as typeCount from ( ");
		sb.append(" SELECT   b.book_type as type, count( DISTINCT b.book_id) as typeCount  ");
		sb.append(" FROM chapter ch  ");
		sb.append(" JOIN book b ON  ch.book_id = b.book_id  ");
		sb.append(" JOIN  speciality_content sc ON (sc.generic_id=b.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}

		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}

		sb.append("  group by  b.book_type");
		sb.append(" UNION ");
		sb.append(" SELECT  bk.book_type AS type, count(DISTINCT chp.chapter_id) as typeCount  ");
		sb.append(" FROM  chapter chp  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().contains(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content sc ON (sc.generic_id=chp.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");

		} else {
			sb.append(" JOIN  speciality_content sc ON (sc.generic_id=chp.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "' ) ");
		}
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN book bk ON (chp.book_id = bk.book_id)");
		sb.append(" JOIN ref_access_type rat ON bk.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN book_settings bs ON (bk.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbaa ON (mbaa.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE bk.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND chp.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}

		sb.append(" group by  bk.book_type");

		sb.append("  ) as type group by type ");
		return sb.toString();
	}

	public String ciplaTypeForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT  b.book_type as type  , count(DISTINCT  v.video_id) as typeCount ");
		sb.append(" FROM  speciality_content sc  ");

		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_BOOK + "')  ");
			} else {
				sb.append(
						" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
								+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ) ");
			}
		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'))  ");
		}

		/*
		 * if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
		 * sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "')  ");
		 * 
		 * } else { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  ");
		 * 
		 * }
		 */
		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN map_book_video mbv ON mbv.book_id =b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id  = rat.access_type_id");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id   ");
			sb.append(" AND tx.subject_name = ?");
			sb.append(" )");
			paramList.add(subscribedContent.getSpeciality());

		}

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND v.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
		 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' ) "); }
		 * else if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS +
		 * "' "); } else if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK) ||
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES))
		 * { sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' "); }
		 * else { sb.append(" AND  b.content_type= ? ");
		 * paramList.add(subscribedContent.getDocumentType()); }
		 * 
		 * }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());

		sb.append(" GROUP BY type");
		/*
		 * sb.append(" UNION "); sb.
		 * append(" SELECT px.subject_name as subject_name  , count(v.video_id) as subCount "
		 * ); sb.
		 * append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) "
		 * ); sb.
		 * append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) "
		 * );
		 * 
		 * if (subscribedContent.getUserId() != null) { sb.
		 * append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) "
		 * ); sb.
		 * append(" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) "
		 * ); } else { sb.
		 * append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) "
		 * ); }
		 * sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
		 * sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) "); sb.
		 * append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'overview' ) "
		 * ); sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		 * sb.
		 * append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id "
		 * ); sb.
		 * append(" JOIN map_journal_taxonomy mjt  ON ( j.journal_id = mjt.journal_id  ) "
		 * );
		 * sb.append(" JOIN taxonomy px ON  (mjt.parent_taxonomy_id= px.taxonomy_id ");
		 * if (subscribedContent.getSpeciality() != null) {
		 * sb.append("  AND px.subject_name= ? ");
		 * paramList.add(subscribedContent.getSpeciality()); } sb.append(" ) "); if
		 * (subscribedContent.getSubject() != null) { sb.
		 * append(" JOIN  map_journal_taxonomy mjtt ON ( j.journal_id = mjtt.journal_id  )"
		 * ); sb.
		 * append(" JOIN taxonomy tx ON (mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )"
		 * ); paramList.add(subscribedContent.getSubject()); } if
		 * (subscribedContent.getAuthor() != null) { sb.
		 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
		 * ); sb.
		 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
		 * ); sb.
		 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
		 * ); sb.
		 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
		 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
		 * paramList.add(subscribedContent.getAuthor()); } if
		 * (subscribedContent.getDocumentType() != null) {
		 * sb.append("	AND j.pub_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); } if
		 * (subscribedContent.getUserId() != null) {
		 * sb.append(" WHERE DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND "); sb.
		 * append(" CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END "
		 * ); sb.append(" AND mus.user_id = ? ");
		 * paramList.add(subscribedContent.getUserId()); } else {
		 * sb.append(" WHERE DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND "
		 * ); sb.
		 * append(" CASE WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END "
		 * ); sb.append(" AND mus.site_id = ? ");
		 * paramList.add(subscribedContent.getInstituteId()); }
		 * sb.append(" AND p.publisher_code = ?  AND v.display_status = '" +
		 * Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
		 * paramList.add(subscribedContent.getPublisherCode());
		 * sb.append(" GROUP BY subject_name ");
		 */
		return sb.toString();
	}

	@Override
	public List<SearchResultFacet> getCiplaYearFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT Jyear, sum(yearCount) as yearCount   FROM ( ");
		if (subscribedContent.getDocumentType() == null) {
			sb.append(ciplaYearForBook(subscribedContent, paramList));
			/*
			 * if (subscribedContent.getType() == null && subscribedContent.getPubYear() ==
			 * null) { sb.append(" UNION ALL ");
			 * sb.append(ciplaYearForJournal(subscribedContent, paramList)); }
			 */
			sb.append(" UNION ALL ");
			sb.append(ciplaYearForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaYearForChapter(subscribedContent, paramList));
			// if (subscribedContent.getDocumentType() != null &&
			// subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
			sb.append(" UNION ALL ");
			sb.append(ciplaYearForVideo(subscribedContent, paramList));
			// }
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaYearForArticle(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaYearForVideoAtlas(subscribedContent, paramList));
			/*
			 * sb.append(" UNION ALL "); sb.append(ciplaYearForBookCase(subscribedContent,
			 * paramList));
			 */

		} else {

			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(ciplaYearForBook(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(ciplaYearForBookSeries(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(ciplaYearForChapter(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(ciplaYearForVideo(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(ciplaYearForVideoAtlas(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(ciplaYearForArticle(subscribedContent, paramList));
			} /*
				 * else if
				 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				 * sb.append(ciplaYearForBookCase(subscribedContent, paramList)); }
				 */

		}

		sb.append(" ) as yearCount GROUP BY Jyear  ");

		arr = paramList.toArray();

		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("yearCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("Jyear"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	public String ciplaYearForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   publishing_year as Jyear, count( DISTINCT b.book_id) as yearCount ");
		sb.append(" FROM  speciality_content sc  ");

		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

			/*
			 * } else { sb.
			 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
			 * Constants.INFO_TYPE_BOOK + "')  ");
			 * 
			 * }
			 */
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' ))  ");

		}
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt  ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		/*
		 * if (subscribedContent.getAuthor() != null) {
		 * sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) "); sb.
		 * append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )"
		 * ); paramList.add(subscribedContent.getAuthor()); }
		 */
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// sb.append(" JOIN author au ON (au.author_id = mba.author_id )");
			/* sb.append(" AND CASE WHEN (au.last_name IS  NULL OR au.last_name= '')"); */
			// sb.append(" THEN concat(au.first_name)=? ELSE concat(au.first_name,'
			// ',au.last_name)=? END ");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		/*
		 * if (subscribedContent.getAuthor() != null) {
		 * sb.append(" AND CASE WHEN (au.last_name IS  NULL OR au.last_name= '')"); sb.
		 * append(" THEN  concat(au.first_name)=? ELSE  concat(au.first_name,' ',au.last_name)=? END  "
		 * ); paramList.add(subscribedContent.getAuthor());
		 * paramList.add(subscribedContent.getAuthor()); }
		 */
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		sb.append(" group by publishing_year ");
		return sb.toString();
	}

	public String ciplaYearForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   publishing_year as Jyear, count( DISTINCT bc.book_case_id) as yearCount ");
		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book_case bc ON (sc.generic_id=bc.book_case_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN book_case bc ON (sc.generic_id=bc.book_case_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN book_case bc ON (sc.generic_id=bc.book_case_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else {
			sb.append(" JOIN book_case bc ON (sc.generic_id=bc.book_case_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "' ))  ");

		}
		sb.append(" JOIN map_book_case mbc ON (mbc.book_case_id = bc.book_case_id)");
		sb.append(" JOIN book b ON (b.book_id = mbc.book_id) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_case_taxonomy mctt ON ( mctt.book_case_id = bc.book_case_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mctt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_case_taxonomy mct  ON ( bc.book_case_id = mct.book_case_id  )");
			sb.append(" JOIN taxonomy px ON (mct.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_case_author mbca ON (mbca.book_case_id = bc.book_case_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mbca.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");

		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND bc.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		} else {
			sb.append("	AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		sb.append(" group by publishing_year ");
		return sb.toString();
	}

	public String ciplaYearForVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   publishing_year as Jyear, count( DISTINCT b.book_id) as yearCount ");
		sb.append(" FROM  speciality_content sc  ");

		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "'  OR sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "'))  ");

			/*
			 * } else { sb.
			 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
			 * Constants.INFO_TYPE_BOOK + "')  ");
			 * 
			 * }
			 */
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "'  OR sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "'))  ");

		}
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt  ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		/*
		 * if (subscribedContent.getAuthor() != null) {
		 * sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) "); sb.
		 * append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )"
		 * ); paramList.add(subscribedContent.getAuthor()); }
		 */
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// sb.append(" JOIN author au ON (au.author_id = mba.author_id )");
			/* sb.append(" AND CASE WHEN (au.last_name IS  NULL OR au.last_name= '')"); */
			// sb.append(" THEN concat(au.first_name)=? ELSE concat(au.first_name,'
			// ',au.last_name)=? END ");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		sb.append(" group by publishing_year ");
		return sb.toString();
	}

	public String ciplaYearForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT vol.year  as Jyear  , count(Distinct(vol.year)) as yearCount ");

		sb.append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

		sb.append(" JOIN  speciality_content sc ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id   ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("JOIN map_journal_taxonomy mjtt  ON ( j.journal_id = mjtt.journal_id  )");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id ");
			sb.append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id ");
			sb.append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) =? )");
			sb.append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id ");
			sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  ");
		sb.append(
				" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ) ");
		sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
		sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");

		sb.append(" WHERE j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type =?");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND vol.year = ?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  GROUP BY vol.year  ");

		return sb.toString();
	}

	public String ciplaYearForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT publishing_year as Jyear, count(DISTINCT b.book_id) as yearCount ");
		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");
		}
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append("	JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "')  ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON (mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type =?");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		sb.append("  group by publishing_year ");
		return sb.toString();
	}

	public String ciplaYearForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT jyear , sum(yearCount) as yearCount from ( ");
		sb.append(" SELECT   b.publishing_year as jyear, count(Distinct ch.chapter_id ) as yearCount  ");
		sb.append("  FROM chapter ch   ");
		sb.append("  JOIN book b ON (ch.book_id = b.book_id) ");
		sb.append(" JOIN  speciality_content sc ON (sc.generic_id=ch.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append("  JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}

		sb.append("  group by b.publishing_year ");

		sb.append("  UNION ");
		sb.append(" SELECT  b.publishing_year as jyear, count( Distinct chp.chapter_id) as yearCount ");
		sb.append(" FROM  chapter chp    JOIN book b ON (chp.book_id = b.book_id)  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().contains(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content sc ON (sc.generic_id=chp.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");

		} else {
			sb.append(" JOIN  speciality_content sc ON (sc.generic_id=chp.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "' ) ");
		}
		// sb.append(" JOIN speciality_content sc ON (sc.generic_id=chp.book_id AND
		// sc.content_type = '" + Constants.INFO_TYPE_BOOK + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name=  ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE  b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		sb.append("  group by b.publishing_year  ");
		sb.append("  ) as jyear group by jyear ");
		return sb.toString();
	}

	public String ciplaYearForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  b.publishing_year as Jyear, count(DISTINCT v.video_id) as yearCount ");

		sb.append(" FROM  speciality_content sc  ");
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.
		 * append("  LEFT JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_VIDEOATLAS + "')  "); } else { sb.
		 * append("  LEFT JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "')  "); } } else { sb.
		 * append("  LEFT JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "' OR sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "'))  "); }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_BOOK + "')  ");
			} else {
				sb.append(
						" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
								+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ) ");
			}
		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'))  ");
		}
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN map_book_video mbv ON mbv.book_id = b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
			sb.append(" JOIN taxonomy tx ON ( mbt.taxonomy_id= tx.taxonomy_id   ");
			sb.append(" AND  tx.subject_name = ? )  ");
			paramList.add(subscribedContent.getSubject());

		}

		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year = ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type = ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());

		sb.append(" GROUP BY Jyear");
		/*
		 * sb.append(" UNION "); sb.
		 * append(" SELECT vol.year  as Jyear  , count(Distinct(vol.year)) as yearCount "
		 * ); sb.
		 * append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) "
		 * ); sb.
		 * append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) "
		 * );
		 * 
		 * sb.
		 * append(" JOIN  speciality_content sc  ON (sc.generic_id = j.journal_id AND sc.content_type = '"
		 * + Constants.ALERT_TYPE_JOURNAL + "' ) "); sb.
		 * append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) "
		 * ); paramList.add(subscribedContent.getCiplaCategorySpeciality());
		 * sb.append(" JOIN map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
		 * sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) "); sb.
		 * append(" JOIN journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'overview' ) "
		 * ); sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		 * sb.
		 * append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id "
		 * ); sb.append(" JOIN article art ON (art.journal_id = j.journal_id)  "); sb.
		 * append(" JOIN ref_article_status  ras ON (ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('Live') ) "
		 * ); sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
		 * sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");
		 * 
		 * if (subscribedContent.getSpeciality() != null) { sb.
		 * append(" JOIN map_journal_taxonomy mjt  ON (j.journal_id = mjt.journal_id  ) "
		 * );
		 * sb.append(" JOIN taxonomy px ON  ( mjt.parent_taxonomy_id= px.taxonomy_id ");
		 * sb.append("  AND px.subject_name= ? ) ");
		 * paramList.add(subscribedContent.getSpeciality()); }
		 * 
		 * if (subscribedContent.getSubject() != null) { sb.
		 * append(" JOIN  map_journal_taxonomy mjtt ON (j.journal_id = mjtt.journal_id  )"
		 * ); sb.
		 * append(" JOIN taxonomy tx ON ( mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )"
		 * ); paramList.add(subscribedContent.getSubject()); } if
		 * (subscribedContent.getAuthor() != null) { sb.
		 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
		 * ); sb.
		 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
		 * ); sb.
		 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
		 * ); sb.
		 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
		 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
		 * paramList.add(subscribedContent.getAuthor()); }
		 * sb.append(" WHERE p.publisher_code = ? AND v.display_status = '" +
		 * Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size > 0  ");
		 * paramList.add(subscribedContent.getPublisherCode()); if
		 * (subscribedContent.getDocumentType() != null) {
		 * sb.append("	AND j.pub_type = ? ");
		 * paramList.add(subscribedContent.getDocumentType()); }
		 * 
		 * if (subscribedContent.getPubYear() != null) { sb.append(" AND vol.year = ?");
		 * paramList.add(subscribedContent.getPubYear()); }
		 * sb.append("  GROUP BY Jyear ");
		 */
		return sb.toString();
	}

	public String ciplaYearForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT YEAR(art.print_publish_date) as Jyear, count(DISTINCT art.article_id) as yearCount ");
		sb.append("  FROM article art  JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				"  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN journal j ON (art.journal_id = j.journal_id ) ");
		sb.append("  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(
				"  JOIN map_offer_journal moj ON ( moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

		sb.append(" JOIN  speciality_content sc  ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.INFO_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		if (subscribedContent.getSubject() != null) {
			sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN  map_article_taxonomy mjtt ON ( mjtt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mjtt.parent_taxonomy_id= txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND txx.subject_name = ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND art.print_publish_date like '%" + subscribedContent.getPubYear() + "%'  ");
		}
		sb.append(" GROUP BY Jyear ");
		return sb.toString();
	}

	@Override
	public List<SearchResultFacet> getCiplaAuthorFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT DISTINCT author, sum(authorCount) as authorCount FROM (");
		if (subscribedContent.getDocumentType() == null) {
			sb.append(ciplaAuthorForBook(subscribedContent, paramList));
			if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaAuthorForJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaAuthorForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaAuthorForChapter(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaAuthorForVideo(subscribedContent, paramList));
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL  ");
				sb.append(ciplaAuthorForArticle(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaAuthorForVideoAtlas(subscribedContent, paramList));
			/*
			 * sb.append(" UNION ALL "); sb.append(ciplaAuthorForBookCase(subscribedContent,
			 * paramList));
			 */
		} else {

			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(ciplaAuthorForBook(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(ciplaAuthorForBookSeries(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(ciplaAuthorForChapter(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(ciplaAuthorForVideo(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(ciplaAuthorForVideoAtlas(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(ciplaAuthorForArticle(subscribedContent, paramList));
			} /*
				 * else if
				 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				 * sb.append(ciplaAuthorForBookCase(subscribedContent, paramList)); }
				 */ else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
					sb.append(ciplaAuthorForJournal(subscribedContent, paramList));
				}
			}

		}

		sb.append("  ) as auCount GROUP BY author ");
		sb.append("  order by author asc ");

		arr = paramList.toArray();
		// System.out.println("Author: -->" + sb.toString());
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("authorCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("author"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	public String ciplaAuthorForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,count(DISTINCT b.book_id ) as authorCount ");
		sb.append(" FROM map_book_author mba JOIN author au ON  au.author_id = mba.author_id   ");
		sb.append(" JOIN book b ON b.book_id = mba.book_id ");

		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
			/*
			 * } else { sb.
			 * append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
			 * + Constants.INFO_TYPE_BOOK + "')  "); }
			 */
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "'))  ");

		}
		// sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id AND
		// sc.content_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append("	JOIN taxonomy tx ON (tx.taxonomy_id=mbt.parent_taxonomy_id AND  tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =?");
			paramList.add(subscribedContent.getAuthor());
		}
		/*
		 * sb.append(" and au.author_id = mba.author_id AND mba.book_id = b.book_id ");
		 */
		sb.append(" GROUP BY author  ");
		return sb.toString();
	}

	public String ciplaAuthorForVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,count(DISTINCT b.book_id ) as authorCount ");
		sb.append(" FROM map_book_author mba JOIN author au ON  au.author_id = mba.author_id   ");
		sb.append(" JOIN book b ON b.book_id = mba.book_id ");

		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "'  OR sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "') )  ");
			/*
			 * } else { sb.
			 * append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
			 * + Constants.INFO_TYPE_BOOK + "')  "); }
			 */
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id   AND ( sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' OR sc.content_type = '" + Constants.INFO_TYPE_BOOK + "'))  ");

		}
		// sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id AND
		// sc.content_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append("	JOIN taxonomy tx ON (tx.taxonomy_id=mbt.parent_taxonomy_id AND  tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =?");
			paramList.add(subscribedContent.getAuthor());
		}
		/*
		 * sb.append(" and au.author_id = mba.author_id AND mba.book_id = b.book_id ");
		 */
		sb.append(" GROUP BY author  ");
		return sb.toString();
	}

	public String ciplaAuthorForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		/*
		 * sb.
		 * append(" SELECT concat(st.society_title)  as  author,count(  mjs.society_id  ) as authorCount   "
		 * ); sb.append(" FROM society st ");
		 * sb.append("  JOIN map_journal_society mjs ON mjs.society_id = st.society_id "
		 * ); sb.append("  JOIN  journal j ON  mjs.journal_id = j.journal_id "); sb.
		 * append("   JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		 * sb.
		 * append("  LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) "
		 * ); sb.
		 * append("  LEFT JOIN journal_settings js1 ON ( j.journal_id = js1.journal_id AND js1.setting_name ='"
		 * + Constants.SETTING_NAME_OVERVIEW + "') "); sb.
		 * append(" JOIN  speciality_content sc  ON (sc.generic_id = j.journal_id AND sc.content_type = '"
		 * + Constants.ALERT_TYPE_JOURNAL + "' ) "); sb.
		 * append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) "
		 * );
		 */
		sb.append(
				" SELECT DISTINCT   concat (e.first_name,' ',e.last_name) as author  ,count(  Distinct j.journal_id   ) as authorCount");
		sb.append(" FROM  speciality_content sc JOIN journal j ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = 'overview' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id ) ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
		sb.append(
				" JOIN  (map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret) ON ( mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id  AND mje.editor_id = e.editor_id  AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '"
						+ Constants.EDITOR_IN_CHIEF + "')");

		if (subscribedContent.getSubject() != null) {
			// sb.append(" JOIN map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id
			// )");
			sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id AND tx.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			// sb.append(" JOIN map_journal_taxonomy mjtt ON ( j.journal_id =
			// mjtt.journal_id )");
			sb.append(" JOIN taxonomy px ON (mjt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" WHERE j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getAuthor() != null) {
			// sb.append(" AND st.society_title like '" + subscribedContent.getAuthor() + "'
			// ");
			sb.append(" AND  concat (e.first_name,' ',e.last_name) = ? ");
			paramList.add(subscribedContent.getAuthor());
		}

		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND  j.pub_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		sb.append(" GROUP BY author ");
		return sb.toString();
	}

	public String ciplaAuthorForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(
				" SELECT   concat(au.first_name,' ', au.last_name) as author,count(Distinct b.book_id) as authorCount  ");
		sb.append(" FROM map_book_author mba JOIN author au ON  au.author_id = mba.author_id   ");
		sb.append(" JOIN book b ON b.book_id = mba.book_id ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
		} else {
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");
		}
		// sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id AND
		// sc.content_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in ( SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
			sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt  ON ( b.book_id = mbtt.book_id  )");
			sb.append(" JOIN taxonomy px ON ( mbtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}

		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		sb.append(" GROUP BY au.author_id ");
		return sb.toString();
	}

	public String ciplaAuthorForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT author , sum(authorCount) as authorCount from ( ");
		sb.append(
				" SELECT  concat(au.first_name,' ',au.last_name)  AS author ,  count(  au.author_id ) as authorCount  ");
		sb.append(" FROM author au JOIN map_chapter_author mca ON (au.author_id = mca.author_id )");
		sb.append(" JOIN chapter ch   ON mca.chapter_id =ch.chapter_id ");
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		sb.append(" JOIN book b ON (ch.book_id = b.book_id)  ");
		sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=ch.chapter_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "' AND ch.book_id = b.book_id ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" WHERE ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' 	");
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND concat(au.first_name,' ',au.last_name) = ? ");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}
		sb.append(" GROUP BY author ");
		sb.append(" UNION ");
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,  count(  au.author_id ) as authorCount ");
		sb.append("  FROM  author au JOIN map_chapter_author mca ON (au.author_id = mca.author_id )");
		sb.append("  JOIN chapter chp  ON mca.chapter_id = chp.chapter_id ");
		sb.append(" JOIN book bk ON ( chp.book_id = bk.book_id ) ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content scs ON (scs.generic_id=chp.book_id   AND scs.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "'  ) ");

		} else {
			sb.append(" JOIN  speciality_content scs ON (scs.generic_id=chp.book_id   AND scs.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "'  ) ");

		}
		sb.append(" JOIN  speciality spec ON (scs.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN ref_access_type rat ON chp.access_type_id = rat.access_type_id   ");
		sb.append("  JOIN book_settings bs ON (bk.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		/*
		 * sb.append("  WHERE chp.book_id in (  select b.book_id from  book b  ");
		 * sb.append(" JOIN map_book_author maup ON (maup.book_id = b.book_id)");
		 * sb.append(" JOIN author aua ON (maup.author_id = aua.author_id )"); sb.
		 * append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_CHAPTER + "' ) "); sb.
		 * append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )"
		 * ); paramList.add(subscribedContent.getCiplaCategorySpeciality()); sb.
		 * append("  JOIN book_settings bsk ON (b.book_id = bsk.book_id AND bsk.setting_name = '"
		 * + Constants.SETTING_NAME_OVERVIEW + "')"); sb.
		 * append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  "
		 * ); sb.append("  JOIN chapter ch ON (ch.book_id = b.book_id )  ");
		 * sb.append("  WHERE b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE +
		 * "' AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
		 * sb.append("  )");
		 */
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( mbt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = bk.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  WHERE  chp.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");

		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =? ");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  bk.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND bk.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND bk.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND bk.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND bk.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		}

		sb.append("  GROUP BY author ");
		sb.append("  ) as author group by author ");

		return sb.toString();
	}

	public String ciplaAuthorForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				"SELECT   concat(au.first_name,' ',au.last_name)  AS author ,count(Distinct v.video_id ) as authorCount ");
		sb.append("  FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_BOOK + "')  ");
			} else {
				sb.append(
						" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
								+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ) ");
			}
		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'))  ");
		}
		// sb.append(" LEFT JOIN book b ON (sc.generic_id=b.book_id AND (sc.content_type
		// = '" + Constants.INFO_TYPE_BOOK + "' OR sc.content_type = '" +
		// Constants.INFO_TYPE_VIDEOATLAS + "')) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ?  )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(
				" JOIN  map_book_video mbv ON mbv.book_id =b.book_id  JOIN video v ON ( v.video_id = mbv.video_id)   ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id   ");
		sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
		sb.append(" JOIN author au ON (au.author_id = mba.author_id)  ");

		/*
		 * sb.
		 * append(" SELECT concat(au.first_name,' ',au.last_name)  AS author ,count(  au.author_id ) as authorCount "
		 * ); sb.append(" FROM author au  ");
		 * sb.append(" JOIN map_book_author mba ON (au.author_id = mba.author_id ) ");
		 * sb.append(" JOIN book b ON mba.book_id =b.book_id "); if
		 * (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.
		 * append("  JOIN  speciality_content sc ON (sc.generic_id=au.author_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_VIDEOATLAS + "')  "); } else { sb.
		 * append("  JOIN  speciality_content sc ON (sc.generic_id=au.author_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "')  "); } } else { sb.
		 * append(" JOIN  speciality_content sc ON (sc.generic_id=au.author_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "')  "); } //sb.
		 * append(" JOIN  speciality_content sc ON (sc.generic_id=b.book_id   AND sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "')  "); sb.
		 * append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  "
		 * ); paramList.add(subscribedContent.getCiplaCategorySpeciality());
		 * sb.append(" JOIN map_book_video mbv ON mbv.book_id = b.book_id   ");
		 * sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  "); sb.
		 * append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
		 * + Constants.ARTIFACT_STATUS_LIVE + "' )"); sb.
		 * append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id "
		 * );
		 */
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
			sb.append(" JOIN taxonomy tx ON ( mbt.taxonomy_id= tx.taxonomy_id   ");
			sb.append(" AND  tx.subject_name = ? )  ");
			paramList.add(subscribedContent.getSubject());

		}

		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}

		sb.append(" WHERE p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());
		sb.append("  AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND concat(au.first_name,' ',au.last_name) = ? ");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year = ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type = ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		sb.append(" GROUP BY author  ");
		if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {
			sb.append(" UNION ");
			sb.append(" SELECT concat(st.society_title)  AS author , ");
			sb.append("  count(DISTINCT v.video_id ) as authorCount  ");
			sb.append(" FROM society st ");
			sb.append(" JOIN map_journal_society mjs ON mjs.society_id = st.society_id ");

			sb.append(
					" JOIN journal j ON j.journal_id = mjs.journal_id  JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

			/*
			 * if (subscribedContent.getUserId() != null) { sb.
			 * append(" JOIN map_user_subscription mus ON  (s.subscription_id= mus.subscription_id ) "
			 * ); sb.
			 * append(" JOIN ref_subscription_category rsc ON (mus.subscription_category_id = rsc.subscription_category_id) "
			 * ); } else { sb.
			 * append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) "
			 * ); }
			 */
			sb.append(" JOIN  speciality_content sc ON (sc.generic_id = j.journal_id AND sc.content_type = '"
					+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
			paramList.add(subscribedContent.getCiplaCategorySpeciality());
			sb.append(" JOIN map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			// sb.append(" JOIN article art ON (art.journal_id = j.journal_id) ");
			// sb.append(" JOIN ref_article_status ras ON (ras.article_status_id =
			// art.article_status_id AND ras.article_status_name IN ('" +
			// Constants.ARTIFACT_STATUS_LIVE + "') ) ");
			/*
			 * sb.append(" JOIN issue iss ON art.issue_id = iss.issue_id ");
			 * sb.append(" JOIN volume vol ON  iss.volume_id = vol.volume_id  ");
			 */

			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN map_journal_taxonomy mjt  ON (j.journal_id = mjt.journal_id  ) ");
				sb.append(" JOIN taxonomy px ON  ( mjt.parent_taxonomy_id= px.taxonomy_id ");
				sb.append("  AND px.subject_name= ? ) ");
				paramList.add(subscribedContent.getSpeciality());
			}

			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjtt ON (j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON ( mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			/*
			 * if (subscribedContent.getAuthor() != null) { sb.
			 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
			 * ); sb.
			 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
			 * ); sb.
			 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
			 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
			 * paramList.add(subscribedContent.getAuthor());
			 * sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  "
			 * );
			 * 
			 * }
			 */

			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append("AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_VIDEO + "' ");
				} else {
					sb.append(" AND j.pub_type = ? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
			sb.append(" AND p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			sb.append(" AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			paramList.add(subscribedContent.getPublisherCode());
			if (subscribedContent.getAuthor() != null) {
				sb.append(" AND st.society_title '%" + subscribedContent.getAuthor() + "%' ");
			}
			/*
			 * if (subscribedContent.getPubYear() != null) { sb.append(" AND vol.year = ?");
			 * paramList.add(subscribedContent.getPubYear()); }
			 */
			sb.append("  GROUP BY author ");
		}
		return sb.toString();
	}

	public String ciplaAuthorForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT  concat(au.first_name,' ', au.last_name) as author,count(DISTINCT art.article_id) as authorCount ");
		sb.append(" FROM author au ");
		sb.append("  JOIN map_article_author maa ON maa.author_id = au.author_id ");
		sb.append("  JOIN article art   ON  maa.article_id = art.article_id ");
		sb.append("  JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				"  JOIN ref_article_status ref ON ( art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN journal j ON ( art.journal_id = j.journal_id) ");
		sb.append("  LEFT JOIN journal_settings js1 ON ( j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(
				"  JOIN map_offer_journal moj ON ( moj.journal_id = j.journal_id ) JOIN subscription s ON ( moj.subscription_id= s.subscription_id ) ");

		sb.append(" JOIN  speciality_content sc  ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.INFO_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name =? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) ");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) ");
			paramList.add(subscribedContent.getSpeciality());
		}

		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("  AND concat(au.first_name,' ',au.last_name) = ? ");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  GROUP BY author ");
		return sb.toString();
	}

	@Override
	public List<SearchResultFacet> getCiplaSubjectFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" select  subject_name ,sum(subCount) as subCount from  ( ");
		if (subscribedContent.getDocumentType() == null) {
			sb.append(ciplsSubjectForBook(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaSubjectForJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaSubjectForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaSubjectForChapter(subscribedContent, paramList));
			// if (subscribedContent.getDocumentType() != null &&
			// subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
			sb.append(" UNION ALL ");
			sb.append(ciplaSubjectForVideo(subscribedContent, paramList));
			// }
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaSubjectForArticle(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplsSubjectForVideoAtlas(subscribedContent, paramList));
			/*
			 * sb.append(" UNION ALL ");
			 * sb.append(ciplsSubjectForBookCase(subscribedContent, paramList));
			 */
			// }

		} else {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(ciplsSubjectForBook(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(ciplaSubjectForBookSeries(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(ciplaSubjectForChapter(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(ciplaSubjectForVideo(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(ciplsSubjectForVideoAtlas(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(ciplaSubjectForArticle(subscribedContent, paramList));
			} /*
				 * else if
				 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				 * sb.append(ciplsSubjectForBookCase(subscribedContent, paramList)); }
				 */else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
					sb.append(ciplaSubjectForJournal(subscribedContent, paramList));
				}
			}

		}
		sb.append(" ) as t group by subject_name ");
		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("subject_name"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	public String ciplsSubjectForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   tx.subject_name , count( DISTINCT  b.book_id) as subCount   ");
		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' ))  ");

		}

		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name)  like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// sb.append(" JOIN author au ON (au.author_id = mba.author_id )");
			/* sb.append(" AND CASE WHEN (au.last_name IS  NULL OR au.last_name= '')"); */
			// sb.append(" THEN concat(au.first_name)=? ELSE concat(au.first_name,'
			// ',au.last_name)=? END ");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		/*
		 * if (subscribedContent.getAuthor() != null) {
		 * sb.append(" AND CASE WHEN (au.last_name IS  NULL OR au.last_name= '')"); sb.
		 * append(" THEN  concat(au.first_name)=? ELSE  concat(au.first_name,' ',au.last_name)=? END  "
		 * ); paramList.add(subscribedContent.getAuthor());
		 * paramList.add(subscribedContent.getAuthor()); }
		 */
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND ( b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
		}
		sb.append(" group by subject_name ");
		return sb.toString();
	}

	public String ciplsSubjectForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   tx.subject_name , count( DISTINCT  bc.book_case_id) as subCount   ");
		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id  AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id  AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id  AND (sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "' ))  ");

		}
		sb.append(" JOIN book_case bc ON (mbc.book_case_id = bc.book_case_id) ");
		sb.append(" JOIN book b ON (b.book_id = mbc.book_id)");

		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mct.parent_taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_case_author mbca ON (mbca.book_case_id = bc.book_case_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mbca.author_id AND concat(au.first_name,' ',au.last_name)  like '%"
							+ subscribedContent.getAuthor() + "%' )");

		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND bc.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		} else {
			sb.append("	AND ( b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
		}
		sb.append(" group by subject_name ");
		return sb.toString();
	}

	public String ciplsSubjectForVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("  SELECT subject_name , sum(subCount) as subCount from (  ");
		sb.append(" SELECT   tx.subject_name , count( DISTINCT  b.book_id) as subCount   ");
		sb.append(" FROM  speciality_content sc  ");
		/*
		 * if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
		 * sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "')  ");
		 * 
		 * } else if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  ");
		 * 
		 * } else if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES))
		 * { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  ");
		 * 
		 * } else { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "' OR sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "' ))  ");
		 * 
		 * }
		 */

		sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND ( sc.content_type = '"
				+ Constants.INFO_TYPE_VIDEOATLAS + "' OR sc.content_type = '" + Constants.INFO_TYPE_BOOK + "'))  ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name)  like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// sb.append(" JOIN author au ON (au.author_id = mba.author_id )");
			/* sb.append(" AND CASE WHEN (au.last_name IS  NULL OR au.last_name= '')"); */
			// sb.append(" THEN concat(au.first_name)=? ELSE concat(au.first_name,'
			// ',au.last_name)=? END ");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND ( b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
		}
		sb.append(" group by subject_name ");
		sb.append(")   as subject_name group by subject_name  ");
		return sb.toString();
	}

	public String ciplaSubjectForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  tx.subject_name , count( DISTINCT  j.journal_id) as subCount  ");

		sb.append(" FROM journal j ");

		sb.append(" JOIN journal_settings bs ON ( j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		sb.append(" JOIN  speciality_content sc  ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  map_journal_taxonomy mjt ON (mjt.journal_id = j.journal_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.parent_taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjtx ON ( j.journal_id = mjtx.journal_id  )");
			sb.append(" JOIN taxonomy txx ON (mjtx.taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id ");
			sb.append(" JOIN  map_journal_editor mjee ON  mjet.journal_editor_type_id = mjee.journal_editor_type_id ");
			sb.append(" JOIN editor e ON (mjee.editor_id = e.editor_id  ) ");

			/*
			 * sb.append(" JOIN  map_journal_society mjs ON  mjs.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  "
			 * );
			 */
		}
		sb.append("  WHERE j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type =? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND  concat(e.first_name,' ',e.last_name) = '" + subscribedContent.getAuthor() + "'");
			// sb.append(" AND st.society_title like '" + subscribedContent.getAuthor() + "'
			// ");
		}
		sb.append("	group by subject_name  ");
		return sb.toString();
	}

	public String ciplaSubjectForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  tx.subject_name , count(  DISTINCT b.book_id) as subCount  ");

		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		}
		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p   ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	and  tx.subject_name=? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mbtt.taxonomy_id and  tt.subject_name= ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append("	JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					"	JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) =? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}

		sb.append("  GROUP BY subject_name ");

		return sb.toString();
	}

	public String ciplaSubjectForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT subject_name , sum(subCount) as subCount from ( ");
		sb.append(" SELECT  DISTINCT tx.subject_name , count( ch.book_id) as subCount ");
		sb.append(" FROM chapter ch  ");
		sb.append(" JOIN book b ON  (ch.book_id = b.book_id ) ");
		sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append("  JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append("  JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'	AND b.content_type ='"
				+ Constants.INFO_TYPE_BOOK + "' ");

		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type = ? ");
			paramList.add(subscribedContent.getDocumentType());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append(" group by subject_name");
		sb.append(" UNION   ");
		sb.append(" SELECT DISTINCT tx.subject_name as subject_name , count( DISTINCT chp.chapter_id ) as subCount ");
		sb.append(" FROM  chapter chp ");
		sb.append(" JOIN  book b  ON chp.book_id = b.book_id ");
		sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=chp.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_BOOK + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id    ");
		sb.append("  JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append("  JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append("  JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id     ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtx ON ( mbtx.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txs ON ( mbtx.taxonomy_id = txs.taxonomy_id ");
			sb.append(" AND txs.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mbax ON (mbax.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author aua ON (aua.author_id = mbax.author_id AND concat(aua.first_name,' ',aua.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  	AND b.content_type ='"
				+ Constants.INFO_TYPE_BOOK + "' ");

		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  GROUP BY  subject_name");
		sb.append("  ) as subject_name group by subject_name ");
		return sb.toString();
	}

	public String ciplaSubjectForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   tx.subject_name as subject_name  , count( Distinct v.video_id) as subCount ");
		sb.append(" FROM  speciality_content sc  ");
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "')  "); } else { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  "); } } else {
		 * sb.append(" JOIN book b ON (sc.generic_id=b.book_id   )  "); }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_BOOK + "')  ");
			} else {
				sb.append(
						" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
								+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ) ");
			}
		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'))  ");
		}
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  map_book_video mbv ON mbv.book_id =b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='Live' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.parent_taxonomy_id= tx.taxonomy_id   ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}
		sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0");
		paramList.add(subscribedContent.getPublisherCode());
		sb.append(" GROUP BY subject_name");
		if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
			sb.append(" UNION ");
			sb.append(" SELECT DISTINCT px.subject_name as subject_name  , count( DISTINCT v.video_id) as subCount ");
			sb.append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
			sb.append(" JOIN  speciality_content sc ON (sc.generic_id = j.journal_id AND sc.content_type = '"
					+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
			paramList.add(subscribedContent.getCiplaCategorySpeciality());
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			sb.append(" JOIN map_journal_taxonomy mjt  ON ( j.journal_id = mjt.journal_id  ) ");
			sb.append(" JOIN taxonomy px ON  (mjt.parent_taxonomy_id= px.taxonomy_id ");
			if (subscribedContent.getSpeciality() != null) {
				sb.append("  AND px.subject_name= ? ");
				paramList.add(subscribedContent.getSpeciality());
			}
			sb.append(" ) ");
			if (subscribedContent.getSubject() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjtt ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjtt.taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSubject());
			}
			if (subscribedContent.getAuthor() != null) {
				/*
				 * sb.
				 * append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id "
				 * ); sb.
				 * append(" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id "
				 * ); sb.
				 * append(" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )"
				 * ); sb.
				 * append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id "
				 * ); sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				 * paramList.add(subscribedContent.getAuthor());
				 */
				sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id ");
				sb.append(
						" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  ");

			}
			sb.append("  WHERE j.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append("	AND j.pub_type = '" + Constants.INFO_TYPE_VIDEO + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append("	AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else {
					sb.append("	AND j.pub_type = ? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  AND st.society_title like '%" + subscribedContent.getAuthor() + "%' ");
			}
			sb.append(" AND p.publisher_code = ?  AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			paramList.add(subscribedContent.getPublisherCode());
			sb.append(" GROUP BY subject_name ");
		}
		return sb.toString();
	}

	public String ciplaSubjectForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  tx.subject_name,  count(Distinct art.article_id ) as subCount ");
		sb.append("  FROM article art  JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				"  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = '"
						+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append("  JOIN journal j ON (art.journal_id = j.journal_id) ");
		sb.append("  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"
				+ Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(
				"  JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");
		sb.append(" JOIN speciality_content sc  ON sc.generic_id=j.journal_id AND sc.content_type = '"
				+ Constants.INFO_TYPE_JOURNAL + "' ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.parent_taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name= ? ");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) ");
			sb.append(" JOIN taxonomy px ON (mjtt.taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) ");
			paramList.add(subscribedContent.getSubject());
		}

		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  Group by  subject_name ");
		return sb.toString();
	}

	@Override
	public List<SearchResultFacet> getCiplaSpecialityFacet(SubscriptionContent subscribedContent) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder(" SELECT subject_name ,sum(subCount) as subCount FROM ( ");
		if (subscribedContent.getDocumentType() == null) {
			sb.append(ciplaSpecialityForBook(subscribedContent, paramList));
			if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaSpecialityForJournal(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaSpecialityForBookSeries(subscribedContent, paramList));
			sb.append(" UNION ALL ");
			sb.append(ciplaSpecialityForChapter(subscribedContent, paramList));
			// if (subscribedContent.getDocumentType() != null &&
			// subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
			sb.append(" UNION ALL ");
			sb.append(ciplaSpecialityForVideo(subscribedContent, paramList));
			// }
			if (subscribedContent.getType() == null) {
				sb.append(" UNION ALL ");
				sb.append(ciplaSpecialityForArticle(subscribedContent, paramList));
			}
			sb.append(" UNION ALL ");
			sb.append(ciplaSpecialityForVideoAtlas(subscribedContent, paramList));
			/*
			 * sb.append(" UNION ALL ");
			 * sb.append(ciplaSpecialityForBookCase(subscribedContent, paramList));
			 */

		} else {

			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(ciplaSpecialityForBook(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(ciplaSpecialityForBookSeries(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append(ciplaSpecialityForChapter(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(ciplaSpecialityForVideo(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(ciplaSpecialityForVideoAtlas(subscribedContent, paramList));
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(ciplaSpecialityForArticle(subscribedContent, paramList));
			} /*
				 * else if
				 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				 * sb.append(ciplaSpecialityForBookCase(subscribedContent, paramList)); }
				 */else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				if (subscribedContent.getType() == null && subscribedContent.getPubYear() == null) {
					sb.append(ciplaSpecialityForJournal(subscribedContent, paramList));
				}
			}

		}

		sb.append(" ) as t group by subject_name ");
		arr = paramList.toArray();
		List<SearchResultFacet> searchResultFacetList = getJDBC().query(sb.toString(), arr,
				new RowMapper<SearchResultFacet>() {
					@Override
					public SearchResultFacet mapRow(ResultSet rs, int rownumber) throws SQLException {
						SearchResultFacet subscriptionFacet = new SearchResultFacet();
						subscriptionFacet.setFacetCount(Integer.parseInt(rs.getString("subCount")));
						subscriptionFacet.setFacetDisplayValue(rs.getString("subject_name"));

						return subscriptionFacet;
					}
				});
		if (CollectionUtils.isNotEmpty(searchResultFacetList)) {
			return searchResultFacetList;
		}

		return Collections.emptyList();
	}

	public String ciplaSpecialityForBook(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT tx.subject_name , count( DISTINCT b.book_id) as subCount  ");

		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "'  ))  ");

		}
		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");

		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name=?");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  ) ");
			sb.append(" JOIN taxonomy txx ON (mbtt.parent_taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name)  like '%"
							+ subscribedContent.getAuthor() + "%' )");
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		/*
		 * if (subscribedContent.getAuthor() != null) {
		 * sb.append(" AND CASE WHEN (au.last_name IS  NULL OR au.last_name= '')"); sb.
		 * append(" THEN  concat(au.first_name)=? ELSE  concat(au.first_name,' ',au.last_name)=? END  "
		 * ); paramList.add(subscribedContent.getAuthor());
		 * paramList.add(subscribedContent.getAuthor()); }
		 */
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  group by subject_name ");
		return sb.toString();
	}

	public String ciplaSpecialityForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT tx.subject_name , count( DISTINCT bc.book_case_id) as subCount  ");

		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id  AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id  AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else {
			sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "'  ))  ");

		}
		sb.append("  JOIN book_case bc ON (mbc.book_case_id = bc.book_case_id) ");
		sb.append(" JOIN book b ON (b.book_id = mbc.book_id)");

		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mct.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name=?");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  ) ");
			sb.append(" JOIN taxonomy txx ON (mctt.parent_taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mbca ON (mbca.book_case_id = bc.book_case_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbca.author_id AND concat(au.first_name,' ',au.last_name)  like '%"
							+ subscribedContent.getAuthor() + "%' )");
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND bc.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		} else {
			sb.append("	AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  group by subject_name ");
		return sb.toString();
	}

	public String ciplaSpecialityForVideoAtlas(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT tx.subject_name , count( DISTINCT b.book_id) as subCount  ");

		sb.append(" FROM  speciality_content sc  ");
		/*
		 * if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
		 * sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "')  ");
		 * 
		 * } else if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  ");
		 * 
		 * } else if (subscribedContent.getDocumentType() != null &&
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES))
		 * { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  ");
		 * 
		 * } else { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "' OR sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "' ))  ");
		 * 
		 * }
		 */
		sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS
				+ "'  OR sc.content_type = '" + Constants.INFO_TYPE_BOOK + "'))  ");

		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name=?");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  ) ");
			sb.append(" JOIN taxonomy txx ON (mbtt.parent_taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name)  like '%"
							+ subscribedContent.getAuthor() + "%' )");
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND b.content_type =?");
			paramList.add(subscribedContent.getDocumentType());
		} else {
			sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  group by subject_name ");
		return sb.toString();
	}

	public String ciplaSpecialityForJournal(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT  txt.subject_name , count( DISTINCT j.journal_id) as subCount ");
		sb.append(" FROM journal j ");

		sb.append(" JOIN journal_settings bs ON ( j.journal_id = bs.journal_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )  ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
		sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
		sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
		sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
		sb.append(" JOIN  speciality_content sc ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  map_journal_taxonomy mjtx  ON ( j.journal_id = mjtx.journal_id  )");
		sb.append(" JOIN  taxonomy txt ON (mjtx.taxonomy_id= txt.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND txt.subject_name=?)");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_journal_taxonomy mjt ON ( j.journal_id = mjt.journal_id  )");
			sb.append(" JOIN taxonomy tx ON (mjt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name=?)");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id ");
			sb.append(" JOIN  map_journal_editor mjee ON  mjet.journal_editor_type_id = mjee.journal_editor_type_id ");
			sb.append(" JOIN editor e ON (mjee.editor_id = e.editor_id  ) ");
			/*
			 * sb.append(" JOIN map_journal_society mjs ON  mjs.journal_id = j.journal_id "
			 * ); sb.
			 * append(" JOIN  society st   ON mjs.society_id = st.society_id  AND mjs.society_id = st.society_id  "
			 * );
			 */
		}
		sb.append(" WHERE j.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getDocumentType() != null) {
			sb.append("	AND j.pub_type =?");
			paramList.add(subscribedContent.getDocumentType());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND  concat(e.first_name,' ',e.last_name) = '" + subscribedContent.getAuthor() + "'");
			// sb.append(" AND st.society_title like '" + subscribedContent.getAuthor() + "'
			// ");
		}
		sb.append("  group by subject_name ");
		return sb.toString();
	}

	public String ciplaSpecialityForBookSeries(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT  tx.subject_name , count( DISTINCT b.book_id) as subCount  ");
		sb.append(" FROM  speciality_content sc  ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");

		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "')  ");

		}
		// sb.append(" JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type = '"
		// + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN map_collection_content mcc ON (b.book_id = mcc.artifact_id AND mcc.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(
				" AND mcc.artifact_collection_id in (SELECT ac.artifact_collection_id FROM artifact_collection ac, publisher p   ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK
				+ "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name=?");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN  map_book_taxonomy mbtt ON ( b.book_id = mbtt.book_id  ) ");
			sb.append(" JOIN taxonomy txx ON (mbtt.parent_taxonomy_id= txx.taxonomy_id AND txx.subject_name=? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=?");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK_SERIES + "'");
			} else {
				sb.append(" AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("and b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}

		sb.append(" group by subject_name ");
		return sb.toString();
	}

	public String ciplaSpecialityForChapter(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT subject_name , sum(subCount) as subCount from ( ");
		sb.append(" SELECT  tx.subject_name as subject_name , count( DISTINCT ch.chapter_id) as subCount  ");
		sb.append(" FROM chapter ch   ");
		sb.append("  JOIN book b ON  ( ch.book_id = b.book_id  ) ");
		sb.append(" JOIN  speciality_content sc ON (sc.generic_id=ch.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_CHAPTER + "' ) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN book_settings bs ON (ch.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" JOIN ref_access_type rat ON ch.access_type_id = rat.access_type_id ");
		sb.append("  JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append("  JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append("  ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = ch.chapter_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append("  WHERE ch.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}

		sb.append("  GROUP BY subject_name");
		sb.append("  UNION ");
		sb.append("  SELECT DISTINCT tx.subject_name  as subject_name, count( Distinct chp.chapter_id) as subCount ");
		sb.append("  FROM  chapter chp  ");
		sb.append("  JOIN book b ON ( chp.book_id = b.book_id ) ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id= chp.book_id   AND  sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");

		} else {
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id= chp.book_id   AND  sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "' ) ");

		}
		// sb.append(" JOIN speciality_content sc ON (sc.generic_id= chp.book_id AND
		// sc.content_type = '" + Constants.INFO_TYPE_BOOK + "' ) ");

		sb.append(" JOIN  speciality spec ON ( sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append("  JOIN book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "')");
		sb.append("  JOIN map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append("  JOIN taxonomy tx ON (mbt.taxonomy_id= tx.taxonomy_id  ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append("  ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_chapter_author mba ON (mba.chapter_id = chp.chapter_id) ");
			sb.append(
					" JOIN author aur ON (aur.author_id = mba.author_id AND concat(aur.first_name,' ',aur.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE b.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");

		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CHAPTER)) {
				sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");

			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_CHAPTER + "'");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());

			}
		} else {
			sb.append("	AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
		}

		sb.append("  GROUP BY subject_name ");
		sb.append("  ) as subject_name group by subject_name ");
		return sb.toString();
	}

	public String ciplaSpecialityForVideo(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append("  SELECT subject_name , sum(subCount) as subCount from (  ");
		sb.append(" SELECT DISTINCT tx.subject_name as subject_name  , count(DISTINCT v.video_id) as subCount ");

		sb.append(" FROM  speciality_content sc  ");
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "')  "); } else { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '" +
		 * Constants.INFO_TYPE_BOOK + "')  "); } } else { sb.
		 * append(" JOIN book b ON (sc.generic_id=b.book_id   AND ( sc.content_type = '"
		 * + Constants.INFO_TYPE_BOOK + "' OR sc.content_type = '" +
		 * Constants.INFO_TYPE_VIDEOATLAS + "' )  "); }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
				sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND sc.content_type = '"
						+ Constants.INFO_TYPE_BOOK + "')  ");
			} else {
				sb.append(
						" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
								+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "' ) ) ");
			}
		} else {
			sb.append(" JOIN book b ON (sc.generic_id=b.book_id   AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
					+ "' OR sc.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS + "'))  ");
		}
		// sb.append(" LEFT JOIN book b ON (sc.generic_id=b.book_id AND sc.content_type
		// = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  map_book_video mbv ON mbv.book_id =b.book_id   ");
		sb.append(" JOIN video v ON ( v.video_id = mbv.video_id)  ");
		sb.append(" JOIN publisher p ON  ( b.publisher_id = p.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON v.access_type_id = rat.access_type_id");
		sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  ) ");
		sb.append(" JOIN taxonomy tx ON ( mbt.taxonomy_id= tx.taxonomy_id   ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name = ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_book_taxonomy mbtt ON ( mbtt.book_id = b.book_id ) ");
			sb.append(" JOIN taxonomy txx ON ( mbtt.parent_taxonomy_id = txx.taxonomy_id ");
			sb.append(" AND txx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "' AND v.file_size > 0 ");
		paramList.add(subscribedContent.getPublisherCode());
		sb.append("  AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND  b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		/*
		 * if (subscribedContent.getDocumentType() != null) { if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
		 * sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' ) "); }
		 * else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
		 * ||
		 * subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES))
		 * { sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' "); }
		 * else if
		 * (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS))
		 * { sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEOATLAS +
		 * "' "); } else { sb.append(" AND  b.content_type= ? ");
		 * paramList.add(subscribedContent.getDocumentType()); }
		 * 
		 * }
		 */
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
				sb.append(" AND ( b.content_type= '" + Constants.INFO_TYPE_BOOK + "' OR b.content_type= '"
						+ Constants.INFO_TYPE_VIDEOATLAS + "' ) ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)
					|| subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
				sb.append(" AND  b.content_type= '" + Constants.INFO_TYPE_VIDEO + "' ");
			} else {
				sb.append(" AND  b.content_type= ? ");
				paramList.add(subscribedContent.getDocumentType());
			}

		}

		sb.append(" GROUP BY subject_name");
		if (subscribedContent.getPubYear() == null && subscribedContent.getType() == null) {

			sb.append(" UNION ");
			sb.append(" SELECT px.subject_name as subject_name  , count(DISTINCT v.video_id) as subCount ");
			sb.append(" FROM  journal j JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

			sb.append(" JOIN  speciality_content sc ON (sc.generic_id = j.journal_id AND sc.content_type = '"
					+ Constants.ALERT_TYPE_JOURNAL + "' ) ");
			sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
			paramList.add(subscribedContent.getCiplaCategorySpeciality());
			sb.append(" JOIN  map_video_journal mvj ON mvj.journal_id =j.journal_id   ");
			sb.append(" JOIN video v ON ( v.video_id = mvj.video_id ) ");
			sb.append(" JOIN  journal_settings bs ON (j.journal_id = bs.journal_id AND bs.setting_name = '"
					+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
			sb.append(" JOIN publisher p ON ( p.publisher_id = j.publisher_id )  ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			sb.append(" JOIN map_journal_taxonomy mjt  ON ( j.journal_id = mjt.journal_id  ) ");
			sb.append(" JOIN taxonomy px ON  (mjt.taxonomy_id= px.taxonomy_id ");
			if (subscribedContent.getSubject() != null) {
				sb.append("  AND px.subject_name= ? ");
				paramList.add(subscribedContent.getSubject());
			}
			sb.append(" ) ");
			if (subscribedContent.getSpeciality() != null) {
				sb.append(" JOIN  map_journal_taxonomy mjtt ON ( j.journal_id = mjtt.journal_id  )");
				sb.append(" JOIN taxonomy tx ON (mjtt.parent_taxonomy_id= tx.taxonomy_id AND tx.subject_name= ? )");
				paramList.add(subscribedContent.getSpeciality());
			}
			if (subscribedContent.getAuthor() != null) {
				sb.append("  JOIN map_journal_editor_type mjet ON  mjet.journal_id = j.journal_id ");
				sb.append(
						" JOIN  map_journal_editor mje ON  mjet.journal_editor_type_id = mje.journal_editor_type_id ");
				sb.append(
						" JOIN editor e ON (mje.editor_id = e.editor_id and concat(e.first_name,' ',e.last_name) = ?  )");
				sb.append(" JOIN ref_editor_type ret ON ( mjet.editor_type_id = ret.editor_type_id ");
				sb.append(" AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "')");
				paramList.add(subscribedContent.getAuthor());
			}
			sb.append(" WHERE p.publisher_code = ? AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
					+ "' AND v.file_size > 0  ");
			paramList.add(subscribedContent.getPublisherCode());
			/*
			 * if (subscribedContent.getDocumentType() != null) {
			 * sb.append("	AND j.pub_type = ? ");
			 * paramList.add(subscribedContent.getDocumentType()); }
			 */
			if (subscribedContent.getDocumentType() != null) {
				if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					sb.append("	AND j.pub_type = '" + Constants.INFO_TYPE_VIDEO + "' ");
				} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEO)) {
					sb.append("	AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
				} else {
					sb.append("	AND j.pub_type = ? ");
					paramList.add(subscribedContent.getDocumentType());
				}
			}

			sb.append(" GROUP BY subject_name ");

		}
		sb.append("  )  as subject_name group by subject_name  ");
		return sb.toString();
	}

	public String ciplaSpecialityForArticle(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT DISTINCT tx.subject_name,  count(DISTINCT art.article_id) as subCount ");
		sb.append("  FROM article art  JOIN ref_access_type rat ON (art.access_type_id = rat.access_type_id) ");
		sb.append(
				"  JOIN ref_article_status ref ON (art.article_status_id = ref.article_status_id AND ref.article_status_name = 'Live') ");
		sb.append("  JOIN journal j ON (art.journal_id = j.journal_id) ");
		sb.append(
				"  LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='overview') ");
		sb.append(
				"  JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) JOIN subscription s ON (moj.subscription_id= s.subscription_id ) ");

		sb.append(" JOIN  speciality_content sc  ON (sc.generic_id = j.journal_id AND sc.content_type = '"
				+ Constants.INFO_TYPE_JOURNAL + "' ) ");
		sb.append(" JOIN speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append("  JOIN  map_article_taxonomy mjt ON ( mjt.article_id = art.article_id ) ");
		sb.append(" JOIN taxonomy tx ON (mjt.taxonomy_id= tx.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" AND tx.subject_name= ? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" JOIN map_article_taxonomy mjtt  ON ( art.article_id = mjtt.article_id  ) ");
			sb.append(" JOIN taxonomy px ON (mjtt.parent_taxonomy_id= px.taxonomy_id AND px.subject_name= ? ) ");
			paramList.add(subscribedContent.getSpeciality());
		}

		if (subscribedContent.getAuthor() != null) {

			sb.append(" JOIN map_article_author mau ON ( mau.article_id = art.article_id )");
			sb.append(
					" JOIN author au   ON ( mau.author_id = au.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append("  WHERE  art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			} else if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				sb.append(" AND j.pub_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
			} else {
				sb.append(" AND j.pub_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND YEAR(art.print_publish_date) =? ");
			paramList.add(subscribedContent.getPubYear());
		}
		sb.append("  Group by  subject_name ");
		return sb.toString();
	}

	/*
	 * public String filterCiplaVideoAtlasContent(SubscriptionContent
	 * subscribedContent, ArrayList<Object> paramList, String sortBy) {
	 * StringBuilder sb = new StringBuilder();
	 * 
	 * sb.
	 * append(" SELECT DISTINCT b.book_id as id,book_title as title,b.isbn as  scode,isbn as isbn,doi as doi ,book_logo as logo,"
	 * ); sb.
	 * append("  concat('Edition :',' ',edition) as edition,book_type as stype,publishing_year ,specon.content_type as content_type,"
	 * );
	 * sb.append("  rat.access_type as access_type,bs.setting_value as overview, ");
	 * sb.
	 * append("  (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality "
	 * ); sb.
	 * append("  FROM speciality spec, speciality_content sc WHERE spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? "
	 * ); paramList.add(subscribedContent.getCiplaCategorySpeciality()); sb.
	 * append("  AND sc.content_type ='Book') AS subject, (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality "
	 * ); sb.
	 * append("  from taxonomy tx inner join map_book_taxonomy  mbt on tx.taxonomy_id=mbt.parent_taxonomy_id "
	 * ); sb.
	 * append("  inner join book bk on bk.book_id=mbt.book_id join speciality_content sc  on bk.book_id = sc.generic_id "
	 * ); sb.
	 * append("  inner join speciality spec on  spec.speciality_id=sc.speciality_id where spec.speciality_name=  ? "
	 * ); paramList.add(subscribedContent.getCiplaCategorySpeciality()); sb.
	 * append("  AND sc.content_type ='Book' group by tx.subject_name limit 1) AS speciality,  "
	 * ); sb.
	 * append("  (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author"
	 * ); sb.
	 * append("  FROM map_book_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_id = b.book_id) AS AUTHORS, "
	 * ); sb.
	 * append("  (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors "
	 * ); sb.
	 * append("  FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors "
	 * );
	 * 
	 * sb.append(" FROM book_settings bs, publisher p ,book b  "); sb.
	 * append(" INNER JOIN speciality_content specon  ON (specon.generic_id=b.book_id AND specon.content_type = '"
	 * + Constants.INFO_TYPE_VIDEOATLAS + "') "); sb.
	 * append(" INNER JOIN speciality spec  ON ( spec.speciality_id=specon.speciality_id AND spec.speciality_name= ? ) "
	 * ); paramList.add(subscribedContent.getCiplaCategorySpeciality()); sb.
	 * append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  "
	 * );
	 * 
	 * if (subscribedContent.getSpeciality() != null) {
	 * sb.append(" JOIN  map_book_taxonomy mbt ON ( b.book_id = mbt.book_id  )");
	 * sb.
	 * append(" JOIN taxonomy tx ON (mbt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )"
	 * ); paramList.add(subscribedContent.getSpeciality()); } if
	 * (subscribedContent.getSubject() != null) {
	 * sb.append(" JOIN map_book_taxonomy mbtt  ON (b.book_id = mbtt.book_id)"); sb.
	 * append(" JOIN taxonomy px ON (mbtt.taxonomy_id = px.taxonomy_id AND px.subject_name = ? )"
	 * ); paramList.add(subscribedContent.getSubject()); } if
	 * (subscribedContent.getAuthor() != null) {
	 * sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) "); sb.
	 * append(" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )"
	 * ); paramList.add(subscribedContent.getAuthor()); } sb.
	 * append(" WHERE p.publisher_id = b.publisher_id  AND (b.book_id = bs.book_id AND bs.setting_name = '"
	 * + Constants.SETTING_NAME_OVERVIEW + "')  ");
	 * sb.append(" AND p.publisher_code = ?  AND b.publish_status = '" +
	 * Constants.ARTIFACT_STATUS_LIVE + "' ");
	 * paramList.add(subscribedContent.getPublisherCode()); if
	 * (subscribedContent.getPubYear() != null) {
	 * sb.append(" AND b.publishing_year=? ");
	 * paramList.add(subscribedContent.getPubYear()); } if
	 * (subscribedContent.getType() != null) { sb.append("	AND b.book_type=? ");
	 * paramList.add(subscribedContent.getType()); } if
	 * (subscribedContent.getDocumentType() != null) {
	 * sb.append("	AND b.content_type =? ");
	 * paramList.add(subscribedContent.getDocumentType()); } else {
	 * sb.append(" AND b.content_type = '" + Constants.INFO_TYPE_VIDEOATLAS +
	 * "'  "); }
	 * 
	 * //sb.append("  ) as videoAtlasCount "); return sb.toString(); }
	 */

	@Override
	public int getBookCasePurchaseCount(Long bookId, Long instituteId) {
		StringBuilder sb = new StringBuilder("SELECT count(mip.artifact_id) FROM map_institution_purchase mip ");
		sb.append(" JOIN book_case bk ON (bk.book_case_id = mip.artifact_id AND mip.artifact_type = '"
				+ Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND ");
		sb.append(
				" CASE WHEN mip.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		// sb.append("AND bk.publishing_year BETWEEN YEAR(mip.content_start_date) AND
		// YEAR(mip.content_end_date) ");
		sb.append(" AND bk.book_case_id = ? AND mip.institute_id = ? AND bk.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' AND mip.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE
				+ "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), bookId,
				instituteId);
	}

	public String filterCiplaBookCaseContent(SubscriptionContent subscribedContent, ArrayList<Object> paramList,
			String sortBy) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT  DISTINCT bc.book_case_id as id,bc.title as title,b.book_id as mainTitle,'' as cType ,b.isbn as  scode,isbn as isbn,doi as doi ,book_logo as logo, ");
		sb.append(
				" concat('Edition :',' ',edition) as edition,book_type as stype,publishing_year ,'Case' as content_type, rat.access_type as access_type,bs.setting_value as overview,");
		sb.append(
				" (SELECT GROUP_CONCAT(distinct spec.speciality_name SEPARATOR ',') AS speciality FROM speciality spec, speciality_content sc WHERE");
		sb.append(" spec.speciality_id = sc.speciality_id AND spec.speciality_name= ? AND sc.content_type ='"
				+ Constants.INFO_TYPE_BOOK + "') AS subject,");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(
				" (select GROUP_CONCAT(distinct tx.subject_name SEPARATOR ',') AS speciality from taxonomy tx inner join map_book_taxonomy  mbt");
		sb.append(
				" on tx.taxonomy_id=mbt.parent_taxonomy_id inner join book bk on bk.book_id=mbt.book_id join speciality_content sc ");
		sb.append(" on bk.book_id = sc.generic_id inner join speciality spec on  spec.speciality_id=sc.speciality_id");
		sb.append(" where spec.speciality_name= ? AND sc.content_type ='" + Constants.INFO_TYPE_BOOK
				+ "' group by tx.subject_name limit 1) AS speciality, ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());

		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', au.first_name,TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)))) SEPARATOR ', ') AS author  ");
		sb.append(
				" FROM map_book_case_author mba, author au WHERE au.author_id = mba.author_id AND mba.book_case_id = bc.book_case_id) AS AUTHORS,");
		sb.append(
				" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', ed.first_name,TRIM(CONCAT_WS(' ',ed.middle_name,ed.last_name)))) SEPARATOR ', ') AS editors");
		sb.append(
				" FROM map_book_editor mbe, editor ed WHERE ed.editor_id = mbe.editor_id AND mbe.book_id = b.book_id) AS editors ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(
					" FROM  speciality_content sc JOIN book_case bc ON (sc.generic_id=bc.book_case_id   AND sc.content_type = '"
							+ Constants.INFO_TYPE_VIDEOATLAS + "') ");
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(
					" FROM  speciality_content sc JOIN book_case  bc ON (sc.generic_id=bc.book_case_id   AND sc.content_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(
					" FROM  speciality_content sc JOIN map_book_case mbc  ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
							+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(
					" FROM  speciality_content sc JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id    AND (sc.content_type = '"
							+ Constants.INFO_TYPE_BOOK + "')) ");
		}
		sb.append("  JOIN book_case bc ON (mbc.book_case_id = bc.book_case_id) ");
		sb.append("  JOIN book b ON (b.book_id = mbc.book_id) ");
		// sb.append(" FROM speciality_content sc JOIN book b ON
		// (sc.generic_id=b.book_id AND (sc.content_type = '" + Constants.INFO_TYPE_BOOK
		// + "')) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? ) ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' )");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");

		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_case_taxonomy mbt ON ( mbt.book_case_id = bc.book_case_id ) ");
			sb.append(" JOIN taxonomy tx ON ( tx.taxonomy_id = mbt.taxonomy_id ");
			sb.append(" AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" JOIN map_case_taxonomy mctt ON ( mctt.book_case_id = bc.book_case_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mctt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mbaa ON (mbaa.book_case_id = bc.book_case_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mbaa.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bc.display_status ='"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}
		System.out.println("Case Data ==>" + sb.toString());
		return sb.toString();

	}

	public String ciplaDocumentTypeWithBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();

		sb.append(" SELECT count(1) as subCount, '" + Constants.INFO_TYPE_CASE
				+ "' as subValue from ( SELECT DISTINCT  bc.book_case_id as id ");
		sb.append(" FROM  speciality_content sc  ");
		sb.append(" JOIN map_book_case mbc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
				+ Constants.INFO_TYPE_BOOK + "')  ");
		sb.append(" JOIN book_case bc ON (mbc.book_case_id = bc.book_case_id) ");
		sb.append(" JOIN book b ON (b.book_id = mbc.book_id) ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		sb.append(" JOIN map_case_taxonomy mctt ON ( mctt.book_case_id = bc.book_case_id ) ");
		sb.append(" JOIN taxonomy txx ON ( mctt.parent_taxonomy_id = txx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {

			sb.append(" AND txx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append("  ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append(" JOIN map_book_taxonomy mbt  ON (b.book_id = mbt.book_id)");
			sb.append(" JOIN taxonomy px ON (mbt.taxonomy_id = px.taxonomy_id AND px.subject_name = ? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// paramList.add(subscribedContent.getAuthor());
		}

		sb.append("  WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				sb.append("	AND b.content_type = '" + Constants.INFO_TYPE_BOOK + "' ");
			} else {
				sb.append("	AND b.content_type = ? ");
				paramList.add(subscribedContent.getDocumentType());
			}
			/*
			 * sb.append("	AND b.content_type =? ");
			 * paramList.add(subscribedContent.getDocumentType());
			 */
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "'  ");
		}

		sb.append("  ) as bookCount ");
		return sb.toString();
	}

	public String ciplaAuthorForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author ,count(DISTINCT bc.book_case_id ) as authorCount ");
		sb.append(" FROM map_book_case_author mbca JOIN author au ON  au.author_id = mbca.author_id   ");
		sb.append(" JOIN book_case bc ON bc.book_case_id = mbca.book_case_id ");
		sb.append(" JOIN map_book_case mbc ON (mbc.book_case_id = bc.book_case_id)");
		sb.append(" JOIN book b ON (b.book_id = mbc.book_id)");

		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			sb.append(" JOIN  speciality_content sc  ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_VIDEOATLAS + "')  ");
			/*
			 * } else { sb.
			 * append(" JOIN  speciality_content sc  ON (sc.generic_id=b.book_id   AND sc.content_type = '"
			 * + Constants.INFO_TYPE_BOOK + "')  "); }
			 */
		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK)) {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_BOOK_SERIES)) {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=mbc.book_id   AND sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "')  ");

		} else {
			sb.append(" JOIN speciality_content sc ON (sc.generic_id=mbc.book_id   AND (sc.content_type = '"
					+ Constants.INFO_TYPE_BOOK + "'))  ");

		}
		// sb.append(" JOIN speciality_content sc ON (sc.generic_id=b.book_id AND
		// sc.content_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )  ");
		paramList.add(subscribedContent.getCiplaCategorySpeciality());
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  )");
			sb.append("	JOIN taxonomy tx ON (tx.taxonomy_id=mct.parent_taxonomy_id AND  tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" WHERE b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append(" AND bc.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null) {
			if (subscribedContent.getDocumentType().equals(Constants.INFO_TYPE_CASE)) {
				sb.append(" AND b.content_type ='" + Constants.INFO_TYPE_BOOK + "'");
			} else {
				sb.append(" AND b.content_type =? ");
				paramList.add(subscribedContent.getDocumentType());
			}
		} else {
			sb.append(" AND b.content_type <> '" + Constants.INFO_TYPE_VIDEOATLAS + "' ");
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}

		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =?");
			paramList.add(subscribedContent.getAuthor());
		}
		sb.append(" GROUP BY author  ");
		return sb.toString();
	}

	public String subscriptionContentCaseCount(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT * FROM (  ");
		sb.append(" SELECT  DISTINCT bc.book_case_id as book_case_id FROM book_case bc  ");
		sb.append("  LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append("  JOIN book b ON b.book_id = mbc.book_id ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append("  JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append("  JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append("  JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append("  JOIN map_case_taxonomy mtx ON mtx.book_case_id = bc.book_case_id ");
		sb.append("  JOIN taxonomy tx ON (mtx.taxonomy_id = tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");

		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_author mba ON (mba.book_id = b.book_id) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) = ? )");
			paramList.add(subscribedContent.getAuthor());
		}

		sb.append("  WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 ");
		sb.append(
				"  AND CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ELSE DATEDIFF( mip.license_end_date,CURRENT_DATE() ) >= 0 END ");
		sb.append("  AND mip.display_status= '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb.append(" AND b.content_type =? ");
			paramList.add(Constants.INFO_TYPE_BOOKCASE);
		} else {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(") as book_case_id ");
		return sb.toString();
	}

	public String authorForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT concat(au.first_name,' ',au.last_name)  AS author, count( DISTINCT bc.book_case_id ) as authorCount ");
		sb.append(" FROM map_book_author mba, author au , book_case bc ");
		sb.append(" LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "' ) ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		if (subscribedContent.getSpeciality() != null) {
			sb.append("	JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  )");
			sb.append("	JOIN taxonomy tx ON (tx.taxonomy_id=mct.parent_taxonomy_id AND  tx.subject_name= ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND  CASE WHEN mip.license_end_date  IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bc.display_status='"
				+ Constants.DISPLAY_STATUS_ACTIVE + "'    ");
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb.append(" AND b.content_type =? ");
			paramList.add(Constants.INFO_TYPE_BOOKCASE);
		}

		else {
			if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			} else {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id= ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id= ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getAuthor() != null) {
			sb.append(" AND concat(au.first_name,' ',au.last_name) =?");
			paramList.add(subscribedContent.getAuthor());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" and au.author_id = mba.author_id and mba.book_id = b.book_id ");
		sb.append(" GROUP BY author  ");
		return sb.toString();
	}

//SCHOLARSTOR-1673	
	public String specialityForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT DISTINCT  tt.subject_name, count(DISTINCT bc.book_case_id) as subCount FROM   book_case bc ");
		sb.append(" LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}

		sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
		sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	AND  tt.subject_name=? ");
			paramList.add(subscribedContent.getSubject());
		}
		sb.append(" ) ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append("  JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
			sb.append("  JOIN taxonomy tx ON (mct.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? )");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mba ON (mba.book_case_id = bc.book_case_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			// paramList.add(subscribedContent.getDocumentType());
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb.append(" AND b.content_type =? ");
			paramList.add(Constants.INFO_TYPE_BOOKCASE);
		} else {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		} /*
			 * else { if (subscribedContent.getUserId() != null &&
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
			 * toString())||
			 * subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
			 * toString()) ||
			 * subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
			 * toString()))) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); } else {
			 * sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK +
			 * "' OR b.content_type ='" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); } }
			 */
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" group by subject_name ");
		return sb.toString();
	}

//SCHOLARSTOR-1673	
	public String subjectForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT DISTINCT  tx.subject_name, count(DISTINCT bc.book_case_id) as subCount FROM   book_case bc ");
		sb.append(" LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id ");

		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')   ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id  ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}

		sb.append("  JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
		sb.append("  JOIN taxonomy tx ON (mct.parent_taxonomy_id = tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mba ON (mba.book_case_id = bc.book_case_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
			// paramList.add(subscribedContent.getAuthor());
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=?");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			// paramList.add(subscribedContent.getDocumentType());
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb.append(" AND b.content_type =? ");
			paramList.add(Constants.INFO_TYPE_BOOKCASE);
		} else {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		} /*
			 * else { if (subscribedContent.getUserId() != null &&
			 * (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.
			 * toString())||
			 * subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.
			 * toString()) ||
			 * subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.
			 * toString()))) { sb.append("	AND ( b.content_type ='" +
			 * Constants.INFO_TYPE_BOOK + "') "); } else {
			 * sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK +
			 * "' OR b.content_type ='" + Constants.INFO_TYPE_VIDEOATLAS + "' ) "); } }
			 */
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" group by subject_name ");
		return sb.toString();
	}

	public String yearForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(
				" SELECT   publishing_year as Jyear, count( DISTINCT bc.book_case_id) as yearCount FROM book_case bc ");
		sb.append(" LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' ) ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "') ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}
		sb.append("  JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
		sb.append("  JOIN taxonomy tx ON (mct.parent_taxonomy_id = tx.taxonomy_id ");
		if (subscribedContent.getSpeciality() != null) {
			sb.append(" AND tx.subject_name = ?");
			paramList.add(subscribedContent.getSpeciality());
		}
		sb.append(" ) ");
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mba ON (mba.book_case_id = bc.book_case_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
		}
		sb.append(" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append(" AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb.append(" AND b.content_type =? ");
			paramList.add(Constants.INFO_TYPE_BOOKCASE);
		} else {
			if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "') ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "') ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "') ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "') ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "') ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "') ");
			} else {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "' ) ");
			}
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append(" AND b.publishing_year=? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getType() != null) {
			sb.append(" AND b.book_type=? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ?  ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ?  ");
			paramList.add(subscribedContent.getInstituteId());
		}

		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by publishing_year ");
		return sb.toString();
	}

	public String typeForBookCase(SubscriptionContent subscribedContent, ArrayList<Object> paramList) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT   book_type as type, count(DISTINCT bc.book_case_id) as typeCount FROM   book_case bc ");
		sb.append(" LEFT JOIN map_book_case mbc ON mbc.book_case_id = bc.book_case_id ");
		sb.append(" JOIN book b ON b.book_id = mbc.book_id ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" JOIN user_artifact_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		} else {
			sb.append(" JOIN map_institution_purchase mip ON (b.book_id = mip.artifact_id AND mip.artifact_type = '"
					+ Constants.INFO_TYPE_BOOK + "') ");
		}
		sb.append(" JOIN  book_settings bs ON (b.book_id = bs.book_id AND bs.setting_name = '"
				+ Constants.SETTING_NAME_OVERVIEW + "' )   ");
		sb.append(" JOIN publisher p ON ( p.publisher_id = b.publisher_id AND b.publish_status='"
				+ Constants.ARTIFACT_STATUS_LIVE + "')  ");
		sb.append(" JOIN ref_access_type rat ON b.access_type_id = rat.access_type_id   ");
		if (subscribedContent.getUserId() != null
				&& (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())
						|| subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" JOIN user u ON (u.user_id = mip.user_id ) ");
		}

		if (subscribedContent.getSpeciality() != null) {
			sb.append("  JOIN map_case_taxonomy mct ON ( bc.book_case_id = mct.book_case_id  ) ");
			sb.append("  JOIN taxonomy tx ON (mct.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? ) ");
			paramList.add(subscribedContent.getSpeciality());
		}
		if (subscribedContent.getSubject() != null) {
			sb.append("	JOIN map_case_taxonomy mctt ON ( bc.book_case_id = mctt.book_case_id  )");
			sb.append("	JOIN taxonomy tt ON (tt.taxonomy_id=mctt.taxonomy_id and  tt.subject_name=? )");
			paramList.add(subscribedContent.getSubject());
		}
		if (subscribedContent.getAuthor() != null) {
			sb.append(" JOIN map_book_case_author mba ON (mba.book_case_id = bc.book_case_id ) ");
			sb.append(
					" JOIN author au ON (au.author_id = mba.author_id AND concat(au.first_name,' ',au.last_name) like '%"
							+ subscribedContent.getAuthor() + "%' )");
		}

		if (subscribedContent.getType() != null) {
			sb.append("	AND b.book_type= ? ");
			paramList.add(subscribedContent.getType());
		}
		if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
			sb.append(" AND b.content_type =? ");
			paramList.add("Book");
		} else if (subscribedContent.getDocumentType() != null
				&& !(subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)
						|| subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK))) {
			sb.append(" AND b.content_type =? ");
			paramList.add(subscribedContent.getDocumentType());

		} else if (subscribedContent.getDocumentType() != null
				&& subscribedContent.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb.append(" AND b.content_type =? ");
			paramList.add(Constants.INFO_TYPE_BOOKCASE);
		}

		else {
			if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "'  ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "'  ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "'  ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "'  ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "'  ) ");
			} else if (subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOK + "'  ) ");
			} else {
				sb.append("	AND ( b.content_type ='" + Constants.INFO_TYPE_BOOKCASE + "'  ) ");
			}
		}
		sb.append(
				" WHERE DATEDIFF(mip.license_start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mip.license_end_date  ");
		sb.append(" IS NULL THEN 1=1 ELSE DATEDIFF(mip.license_end_date,CURRENT_DATE()) >= 0 END ");
		sb.append("  AND mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (subscribedContent.getUserId() != null) {
			sb.append(" AND mip.user_id = ? ");
			paramList.add(subscribedContent.getUserId());
		} else {
			sb.append(" AND mip.institute_id = ? ");
			paramList.add(subscribedContent.getInstituteId());
		}
		if (subscribedContent.getPubYear() != null) {
			sb.append("AND  b.publishing_year= ? ");
			paramList.add(subscribedContent.getPubYear());
		}
		if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.SUNPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ENTPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORGANSPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.ORTHOPHARMA.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.IMEDICINE.toString().toUpperCase() + "'");
		} else if (subscribedContent.getUserId() != null
				&& subscribedContent.getUserType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
			sb.append("	AND u.customer_type='" + CustomerType.OBGYNPHARMA.toString().toUpperCase() + "'");
		}
		sb.append(" AND b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' group by book_type ");
		return sb.toString();
	}

	@Override
	public List<SubscriptionContent> getPubMetCitationTypeAndLogo(String articelId) {
		StringBuilder sb = new StringBuilder(
				"select Distinct cit.citation_type as pubCitation_type, cit.logo as pubCitation_logo, cit.base_url,mac.citation_code, ");
		sb.append(
				" mac.citation_id as citation_id from citation cit join map_article_citation mac on (cit.citation_id = mac.citation_id) ");
		sb.append(" join article art on (art. article_id = mac.article_id) where art. article_id = ?  ");
		sb.append(" and cit.display_status = '1' and cit.logo <> '' AND cit.logo IS NOT NULL ");

		Object[] arguments = new Object[] { articelId };

		List<SubscriptionContent> articleList = getJDBC().query(sb.toString(), arguments,
				new RowMapper<SubscriptionContent>() {
					@Override
					public SubscriptionContent mapRow(ResultSet rs, int rownumber) throws SQLException {
						SubscriptionContent subscriptionContent = new SubscriptionContent();
						subscriptionContent.setPubCitationType(rs.getString("pubCitation_type"));
						subscriptionContent.setPubCitationLogo(rs.getString("pubCitation_logo"));
						subscriptionContent.setPubBaseUrl(rs.getString("base_url"));
						subscriptionContent.setPubCitationCode(rs.getString("citation_code"));
						subscriptionContent.setPubCitationId(rs.getString("citation_id"));
						return subscriptionContent;
					}
				});
		if (CollectionUtils.isNotEmpty(articleList)) {
			return articleList;
		}
		return null;

	}

}