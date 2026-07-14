<%@ include file="/common/taglibs.jsp"%>
<%@ page import="com.mps.common.model.SessionTrackingObject"%>
<%@ page import="com.mps.common.model.User"%>
<%@ page import="java.util.*"%>
<!--New Header-->
<%
	String refererUrl = (String) session.getAttribute("RefererUrl");
	SessionTrackingObject dtos = (SessionTrackingObject) session.getAttribute("STO");
	User user = null;
	int cartCount = 0;
	if (dtos != null) {
		user = dtos.getUser();
	}
	pageContext.setAttribute("user", user);
	String noHeaderSearch = (String)request.getAttribute("noheaderSearch");
	
%>
<header class="pb-1 pb-sm-0">
	<div class="container">
		<div class="row">
		<!-- for mobile login option -->
			<div class=" col-12 col-sm-12 col-md-3 col-lg-3 mobStyle d-block d-md-none text-right">
					<%
						if (user == null) {
					%>
					<a class="nav-link text-uppercase lastBefore" href="/authenticate" id="loginLink">Sign in</a>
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
				<!-- <section class="d-inline-block navbar-expand-md ml-auto">
					<div class="hamburger d-md-none" id="hamburger-2" data-toggle="collapse" data-target="#topNavlinks">
						<span class="line"></span> <span class="line"></span> <span class="line"></span>
					</div>
				</section> -->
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
									<a class="nav-link text-uppercase lastBefore" href="/authenticate" id="loginLink">Sign in</a>
									<%
										} else {
									%>
										<%if (user.getLastName()!=null){%> 
								  <a class="nav-link dropdown-toggle lastBefore" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
								    Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
								  </a>
								  <%}else{ %>
								  <a class="nav-link dropdown-toggle lastBefore" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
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
							<%-- <li class="dropdown d-md-none">
									<%
										if (user == null) {
									%>
									<a class="nav-link text-uppercase lastBefore" href="/authenticate" id="loginLink">Sign in</a>
									<%
										} else {
									%>
										 
								   <a class="nav-link dropdown-toggle lastBefore" href="javascript:;"  id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
								    Welcome <span class="text-dark"><%=user.getFirstName()%> <%=user.getLastName()%></span>
								  </a> 
								   
								    <%
										if (user != null) {
									%>
										<a class="nav-link text-uppercase" href="/subscribedContent"><span>Subscribed Content</span></a> 
										<a class="nav-link text-uppercase" href="/ciplaUserAccount"><span>My Account</span></a>
									<%
										}
									%>
								     
								    <a class="nav-link text-uppercase " href="/logout" id="loginLink">Sign off</a>
								   
									<%
										}
									%>
							</li> --%>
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
						<a href="#"> <img class="img-fluid ciplaJpLogo" src="/assets/img/logo-top-cipla.png" alt="JaypeeDigital"></a>
					</div>
				</div>
			</div>
	 
							
			<%-- <%
				if (user != null) {
			%>
			<div class="col-12 col-sm-12 col-md-3 col-lg-3 mobStyle d-block d-md-none">
				<p class="headerLogoRight pt-0 mt-1 mt-lg-0 pt-lg-3 d-flex align-items-center">
					<span class="ml-0 ml-lg-2 mb-1 mb-lg-0">Welcome <a href="javascript:;"><%=user.getFirstName()%> <%=user.getLastName()%></a></span>
				</p>
			</div>
			<%
				} 
			%>  --%>
		</div>
		<% if(noHeaderSearch == null){ %>
		<div class="row justify-content-center">
			<div class="col-md-8 mb-2">
				<div class="d-flex align-items-center mt-1">
					<div class="searchTxtBox flex-fill">
						<form action="/ciplaSearchAction" id="custom-search-form" class="form-search form-horizontal m-0">
							<div class="input-group">
								<div class="input-group-prepend search-group">
								    <a class=" dropdown-toggle btn btn-light border"   data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">All</a>
								    <div class="dropdown-menu documentSearch">
								       <a class="dropdown-item" href="#">All</a>
								      <a class="dropdown-item" href="#">Journal</a>
								      <a class="dropdown-item" href="#">Book</a>
								      <a class="dropdown-item" href="#">Video</a>
								      <a class="dropdown-item" href="#">Case</a>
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
							<a class="dropdown-item" href="/ciplaSearchAdvanceAction"><s:text name="common.advancedSearch" /></a> <a class="dropdown-item" href="#" id="openMedicalDictionary"  >Medical Dictionary</a>
						</div>
					</div>
					
				</div>
			</div>
		</div>
		<%}else{} %>
	</div>
</header>
<div class="navBg navbar-light bodrTop bodrBotttom " id="stickyHeader">
	<div class="container ">
		<div class="row justify-content-between position-relative">
		
			<nav class=" navbar navbar-expand-lg col-12 col-sm-12 col-md-12 py-0 position-static">
				<div class="ml-auto">
				<div class="hamburger ml-auto" id="hamburger-1" data-toggle="collapse" data-target="#myNavbar">
					<span class="line"></span> <span class="line"></span> <span class="line"></span>
				</div>
				<div class="collapse navbar-collapse flex-wrap" id="myNavbar">
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle"><s:text name="common.books" /></span></a>
						<div class="dropdown-menu dropdown-menu-right" aria-labelledby="navbarDropdownMenuLink">
							<%-- <a class="dropdown-item" href="/ciplaBooks/all/1/${defaultNoOfItems}">MEDICINE</a>  --%>
							<a class="dropdown-item" href="/ciplaBooksSeries">BOOK SERIES</a>
							<div class="dropdown-divider"></div>
							<a class="dropdown-item" href="/ciplaBooks/all/1/${defaultNoOfItems}">ALL BOOKS</a>
						</div>
					</div>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">VIDEOS</span></a>
						<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
							<a class="dropdown-item" href="/ciplaVideoes/all/1/${defaultNoOfItems}">ALL VIDEOS</a>
							<a class="dropdown-item" href="/ciplaVideoAtlas/all/1/12">VIDEO ATLAS</a>
						</div>
					</div>
					<div class="dropdown">
						<a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle"><s:text name="common.publications" /></span></a>
						<div class="dropdown-menu dropdown-menu-right" aria-labelledby="navbarDropdownMenuLink">
							<%-- <a class="dropdown-item" href="/ciplaJournals/all/1/${defaultNoOfItems}">MEDICINE</a> 
							<div class="dropdown-divider"></div> --%>
							<a class="dropdown-item" href="/ciplaJournals/all/1/${defaultNoOfItems}">ALL JOURNALS</a>
						</div>
					</div>
					<a class="nav-link text-uppercase" href="/ciplaCaseSpecialities"><span>CASE</span></a>
					<a class="nav-link text-uppercase" href="/ciplaImageBank"><span>Image Bank</span></a>
					<a class="nav-link text-uppercase" href="/ciplaMcqs"><span>MCQS</span></a>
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
						<div class="form-group col-6">
							<label for="exampleInputEmail1">Feedback<sup class="text-danger">*</sup></label>
							<textarea class="form-control" style="resize: none; height: 100px;" name="feedbackMsg" id="feedBackMsg"></textarea>
							<span id="feedBackMsgError" ></span>
						</div>
						<div class="form-group col-6">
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
