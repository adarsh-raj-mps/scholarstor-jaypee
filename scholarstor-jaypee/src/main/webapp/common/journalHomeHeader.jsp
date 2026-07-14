<%@ include file="/common/taglibs.jsp"%>
<%@ page import="com.mps.common.model.Institute"%>
<%@ page import="com.mps.journal.model.Journal"%>
<%@ page import="com.mps.common.model.Advertisement"%>
<%@ page import="com.mps.journal.model.Subscription"%>
<%@ page import="com.mps.journal.model.Article"%>
<%@ page import="com.mps.common.model.SessionTrackingObject"%>
<%@ page import="com.mps.common.model.User"%>
<%@ page import="com.mps.common.model.SubjectCategoryData"%>
<%@ page import="com.mps.common.model.PublisherDTO"%>
<%@ page import="com.mps.common.model.MenuDetail"%>
<%@ page import="com.mps.common.Constants"%>
<%@ page import="com.mps.common.model.Role"%>
<%@ page import="java.util.*"%>
<!--New Header-->
<%
	String refererUrl = (String) session.getAttribute("RefererUrl");

	SessionTrackingObject dtos = (SessionTrackingObject) session.getAttribute("STO");
	List<Institute> instituteList = null;
	User user = null;
	int cartCount = 0;
	String role = "reader";
	String masqueradeUser = null;
	if (dtos != null) {
		user = dtos.getUser();
		instituteList = dtos.getInstitutes();
		cartCount = dtos.getShoppingCartCount();
		if (user != null && user.getRoles() != null) {
			Set<Role> roles = user.getRoles();
			for (Role uRole : roles) {
				if (uRole.getRoleCode().equalsIgnoreCase(Constants.CS_ROLE)) {
					role = uRole.getRoleCode();
				}
			}
			masqueradeUser = user.getUserType();
		}
	}
	pageContext.setAttribute("instituteList", instituteList);
	pageContext.setAttribute("user", user);
%>
<!-- Scholarstor-1424(To display hover for drop-downmenu in journal header) -->
<style>

#navbarSupportedContent .dropdown:hover>.dropdown-menu {
  display: block;
}
</style>
<div class="header-top clearfix">
	<div class="container">
		<div class="row">
			<div class="col-md-12">
				<div class="pull-left">
					<a target="_blank" href="https://www.facebook.com/jaypeemedicalpublishers1"><i class="fa fa-facebook"></i></a> &nbsp;&nbsp; 
					<a target="_blank" href="https://twitter.com/jaypeejournals"><img src="/assets/img/Twitter-logo/x-twitter.svg" fill="white" height="12.08px" width="13px" aria-hidden="true" alt="T"></a> &nbsp;&nbsp; 
					<a target="_blank" href="https://www.instagram.com/jaypeemedicalpublishers"><i class="fa fa-instagram"></i></a>
				</div>
				
				<% if(user == null){%> 
					<div class="pull-right">
						<a href="https://manuscript.jaypeejournals.com/login/index.do?register=1" target="_blank" id="ctl00_hypRegister" ><span><i class="fa fa-key"></i> Register</span></a>&nbsp;&nbsp; &nbsp;&nbsp; 
						 <div class="dropdown float-right ">
						
						    <a href="https://manuscript.jaypeejournals.com/login/index.do?" target="_blank" id="ctl00_loginButton"><span><i class="fa fa-lock"></i> Login</span></a>
						   <%--  <div class="dropdown-menu header-text dropdown-menu-right">
						      <a class="dropdown-item" href="/journalLogin">Access Login</a>
						      <a class="dropdown-item" href="${manuscriptBaseUrl}index.do">Submission Login</a>
						    </div> --%>
						 </div>
					</div>
				<% } else { %>
					<div class="pull-right">
						<a href="#" id="ctl00_hypRegister"><span><i class="fa fa-key text-uppercase"></i> Welcome <%=user.getFirstName()%></span></a>&nbsp;&nbsp; &nbsp;&nbsp; <a href="/logout" id="ctl00_loginButton" class=""><span><i class="fa fa-lock"></i> Logout</span></a>
					</div>
				<%} %>
				
				
			</div>
		</div>
	</div>
</div>
<header id="header" style="color: #fff; padding: 8px 0 4px 0;">
	<div class="container">
		<div class="row">
			<div class="col-lg-12 col-md-12 col-sm-12">
				<!-- Website Logo -->
				<div class="row">
					<div class="col-md-6 col-sm-6">
						<a href="/journalHome"><img src="/assets/img/logo1.png" alt='<s:text name="company.name.journal"/>' style="width: 42px; margin-right: 10px;"></a> <span class="logoTxt"><strong><s:text name="company.name.journal"/></strong><s:text name="webapp.journal.tagline"/></span>
					</div>
					
					<div class="col-md-6 col-sm-6" style="margin-top: 4px;">
						<div class="container-1 ml-0 ml-sm-auto">
						<form action="/searchAction" id="custom-search-form" class="form-search form-horizontal m-0">
						<input type="hidden" id="journalFlag" name="journalFlag" value="journalAll">
							<input type="text" id="searchTerm" name="searchTerm" required placeholder="Search...">
							
							<button type="submit" class="icon searchIconBg">
									<i class="fa fa-search"></i>
									</button>
								<div class="searchOption">
									<span class="float-left"><a href="/advSearchAction?journalFlag=journalAll" class="text-white"> Advanced Search </a></span> <span class="float-right"><a href="/searchByBrowse" class="text-white"> Browse by Speciality </a></span>
								</div>
							</form>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
</header>
<div class="clearfix bg-white">
	<div class="container">
		<div class="row">
			<div class="col-lg-12 col-md-12 col-sm-12">
				<nav class="main-menu navbar navbar-expand-md p-0 navbar-light w-100">
					<!-- <button class="navbar-toggler my-2  ml-auto" type="button" data-toggle="collapse" data-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
						<span class="navbar-toggler-icon"></span>
					</button> -->
					<div class="hamburger d-lg-none ml-auto mr-1" id="hamburger-2" data-toggle="collapse" data-target="#navbarSupportedContent">
				          <span class="line"></span>
				          <span class="line"></span>
				          <span class="line"></span>
				        </div>
					<div class="collapse navbar-collapse " id="navbarSupportedContent">
						<ul class="header-nav navbar-nav ml-auto ml-md-0 ml-lg-auto flex-wrap clearfix">
							<li class="menu-item"><a href="/journalHome">Home</a></li>
							<li class="menu-item"><a href="/journalPage/about-us">About Us</a></li>
							<li class="nav-item dropdown">
								<a class="menu-item selectedMenuItem dropdown-toggle" role="button"  aria-haspopup="true" aria-expanded="false" href="#">Journals</a>
								<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							          <a class="dropdown-item" href="/searchByBrowse">Browse Journals</a>
							          <a class="dropdown-item" href="https://forms.office.com/Pages/ResponsePage.aspx?id=UKh_npX9t0e9oqUcNX1grlUJjUX1fohMl7WXi6JIacZUNVFRUEc0R0tDM0s4QTJGRFUyUUZOQlFFRyQlQCN0PWcu">Propose a Journal</a>
						        </div>
							</li>
							<li class="nav-item dropdown">
								<a class="menu-item selectedMenuItem dropdown-toggle" role="button"  aria-haspopup="true" aria-expanded="false" href="#">Business with us</a>
								<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							          <a class="dropdown-item" href="/journalPage/advertisement">Advertisement</a>
							          <a class="dropdown-item" href="/journalPage/customised-prints">Customised Prints</a>
						        </div>
							</li>
							<!-- 							<li class="menu-item"><a href="/journalPage/for-authors">For Authors</a></li> -->
                              <li class="nav-item dropdown">
								<a class="menu-item selectedMenuItem dropdown-toggle" role="button"  aria-haspopup="true" aria-expanded="false" href="#">For Stakeholder</a>
								<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							          <a class="dropdown-item" href="/journalPage/for-authors">Authors</a>
							          <a class="dropdown-item" href="/journalPage/for-reviewers">Reviewers</a>
							          <a class="dropdown-item" href="/journalPage/for-editors">Editors</a>
						        </div>
							</li>
<!-- 							<li class="menu-item"><a href="/journalPage/for-reviewers">For Reviewers</a></li> -->
                            <li class="menu-item"><a href="/journalPage/jplogue">JPLogue - The Newsletter</a></li>
                            <li class="menu-item"><a href="/journalPage/for-policies">Policies</a></li>
							<li class="menu-item"><a href="/journalPage/for-subscribers">For Subscribers</a></li>
							<li class="menu-item"><a href="/journalPage/Contact-Us">Contact Us</a></li>
						</ul>
					</div>
				</nav>
				<div id="responsive-menu-container" class=""></div>
			</div>
		</div>
	</div>
</div>
<div class="clearfix"></div>
