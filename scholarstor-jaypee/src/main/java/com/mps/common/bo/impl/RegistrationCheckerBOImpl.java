package com.mps.common.bo.impl;

import org.springframework.stereotype.Service;

import com.mps.common.bo.IChecker;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.enums.ResourceStrategyType;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;

@Service("registrationChecker")
public class RegistrationCheckerBOImpl implements IChecker {

	@Override
	public int execute(SessionTrackingObject sto, ResourceBean resourceBean) {

		String strategyType = resourceBean.getStrategyType();

		if (strategyType.equals(ResourceStrategyType.STD.getStrategyType()) && (sto.getUser() != null)) {
			return ResourceStrategyStatus.REGISTRATIONCHECKER.getStrategyStatus();
		}

		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}
