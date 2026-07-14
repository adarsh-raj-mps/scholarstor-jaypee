package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.Banner;

public interface BannerDao {

	public List<Banner> getAllActiveBanners(String bannerType);

	List<Banner> getAllActiveBannersForCipla(String bannerType);
}
