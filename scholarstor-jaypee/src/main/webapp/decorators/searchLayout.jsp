<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>

<meta name="dcterms.identifier" content="${identifier}" />
<c:if test="${searchResult.size() eq 1}">
<%@ include file="/common/abstractmeta.jsp"%>
</c:if>
<!-- <link href="https://fonts.googleapis.com/css?family=Roboto:300,400,500,700" rel="stylesheet"> -->
<link rel="stylesheet" href="<c:url value='/assets/css/lib/font-stylesheet.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/bootstrap/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/font-awesome.min.css'/>">
<c:choose>

   <c:when test="${not empty journalFlag}">
   
    	<link rel="stylesheet" href="<c:url value='/assets/css/lib/journalHomeStyle.css'/>">
		<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/academicons.min.css'/>"/>
    </c:when>

    <c:when test="${empty jCode}">
    	<link rel="stylesheet" href="<c:url value='/assets/css/lib/style.css'/>">
		
    </c:when>
     <c:when test="${not empty jpdAbstractArticle}">  <!-- Set JPD ABSTRACT Header & Footer  --> 
    	<link rel="stylesheet" href="<c:url value='/assets/css/lib/style.css'/>">
		
    </c:when>
  
   
    <c:otherwise>
     	<link rel="stylesheet" href="<c:url value='/assets/css/lib/journalStyle.css'/>">
    </c:otherwise>
</c:choose>

<link rel="stylesheet" href="<c:url value='/assets/css/lib/searchStyle.css'/>">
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
<c:choose>

<c:when test="${not empty isCipla && 'Y'==isCipla}">
<%@ include file="/common/ciplaNoCategoryPageHeader.jsp"%>
</c:when>
 <c:when test="${not empty journalFlag}">
    <%@ include file="/common/journalHomeHeader.jsp"%>
    	
    </c:when>
    <c:when test="${empty jCode}">
      <%@ include file="/common/headerNoCategory.jsp"%>
    </c:when>
    <c:when test="${not empty jpdAbstractArticle}">  <!-- Set JPD ABSTRACT Header & Footer  -->
      <%@ include file="/common/headerNoCategory.jsp"%>
    </c:when>    
    <c:otherwise>
     <%@ include file="/common/journalHeader.jsp"%>
    </c:otherwise>
</c:choose>
    
<decorator:body />
      
<c:choose>

<c:when test="${not empty isCipla && 'Y'==isCipla}">
<%@ include file="/common/ciplaMedFooter.jsp"%>
</c:when>
 <c:when test="${not empty journalFlag}">
    <%@ include file="/common/journalHomeFooter.jsp"%>
    	
    </c:when>
    <c:when test="${empty jCode}">
   <%if(serverheaderName.contains("ciplamed")){ %>
    <%@ include file="/common/ciplaMedFooter.jsp"%>
    <%}else{ %> 
       <%@ include file="/common/footer.jsp"%>
      <%} %> 
    </c:when>
    <c:when test="${not empty jpdAbstractArticle}">  <!-- Set JPD ABSTRACT Header & Footer  -->
       <%@ include file="/common/footer.jsp"%>
    </c:when>
    <c:otherwise>
    <%@ include file="/common/journalFooter.jsp"%>
    </c:otherwise>
</c:choose>
       
<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/datepicker/moment.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/flexslider/jquery.flexslider.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/datepicker/bootstrap-datetimepicker.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="<c:url value='/assets/js/lib/search-plugins.js'/>"></script>
<!-- <script src="<c:url value='/assets/js/lib/language.js'/>"></script> -->
<script src="<c:url value='/assets/js/lib/badge.js'/>"></script>
</body>
</html>
