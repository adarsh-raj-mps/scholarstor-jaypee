<%@ include file="/common/taglibs.jsp"%>
<%@ page import="org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices"%>
<%@ page import="javax.servlet.http.Cookie"%>
<%
	String logoutSuccessUrl = request.getHeader("referer");
	if (request.getSession(false) != null) {
		request.getSession().invalidate();
	}
	Cookie terminate = new Cookie(TokenBasedRememberMeServices.SPRING_SECURITY_REMEMBER_ME_COOKIE_KEY, null);
	String contextPath = request.getContextPath();
	terminate.setPath(contextPath != null && contextPath.length() > 0 ? contextPath : "/");
	terminate.setMaxAge(0);
	response.addCookie(terminate);
	response.sendRedirect(logoutSuccessUrl);
%>