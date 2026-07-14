package com.mps.common.model;

import java.io.Serializable;

public class Menu implements Serializable {

	private static final long serialVersionUID = 5056367974486367192L;
	private String menuId;
	private String menuTitle;
	private String menuArticleTypeId;
	private String parentMenuId;
	private String menuStatus;
	private String menuUrl;

	public String getMenuId() {
		return menuId;
	}

	public void setMenuId(String menuId) {
		this.menuId = menuId;
	}

	public String getMenuTitle() {
		return menuTitle;
	}

	public void setMenuTitle(String menuTitle) {
		this.menuTitle = menuTitle;
	}

	public String getMenuArticleTypeId() {
		return menuArticleTypeId;
	}

	public void setMenuArticleTypeId(String menuArticleTypeId) {
		this.menuArticleTypeId = menuArticleTypeId;
	}

	public String getParentMenuId() {
		return parentMenuId;
	}

	public void setParentMenuId(String parentMenuId) {
		this.parentMenuId = parentMenuId;
	}

	public String getMenuStatus() {
		return menuStatus;
	}

	public void setMenuStatus(String menuStatus) {
		this.menuStatus = menuStatus;
	}

	public String getMenuUrl() {
		return menuUrl;
	}

	public void setMenuUrl(String menuUrl) {
		this.menuUrl = menuUrl;
	}

}
