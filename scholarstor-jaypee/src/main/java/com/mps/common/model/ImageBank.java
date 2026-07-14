package com.mps.common.model;

import java.io.Serializable;

public class ImageBank implements Serializable {
	private static final long serialVersionUID = 3925181698780432479L;

	private Long imagebankId;
	private String imageTitle;
	private String imageName;
	private String imagePath;
	private String caption;
	private String keywords;
	private String speciality;
	
	 private String imageLogo;
	
	public Long getImagebankId() {
		return imagebankId;
	}
	public void setImagebankId(Long imagebankId) {
		this.imagebankId = imagebankId;
	}
	public String getImageTitle() {
		return imageTitle;
	}
	public void setImageTitle(String imageTitle) {
		this.imageTitle = imageTitle;
	}
	public String getImageName() {
		return imageName;
	}
	public void setImageName(String imageName) {
		this.imageName = imageName;
	}
	public String getImagePath() {
		return imagePath;
	}
	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}
	public String getCaption() {
		return caption;
	}
	public void setCaption(String caption) {
		this.caption = caption;
	}
	public String getKeywords() {
		return keywords;
	}
	public void setKeywords(String keywords) {
		this.keywords = keywords;
	}
	public String getSpeciality() {
		return speciality;
	}
	public void setSpeciality(String speciality) {
		this.speciality = speciality;
	}
	
	public String getImageLogo() {
		return imageLogo;
	}
	public void setImageLogo(String imageLogo) {
		this.imageLogo = imageLogo;
	}
	@Override
	public String toString() {
		return "ImageBank [imagebankId=" + imagebankId + ", imageTitle=" + imageTitle + ", imageName=" + imageName + ", imagePath=" + imagePath + ", caption=" + caption + ", keywords=" + keywords + ", speciality=" + speciality + ", imageLogo=" + imageLogo + "]";
	}

}
