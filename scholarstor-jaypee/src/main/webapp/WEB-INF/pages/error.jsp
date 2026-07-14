<%@ include file="/common/taglibs.jsp"%>
<link rel="stylesheet" href="<c:url value='/assets/css/lib/style.css'/>">
<c:choose>
  <c:when test="${empty jCode}">
<page:applyDecorator name="default">
<title><s:text name="errorPage.title"/></title>
<div class="container-fluid white-bg pad-t50" >
	<div class="container">
		<div class="row">
			<div class="col-xs-12 col-sm-12 col-md-2 col-lg-2"></div>
			<div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
				<div class="col-xs-12 col-sm-12 col-md-12 col-lg-12 "><h2 class="error-inner-top-heading-h2  mar-t50 "><s:text name="errorPage.title"/></h2></div>
        </div>
      </div>
	</div>
</div>
<div class="container-fluid  pad-t50">
	<div class="container">
		<div class="row">  
			<div class="mainWrapper  pad-t-b-25">
				<div class="col-xs-12 col-sm-12 col-md-2 col-lg-2"></div>
				<div class="col-xs-12 col-sm-12 col-md-8 col-lg-8 errortxt">
					<div class="col-md-12">
						<p class="cartHeadingText border-btm">
							<fmt:message key="errorPage.message"/>
						</p>
			        	 <p class="mar-t10">
				        	 <fmt:message key="errorPage.message.publications"/>
						</p> 
					</div>
				</div>
				<div class="col-xs-12 col-sm-12 col-md-2 col-lg-2"></div>
			</div>
      </div>
    </div>
	</div>
<div class="container-fluid white-bg" style="height:50px;"></div>
</page:applyDecorator>
 </c:when>
<c:otherwise>
     
   
   <title><s:text name="webapp.name" /> | <s:text name="errorPage.title" /></title>
	 
	<div class="container-fluid  pad-t50">
	
	</div>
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
	<div class="container-fluid white-bg" style="height: 50px;"></div>
   

</c:otherwise>
</c:choose>
