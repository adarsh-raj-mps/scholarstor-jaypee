package com.mps.common.model;

import java.io.Serializable;

public class HighlightedFigure implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -1003444759230661245L;
	private int figureId;
	private String doi;
	private String image;
	private String location;
	private String thumbnail;
	private String path;
	private String pptPath;
	private String label;
	private String caption;
	private String captionTitle;

	public int getId() {
		return figureId;
	}

	public void setId(int id) {
		this.figureId = id;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getThumbnail() {
		return thumbnail;
	}

	public void setThumbnail(String thumbnail) {
		this.thumbnail = thumbnail;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getPptPath() {
		return pptPath;
	}

	public void setPptPath(String pptPath) {
		this.pptPath = pptPath;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getCaption() {
		return caption;
	}

	public void setCaption(String caption) {
		this.caption = caption;
	}

	public String getCaptionTitle() {
		return captionTitle;
	}

	public void setCaptionTitle(String captionTitle) {
		this.captionTitle = captionTitle;
	}

}
