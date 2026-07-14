package com.mps.common.enums;

/*
 * Enum for AddThis Service colors
 */
public enum SocialServiceColor {

	Facebook("#4867AA"), Twitter("#59ADEB"), LinkedIn("#0177B5"), Pinterest("#BD2024"), Mendeley("#9D1C22"), CiteULike("#109618"), ResearchGate("#00CCBB"), Baidu("#2319DC"), Reddit("#FF4500"), Email("#2F495E");

	private String serviceColor;

	SocialServiceColor(final String serviceColor) {
		this.serviceColor = serviceColor;
	}

	public String getServiceColor() {
		return serviceColor;
	}

}
