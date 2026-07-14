<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html lang="en" xmlns:xlink="http://www.w3.org/1999/xlink" xmlns:mml="http://www.w3.org/1998/Math/MathML" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" >
<head>
<%@ include file="/common/meta.jsp"%>
<script type="text/x-mathjax-config">
MathJax.Hub.Config({
  config: ["MMLorHTML.js"],
  jax: ["input/MathML","output/CommonHTML", "output/NativeMML", "output/PreviewHTML"],
  extensions: ["mml2jax.js", "AssistiveMML.js"],
});
</script>
<script type="text/javascript" src="https://cdnjs.cloudflare.com/ajax/libs/mathjax/2.7.5/MathJax.js"></script>
<link href="https://fonts.googleapis.com/css?family=Roboto:300,400,500,700" rel="stylesheet">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/bootstrap/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/colorbox/colorbox.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/journalStyle.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/lightbox.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/jats/jats-preview.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/font-awesome.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/responsive.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/annotator/annotator.min.css'/>">

<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/annotator/annotator-full.min.js'/>"></script>
<script> 
	 jQuery(function ($) {
    	$("#contentBlock").annotator();
  	});
</script>

	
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
<%@ include file="/common/journalHeader.jsp"%>
<decorator:body />
<%@ include file="/common/journalFooter.jsp"%>

<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/colorbox/jquery.colorbox.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="<c:url value='/assets/js/lib/article.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/validation/validation.js'/>"></script>
</body>
</html>
