package com.mps.common.service.webservice.impl;

import java.util.List;

import javax.servlet.ServletContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.model.APIUser;
import com.mps.common.model.CommentQueryDTO;
import com.mps.common.service.webservice.CommentService;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.model.ArticleComment;

@Service("commentService")
public class CommentServiceImpl implements CommentService {
	private static final Logger log = LogManager.getLogger(CommentServiceImpl.class);

	@Autowired
	private ArticleDao articleDaoimpl;

	@Override
	public String fetchCommentDetail(String doi, APIUser apiUser) {
		return null;
	}

	@Override
	public String writeCommentDetail(String doi, String commentBody, String pid, String uid, APIUser apiUser) {
		return null;
	}

	@Override
	public String editCommentDetail(String commentBody, String pid, String cid, APIUser apiUser) {
		return null;
	}

	@Override
	public List<ArticleComment> getAticleComments(CommentQueryDTO commentQueryDTO, ServletContext servletContext) {
		return null;
	}

	@Override
	public String reportComment(String commentId, String uid, APIUser apiUser) {
		return null;
	}

}
