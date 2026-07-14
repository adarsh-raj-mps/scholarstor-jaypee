package com.mps.common.bo.impl;

import org.springframework.stereotype.Service;

import com.mps.common.bo.IChecker;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.enums.ResourceStrategyType;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;

@Service("freeOpenChecker")
public class FreeOpenCheckerBOImpl implements IChecker {

	@Override
	public int execute(SessionTrackingObject sto, ResourceBean resourceBean) {
		String strategyType = resourceBean.getStrategyType();
		if (strategyType.equalsIgnoreCase(ResourceStrategyType.FREE.getStrategyType())) {
			return ResourceStrategyStatus.FREECHECKER.getStrategyStatus();
		} else if (strategyType.equalsIgnoreCase(ResourceStrategyType.OPEN.getStrategyType())) {
			return ResourceStrategyStatus.OPENCHECKER.getStrategyStatus();
		}

		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}
