package com.mps.common.service;

import java.util.List;

import com.mps.book.model.BookResourceBean;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.journal.model.Subscription;

public interface ResourceAccessControl {

	List<Subscription> getUserSubscription(Long userId);

	int getAccessChecked(SessionTrackingObject sto, ResourceBean resourceBean);

	List<UserArticlePurchaseDTO> getUserArticlePurchase(Long userId);

	List<String> getUserSubscriptionList(Long userId);

	int getBookAccessChecked(SessionTrackingObject sto, BookResourceBean bookResourceBean);

	int getChapterAccessChecked(SessionTrackingObject sto, BookResourceBean bookResourceBean);

	List<Subscription> getInstituteSubscription(long instituteId);

}
