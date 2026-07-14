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

#navbarNav .dropdown:hover>.dropdown-menu {
  display: block;
 
}
</style>

<!-- <div class="fixed-top">   JAYPEE-1732-->    
<div class="fixed-top" style="position: sticky; top: 0;">  
	<div class="header-top  clearfix">      
		<div class="container-fluid">
			<div class="row">
				<div class="col-md-12">
					<div class="row justify-content-end" style="background-color:white;">
       					<!-- Start Doceree Header -->

    						<c:if test="${not empty listAdvertisementImages}">
        						<c:forEach var="listadvert" items="${listAdvertisementImages}">
           							<c:if test="${listadvert.pageType eq 'AllPages' and listadvert.bannerType eq 'Top'}">
               							<div class="advertisement-block center">
                     				<c:choose>
                        			<c:when test="${not empty desktopUser}">
                            			<div class="desktopUser">
                                			${listadvert.adwordContent}
                            			</div>
                        			</c:when>
                        			<c:when test="${not empty mUser}">
                            			<div class="mUser">
                                			${listadvert.mAdwordContent}
                            			</div>
                        			</c:when>
                    				</c:choose>
                					</div>
            						</c:if>
        						</c:forEach>
    						</c:if>
					</div>
					
				<!-- Ends Doceree Header -->
				
					<div class="d-none d-lg-block">
						<!-- normal Logo -->
						<!-- Addedd listAdvertisementImages for JAYPEE-1674-->
						<c:if test="${not empty listAdvertisementImages}">
        						<c:forEach var="listadvert" items="${listAdvertisementImages}">  							
               						<c:choose>
     									<c:when test="${listadvert.pageType eq 'AllPages' and listadvert.bannerType eq 'Top'}">
   											     <a class="navbar-brandLogo" href="/journalDetails/${jCode}" style="background: none;margin-top: 110px;"> 
							                         <c:if test="${JournalLogo != 'NAT'}">
							                             <img src="${JournalLogo}" class="img-fluid img-width1 mt-3">
							                          </c:if>
							                          <c:if test="${societyLogon != 'NAT'}"> <br>
							                              <img src="${societyLogon}" class="img-fluid img-width1 mt-3">
							                           </c:if>
							                           <c:if test="${societyLogon1 != 'NAT'}"> <br>
							                              <img src="${societyLogon1}" class="img-fluid img-width1 mt-3">
							                           </c:if>
						                         </a>
                                        </c:when>
                                            <c:otherwise>
                                               <a class="navbar-brandLogo" href="/journalDetails/${jCode}" style="background: none"> 
							                         <c:if test="${JournalLogo != 'NAT'}">
							                             <img src="${JournalLogo}" class="img-fluid img-width1 mt-3">
							                          </c:if>
							                          <c:if test="${societyLogon != 'NAT'}"> <br>
							                              <img src="${societyLogon}" class="img-fluid img-width1 mt-3">
							                           </c:if>
							                           <c:if test="${societyLogon1 != 'NAT'}"> <br>
							                              <img src="${societyLogon1}" class="img-fluid img-width1 mt-3">
							                           </c:if>
						                         </a>
                                            </c:otherwise>
                                         </c:choose>             									
        						</c:forEach>
    						</c:if>
    						<c:if test="${ empty listAdvertisementImages}">
    						<a class="navbar-brandLogo" href="/journalDetails/${jCode}" style="background: none"> 
							                         <c:if test="${JournalLogo != 'NAT'}">
							                             <img src="${JournalLogo}" class="img-fluid img-width1 mt-3">
							                          </c:if>
							                          <c:if test="${societyLogon != 'NAT'}"> <br>
							                              <img src="${societyLogon}" class="img-fluid img-width1 mt-3">
							                           </c:if>
							                           <c:if test="${societyLogon1 != 'NAT'}"> <br>
							                              <img src="${societyLogon1}" class="img-fluid img-width1 mt-3">
							                           </c:if>
						                         </a>
						</c:if>
					</div>
					<!-- JAYPEE-1714-->
					<div class="row justify-content-end" style="font-family: sans-serif !important;">
						<div class="col-12 col-lg-12">
							<div class="container h-100"> 
							<div class="row h-100">
								<div class="col-12 col-sm-12 col-md-12 col-lg-8 align-self-center">
									<div class="content-left-space">
									<p class="text-white h6 mb-0">${journal.journalTitle}</p>
								</div>	
								</div>	
								<div class="col-12 col-sm-12 col-md-12 col-lg-4 align-self-center  align-items-end">
									<div class="d-flex justify-content-end">
										<% if(user == null){
											String journal_Code = request.getParameter("jCode"); 
										%> 
										   <%if(journal_Code.equals("IJRC")) {%>
										    <a href=" https://app.titan.email/login" target="_blank" id="ctl00_hypRegister" class="text-uppercase"><span><i class="fa fa-envelope"></i> IJRC Email</span></a>&nbsp;&nbsp; &nbsp;&nbsp;
										    <a href="https://manuscript.jaypeejournals.com/login/index.do?journalCode=${journal.journalCode}&register=1" target="_blank" id="ctl00_hypRegister" class="text-uppercase"><span><i class="fa fa-key"></i> Register</span></a>&nbsp;&nbsp; &nbsp;&nbsp;
											<a href="https://manuscript.jaypeejournals.com/login/index.do?journalCode=${journal.journalCode}" target="_blank" id="ctl00_loginButton" class="text-uppercase"><span><i class="fa fa-lock"></i> Login</span></a> 
											
											<%-- <div class="dropdown float-right ">
											    <a href="/journalLogin/${journal.journalCode}" id="ctl00_loginButton" class="text-uppercase"><span><i class="fa fa-lock"></i> Login</span></a>
											    <div class="dropdown-menu header-text dropdown-menu-right">
											      <a class="dropdown-item text-uppercase" href="/journalLogin">Access Login</a>
											      <a class="dropdown-item text-uppercase" href="${manuscriptBaseUrl}index.do?journalCode=${journal.journalCode}">Submission Login</a>
											 </div>
											 </div>
											--%>
											<nav class="navbar-dark">
												<button class="navbar-toggler ml-2 mt-1" type="button" data-toggle="collapse" data-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
													<i class="fa fa-bars" aria-hidden="true"></i>
												</button>
											</nav>
										   <% } else { %>
											<a href="https://manuscript.jaypeejournals.com/login/index.do?journalCode=${journal.journalCode}&register=1" target="_blank" id="ctl00_hypRegister" class="text-uppercase"><span><i class="fa fa-key"></i> Register</span></a>&nbsp;&nbsp; &nbsp;&nbsp;
											<a href="https://manuscript.jaypeejournals.com/login/index.do?journalCode=${journal.journalCode}" target="_blank" id="ctl00_loginButton" class="text-uppercase"><span><i class="fa fa-lock"></i> Login</span></a> 
											
											<%-- <div class="dropdown float-right ">
											    <a href="/journalLogin/${journal.journalCode}" id="ctl00_loginButton" class="text-uppercase"><span><i class="fa fa-lock"></i> Login</span></a>
											    <div class="dropdown-menu header-text dropdown-menu-right">
											      <a class="dropdown-item text-uppercase" href="/journalLogin">Access Login</a>
											      <a class="dropdown-item text-uppercase" href="${manuscriptBaseUrl}index.do?journalCode=${journal.journalCode}">Submission Login</a>
											 </div>
											 </div>
											--%>
											<nav class="navbar-dark">
												<button class="navbar-toggler ml-2 mt-1" type="button" data-toggle="collapse" data-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
													<i class="fa fa-bars" aria-hidden="true"></i>
												</button>
											</nav>
											<%} %>
										<% } else { %>  
											<a href="#" id="ctl00_hypRegister" class="text-uppercase">Welcome <%=user.getFirstName()%></a>&nbsp;&nbsp; &nbsp;&nbsp; <a href="/logout" id="ctl00_loginButton" class="text-uppercase"><span><i class="fa fa-lock"></i> Logout</span></a>
											<nav class="navbar-dark">
												<button class="navbar-toggler ml-2 mt-1" type="button" data-toggle="collapse" data-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
													<i class="fa fa-bars" aria-hidden="true"></i>
												</button>
											</nav>
										<%} %>
									</div>
								</div>					
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
	</div>
	<header id="header">
		 <div class="container">
			<div class="row">
				<div class="col-lg-12 col-md-12 col-sm-12">
					<nav class="navbar navbar-dark navbar-expand-lg m-0 p-0">
					<c:choose>
  						<c:when test="${empty journal}">
								<div class="collapse navbar-collapse" id="navbarNav">
								<!-- JAYPEE-1714-->
								<!-- <ul class="navbar-nav topNav content-left-space"> -->
									<ul class="navbar-nav topNav content-left-space" style="font-family: sans-serif !important;">
										<li class="nav-item"><a class="nav-link" href="/journalDetails/${jCode}">Home <span class="sr-only">(current)</span></a></li>
										<li class="nav-item dropdown"><a class="nav-link" role="button"  aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">About Journal</span></a>
										
											<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
												<a class="dropdown-item" href="/journal/${jCode}/page/about">Journal Information</a>
												<a class="dropdown-item" href="/editorialBoard/${jCode}">Editorial Board</a>
												<a class="dropdown-item" href="/journal/${jCode}/page/policy">Policy</a>
											</div>
										</li>
										<li class="nav-item dropdown"><a class="nav-link" role="button"  aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">Author Zone</span></a>
											<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
												<a class="dropdown-item" href="/journal/${jCode}/page/author_instructions">Author Instructions</a> <a class="dropdown-item" href="/manuscriptTrack/${jCode}">Track Manuscript</a>
											</div>
										</li>
										<li class="nav-item"><a class="nav-link" href="/journal/${jCode}">Current Issue</a></li>
										<li class="nav-item"><a class="nav-link" href="/lov/${jCode}">All Issues</a></li>
										<c:choose>
											<c:when test="${jCode == 'IJCPD'}">
												<li class="nav-item"><a class="nav-link" href="/journal/aop/${jCode}/1">Pre-production</a></li>
											</c:when>
											<c:otherwise>
        										<li class="nav-item"><a class="nav-link" href="/journal/aop/${jCode}/1">Online First</a></li>
    										</c:otherwise>
    									</c:choose>
										<li class="nav-item dropdown"><a class="nav-link" role="button" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">Business Opportunities</span></a>
											<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
											<!--<a class="dropdown-item" href="/subscribeJournal/${jCode}">Subscription</a> --> 
												<a class="dropdown-item" href="/journal/${jCode}/page/advertisement">Advertisement</a> <a class="dropdown-item" href="/journal/invoice/${jCode}">Generate Online Invoice</a> <a class="dropdown-item" href="/journal/hardcopy/${jCode}">Order Hard Copy</a> <a class="dropdown-item" href="/journal/reprints/${jCode}">Order Reprint</a> <a
													class="dropdown-item" href="/journal/rights/${jCode}">Rights & Permissions</a>
											</div>
										</li>
										<li class="nav-item"><a class="nav-link" href="/subscribeJournal/${jCode}">Subscription</a></li>
										<li class="nav-item dropdown"><a class="nav-link" role="button" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">Contact Us</span></a>
											<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
												<a class="dropdown-item" href="/journal/${journal.journalCode}/page/Contact-Us">Contact Us</a> 
												<a href="/journal/${journal.journalCode}/page/grievance-redressal">Grievance Redressal</a>
											</div>
										</li>
									</ul>
								</div>
						</c:when>
					<c:otherwise>
						<div class="collapse navbar-collapse" id="navbarNav">
						<!-- JAYPEE-1714-->
						<!-- <ul class="navbar-nav topNav content-left-space"> -->
							<ul class="navbar-nav topNav content-left-space" style="font-family: sans-serif !important;">
								<li class="nav-item"><a class="nav-link" href="/journalDetails/${journal.journalCode}">Home <span class="sr-only">(current)</span></a></li>
								<li class="nav-item dropdown"><a class="nav-link" role="button"  aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">About Journal</span></a>
									<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
										<a class="dropdown-item" href="/journal/${journal.journalCode}/page/about">Journal Information</a>
										<a class="dropdown-item" href="/editorialBoard/${journal.journalCode}">Editorial Board</a>
										<a class="dropdown-item" href="/journal/${journal.journalCode}/page/policy">Policy</a>
									</div>
								</li>
								<li class="nav-item dropdown"><a class="nav-link" role="button" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">Author Zone</span></a>
									<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
										<a class="dropdown-item" href="/journal/${journal.journalCode}/page/author_instructions">Author Instructions</a> <a class="dropdown-item" href="/manuscriptTrack/${journal.journalCode}">Track Manuscript</a>
									</div>
								</li>
								<li class="nav-item"><a class="nav-link" href="/journal/${journal.journalCode}">Current Issue</a></li>
								<li class="nav-item"><a class="nav-link" href="/lov/${journal.journalCode}">All Issues</a></li>
								<c:choose>
									<c:when test="${jCode == 'IJCPD'}">
										<li class="nav-item"><a class="nav-link" href="/journal/aop/${journal.journalCode}/1">Pre-Production</a></li>
									</c:when>
									<c:otherwise>
        								<li class="nav-item"><a class="nav-link" href="/journal/aop/${journal.journalCode}/1">Online First</a></li>
    								</c:otherwise>
    							</c:choose>
								<li class="nav-item dropdown"><a class="nav-link" role="button" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">Business Opportunities</span></a>
									<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
										<%-- <a class="dropdown-item" href="/subscribeJournal/${journal.journalCode}">Subscription</a> --%>
										 <a class="dropdown-item" href="/journal/${journal.journalCode}/page/advertisement">Advertisement</a> <a class="dropdown-item" href="/journal/invoice/${journal.journalCode}">Generate Online Invoice</a> <a class="dropdown-item" href="/journal/hardcopy/${journal.journalCode}">Order Hard Copy</a> <a class="dropdown-item" href="/journal/reprints/${journal.journalCode}">Order Reprint</a> <a
											class="dropdown-item" href="/journal/rights/${journal.journalCode}">Rights & Permissions</a>
									</div>
								</li>
								<li class="nav-item"><a class="nav-link" href="/subscribeJournal/${jCode}">Subscription</a></li>
									<li class="nav-item dropdown"><a class="nav-link" role="button" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">Contact Us</span></a>
									<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
										<a class="dropdown-item" href="/journal/${journal.journalCode}/page/Contact-Us">Contact Us</a> 
										<a href="/journal/${journal.journalCode}/page/grievance-redressal">Grievance Redressal</a>
										
									</div>
								</li>
								<!--  <li class="nav-item"><a class="nav-link" href="/journal/${journal.journalCode}/page/Contact-Us">Contact Us</a></li>-->
							</ul>
						</div>
						
					</c:otherwise>
			</c:choose>
					</nav>
				</div>
			</div>
		 </div>
	</header>
</div>
<c:choose>
 <c:when test="${empty journal}">
<div class="container">
	<div class="row d-lg-none">
		<div class="col-12 col-sm-12 col-md-12 col-lg-8 mb-2 text-center d-inline-block">
			<div class="d-flex justify-content-center">
			<span class="d-inline-block" style="margin: auto;"><c:if test="${JournalLogo != 'NAT'}"> <a class="" href="/journalDetails/${jCode}"> <img src="${JournalLogo}" class="img-fluid img-width1"></a> </c:if></span>
			<span class="d-inline-block mx-2" style="margin: auto;"><c:if test="${societyLogon != 'NAT'}"> <a class="" href="/journalDetails/${jCode}"> <img src="${societyLogon}" class="img-fluid img-width1 "></a> </c:if>
			</span>
			<span class="d-inline-block" style="margin: auto;"><c:if test="${societyLogon1 != 'NAT'}"> <a class="" href="/journalDetails/${jCode}"> <img src="${societyLogon1}" class="img-fluid img-width1"></a> </c:if>
			</span>
			</div>
		</div>
	</div>
</div>
	</c:when>
	<c:otherwise>
<div class="container">
	<div class="row d-lg-none">
		<div class="col-12 col-sm-12 col-md-12 col-lg-8 mb-2 text-center d-inline-block">
			<div class="d-flex justify-content-center">
			<span class="d-inline-block" style="margin:auto;"><c:if test="${JournalLogo != 'NAT'}"> <a class="" href="/journalDetails/${journal.journalCode}"> <img src="${JournalLogo}" class="img-fluid img-width1"></a> </c:if></span>
			<span class="d-inline-block mx-2" style="margin: auto;"><c:if test="${societyLogon != 'NAT'}"> <a class="" href="/journalDetails/${journal.journalCode}"> <img src="${societyLogon}" class="img-fluid img-width1 "></a> </c:if>
			</span>
			<span class="d-inline-block" style="margin: auto;"><c:if test="${societyLogon1 != 'NAT'}"> <a class="" href="/journalDetails/${journal.journalCode}"> <img src="${societyLogon1}" class="img-fluid img-width1"></a> </c:if>
			</span>
			</div>
		</div>
	</div>
</div>
	</c:otherwise>
</c:choose>
