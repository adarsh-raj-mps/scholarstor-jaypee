package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.PublisherDTO;

public interface IPublisherDAO extends GenericDao<PublisherDTO, Long> {

	List<PublisherDTO> getPublisherDetail();

	List<PublisherDTO> getPublisherDetailByCode(String publisherCode);

	List<PublisherDTO> getPublisherDetail(Long publisherId);

	List<String> getPublisherDetailWithRegion(long publisherId);

	long getPublisherIdByCode(String publisherCode);

}
