package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.RedirectRule;

public interface RedirectRuleDAO extends GenericDao<RedirectRule, Long> {

	List<RedirectRule> getAllRules();

	List<RedirectRule> getAllActiveRules();

}
