<%@ page import="java.io.*,java.util.*" %>
<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>

<meta name="format-detection" content="telephone=no" />
<meta name="dcterms.title" content="${journal.journalTitle}" />
<meta name="dcterms.identifier" content="${identifier}" />
<link href="https://fonts.googleapis.com/css?family=Roboto:300,400,500,700&amp;subset=latin-ext" rel="stylesheet">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/bootstrap/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/journalStyle.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/font-awesome.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/academicons.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/flexslider/flexslider.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/style.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/responsive.css'/>">
<link href="https://vjs.zencdn.net/7.3.0/video-js.css" rel="stylesheet">

<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>
<!--[if lt IE 11]>
	<script src="<c:url value='/assets/js/lib/modernizr-custom.js'/>"></script>
    <script src="https://oss.maxcdn.com/libs/html5shiv/3.7.0/html5shiv.js"></script>
    <script src="https://oss.maxcdn.com/libs/respond.js/1.4.2/respond.min.js"></script>
<![endif]-->
<!--[if lt IE 10]>
    <div id="warning_fOR_ie8">
	<p><strong>Your browser is not supported!</strong> For best experience, We recommend that you upgrade to the latest version of <a href="https://www.google.co.in/chrome/browser/desktop/">Chrome</a>, <a href='http://getfirefox.com'>FireFox</a> or <a href="http://windows.microsoft.com/en-in/internet-explorer/download-ie">Internet Explorer</a>. Thank You! &nbsp;&nbsp;&nbsp;<span style="float:right"><a href="#" onClick="document.getElementById('warning_fOR_ie8').style.display = 'none';"><b>X</b></a></span></p>
	</div>
	<style>#warning_fOR_ie8{text-align:center; float:left;width:100%; background-color:#fff; margin-top:0px; padding:4px; border-bottom:solid 1px #000066}
	</style>
<![endif]-->


<title><s:text name="webapp.name" /> | <s:text name="errorPage.title" /></title>
</head>
<body 
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
 >
<%@ include file="/common/journalHeader.jsp"%>

 
	<div class="container-fluid white-bg" style="height: 50px;"></div>

<!-- <div class="container">
	<div class="row">
		<div class="text-center col-12 backendTxt position-relative"
			style="position: relative">
			<p>Journal content update is under process</p>

			
		</div>
	</div>
</div> -->
<div class="footerCurve">
	<img src="/assets/img/footer-bg.png" class="w-100">
</div>

<div class="scroll-top-wrapper ">
	<span class="scroll-top-inner"> <i
		class="fa fa-2x fa-angle-double-up"></i>
	</span>
</div>
<!-- <div id="pageLoder" class="pageloder-wrapper" style="display: none">
	<span class="pageloder-img"><i
		class="fa fa-spinner fa-pulse fa-5x fa-fw"></i></span>
</div> -->
<div id="pageLoder" class="loading-box" style="display:none">
	<img class="loader-logo" src="/assets/img/jaype.png">
	<div class="loader"></div>
</div>

<!-- GDPR Compliance code -->
<div id="sliding-popup" class="sliding-popup-bottom"
	style="height: auto; width: 100%; bottom: 0px; display: none;">
	<div class="popup-content info">
		<div id="popup-text">
			<p>We use cookies on this site to enhance your user experience.</p>
			<p>By clicking any link on this page you are giving your consent
				for us to set cookies.</p>
		</div>
		<div id="popup-buttons" class="text-center">
			<button type="button" id="agree-button"
				class="buttonStyle7 btn btn-sm text-capitalize mar-b5">Ok,
				I Agree</button>
			<button type="button" id="find-more-button"
				class="buttonStyle7 btn btn-sm text-capitalize mar-b5">More
				Info</button>
		</div>
	</div>
</div>
<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/flexslider/jquery.flexslider.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/flex-plugin.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/validation/validation.js'/>"></script>
<script src="https://vjs.zencdn.net/7.3.0/video.min.js"></script>
<script src="<c:url value='/assets/js/lib/player.js'/>"></script>
<script>
	showRating();
	$( document ).ready(function() {
		$("#pageLoder").show();
	   window.location="https://"+location.hostname;
	});
</script>
</body>
</html>
