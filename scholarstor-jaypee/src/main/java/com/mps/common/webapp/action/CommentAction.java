package com.mps.common.webapp.action;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.service.webservice.CommentService;

public class CommentAction extends BaseAction {
	private static final long serialVersionUID = 8369241853934256673L;
	private static final Logger log = LogManager.getLogger(CommentAction.class);

	@Autowired
	private CommentService commentService;

}
