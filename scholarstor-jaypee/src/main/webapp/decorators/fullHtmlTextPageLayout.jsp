<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>
<link rel="stylesheet" href="<c:url value='/assets/css/fullText/style.css'/>">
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
<%-- <%@ include file="/common/header.jsp"%>
<decorator:body />
<%@ include file="/common/footer.jsp"%> --%>

</body>
</html>
