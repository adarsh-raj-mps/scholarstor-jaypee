/* Global Variables */

var $capslide_img_cont = $('#capslide_img_cont');
var $tabs = $('.tabbable li');
var $carousel = $("#carousel");
/* Document Ready Function */
$( window ).resize(function() {
	if($(window).width() <= 767){
		if($(".side-panel-desktop").html()!=""){
			$(".side-panel-mobile").html($(".side-panel-desktop").html());
			$(".side-panel-desktop").html("");
		}
	}else{
		if($(".side-panel-mobile").html()!=""){
			$(".side-panel-desktop").html($(".side-panel-mobile").html());
			$(".side-panel-mobile").html("");
		}
	}
});

$(document).ready(function() {
	// Always hide specialityBlock on mobile breakpoint (Bootstrap md = <768px)
	if($(window).width() < 768){
		$("#specialityBlock").addClass("d-none");
	}

	// Register click handler unconditionally so it works on all screen sizes
	// regardless of how the browser reports viewport width on any device
	$("#specialityBtnMob").on("click", function(){
		if($("#specialityBlock").hasClass('d-none')){
			$("#specialityBlock").removeClass("d-none").addClass("d-block");
		}else{
			$("#specialityBlock").removeClass("d-block").addClass("d-none");
		}
	});

	if($(window).width() <= 767){
		if($(".side-panel-desktop").html()!=""){
			$(".side-panel-mobile").html($(".side-panel-desktop").html());
			$(".side-panel-desktop").html("");
		}
	}else{
		if($(".side-panel-mobile").html()!=""){
			$(".side-panel-desktop").html($(".side-panel-mobile").html());
			$(".side-panel-mobile").html("");
		}
	}
	
	$('input').attr("autocomplete", "off");
	
	//for click anywhere collapse drop down navigation in mobile	function for main resolution dropdown open on hover
	$('ul.nav li.dropdown').hover(function() {
			$(this).find('.dropdown-menu').stop(true, true).delay(200).fadeIn(500);
	}, function() {
			$(this).find('.dropdown-menu').stop(true, true).delay(200).fadeOut(500);
		});
	//var x = "Cookies Enabled: " + navigator.cookieEnabled;
	
	//function for mob resolution change icon and add class in li
	//for navigation in mobile===========================================
	$('.mobNavigation').click(function() {
		if ($('#mobSearch').hasClass('in')) {
			$('#mobSearch').removeClass('in')
			$('.mobSearchBtn').find('i').removeClass('fa-times');
			$('.mobSearchBtn').find('i').addClass('fa-search');
		}
		
		$('#hamburgerUserMenu').hide();
		if ($('#hamburgerUserMenu').parent().hasClass('activeli')) {
			$('#hamburgerUserMenu').parent().removeClass('activeli');
			$('#hamburgerUserMenu').parent().removeClass('fa-times');
			$('#hamburgerUserMenu').parent().addClass('fa-user');
		} else{
			$('.userNav').find('i').removeClass('fa-times');
			$('.userNav').find('i').addClass('fa-user');
		}
		
		if ($(this).closest('li').hasClass('activeli')) {
			$(this).closest('li').removeClass('activeli');
			$(this).find('i').removeClass('fa-times');
			$(this).find('i').addClass('fa-bars');
		} else {
			$(this).closest('li').addClass('activeli');
			$(this).find('i').removeClass('fa-bars');
			$(this).find('i').addClass('fa-times');
		}
		$('#hamburgerNavMenu').toggle();
		
		$(this).closest('li').siblings().removeClass('activeli');
	});

	//for user drop down navigation in mobile===============================
	$('.userNav').click(function() {
		if ($('#mobSearch').hasClass('in')) {
			$('#mobSearch').removeClass('in')
			$('.mobSearchBtn').find('i').removeClass('fa-times');
			$('.mobSearchBtn').find('i').addClass('fa-search');
		}
		
		$('#hamburgerNavMenu').hide();
		if ($('#hamburgerNavMenu').parent().hasClass('activeli')) {
			$('#hamburgerNavMenu').parent().removeClass('activeli');
			$('#hamburgerNavMenu').parent().removeClass('fa-times');
			$('#hamburgerNavMenu').parent().addClass('fa-bars');
		} else{
			$('.mobMainNav').find('i').removeClass('fa-times');
			$('.mobMainNav').find('i').addClass('fa-bars');
		}

		if ($(this).closest('li').hasClass('activeli')) {
			$(this).closest('li').removeClass('activeli');
			$(this).find('i').removeClass('fa-times');
			$(this).find('i').addClass('fa-user');
		} else {
			$(this).closest('li').addClass('activeli');
			$(this).find('i').removeClass('fa-user');
			$(this).find('i').addClass('fa-times');
		}
		$('#hamburgerUserMenu').toggle();
		
		$(this).closest('li').siblings().removeClass('activeli');
	});

	//for Search bar  in mobile==========================================
	$('.mobSearchBtn').click(function() {
			$('#hamburgerNavMenu').hide();
			$('#hamburgerUserMenu').hide();
			if ($('.mobNavigation ').closest('li').hasClass('activeli') || $('.mobMyAccount ').closest('li').hasClass('activeli'))   {
				$('.userNav').find('i').removeClass('fa-times');
				$('.userNav').find('i').addClass('fa-user');
				$('.mobNavigation').find('i').removeClass('fa-times');
				$('.mobNavigation').find('i').addClass('fa-bars');
			}  
			
			if ($(this).closest('li').hasClass('activeli')) {
				$(this).closest('li').removeClass('activeli');
				$(this).find('i').removeClass('fa-times');
				$(this).find('i').addClass('fa-search');
			} else {
				$(this).closest('li').addClass('activeli');
				$(this).find('i').removeClass('fa-search');
				$(this).find('i').addClass('fa-times');
			}
			$(this).closest('li').siblings().removeClass('activeli');
		});
	//End of the js for navigation========================
	
	/* RESPONSIVE COLLAPSE BUTTON */

	$('#mobnav-btn').click(function() {
		$('#cbp-hrmenu').toggleClass("xactive");
	});

	$(function() {
		$("#Subscribe_email").hide();
		$("#inlineCheckbox1").click(function() {
			$("#Subscribe_email").slideToggle("slow");
		});
		$("#Subscribe_email").hide();
	});

	/**
	 * ****************************TOOLTIP FOR SECURE CHECKOUT PAGE TAX
	 * LINK*****************************
	 */
	$("#tax, #searchTip").mouseover(function() {
		$("#tax, #searchTip").tooltip('show');
	});

	/**
	 * ****************************RIBBON TOOLTIP FOR SUBSCRIPTION
	 * PAGE*****************************
	 */
	$("#ribbon_tip").tooltip({ "trigger" : "hover", "placement" : "top", "html" : "true" });

	/**
	 * ****************************TERMS & CONDITIONS
	 * CHECK*****************************
	 */
	$("#makePayment").click(function() {
		$(this).submit();
		/*if ($(".termsConditions").find("input[type='checkbox']").filter(":checked").length >= 1) {
			$(this).submit();
		} else {
			$(".terms").css("display", "block");
			return false;
		}*/
	});
	$('.nextIcon').mouseenter(function() {
		$(".nextDescription").show();
	}).mouseleave(function() {
		$(".nextDescription").hide();
	});
	$('.prevIcon').mouseenter(function() {
		$(".prevDescription").show();
	}).mouseleave(function() {
		$(".prevDescription").hide();
	});

	/** ****************************COLLAPSE**************************** */

	$.fn.nodeElement = function(options) {
		var settings = $.extend({ display : "none", height : 'toggle' }, options);
		return this.parent().next().children(".tp_grayBgContainer").animate({ display : settings.display, height : 'toggle' });
	};

	/**
	 * ****************************SECURE CHECKOUT - BILLING INFORMATION
	 * COLLAPSE CODE*****************************
	 */

	$('#nextStep').on('click', function() {
		$tabs.filter('.active').next('li').find('a[data-toggle="tab"]').tab('show');
	});

	if ($(".termsConditions").find("input[type='checkbox']").filter(":checked").length >= 1) {
		$(".Check").css("display", "block");
		$(".notCheck").css("display", "none");
	} else {
		$(".notCheck").css("display", "block");
		$(".Check").css("display", "none");
	}

	$("#pane2").on("click", "a", function() {
		$(this).hasClass("tp_down_blue_arrow") ? $(this).removeClass("tp_down_blue_arrow").addClass("tp_up_blue_arrow").nodeElement({ display : "block" }) : $(this).removeClass("tp_up_blue_arrow").addClass("tp_down_blue_arrow").nodeElement({ display : "block" });
	});

	/**
	 * ****************************SUBSCRIPTION PAGE COUNTRY LIST MODAL
	 * FUNCTION*****************************
	 */

	$("#countryList").change(function() {
		location.href = $(this).val();
	});

	/**
	 * ****************************PAGINATION COMPONENT FOR SUBJECT
	 * A-Z*****************************
	 */
	$("#subList li:first").addClass("active");
	$("#subList li a").click(function() {
		$("#subList").children().removeClass("active");
		var subAlphabets = $(this).text().toUpperCase();
		var subAlphasbetsURL = "/subjectCategoryBrowse?id=" + subAlphabets;
		if (subAlphabets != "ALL") {
			$("#allSubjects").hide();
			$("#subjectListData").load(subAlphasbetsURL + ' #content');
			$(this).parent().addClass("active");
		}
	});

	/**
	 * ****************************SUBJECT
	 * CATEGORIES*****************************
	 */
	$(".css-treeview input:checkbox").click(function() {
		if ($(this).is(":checked")) {
			var group = "input:checkbox[name='" + $(this).attr("name") + "']";
			$(group).prop("checked", false);
			$(this).prop("checked", true);
		} else {
			$(this).prop("checked", false);
		}
	});

	/** ****************************SEARCH**************************** */

	$("#searchArtType").change(function() {
		var articleType = $(this).val();
		var journalType = $("#searchJourType").val();
		var dateType = $("#searchDateType").val();

		if (articleType != null) {
			if (journalType != null && dateType != null) {
				var subAlphasbetsURL = "/searchBrowse?articleType=" + articleType + "&journalType=" + journalType + "&dateType=" + dateType;
			} else if (journalType != null) {
				var subAlphasbetsURL = "/searchBrowse?articleType=" + articleType + "&journalType=" + journalType;
			} else if (dateType != null) {
				var subAlphasbetsURL = "/searchBrowse?articleType=" + articleType + "&dateType=" + dateType;
			} else {
				var subAlphasbetsURL = "/searchBrowse?articleType=" + articleType;
			}
		}

		$("#allResult").hide();
		$("#filteredResult").load(subAlphasbetsURL + ' #content');

	});

	$("#searchJourType").change(function() {
		var articleType = $("#searchArtType").val();
		var journalType = $(this).val();
		var dateType = $("#searchDateType").val();

		if (journalType != null) {
			if (articleType != null && dateType != null) {
				var subAlphasbetsURL = "/searchBrowse?articleType=" + articleType + "&journalType=" + journalType + "&dateType=" + dateType;
			} else if (articleType != null) {
				var subAlphasbetsURL = "/searchBrowse?articleType=" + articleType + "&journalType=" + journalType;
			} else if (dateType != null) {
				var subAlphasbetsURL = "/searchBrowse?journalType=" + journalType + "&dateType=" + dateType;
			} else {
				var subAlphasbetsURL = "/searchBrowse?journalType=" + journalType;
			}
		}

		$("#allResult").hide();
		$("#filteredResult").load(subAlphasbetsURL + ' #content');

	});

	$("#searchDateType").change(function() {
		var articleType = $("#searchArtType").val();
		var journalType = $("#searchJourType").val();
		var dateType = $(this).val();

		if (dateType != null) {
			if (articleType != null && journalType != null) {
				var subAlphasbetsURL = "/searchBrowse?articleType=" + articleType + "&journalType=" + journalType + "&dateType=" + dateType;
			} else if (journalType != null) {
				var subAlphasbetsURL = "/searchBrowse?dateType=" + dateType + "&journalType=" + journalType;
			} else if (articleType != null) {
				var subAlphasbetsURL = "/searchBrowse?dateType=" + dateType + "&articleType=" + articleType;
			} else {
				var subAlphasbetsURL = "/searchBrowse?dateType=" + dateType;
			}
		}

		$("#allResult").hide();
		$("#filteredResult").load(subAlphasbetsURL + ' #content');

	});

	/**
	 * ****************************SERVICE ACCORDION FOR
	 * HOME****************************
	 */

	$("#serviceAccordion").on('click', 'a', function(e) {
		if ($(this).parents('.accordion-group').children('.accordion-body').hasClass('in')) {
			e.stopPropagation();
		}
	});
	var my_colors = [
			"#666699", "#6699cc", "#66cc66", "#cccc66"
	];
	$(".tp_accordion-heading").find("a").each(function(i) {
		$(this).parent().parent().css("background-color", my_colors[i]);
	});

	/** ****************************ELASTISLIDE**************************** */
	if ($carousel.length > 0) {
		$('#carousel').elastislide();
	}
	$(".tp_orderNo").on("click", ajaxCall);
	function ajaxCall(e) {
		var abcd = $(this).html();
		e.preventDefault();
		// alert('showOrderDetail?orderId='+abcd);
		$.ajax({ url : "/showOrderDetail?orderNo=" + abcd,
			// data: html,
		type : "POST", success : function(data) {
				// alert(data);
				$('#orderDetail').modal('show');
		} });
	}

	$("#newletter2").hide();
	$("#newslettercontent").hide();

	$(".button-hide-tab").click(function() {
		$(".hide-tab-print").addClass("non-printable");
		$(".hide-tab-print").removeClass("tab-pane-print");
	});
	$(".button-show-tab").click(function() {
		$(".hide-tab-print").addClass("tab-pane-print");
		$(".hide-tab-print").removeClass("non-printable");
	});
	
	/*  var expires;
	  var name = 'complianceCookie'; // Name of our cookie
	  var value = 'on';
	 
	 var checkCookieValue=checkCookie(name);
	  if(checkCookieValue!=value)
		  {
		  $("#sliding-popup").show();
		    var date = new Date();
	        date.setDate(date.getDate() + 100);
	        expires = "; expires=" + date.toGMTString();
	        
	    document.cookie = encodeURIComponent(name) + "=" + encodeURIComponent(value) + expires + "; path=/";
	  }*/
/*	var shown= localStorage.getItem('isshow');
    if(shown !="t"){
        $('#jPopup').show();
        localStorage.setItem('isshow', "t");
    }*/
	
	// Citation Button By Default Disabled if not chosen any citation format
	$("#citationFormatDwnldBtn").attr("disabled", 'disabled');
	
	var pageURL = $(location).attr("href").split("//").pop().split("/")[0];
	var appStaticUrl = $("#appUrl").val();
	if(pageURL == appStaticUrl){
		$("#jobDiv").css("display", "block");
	}
	
	$(".srchBtn").attr('disabled','disabled');
	
	// Help Modal
	
	$("#helpModalLink").click(function(){
		$("#btns1").css("display", "block");
		$("#msg1").html("").css("display", "none");
		$("#needHelp")[0].reset();
		$('#helpName').css('border', '1px solid #CCCCCC');
		$("#helpNameError").html('');
		$('#helpMessage').css('border', '1px solid #CCCCCC');
		$("#helpMessageError").html('');
		$('#helpEmail').css('border', '1px solid #CCCCCC');
		$("#helpEmailError").html('');
		$("#helpModal").modal("toggle");
	});
	
	$("#needHelp").on('submit', (function(e) {
		
		var error = 0;
		
		if($("#helpName").val() == ''){
			$("#helpNameError").html('Name is required').css('color', 'red');
			$('#helpName').attr('style','border: 1px solid red;');
			error = 1;
		} else {
			$('#helpName').css('border', '1px solid #CCCCCC');
			$("#helpNameError").html('');
		}
		
		if($("#helpMessage").val() == ''){
			$("#helpMessageError").html('Message is required').css('color', 'red');
			$('#helpMessage').attr('style','border: 1px solid red;');
			error = 1;
		} else {
			$('#helpMessage').css('border', '1px solid #CCCCCC');
			$("#helpMessageError").html('');
		}
		
		if($("#helpEmail").val() == ''){
			$("#helpEmailError").html('Email is required').css('color', 'red');
			$('#helpEmail').attr('style','border: 1px solid red;');
			error = 1;
		} else {
			if(!isValidEmailAddress($("#helpEmail").val())){
				$("#helpEmailError").html("Please enter valid email address").css('color', 'red');
				$('#helpEmail').css('border', '1px solid red');
				error = 1;
			}else{
				$('#helpEmail').css('border', '1px solid #CCCCCC');
				$("#helpEmailError").html('');
			}
		}
		
		if(error == 0){
			$("#pageLoder").show();
			e.preventDefault();
			$.ajax({ url : "/needHelp", type : "POST", data : new FormData(this), contentType : false, cache : false, processData : false, success : function(data) {
					console.log("Need Help success : " + data.ajaxResponse);
					if(data.ajaxResponse == "Successful"){
					$("#pageLoder").hide();
						$("#needHelp")[0].reset();
						$("#btns1").css("display", "none");
						$("#msg1").html("Thank you!!!").css("display", "block");
					} else {
						$("#msg1").html("Error Occurred please try again");
					}
			} });
		}else {
			return false;
		}
		
	}));
	
	$("#needHelp").on('reset', (function(e) {
		$('.fileLabel').html("Choose file");
		$("#needHelp")[0].reset();
	}));
	
	// FeedBack Modal
	
	$("#feedback").on('reset', (function(e) {
		$('#feedBackName').css('border', '1px solid #CCCCCC');
		$("#feedBackNameError").html('');
		$('#feedBackMsg').css('border', '1px solid #CCCCCC');
		$("#feedBackMsgError").html('');
		$('#feedBackEmail').css('border', '1px solid #CCCCCC');
		$("#feedBackEmailError").html('');
		$("#feedBackRatingError").html('');
	}));
	
	$(".feedbackModal").click(function(){
		$("#btns").css("display", "block");
		$("#msg").html("").css("display", "none");
		$("#feedback")[0].reset();
		
		$('#feedBackName').css('border', '1px solid #CCCCCC');
		$("#feedBackNameError").html('');
		$('#feedBackMsg').css('border', '1px solid #CCCCCC');
		$("#feedBackMsgError").html('');
		$('#feedBackEmail').css('border', '1px solid #CCCCCC');
		$("#feedBackEmailError").html('');
		$("#feedBackRatingError").html('');
		
		$("#feedbackModal").modal("toggle");
	});
	
	$("#feedback").on('submit', (function(e) {
		
		var error = 0;
		
		if($("#feedBackName").val() == ''){
			$("#feedBackNameError").html('Name is required').css('color', 'red');
			$('#feedBackName').attr('style','border: 1px solid red;');
			error = 1;
		} else {
			$('#feedBackName').css('border', '1px solid #CCCCCC');
			$("#feedBackNameError").html('');
		}
		
		if($("#feedBackMsg").val() == ''){
			$("#feedBackMsgError").html('Feedback is required').css('color', 'red');
			$('#feedBackMsg').attr('style','border: 1px solid red;');
			error = 1;
		} else {
			$('#feedBackMsg').css('border', '1px solid #CCCCCC');
			$("#feedBackMsgError").html('');
		}
		
		if($("#feedBackEmail").val() == ''){
			$("#feedBackEmailError").html('Email is required').css('color', 'red');
			$('#feedBackEmail').attr('style','border: 1px solid red;');
			error = 1;
		} else {
			if(!isValidEmailAddress($("#feedBackEmail").val())){
				$("#feedBackEmailError").html("Please enter valid email address").css('color', 'red');
				$('#feedBackEmail').css('border', '1px solid red');
				error = 1;
			}else{
				$('#feedBackEmail').css('border', '1px solid #CCCCCC');
				$("#feedBackEmailError").html('');
			}
		}

		/*if ($('[name="inlineRadioOptions"]:checked').length == 0) {
			$("#feedBackRatingError").html("Rating is required").css('color', 'red');
			error = 1;
		} else {

		}*/

		if (error == 0) {
			$("#pageLoder").show();
			e.preventDefault();
			//$("#pageLoder").show();
			$.ajax({ url : "/feedback", type : "POST", data : new FormData(this), contentType : false, cache : false, processData : false, success : function(data) {
					if(data.ajaxResponse == "Successful"){
					$("#pageLoder").hide();
						$("#feedback")[0].reset();
						$("#btns").css("display", "none");
						$("#msg").html("Thank you!!!").css("display", "block");
					} else {
						$("#msg").html("Error Occurred please try again");
					}
			} });
		} else {
			return false;
		}
	}));
	
	$("#feedback").on('reset', (function(e) {
		$("#feedback")[0].reset();
	}));
	
});

function ValidateEmail(email) {
	var expr = /^([\w-\.]+)@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.)|(([\w-]+\.)+))([a-zA-Z]{2,4}|[0-9]{1,3})(\]?)$/;
	return expr.test(email);
};

/*$("#userNewsletter").click(function(event) {

	if ($("#newsletterName").val() == "") {
		 alert("ERROR:Please Enter Your Name"); 
	}
	var user = $("#newsletterName").val();

	if (!!user) {
		event.preventDefault();
		$("#newletter1").hide();
		$("#newletter2").show();
		$("#emailNewsletter").click(function(e) {
			var email = $("#newsletterEmail").val();
			if ($("#newsletterEmail").val() == "" || !ValidateEmail($("#newsletterEmail").val())) {
				$("#newletter2").show();
			} else {
				$.ajax({
					url : "newsletter?newsletterName=" + user + "&newsletterEmail=" + email,
					async : true,
					success : function(data) {
						$("#newslettercontent").html("<br><font style='color:white'>" + data + "</font>");

					}
				});

				$("#newletter2").hide();
				$("#newslettercontent").show();
				e.preventDefault();
			}

		});
	}

});*/

$("body").on("click","#emailNewsletter",function(e) {
	var error=0;
	var email = $("body").find("#newsletterEmail").val();
	if ($("body").find("#newsletterEmail").val() == "" ) {
	
		$("body").find("#newsletterEmailError").html('email is required').css('color', 'red');
		$("body").find('#newsletterEmail').attr('style','border: 1px solid red;');
		error = 1;
	} else if (!ValidateEmail($("body").find("#newsletterEmail").val())) {
		$("body").find("#newsletterEmailError").html('Enter valid email id').css('color', 'red');
		$("body").find('#newsletterEmail').attr('style','border: 1px solid red;');
		error = 1;
	} else {
		$("body").find("#newsletterEmailError").html('');
		$("body").find('#newsletterEmail').css('border', '1px solid #CCCCCC');
		}
	if(error == 0){
		
		e.preventDefault();
		var isCiplaUser =  $("#isCiplaUser").val();
		var newsletterurl = "";
		if(isCiplaUser == 'Y'){
				
			newsletterurl =  "/ciplanewsletter?newsletterEmail=" 
		}else{
			newsletterurl =  "/newsletter?newsletterEmail=" 
		}
		
		$.ajax({ url : newsletterurl + email, async : true, success : function(data) {
				$("body").find("#newslettercontent").html("" + data + "").css('opacity','1');
				//$("#newsletterEmail").val('');
		} });

		$("body").find("#register-newsletter-next")[0].reset();
		$("body").find("#newslettercontent").show();
		
		window.setTimeout(function() {
			$("body").find("#newslettercontent").fadeTo(500, 0).slideUp(500, function(){
				$("body").find("#newslettercontent").hide()
			});
		}, 3000);
		e.preventDefault();
	}

});



$(".editorial-info p a").click(function() {
	var editorId = $(this).attr('id');
	var subURL = "/editorDetail?editorId=" + editorId;
	$(".editorial-info").hide();
	$(".editorial-content").load(subURL + ' .editorial-detail');

});

function backToEditorial() {
	$(".editorial-info").show();
	$(".editorial-detail").hide();
}

$("#swc").keypress(function(event) {
	var keycode = (event.keyCode ? event.keyCode : event.which);
	if (keycode == '13') {
		var searchTerm = $("#swc").val();
		var jCode = $("#jCode").val();
		var jid = $("#jid").val();
		/*
		 * var subURL =
		 * "/publicationArticles?jCode="+jCode+"&searchTerm="+searchTerm+"&jid="+jid;
		 * $("#resw").hide(); $("#cntnt").load(subURL + ' .searc');
		 */
		window.location.href = "/publicationArticles?jCode=" + jCode + "&searchTerm=" + searchTerm + "&jid=" + jid;
	}
});

$("#fulltextbtn").click(function(){
	$("#abstracttab").hide();
	$("#fullTexttab").show();
	$('html, body').animate({'scrollTop' : $(".inner-article").offset().top}, 20);
});
$(".abstractbtn").click(function(){
	$("#fullTexttab").hide();
	$("#abstracttab").show();
	$('html, body').animate({'scrollTop' : $(".inner-article").offset().top}, 20);
});
$(window).on("load", function() {
	setTimeout(function() {
		$('.flex-caption1').css('height', $(".bannerImage").height() + 'px');
	}, 100);
});
$(window).resize(function() {
	setTimeout(function() {
		$('.flex-caption1').css('height', $(".bannerImage").height() + 'px');
	}, 100);
});

$(".tab_drawer_heading ").click(function() {

	setTimeout(function() {
		$('html, body').animate({ 'scrollTop' : $(".d_active").offset().top }, 0);

	}, 50);

});

$("#selectCountryboxid").click(function() {
	$.ajax({ url : "/institutelist?countryid=" + $(this).val(), success : function(data) {
		  // console.log(data.instituteList);
		   var html1 = '<div class="mar-bot-15"><ul>'
		   $.each(data.instituteList, function(index, value) {
			  /* html1 += '<li><a href="/search/author/'+value.openAthensId+'">'+value.instituteName+'</a></li>';*/
			   var target=$("#target").val();
			  
			   html1 += '<li class="col-md-6 col-sm-6"><a href="/action/ssostart?entityID='+value.shibbolethEntityId+'&target='+target+'"; class="rss-feeds-link">'+value.instituteName+'</a></li>';
			
		   });
		   html1 += '</ul></div>';
		$('#listshibdinstitute').html(html1);
	} });
});

$('#searchKeyword').click(function(event){
	/*var keycode = (event.keyCode ? event.keyCode : event.which);
	if(keycode == '13'){*/
		
		$.ajax({
			
	url : "/institutelistByKeyword?instituteName=" + $("#searchInstitute").val(), success : function(data) {
				  // console.log(data.instituteList);
				   var html1 = '<div class="mar-bot-15"><ul>'
				   $.each(data.instituteList, function(index, value) {
					  /* html1 += '<li><a href="/search/author/'+value.openAthensId+'">'+value.instituteName+'</a></li>';*/
					   var target=$("#target").val();
						  
					   html1 += '<li class="col-md-6 col-sm-6"><a href="/action/ssostart?entityID='+value.shibbolethEntityId+'&target='+target+'"; class="rss-feeds-link">'+value.instituteName+'</a></li>';
					   
				   });
				   html1 += '</ul></div>';
				$('#listshibdinstitute').html(html1);
	} });
	//}
	event.stopPropagation();
});

$("#social-fb").click(function() {
	var facebookWindow = window.open('https://facebook.com/sharer.php?u=' + document.URL, 'facebook-popup', 'height=350,width=600');
	if (facebookWindow.focus) {
		facebookWindow.focus();
	}
	  return false;
	  
	});
/*$("#social-gp").click(function() {
		var googleWindow = window.open('https://plus.google.com/share?url=' + document.URL, 'google-popup', 'height=350,width=600');
	if (googleWindow.focus) {
		googleWindow.focus();
	}
		  return false;
		  
});*/
		  
		$("#social-gp").click(function(){
	var instagramWindow = window.open('https://www.instagram.com/share?url=' + document.URL, 'instagram-popup', 'height=350,width=600');
	if (instagramWindow.focus) {
		instagramWindow.focus();
	}
			  return false;
			  
			});

		$("#social-tw").click(function(){
			
			  var twitterWindow = window.open('https://twitter.com/share?url=' + document.URL, 'twitter-popup', 'height=350,width=600');
	if (twitterWindow.focus) {
		twitterWindow.focus();
	}
	return false;

});

$("#social-li").click(function() {

	var linkedinWindow = window.open('https://www.linkedin.com/share?url=' + document.URL, 'linkedin-popup', 'height=350,width=600');
	if (linkedinWindow.focus) {
		linkedinWindow.focus();
	}
	return false;

});

$("#journal_news").change(function() {
	var formAction = "/newsFeature/" + $(this).val();
	$("#journal_news_form").attr("action", formAction);
	$("#journal_news_form").submit();
});

$("#citationFormat").change(function() {
	var formAction = $(this).val();
	if(formAction == 0){
		$("#citationFormatDwnldBtn").attr("disabled", 'disabled');
	}else{
		$("#citationFormatDwnldBtn").removeAttr("disabled");
	}
});


$("#myHref").on('click', function() {
	
    var searchKeyword = document.getElementById('searchTerm').value;
    if (searchKeyword != "" ) {
        var link = "/searchAction?&searchTerm=" + encodeURIComponent($("#searchTerm").val());              
      
        window.location.href = link;
	} else {
    	    $("#searchTerm").attr('required', 'required');
    	    $("button[type='submit']").trigger('click')
            document.getElementById("searchTerm").focus();
        }
});


$("#searchInAllChapter").on('click', function() {
	
    var searchKeyword = document.getElementById('searchTerm').value;
    if (searchKeyword != "" ) {               
        if($("#bCode").val() != null || $("#bCode").val() != undefined){
    		var searchAction = "/searchAction?bCode="+$("#bCode").val() + "&searchTerm=" + encodeURIComponent($("#searchTerm").val());
    	}else{
    		var searchAction = "/searchAction?searchTerm=" + encodeURIComponent($("#searchTerm").val()) ;
    	}
        window.open(searchAction, '_blank');
        
	} else {
    	    $("#searchTerm").attr('required', true);
            document.getElementById("searchTerm").focus();
        }
});



$(".documentSearch a").click(function(){
	  var selText = $(this).text();
	  $('input[name=searchTypeFlag]').val(selText);
	  $(this).parents('.search-group').find('.dropdown-toggle').html(selText+' <span class="caret"></span>');
	});


function isValidEmailAddress(emailAddress) {
    var pattern = /^([a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+(\.[a-z\d!#$%&'*+\-\/=?^_`{|}~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]+)*|"((([ \t]*\r\n)?[ \t]+)?([\x01-\x08\x0b\x0c\x0e-\x1f\x7f\x21\x23-\x5b\x5d-\x7e\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|\\[\x01-\x09\x0b\x0c\x0d-\x7f\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]))*(([ \t]*\r\n)?[ \t]+)?")@(([a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\d\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.)+([a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]|[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF][a-z\d\-._~\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF]*[a-z\u00A0-\uD7FF\uF900-\uFDCF\uFDF0-\uFFEF])\.?$/i;
    return pattern.test(emailAddress);
};

$('#openMedicalDictionary').off('click');


$('#openMedicalDictionary').click(function () {
    var searchword = document.getElementById("searchTerm").value.trim();
    if (searchword !== "") {
        var frameSrc = "https://medical-dictionary.thefreedictionary.com/" + encodeURIComponent(searchword);
        window.open(frameSrc, '_blank');
    } else {
        $("#searchTerm").attr('required', 'required');
        $("button[type='submit']").trigger('click');
        document.getElementById("searchTerm").focus();
    }
});





/*$('#openMedicalDictionary').click(function () {
    var searchword = document.getElementById("searchTerm").value;
    
	if (searchword != "") {
    	 //var url = $("#cartoonVideo").attr('src');
    	// ur=url+ searchword.trim();
         var frameSrc = "https://medical-dictionary.thefreedictionary.com/" + searchword.trim();
    	    
    	     Assign the initially stored url back to the iframe src
    	    attribute when modal is displayed again 
    	    $("#medicalDictionaryModal").on('show.bs.modal', function() {
    	    	 $("#medicalDictionary").attr('src', frameSrc);   	       
    	    });
    	    $('#medicalDictionaryModal').modal({ show: true });

	} else {
    	 $("#searchTerm").attr('required', 'required');
  	    $("button[type='submit']").trigger('click')
          document.getElementById("searchTerm").focus();
  		$('#medicalDictionaryModal').modal('hide');
    	
    }
 });*/
/*$('#openMedicalDictionary').click(function () {
    var searchword = document.getElementById("searchTerm").value;
    if (searchword != "") 
    {  
        var frameSrc = "http://medical-dictionary.thefreedictionary.com/" + searchword.trim();
        window.open(frameSrc);
       
    }
    else 
    {
    	 $("#searchTerm").attr('required', 'required');
 	    $("button[type='submit']").trigger('click')
         document.getElementById("searchTerm").focus();
    }
 });*/

/*
$('.agree-button').click(function(){
	  $("#sliding-popup").hide();
});
$('.find-more-button').click(function(){
	var name = 'complianceCookie'; // Name of our cookie
	
	var value="off";

	  document.cookie = encodeURIComponent(name) + "=" + encodeURIComponent(value) ;
	  window.location.href = "/page/cookies";  
});

function createCookie(name, value) {
    var expires;


        var date = new Date();
        date.setDate(date.getDate() + 100);
        expires = "; expires=" + date.toGMTString();
    
    document.cookie = encodeURIComponent(name) + "=" + encodeURIComponent(value) + expires + "; path=/";
}
function checkCookie(name) {
	var nameEQ = name + "=";
	var ca = document.cookie.split(';');
	for(var i=0;i < ca.length;i++) {
	var c = ca[i];
	while (c.charAt(0)==' ') c = c.substring(1,c.length);
	if (c.indexOf(nameEQ) == 0) return c.substring(nameEQ.length,c.length);
	}
	return null;
	}
*/
/*$(".icon").click(function(){
	$("#pageLoder").show();
	if($("#jrcode").val() != null || $("#jrcode").val() != undefined){
		var searchAction = "/searchAction?jrcode="+$("#jrcode").val() + "&searchTerm=" + encodeURIComponent($("#searchTerm").val());
	}else{
		var searchAction = "/searchAction? &searchTerm=" + encodeURIComponent($("#searchTerm").val());
	}
	location.href = searchAction;

});*/
	

/*$(".icon").click(function(){
	$("#pageLoder").show();
	if($("#jrcode").val() != null || $("#jrcode").val() != undefined){
		var searchAction = "/searchAction?jrcode="+$("#jrcode").val() + "&searchTerm=" + encodeURIComponent($("#searchTerm").val());
	}else{
		var searchAction = "/searchAction? &searchTerm=" + encodeURIComponent($("#searchTerm").val());
	}
	location.href = searchAction;

});

$(".icon").click(function(){
	$("#pageLoder").show();
	if($("#jrcode").val() != null || $("#jrcode").val() != undefined){
		var searchAction = "/searchAction?jrcode="+$("#jrcode").val() + "&searchTerm=" + encodeURIComponent($("#searchTerm").val());
	}else{
		var searchAction = "/searchAction? &searchTerm=" + encodeURIComponent($("#searchTerm").val());
	}
	location.href = searchAction;

});

*/


/*$("#searchTerm").keypress(function(e) {
	
    if(e.keyCode == 13 && $("#searchTerm").val().trim() != "") {
    	$("#pageLoder").show();
    	if($("#jrcode").val() != null || $("#jrcode").val() != undefined){
    		var searchAction = "/searchAction?jrcode="+$("#jrcode").val() + "&searchTerm=" + encodeURIComponent($("#searchTerm").val());
    	}else{
    		var searchAction = "/searchAction?searchTerm=" + encodeURIComponent($("#searchTerm").val());
    	}
    	location.href = searchAction;
    }
});*/

/*function keyUpCheck(){
	var searchItem = $("#searchTerm").val();
	if(!searchItem.trim() || searchItem == ''){
	    $(".srchBtn").attr('disabled','disabled');
	}
	else{
		$(".srchBtn").removeAttr("disabled");
	}
}*/
var page = document.URL.split("/").pop();
var name = 'ss_cookie_consent'; // Name of our cookie
var value = 'yes';
var checkCookieValue = checkCookie(name);
 
if(checkCookieValue != value){
	$("#sliding-popup").css("display", "block");
	$("#sliding-popup-dis").css("display", "block");

}
$('#agree-button').click(function(){
	//var date = new Date();
//	date.setDate(date.getDate() + 100);
	//var expires = "; expires=" + date.toGMTString();
	document.cookie = encodeURIComponent(name) + "=" + encodeURIComponent(value) + "; path=/";
	$("#sliding-popup").css("bottom", "-200px");
});

$('#agree-button-dis').click(function() {
	document.cookie = encodeURIComponent(name) + "=" + encodeURIComponent(value) + "; path=/";
	$("#sliding-popup-dis").css("bottom", "-200px");
});

$('#find-more-button').click(function(){
	var name = 'ss_cookie_consent'; // Name of our cookie
	var value = "no";
	document.cookie = encodeURIComponent(name) + "=" + encodeURIComponent(value) ;
	window.location.href = "/page/privacy-policy";  
});

function checkCookie(cname) {
var name = cname + "=";
var ca = document.cookie.split(';');
for(var i = 0; i < ca.length; i++) {
    var c = ca[i];
    while (c.charAt(0) == ' ') {
        c = c.substring(1);
    }
    if (c.indexOf(name) == 0) {
        return c.substring(name.length, c.length);
    }
}
return "";
}

