package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.journal.dao.ArticlePriceDAO;
import com.mps.journal.model.ArticlePriceDTO;

@Repository("articlePriceDAO")
public class ArticlePriceDAOImpl extends GenericDaoImpl<ArticlePriceDTO, Long> implements ArticlePriceDAO, RowMapper<ArticlePriceDTO> {

	public ArticlePriceDAOImpl() {
		super(ArticlePriceDTO.class);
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
	public ArticlePriceDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		ArticlePriceDTO articlePriceDTO = new ArticlePriceDTO();
		articlePriceDTO.setPublisherId(rs.getLong("publisher_id"));
		articlePriceDTO.setArticlePrice(rs.getFloat("price"));
		articlePriceDTO.setCurSymbol(rs.getString("currency_symbol"));
		articlePriceDTO.setCurrencyId(rs.getInt("currency_id"));
		articlePriceDTO.setDuration(rs.getInt("access_period"));
		articlePriceDTO.setDurationType(rs.getString("access_period_type"));
		articlePriceDTO.setRegionId(rs.getLong("region_id"));
		articlePriceDTO.setPriceType(rs.getString("price_type"));
		return articlePriceDTO;
	}

	@Override
	public ArticlePriceDTO getArticlePriceByPubId(long articlePubId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, map.access_period, map.access_period_type, mrp.region_id, rpt.price_type ");
		sb.append("FROM map_article_price map, map_region_price mrp, ref_currency rc, ref_price_type rpt ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date ");
		sb.append("AND rc.currency_id = mrp.currency_id AND mrp.article_price_id = map.article_price_id AND rpt.price_type_id = mrp.price_type_id AND rpt.price_type_id = mrp.price_type_id ");
		sb.append("AND map.publisher_id = ? AND mrp.region_id = ? AND map.taxonomy_id IS NULL AND map.article_id IS NULL AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<ArticlePriceDTO> articlePriceDTO = getJDBC().query(sb.toString(), new Object[] { articlePubId, regionId }, this);

		if (articlePriceDTO != null && !articlePriceDTO.isEmpty()) {
			return articlePriceDTO.get(0);
		}
		return null;

	}

	@Override
	public ArticlePriceDTO getArticlePriceBySubjectId(long subjectId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, map.access_period, map.access_period_type, mrp.region_id, rpt.price_type ");
		sb.append("FROM map_article_price map, map_region_price mrp, ref_currency rc, ref_price_type rpt ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date ");
		sb.append("AND rc.currency_id = mrp.currency_id AND mrp.article_price_id = map.article_price_id AND rpt.price_type_id = mrp.price_type_id AND rpt.price_type_id = mrp.price_type_id ");
		sb.append("AND map.taxonomy_id = ? AND mrp.region_id = ? AND map.article_id IS NULL AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<ArticlePriceDTO> articlePriceDTO = getJDBC().query(sb.toString(), new Object[] { subjectId, regionId }, this);

		if (articlePriceDTO != null && !articlePriceDTO.isEmpty()) {
			return articlePriceDTO.get(0);
		}
		return null;

	}

	@Override
	public ArticlePriceDTO getArticlePriceByJournalId(long journalId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, map.access_period, map.access_period_type, mrp.region_id, rpt.price_type ");
		sb.append("FROM map_article_price map, map_region_price mrp, ref_currency rc, ref_price_type rpt ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date ");
		sb.append("AND rc.currency_id = mrp.currency_id AND mrp.article_price_id = map.article_price_id AND rpt.price_type_id = mrp.price_type_id AND rpt.price_type_id = mrp.price_type_id ");
		sb.append("AND map.journalId = ? AND mrp.region_id = ? AND map.taxonomy_id IS NULL AND map.article_id IS NULL AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<ArticlePriceDTO> articlePriceDTO = getJDBC().query(sb.toString(), new Object[] { journalId, regionId }, this);

		if (articlePriceDTO != null && !articlePriceDTO.isEmpty()) {
			return articlePriceDTO.get(0);
		}
		return null;

	}

	@Override
	public ArticlePriceDTO getArticlePriceByArticleId(long articleId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, map.access_period, map.access_period_type, mrp.region_id, rpt.price_type ");
		sb.append("FROM map_article_price map, map_region_price mrp, ref_currency rc, ref_price_type rpt ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date ");
		sb.append("AND rc.currency_id = mrp.currency_id AND mrp.article_price_id = map.article_price_id AND rpt.price_type_id = mrp.price_type_id AND rpt.price_type_id = mrp.price_type_id ");
		sb.append("AND map.article_id = ? AND mrp.region_id = ? AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<ArticlePriceDTO> articlePriceDTO = getJDBC().query(sb.toString(), new Object[] { articleId, regionId }, this);

		if (articlePriceDTO != null && !articlePriceDTO.isEmpty()) {
			return articlePriceDTO.get(0);
		}
		return null;

	}

	@Override
	public ArticlePriceDTO getJournalPriceByJournalId(long journalId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, map.access_period, map.access_period_type, mrp.region_id, rpt.price_type ");
		sb.append("FROM map_journal_price map, map_journal_region_price mrp, ref_currency rc, ref_price_type rpt ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date ");
		sb.append("AND rc.currency_id = mrp.currency_id AND mrp.map_journal_region_price_id = map.journal_price_id AND rpt.price_type_id = mrp.price_type_id ");
		sb.append("AND rpt.price_type_id = mrp.price_type_id AND map.journal_id = ? AND mrp.region_id = ? AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<ArticlePriceDTO> journalPriceDTO = getJDBC().query(sb.toString(), new Object[] { journalId, regionId }, this);

		if (journalPriceDTO != null && !journalPriceDTO.isEmpty()) {
			return journalPriceDTO.get(0);
		}
		return null;

	}

	@Override
	public ArticlePriceDTO getJournalPriceByPubId(long publisherId, long regionId) {
		StringBuilder sb = new StringBuilder("SELECT map.publisher_id, mrp.price, rc.currency_symbol, rc.currency_id, map.access_period, map.access_period_type, mrp.region_id, rpt.price_type ");
		sb.append("FROM map_journal_price map, map_journal_region_price mrp, ref_currency rc, ref_price_type rpt ");
		sb.append("WHERE CURDATE() between map.effective_price_start_date and map.effective_price_end_date ");
		sb.append("AND rc.currency_id = mrp.currency_id AND mrp.map_journal_region_price_id = map.journal_price_id AND rpt.price_type_id = mrp.price_type_id ");
		sb.append("AND rpt.price_type_id = mrp.price_type_id AND map.publisher_id = ? AND mrp.region_id = ? AND map.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<ArticlePriceDTO> journalPriceDTO = getJDBC().query(sb.toString(), new Object[] { publisherId, regionId }, this);

		if (journalPriceDTO != null && !journalPriceDTO.isEmpty()) {
			return journalPriceDTO.get(0);
		}
		return null;

	}

}
