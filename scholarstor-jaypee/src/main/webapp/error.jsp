<%@ include file="/common/taglibs.jsp"%>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<%-- <c:choose>
    <c:when test="${not empty isCipla && 'Y'==isCipla}">
     	<page:applyDecorator name="ciplaNoCategoryPage">
     	
    <title><s:text name="webapp.name" /> | <s:text name="errorPage.title" /></title>
	 
	<div class="container-fluid  pad-t50">
		<div class="container">
			<div class="row">
				<div class="mainWrapper  pad-t-b-25">
					
					<div class="col-12 col-sm-12 col-md-8 col-lg-8 errortxt offset-md-2">
						<div class=" p-4 my-5  h-100 text-center d-flex flex-column">
						<div>
						<h2 class="error-inner-top-heading-h2  mt-5 ">
							<s:text name="404.title" />
						</h2>
						<div class="border-bottom my-3"></div>
							<p class="">
								<fmt:message key="404.message">
									<p class="mar-t10">
										<fmt:param>
											<c:url value="/ciplaMyPage" />
										</fmt:param>
									</p>
								</fmt:message>
							</p>
						</div>
						</div>
					</div>
					 
				</div>
			</div>
		</div>
	</div>
	<div class="container-fluid white-bg" style="height: 50px;"></div>
	</page:applyDecorator>
</c:when>

    <c:otherwise>
    	<page:applyDecorator name="noCategoryPage">
    	    <title><s:text name="webapp.name" /> | <s:text name="errorPage.title" /></title>
	 
	<div class="container-fluid  pad-t50">
		<div class="container">
			<div class="row">
				<div class="mainWrapper  pad-t-b-25">
					
					<div class="col-12 col-sm-12 col-md-8 col-lg-8 errortxt offset-md-2">
						<div class=" p-4 my-5  h-100 text-center d-flex flex-column">
						<div>
						<h2 class="error-inner-top-heading-h2  mt-5 ">
							<s:text name="404.title" />
						</h2>
						<div class="border-bottom my-3"></div>
							<p class="">
							<fmt:message key="404.message">
							<p class="mar-t10">
										<fmt:param>
											<c:url value="/home" />
										</fmt:param>
							</p>
							</fmt:message>
						</p>
							<p class="errorMsg">Or</p>
						<p class="errorMsg">You may <a class="errorLink"  href="/contactUs">Contact Us </a> </p>
						</div>
					</div>
				</div>
					 
			</div>
      </div>
    </div>
	</div>
	<div class="container-fluid white-bg" style="height: 50px;"></div>
	</page:applyDecorator>
    </c:otherwise>
</c:choose> --%>
<style type='text/css'>
   body {display:none !important}
</style>
<script>
$(document).ready(function() {
	$("#pageLoder").show();
	var url = location.protocol+"//"+location.hostname;
	window.location=url;
	document.body.style.setProperty("display", "block", "important");
});
</script>


