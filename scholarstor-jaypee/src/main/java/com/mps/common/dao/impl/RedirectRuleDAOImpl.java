package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.RedirectRuleDAO;
import com.mps.common.model.RedirectRule;

@Repository("redirectRuleDAO")
public class RedirectRuleDAOImpl extends GenericDaoImpl<RedirectRule, Long> implements RedirectRuleDAO, RowMapper<RedirectRule> {

	public RedirectRuleDAOImpl() {
		super(RedirectRule.class);
	}

	@Override
	public String getTableName() {
		return "redirect_rule";
	}

	@Override
	public String getPrimaryKey() {
		return "redirect_rule_id";
	}

	@Override
	public String getFields() {
		return "match_type,redirect_type,rule_from,rule_to,rule_last,encode_url,display_status";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public RedirectRule mapRow(ResultSet rs, int arg1) throws SQLException {

		RedirectRule redirecRule = new RedirectRule();
		redirecRule.setRedirectRuleId(rs.getInt("redirect_rule_id"));
		redirecRule.setRedirectType(rs.getString("redirect_type"));
		redirecRule.setMatchType(rs.getString("match_type"));
		redirecRule.setFrom(rs.getString("rule_from"));
		redirecRule.setTo(rs.getString("rule_to"));
		redirecRule.setLast(rs.getString("rule_last"));

		if ("Y".equals(rs.getString("encode_url"))) {
			redirecRule.setEncodeURL(true);
		}

		return redirecRule;

	}

	@Override
	@Transactional(readOnly = true)
	public List<RedirectRule> getAllRules() {
		return getAll();
	}

	@Override
	@Transactional
	public List<RedirectRule> getAllActiveRules() {
		StringBuilder sb = new StringBuilder("SELECT rr.redirect_rule_id, rr.match_type, rr.redirect_type, rr.rule_from, rr.rule_to, rr.rule_last, rr.encode_url FROM redirect_rule rr WHERE rr.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), this);
	}

}
