package com.mps.guiderm.service;

import java.util.List;

import com.mps.common.model.ImageBank;

public interface GuidermBrowseService {

	List<String> getAllGuidermKewords(String category); 
	
	List<ImageBank> getImageList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory);

	Integer getCiplaImagesCount(String publisherCode, String category, String contentType, String childCategory);

	/*
	 * List<String> getAllSpecialitiesList();
	 */
}
