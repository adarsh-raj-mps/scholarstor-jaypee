package com.mps.common.service;

import java.util.List;

import com.mps.common.model.RedirectRule;

public interface URLRewriteRuleService {

	public List<RedirectRule> retrieveAll();

}
