package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.IShoppingCartDAO;
import com.mps.common.model.LabelValue;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionPriceDTO;

@Repository("shoppingCartDAO")
public class ShoppingCartDAOImpl extends GenericDaoImpl<SubscriptionDTO, Long> implements IShoppingCartDAO, RowMapper<SubscriptionDTO> {

	public ShoppingCartDAOImpl() {
		super(SubscriptionDTO.class);
	}

	@Override
	public SubscriptionDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		SubscriptionDTO journalSubsciptionDTO = new SubscriptionDTO();
		journalSubsciptionDTO.setShoppingCartId(rs.getLong("shopping_cart_id"));
		journalSubsciptionDTO.setArticlePriceId(rs.getLong("article_price_id"));
		journalSubsciptionDTO.setPriceType(rs.getString("price_type"));
		journalSubsciptionDTO.setArticleTitle(rs.getString("title"));
		journalSubsciptionDTO.setDuration(rs.getInt("duration"));
		journalSubsciptionDTO.setSubscriptionCategory(rs.getString("subscription_type"));
		journalSubsciptionDTO.setDurationType(rs.getString("duration_type"));
		journalSubsciptionDTO.setArticlePrice(rs.getFloat("article_price"));
		journalSubsciptionDTO.setCurrencyId(rs.getInt("currency_id"));
		journalSubsciptionDTO.setCurSymbol(rs.getString("currency_symbol"));
		journalSubsciptionDTO.setSubjectId(rs.getInt("subject_id"));
		String artifactType = rs.getString("artifact_type");

		journalSubsciptionDTO.setArtifactType(artifactType);
		if (Constants.INFO_TYPE_JOURNAL.equals(artifactType)) {
			journalSubsciptionDTO.setJournalId(rs.getLong("artifact_id"));
		} else {
			journalSubsciptionDTO.setArticleId(rs.getLong("artifact_id"));
		}
		journalSubsciptionDTO.setPublisherId(rs.getLong("publisher_id"));
		return journalSubsciptionDTO;
	}

	@Override
	public String getTableName() {
		return "shopping_cart";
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
		return "*";
	}

	@Override
	public Long setCartItems(final SubscriptionDTO journalSubsciptionDTO, final Long userId, String sessionId) {

		StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM ");

		if (journalSubsciptionDTO.getJournalId() == 0) {
			sb.append(getTableName() + " WHERE artifact_id = " + journalSubsciptionDTO.getArticleId() + " AND session_id = '" + sessionId + "'");
		} else {
			sb.append(getTableName() + " WHERE artifact_id = " + journalSubsciptionDTO.getJournalId() + " AND session_id = '" + sessionId + "'");
		}

		List<Integer> journalSettingValue = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));
		int count = 0;
		if (journalSettingValue.size() > 0 && journalSettingValue.get(0) != null) {
			count = journalSettingValue.get(0);
		}
		if (count == 0) {
			StringBuilder insertQuery = new StringBuilder("INSERT INTO shopping_cart (");
			if (userId != null) {
				insertQuery.append("user_id, session_id, journal_code, country_code, subscription_type, duration, subscription_id, artifact_id, article_price, currency_id, artifact_type, duration_type) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)");
				if (journalSubsciptionDTO.getJournalId() == 0) {
					getJDBC().update(insertQuery.toString(), new Object[] { userId, sessionId, journalSubsciptionDTO.getJournalCode(), journalSubsciptionDTO.getCountryCode(), journalSubsciptionDTO.getSubscriptionCategory(), journalSubsciptionDTO.getDuration(), journalSubsciptionDTO.getSubsId(),
							journalSubsciptionDTO.getArticleId(), journalSubsciptionDTO.getArticlePrice(), journalSubsciptionDTO.getCurrencyId(), Constants.INFO_TYPE_ARTICLE, journalSubsciptionDTO.getDurationType() });
				} else {
					getJDBC().update(insertQuery.toString(), new Object[] { userId, sessionId, journalSubsciptionDTO.getJournalCode(), journalSubsciptionDTO.getCountryCode(), journalSubsciptionDTO.getSubscriptionCategory(), journalSubsciptionDTO.getDuration(), journalSubsciptionDTO.getSubsId(),
							journalSubsciptionDTO.getJournalId(), journalSubsciptionDTO.getArticlePrice(), journalSubsciptionDTO.getCurrencyId(), Constants.INFO_TYPE_JOURNAL, journalSubsciptionDTO.getDurationType() });
				}

			} else {
				insertQuery.append("session_id, journal_code, country_code, subscription_type, duration, subscription_id, artifact_id, article_price, currency_id, artifact_type, duration_type) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
				if (journalSubsciptionDTO.getJournalId() == 0) {
					getJDBC().update(insertQuery.toString(), new Object[] { sessionId, journalSubsciptionDTO.getJournalCode(), journalSubsciptionDTO.getCountryCode(), journalSubsciptionDTO.getSubscriptionCategory(), journalSubsciptionDTO.getDuration(), journalSubsciptionDTO.getSubsId(),
							journalSubsciptionDTO.getArticleId(), journalSubsciptionDTO.getArticlePrice(), journalSubsciptionDTO.getCurrencyId(), Constants.INFO_TYPE_ARTICLE, journalSubsciptionDTO.getDurationType() });
				} else {
					getJDBC().update(insertQuery.toString(), new Object[] { sessionId, journalSubsciptionDTO.getJournalCode(), journalSubsciptionDTO.getCountryCode(), journalSubsciptionDTO.getSubscriptionCategory(), journalSubsciptionDTO.getDuration(), journalSubsciptionDTO.getSubsId(),
							journalSubsciptionDTO.getJournalId(), journalSubsciptionDTO.getArticlePrice(), journalSubsciptionDTO.getCurrencyId(), Constants.INFO_TYPE_JOURNAL, journalSubsciptionDTO.getDurationType() });
				}
			}

			return getMaxShoppingCartId();
		} else {
			getJDBC().update("UPDATE shopping_cart SET article_price = ? WHERE artifact_id = ? AND session_id = ?", new Object[] { journalSubsciptionDTO.getArticlePrice(), journalSubsciptionDTO.getArticleId(), sessionId });
		}
		return 0L;
	}

	@Override
	public void deleteFromCart(Long shoppingCartId) {
		StringBuilder sql = new StringBuilder("DELETE FROM shopping_cart WHERE shopping_cart_id = ?");
		getJDBC().update(sql.toString(), new Object[] { shoppingCartId });
	}

	@Override
	public void updateUserIdAndSession(long userId, String newSessionid, String sessionId) {
		StringBuilder sb = new StringBuilder("UPDATE shopping_cart SET session_id = ?,user_id = ? WHERE session_id = ?");
		getJDBC().update(sb.toString(), new Object[] { newSessionid, userId, sessionId });
	}

	@Override
	public void removeCartItems(String shoppingCartIds) {
		StringBuilder sb = new StringBuilder("DELETE FROM shopping_cart WHERE shopping_cart_id IN (?)");
		getJDBC().update(sb.toString(), new Object[] { shoppingCartIds });
	}

	@Override
	public void deleteFromCart(SubscriptionDTO journalSubsciptionDTO, Long userId) {
		StringBuilder sql = new StringBuilder();
		if (!StringUtils.isBlank(journalSubsciptionDTO.getJournalCode())) {
			sql.append("DELETE FROM " + getTableName() + " WHERE user_id ='" + userId + "' AND journal_code='" + journalSubsciptionDTO.getJournalCode() + "'");
		} else {
			sql.append("DELETE FROM " + getTableName() + " WHERE user_id ='" + userId + "'");
		}
		getJDBC().update(sql.toString());

	}

	@Override
	public List<SubscriptionDTO> getCartItemsByArticleId(Long userId) {
		StringBuilder sb = new StringBuilder("SELECT vap.article_price_id, vap.price_type, rc.currency_id, vap.subject_id,a.title, a.publisher_id, sc.shopping_cart_id, sc.article_price, sc.artifact_type, sc.artifact_id, sc.duration, sc.duration_type, sc.subscription_type , rc.currency_symbol ");
		sb.append("FROM shopping_cart sc JOIN article a ON a.article_id = sc.artifact_id JOIN varticlepurchase vap ON sc.artifact_id = vap.article_id AND sc.artifact_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
		sb.append("JOIN ref_currency rc ON rc.currency_id = sc.currency_id WHERE user_id = ?");
		return getJDBC().query(sb.toString(), this, userId);
	}

	@Override
	public List<SubscriptionDTO> getCartItemsBySubjectId(Long userId) {
		StringBuilder sb = new StringBuilder("SELECT vap.article_price_id, vap.price_type, rc.currency_id,vap.subject_id, a.title, a.publisher_id, sc.shopping_cart_id, sc.article_price, sc.artifact_type, sc.artifact_id, sc.duration, sc.duration_type, sc.subscription_type , rc.currency_symbol ");
		sb.append("FROM shopping_cart sc JOIN article a ON a.article_id = sc.artifact_id JOIN map_article_taxonomy map ON map.article_id = a.article_id ");
		sb.append("JOIN varticlepurchase vap ON map.taxonomy_id = vap.subject_id JOIN ref_currency rc ON rc.currency_id = sc.currency_id WHERE vap.article_id IS NULL AND user_id = ?");
		return getJDBC().query(sb.toString(), this, userId);
	}

	@Override
	public List<SubscriptionDTO> getCartItemsByPublisherId(Long userId) {
		StringBuilder sb = new StringBuilder("SELECT vap.article_price_id, vap.price_type, rc.currency_id, vap.subject_id,a.publisher_id, a.title, sc.shopping_cart_id, sc.article_price, sc.artifact_type, sc.artifact_id, sc.duration, sc.duration_type, sc.subscription_type , rc.currency_symbol ");
		sb.append("FROM shopping_cart sc JOIN article a ON a.article_id = sc.artifact_id JOIN varticlepurchase vap ON a.publisher_id = vap.publisher_id ");
		sb.append("JOIN ref_currency rc ON rc.currency_id = sc.currency_id WHERE vap.article_id IS NULL AND vap.subject_id IS NULL AND user_id = ?");
		return getJDBC().query(sb.toString(), this, userId);
	}

	@Override
	public Long getCustomerOrderId(Long userId) {
		StringBuilder sb = new StringBuilder("SELECT MAX(order_number) FROM customer_order ");
		sb.append("WHERE order_id IN (SELECT MAX(order_id) FROM customer_order WHERE user_id = ?)");
		List<Long> maxId = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), userId);
		if (maxId != null && !maxId.isEmpty() && maxId.get(0) != null) {
			return maxId.get(0);
		}
		return 0L;
	}

	@Override
	public List<Long> getShoppingCartIds(String sessionId) {
		List<Long> shoppingCartIds = getJDBC().query("SELECT shopping_cart_id FROM shopping_cart WHERE session_id =?", new SingleColumnRowMapper<Long>(Long.class), sessionId);
		if (shoppingCartIds != null && !shoppingCartIds.isEmpty()) {
			return shoppingCartIds;
		}
		return null;
	}

	@Override
	public Long getArticleIdByArticleDoi(String articleDoi) {
		List<Long> articleIds = getJDBC().query("SELECT article_id FROM article WHERE article_doi = ? AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'", new SingleColumnRowMapper<Long>(Long.class), articleDoi);
		if (articleIds != null && !articleIds.isEmpty() && articleIds.get(0) != null) {
			return articleIds.get(0);
		}
		return null;
	}

	@Override
	public List<LabelValue> getCartArticleItems(String cartIds) {
		String[] cartId = cartIds.split(",");
		StringBuilder sb = new StringBuilder("SELECT sc.shopping_cart_id, sc.journal_code, art.article_doi ");
		sb.append("FROM article art, shopping_cart sc ");
		sb.append("WHERE art.article_id = sc.artifact_id AND sc.artifact_type = '" + Constants.INFO_TYPE_ARTICLE + "' AND sc.shopping_cart_id IN (:shoppingCartId)");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("shoppingCartId", Arrays.asList(cartId));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue lableValue = new LabelValue();
				lableValue.setLabel(rs.getString("journal_code"));
				lableValue.setValue(rs.getString("shopping_cart_id") + "~~~" + rs.getString("article_doi"));
				return lableValue;
			}
		});
	}

	@Override
	public boolean updateCartItems(Long userId, String newSessionId, String addCartItemIds) {
		String[] cartId = addCartItemIds.split(",");
		boolean updated = false;
		StringBuilder sb = new StringBuilder("UPDATE shopping_cart SET session_id = :sessionId, user_id = :userId WHERE shopping_cart_id IN (:shoppingCartId)");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("shoppingCartId", Arrays.asList(cartId));
		parameters.addValue("sessionId", newSessionId);
		parameters.addValue("userId", userId);
		int updateCount = namedParameterJdbcTemplate.update(sb.toString(), parameters);
		if (updateCount > 0) {
			updated = true;
		}
		return updated;
	}

	@Override
	public boolean removeCartItem(String removeArticleIds) {
		String[] cartId = removeArticleIds.split(",");
		boolean updated = false;
		String sqlDelete = "DELETE FROM shopping_cart WHERE shopping_cart_id IN (:shoppingCartId)";
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("shoppingCartId", Arrays.asList(cartId));
		int updateCount = namedParameterJdbcTemplate.update(sqlDelete, parameters);
		if (updateCount > 0) {
			updated = true;
		}
		return updated;
	}

	@Override
	public List<SubscriptionDTO> getCartItemsByShoppingCartIds(String addCartItemIds) {
		String[] cartId = addCartItemIds.split(",");
		StringBuilder sb = new StringBuilder("SELECT sc.shopping_cart_id, sc.artifact_id, art.title, art.publisher_id, sc.article_price, rc.currency_id, rc.currency_symbol, tx.taxonomy_id ");
		sb.append("FROM shopping_cart sc, article art, ref_currency rc, map_article_taxonomy tx ");
		sb.append("WHERE tx.article_id = art.article_id AND art.article_id = sc.artifact_id AND sc.artifact_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
		sb.append("AND rc.currency_id = sc.currency_id AND shopping_cart_id IN (:shoppingCartId)");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("shoppingCartId", Arrays.asList(cartId));

		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<SubscriptionDTO>() {
			@Override
			public SubscriptionDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubscriptionDTO subsDTO = new SubscriptionDTO();
				subsDTO.setShoppingCartId(rs.getLong("shopping_cart_id"));
				subsDTO.setArticleTitle(rs.getString("title"));
				subsDTO.setArticlePrice(rs.getFloat("article_price"));
				subsDTO.setCurrencyId(rs.getInt("currency_id"));
				subsDTO.setCurSymbol(rs.getString("currency_symbol"));
				subsDTO.setPublisherId(rs.getLong("publisher_id"));
				subsDTO.setArticleId(rs.getLong("artifact_id"));
				subsDTO.setSubjectId(rs.getInt("taxonomy_id"));
				return subsDTO;
			}
		});
	}

	private Long getMaxShoppingCartId() {
		List<Long> shoppingCartIds = getJDBC().query("SELECT MAX(shopping_cart_id) FROM shopping_cart", new SingleColumnRowMapper<Long>(Long.class));
		if (shoppingCartIds != null && !shoppingCartIds.isEmpty() && shoppingCartIds.get(0) != null) {
			return shoppingCartIds.get(0);
		}
		return null;
	}

	// Article Data Saving

	public Long addCartItems(final ArticlePriceDTO articlePriceDTO, final Long userId, String sessionId) {

		StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM ");
		Long artifactId;
		if (Constants.INFO_TYPE_ARTICLE.equals(articlePriceDTO.getArtifactType())) {
			sb.append(getTableName() + " WHERE artifact_id = " + articlePriceDTO.getArticleId() + " AND session_id = '" + sessionId + "'");
			artifactId = articlePriceDTO.getArticleId();
		} else {
			sb.append(getTableName() + " WHERE artifact_id = " + articlePriceDTO.getJournalId() + " AND session_id = '" + sessionId + "'");
			artifactId = articlePriceDTO.getJournalId();
		}

		int count = 0;
		List<Integer> journalSettingValue = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));
		if (!journalSettingValue.isEmpty() && journalSettingValue.get(0) != null) {
			count = journalSettingValue.get(0);
		}
		if (count == 0) {
			StringBuilder insertQuery = new StringBuilder("INSERT INTO shopping_cart (");
			if (userId != null) {
				insertQuery.append("user_id, session_id, journal_code, country_code, subscription_type, duration, artifact_id, article_price, currency_id, artifact_type, duration_type) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
				if (Constants.INFO_TYPE_ARTICLE.equals(articlePriceDTO.getArtifactType())) {
					getJDBC().update(insertQuery.toString(), userId, sessionId, articlePriceDTO.getJournalCode(), articlePriceDTO.getCountryCode(), articlePriceDTO.getSubscriptionCategory(), articlePriceDTO.getDuration(), articlePriceDTO.getArticleId(), articlePriceDTO.getArticlePrice(), articlePriceDTO.getCurrencyId(), Constants.INFO_TYPE_ARTICLE, articlePriceDTO.getDurationType());
				} else {
					getJDBC().update(insertQuery.toString(), userId, sessionId, articlePriceDTO.getJournalCode(), articlePriceDTO.getCountryCode(), articlePriceDTO.getSubscriptionCategory(), articlePriceDTO.getDuration(), articlePriceDTO.getJournalId(), articlePriceDTO.getArticlePrice(), articlePriceDTO.getCurrencyId(), Constants.INFO_TYPE_JOURNAL, articlePriceDTO.getDurationType());
				}
			} else {
				insertQuery.append("session_id, journal_code, country_code, subscription_type, duration, artifact_id, article_price, currency_id, artifact_type, duration_type) VALUES (?,?,?,?,?,?,?,?,?,?)");
				if (Constants.INFO_TYPE_ARTICLE.equals(articlePriceDTO.getArtifactType())) {
					getJDBC().update(insertQuery.toString(), sessionId, articlePriceDTO.getJournalCode(), articlePriceDTO.getCountryCode(), articlePriceDTO.getSubscriptionCategory(), articlePriceDTO.getDuration(), articlePriceDTO.getArticleId(), articlePriceDTO.getArticlePrice(), articlePriceDTO.getCurrencyId(), Constants.INFO_TYPE_ARTICLE, articlePriceDTO.getDurationType());
				} else {
					getJDBC().update(insertQuery.toString(), sessionId, articlePriceDTO.getJournalCode(), articlePriceDTO.getCountryCode(), articlePriceDTO.getSubscriptionCategory(), articlePriceDTO.getDuration(), articlePriceDTO.getJournalId(), articlePriceDTO.getArticlePrice(), articlePriceDTO.getCurrencyId(), Constants.INFO_TYPE_JOURNAL, articlePriceDTO.getDurationType());
				}
			}

			return getMaxShoppingCartId();
		} else {
			getJDBC().update("UPDATE shopping_cart SET article_price = ? WHERE artifact_id = ? AND session_id = ?", articlePriceDTO.getArticlePrice(), artifactId, sessionId);
			StringBuilder ss = new StringBuilder("SELECT shopping_cart_id FROM shopping_cart WHERE artifact_id = ? AND session_id = ?");
			List<Long> shoppingCartIds = getJDBC().query(ss.toString(), new SingleColumnRowMapper<Long>(Long.class), artifactId, sessionId);
			if (!shoppingCartIds.isEmpty() && shoppingCartIds.get(0) != null) {
				return shoppingCartIds.get(0);
			}

		}
		return 0L;
	}

	@Override
	public List<ArticlePriceDTO> getArticleCartItemsByShoppingCartIds(String addCartItemIds) {
		String[] cartId = addCartItemIds.split(",");
		StringBuilder sb = new StringBuilder("SELECT sc.shopping_cart_id, (CASE WHEN sc.artifact_type = 'Article' THEN 'Pay Per View' ELSE 'Period Based' END) AS price_type, sc.artifact_id, art.title, art.publisher_id, rrcm.region_id, sc.article_price, rc.currency_id, rc.currency_symbol, tx.taxonomy_id ");
		sb.append("FROM shopping_cart sc, article art, ref_currency rc, map_article_taxonomy tx, publisher p, ref_region_country_map rrcm ");
		sb.append("WHERE art.publisher_id = p.publisher_id AND p.country_id = rrcm.country_id AND tx.article_id = art.article_id ");
		sb.append("AND art.article_id = sc.artifact_id AND sc.artifact_type = '" + Constants.INFO_TYPE_ARTICLE + "' AND rc.currency_id = sc.currency_id AND shopping_cart_id IN (:shoppingCartId)");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("shoppingCartId", Arrays.asList(cartId));

		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<ArticlePriceDTO>() {
			@Override
			public ArticlePriceDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				ArticlePriceDTO articlePriceDTO = new ArticlePriceDTO();
				articlePriceDTO.setShoppingCartId(rs.getLong("shopping_cart_id"));
				articlePriceDTO.setArticleTitle(rs.getString("title"));
				articlePriceDTO.setArticlePrice(rs.getFloat("article_price"));
				articlePriceDTO.setCurrencyId(rs.getInt("currency_id"));
				articlePriceDTO.setCurSymbol(rs.getString("currency_symbol"));
				articlePriceDTO.setPublisherId(rs.getLong("publisher_id"));
				articlePriceDTO.setArticleId(rs.getLong("artifact_id"));
				articlePriceDTO.setSubjectId(rs.getInt("taxonomy_id"));
				articlePriceDTO.setRegionId(rs.getLong("region_id"));
				articlePriceDTO.setPriceType(rs.getString("price_type"));
				return articlePriceDTO;
			}
		});
	}

	@Override
	public void deleteArticleFromCart(Long articleId, long userId) {
		StringBuilder sql = new StringBuilder();
		sql.append("DELETE FROM " + getTableName() + " WHERE user_id = '" + userId + "' AND artifact_id = " + articleId);
		getJDBC().update(sql.toString());

	}

	@Override
	public List<ArticlePriceDTO> getArticleCartItems(Long userId) {

		StringBuilder sb = new StringBuilder("SELECT a.article_doi, sc.shopping_cart_id, a.title, sc.duration, sc.subscription_type, sc.duration_type, sc.article_price,  a.publisher_id,  ");
		sb.append("rc.currency_id, rc.currency_symbol, mat.taxonomy_id AS subject_id, sc.artifact_type, sc.artifact_id, a.publisher_id, j.journal_code, ");
		sb.append("(CASE WHEN sc.artifact_type = 'Article' THEN 'Pay Per View' ELSE 'Period Based' END) AS price_type ");
		sb.append("FROM article a, map_article_taxonomy mat, shopping_cart sc, ref_currency rc, journal j ");
		sb.append("WHERE a.article_id = sc.artifact_id AND a.journal_id = j.journal_id AND a.article_id = mat.article_id AND rc.currency_id = sc.currency_id AND user_id = ?");

		return getJDBC().query(sb.toString(), new RowMapper<ArticlePriceDTO>() {
			@Override
			public ArticlePriceDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				ArticlePriceDTO articlePriceDTO = new ArticlePriceDTO();
				articlePriceDTO.setShoppingCartId(rs.getLong("shopping_cart_id"));
				articlePriceDTO.setPriceType(rs.getString("price_type"));
				articlePriceDTO.setJournalCode(rs.getString("journal_code"));
				articlePriceDTO.setArticleTitle(rs.getString("title"));
				articlePriceDTO.setArticleDoi(rs.getString("article_doi"));
				articlePriceDTO.setDuration(rs.getInt("duration"));
				articlePriceDTO.setSubscriptionCategory(rs.getString("subscription_type"));
				articlePriceDTO.setDurationType(rs.getString("duration_type"));
				articlePriceDTO.setArticlePrice(rs.getFloat("article_price"));
				articlePriceDTO.setCurrencyId(rs.getInt("currency_id"));
				articlePriceDTO.setCurSymbol(rs.getString("currency_symbol"));
				articlePriceDTO.setSubjectId(rs.getInt("subject_id"));
				String artifactType = rs.getString("artifact_type");

				articlePriceDTO.setArtifactType(artifactType);
				if (Constants.INFO_TYPE_JOURNAL.equals(artifactType)) {
					articlePriceDTO.setJournalId(rs.getLong("artifact_id"));
				} else {
					articlePriceDTO.setArticleId(rs.getLong("artifact_id"));
				}
				articlePriceDTO.setPublisherId(rs.getLong("publisher_id"));
				return articlePriceDTO;
			}
		}, userId);
	}

	@Override
	public List<SubscriptionPriceDTO> addBookToCart(long userId, String sessionId, String artifactPriceId, SubscriptionPriceDTO subscriptionPriceDTO) {

		StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM ");
		sb.append(getTableName() + " WHERE artifact_price_id = ? AND session_id = ?");

		List<Integer> journalSettingValue = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), new Object[] { artifactPriceId, sessionId });
		int count = 0;
		if (journalSettingValue.size() > 0 && journalSettingValue.get(0) != null) {
			count = journalSettingValue.get(0);
		}

		StringBuilder sbb = new StringBuilder("SELECT book_id FROM book WHERE isbn = ?");
		List<Integer> bookIds = getJDBC().query(sbb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), new Object[] { subscriptionPriceDTO.getArtifactCode() });
		int bookId = 0;
		if (bookIds.size() > 0 && bookIds.get(0) != null) {
			bookId = bookIds.get(0);
		}

		if (count == 0) {
			StringBuilder insertQuery = new StringBuilder("INSERT INTO shopping_cart (");
			insertQuery.append("user_id, session_id, region_id, artifact_type, artifact_id, artifact_format_id, price_category_id, price_type_id, artifact_price_id) ");
			insertQuery.append("VALUES (?,?,?,?,?,?,?,?,?)");
			getJDBC().update(insertQuery.toString(), new Object[] { userId, sessionId, subscriptionPriceDTO.getRegionId(), subscriptionPriceDTO.getArtifactType(), bookId, subscriptionPriceDTO.getArtifactFormatId(), subscriptionPriceDTO.getSubscriptionCategoryId(),
					subscriptionPriceDTO.getPriceTypeId(), artifactPriceId });
		}

		return getShoppingCartItems(userId, sessionId);
	}

	@Override
	public List<SubscriptionPriceDTO> getShoppingCartItems(long userId, String sessionId) {
		StringBuilder sb = new StringBuilder("SELECT shopping_cart_id, region_name, subscription_category_name, artifact_title, price_type, price, artifact_format, currency_code, pubyear ");
		sb.append("FROM fetch_shopping_cart_item WHERE session_id = ? AND status='N' ");
		return getJDBC().query(sb.toString(), new RowMapper<SubscriptionPriceDTO>() {
			@Override
			public SubscriptionPriceDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
				subscriptionPriceDTO.setShoppingCartId(rs.getLong("shopping_cart_id"));
				subscriptionPriceDTO.setCountryCode(rs.getString("region_name"));
				subscriptionPriceDTO.setSubscriptionCategory(rs.getString("subscription_category_name"));
				subscriptionPriceDTO.setArtifactTitle(rs.getString("artifact_title"));
				subscriptionPriceDTO.setPriceType(rs.getString("price_type"));
				subscriptionPriceDTO.setPrice(rs.getLong("price"));
				subscriptionPriceDTO.setArtifactFormat(rs.getString("artifact_format"));
				subscriptionPriceDTO.setCurSymbol(rs.getString("currency_code"));
				subscriptionPriceDTO.setYear(rs.getInt("pubyear"));

				return subscriptionPriceDTO;
			}
		}, sessionId);
	}

	@Override
	public List<SubscriptionPriceDTO> addArtifactToCart(long userId, String sessionId, String artifactPriceId, SubscriptionPriceDTO subscriptionPriceDTO,String operation) {
		if(!operation.equals("Remove")) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM ");
		sb.append(getTableName() + " WHERE artifact_price_id = ? AND session_id = ? AND artifact_type = ? AND artifact_id = ? AND year = ? AND status=?  ");

		List<Integer> journalSettingValue = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), new Object[] { artifactPriceId, sessionId, subscriptionPriceDTO.getArtifactType(), subscriptionPriceDTO.getArtifactId(), subscriptionPriceDTO.getYear(),"N" });
		int count = 0;
		if (journalSettingValue.size() > 0 && journalSettingValue.get(0) != null) {
			count = journalSettingValue.get(0);
		}

		if (count == 0) {
			StringBuilder insertQuery = new StringBuilder("INSERT INTO shopping_cart (");
			insertQuery.append("user_id, session_id, region_id, artifact_type, artifact_id, artifact_format_id, price_category_id, artifact_price_id, year,status) ");
			insertQuery.append("VALUES (?,?,?,?,?,?,?,?,?,?)");
			getJDBC().update(insertQuery.toString(), new Object[] { userId, sessionId, subscriptionPriceDTO.getRegionId(), subscriptionPriceDTO.getArtifactType(), subscriptionPriceDTO.getArtifactId(), subscriptionPriceDTO.getArtifactFormatId(), subscriptionPriceDTO.getSubscriptionCategoryId(),
					artifactPriceId, subscriptionPriceDTO.getYear(),"N" });
		}
		}
		return getShoppingCartItems(userId, sessionId);
	}

	@Override
	public int checkArtifactAvailabilityToCart(long userId, String sessionId, String artifactPriceId, SubscriptionPriceDTO subscriptionPriceDTO) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(1) FROM ");
		sb.append(getTableName() + " WHERE artifact_price_id = ? AND session_id = ? AND artifact_type = ? AND artifact_id = ? AND year = ? AND status=? ");

		List<Integer> journalSettingValue = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), new Object[] { artifactPriceId, sessionId, subscriptionPriceDTO.getArtifactType(), subscriptionPriceDTO.getArtifactId(), subscriptionPriceDTO.getYear(),"N" });
		int count = 0;
		if (journalSettingValue.size() > 0 && journalSettingValue.get(0) != null) {
			count = journalSettingValue.get(0);
		}

		return count;
	}

	@Override
	public int isAlreadyPayment(String sessionId,String paymentId) {
			StringBuilder sb = new StringBuilder("SELECT COUNT(1) FROM ");
			sb.append(getTableName() + " WHERE session_id = ? AND pay_id =? AND payment_status =?");

			List<Integer> check = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), new Object[] { sessionId,paymentId,"success" });
			int count = 0;
			if (check.size() > 0 && check.get(0) != null) {
				count = check.get(0);
			}
			return count;
		}

}
