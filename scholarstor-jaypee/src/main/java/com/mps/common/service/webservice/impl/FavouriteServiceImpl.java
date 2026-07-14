package com.mps.common.service.webservice.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.dao.FavouriteDAO;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.webservice.FavouriteService;

@Service("favouriteService")
public class FavouriteServiceImpl implements FavouriteService {

	private static final Logger log = LogManager.getLogger(FavouriteServiceImpl.class);

	@Autowired
	private FavouriteDAO favouriteDAO;

	@Override
	public void saveFavorite(FavouriteDTO favourite) {
		favouriteDAO.saveFavorite(favourite);
	}

	@Override
	public List<FavouriteDTO> getUserBookFavouriteList(long userId, int startCount, int itemPerPage, SessionTrackingObject sto) {
		List<FavouriteDTO> favouriteDTOs = null;
		try {
			favouriteDTOs = favouriteDAO.getUserFavouriteBookList(userId, startCount, itemPerPage, sto);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : getUserBookFavouriteList(): " + e.getMessage());
		}
		return favouriteDTOs;
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteJournals(long userId,int jrnStartCount, int itemPerPage, SessionTrackingObject sto ) {
		List<FavouriteDTO> favouriteDTOs = null;
		try {
			favouriteDTOs = favouriteDAO.fetchUserFavouriteJournals(userId,jrnStartCount,itemPerPage,sto);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : fetchUserFavouriteJournals(): " + e.getMessage());
		}
		return favouriteDTOs;
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteVideoAtlas(long userId, int vdoAtlstartCount, int itemPerPage, SessionTrackingObject sto) {
		List<FavouriteDTO> favouriteDTOs = null;
		try {
			favouriteDTOs = favouriteDAO.fetchUserFavouriteVideoAtlas(userId, vdoAtlstartCount, itemPerPage, sto);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : fetchUserFavouriteVideoAtlas(): " + e.getMessage());
		}
		return favouriteDTOs;
	}

	@Override
	public void deleteFavouriteBook(Long bkId, Long userId) {
		try {
			favouriteDAO.deleteFavouriteBook(bkId, userId);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : deleteFavouriteBook(): " + e.getMessage());
		}
	}

	@Override
	public void deleteFavouriteJournal(Long jrnId, Long userId) {
		try {
			favouriteDAO.deleteFavouriteJournal(jrnId, userId);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : deleteJournal(): " + e.getMessage());
		}
	}

	@Override
	public void deleteFavouriteVideoAtlas(Long vdoAtlsId, Long userId) {
		try {
			favouriteDAO.deleteFavouriteVideoAtlas(vdoAtlsId, userId);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : deleteJournal(): " + e.getMessage());
		}
	}

	@Override
	public void deleteFavouriteVideo(Long vdoId, Long userId) {
		try {
			favouriteDAO.deleteFavouriteVideo(vdoId, userId);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : deleteJournal(): " + e.getMessage());
		}
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteCase(long userId, int caseStartCount, int itemPerPage, SessionTrackingObject sto) {
		List<FavouriteDTO> favouriteDTOs = null;
		try {
			favouriteDTOs = favouriteDAO.fetchUserFavouriteCase(userId, caseStartCount, itemPerPage, sto);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : fetchUserFavouriteCase(): " + e.getMessage());
		}
		return favouriteDTOs;
	}

	//	@Override
	//	public FavouriteDTO fetchFavoriteByBookId(Long bookId) {
	//		FavouriteDTO dto = null;
	//		try {
	//			dto = favouriteDAO.fetchFavoriteByBookId(bookId);
	//		} catch (Exception e) {
	//			log.error("Class FavouriteServiceImpl : fetchFavoriteByBookId(): " + e.getMessage());
	//		}
	//		return dto;
	//	}

	@Override
	public List<FavouriteDTO> getVideoCount(long userId) {
		List<FavouriteDTO> favouriteDTOs = null;
		try {
			favouriteDTOs = favouriteDAO.getVideoCount(userId);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : getVideoCount(): " + e.getMessage());
		}
		return favouriteDTOs;
	}

	@Override
	public List<FavouriteDTO> fetchUserFavouriteVideo(Long userId, int videoStartCount, int itemPerPage, SessionTrackingObject sto) {
		List<FavouriteDTO> favouriteDTOs = null;
		try {
			favouriteDTOs = favouriteDAO.fetchUserFavouriteVideo(userId, videoStartCount, itemPerPage, sto);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : fetchUserFavouriteVideo(): " + e.getMessage());
		}
		return favouriteDTOs;
	}

	@Override
	public void deleteFavouriteCase(Long bookCaseId, Long userId) {
		try {
			favouriteDAO.deleteFavouriteCase(bookCaseId, userId);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : deleteJournal(): " + e.getMessage());
		}
	}

	@Override
	public int addToFavourite(FavouriteDTO favouriteDTO) {
		try {
			return favouriteDAO.addToFavourite(favouriteDTO);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : addToFavourite " + e.getMessage());
			return 0;
		}
	}

	@Override
	public List<Long> fetchFavouriteListByUserId(Long userId, String favType) {
		List<Long> favList = null;
		try {
			favList = favouriteDAO.fetchFavouriteListByUserId(userId, favType);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : addToFavourite " + e.getMessage());
		}
		return favList;
	}

	//	@Override
	//	public List<FavouriteDTO> getFavouritesAllTabCount(long userId, String reviewType) {
	//		List<FavouriteDTO> favouriteDTOs = null;
	//		try {
	//			favouriteDTOs = favouriteDAO.getFavouriteAllTabCount(userId, reviewType);
	//		} catch (Exception e) {
	//			log.error("Class FavouriteServiceImpl : getFavBookCount(): " + e.getMessage());
	//		}
	//		return favouriteDTOs;
	//	}

	@Override
	public int getFavouritesAllTabCount(long userId, String reviewType,SessionTrackingObject sto) {

		return favouriteDAO.getFavouritesAllTabCount(userId, reviewType,sto);
	}
	
	@Override
	public int favouriteAvailableCount(FavouriteDTO favouriteDTO) {
		try {
			return favouriteDAO.favouriteAvailableCount(favouriteDTO);
		} catch (Exception e) {
			log.error("Class FavouriteServiceImpl : addToFavourite " + e.getMessage());
			return 0;
		}
	}
	
	@Override
	public int fetchUserFavouriteVideoCount(long userId, String reviewType,SessionTrackingObject sto) {

		return favouriteDAO.fetchUserFavouriteVideoCount(userId, reviewType,sto);
	}
}