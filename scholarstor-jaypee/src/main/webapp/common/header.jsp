<%@ page import="com.mps.common.model.Institute"%>
<%@ page import="com.mps.journal.model.Journal"%>
<%@ page import="com.mps.journal.model.Subscription"%>
<%@ page import="com.mps.journal.model.Article"%>
<%@ page import="com.mps.common.model.SessionTrackingObject"%>
<%@ page import="com.mps.common.model.User"%>
<%@ page import="com.mps.common.model.Role"%>
<%@ page import="java.util.Set" %>
<%@ page import="com.mps.common.Constants" %>
<%@ page import="com.mps.common.model.SubjectCategoryData"%>
<%@ page import="com.mps.common.model.PublisherDTO"%>
<%@ page import="java.util.*"%>
<!--New Header-->

<%
	String refererUrl = (String) session.getAttribute("RefererUrl");
    String autoRegistration=(String)session.getAttribute("autoRegistration");
    session.setAttribute("autoRegistration",null);
	SessionTrackingObject dtos = (SessionTrackingObject) session.getAttribute("STO");
	List<Institute> instituteList = null;
	User user = null;
	int cartCount = 0;
	boolean isReferrel= false;
	if (dtos != null) {
		user = dtos.getUser();
		instituteList = dtos.getInstitutes();
		cartCount = dtos.getShoppingCartCount();
		isReferrel= dtos.isReferrelVal();
	}
	pageContext.setAttribute("user", user);
	if(instituteList == null || instituteList.isEmpty()){
		pageContext.setAttribute("institute", 0);
	}else{
		pageContext.setAttribute("institute", instituteList);
	}
	String serverHname= request.getServerName();
	
	String userEndDate=(String)request.getAttribute("UserEndGracePeriod");
	String userSGPDate=(String)request.getAttribute("UserStartGracePeriod");
	String available=(String)request.getAttribute("dateAvailable");
	String InstSGPDate =(String)request.getAttribute("InstStartGracePeriod");
	String InstEndDate=(String)request.getAttribute("InstEndGracePeriod");
	String Institutename=(String)request.getAttribute("instname");
	System.out.println("INSTITUTE NAME :: "  + Institutename);
	String map=(String)request.getAttribute("map");
	String userrole=null;
	if(user!=null){
	Set<Role> roles = user.getRoles();
	for (Role role : roles) {	
    if(Constants.ROLE_INSR.equalsIgnoreCase(role.getRoleCode())){
    userrole="ROLE_INSR";
    }
	}
	} 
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
<%if(serverHname.contains("entdigitallibrary")  && user == null ){%>
<script>
var keys;
$(document).ready(function(){
	var url = location.hostname;
	window.location="/entPharmaHome";
 });
</script>
<%}else if(serverHname.contains("respiratorydigitallibrary")  && user == null ){%>
<script>
$(document).ready(function(){
	var url = location.hostname;
	window.location="/organsPharmaHome";
 });
</script>
<%}else if(serverHname.contains("obgynhub")  && user == null ){%>
<script>
$(document).ready(function(){
	var url = location.hostname;
	window.location="/obgynPharmaHome";
 });
</script>
<%}else if(serverHname.contains("physicianlibrary")  && user == null ){%>
<script>
$(document).ready(function(){
	var url = location.hostname;
	window.location="/iMedicineHome";
 });
</script>
<%}else if(serverHname.contains("ortholibrary")  && user == null ){%>
<script>
$(document).ready(function(){
	var url = location.hostname;
	window.location="/orthoPharmaHome";
 });
</script>
<%}else if(serverHname.contains("digitallibrary")  && user == null ){%>
<script>
$(document).ready(function(){
	var url = location.hostname;
	window.location="/sunPharmaHome";
 });
</script>
<%} %>
<%if(serverHname.contains("ciplamed")){ %>
<header class="pb-1 pb-sm-0">
	<div class="container">
		<div class="row">
		<!-- for mobile login option -->
			<div class=" col-12 col-sm-12 col-md-3 col-lg-3 mobStyle d-block d-md-none text-right">
					<%
						if (user == null) {
					%>
					<a class="nav-link text-uppercase lastBefore" href="#/" id="signInMsg">Sign in</a>
					<%
						} else {
					%>
				<div class="dropdown">		 
				  <a class="py-2 dropdown-toggle lastBefore" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
				    Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
				  </a>
				  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
				    <%
						if (user != null) {
					%>
						<a class="nav-link text-uppercase" href="/ciplaSubscribedContent"><span>Subscribed Content</span></a> 
						<a class="nav-link text-uppercase" href="/ciplaUserAccount"><span>My Account</span></a>
					<%
						}
					%>
				    <div class="dropdown-divider"></div>
				    <a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
				  </div>
				  </div>
					<%
						}
					%>
	
			</div>
			<div class="col-12 col-sm-4 col-md-3 col-lg-3 d-flex align-items-center">
				<h1 class="logo logocipla d-inline-block py-lg-4">
					<a href="https://ciplamed.com" target="_blank"> <img class="img-fluid" src="/assets/img/jaypee-ciplamed.jpg" alt='<s:text name="webapp.name" />'>
					</a>
				</h1>
			</div>
			
			<div class="col-12 col-sm-8 col-md-9 col-lg-9">
			<div class="row ">
				<section class="navbar navbar-expand-md  col-12 col-md-12 pt-0" id="topNavBar">
						<div class="collapse navbar-collapse" id="topNavlinks">
						<ul class="navbar-nav ml-auto mb-0" >
							<li class="dropdown">
									<%
										if (user == null) {
									%>
									<a class="nav-link text-uppercase lastBefore" href="#/" id="signInMsg" onclick="signInMsg();">Sign in</a>
									<%
										} else {
									%>
										<%if (user.getLastName()!=null){%> 
								  <a class="nav-link dropdown-toggle " href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
								    Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
								  </a>
								  <%}else{ %>
								  <a class="nav-link dropdown-toggle " href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
								    Welcome <span class="text-dark"><%=user.getFirstName()%></span>
								  </a>
								  <%} %>
								  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
								    <%
										if (user != null) {
									%>
										<a class="nav-link text-uppercase" href="/ciplaSubscribedContent"><span>Subscribed Content</span></a> 
										<a class="nav-link text-uppercase" href="/ciplaUserAccount"><span>My Account</span></a>
									<%
										}
									%>
								    <div class="dropdown-divider"></div>
								    <a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
								  </div>
									<%
										}
									%>
							</li>
						</ul>
						</div>
					</section>
				</div>
				<div class="row mb-2">
					<div class="col-md-7 col-lg-7 col-sm-7 col-6">
						<c:if test="${not empty ciplaLogoURL}">
							<div class="headerMidLogo">
								<img src="${ciplaLogoURL}" class="img-fluid" />
							</div>
						</c:if>
					</div>
					<div class="col-md-5 col-lg-5 col-sm-5 col-6 ml-auto">
						<a href="/home"> <img class="img-fluid ciplaJpLogo" src="/assets/img/logo-top-cipla.png" alt="JaypeeDigital"></a>
					</div>
				</div>
			</div>
	 	</div>
	 	<%
				if (instituteList != null && !instituteList.isEmpty()) {
					%>
		<div class="row justify-content-end">
			
			<%}else{ %>
			<div class="row justify-content-center">
			<%} %>
			<div class="col-md-7 mb-2">
				<div class="d-flex align-items-center mt-1">
					<div class="searchTxtBox flex-fill">
						<form action="/searchAction" id="custom-search-form" class="form-search form-horizontal m-0">
							<div class="input-group">
								<div class="input-group-prepend search-group">
								    <a class=" dropdown-toggle btn btn-light border"   data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">All</a>
								    <div class="dropdown-menu documentSearch">
								       <a class="dropdown-item" href="#">All</a>
								      <a class="dropdown-item" href="#">Journal</a>
								      <a class="dropdown-item" href="#">Book</a>
								      <a class="dropdown-item" href="#">Video</a>
								      
								    </div>
								  </div>
								  <input type="hidden" id="searchTypeFlag" name="searchTypeFlag" >
								<input type="text" id="searchTerm" name="searchTerm" class="search-query form-control" required placeholder="Explore here...">
								<div class="input-group-append">
									<button type="submit" class="btn text-white"><i class="fa fa-search"></i></button>
								</div>
							</div>
						</form>
					</div>
					<div class="">
						<span class="advSearchDD " data-toggle="dropdown" aria-haspopup="true" aria-expanded="false"><i class="fa-2x fa fa-chevron-circle-down" aria-hidden="true"></i></span>
						<div class="dropdown-menu">
							<a class="dropdown-item" href="/advSearchAction"><s:text name="common.advancedSearch" /></a> 
							<a class="dropdown-item" href="#" id="openMedicalDictionary"  >Medical Dictionary</a>
						</div>
					</div>
					
				</div>
				
			</div>
			<%
				if (instituteList != null && !instituteList.isEmpty()) {
					%>
						<div class="col-12 col-sm-3 col-md-3 col-lg-3">
							<p class="headerLogoRight pt-0 mt-1 mb-1 text-right">
							<% if(instituteList.get(0).getBelongsConsortia().equalsIgnoreCase("Y")){ %>
			 					<span class="test">Access provided by <%=instituteList.get(0).getInstituteName()%>(<%=instituteList.get(0).getDisplayName()%>)</span>
							<% } else { %>
							<span class="test">Access provided by <%=instituteList.get(0).getInstituteName()%></span>
						<%} %>
							</p>
						</div>						
					
						<% } %>
		</div>
	</div>
	</div>
</header>
<!-- set up the modal to start hidden and fade in and out -->
<div id="mySignInMsgModal" class="modal fade"  data-backdrop="static" data-keyboard="false" style="max-width: 445px !important; margin: 6.75rem auto; !important">
  <div class="modal-dialog" role="document">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title" id="exampleModalLabel12">LOG IN</h5>
		<a href="https://ciplamed.com" target="_blank"> <img class="img-fluid" src="/assets/img/jaypee-ciplamed.jpg" alt="JaypeeDigital" style=" width: 61%; margin-left: 34%;">
					</a>
        <button type="button" class="close" data-dismiss="modal" aria-label="Close">
          <span aria-hidden="true">&times;</span>
        </button>
      </div>
      <div class="modal-body">
			<form id="loginFormH">	
								<input type="hidden" id="isbnH" value=""/>
								<div id="getAccessMsgH" class="alert alert-success fade show" style="display: none;padding: 4px 3px 3px;margin-top: 8px;background-color: #c53434;color: white;   text-align: center;"></div>
								<fieldset class="control-group">
								<div class="controls">
								<span id="usernameErrorH"></span></div>
								<input type="text" name="username" value="" id="usernameH" class="form-control rounded-0 mb-2" autocomplete="off" placeholder="Username">
								</fieldset>
								<fieldset class="control-group">
								<div class="controls">
								<span id="passwordErrorH"></span></div>
								<input type="password" name="password" id="passwordH" class="form-control rounded-0 mb-2" placeholder="Password" autocomplete="off">
								</fieldset>
								<div class="pwstrength_viewport_progress"></div>
								<div class="d-flex justify-content-between">
								<div class="formButton" id="wwctrl_loginForm_login"><input type="submit" value="Login" id="confirmmsg" name="login" class="btn btn-primary rounded-0" autocomplete="off">
								</div><a href="#" class="btn btn-primary rounded-0" data-dismiss="modal"><strong>Cancel</strong></a>	
								</div>
								<input type="hidden" name="uname" id="uname">
			</form>
      </div>
    </div>
  </div>
</div>
<%}else{ %>
<header class="pb-1 pb-sm-0">
	<%-- <div class="container-fluid navBg ">
		<div class="row">
			<div class="container">
				<div class="row pr-0 pl-0 position-relative">
					<section class="col-10 col-lg-5 text-right  d-flex flex-row-reverse ">
						<ul class="top-nav navbar navbar-expand-lg">
							<li class="dropdown">
								<a class="cart-button" href="/showCart"> <span class="item-number "><%=cartCount%></span> 
								<svg class="cart-svg" width="16" height="16" viewBox="0 0 16 16">
			                        <path d="M15.32 2.405H4.887C3 2.405 2.46.805 2.46.805L2.257.21C2.208.085 2.083 0 1.946 0H.336C.1 0-.064.24.024.46l.644 1.945L3.11 9.767c.047.137.175.23.32.23h8.418l-.493 1.958H3.768l.002.003c-.017 0-.033-.003-.05-.003-1.06 0-1.92.86-1.92 1.92s.86 1.92 1.92 1.92c.99 0 1.805-.75 1.91-1.712l5.55.076c.12.922.91 1.636 1.867 1.636 1.04 0 1.885-.844 1.885-1.885 0-.866-.584-1.593-1.38-1.814l2.423-8.832c.12-.433-.206-.86-.655-.86 " fill="#fff"></path>
			                    </svg>
								</a>
							</li>
						</ul>
					</section>
				</div>
			</div>
		</div>
	</div> --%>
	<div class="container">
		<div class="row">
			<div class="col-12 col-sm-12 col-md-4 col-lg-4 d-flex align-items-center">
	<% if(instituteList != null && !instituteList.isEmpty() || user != null ){ %>		
				<%if(serverHname.contains("entdigitallibrary") ){%>
				<h1 class="logo d-inline-block pt-lg-4">
				<a href="/home"> <img class="img-fluid" src="/assets/img/sun-ent_logo.jpg" alt='<s:text name="webapp.name" /> '>
					</a>
				</h1>
				<%} else if(serverHname.contains("ortholibrary")) { %>
				<h1 class="logo d-inline-block pt-lg-4">
				<a href="/home"> <img class="img-fluid" src="/assets/img/DRL-ortho_logo.jpg" alt='<s:text name="webapp.name" /> '>
				</a>
				</h1>
<!-- 				JAYP-77 -->
				<%}else if(serverHname.contains("guiderm")) { %>
				<h1 class="logo d-inline-block pt-lg-4">
				<a href="/home"> <img class="img-fluid logo-width" src="/assets/img/Guiderm-logo_PNG.319a7770.png" alt='<s:text name="webapp.name" /> '>
				</a>
				</h1>
				<%}else if(serverHname.contains("physicianlibrary")) { %>
				<h1 class="logo d-inline-block pt-lg-4">
				<a href="/home"> <img class="img-fluid" src="/assets/img/Drl-Phy-Logo.jpg" alt="PhysicianLibrary" /></a></h1>
				<%} else if(serverHname.contains("obgynhub")) { %>
				<h1 class="logo d-inline-block pt-lg-4">
				<a href="/home"> <img class="img-fluid" src="/assets/img/inca-obgyn.jpg" alt="PhysicianLibrary" /></a></h1>
				<% }else{%>
				<h1 class="logo d-inline-block pt-lg-4">
				<a href="/home"> <img class="img-fluid" src="${publisherDetail.headerLogo}" alt='<s:text name="webapp.name" /> '>
					</a>
				</h1>
				  <%} %>
				
				<%} else { %>
				<h1 class="logo d-inline-block py-lg-4">
					<a href="/home"> <img class="img-fluid" src="${publisherDetail.headerLogo}" alt='<s:text name="webapp.name" /> '>
					</a>
				</h1><% }%>
				<section class="d-inline-block navbar-expand-md ml-auto">
					<div class="hamburger d-md-none" id="hamburger-2" data-toggle="collapse" data-target="#topNavlinks">
						<span class="line"></span> <span class="line"></span> <span class="line"></span>
					</div>
				</section>
			</div>
			<div class="col-12 col-sm-12 col-md-8 col-lg-8">
			<%if(autoRegistration == null){ %>
			<div class="row my-lg-3">
				<section class="navbar navbar-expand-md  col-12 col-md-12 pb-0 pt-0" id="topNavBar">
						<div class="collapse navbar-collapse" id="topNavlinks">
						<ul class="navbar-nav ml-auto mb-0" >
						<% if ( user !=null || (instituteList != null && !instituteList.isEmpty()) ){%>
							<li class="nav-item"><a class="nav-link text-uppercase feedbackModal" href="javascript:void(0)" data-toggle="modal"><span>FEEDBACK</span></a></li>
						
						     <!-- JAYPEE-1658 -->
						     <%if(serverHname.contains("jaypeedigital") || serverHname.contains("localhost")  ){%>
							 	<% if ( user !=null && (instituteList == null || instituteList.isEmpty())){%>
							    	 <li class="nav-item"><a class="nav-link text-uppercase" href="/subscribedContent"><span>Subscribed Content</span></a></li>
							 	<%} else if(instituteList != null && !instituteList.isEmpty()) { %>
							   	    <li class="nav-item"><a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a></li>
								<%}%>
							<%}%>
							
							 
						
						<%}%>	
							<%
							if (user == null && (instituteList== null || instituteList.isEmpty())) {%>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/freeTrial"><span>ASK FOR A TRIAL</span></a></li>
							<% } %>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/contactUs"><span>CONTACT US</span></a></li>
				<li class="dropdown d-none d-md-block">
					<%
						if (user == null && instituteList != null && !instituteList.isEmpty()) {
					%>
								<a class="nav-link text-uppercase" dropdown-toggle data-toggle="dropdown" href="/authenticate" id="loginLink">Sign in</a>
									<div class="dropdown-menu">
											    <a class="dropdown-item text-uppercase" href="/authenticate">Access Login</a>
											     <a class="dropdown-item text-uppercase" href="${adminLogin}">Admin Login</a>
									</div>
									
						<%}else if(instituteList == null || instituteList.isEmpty() && user == null){ %>
									 <a class="nav-link text-uppercase " href="/authenticate" id="loginLink">Sign in</a>
						 
						 <%} else if(instituteList == null || instituteList.isEmpty() && user != null){ %>
						 
										 <a class="nav-link dropdown-toggle " href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
								Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
							  </a>
							  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
							  <% if ( user!=null && user.getCustomerType().equalsIgnoreCase("SUNPHARMA")) { %> 
								<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
							  <% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("ENTPHARMA") || user.getCustomerType().equalsIgnoreCase("OBGYNPHARMA")){ %>
								<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
							  <% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("ORGANSPHARMA")){ %>
								<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
							   <% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("IMEDICINE")){ %>
								<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
							   <% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("ORTHOPHARMA")){ %>
									<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
							   <% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("GUIDERM")) { %>
									<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a>
										<% }
							  	else{ %>
						   
						   <!--Added if Condition for JAYPEE-1658      -->                        
						  		 	<% if ( user!=null && user.getCustomerType().equalsIgnoreCase("JAYPEE")) { %>
								
							     	<% }else{ %>
							     		 <a class="nav-link text-uppercase" href="/subscribedContent"><span>Subscribed Content1</span></a> 
							     	<% } %>
						            
							   	<% } %>
								<a class="nav-link text-uppercase" href="/myAccount"><span>My Account</span></a>
								<% if ( user!=null && (user.getCustomerType().equalsIgnoreCase("SUNPHARMA") || user.getCustomerType().equalsIgnoreCase("ENTPHARMA")|| user.getCustomerType().equalsIgnoreCase("ORGANSPHARMA") || user.getCustomerType().equalsIgnoreCase("ORTHOPHARMA") || user.getCustomerType().equalsIgnoreCase("IMEDICINE") || user.getCustomerType().equalsIgnoreCase("OBGYNPHARMA"))) { %> 
								<a class="nav-link text-uppercase " href="/logoff" id="loginLink">Sign off</a>
								<%}else{ %>
								<a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
				  				<% } %>
				  		</div>
				  <% }else if(instituteList != null  && user != null) { %>
							  <a class="nav-link dropdown-toggle " href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
					Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
				  </a>
				  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
					<%
						if (user != null) {
					%>
					    <% if ( user!=null && user.getCustomerType().equalsIgnoreCase("SUNPHARMA")) { %> 
							<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
						<%}else if ( user!=null && user.getCustomerType().equalsIgnoreCase("ENTPHARMA") || user.getCustomerType().equalsIgnoreCase("OBGYNPHARMA")) { %>
							<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a>
						<% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("ORGANSPHARMA")) { %>
						    <a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a>
						<% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("IMEDICINE")) { %>
						<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a>
						<% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("ORTHOPHARMA")) { %>
						<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a>
						<% }else if ( user!=null && user.getCustomerType().equalsIgnoreCase("GUIDERM")) { %>
						<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a>
						<% }
						else{ %>   
						
						  <!--Added if Condition for JAYPEE-1658      -->                        
						 	<% if ( user!=null && user.getCustomerType().equalsIgnoreCase("JAYPEE")) { %>
							     	
							<% }else{ %>
                                 <a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content2</span></a> 		
                            <% } %>
						            
				        <%}%>
								<a class="nav-link text-uppercase" href="/myAccount"><span>My Account</span></a>
									<% if (user==null || user!=null && (!user.getCustomerType().equalsIgnoreCase("SUNPHARMA") && !user.getCustomerType().equalsIgnoreCase("ENTPHARMA")&& !user.getCustomerType().equalsIgnoreCase("ORGANSPHARMA") && !user.getCustomerType().equalsIgnoreCase("ORTHOPHARMA") && !user.getCustomerType().equalsIgnoreCase("IMEDICINE") && !user.getCustomerType().equalsIgnoreCase("OBGYNPHARMA") && !user.getCustomerType().equalsIgnoreCase("GUIDERM") )) { %> 
					      	<!-- 	<a class="nav-link text-uppercase" href="${adminLogin}"><span>Admin Login</span></a>  -->
							<%} %>	
							<% }%>
							<div class="dropdown-divider"></div>
							<% if ((user==null || user!=null) && (user.getCustomerType().equalsIgnoreCase("SUNPHARMA") || user.getCustomerType().equalsIgnoreCase("ENTPHARMA")|| user.getCustomerType().equalsIgnoreCase("ORGANSPHARMA") || user.getCustomerType().equalsIgnoreCase("ORTHOPHARMA") || user.getCustomerType().equalsIgnoreCase("IMEDICINE") || user.getCustomerType().equalsIgnoreCase("OBGYNPHARMA") || user.getCustomerType().equalsIgnoreCase("GUIDERM"))) { %> 
					      	<a class="nav-link text-uppercase " href="/logoff" id="loginLink">Sign off</a>
							<%}else{ %>	
					<a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
					<%} %>
				  </div>
								<%
									} else {
								%>
						 
							  <a class="nav-link dropdown-toggle " href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
					Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
				  </a>
				  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
					<%
						if (user != null) {
					%>
					              <!--Added if Condition for JAYPEE-1658      -->                        
				  	 			  <% if ( user!=null && user.getCustomerType().equalsIgnoreCase("JAYPEE")) { %>
							     	
							     <% }else{ %>
						              <a class="nav-link text-uppercase" href="/subscribedContent"><span>Subscribed Content</span></a> 
                                 <% } %>
						<!-- <a class="nav-link text-uppercase" href="/subscribedContent"><span>Subscribed Content</span></a>  -->
						<a class="nav-link text-uppercase" href="/myAccount"><span>My Account</span></a>
						<!-- <a class="nav-link text-uppercase" href="${adminLogin}"><span>Admin Login</span></a>  -->
					<%
						}
					%>
					<div class="dropdown-divider"></div>
					<a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
				  </div>
					<%
						}
					%>
						</li>

						<!-- google translater JAYP-357 START header.jsp-->
						
						<style>  
								.VIpgJd-ZVi9od-l4eHX-hSRGPd {display:none;}
								.goog-te-gadget{color:transparent;}
						</style>
						
							<% if ( user!=null && user.getCustomerType().equalsIgnoreCase("test")){ %>
							<%}else{ %>
							<div id="google_translate_element" style="margin-left:10px;"></div>
							<script type="text/javascript">
								function googleTranslateElementInit() {
								  new google.translate.TranslateElement({pageLanguage: 'en'}, 'google_translate_element');
								}
								</script>								
								<script type="text/javascript" src="https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit"></script>
								
								<%}%>
						<!-- google translater JAYP-357 END header.jsp -->
								
							<li class="dropdown d-md-none">
									<%
										if (user == null) {
									%>
									<a class="nav-link text-uppercase " href="/authenticate" id="loginLink">Sign in</a>
									<%
										} else {
									%>
										 
								  <%-- <a class="nav-link dropdown-toggle" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
								    Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
								  </a> --%>
								   
								    <%
										if (user != null) {
									%>
									       <!--Added if Condition for JAYPEE-1658      --> 
									       <% if ( user!=null && user.getCustomerType().equalsIgnoreCase("JAYPEE")) { %>
							     	
							     		   <% }else{ %>
										        <a class="nav-link text-uppercase" href="/subscribedContent"><span>Subscribed Content</span></a> 
                                           <% } %>
										<!--<a class="nav-link text-uppercase" href="/subscribedContent"><span>Subscribed Content</span></a>   -->
										 <div class="custom-divider"></div>
										<a class="nav-link text-uppercase" href="/myAccount"><span>My Account</span></a>
									<%
										}
									%>
								   
								    <a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
								  
									<%
										}
									%>
								
							</li>
						</ul>
						</div>
					</section>
				</div>
				<%} %>
				<div class="row">
				<% if (instituteList != null && !instituteList.isEmpty()) { %>
					<% if (instituteList.get(0).getInstituteLogo() != null && !instituteList.get(0).getInstituteLogo().isEmpty()) {%>
						<div class="col-md-8 col-lg-8 col-sm-8 col-10">
						
						<% }else{ %>
						<div class="col-md-8 col-lg-8 col-sm-12 col-12">
						
						<%} %>
				<% } %>
				<% if (instituteList == null || instituteList.isEmpty()) { %> 
				<div class="col-md-8 col-lg-8 col-sm-12 col-12">
				<%	} %>
				<%if(autoRegistration == null){ %>
					<div class="d-flex">
						<div class="searchTxtBox flex-fill mb-2">
							<form action="/searchAction" id="custom-search-form" class="form-search form-horizontal m-0">
								<div class="input-group">
									<div class="input-group-prepend search-group">
									    <a class=" dropdown-toggle btn btn-light border"   data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">All</a>
									 
									    <div class="dropdown-menu documentSearch">
									       <a class="dropdown-item" href="#">All</a>
									       <% if (user==null || user!=null && (!user.getCustomerType().equalsIgnoreCase("SUNPHARMA")) ) { %> 
									      		<a class="dropdown-item" href="#">Journal</a>
											<%}%>
									      <a class="dropdown-item" href="#">Book</a>
									      <a class="dropdown-item" href="#">Video</a>
									       <% if ( user!=null && ((user.getCustomerType().equalsIgnoreCase("ENTPHARMA") || user.getCustomerType().equalsIgnoreCase("OBGYNPHARMA")) || (user.getCustomerType().equalsIgnoreCase("ORGANSPHARMA")) || (user.getCustomerType().equalsIgnoreCase("ORTHOPHARMA"))  || (user.getCustomerType().equalsIgnoreCase("IMEDICINE")) || (user.getCustomerType().equalsIgnoreCase("GUIDERM")) )){ %>
									      		<a class="dropdown-item" href="#">Case</a>
									      	<%}%>
									    </div>
									  </div>
									  <input type="hidden" id="searchTypeFlag" name="searchTypeFlag" >
									<input type="text" id="searchTerm" name="searchTerm" class="search-query form-control" required placeholder="Explore here...">
									<div class="input-group-append">
										<button type="submit" class="btn text-white"><i class="fa fa-search"></i></button>
									</div>
								</div>
							</form>
						</div>
						<div class="">
							<span class="advSearchDD " data-toggle="dropdown" aria-haspopup="true" aria-expanded="false"><i class="fa-2x fa fa-chevron-circle-down" aria-hidden="true"></i></span>
							<div class="dropdown-menu">
								<a class="dropdown-item" href="/advSearchAction"><s:text name="common.advancedSearch" /></a>
								 <a class="dropdown-item" href="#" id="openMedicalDictionary"  >Medical Dictionary</a>
							</div>
						</div>
						
					</div> <%} %>
				</div>
				<!-- GUIDERM LOGO header-->
				<%
				if(instituteList != null && !instituteList.isEmpty() && user != null && user.getCustomerType().equalsIgnoreCase("GUIDERM") ){ %>
					<div class="col-md-4 col-lg-4" style="float: right;">
                   <a href="#">
                   <img class="img-fluid logo-width" src="/assets/img/glenmark-logo.790df646.jpg" style="float: right !important;width:150px;" alt="JaypeeDigital">
					</a></div>
					<%}%>
					
		
									
					<% if (instituteList != null && !instituteList.isEmpty()) { %>
					<%
						 	if (instituteList.get(0).getInstituteLogo() != null && !instituteList.get(0).getInstituteLogo().isEmpty()) {
						 				
						 %> 
					<div  class="col-md-4 col-lg-4 col-sm-4 col-2 text-right">
					<%if(!instituteList.get(0).getOpenUrl().equals("")){ %>
						<a href="<%=instituteList.get(0).getOpenUrl()%>" class="d-none d-md-inline-block ml-auto" target="_blank"> 
						<% }else{%>
						<a href="#" class="d-none d-md-inline-block ml-auto" >
						<%}%>
						<img class="img-fluid instituteLogo" src="<%=instituteList.get(0).getInstituteLogo()%>">						 
					<% } %>
					</a>
					</div>
						<%} %>
				<%-- 
				<div class="col-md-4 col-lg-2 col-sm-4 col-2">
					<div class="d-flex justify-content-end">
					<div class="dropdown">
						<a class="cart-button" href="/showCart"> <span class="item-number "><%=cartCount%></span> 
						<svg class="cart-svg" width="16" height="16" viewBox="0 0 16 16">
	                        <path d="M15.32 2.405H4.887C3 2.405 2.46.805 2.46.805L2.257.21C2.208.085 2.083 0 1.946 0H.336C.1 0-.064.24.024.46l.644 1.945L3.11 9.767c.047.137.175.23.32.23h8.418l-.493 1.958H3.768l.002.003c-.017 0-.033-.003-.05-.003-1.06 0-1.92.86-1.92 1.92s.86 1.92 1.92 1.92c.99 0 1.805-.75 1.91-1.712l5.55.076c.12.922.91 1.636 1.867 1.636 1.04 0 1.885-.844 1.885-1.885 0-.866-.584-1.593-1.38-1.814l2.423-8.832c.12-.433-.206-.86-.655-.86 " fill="#fff"></path>
	                    </svg>
						</a>
					</div>
					<div class="text-right d-none d-sm-block"> <span class="d-block">Total</span>
						<i class="fa fa-inr" aria-hidden="true"></i>0.00
					</div>
					<section class="navbar-expand-md ml-auto d-none d-sm-none d-md-inline-block d-lg-none">
							<div class="hamburger d-none d-sm-none d-md-block d-lg-none" id="hamburger-2" data-toggle="collapse" data-target="#topNavlinks">
								<span class="line"></span> <span class="line"></span> <span class="line"></span>
							</div>
					</section>
					</div>
				</div> 
				--%>
					<%
				      if (instituteList != null && !instituteList.isEmpty()) {
					%>
						<div class="col-12 col-sm-12 col-md-12 col-lg-12 mobStyle">
						<% if ( instituteList != null && !instituteList.isEmpty() && user != null && userEndDate != null &&  available=="Y") {%>
						<%}else if(user != null && userEndDate != null &&  available=="Y"){ %>
						 <% }else if(instituteList != null && !instituteList.isEmpty() && InstEndDate != null && available=="Y"){ %>
						<%}else { %>
							<p class="headerLogoRight pt-0 mt-1 mb-1 text-right">
							<% if(instituteList.get(0).getBelongsConsortia().equalsIgnoreCase("Y")){ %>
			 					<span class="test">Access provided by <%=instituteList.get(0).getInstituteName()%>(<%=instituteList.get(0).getDisplayName()%>)</span>
							<% } else { %>
							<%if(serverHname.contains("entdigitallibrary") || serverHname.contains("ortholibrary") || serverHname.contains("physicianlibrary") || serverHname.contains("obgynhub")){%>
							<span class=""></span>
							<%}else if(user!=null && user.getCustomerType().equalsIgnoreCase("GUIDERM")){ %>
						
							<span  hidden="hidden" class="test">Access provided by GLENMARK </span> 
							
							 <% }else{ %>
							<span class="test">Access provided by <%=instituteList.get(0).getInstituteName()%></span>
							<%} %>
						<%} %>
							</p><%} %>
						</div>						
					
						<% } if (user != null) {
					%>
						<div class="col-12 col-sm-12 col-md-3 col-lg-3  d-block d-md-none">
							<div class="mobStyle">
							<p class="headerLogoRight pt-0 mt-1 mt-lg-0 pt-lg-3 text-right">
								Welcome <%=user.getFirstName()%> <%=user.getLastName()%>
							</p>
							</div>
						</div>
					
					<%
						}
					%>
					 <div class="col-12 col-sm-12 col-md-12 col-lg-12 mobStyle">   <!-- Scholarstor-1363 -->
								<%
									if (user != null && userrole != null && (instituteList == null || instituteList.isEmpty())
												&& userrole.equals("ROLE_INSR") && Institutename != null && map == "Y") {
								%>
								<p class="headerLogoRight pt-0 mt-1 mb-1 text-right">
							    Access from outside <%=Institutename %>
							  <%} else{%>				  
							  <% }%>
							   </p>
							  </div>
		                  </div>
			
		           	</div>
			
			
	      	</div>
	</div>
</header>
<%} %>

<div class="navBg navbar-light bodrTop bodrBotttom " id="stickyHeader">
	<div class="container ">
		<div class="row justify-content-end position-relative">
		 <% if (user==null || user!=null && (!user.getCustomerType().equalsIgnoreCase("SUNPHARMA") &&
				 !user.getCustomerType().equalsIgnoreCase("ENTPHARMA") && !user.getCustomerType().equalsIgnoreCase("ORGANSPHARMA") &&
				 !user.getCustomerType().equalsIgnoreCase("ORTHOPHARMA")  && !user.getCustomerType().equalsIgnoreCase("IMEDICINE") &&
				 !user.getCustomerType().equalsIgnoreCase("OBGYNPHARMA") &&!user.getCustomerType().equalsIgnoreCase("GUIDERM"))) { %> 
			<c:choose>
			<c:when test="${not empty jaypeeDigital}">
			<div class="col-7 col-sm-4 col-md-3"></div>
			</c:when>
			<c:otherwise>
			<div class="col-7 col-sm-4 col-md-3"><p class="text-white cateText text-uppercase " id="specialityBtnMob">
			<%if(autoRegistration == null){ %>
			<i class="" aria-hidden="true"></i> Speciality
			<%} else{%>
			<div class="auto-register" style="height: 24px;">
		    </div>
			<%} %>
			</p></div>
			</c:otherwise>
			</c:choose>
			<%} %>
			<nav class="navbar navbar-expand-lg col-5 col-sm-8 col-md-9 py-0 position-static">
				<div class="ml-auto">
				<div class="hamburger ml-auto" id="hamburger-1" data-toggle="collapse" data-target="#myNavbar">
					<span class="line"></span> <span class="line"></span> <span class="line"></span>
				</div>
			<%if(autoRegistration == null){ %>
				<div class="collapse navbar-collapse  flex-wrap" id="myNavbar">
				<!-- JAYP-106 -->
				<%if ((user != null || user != null )&& user.getCustomerType().equalsIgnoreCase("GUIDERM"))  { %>
				<a  class="nav-link text-uppercase" href="/home"><span>HOME</span></a>
				<%} %>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle"><s:text name="common.books" /></span></a>
						<div class="dropdown-menu dropdown-menu-right" aria-labelledby="navbarDropdownMenuLink">
							<% if (user==null || user!=null && (user.getCustomerType().equalsIgnoreCase("JAYPEE"))) { %>
						    <a class="dropdown-item" href="/books/Medicine/1/${defaultNoOfItems}">MEDICINE</a> 
							<a class="dropdown-item" href="/books/Dentistry/1/${defaultNoOfItems}">DENTISTRY</a> 
							<a class="dropdown-item" href="/books/Nursing/1/${defaultNoOfItems}">NURSING</a>
							<a class="dropdown-item" href="/books/Allied/1/${defaultNoOfItems}">ALLIED</a>
							 <%}%> 
							<a class="dropdown-item" href="/bookSeries">BOOK SERIES</a>
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/books/all/1/${defaultNoOfItems}">ALL BOOKS</a>
						</div>
					</div>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">VIDEOS</span></a>
						<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/videoList">ALL VIDEOS</a>
							<!-- 	TO ENABLE ALL INSTITUTE AND USER FOR VIDEOATLAS -->
							<%--  <% if (user==null || user!=null && ((user.getCustomerType().equalsIgnoreCase("JAYPEE")))) { %> --%>
							<div class="dropdown-divider"></div>
							<% if (user==null || user!=null && !user.getCustomerType().equalsIgnoreCase("GUIDERM")) { %>
							<a class="dropdown-item" href="/videos/1/${defaultNoOfVideos}">VIDEO ATLAS</a>
							<%-- <%} %> --%>
							<%} %>
						</div>
					</div>
					<% if (user==null || user!=null && (!user.getCustomerType().equalsIgnoreCase("SUNPHARMA"))) { %>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle"><s:text name="common.publications" /></span></a>
						<div class="dropdown-menu dropdown-menu-right" aria-labelledby="navbarDropdownMenuLink">
						<% if (user==null || user!=null && (user.getCustomerType().equalsIgnoreCase("JAYPEE") )) { %>
							<a class="dropdown-item" href="/journals/Medicine/1/${defaultNoOfItems}">MEDICINE</a> 
							<a class="dropdown-item" href="/journals/Dentistry/1/${defaultNoOfItems}">DENTISTRY</a> 
							<a class="dropdown-item" href="/journals/Nursing/1/${defaultNoOfItems}">NURSING</a>
							<a class="dropdown-item" href="/journals/Allied/1/${defaultNoOfItems}">ALLIED</a>
							<%} %>
							
							<% if (user==null || user!=null && (!user.getCustomerType().equalsIgnoreCase("SUNPHARMA"))) { %>
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/journals/all/1/${defaultNoOfItems}">ALL JOURNALS</a>
							<%} %>
						</div>
						
					</div>
					<%} %>
					 		 
			
				
				<% if (user != null && user.getUsername().equalsIgnoreCase("sparsh.kumar@jaypeebrothers.com")) {%>
					<a class="nav-link text-uppercase" href="/caseSpecialities"><span>Clinical Case</span></a> 
				<%} else if (user!=null && user.getCustomerType().equalsIgnoreCase("GUIDERM")) {%>
				<!--	<a class="nav-link text-uppercase" href="/caseSpecialities"><span>Clinical Case</span></a> -->

					<a class="nav-link text-uppercase" href="/caseList/21/1/10"><span>Clinical Case</span></a>
				<%} else {%>
					<%if (user==null || user!=null && (user.getCustomerType().equalsIgnoreCase("JAYPEE"))) { %>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">Cases</span></a>
						<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
						   	<a class="dropdown-item" href="/caseSpecialities">Clinical Cases</a> 
							<a class="dropdown-item" href="/oscesSpecialities">OSCE</a> 						
						</div>
					</div>
					<%} else { %>
					<a class="nav-link text-uppercase" href="/caseSpecialities"><span>Clinical Case</span></a> 
					<%} %>
					
				<%}%>

			<%if (user==null || user!=null && !user.getCustomerType().equalsIgnoreCase("SUNPHARMA")) { %> 
					<%if(!isReferrel){ %>
					<%if (user==null || user!=null && (user.getCustomerType().equalsIgnoreCase("JAYPEE"))) { %>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">MCQS</span></a>
						<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/mcq/Medicine">MEDICINE</a> 
							<a class="dropdown-item" href="/mcq/Dentistry">DENTISTRY</a> 
							<a class="dropdown-item" href="/mcq/Nursing">NURSING</a> 
							<!--  JAYPEE-2074 : Temporary hide drop-down value of NEET-SS-->
							<a class="dropdown-item" href="/mcq/NEET SS">NEET SS</a>
							<a class="dropdown-item" href="/mcqSelection/153/155">NEET PG</a>
							<!-- ALLIED hidden until MCQ data is available -->
						</div>
					</div>
					<%} else { %>
					<a class="nav-link text-uppercase" href="/mcqs"><span>MCQS</span></a>
					<%} %>
					<%} %>
					<div class="dropdown">
					<%if (user==null || user!=null && (user.getCustomerType().equalsIgnoreCase("JAYPEE"))) { %>
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">REVIEWS</span></a>
						<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/bookReview/doody/1/10">DOODY REVIEWS</a>
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/bookReview/other/1/10">OTHER REVIEWS</a>
						</div>
					</div> 
					<a class="nav-link text-uppercase" href="/partners"><span>Partners</span></a> 
					<a class="nav-link text-uppercase" href="/librarian"><span>Librarian</span></a> 
					<%} %>
					<%} %>
				</div>	
				<%} %>
				</div>
			</nav>
		</div>
	</div>
</div>
<!-- modal popup for need help and feedback -->
<!-- Modal -->
<div class="modal fade" id="feedbackModal" tabindex="-1" role="dialog" aria-labelledby="exampleModalLabel" aria-hidden="true">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h5 class="modal-title" id="exampleModalLabel">Feedback</h5>
				<button type="button" class="close" data-dismiss="modal" aria-label="Close">
					<span aria-hidden="true">&times;</span>
				</button>
			</div>
			<form id="feedback">
				<div class="modal-body">
					<div id="msg" class="alert alert-success fade show"></div>
					<div class="row">
						<div class="form-group col-12 col-sm-6">
							<label for="Yourname">Name<sup class="text-danger">*</sup></label> 
							<!-- SCHOLARSTOR-1451 -->
							<%if(user !=null && user.getFirstName() !=null){ %>
							<input type="text" class="form-control" name="name" id="feedBackName" value="<%=user.getFirstName()%>">
							<%} else {%>
							<input type="text" class="form-control" name="name" id="feedBackName">
							<%} %>
							<span id="feedBackNameError" ></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="YourMailId">Email ID<sup class="text-danger">*</sup></label>
							<!-- SCHOLARSTOR-1451 -->
							<%if(user !=null && user.getEmail() !=null){ %>
							 <input type="email" class="form-control" name="email" id="feedBackEmail" value="<%=user.getEmail()%>">
							 <%} else { %>
							 <input type="email" class="form-control" name="email" id="feedBackEmail">
							 <%} %>
							<span id="feedBackEmailError" ></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="exampleInputEmail1">Feedback<sup class="text-danger">*</sup></label>
							<textarea class="form-control" style="resize: none; height: 100px;" name="feedbackMsg" id="feedBackMsg"></textarea>
							<span id="feedBackMsgError" ></span>
						</div>
						<div class="form-group col-12 col-sm-6">
						 <!-- <div class="g-recaptcha" data-sitekey="6Lcej8YZAAAAAJ_Vh2M83cmNL4H9eaAel55s91SQ" data-callback="verifyCaptcha" id="B"></div> -->
	    			<div id="example3"></div>
      					<div id="g-recaptcha-error"></div>
	    				</br>
							<!--<div class="border-bottom mb-2">
								<label>Rating (5 being the highest and 1 being the lowest ):<sup class="text-danger">*</sup></label>
							</div>
							 <div class="rating-list">
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio" name="inlineRadioOptions" id="inlineRadio1" value="1"> <label class="form-check-label" for="inlineRadio1">1 Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio" name="inlineRadioOptions" id="inlineRadio2" value="2"> <label class="form-check-label" for="inlineRadio2">2 Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio" name="inlineRadioOptions" id="inlineRadio3" value="3"> <label class="form-check-label" for="inlineRadio3">3 Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio" name="inlineRadioOptions" id="inlineRadio3" value="4"> <label class="form-check-label" for="inlineRadio3">4 Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio" name="inlineRadioOptions" id="inlineRadio3" value="5"> <label class="form-check-label" for="inlineRadio3">5 Star </label>
								</div>		
									<span id="feedBackRatingError" ></span>
							</div> -->
						</div>
					</div>
				</div>
				<div class="modal-footer">
					<div id="btns">
						<button type="submit" class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Submit</button>
						<button type="button" class="btn btn-primary rounded-0 text-uppercase font-weight-normal" id="resetFeedback">Reset</button>
					</div>
				</div>
			</form>
		</div>
	</div>
</div>

 <!-- <div id="medicalDictionaryModal" class="modal fade" role="dialog" tabindex="-1"  aria-labelledby="exampleModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg" >
            <div class="modal-content">
                <div class="modal-header">
                    <button type="button" class="close" data-dismiss="modal" aria-hidden="true">&times;</button>
                    <h5 class="modal-title" id="exampleModalLabel">Medical Dictionary</h5>
                    <button type="button" class="close ml-0" data-dismiss="modal" aria-label="Close">
					<span aria-hidden="true">&times;</span>
				</button>
                </div>
                <div class="modal-body">
               
                    <iframe id="medicalDictionary" src=""  width="780" height="515" frameborder="0" allowfullscreen></iframe>
                </div>
            </div>
        </div>
    </div> -->


<!-- needhelp -->
<!-- Modal -->
<div class="modal fade" id="helpModal" tabindex="-1" role="dialog" aria-labelledby="exampleModalLabel" aria-hidden="true">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h5 class="modal-title" id="exampleModalLabel">Need Help</h5>
				<span class="badge badge-success badge-pill ml-auto mt-1 mr-2"><i class="fa fa-phone" aria-hidden="true"></i> +91 11 41070242</span>
				<button type="button" class="close ml-0" data-dismiss="modal" aria-label="Close">
					<span aria-hidden="true">&times;</span>
				</button>
			</div>
			<form id="needHelp" method="post" enctype="multipart/form-data" action="javascript:alert(grecaptcha.getResponse(widgetId1));">
				<div class="modal-body">
					<div id="msg1" class="alert alert-success fade show"></div>
					<p>If you are facing any type of problem on this portal. We are here to help you.</p>
					<p>Kindly take the print screen of the issue which you are facing and mail us on the following id :</p>
					<p>
						<a href="mailto:helpdesk@jaypeedigital.com">helpdesk@jaypeedigital.com</a>, or fill the following form with the required information:
					</p>
					<div class="row mt-3">
						<div class="form-group col-12 col-sm-6">
						<%if(user !=null && user.getFirstName() !=null){ %>
							<label for="Yourname">Name<sup class="text-danger">*</sup></label>
							 <input type="text" class="form-control" name="name" id="helpName" value="<%=user.getFirstName()%>">
							 <%} else {%> 
							 <input type="text" class="form-control" name="name" id="helpName">
							 <%} %>
							 <span id="helpNameError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="YourMailId">Email ID<sup class="text-danger">*</sup></label>
							<%if(user !=null && user.getEmail() !=null){ %>
							 <input type="text" class="form-control" name="emailId" id="helpEmail" value="<%=user.getEmail()%>">
							  <%} else { %>
							  <input type="text" class="form-control" name="emailId" id="helpEmail">
							  <%} %>
							  <span id="helpEmailError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="exampleInputEmail1">Message<sup class="text-danger">*</sup></label>
							<textarea class="form-control" style="resize: none; height: 100px;" name="message" id="helpMessage"></textarea>
							<span id="helpMessageError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="exampleInputEmail1">Upload print screen </label>
							<div class="input-group">
								<div class="custom-file">
									<input type="file" class="custom-file-input" id="inputGroupFile04" name="fileTo"> <label class="custom-file-label fileLabel" id="chooseFile" for="inputGroupFile04">Choose file</label>
								</div>
							</div> </br>
						<div id="example1"></div>
	    				<div id="g-recaptcha-errorH"></div>
						</div>
					</div>
				</div>
				<div class="modal-footer">
					<div id="btns1">
						<button type="submit" class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Submit</button>
						<button type="button" class="btn btn-primary rounded-0 text-uppercase font-weight-normal" id="resetHelp">Reset</button>
					</div>
				</div>
			</form>
		</div>
	</div>
</div>
<!-- <script src='https://www.google.com/recaptcha/api.js'></script> -->
<%-- <script src="<c:url value='/assets/js/lib/api.js'/>"></script> --%>
 <script src="https://www.google.com/recaptcha/api.js?onload=onloadCallback&render=explicit"  async defer></script>
<%-- feedback reset button --%> 
<script type="text/javascript">
var subVarify=0;
var verifyCallback = function(response) {
 if(response.length == 0){
	  subVarify=0;
  }else{
	  subVarify=1;
  }
};
var widgetId1;
var widgetId2;
var onloadCallback = function() {
	  // Renders the HTML element with id 'example1' as a reCAPTCHA widget.
  // The id of the reCAPTCHA widget is assigned to 'widgetId1'.
	var urlHname = document.location.hostname;
	if(urlHname.includes("localhost")){
		siteKey = "6Lcej8YZAAAAAJ_Vh2M83cmNL4H9eaAel55s91SQ";
	}else if(urlHname.includes("obgynhub")){
		siteKey = "6Le1Tv8cAAAAAJqpADUlnAkhA6spys-gsZMeDNA1";
	}else if(urlHname.includes("physicianlibrary")){
		siteKey = "6Lea2eMZAAAAABrG-aEZKrVUjhrZGExBpg7gsGH6";
	}else if(urlHname.includes("ortholibrary")){
		siteKey = "6LeN2eMZAAAAAKzAmjyddHuyueyQmYzXrpbLMCgo";
	}else if(urlHname.includes("respiratorydigitallibrary")){
		siteKey = "6Le8A-4ZAAAAAORCq4bTfMdlgvW6h_bficJvEE8a";
	}else if(urlHname.includes("entdigitallibrary")){
		siteKey = "6LcS2eMZAAAAAHOQau3zjhm0DNVJUl7uprEJaLPR";
	}else if(urlHname.includes("diabetesdigitallibrary")){
		siteKey = "6LcI2eMZAAAAANJNz3VWcT-QkyLEuZdXSyUa47ss";
	}else if(urlHname.includes("jaypeedigital")){
		siteKey = "6LeT2OMZAAAAAAcCGHbQNxjs-y5Suz3hzfPksmxA";
	}
	widgetId1 = grecaptcha.render('example1', { 'sitekey' : siteKey, 'theme' : 'light' });
	grecaptcha.render('example3', { 'sitekey' : siteKey,	'callback' : verifyCallback, 'theme' : 'light'	});
	};
  </script>
<script>
$(document).ready(function(){
	$('#resetFeedback').click(function(){
			$('#feedback input[id="feedBackName"]').val('');
			$('#feedback input[id="feedBackEmail"]').val('');
			$('#feedback textarea[id="feedBackMsg"]').val('');
			$('#feedback input[name="inlineRadioOptions"]').prop('checked', true);
	});
});

<%-- NeedHelp reset --%>
$(document).ready(function(){
	$('#resetHelp').click(function(){
			$('#needHelp input[id="helpName"]').val('');
			$('#needHelp input[id="helpEmail"]').val('');
			$('#needHelp textarea[id="helpMessage"]').val('');
			document.getElementById('chooseFile').innerHTML = '';
			   
	});
});
var submitFlag;
$(document).ready(function(){
$( "#btnSubmit" ).click(function() {
	//submitUserForm();
	if(subVarify ==0){
		if ($('#feedBackMsg').val()!='') {
		}else{
			$( "#feedback" ).submit();
		}
		 document.getElementById('g-recaptcha-error').innerHTML = '<span style="color:red;">This field is required.</span>';	
	}else{
	if(submitFlag == 0){
		if ($('#feedBackMsg').val()!='') {
		}else{
			$( "#feedback" ).submit();
		}
	}else{
		$( "#feedback" ).submit();
	}
	 document.getElementById('g-recaptcha-error').innerHTML = '';	
	}
});
$( "#needSubmit" ).click(function() {
	submitHelpForm();
	if(subVarify == 0 || submitFlag ==0){
		if ($('#helpName').val()!='' && $('#helpEmail').val()!='' && $('#helpMessage').val()!='') {
		}else{
			$( "#needHelp" ).submit();
		}
		document.getElementById('g-recaptcha-errorH').innerHTML = '<span style="color:red;">This field is required.</span>';	
	}else{
		$( "#needHelp" ).submit();
		document.getElementById('g-recaptcha-errorH').innerHTML = '';	
	}
	if(submitFlag == 0){
		if ($('#helpName').val()!='' && $('#helpEmail').val()!='') {
		}else{
			$( "#needHelp" ).submit();
		}
	}else{
		$( "#needHelp" ).submit();
	} 
});
});
function submitUserForm() {
    var response = grecaptcha.getResponse();
    if(response.length == 0) {
        document.getElementById('g-recaptcha-error').innerHTML = '<span style="color:red;">This field is required.</span>';
        submitFlag=0;
        return false;
    }else{
    	submitFlag=1;
    	 return true;
    }
   
}
function submitHelpForm() {
    var response = grecaptcha.getResponse();
    if(response.length == 0) {
        document.getElementById('g-recaptcha-errorH').innerHTML = '<span style="color:red;">This field is required.</span>';
        submitFlag=0;
        return false;
    }else{
    	 document.getElementById('g-recaptcha-errorH').innerHTML = '';
    	submitFlag=1;
    	 return true;
    }
}
function verifyCaptchaH() {
    document.getElementById('g-recaptcha-errorH').innerHTML = '';
}
function verifyCaptcha() {
    document.getElementById('g-recaptcha-error').innerHTML = '';
}
</script>
