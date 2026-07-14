<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>
<!-- <link href="https://fonts.googleapis.com/css?family=Roboto:400,500,300,700,900" rel="stylesheet" type="text/css"> -->
<link rel="stylesheet" href="<c:url value='/assets/css/lib/font-stylesheet.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/bootstrap/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/style.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/font-awesome.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/academicons.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/custom-icons.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/flexslider/flexslider.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/starrating/star-rating.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/responsive.css'/>">

<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>


<!--[if lt IE 9]>
	<script src="<c:url value='/assets/js/lib/modernizr-custom.js'/>"></script>
    <script src="https://oss.maxcdn.com/libs/html5shiv/3.7.0/html5shiv.js"></script>
    <script src="https://oss.maxcdn.com/libs/respond.js/1.4.2/respond.min.js"></script>
    <div id="warning_fOR_ie8">
	<p><strong>Your Browser Is Not Supported!</strong> For best experience, We recommend that you upgrade to the latest version of <a href="https://www.google.co.in/chrome/browser/desktop/">Chrome</a>, <a href='http://getfirefox.com'>FireFox</a> or <a href="http://windows.microsoft.com/en-in/internet-explorer/download-ie">Internet Explorer</a>. Thank You! &nbsp;&nbsp;&nbsp;<span style="float:right"><a href="#" onClick="document.getElementById('warning_fOR_ie8').style.display = 'none';"><b>X</b></a></span></p>
	</div>
	<style>#warning_fOR_ie8{text-align:center; float:left;width:100%; background-color:#fff; margin-top:0px; padding:4px; border-bottom:solid 1px #000066}
	</style>
<![endif]-->

<title>
<decorator:title/>
</title>
<decorator:head/>
</head>
<body 
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
>
<%
String serverheaderName= request.getServerName();
%>
<%-- <%@ include file="/common/headerNoCategory.jsp"%>
<decorator:body />
<%@ include file="/common/footer.jsp"%> --%>
<c:choose>
<c:when test="${not empty isCipla && 'Y'==isCipla}">
<%@ include file="/common/ciplaNoCategoryPageHeader.jsp"%>
<decorator:body />
<%@ include file="/common/ciplaMedFooter.jsp"%>
</c:when>
<c:otherwise>
<%@ include file="/common/header.jsp"%>
<decorator:body />
<%if(serverheaderName.contains("ciplamed")){ %>
<%@ include file="/common/ciplaMedFooter.jsp"%>
<%}else{ %>
<%@ include file="/common/footer.jsp"%>
<%} %>
</c:otherwise>
</c:choose>

<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/flexslider/jquery.flexslider.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/starrating/star-rating.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/star4rate.js'/>"></script>
<script src="<c:url value='/assets/js/lib/flex-plugin.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/slimscroll/jquery.slimscroll.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/validation/validation.js'/>"></script>
<script>
	showRating();
</script>
</body>
</html>
