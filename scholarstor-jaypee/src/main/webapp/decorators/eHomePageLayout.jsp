<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>
<link rel="stylesheet" href="<c:url value='/assets/css/lib/font-stylesheet.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/bootstrap/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/style.css'/>">  
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/font-awesome.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/flexslider/flexslider.css'/>">
<%-- <link rel="stylesheet" href="<c:url value='/assets/css/lib/responsive.css'/>"> --%>

<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>


<title>
<decorator:title/>
</title>
<decorator:head/>
</head>
<body 
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
>

<decorator:body />


<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min_4.3.1.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/flexslider/jquery.flexslider.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/flex-plugin.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<!-- <script src="<c:url value='/assets/js/lib/language.js'/>"></script> -->
<script>
	showRating();
</script>
</body>
</html>
