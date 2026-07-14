<%@ page import="com.mps.common.model.SessionTrackingObject"%>
<%@ page import="com.mps.common.model.User"%>
<%@ page import="java.util.*"%>
<%
	SessionTrackingObject sto = (SessionTrackingObject) session.getAttribute("STO");
	User user = null;
	if (sto != null) {
		user = sto.getUser();
	}
%>
<div class="stickyHeader fixed-top">
	<nav class="navbar navbar-expand-lg py-0">
		<a class="navbar-brand mr-0 mr-lg-5" href="#"> <img src="/assets/img/logo1.png" alt='<s:text name="company.name.alias"/>' class="logoIcon"> <span style="font-size: 22px; margin-left: 0px" class="navbar-brand-text text-white hidden-xs"><s:text name="company.name.alias" /></span>
		</a>
		<div class="dropdown ml-auto ml-lg-5">
			<div class="topIcons " id="searchIcon" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
				<a href="#" class="text-white p-2 p-sm-1 p-md-2 ml-auto"><i class="fa fa-search"></i></a>
			</div>
			<div class="dropdown-menu rightInMob" aria-labelledby="dropdownMenu2">
				<a class="dropdown-item" href="javascript:;" id="currentChapterDD"> In Current Chapter </a>
				<div class="dropdown-divider"></div>
					<input type="hidden" id="bCode" value="${book.isbn}" >
				<a class="dropdown-item" id="allChapterLink" href="javascript:;"> In All Chapters </a>
			</div>
		</div>
		<div id="allChapter" style="padding: 17px;">
			<div class="input-group">
				<input type="search" class="form-control form-control-sm" id="searchTerm"  placeholder="Search here">
				<div class="input-group-append">
					<span class="input-group-text px-2 py-0"> 
						<a href="javascript:void(0)" class="text-dark" id="searchInAllChapter"> <i class="fa fa-search"></i></a> 
							<a id="closeallSearch"  class="searchIconClose text-danger pl-2"  href="javascript:void(0)">X</a>
					</span>
				</div>
			</div>
		</div>
		<div id="currentChapterBlock">
			<div class="input-group">
				<!--  <div class="input-group-prepend">
					<span class="input-group-text">
						<a href="javascript:void(0)" class="iconSearch" id="searchInChapter"> <i class="fa fa-search"></i></a>
					</span>
				</div> -->
				<input id="searchString" type="search" class="form-control form-control-sm" placeholder="Explore here">
				<div class="input-group-append">
					<span class="input-group-text px-2 py-0" id="button-addon4"> 
						<a href="javascript:void(0)" class="iconSearch" id="searchInChapter"> <i class="fa fa-search"></i></a>&nbsp;
						<a data-search="prev" class="iconPrev" href="javascript:void(0)"><i class="fa fa-angle-up"></i></a> 
						<a data-search="next" class="iconNext" href="javascript:void(0)"><i class="fa fa-angle-down"></i></a> 
						<input id="searchCount" type="search" class="inputCount" placeholder="count" readonly /> 
						<a data-search="clear" class="iconClose text-dark pl-2" href="javascript:void(0)">Clear</a> 
						<a id="closeSearch" class="text-danger pl-2" id="closeSearch" href="javascript:void(0)">X</a>
					</span>
				</div>
			</div>
		</div>
		
		<!-- <button class="navbar-toggler custom-toggler p-0" type="button" data-toggle="collapse" data-target="" >
			<span class="navbar-toggler-icon"></span>
		</button> -->
		<div class="hamburger d-lg-none" id="hamburger-2" data-toggle="collapse" data-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
			<span class="line"></span> <span class="line"></span> <span class="line"></span>
		</div>
		
		<div class="headerTopIcons  collapse navbar-collapse justify-content-end" id="navbarSupportedContent">
			
			
			<div id="toggleIcon" class="d-flex topIcons  text-right py-1 py-md-0 text-sm-right justify-content-end">
			<div class=" text-right text-sm-right" style="max-width: 120px;">
				<div class="input-group flex-row-reverse mr-lg-1">
					<div class="input-group-append">
					    <a href="javascript:void(0)" title="Go to Page" class="text-white p-2 p-sm-1 p-md-2" id="jumpToPage">  GO </a> 
					  </div>	
				  <input id="jumpToPageNo" type="search" class="form-control rounded-0" placeholder="Page # ${chapter.firstPage}- ${chapter.lastPage}" >
				</div>
			</div>
				<span class="dropdown">
					<span id="themeIcon" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
						<a href="#" title="Theme" class="text-white p-2 p-sm-1 p-md-2 ml-auto"><i class="iconColor"></i></a>
					</span>
					<span style="min-width: 7rem;" class="themeDropdown dropdown-menu py-0 dropdown-menu-right" aria-labelledby="dropdownMenu2" id="modeSelect">
						<a id="dayTheme" class="dropdown-item toggleTopMenu" href="javascript:;">Normal</a>
						<a id="sepiaTheme" class="dropdown-item toggleTopMenu" href="javascript:;">Sepia</a>
						<a id="nightTheme" class="dropdown-item toggleTopMenu" href="javascript:;">Dark</a>
					</span> 
				</span>
				<%
					if (user != null) {
				%>
					<span class="dropdown">
					<span id="highLightIcon" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
						<a href="#" title="Annotation" class="text-white p-2 p-sm-1 p-md-2 ml-auto"><i class="fa fa-paint-brush" aria-hidden="true"></i></a>
					</span>
					<span style="min-width: 7rem;" class="themeDropdown dropdown-menu py-0 dropdown-menu-right" aria-labelledby="dropdownMenu2" id="modeSelect">
						
						<a href="javascript:;" class="dropdown-item toggleTopMenu" title="Highlight" id="textSelection" value="Highlight" class="text-white p-2 p-sm-1 p-md-2 expandIcon">Highlight Annotation</a> 
						<a href="javascript:;" class="dropdown-item toggleTopMenu" title="RemoveHighlight" id="removeTextSelection" value="RemoveHighlight" class="text-white p-2 p-sm-1 p-md-2 expandIcon">Remove Annotation</a>
				
						 
					</span> 
				</span>
				 
				<a href="javascript:void(0)" title="Notes" class="text-white p-2 p-sm-1 p-md-2 toggleTopMenu" id="openRightNav"><i class="fa fa-pencil-square-o" aria-hidden="true"></i></a>
				<a href="javascript:;" title="Bookmark Chapter" id="bookmarkChapter" class="text-white p-2 p-sm-1 p-md-2 expandIcon"><i class="fa fa-bookmark" aria-hidden="true"></i></a>
				<%
					}
				%>
				
				<span class="dropdown ">
				<a href="javascript:void(0)" title="Font Style" class="text-white p-2 p-sm-1 p-md-2" data-toggle="dropdown">  <i class="fa fa-font" aria-hidden="true"></i></a>
				<span class="themeDropdown dropdown-menu py-0 dropdown-menu-right" aria-labelledby="dropdownMenu2" id="modeSelect">
						<a id="defaultStyle" class="dropdown-item toggleTopMenu" href="javascript:;">Default Style</a>
						<a id="fontStyle1" class="dropdown-item toggleTopMenu" href="javascript:;">Font Style 1</a>
						<a id="fontStyle2" class="dropdown-item toggleTopMenu" href="javascript:;">Font Style 2</a>
						<a id="fontStyle3" class="dropdown-item toggleTopMenu" href="javascript:;">Font Style 3</a>
					</span>
				</span>
				 
				<span class="dropdown">
					<a href="javascript:void(0)" title="Text Height" class="text-white p-2 p-sm-1 p-md-2" data-toggle="dropdown">  <i class="fa fa-text-height "></i></a>
					<span class="themeDropdown dropdown-menu py-0 dropdown-menu-right" style="min-width: 7rem;" aria-labelledby="dropdownMenu2" id="modeSelect">
						<a id="smallSpace" class="dropdown-item toggleTopMenu" href="javascript:;">Less</a>
						<a id="mediumSpace" class="dropdown-item toggleTopMenu" href="javascript:;">Normal</a>
						<a id="largeSpace" class="dropdown-item toggleTopMenu" href="javascript:;">More</a>
					</span>
				</span>
				
				<a href="javascript:void(0)" title="Text Plus" class="text-white p-2 p-sm-1 p-md-2" id="up"> <i class="fa fa-font"></i> <i class="fa fa-plus smlFont"></i></a> 
				<a href="javascript:void(0)" title="Text Minus" class="text-white p-2 p-sm-1 p-md-2" id="down"> <i class="fa fa-font"></i> <i class="fa fa-minus smlFont"></i></a>
				<a href="javascript:void(0)" title="Full Screen" class="text-white p-2 p-sm-1 p-md-2 d-none d-md-inline-block expandIcon" onclick="javascript:toggleFullScreen()"><i class="fa fa-expand" aria-hidden="true"></i></a>
			<input id="userId" type="hidden" value="">
		  	</div>
		</div>
	</nav>
</div>
