package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.book.model.BookFormat;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.model.LabelValue;
import com.mps.common.model.PriceType;
import com.mps.journal.dao.SubscriptionPriceDAO;
import com.mps.journal.model.SubscriptionPriceDTO;

@Repository("subscriptionPriceDAO")
public class SubscriptionPriceDAOImpl extends GenericDaoImpl<SubscriptionPriceDTO, Long> implements SubscriptionPriceDAO, RowMapper<SubscriptionPriceDTO> {

	public SubscriptionPriceDAOImpl() {
		super(SubscriptionPriceDTO.class);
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
	public SubscriptionPriceDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
		subscriptionPriceDTO.setPublisherId(rs.getLong("publisher_id"));
		subscriptionPriceDTO.setPrice(rs.getFloat("price"));
		subscriptionPriceDTO.setCurSymbol(rs.getString("currency_symbol"));
		subscriptionPriceDTO.setCurrencyId(rs.getInt("currency_id"));
		subscriptionPriceDTO.setDuration(rs.getInt("access_period"));
		subscriptionPriceDTO.setDurationType(rs.getString("access_period_type"));
		subscriptionPriceDTO.setRegionId(rs.getLong("region_id"));
		subscriptionPriceDTO.setPriceType(rs.getString("price_type"));
		return subscriptionPriceDTO;
	}

	@Override
	public List<SubscriptionPriceDTO> getArticlePriceByTypes(String infoTypeArticle, Long id, long regionId) {

		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, ");
		sb.append("map.access_period, map.access_period_type, mrp.region_id, rpt.price_type ");
		sb.append("FROM map_artifact_price map, map_artifact_region_price mrp, ref_currency rc, ref_price_type rpt ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date ");
		sb.append("AND rc.currency_id = mrp.currency_id AND mrp.artifact_price_id = map.artifact_price_id ");
		sb.append("AND rpt.price_type_id = map.price_type_id  ");
		sb.append("AND map.artifact_type = '" + Constants.INFO_TYPE_ARTICLE + "' AND map.level_artifact_id = ? AND mrp.region_id = ? ");

		if (Constants.INFO_TYPE_ARTICLE.equals(infoTypeArticle)) {
			sb.append("AND map.price_level = '" + Constants.INFO_TYPE_ARTICLE + "' ");
		} else if (Constants.INFO_TYPE_JOURNAL.equals(infoTypeArticle)) {
			sb.append("AND map.price_level = '" + Constants.INFO_TYPE_JOURNAL + "' ");
		} else {
			sb.append("AND map.price_level = '" + Constants.INFO_TYPE_PUBLISHER + "' ");
		}

		sb.append("AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<SubscriptionPriceDTO> subscriptionPriceDTO = getJDBC().query(sb.toString(), new Object[] { id, regionId }, this);

		if (subscriptionPriceDTO != null && !subscriptionPriceDTO.isEmpty()) {
			return subscriptionPriceDTO;
		}
		return null;

	}

	@Override
	public List<SubscriptionPriceDTO> getJournalPriceByType(long journalId) {

		StringBuilder sb = new StringBuilder("SELECT subs.publisher_id, sp.price, rc.currency_symbol, rc.currency_id, rc.currency_code, sp.region_id, rsc.subscription_category_id, ");
		sb.append("rsc.subscription_category_name, rsf.format_name FROM subscription subs, subscription_price sp, ref_currency rc, ");
		sb.append("ref_subscription_category rsc, map_offer_journal moj, map_subscription_format msf, ref_subscription_format rsf ");
		sb.append("WHERE CURDATE() BETWEEN subs.effective_start_date AND subs.effective_end_date AND sp.subscription_id = subs.subscription_id AND rc.currency_id = sp.currency_id ");
		sb.append("AND rsc.subscription_category_id = subs.subscription_category_id AND moj.subscription_id = subs.subscription_id AND msf.subscription_id = subs.subscription_id ");
		sb.append("AND rsf.format_id = msf.format_id AND subs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND moj.journal_id = ?");

		List<SubscriptionPriceDTO> subscriptionPriceList = getJDBC().query(sb.toString(), new RowMapper<SubscriptionPriceDTO>() {
			@Override
			public SubscriptionPriceDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
				subscriptionPriceDTO.setPublisherId(rs.getLong("publisher_id"));
				subscriptionPriceDTO.setPrice(rs.getFloat("price"));
				subscriptionPriceDTO.setCurSymbol(rs.getString("currency_symbol"));
				subscriptionPriceDTO.setCurrencyId(rs.getInt("currency_id"));
				subscriptionPriceDTO.setCurrencyCode(rs.getString("currency_code"));
				subscriptionPriceDTO.setRegionId(rs.getLong("region_id"));
				subscriptionPriceDTO.setSubscriptionCategory(rs.getString("subscription_category_name"));
				subscriptionPriceDTO.setSubscriptionCategoryId(rs.getInt("subscription_category_id"));
				subscriptionPriceDTO.setArtifactFormat(rs.getString("format_name"));
				return subscriptionPriceDTO;
			}
		}, journalId);
		if (subscriptionPriceList != null && !subscriptionPriceList.isEmpty()) {
			return subscriptionPriceList;
		}
		return null;
	}

	@Override
	public List<SubscriptionPriceDTO> getBookPrice(long bookId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, marp.price, rc.currency_symbol, rc.currency_id, marp.region_id, rbf.book_format ");
		sb.append("FROM map_artifact_price map, map_artifact_region_price marp, ref_currency rc, ref_book_format rbf ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date AND rbf.book_format_id = map.artifact_format_id ");
		sb.append("AND rc.currency_id = marp.currency_id AND marp.artifact_price_id = map.artifact_price_id ");
		sb.append("AND map.artifact_type = '" + Constants.INFO_TYPE_BOOK + "' AND price_level = '" + Constants.INFO_TYPE_BOOK + "' ");
		sb.append("AND map.artifact_id = ? AND marp.region_id = ? AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<SubscriptionPriceDTO> subscriptionPriceDTO = getJDBC().query(sb.toString(), new RowMapper<SubscriptionPriceDTO>() {
			@Override
			public SubscriptionPriceDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
				subscriptionPriceDTO.setPublisherId(rs.getLong("publisher_id"));
				subscriptionPriceDTO.setPrice(rs.getFloat("price"));
				subscriptionPriceDTO.setCurSymbol(rs.getString("currency_symbol"));
				subscriptionPriceDTO.setCurrencyId(rs.getInt("currency_id"));
				subscriptionPriceDTO.setRegionId(rs.getLong("region_id"));
				subscriptionPriceDTO.setArtifactFormat(rs.getString("book_format"));
				return subscriptionPriceDTO;
			}
		}, new Object[] { bookId, regionId });
		if (subscriptionPriceDTO != null && !subscriptionPriceDTO.isEmpty()) {
			return subscriptionPriceDTO;
		}
		return null;
	}

	@Override
	public List<PriceType> getPriceType() {
		StringBuilder sb = new StringBuilder("SELECT price_type_id, price_type, price_type_code FROM ref_price_type");
		List<PriceType> priceTypeList = getJDBC().query(sb.toString(), new RowMapper<PriceType>() {
			@Override
			public PriceType mapRow(ResultSet rs, int rownumber) throws SQLException {
				PriceType priceType = new PriceType();
				priceType.setPriceTypeId(rs.getInt("price_type_id"));
				priceType.setPriceType(rs.getString("price_type"));
				priceType.setPriceTypeCode(rs.getString("price_type_code"));
				return priceType;
			}
		});
		if (priceTypeList != null && !priceTypeList.isEmpty()) {
			return priceTypeList;
		}
		return null;
	}

	@Override
	public List<BookFormat> getBookFormat() {
		StringBuilder sb = new StringBuilder("SELECT book_format_id, book_format FROM ref_book_format WHERE display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<BookFormat> bookFormatList = getJDBC().query(sb.toString(), new RowMapper<BookFormat>() {
			@Override
			public BookFormat mapRow(ResultSet rs, int rownumber) throws SQLException {
				BookFormat bookFormat = new BookFormat();
				bookFormat.setBookFormatId(rs.getInt("book_format_id"));
				bookFormat.setBookFormat(rs.getString("book_format"));
				return bookFormat;
			}
		});
		if (bookFormatList != null && !bookFormatList.isEmpty()) {
			return bookFormatList;
		}
		return null;
	}

	@Override
	public LabelValue fetchBookPrice(String isbn, long regionId, long bookFormatId, long priceTypeId, long subTypeId) {
		StringBuilder sb = new StringBuilder("SELECT map.artifact_price_id, CONCAT(rc.currency_symbol, ' ', marp.price) AS price FROM map_artifact_region_price marp ");
		sb.append("JOIN ref_currency rc ON rc.currency_id = marp.currency_id ");
		sb.append("JOIN map_artifact_price map ON map.artifact_price_id = marp.artifact_price_id JOIN book bk ON bk.book_id = map.artifact_id ");
		sb.append("WHERE map.artifact_type = '" + Constants.INFO_TYPE_BOOK + "' AND bk.isbn = ? AND marp.region_id = ? AND map.artifact_format_id = ? ");
		sb.append("AND map.price_type_id = ? AND map.price_category_id = ?");
		List<LabelValue> labelValueList = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue bookFormat = new LabelValue();
				bookFormat.setLabel(rs.getString("artifact_price_id"));
				bookFormat.setValue(rs.getString("price"));
				return bookFormat;
			}
		}, new Object[] { isbn, regionId, bookFormatId, priceTypeId, subTypeId });
		if (labelValueList != null && !labelValueList.isEmpty()) {
			return labelValueList.get(0);
		}
		return null;
	}

	@Override
	public List<SubscriptionPriceDTO> getIssuePriceByType(long journalId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, rc.currency_code, mrp.region_id, rpt.price_type, rsc.subscription_category_name, 'Print' AS format_name, map.price_category_id ");
		sb.append("FROM map_artifact_price map, map_artifact_region_price mrp, ref_currency rc, ref_price_type rpt, ref_subscription_category rsc ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date AND rc.currency_id = mrp.currency_id AND mrp.artifact_price_id = map.artifact_price_id ");
		sb.append("AND rpt.price_type_id = map.price_type_id AND rsc.subscription_category_id = map.price_category_id ");
		sb.append("AND map.artifact_type = ? AND map.level_artifact_id = ? AND map.price_level = ? ");
		sb.append("AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<SubscriptionPriceDTO> subscriptionPriceList = getJDBC().query(sb.toString(), new RowMapper<SubscriptionPriceDTO>() {
			@Override
			public SubscriptionPriceDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
				subscriptionPriceDTO.setPublisherId(rs.getLong("publisher_id"));
				subscriptionPriceDTO.setPrice(rs.getFloat("price"));
				subscriptionPriceDTO.setCurSymbol(rs.getString("currency_symbol"));
				subscriptionPriceDTO.setCurrencyId(rs.getInt("currency_id"));
				subscriptionPriceDTO.setCurrencyCode(rs.getString("currency_code"));
				subscriptionPriceDTO.setRegionId(rs.getLong("region_id"));
				subscriptionPriceDTO.setPriceType(rs.getString("price_type"));
				subscriptionPriceDTO.setSubscriptionCategory(rs.getString("subscription_category_name"));
				subscriptionPriceDTO.setSubscriptionCategoryId(rs.getInt("price_category_id"));
				subscriptionPriceDTO.setArtifactFormat(rs.getString("format_name"));
				return subscriptionPriceDTO;
			}
		}, new Object[] { Constants.INFO_TYPE_ISSUE, journalId, Constants.INFO_TYPE_JOURNAL });
		if (subscriptionPriceList != null && !subscriptionPriceList.isEmpty()) {
			return subscriptionPriceList;
		}
		return null;
	}

	@Override
	public SubscriptionPriceDTO fetchJournalPrice(String jCode, long regionId, long subTypeId, long formatId, String years) {

		StringBuilder sb = new StringBuilder("SELECT subs.subscription_id, rc.currency_symbol, sp.price FROM subscription subs ");
		sb.append("JOIN (subscription_price sp, ref_currency rc, ref_subscription_category rsc, map_offer_journal moj, map_subscription_format msf, ");
		sb.append("ref_subscription_format rsf, journal j) ON (sp.subscription_id = subs.subscription_id AND rc.currency_id = sp.currency_id ");
		sb.append("AND rsc.subscription_category_id = subs.subscription_category_id AND moj.subscription_id = subs.subscription_id ");
		sb.append("AND msf.subscription_id = subs.subscription_id AND rsf.format_id = msf.format_id AND moj.journal_id = j.journal_id) ");
		sb.append("WHERE ? BETWEEN YEAR(subs.effective_start_date) AND YEAR(subs.effective_end_date) AND j.journal_code = ? ");
		sb.append("AND rsc.subscription_category_id = ? AND rsf.format_id = ? AND sp.region_id = ?");

		List<SubscriptionPriceDTO> labelValueList = getJDBC().query(sb.toString(), new RowMapper<SubscriptionPriceDTO>() {
			@Override
			public SubscriptionPriceDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
				subscriptionPriceDTO.setArtifactId(rs.getLong("subscription_id"));
				subscriptionPriceDTO.setCurSymbol(rs.getString("currency_symbol"));
				subscriptionPriceDTO.setPrice(rs.getFloat("price"));
				return subscriptionPriceDTO;
			}
		}, years, jCode, subTypeId, formatId, regionId);
		if (labelValueList != null && !labelValueList.isEmpty()) {
			return labelValueList.get(0);
		}
		return null;

		/*StringBuilder sb = new StringBuilder("SELECT GROUP_CONCAT(subs.subscription_id) AS artifact_price_id, CONCAT(rc.currency_symbol, ' ', SUM(sp.price)) AS price FROM subscription subs ");
		sb.append("JOIN (subscription_price sp, ref_currency rc, ref_subscription_category rsc, map_offer_journal moj, map_subscription_format msf, ");
		sb.append("ref_subscription_format rsf, journal j) ON (sp.subscription_id = subs.subscription_id AND rc.currency_id = sp.currency_id ");
		sb.append("AND rsc.subscription_category_id = subs.subscription_category_id AND moj.subscription_id = subs.subscription_id ");
		sb.append("AND msf.subscription_id = subs.subscription_id AND rsf.format_id = msf.format_id AND moj.journal_id = j.journal_id) ");
		sb.append("WHERE YEAR(subs.effective_end_date) IN (:yearList) AND j.journal_code = :journalCode ");
		sb.append("AND rsc.subscription_category_id = :subTypeId AND rsf.format_id = :formatId AND sp.region_id = :regionId GROUP BY rc.currency_symbol");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		years = years.replace("0,", "");

		parameters.addValue("subTypeId", subTypeId);
		parameters.addValue("formatId", formatId);
		parameters.addValue("regionId", regionId);
		parameters.addValue("journalCode", jCode);
		parameters.addValue("yearList", Arrays.asList(years.split(",")));

		List<LabelValue> labelValueList = namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue bookFormat = new LabelValue();
				bookFormat.setLabel(rs.getString("artifact_price_id"));
				bookFormat.setValue(rs.getString("price"));
				return bookFormat;
			}
		});
		if (labelValueList != null && !labelValueList.isEmpty()) {
			return labelValueList.get(0);
		}
		return null;*/
	}

	@Override
	public LabelValue fetchIssuePrice(Long journalId, long regionId, long subTypeId, long formatId, String years) {
		StringBuilder sb = new StringBuilder("SELECT map.artifact_price_id, CONCAT(rc.currency_symbol, ' ', marp.price) AS price ");
		sb.append("FROM map_artifact_region_price marp JOIN (ref_currency rc, map_artifact_price map) ");
		sb.append("ON (rc.currency_id = marp.currency_id AND map.artifact_price_id = marp.artifact_price_id) ");
		sb.append("WHERE ? BETWEEN YEAR(map.effective_price_start_date) AND YEAR(map.effective_price_end_date) ");
		sb.append("AND (map.artifact_type = '" + Constants.INFO_TYPE_ISSUE + "' AND map.price_level = '" + Constants.INFO_TYPE_JOURNAL + "' ");
		sb.append("AND map.level_artifact_id = ?) AND marp.region_id = ? AND map.price_category_id = ?");

		List<LabelValue> labelValueList = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue bookFormat = new LabelValue();
				bookFormat.setLabel(rs.getString("artifact_price_id"));
				bookFormat.setValue(rs.getString("price"));
				return bookFormat;
			}
		}, years, journalId, regionId, subTypeId);
		if (labelValueList != null && !labelValueList.isEmpty()) {
			return labelValueList.get(0);
		}
		return null;
	}

}
