package com.mps.journal.model;

import java.util.Date;

	

	public class VisualAbstract {  
		  private String fileOriginalName;     
		    private String title;               
		    private Integer fileSize;            
		    private String filePath;             
		    private String fileUrl;              // public URL (CloudFront / action)
		    private String visualFileExist;      // "Y" or "N"
			public String getFileOriginalName() {
				return fileOriginalName;
			}
			public void setFileOriginalName(String fileOriginalName) {
				this.fileOriginalName = fileOriginalName;
			}
			public String getTitle() {
				return title;
			}
			public void setTitle(String title) {
				this.title = title;
			}
			public Integer getFileSize() {
				return fileSize;
			}
			public void setFileSize(Integer fileSize) {
				this.fileSize = fileSize;
			}
			public String getFilePath() {
				return filePath;
			}
			public void setFilePath(String filePath) {
				this.filePath = filePath;
			}
			public String getFileUrl() {
				return fileUrl;
			}
			public void setFileUrl(String fileUrl) {
				this.fileUrl = fileUrl;
			}
			public String getVisualFileExist() {
				return visualFileExist;
			}
			public void setVisualFileExist(String visualFileExist) {
				this.visualFileExist = visualFileExist;
			}
			   @Override
			    public String toString() {
			        return "VisualAbstractInformation [fileOriginalName=" + fileOriginalName 
			                + ", title=" + title 
			                + ", fileUrl=" + fileUrl 
			                + ", visualFileExist=" + visualFileExist + "]";
			    }

}