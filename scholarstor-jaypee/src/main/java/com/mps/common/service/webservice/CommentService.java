package com.mps.common.service.webservice;

import java.util.List;

import javax.servlet.ServletContext;

import com.mps.common.model.APIUser;
import com.mps.common.model.CommentQueryDTO;
import com.mps.journal.model.ArticleComment;

public interface CommentService {
	List<ArticleComment> getAticleComments(CommentQueryDTO commentQueryDTO, ServletContext servletContext);

	public String fetchCommentDetail(String doi, APIUser apiUser);

	public String writeCommentDetail(String doi, String commentBody, String pid, String uid, APIUser apiUser);

	public String editCommentDetail(String commentBody, String pid, String cid, APIUser apiUser);

	public String reportComment(String commentId, String uid, APIUser apiUser);

}
