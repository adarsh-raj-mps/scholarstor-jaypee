package com.mps.book.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;

import com.mps.book.model.BookResourceBean;
import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class ReaderAccessCheckInterceptor extends ActionSupport implements Interceptor {

	private static final long serialVersionUID = 1554269812550024481L;

	private static final Logger log = LogManager.getLogger(ReaderAccessCheckInterceptor.class);

	public static final String FILE_SEP = "/";

	@Override
	public void init() {
		log.info("ReaderAccess Check initialized");
	}

	@Override
	public String intercept(ActionInvocation actionInvok) throws Exception {
		log.debug("Beginning ReaderAccessCheck Interceptor");
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		BookResourceBean chapterResourceBean = (BookResourceBean) request.getAttribute("chapterResourceBean");
		if (sto != null && chapterResourceBean != null) {
			if (chapterResourceBean.getStrategyType() != null && (Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equalsIgnoreCase(chapterResourceBean.getStrategyType()) || Constants.ARTICLE_STRATEGY_TYPE_OPEN.equalsIgnoreCase(chapterResourceBean.getStrategyType())
					|| Constants.ARTICLE_STRATEGY_TYPE_FREE.equalsIgnoreCase(chapterResourceBean.getStrategyType()))) {
				
				String chapterAccessAllow = null;
				if(chapterResourceBean.getStrategyType().contentEquals("Paid")){
					chapterAccessAllow=Constants.SET_FLAG_0;
					request.setAttribute("chapterAccessAllow", chapterAccessAllow);
				}
				else {
					chapterAccessAllow=Constants.SET_FLAG_1;
					request.setAttribute("chapterAccessAllow", chapterAccessAllow);
				}
				
				log.info("Reader access available, isbn : " + chapterResourceBean.getIsbn() + ", chapter No: " + chapterResourceBean.getChapterNo());
				
			} else {
				HttpServletResponse response = ServletActionContext.getResponse();
				response.sendRedirect(FILE_SEP + "book" + FILE_SEP + chapterResourceBean.getIsbn() + FILE_SEP + "chapter" + FILE_SEP + chapterResourceBean.getChapterFileName());
				
				String readerAccessAllow = null;
				if(chapterResourceBean.getStrategyType().contentEquals("Paid")){
					readerAccessAllow=Constants.SET_FLAG_0;
					request.setAttribute("readerAccessAllow", readerAccessAllow);
				}
				else {
					readerAccessAllow=Constants.SET_FLAG_1;
					request.setAttribute("readerAccessAllow", readerAccessAllow);
				}
				
			}
			request.setAttribute("chapterResourceBean", chapterResourceBean);
		} else {
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return actionInvok.invoke();
		}

		return actionInvok.invoke();
	}

	@Override
	public void destroy() {
		log.info("ReaderAccessCheck Interceptor destroyed");
	}

}
