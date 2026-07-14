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
%>
<header class="pb-1 pb-sm-0">	 
	<div class="container-fluid navBg ">
		<div class="container">
		<div class="row pr-0 pl-0">
		<section class="navbar navbar-expand-lg col-7 d-none d-lg-block py-0" id="topNavBar">
			<ul class="navbar-nav mr-auto">
				<li class="nav-item active"><a class="nav-link text-uppercase" href="/home"><span><s:text name="common.home" /></span></a></li>
				<li class="nav-item"><a class="nav-link text-uppercase  text-white" href="#"><span>FAQS</span></a></li>
				<li class="nav-item"><a class="nav-link text-uppercase  text-white" href="#"><span>FEEDBACK</span></a></li>
				<li class="nav-item"><a class="nav-link text-uppercase  text-white" href="/freeTrial"><span>ASK FOR A TRIAL</span></a></li>
				<li class="nav-item"><a class="nav-link text-uppercase  text-white" href="/contactUs"><span>CONTACT US</span></a></li>
				<li class="nav-item"><a class="nav-link text-uppercase text-white" href="/events"><span>EVENTS</span></a></li>
			</ul>
			</section>
		
			 <section class="col-12 col-md-12 col-lg-5 text-right  d-flex flex-row-reverse ">
				<ul class="top-nav">
				    <li><a href="javascript:void(0)" id="HelpLink">NEED HELP <i class="fa fa-help"></i></a></li>
				    <!-- 
				    <li class="dropdown"><a class="dropdown-toggle" data-toggle="dropdown" href="javascript:void(0)" title="Translate Language">Language</a>
						<ul class="dropdown-menu">                        
							<li ><a class="dropdown-item" href="javascript:setDefaultLang()">English</a></li>
							<li ><a class="dropdown-item" href="javascript:ChangeLanguage('en','es',0)">Spanish</a></li>
							<li ><a class="dropdown-item" href="javascript:ChangeLanguage('en','pt',0)">Portuguese</a></li>
						</ul>
					</li>
					-->
					<li class="dropdown"><a class="cart-button" href="/showCart">
						<span class="item-number "><%=cartCount %></span>
		                    <svg class="cart-svg" width="16" height="16" viewBox="0 0 16 16">
		                        <path d="M15.32 2.405H4.887C3 2.405 2.46.805 2.46.805L2.257.21C2.208.085 2.083 0 1.946 0H.336C.1 0-.064.24.024.46l.644 1.945L3.11 9.767c.047.137.175.23.32.23h8.418l-.493 1.958H3.768l.002.003c-.017 0-.033-.003-.05-.003-1.06 0-1.92.86-1.92 1.92s.86 1.92 1.92 1.92c.99 0 1.805-.75 1.91-1.712l5.55.076c.12.922.91 1.636 1.867 1.636 1.04 0 1.885-.844 1.885-1.885 0-.866-.584-1.593-1.38-1.814l2.423-8.832c.12-.433-.206-.86-.655-.86 " fill="#fff"></path>
		                    </svg> 
		                    
		                </a>
						 
					</li>
				    <li class="dropdown"><a data-toggle="dropdown" class="loginIcon" href="javascript:void(0)" title="Login"> <i class="fa fa-user-circle" aria-hidden="true"></i></a>
						<ul class="dropdown-menu dropdown-menu-right">                        
						  <li >
								<a class="dropdown-item " href="/authenticate" id="loginLink" >Log in</a>
						  </li>
						</ul>
					</li>
					
				</ul>
			</section> 
		</div>
		</div>
	</div>
			<div class="container-fluid">
		<div class="container">
			<div class="row align-items-center  ">
				<div class="col-12 col-sm-4 col-md-4 col-lg-4">
					<h1 class="logo py-3">
						<a href="/home"> <img class="img-fluid" src="/assets/img/LogoJPCel.jpg" alt='<s:text name="webapp.name" />'>
						</a>
					</h1>
				</div>
				<div class="col-md-7 col-sm-8">
					<div class="col-md-1 float-left d-lg-block d-sm-none "></div>
					<div class="col-md-8 float-left p-0">
						<div class="input-group d-flex">
					  		<div class="searchTxtBox flex-fill">
							   <form action="/searchAction" id="custom-search-form" class="form-search form-horizontal m-0">
							  		<input type="text" id="searchTerm" name="searchTerm" class="search-query form-control" required placeholder="Search for...">
						 			<button type="submit" class="btn text-white">
										Search
									</button>
								</form>		
							</div>
							  
					      	<span class="advSearchDD rounded-0" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false"><i class="fa-2x fa fa-chevron-circle-down" aria-hidden="true"></i></span> 
						    <div class="dropdown-menu">
						      <a class="dropdown-item" href="/advSearchAction"><s:text name="common.advancedSearch"/></a>
						      <a class="dropdown-item" href="#">Medical Dictionary</a>
						      <a class="dropdown-item" href="#">Full Text Search</a>
						    </div>
						</div>
				 	</div>
				</div>
			</div>
		</div>
	</div>
</header>
<div class="container-fluid navBg navbar-light bodrTop bodrBotttom " id="stickyHeader">
		<div class="container ">
			<div class="row justify-content-between">
				<nav class="navbar navbar-expand-lg col-12 py-0">
				  	<button class="navbar-toggler ml-auto" type="button" data-toggle="collapse" data-target="#myNavbar" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
				    	<i class="fa fa-bars" aria-hidden="true"></i>
				  	</button>
					<div class="collapse navbar-collapse " id="myNavbar">
						<ul class="navbar-nav mr-auto">
							<li class="nav-item dropdown"><a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle"><s:text name="common.books" /></span></a>
								<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
						          	<a class="dropdown-item" href="/books/Medicine/1/10">MEDICINE</a>
						          	<a class="dropdown-item" href="/books/Dentistry/1/10">DENTISTRY</a>
						          	<a class="dropdown-item" href="/books/Nursing/1/10">NURSING</a>
						          	<a class="dropdown-item" href="/bookSeries">BOOK SERIES</a>
						          	<div class="dropdown-divider"></div>
						          	<a class="dropdown-item" href="/books/all/1/10">ALL BOOKS</a>
						        </div>
							</li>
							<li class="nav-item dropdown"><a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">VIDEOS</span></a>
								<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
						          	<a class="dropdown-item" href="/videoListings">ALL VIDOES</a>
						          	<div class="dropdown-divider"></div>
						          	<a class="dropdown-item" href="/videos/1/10">VIDEO ATLAS</a>
						        </div>
							</li>
							<li class="nav-item"><a class="nav-link text-uppercase" target="_blank" href="/journalHome"><span><s:text name="common.publications" /></span></a></li>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/mcqs"><span>MCQS</span></a></li>
							<!-- 
							<li class="nav-item dropdown"><a class="nav-link text-uppercase" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false" href="#"><span class="dropdown-toggle">REVIEWS</span></a>
								<div class="dropdown-menu" aria-labelledby="navbarDropdownMenuLink">
						          	<a class="dropdown-item" href="#">DOODY REVIEWS</a>
						          	<div class="dropdown-divider"></div>
						          	<a class="dropdown-item" href="#">OTHER REVIEWS</a>
						        </div>
							</li> 
							-->
							<li class="nav-item"><a class="nav-link text-uppercase" href="/partners"><span>Partners</span></a></li>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/speciality"><span>Speciality</span></a></li>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/librarian"><span>Librarian</span></a></li>
							<li class="nav-item"><a class="nav-link text-uppercase" href="/eAlert"><span>E-Alert</span></a></li>
						</ul>
					</div>
				</nav>
			</div>
		</div>
</div>
