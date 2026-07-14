package com.mps.book.dao;

import java.util.List;

import com.mps.book.model.Section;

public interface SectionDAO {

	public List<Section> getBookSections(Long bookId, String bookContentType);

	public List<Section> getBookSectionsByVolume(Long bookId, String bookContentType, Long volumeId);

}
