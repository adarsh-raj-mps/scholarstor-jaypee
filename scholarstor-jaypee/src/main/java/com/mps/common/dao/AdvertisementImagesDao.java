package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.AdvertisementImages;

public interface AdvertisementImagesDao {
	
	List<AdvertisementImages> getAllAdvertisementImages(String journalCode);

}
