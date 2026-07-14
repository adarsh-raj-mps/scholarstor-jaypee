package com.mps.common.service.webservice;

import java.util.List;

import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.SessionTrackingObject;

public interface FavouriteService {

	public void saveFavorite(FavouriteDTO favourite);

	List<FavouriteDTO> getUserBookFavouriteList(long userId, int startCount, int itemPerPage,SessionTrackingObject sto);

	public List<FavouriteDTO> fetchUserFavouriteJournals(long userId,int jrnStartCount, int itemPerPage,SessionTrackingObject sto );

	public List<FavouriteDTO> fetchUserFavouriteVideoAtlas(long userId, int vdoAtlstartCount, int itemPerPage, SessionTrackingObject sto);

	void deleteFavouriteBook(Long deleteUserFavouriteBook, Long userId);

	void deleteFavouriteJournal(Long journalId, Long userId);

	void deleteFavouriteVideoAtlas(Long vdoAtlsId, Long userId);

	void deleteFavouriteVideo(Long vdoId, Long userId);

	void deleteFavouriteCase(Long bookcaseId, Long userId);

	public List<FavouriteDTO> fetchUserFavouriteCase(long userId, int caseStartCount, int itemPerPage,SessionTrackingObject sto);

	//public FavouriteDTO fetchFavoriteByBookId(Long bookId);

	List<FavouriteDTO> fetchUserFavouriteVideo(Long userId, int videoStartCount, int itemPerPage,SessionTrackingObject sto);

	public List<FavouriteDTO> getVideoCount(long userId);

	int addToFavourite(FavouriteDTO favouriteDTO);

	List<Long> fetchFavouriteListByUserId(Long userId, String favType);

	int getFavouritesAllTabCount(long userId, String reviewType,SessionTrackingObject sto);
	
	int favouriteAvailableCount(FavouriteDTO favouriteDTO);
	
	 int  fetchUserFavouriteVideoCount(long userId, String reviewType,SessionTrackingObject sto);

}
