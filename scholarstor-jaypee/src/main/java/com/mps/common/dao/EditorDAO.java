package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.Editor;

public interface EditorDAO {

	List<Editor> getEditorsById(Long typeId);

	List<Editor> getEditorsByCode(String typeCode);

	Editor getEditorDetails(Long editorId);

	List<Editor> getEditorInChiefList(String editorType);

	int getJournalEditorCount();

}
