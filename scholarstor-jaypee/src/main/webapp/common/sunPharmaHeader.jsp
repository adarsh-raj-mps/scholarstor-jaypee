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
		cartCount = dtos.getShoppingCartCount();
	}
	pageContext.setAttribute("user", user);
	if(instituteList.isEmpty()){
		pageContext.setAttribute("institute", 0);
	}else{
		pageContext.setAttribute("institute", instituteList);
	}
	
%>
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
				<h1 class="logo d-inline-block py-lg-4">
					<a href="/home"> <img class="img-fluid" src="${publisherDetail.headerLogo}" alt='<s:text name="webapp.name" />'>
					</a>
				</h1>
				<section class="d-inline-block navbar-expand-md ml-auto">
					<div class="hamburger d-md-none" id="hamburger-2" data-toggle="collapse" data-target="#topNavlinks">
						<span class="line"></span> <span class="line"></span> <span class="line"></span>
					</div>
				</section>
			</div>
			<div class="col-12 col-sm-12 col-md-8 col-lg-8">
			<div class="row my-lg-3">
				<section class="navbar navbar-expand-md  col-12 col-md-12 pb-0 pt-0" id="topNavBar">
						<div class="collapse navbar-collapse" id="topNavlinks">
						<ul class="navbar-nav ml-auto mb-0" >
							<li class="nav-item"><a class="nav-link text-uppercase feedbackModal" href="javascript:void(0)" data-toggle="modal"><span>FEEDBACK</span></a></li>
							<%
							if (user == null && instituteList.isEmpty()) {%>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/freeTrial"><span>ASK FOR A TRIAL</span></a></li>
							<% } %>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/contactUs"><span>CONTACT US</span></a></li>
							<li class="dropdown"><a class="nav-link text-uppercase dropdown-toggle" data-toggle="dropdown" href="javascript:void(0)" title="Translate Language">Language</a>
								<ul class="dropdown-menu">
									<li><a class="dropdown-item" href="javascript:setDefaultLang()">English</a></li>
									<li><a class="dropdown-item" href="javascript:ChangeLanguage('en','es',0)">Spanish</a></li>
									<li><a class="dropdown-item" href="javascript:ChangeLanguage('en','pt',0)">Portuguese</a></li>
								</ul>
							</li>
				<li class="dropdown d-none d-md-block">
					<%
						if (user == null && instituteList != null && !instituteList.isEmpty()) {
					%>
					<a class="nav-link text-uppercase lastBefore" dropdown-toggle data-toggle="dropdown" href="/authenticate" id="loginLink">Sign in</a>
									<div class="dropdown-menu">
											    <a class="dropdown-item text-uppercase" href="/authenticate">Access Login</a>
											     <a class="dropdown-item text-uppercase" href="${adminLogin}">Admin Login</a>
									</div>
									
								<%}else if(instituteList == null && instituteList.isEmpty() || user == null){ %>
						 <a class="nav-link text-uppercase lastBefore" href="/authenticate" id="loginLink">Sign in</a>
						 
						 <%} else if(instituteList == null || instituteList.isEmpty() && user != null){ %>
						 
							 <a class="nav-link dropdown-toggle lastBefore" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
								Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
							  </a>
				  			<div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
								<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
								<a class="nav-link text-uppercase" href="/myAccount"><span>My Account</span></a>
								<a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
				  		</div>
				  <% }else if(instituteList != null  && user != null) { %>
				  <a class="nav-link dropdown-toggle lastBefore" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
					Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
				  </a>
				  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
					<%
						if (user != null) {
					%>
						<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
						<a class="nav-link text-uppercase" href="/myAccount"><span>My Account</span></a>
						<a class="nav-link text-uppercase" href="${adminLogin}"><span>Admin Login</span></a>
					<%
						}
					%>
					<div class="dropdown-divider"></div>
					<a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
				  </div>
								<%
									} else {
								%>
						 
				  <a class="nav-link dropdown-toggle lastBefore" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
					Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
				  </a>
				  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
					<%
						if (user != null) {
					%>
						<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
						<a class="nav-link text-uppercase" href="/myAccount"><span>My Account</span></a>
						<a class="nav-link text-uppercase" href="${adminLogin}"><span>Admin Login</span></a>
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
										<a class="nav-link text-uppercase" href="/mySubscribedContent"><span>Subscribed Content</span></a> 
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
					<div class="d-flex">
						<div class="searchTxtBox flex-fill mb-2">
							<form action="/searchAction" id="custom-search-form" class="form-search form-horizontal m-0">
								<div class="input-group">
									<div class="input-group-prepend search-group">
									    <a class=" dropdown-toggle btn btn-light border"   data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">All</a>
									    <div class="dropdown-menu documentSearch">
									       <a class="dropdown-item" href="#">All</a>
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
								<a class="dropdown-item" href="/advSearchAction"><s:text name="common.advancedSearch" /></a> <a class="dropdown-item" href="#" id="openMedicalDictionary"  >Medical Dictionary</a>
							</div>
						</div>
						
					</div>
				</div>
				
					<% if (instituteList != null && !instituteList.isEmpty()) { %>
					<%
						 	if (instituteList.get(0).getInstituteLogo() != null && !instituteList.get(0).getInstituteLogo().isEmpty()) {
						 				
						 %> 
					<div  class="col-md-4 col-lg-4 col-sm-4 col-2 text-right">
					<%if(!instituteList.get(0).getOpenUrl().equals("")){ %>
						<a href="<%=instituteList.get(0).getOpenUrl()%>" class="d-none d-md-inline-block ml-auto" target="_blank"> 
						<% }
						else{%>
						<a href="#" class="d-none d-md-inline-block ml-auto" >
						<%}%>
						 <img class="img-fluid instituteLogo" src="<%=instituteList.get(0).getInstituteLogo()%>"> 
						 
						 </a> 
					</div>
					<%
						 	 
						  }
						 %>
					<% } %>
						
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
							<p class="headerLogoRight pt-0 mt-1 mb-1 text-right">
							<% if(instituteList.get(0).getBelongsConsortia().equalsIgnoreCase("Y")){ %>
			 					<span class="">Access provided by <%=instituteList.get(0).getInstituteName()%>(<%=instituteList.get(0).getDisplayName()%>)</span>
							<% } else { %>
							<span class="">Access provided by <%=instituteList.get(0).getInstituteName()%></span>
						<%} %>
							</p>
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
				</div>
				
			</div>
			
			
		</div>
	</div>
</header>


<div class="navBg navbar-light bodrTop bodrBotttom " id="stickyHeader">
	<div class="container ">
		<div class="row justify-content-between position-relative">
		<div class="col-7 col-sm-4 col-md-3"><p class="text-white cateText text-uppercase " id="specialityBtnMob"><i class="fa fa-list mr-2" aria-hidden="true"></i> Speciality</p></div>
			<nav class="navbar navbar-expand-lg col-5 col-sm-8 col-md-9 py-0 position-static">
				<div class="ml-auto">
				<div class="hamburger ml-auto" id="hamburger-1" data-toggle="collapse" data-target="#myNavbar">
					<span class="line"></span> <span class="line"></span> <span class="line"></span>
				</div>
				<div class="collapse navbar-collapse  flex-wrap" id="myNavbar">
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle"><s:text name="common.books" /></span></a>
						<div class="dropdown-menu dropdown-menu-right" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/books/Medicine/1/${defaultNoOfItems}">MEDICINE</a> 
							<a class="dropdown-item" href="/books/Dentistry/1/${defaultNoOfItems}">DENTISTRY</a> 
							<a class="dropdown-item" href="/books/Nursing/1/${defaultNoOfItems}">NURSING</a> 
							<a class="dropdown-item" href="/bookSeries">BOOK SERIES</a>
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/books/all/1/${defaultNoOfItems}">ALL BOOKS</a>
						</div>
					</div>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">VIDEOS</span></a>
						<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/videoList">ALL VIDEOS</a>
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/videos/1/${defaultNoOfVideos}">VIDEO ATLAS</a>
						</div>
					</div>
					<%-- <div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle"><s:text name="common.publications" /></span></a>
						<div class="dropdown-menu dropdown-menu-right" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/journals/Medicine/1/${defaultNoOfItems}">MEDICINE</a> 
							<a class="dropdown-item" href="/journals/Dentistry/1/${defaultNoOfItems}">DENTISTRY</a> 
							<a class="dropdown-item" href="/journals/Nursing/1/${defaultNoOfItems}">NURSING</a> 
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/journals/all/1/${defaultNoOfItems}">ALL JOURNALS</a>
						</div>
					</div> 
					<!-- <a class="nav-link text-uppercase" href="/caseSpecialities"><span>CASE</span></a> -->
					<a class="nav-link text-uppercase" href="/mcqs"><span>MCQS</span></a>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">REVIEWS</span></a>
						<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/bookReview/Doody/1/10">DOODY REVIEWS</a>
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/bookReview/Other/1/10">OTHER REVIEWS</a>
						</div>
					</div> 
					<a class="nav-link text-uppercase" href="/partners"><span>Partners</span></a> 
					<a class="nav-link text-uppercase" href="/librarian"><span>Librarian</span></a> --%>
				</div>	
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
							<label for="Yourname">Name<sup class="text-danger">*</sup></label> <input type="text" class="form-control" name="name" id="feedBackName">
							<span id="feedBackNameError" ></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="YourMailId">Email ID<sup class="text-danger">*</sup></label> <input type="email" class="form-control" name="email" id="feedBackEmail">
							<span id="feedBackEmailError" ></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="exampleInputEmail1">Feedback<sup class="text-danger">*</sup></label>
							<textarea class="form-control" style="resize: none; height: 100px;" name="feedbackMsg" id="feedBackMsg"></textarea>
							<span id="feedBackMsgError" ></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<div class="border-bottom mb-2">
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
							</div>
						</div>
					</div>
				</div>
				<div class="modal-footer">
					<div id="btns">
						<button type="submit" class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Submit</button>
						<button type="reset" class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Reset</button>
					</div>
				</div>
			</form>
		</div>
	</div>
</div>

 <div id="medicalDictionaryModal" class="modal fade" role="dialog" tabindex="-1"  aria-labelledby="exampleModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg" >
            <div class="modal-content">
                <div class="modal-header">
                    <!-- <button type="button" class="close" data-dismiss="modal" aria-hidden="true">&times;</button> -->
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
    </div>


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
			<form id="needHelp" method="post" enctype="multipart/form-data">
				<div class="modal-body">
					<div id="msg1" class="alert alert-success fade show"></div>
					<p>If you are facing any type of problem on this portal. We are here to help you.</p>
					<p>Kindly take the print screen of the issue which you are facing and mail us on the following id :</p>
					<p>
						<a href="mailto:helpdesk@jaypeedigital.com">helpdesk@jaypeedigital.com</a>, or fill the following form with the required information:
					</p>
					<div class="row mt-3">
						<div class="form-group col-12 col-sm-6">
							<label for="Yourname">Name<sup class="text-danger">*</sup></label> <input type="text" class="form-control" name="name" id="helpName"> <span id="helpNameError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="YourMailId">Email ID<sup class="text-danger">*</sup></label> <input type="text" class="form-control" name="emailId" id="helpEmail"> <span id="helpEmailError"></span>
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
									<input type="file" class="custom-file-input" id="inputGroupFile04" name="fileTo"> <label class="custom-file-label fileLabel" for="inputGroupFile04">Choose file</label>
								</div>
							</div>
						</div>
					</div>
				</div>
				<div class="modal-footer">
					<div id="btns1">
						<button type="submit" class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Submit</button>
						<button type="reset" class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Reset</button>
					</div>
				</div>
			</form>
		</div>
	</div>
</div>
