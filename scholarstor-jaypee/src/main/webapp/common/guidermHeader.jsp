<%@ page import="com.mps.common.model.Institute"%>
<%@ page import="com.mps.journal.model.Journal"%>
<%@ page import="com.mps.journal.model.Subscription"%>
<%@ page import="com.mps.journal.model.Article"%>
<%@ page import="com.mps.common.model.SessionTrackingObject"%>
<%@ page import="com.mps.common.model.User"%>
<%@ page import="com.mps.common.model.Role"%>
<%@ page import="java.util.Set"%>
<%@ page import="com.mps.common.Constants"%>
<%@ page import="com.mps.common.model.SubjectCategoryData"%>
<%@ page import="com.mps.common.model.PublisherDTO"%>
<%@ page import="java.util.*"%>
<!--New Header-->
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Markazi+Text:wght@400..700&display=swap" rel="stylesheet">
<link rel="stylesheet"	href="<c:url value='/assets/css/lib/newcss.css'/>">
<%-- <link rel="stylesheet" href="<c:url value='/assets/css/lib/App.css'/>"> --%>
<link rel="stylesheet" href="<c:url value='/assets/css/lib/styleGuiderm.css'/>">
<!--New Header-->
<%
	String refererUrl = (String) session.getAttribute("RefererUrl");
	String autoRegistration = (String) session.getAttribute("autoRegistration");
	session.setAttribute("autoRegistration", null);
	SessionTrackingObject dtos = (SessionTrackingObject) session.getAttribute("STO");
	List<Institute> instituteList = null;
	User user = null;
	int cartCount = 0;
	boolean isReferrel = false;
	if (dtos != null) {
		user = dtos.getUser();
		instituteList = dtos.getInstitutes();
		cartCount = dtos.getShoppingCartCount();
		isReferrel = dtos.isReferrelVal();
	}
	pageContext.setAttribute("user", user);
	if (instituteList == null || instituteList.isEmpty()) {
		pageContext.setAttribute("institute", 0);
	} else {
		pageContext.setAttribute("institute", instituteList);
	}
	String serverHname = request.getServerName();
	String userEndDate = (String) request.getAttribute("UserEndGracePeriod");
	String userSGPDate = (String) request.getAttribute("UserStartGracePeriod");
	String available = (String) request.getAttribute("dateAvailable");
	String InstSGPDate = (String) request.getAttribute("InstStartGracePeriod");
	String InstEndDate = (String) request.getAttribute("InstEndGracePeriod");
	String Institutename = (String) request.getAttribute("instname");
	String map = (String) request.getAttribute("map");

	String userrole = null;
	if (user != null) {
		Set<Role> roles = user.getRoles();
		for (Role role : roles) {
			if (Constants.ROLE_INSR.equalsIgnoreCase(role.getRoleCode())) {
				userrole = "ROLE_INSR";
			}
		}
	}
	//String custType =(String)request.getAttribute("customerType");
%>
<style>
.headerDivv {
	height: 56px !important;
	/* padding-left: 12%; */
	/* padding-right: 13%; */
	padding-bottom: 10px !important;
	/* box-shadow: 0 4px 4px rgb(0 0 0/ 25%); */
}

img.lpgout-img {
	width: 30px;
	height: 30px;
	margin-right: 5px;
}


.logoutLink {
	justify-content: left;
}
.headerLinkSection {
	column-gap: 10px;
}

@media ( min-width : 576px) {
	.userNameSpan welcome-text user-name  {
		font-size: 14px;
	}
}
@media (min-width: 768px) {
    /* Styles for medium and larger devices */
    .userNameSpan welcome-text user-name{
		font-size: 18px;
	}
}
@media (min-width: 576px) and (max-width: 768px) {
    /* Styles for small devices (tablets) */
    .userNameSpan welcome-text user-name {
        font-size: 16px;
    }
}
@media only screen and (max-width: 767px) {
  .headerDiv {
  /* height: 137px ! important; */
  	padding-left: 12%;
    padding-right: 13%;
	height: max-content;
  }
  .img-fluid {
    max-width: 100% !important;
    height: auto;
	/* float:none !important; */
}
  }
  .responsive-font {
    font-size: 15px; /* Base font size */
}

@media (min-width: 992px) {
    .responsive-font {
        font-size: 20px;
		padding-left: 11%;
		padding-right: 15%;
    }
}

.logoutstyle{
	color: #fff;
	text-decoration: underline;
	float:right;
	font-weight: 700;
	padding-right: 0px;
}
.wtext{
	color: #ffff;
	/* padding-left: 16%; */
}
.header-Bgc{
	background-color: #145A8D;
}
</style>
		<% if (user !=null) { %>
	<div class="container-fluid top-header header-Bgc">
		<header class="container top-header header-Bgc">
	<div class="row userNameSpan">
		<div class="col-8">
			<span class="user-name mx-2 wtext">Welcome ${user.getFirstName()}
				${user.getLastName()}
				${userName}</span>
			</div>

		<div class="col-4 text-right">
			<a class="logoutLink logoutstyle" href="/logoff">Logout</a>
				</div>
			</div>
</header>
	</div>
		
		<% } %>
<div class="container">
<header class="pb-1 pb-sm-0 guidermHeader headerDivv">
				<!-- <GuidermHeader.jsp> -->
				<% if (user !=null) { %>
				<div class="row mt-4">
					<div class="col-6 logo">
							<a href="/guidermHome">
								<img class="img-fluid" src="/assets/img/Guiderm-logo_PNG.319a7770.png"
								alt='<s:text name="webapp.name" />' style="width: 14rem;">
							</a>
						</div>
				<div class="col-6 logo">
							<a href="/guidermHome">
								<img class="img-fluid" src="/assets/img/glenmark-logo.790df646.jpg"
							alt='<s:text name="webapp.name" />' style="float: right; width: 14rem; padding-right: auto;">
							</a>
						</div>
					</div>
					<% } else{ %>
					<div class="row mt-4">
						<div class="col-6 logo">
								<a href="/guidermHome">
									<img class="img-fluid" src="/assets/img/Guiderm-logo_PNG.319a7770.png"
										alt='<s:text name="webapp.name" />' style="width: 7rem;">
					</a>
				</div>
					<div class="col-6 logo">
								<a href="/guidermHome">
									<img class="img-fluid" src="/assets/img/glenmark-logo.790df646.jpg"
										alt='<s:text name="webapp.name" />' style="float: right; width: 7rem;">
					</a>
				</div>

			</div>
						<% } %>
</header>
</div>
<div class="boxsh" style="box-shadow: 0 4px 4px rgb(0 0 0 / 35%);height: 4px;"></div>

<!-- Modal -->
<div class="modal fade" id="feedbackModal" tabindex="-1" role="dialog"
	aria-labelledby="exampleModalLabel" aria-hidden="true">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h5 class="modal-title" id="exampleModalLabel">Feedback</h5>
				<button type="button" class="close" data-dismiss="modal"
					aria-label="Close">
					<span aria-hidden="true">&times;</span>
				</button>
			</div>
			<form id="feedback">
				<div class="modal-body">
					<div id="msg" class="alert alert-success fade show"></div>
					<div class="row">
						<div class="form-group col-12 col-sm-6">
							<label for="Yourname">Name<sup class="text-danger">*</sup></label>
							<input type="text" class="form-control" name="name"
								id="feedBackName"> <span id="feedBackNameError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="YourMailId">Email ID<sup class="text-danger">*</sup></label>
							<input type="email" class="form-control" name="email"
								id="feedBackEmail"> <span id="feedBackEmailError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="exampleInputEmail1">Feedback<sup
								class="text-danger">*</sup></label>
							<textarea class="form-control"
								style="resize: none; height: 100px;" name="feedbackMsg"
								id="feedBackMsg"></textarea>
							<span id="feedBackMsgError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<div class="border-bottom mb-2">
								<label>Rating (5 being the highest and 1 being the
									lowest ):<sup class="text-danger">*</sup>
								</label>
							</div>
							<div class="rating-list">
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio"
										name="inlineRadioOptions" id="inlineRadio1" value="1">
									<label class="form-check-label" for="inlineRadio1">1
										Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio"
										name="inlineRadioOptions" id="inlineRadio2" value="2">
									<label class="form-check-label" for="inlineRadio2">2
										Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio"
										name="inlineRadioOptions" id="inlineRadio3" value="3">
									<label class="form-check-label" for="inlineRadio3">3
										Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio"
										name="inlineRadioOptions" id="inlineRadio3" value="4">
									<label class="form-check-label" for="inlineRadio3">4
										Star </label>
								</div>
								<div class="form-check form-check-inline">
									<input class="form-check-input" type="radio"
										name="inlineRadioOptions" id="inlineRadio3" value="5">
									<label class="form-check-label" for="inlineRadio3">5
										Star </label>
								</div>
								<span id="feedBackRatingError"></span>
							</div>
						</div>
					</div>
				</div>
				<div class="modal-footer">
					<div id="btns">
						<button type="submit"
							class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Submit</button>
						<button type="reset"
							class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Reset</button>
					</div>
				</div>
			</form>
		</div>
	</div>
</div>

<div id="medicalDictionaryModal" class="modal fade" role="dialog"
	tabindex="-1" aria-labelledby="exampleModalLabel" aria-hidden="true">
	<div class="modal-dialog modal-lg">
		<div class="modal-content">
			<div class="modal-header">
				<!-- <button type="button" class="close" data-dismiss="modal" aria-hidden="true">&times;</button> -->
				<h5 class="modal-title" id="exampleModalLabel">Medical
					Dictionary</h5>
				<button type="button" class="close ml-0" data-dismiss="modal"
					aria-label="Close">
					<span aria-hidden="true">&times;</span>
				</button>
			</div>
			<div class="modal-body">

				<iframe id="medicalDictionary" src="" width="780" height="515"
					frameborder="0" allowfullscreen></iframe>
			</div>
		</div>
	</div>
</div>


<!-- needhelp -->
<!-- Modal -->
<div class="modal fade" id="helpModal" tabindex="-1" role="dialog"
	aria-labelledby="exampleModalLabel" aria-hidden="true">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h5 class="modal-title" id="exampleModalLabel">Need Help</h5>
				<span class="badge badge-success badge-pill ml-auto mt-1 mr-2"><i
					class="fa fa-phone" aria-hidden="true"></i> +91 11 41070242</span>
				<button type="button" class="close ml-0" data-dismiss="modal"
					aria-label="Close">
					<span aria-hidden="true">&times;</span>
				</button>
			</div>
			<form id="needHelp" method="post" enctype="multipart/form-data">
				<div class="modal-body">
					<div id="msg1" class="alert alert-success fade show"></div>
					<p>If you are facing any type of problem on this portal. We are
						here to help you.</p>
					<p>Kindly take the print screen of the issue which you are
						facing and mail us on the following id :</p>
					<p>
						<a href="mailto:helpdesk@jaypeedigital.com">helpdesk@jaypeedigital.com</a>,
						or fill the following form with the required information:
					</p>
					<div class="row mt-3">
						<div class="form-group col-12 col-sm-6">
							<label for="Yourname">Name<sup class="text-danger">*</sup></label>
							<input type="text" class="form-control" name="name" id="helpName">
							<span id="helpNameError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="YourMailId">Email ID<sup class="text-danger">*</sup></label>
							<input type="text" class="form-control" name="emailId"
								id="helpEmail"> <span id="helpEmailError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="exampleInputEmail1">Message<sup
								class="text-danger">*</sup></label>
							<textarea class="form-control"
								style="resize: none; height: 100px;" name="message"
								id="helpMessage"></textarea>
							<span id="helpMessageError"></span>
						</div>
						<div class="form-group col-12 col-sm-6">
							<label for="exampleInputEmail1">Upload print screen </label>
							<div class="input-group">
								<div class="custom-file">
									<input type="file" class="custom-file-input"
										id="inputGroupFile04" name="fileTo"> <label
										class="custom-file-label fileLabel" for="inputGroupFile04">Choose
										file</label>
								</div>
							</div>
						</div>
					</div>
				</div>
				<div class="modal-footer">
					<div id="btns1">
						<button type="submit"
							class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Submit</button>
						<button type="reset"
							class="btn btn-primary rounded-0 text-uppercase font-weight-normal">Reset</button>
					</div>
				</div>
			</form>
		</div>
	</div>
</div>




