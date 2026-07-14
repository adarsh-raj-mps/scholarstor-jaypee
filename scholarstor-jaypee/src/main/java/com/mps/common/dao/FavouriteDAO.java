package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.SessionTrackingObject;

public interface FavouriteDAO {

	int saveFavorite(FavouriteDTO favourite);

	List<FavouriteDTO> getUserFavouriteBookList(long userId, int startCount, int itemPerPage,SessionTrackingObject sto);

	List<FavouriteDTO> fetchUserFavouriteJournals(long userId,int jrnStartCount, int itemPerPage,SessionTrackingObject sto);

	List<FavouriteDTO> fetchUserFavouriteVideoAtlas(long userId, int vdoAtlstartCount, int itemPerPage, SessionTrackingObject sto);

	void deleteFavouriteBook(Long deleteUserFavouriteBook, Long userId);

	void deleteFavouriteJournal(Long jrnId, Long userId);

	void deleteFavouriteVideo(Long vdoId, Long userId);

	void deleteFavouriteVideoAtlas(Long vdoAtlsId, Long userId);

	List<FavouriteDTO> fetchUserFavouriteCase(long userId, int caseStartCount, int itemPerPage, SessionTrackingObject sto);

	void deleteFavouriteCase(Long bookCaseId, Long userId);

	List<FavouriteDTO> getVideoCount(long userId);

	List<FavouriteDTO> fetchUserFavouriteVideo(long userId, int videoStartCount, int itemPerPage, SessionTrackingObject sto);

	int addToFavourite(FavouriteDTO favouriteDTO);

	List<Long> fetchFavouriteListByUserId(Long userId, String favType);

	int getFavouritesAllTabCount(long userId, String reviewType,SessionTrackingObject sto);
	
	int favouriteAvailableCount(FavouriteDTO favouriteDTO);
	
	int fetchUserFavouriteVideoCount(long userId, String reviewType,SessionTrackingObject sto);
}
