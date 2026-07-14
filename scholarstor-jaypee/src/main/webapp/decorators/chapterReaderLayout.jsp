<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html lang="en" xmlns:xlink="http://www.w3.org/1999/xlink" xmlns:mml="http://www.w3.org/1998/Math/MathML" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" >
<head>
<!--
<script type="text/x-mathjax-config">
MathJax.Hub.Config({
  config: ["MMLorHTML.js"],
  jax: ["input/MathML","output/HTML-CSS","output/NativeMML", "output/PreviewHTML"],
  extensions: ["mml2jax.js","AssistiveMML.js"],
});
</script>
<script type="text/javascript" src="https://cdnjs.cloudflare.com/ajax/libs/mathjax/2.7.5/MathJax.js"></script>
-->
<%@ include file="/common/meta.jsp"%>
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/bootstrap/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/colorbox/colorbox.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/font-awesome.min.css'/>">
<link id="readerCSS" rel="stylesheet" href="<c:url value='/assets/css/extlib/reader/reader.css'/>">
<link id="docbookCSS" rel="stylesheet" href="<c:url value='/assets/css/extlib/reader/docbook.css'/>">
<link id="themeCSS" rel="stylesheet" href="<c:url value='/assets/css/extlib/reader/theme/light.css'/>">
<link id="fontStyleCSS" rel="stylesheet" href="<c:url value='/assets/css/extlib/reader/style/default.css'/>">
<link id="textSpacingCSS" rel="stylesheet" href="<c:url value='/assets/css/extlib/reader/text-spacing/normal.css'/>">
 
<%-- <link rel="stylesheet" href="<c:url value='/assets/css/extlib/annotator/annotator.min.css'/>"> --%>

<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/treemenu/TreeMenu.js'/>"></script>
<%-- <script src="<c:url value='/assets/js/extlib/annotator/annotator-full.min.js'/>"></script> 
<script> 
	 jQuery(function ($) {
    	$(".fulltextData").annotator();
  	});
</script> --%>
<c:set var="authorName" value=""/>
<c:set var="keywords" value=""/>
<c:forEach varStatus="counter" items="${contributers}" var="author">
<c:if test="${not empty author.middleName}">
<c:set var="authorName" value="${authorName}${author.firstName} ${author.middleName} ${author.lastName}" />
</c:if>
<c:set var="authorName" value="${authorName}${author.firstName} ${author.lastName}" />
</c:forEach>
<c:forEach varStatus="counter" items="${keywordList}" var="keyword">
<c:set var="keywords" value="${keywords}${keyword}," />
</c:forEach>
<c:set var="keywords" value="${fn:substring(keywords,0,fn:length(keywords)-1) }"/>
<c:set var="authorName" value="${fn:substring(authorName,0,fn:length(authorName)-1) }"/>
<meta name="dcterms.title" content="${chapter.title}" />
<meta name="dcterms.publisher" content="${book.publisherCode}"/>
<meta name="dcterms.creator" content="${authorName}" />
<meta name="dcterms.identifier" content="${identifier}"/>
<meta name="dcterms.date" content="${book.year}" />
<meta name="dcterms.subject" content="${chapter.subjectTaxonomy}" />
<meta name="description" content="${chapter.description}" /> 
<meta name="dcterms.description" content="${chapter.description}" />
<meta name="abstract" content="${chapter.description}" />
<meta name="keywords" content="${keywords}" /> 
<meta name="doi" content="${chapter.chapterDoi}" />
<meta name="dcterms.dateSubmitted" content=" " />
<meta name="dcterms.dateAccepted" content=" " />

<meta name="citation_title" content="${chapter.title}" />
<meta name="citation_inbook_title" content="${book.bookTitle}" />
<c:forEach items="${contributers}" var="author">
<meta name="citation_author" content="${author.firstName} ${author.middleName} ${author.lastName}" />
<c:if test="${not empty author.affiliations}"><c:forEach items="${author.affiliations}" var="aff"><meta name="citation_author_institution" content="${aff}" /></c:forEach></c:if>
</c:forEach>
<meta name="citation_publisher" content="${book.publisherCode}" />
<meta name="citation_publication_date" content="${book.year}" />
<c:if test="${not empty chapter.firstPage}">
<meta name="citation_firstPage" content="${chapter.firstPage}"/>
</c:if>
<c:if test="${not empty chapter.lastPage}">
<meta name="citation_lastPage" content="${chapter.lastPage}"/>
</c:if>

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

<!-- Fav and touch icons -->


<title>
<decorator:title/>
</title>
<decorator:head/>
</head>
<body 
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
>
<%@ include file="/common/readerHeader.jsp"%>
<decorator:body />

<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/colorbox/jquery.colorbox.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/slimscroll/jquery.slimscroll.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/reader.js'/>"></script>
</body>
</html>
