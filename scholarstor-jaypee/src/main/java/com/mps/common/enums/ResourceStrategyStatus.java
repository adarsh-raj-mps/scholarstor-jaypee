package com.mps.common.enums;

public enum ResourceStrategyStatus {
	FREECHECKER(1), OPENCHECKER(2), REGISTRATIONCHECKER(3), USERCHECKER(4), IPCHECKER(5), NOCHECKER(6), ARTICLECHECKER(7), HTTPREFERERCHECKER(8), CONTENTBUNDLECHECKER(9), JOURNALCHECKER(10), BOOKCHECKER(11), CHAPTERCHECKER(12);
	private int strategyStatus;

	private ResourceStrategyStatus(int strategyStatus) {
		this.strategyStatus = strategyStatus;
	}

	public int getStrategyStatus() {
		return strategyStatus;
	}

}
