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
	String customerType=(String)request.getParameter("customerType");
%>
<% if(customerType!= null && customerType.equals("ENTPHARMA")){%>
<header class="pb-1 pb-sm-0 sunpharmaHeader" style="border-top: 15px solid #fcb625 !important;;">
	 
	<div class="container">
		<div class="row">
			<div class="col-12 col-sm-12 col-md-12 col-lg-12 d-flex align-items-center justify-content-between">
				<h1 class="logo d-inline-block py-lg-4" style="width: 494px;">
					<a href="/entPharmaHome"> <img class="img-fluid" src="/assets/img/entheaderLogo.png" alt='<s:text name="webapp.name" />'>
					</a>
				</h1>
				 <!--<div>
					<a href="/entPharmaHome"> <img class="img-fluid" src="/assets/img/MontekLC.png" alt='<s:text name="webapp.name" />'>
					</a>
				</div>-->
				<div style="width: 267px;">
					<a href="/entPharmaHome"> <img class="img-fluid" src="/assets/img/montekBL_logo.png" alt='<s:text name="webapp.name" />'>
					</a>
				</div>
				 
			</div>
			<div class="col-12 col-sm-12 col-md-8 col-lg-8">
			 
				<div class="row">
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
						 <img class="img-fluid instituteLogo" src="<%=instituteList.get(0).getInstituteLogo()%>" > 
						 <%
						 	 }
						 %>
						 </a> 
					</div>
					<% } %>
				</div>
			</div>
			<%
			      if (instituteList != null && !instituteList.isEmpty()) {
			%>
			<div class="col-12 col-sm-12 col-md-12 col-lg-12 mobStyle">
				<p class="headerLogoRight pt-0 mt-1 mb-1 text-right">
 					<% if(instituteList.get(0).getBelongsConsortia().equalsIgnoreCase("Y")){ %>
			 					<span class="">Access provided by <%=instituteList.get(0).getInstituteName()%>(<%=instituteList.get(0).getDisplayName()%>)</span>
							<% } else { %>
							<span class="">Access provided by<%=instituteList.get(0).getInstituteName()%></span>
						<%} %>
				</p>
			</div>
			<%
				 }  if (user != null) {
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
</header>


<div class="navBg navbar-light bodrTop bodrBotttom " id="stickyHeader">
	<div class="container ">
		<div class="row justify-content-between position-relative">
		
			<nav class="navbar navbar-expand-lg col-12 col-sm-12 col-md-12 py-0 position-static">
				 
				<div class="hamburger ml-auto" id="hamburger-1" data-toggle="collapse" data-target="#myNavbar">
					<span class="line"></span> <span class="line"></span> <span class="line"></span>
				</div>
				<div class="collapse navbar-collapse  flex-wrap sunPharmaNav" id="myNavbar" >
					<a class="nav-link text-uppercase" href="/entPharmaHome"><span>Home</span></a> 
					<a class="nav-link text-uppercase" href="/entPharmaContent"><span>How to view content</span></a>  
					<a class="nav-link text-uppercase" href="/entPharmaContact"><span>Contact  us</span></a>
					<a class="nav-link text-uppercase" href="/entPharmaDisclaimer"><span>Disclaimer</span></a> 
					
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
<%}else if(customerType!= null && customerType.equals("ORTHOPHARMA")) { %>
<header class="pb-1 pb-sm-0 sunpharmaHeader" style="border-top: 10px solid #27aae0;">
	 
	<div class="container">
		<div class="row">
			<div class="col-12 col-sm-12 col-md-12 col-lg-12 d-flex align-items-center justify-content-between">
				<h1 class="logo d-inline-block py-lg-4">
					<a href="/orthoPharmaHome"> <img class="img-fluid" src="/assets/img/Ortho-library-Logo-C2C.png" alt='<s:text name="webapp.name" />'>
					</a>
				</h1>
				<%-- <div>
					<a href="/home"> <img class="img-fluid" src="/assets/img/diabetes-logo.png" alt='<s:text name="webapp.name" />'>
					</a>
				</div> --%>
				<div style="width: 267px;" >
					<a href="/orthoPharmaHome"> <img class="img-fluid" src="/assets/img/dr-reddys-laboratories-vector-logo-copy.jpg" alt='<s:text name="webapp.name" />'>
					</a>
				</div>
				 
			</div>
			<div class="col-12 col-sm-12 col-md-8 col-lg-8">
			 
				<%-- <div class="row">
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
						<% } %>
						<img class="img-fluid instituteLogo" src="<%=instituteList.get(0).getInstituteLogo()%>">
							<% } %>
					   			 <% } %>
				</div>
			</div> --%>
			<%-- <%
			      if (instituteList != null && !instituteList.isEmpty()) {
			%>
			<div class="col-12 col-sm-12 col-md-12 col-lg-12 mobStyle">
				<p class="headerLogoRight pt-0 mt-1 mb-1 text-right">
 					<% if(instituteList.get(0).getBelongsConsortia().equalsIgnoreCase("Y")){ %>
			 					<span class="">Access provided by <%=instituteList.get(0).getInstituteName()%>(<%=instituteList.get(0).getDisplayName()%>)</span>
							<% } else { %>
							<span class="">Access provided by<%=instituteList.get(0).getInstituteName()%></span>
						<%} %>
				</p>
			</div> --%>
			<%
				// } 
			if (user != null) {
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
</header>


<div class="navBg navbar-light bodrTop bodrBotttom " id="stickyHeader" style="background-color:#272265!important;">
	<div class="container ">
		<div class="row justify-content-between position-relative">
		
			<nav class="navbar navbar-expand-lg col-12 col-sm-12 col-md-12 py-0 position-static">
				 
				<div class="hamburger ml-auto" id="hamburger-1" data-toggle="collapse" data-target="#myNavbar">
					<span class="line"></span> <span class="line"></span> <span class="line"></span>
				</div>
				<div class="collapse navbar-collapse  flex-wrap sunPharmaNav" id="myNavbar" >
					<a class="nav-link text-uppercase" href="/orthoPharmaHome"><span>Home</span></a> 
					<a class="nav-link text-uppercase" href="/orthoPharmaContent"><span>How to view content</span></a>  
					<a class="nav-link text-uppercase" href="/orthoPharmaContact"><span>Contact  us</span></a> 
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
<% }else if(customerType!= null && customerType.equals("IMEDICINE")){%> 
<header class="pb-1 pb-sm-0 sunpharmaHeader" style="border-top: 10px solid #27aae0;">
	 
	<div class="container">
		<div class="row">
			<div class="col-12 col-sm-12 col-md-12 col-lg-12 d-flex align-items-center justify-content-between">
				<h1 class="logo d-inline-block py-lg-4">
					<a href="/iMedicineHome"> <img class="img-fluid" src="/assets/img/imedicine-Logo.png" alt='<s:text name="webapp.name" />'>
					</a>
				</h1>
				<%-- <div>
					<a href="/iMedicineHome"> <img class="img-fluid" src="/assets/img/diabetes-logo.png" alt='<s:text name="webapp.name" />'>
					</a>
				</div> --%>
				<div style="width: 267px;" >
					<a href="/iMedicineHome"> <img class="img-fluid" src="/assets/img/dr-reddys-laboratories-vector-logo-copy.jpg" alt='<s:text name="webapp.name" />'>
					</a>
				</div>
				 
			</div>
			<div class="col-12 col-sm-12 col-md-8 col-lg-8">
			<%
				// } 
			if (user != null) {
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
</header>
<div class="navBg navbar-light bodrTop bodrBotttom " id="stickyHeader" style="background-color:#272265!important;">
	<div class="container ">
		<div class="row justify-content-between position-relative">
		
			<nav class="navbar navbar-expand-lg col-12 col-sm-12 col-md-12 py-0 position-static">
				 
				<div class="hamburger ml-auto" id="hamburger-1" data-toggle="collapse" data-target="#myNavbar">
					<span class="line"></span> <span class="line"></span> <span class="line"></span>
				</div>
				<div class="collapse navbar-collapse  flex-wrap sunPharmaNav" id="myNavbar" >
					<a class="nav-link text-uppercase" href="/iMedicineHome"><span>Home</span></a> 
					<a class="nav-link text-uppercase" href="/iMedicineViewContent"><span>How to view content</span></a>  
					<a class="nav-link text-uppercase" href="/iMedicineContact"><span>Contact  us</span></a> 
				</div>	
				 
			</nav>
		</div>
	</div>
</div>
<%}else{ %>
<header class="pb-1 pb-sm-0 sunpharmaHeader" style="border-top: 15px solid #fcb625 !important;">
	 
	<div class="container">
		<div class="row">
			<div class="col-12 col-sm-12 col-md-12 col-lg-12 d-flex align-items-center justify-content-between">
				<h1 class="logo d-inline-block py-lg-4" style="width: 494px;">
					<a href="/obgynPharmaHome"> <img class="img-fluid" src="/assets/img/obgyn_logo.png" alt='JaypeeDigita'>
					</a>
				</h1>
				 <!--<div>
					<a href="/entPharmaHome"> <img class="img-fluid" src="/assets/img/MontekLC.png" alt='<s:text name="webapp.name" />'>
					</a>
				</div>-->
				<div>
					<a href="/obgynPharmaHome"> <img class="img-fluid" src="/assets/img/obgyn_Inca-logo.png" alt='JaypeeDigita'>
					</a>
				</div>
				 
			</div>
			
			<%
				   if (user != null) {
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
</header>


<div class="navBg navbar-light bodrTop bodrBotttom " id="stickyHeader">
	<div class="container ">
		<div class="row justify-content-between position-relative">
		
			<nav class="navbar navbar-expand-lg col-12 col-sm-12 col-md-12 py-0 position-static">
				 
				<div class="hamburger ml-auto" id="hamburger-1" data-toggle="collapse" data-target="#myNavbar">
					<span class="line"></span> <span class="line"></span> <span class="line"></span>
				</div>
				<div class="collapse navbar-collapse  flex-wrap sunPharmaNav" id="myNavbar" >
					<a class="nav-link text-uppercase" href="/obgynPharmaHome"><span>Home</span></a> 
					<a class="nav-link text-uppercase" href="/obgynPharmaContent"><span>How to view content</span></a>  
					<a class="nav-link text-uppercase" href="/obgynPharmaContact"><span>Contact  us</span></a>
					<a class="nav-link text-uppercase" href="/obgynPharmaDisclaimer"><span>Disclaimer</span></a> 
					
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
<%} %>

