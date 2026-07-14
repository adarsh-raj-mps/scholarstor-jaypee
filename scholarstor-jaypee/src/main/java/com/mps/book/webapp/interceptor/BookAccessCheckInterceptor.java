package com.mps.book.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.model.BookResourceBean;
import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IResourceStrategyService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class BookAccessCheckInterceptor extends ActionSupport implements Interceptor {

	private static final long serialVersionUID = 1130082867482097375L;

	private static final Logger log = LogManager.getLogger(BookAccessCheckInterceptor.class);

	@Autowired
	private IResourceStrategyService iStrategyService;

	@Override
	public void init() {
		log.info("BookAccess Check initialized");
	}

	@Override
	public String intercept(ActionInvocation actionInvok) throws Exception {

		try {
			log.debug("Beginning BookAccessCheck Interceptor");
			HttpServletRequest request = ServletActionContext.getRequest();

			String isbn = request.getParameter("isbn");
			log.info("BookAccessCheck interceptor value of isbn is " + isbn);
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (sto != null) {
				BookResourceBean bookResourceBean = iStrategyService.getBookStrategy(sto, request, isbn);
				if (bookResourceBean != null) {
					request.setAttribute("bookResourceBean", bookResourceBean);
					request.setAttribute("strategyType", bookResourceBean.getStrategyType());
					log.debug("Before Return BookAccessCheck Interceptor");
					return actionInvok.invoke();
				}
			}
			//Request attribute set for insight-Logs
			request.setAttribute("documentCode", isbn);
			request.setAttribute("documentType", Constants.INFO_TYPE_BOOK);
		} catch (Exception e) {
			log.debug("BookAccessCheckInterceptor Exception : " + e.getMessage());
			log.debug("Before Return BookAccessCheck Interceptor : Invalid");
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return actionInvok.invoke();
		}

		HttpServletResponse response = ServletActionContext.getResponse();
		response.sendError(HttpServletResponse.SC_NOT_FOUND);
		return actionInvok.invoke();

	}

	@Override
	public void destroy() {
		log.info("BookAccess Check destroyed");
	}

}
