package com.mps.common.bo;

import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;

public interface IChecker {
	int execute(SessionTrackingObject sto, ResourceBean resourceBean);

}
