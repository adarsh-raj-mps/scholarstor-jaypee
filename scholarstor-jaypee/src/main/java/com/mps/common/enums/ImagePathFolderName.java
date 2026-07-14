package com.mps.common.enums;

public enum ImagePathFolderName {

	BANNER("banner"), EDITOR("editor"), EVENTS("events"), CONFERENCE("conference"), INSTITUTION("institution"), NEWS("news"), SOCIETY("society"), PARTNER("partner"), PUBLISHER("pub"), RECOMMENDATION("recommendation"), CIPLAMED("ciplamed"), LICENSE("license");

	private String folderName;

	ImagePathFolderName(final String folderName) {
		this.folderName = folderName;
	}

	public String getFolderName() {
		return folderName;
	}

}
