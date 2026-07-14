package com.mps.common.enums;

public enum ResourceStrategyType {
	FREE("Free"), OPEN("Open"), STD("Std"), PAID("Paid");
	private String strategyType;

	private ResourceStrategyType(String strategyType) {
		this.strategyType = strategyType;
	}

	public String getStrategyType() {
		return strategyType;
	}

}
