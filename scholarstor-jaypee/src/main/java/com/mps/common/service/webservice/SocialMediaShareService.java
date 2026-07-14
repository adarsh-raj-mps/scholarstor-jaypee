package com.mps.common.service.webservice;

import java.util.List;

import com.mps.common.model.SocialMediaAddThisSearchDTO;
import com.mps.common.model.SocialMediaShare;

public interface SocialMediaShareService {

	List<SocialMediaShare> getSocialMediaShareCount(SocialMediaAddThisSearchDTO socialMediaAddThisDTO);

}
