<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>


<link rel="stylesheet" href="<c:url value='/assets/css/extlib/epubjs/normalize.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/epubjs/main.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/epubjs/popup.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/annotator/annotator.min.css'/>">  
      
<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/epubjs/epub.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/epubjs/libs/zip.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/annotator/annotator-full.min.js'/>"></script>

<script>
    "use strict";

    document.onreadystatechange = function () {
      if (document.readyState == "complete") {
    	var ePubURL = $("#ePubURL").val();
        window.reader = ePubReader(ePubURL, {
           restore: true,
           openAs:"epub",
           method: "continuous",  
           flow: "paginated"
         });
      }
    };

    jQuery(function ($) {
    	$("#viewer").annotator();
    	/* var app = new annotator.App();
        app.start(); */
    });
    
</script>

<!-- Fav and touch icons -->
<title>
<decorator:title/>
</title>
<decorator:head/>
</head>
<body class="loadingInProgress" tabindex="1"
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
>
<decorator:body />

<!--Scripts below for faster page loading-->
<!-- Full Screen -->
<script src="<c:url value='/assets/js/extlib/epubjs/libs/screenfull.min.js'/>"></script>

<!-- Reader -->
<script src="<c:url value='/assets/js/extlib/epubjs/reader.js'/>"></script>

<!-- Plugins -->
<%-- <script src="<c:url value='/assets/js/extlib/epubjs/plugins/search.js'/>"></script> --%>
<!-- <script src="js/plugins/search.js"></script> -->
<%-- <script src="<c:url value='/assets/js/extlib/epubjs/hooks/extensions/highlight.js'/>"></script> --%>

</body>
</html>
