package com.mps.journal.model;

public class SupplementaryFileInformation {

	private String fileOriginalName;
	private String fileDisplayName;
	private String fileType;
	private Integer fileSize;
	private String fileIconPath;
	private String filePath;
	private String supplementaryFileExist;
	

	public String getFileOriginalName() {
		return fileOriginalName;
	}

	public void setFileOriginalName(String fileOriginalName) {
		this.fileOriginalName = fileOriginalName;
	}

	public String getFileDisplayName() {
		return fileDisplayName;
	}

	public void setFileDisplayName(String fileDisplayName) {
		this.fileDisplayName = fileDisplayName;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	public Integer getFileSize() {
		return fileSize;
	}

	public void setFileSize(Integer fileSize) {
		this.fileSize = fileSize;
	}

	public String getFileIconPath() {
		return fileIconPath;
	}

	public void setFileIconPath(String fileIconPath) {
		this.fileIconPath = fileIconPath;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getSupplementaryFileExist() {
		return supplementaryFileExist;
	}

	public void setSupplementaryFileExist(String supplementaryFileExist) {
		this.supplementaryFileExist = supplementaryFileExist;
	}

	@Override
	public String toString() {
		return "SupplementaryFileInformation [fileOriginalName=" + fileOriginalName + ", fileDisplayName="
				+ fileDisplayName + ", fileType=" + fileType + ", fileSize=" + fileSize + ", fileIconPath="
				+ fileIconPath + ", filePath=" + filePath + ", supplementaryFileExist=" + supplementaryFileExist + "]";
	}
	
	
	

}
