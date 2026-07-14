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
<link rel="stylesheet" href="<c:url value='/assets/css/lib/searchStyle.css'/>">
<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>

<c:set var="authorName" value=""/>
<c:set var="keywords" value=""/>
<c:forEach varStatus="counter" items="${caseDetail.contributors}" var="author">
<c:set var="authorName" value="${authorName}${author}," />
</c:forEach>
<c:forEach varStatus="counter" items="${caseKeys.keywords}" var="keyword">
<c:set var="keywords" value="${keywords}${keyword}," />
</c:forEach> 
<c:set var="keywords" value="${fn:substring(keywords,0,fn:length(keywords)-1) }"/>
<c:set var="authorName" value="${fn:substring(authorName,0,fn:length(authorName)-1) }"/>
<meta name="dcterms.title" content="${caseDetail.title}" />
<meta name="dcterms.publisher" content="${caseDetail.publisherCode}"/>
<meta name="dcterms.creator" content="${authorName}" />
<meta name="dcterms.identifier" content="${identifier}"/>
<meta name="description" content="${caseDetail.description}" /> 
<meta name="dcterms.description" content="${caseDetail.description}" />
<meta name="abstract" content="${caseDetail.description}" />
<meta name="keywords" content="${keywords}" /> 

<title>
<decorator:title/>
</title>
<decorator:head/>
</head>
<body 
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
>
<%@ include file="/common/ciplaNoCategoryPageHeader.jsp"%>
<decorator:body />
<%@ include file="/common/ciplaMedFooter.jsp"%>

<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/flexslider/jquery.flexslider.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/ciplaflex-plugin.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="<c:url value='/assets/js/lib/ciplamcq.js'/>"></script>
<script src="<c:url value='/assets/js/lib/subscribed-plugins.js'/>"></script>

 <script>
	showRating();
</script>
</body>
</html>
