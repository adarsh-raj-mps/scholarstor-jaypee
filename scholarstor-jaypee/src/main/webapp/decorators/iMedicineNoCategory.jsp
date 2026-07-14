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
String customerType=(String)request.getParameter("customerType");
System.out.println("customerType---> "+customerType);
%>
<%if(customerType != null && customerType.contains("ENTPHARMA")){%>
<%@ include file="/common/entPharmaHeaderNoCategory.jsp"%>
<decorator:body />
<%@ include file="/common/entPharmaFooter.jsp"%>
<%} else if(customerType != null && customerType.contains("ORGANSPHARMA")){%>
<%@ include file="/common/oragnsPharmaHeaderNoCategory.jsp"%>
<decorator:body />
<%@ include file="/common/organsPharmaFooter.jsp"%>
<%}else if(customerType != null && customerType.contains("ORTHOPHARMA")){%>
<%@ include file="/common/orthoPharmaHeaderNoCategory.jsp"%>
<decorator:body />
<%@ include file="/common/orthoPharmaFooter.jsp"%>
<%}else if(customerType != null && customerType.contains("IMEDICINE")){%>
<%@ include file="/common/iMedicineHeaderNoCategory.jsp"%>
<decorator:body />
<%@ include file="/common/iMedicineFooter.jsp"%>
<%}else{ %>
<%@ include file="/common/iMedicineHeaderNoCategory.jsp"%>
<decorator:body />
<%@ include file="/common/iMedicineFooter.jsp"%>

<%} %>
<!--Scripts below for faster page loading-->
<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/flexslider/jquery.flexslider.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/ciplaflex-plugin.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="<c:url value='/assets/js/lib/ciplamcq.js'/>"></script>
<script src="<c:url value='/assets/js/lib/subscribed-plugins.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/validation/validation.js'/>"></script>
 <script>
	showRating();
</script>
</body>
</html>
