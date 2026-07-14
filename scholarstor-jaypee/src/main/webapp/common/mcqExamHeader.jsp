<%@ page import="com.mps.common.model.Institute"%>
<%@ page import="com.mps.journal.model.Journal"%>
<%@ page import="com.mps.journal.model.Subscription"%>
<%@ page import="com.mps.journal.model.Article"%>
<%@ page import="com.mps.common.model.SessionTrackingObject"%>
<%@ page import="com.mps.common.model.User"%>
<%@ page import="com.mps.common.model.SubjectCategoryData"%>
<%@ page import="com.mps.common.model.PublisherDTO"%>
<%@ page import="java.util.*"%>
<!--New Header-->
<%
	String refererUrl = (String) session.getAttribute("RefererUrl");
	SessionTrackingObject dtos = (SessionTrackingObject) session.getAttribute("STO");
	List<Institute> instituteList = null;
	User user = null;
	int cartCount = 0;
	if (dtos != null) {
		user = dtos.getUser();
		instituteList = dtos.getInstitutes();
	}
	
	pageContext.setAttribute("user", user);
	if(instituteList.isEmpty()){
		pageContext.setAttribute("institute", 0);
	}else{
		pageContext.setAttribute("institute", instituteList);
	}
	String serverHname= request.getServerName();
%>
<style>
.goog-te-gadget img {
    width: auto;
   }
   .headerDiv {
	height: 110px !important;
	padding-left: 50px;
	padding-right: 50px;
	padding-bottom: 10px !important;
	box-shadow: 0 4px 4px rgb(0 0 0/ 25%);
}

img.lpgout-img {
	width: 30px;
	height: 30px;
	margin-right: 5px;
}

.logo-width {
	width: 150px;
}
.logoutLink {
    justify-content: left;
}
.headerLinkSection {
	column-gap: 10px;
}
</style>
<header class="pb-1 mcqHeaderBorder">	 
	<div class="container-fluid">
			<div class="row align-items-center  ">
				<div class="col-12 col-sm-4 col-md-4 col-lg-4 mr-auto">
					<h1 class="logo py-3">
					<%if(serverHname.contains("obgynhub")){%>
					<a href="/home"> <img class="img-fluid" src="/assets/img/inca-obgyn.jpg" alt="PhysicianLibrary" /></a>
					<%}else if(serverHname.contains("jaypeedigital-staging.mpstechnologies")||serverHname.contains("guiderm")||serverHname.contains("localhost")) { %>
<!-- 				<h1 class="logo d-inline-block pt-lg-4"> -->
				<a href="/home"> <img class="img-fluid logo-width" src="/assets/img/Guiderm-logo_PNG.319a7770.png" alt='<s:text name="webapp.name" /> '>
				</a>
				</h1>
					<%}else{ %>
						<a href="/home"> <img class="img-fluid" src="/assets/img/LogoJPCel.png" alt='<s:text name="webapp.name" />'>
						</a>
					<%} %>
					</h1>
				</div>
				<% if(user != null){%>
					<div class="col-12 col-sm-2 col-md-3 col-lg-3">
					<%if(serverHname.contains("jaypeedigital-staging.mpstechnologies")||serverHname.contains("guiderm")||serverHname.contains("localhost")){%>
					<p class="pt-3 d-flex align-items-center  flex-row-reverse">
						<%}else{ %>
						<p class="headerLogoRight pt-3 d-flex align-items-center  flex-row-reverse">
						<% } %>
<!-- 						<p class="headerLogoRight pt-3 d-flex align-items-center  flex-row-reverse"> -->
							<%if(serverHname.contains("obgynhub")){%>
							<a href="/home"> <img class="img-fluid" src="/assets/img/sun-pharma-logo.png" alt='<s:text name="webapp.name" />'></a>
							<%}else if(serverHname.contains("jaypeedigital-staging.mpstechnologies")||serverHname.contains("guiderm")||serverHname.contains("localhost")) { %>
<!-- 				<h1 class="logo d-inline-block pt-lg-4"> -->
				<a href="/home">  <img class="img-fluid logo-width" src="/assets/img/glenmark-logo.790df646.jpg"  alt="JaypeeDigital">
				</a>
				</h1>
							<%}else{ %>
							<a href="/home"> <img class="img-fluid" src="/assets/img/smallLogoJP.png" alt='<s:text name="webapp.name" />'></a>
							<%} %>
							<span class="ml-2">Welcome <a href="javascript:;"><%=user.getLastName()%> <%=user.getFirstName()%> </a></span>
						</p>
					</div>
				<% } %>
			</div>
	</div>
</header>




 