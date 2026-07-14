package com.mps.common.bo.impl;

import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import com.mps.common.bo.IChecker;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;

@Service("contentBundleChecker")
public class ContentBundleCheckerImpl implements IChecker {
	@Override
	public int execute(SessionTrackingObject sto, ResourceBean resourceBean) {

		List<String> articleContentBundleList = sto.getContentBundleList();
		if (CollectionUtils.isNotEmpty(articleContentBundleList) && articleContentBundleList.contains(resourceBean.getArticleDoi())) {
			return ResourceStrategyStatus.CONTENTBUNDLECHECKER.getStrategyStatus();
		}
		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}
}
