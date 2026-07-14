package com.mps.common.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.dao.RedirectRuleDAO;
import com.mps.common.model.RedirectRule;
import com.mps.common.service.URLRewriteRuleService;

@Service("urlRewriteRuleService")
public class URLRewriteRuleServiceImpl implements URLRewriteRuleService {

	@Autowired
	RedirectRuleDAO redirectRuleDAO;

	@Override
	public List<RedirectRule> retrieveAll() {
		return redirectRuleDAO.getAllActiveRules();
	}

}
