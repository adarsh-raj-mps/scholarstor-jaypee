package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.UserSavedSearch;

public interface UserSavedSearchDAO extends GenericDao<UserSavedSearch, Long> {

	List<UserSavedSearch> getSavedSearchesDetails(Long userId, int startCount, int itemPerPage);

	List<UserSavedSearch> deleteSavedSearch(Long userId, Long searchId);

	int userSavedSearch(UserSavedSearch saveSearch);

	List<UserSavedSearch> getSaveSearchCount(Long userId);

}
