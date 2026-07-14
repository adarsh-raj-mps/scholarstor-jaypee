// JavaScript Document
$(document).ready(function() {
	$(".hamburger").click(function(){
	    $(this).toggleClass("is-active");
	  });
	
	/*for upload file show file name with this function*/
	 $('#inputGroupFile04').on('change',function(){
         //get the file name
         var fileName = $(this).val();
         //replace the "Choose a file" label
         $(this).next('.fileLabel').html(fileName);
     })
     
     
	/*window.onscroll = function() {myFunction()};

	var header = document.getElementById("stickyHeader");
	var sticky = header.offsetTop;

	function myFunction() {
	  if (window.pageYOffset >= sticky) {
	    header.classList.add("sticky");
	  } else {
	    header.classList.remove("sticky");
	  }
	}*/
	$('#r11').on('click', function(){
		  $(this).parent().find('a').trigger('click')
		})

		$('#r12').on('click', function(){
		  $(this).parent().find('a').trigger('click')
		})
		$('#r13').on('click', function(){
		  $(this).parent().find('a').trigger('click')
		})
		$('#r14').on('click', function(){
		  $(this).parent().find('a').trigger('click')
		})
	// function for back to top
	
	$(function() {
		  
		$(document).on('scroll', function() {
			if ($(window).scrollTop() > 100) {
				$('.scroll-top-wrapper').addClass('show');
			} else {
				$('.scroll-top-wrapper').removeClass('show');
			}
		});
		$('.scroll-top-wrapper').on('click', scrollToTop);
	});
	
	function scrollToTop() {
		verticalOffset = typeof (verticalOffset) != 'undefined' ? verticalOffset : 0;
		element = $('body');
		offset = element.offset();
		offsetTop = offset.top;
		$('html, body').animate({scrollTop : offsetTop}, 500, 'linear');
	}

	// END function for back to top

	// function for home page tabbing
	$(".tab_content").hide();
	$(".tab_content:first").show();
	/* if in tab mode */
	$("ul.tabs li").click(function() {
		$(".tab_content").hide();
		var activeTab = $(this).attr("rel");
		$("#" + activeTab).fadeIn();
		$("ul.tabs li").removeClass("active");
		$(this).addClass("active");
		$(".tab_drawer_heading").removeClass("d_active");
		$(".tab_drawer_heading[rel^='" + activeTab + "']").addClass("d_active");
	});
	
	/* if in accordion mode */
	$(".tab_drawer_heading").click(function() {
		$(".tab_content").hide();
		var d_activeTab = $(this).attr("rel");
		$("#" + d_activeTab).fadeIn();
		$(".tab_drawer_heading").removeClass("d_active");
		$(this).addClass("d_active");
		$("ul.tabs li").removeClass("active");
		$("ul.tabs li[rel^='" + d_activeTab + "']").addClass("active");
	});
	
	$('ul.tabs li').last().addClass("tab_last");

	// END function for home page tabbing

	// function for tool tip
	$('[data-toggle="tooltip"]').tooltip({   
	      trigger: "hover"
	});

	// function for accordion
	$(function($) {
		var allAccordions = $('.accordion div.data');
		var allAccordionItems = $('.accordion .accordion-item');
		$('.accordion > .accordion-item').click(function() {
			if ($(this).hasClass('open')) {
				$(this).removeClass('open');
				$(this).next().slideUp("fast");
			} else {
				allAccordions.slideUp("fast");
				allAccordionItems.removeClass('open');
				$(this).addClass('open');
				$(this).next().slideDown("fast");
				return false;
			}
		});
	});

	// Active Links
	$('a[href="' + this.location.pathname + '"]').parent().addClass('active');

	// this function is used for contactUs page.
	$("#responce_id_click").click(function() {
		$("#responce_id_click").hide();
		$("#ajaxprocessing").show();
		$.ajax({
			url : 'contactUsMail',
			type : 'post',
			data : $('form#contactForm').serialize(),
			async : true,
			success : function(text) {
				if (text.search("::")) {
					text = text.split("::");
					$(".error-msg").html("");
					for (i = 0; i < text.length; i++) {
						var t = text[i].split("||");
						$( "#" + t[0].replace(".","_") + "_error").html(t[1]);
						$("#responce_id").html("");
					}
				} else {
					var data = text.split("::");
					$("#responce_id").html(data);
					$(".form-control").val('');
					$(".error-msg").html("");
				}
					$("#ajaxprocessing").hide();
					$("#responce_id_click").show();
			},
		});
	});
	
	
	//add extra file to article url
	
		  var defaulturl = document.URL;
		 if (defaulturl.indexOf("#supp") >= 0){
		 $('html, body').animate({'scrollTop' : $(".inner-tabbing-full").offset().top}, 20);
					$(".tab_content").hide();
					$("ul.tabs li").removeClass("active");
					$(".add-text-url").addClass("active");
					$(".tab_drawer_heading").removeClass("d_active");
					$(".tab_drawer_heading[rel^='tab4']").addClass("d_active");
				
		 }
		$(".link_change").click(function(){
		           var url = document.URL;
		           if (url.indexOf("#supp") < 0){
		           parent.location=url+'#supp';
		      }
		  });
		$(".remove-link").click(function(){
		            var url = document.URL;
			        if (url.indexOf("#supp") >= 0){
		            url = url.replace("#supp", "");
			        history.pushState({}, '', url );
		       }
		  });
		
		$("#pairtoken").click(function() {
			var flag = false;
			if($("#pairAccessToken").val() == '') {
				$("#validate_pairAccessToken").show();
				$('#pairAccessToken').attr('style','border: 1px solid red;');
				flag = true;
			}
			if(flag == true){
				return false;
			}
		});
		$("#swithcUser").click(function() {
			var flag = false;
			if($("#usernameField").val() == '') {
				$("#validate_usernameField").show();
				$('#usernameField').attr('style','border: 1px solid red;');
				flag = true;
			}
			if(flag == true){
				return false;
			}
		});
		
		$("#makePayment").click(function() {
			var flag = false;
			if($("#address").val() == '') {
				$("#validate_address").show();
				$('#address').attr('style','border: 1px solid red;');
				flag = true;
			}
			if($("#city").val() == '') {
				$("#validate_city").show();
				$('#city').attr('style','border: 1px solid red;');
				flag = true;
			}
			if($("#postcode").val() == '') {
				$("#validate_postcode").show();
				$('#postcode').attr('style','border: 1px solid red;');
				flag = true;
			}
			if($("#country").val() == '') {
				$("#validate_country").show();
				$('#country').attr('style','border: 1px solid red;');
				flag = true;
			}
			if($("#phone").val() == '') {
				$("#validate_phone").show();
				$('#phone').attr('style','border: 1px solid red;');
				flag = true;
			}
			if(flag == true){
				return false;
			}
		});
		
		$("#address, #city, #postcode, #country, #phone").click(function() {
			$('#validate_address').hide();
			$('#validate_city').hide();
			$('#validate_postcode').hide();
			$('#validate_country').hide();
			$('#validate_phone').hide();  
			$(this).removeAttr('style');
		});
		
});

// function for font increase and decrease
var WcagFontSizeAdjust = {
	Configuration : {
		DefaultFont : '',
		IncreaseLimit : 3,
		DecreaseLimit : 3,
		AdjustmentValue : 2,
		AdjustmentType : 'px'
	},
	Calculation : {
		IncreaseAmount : 0,
		DecreaseAmount : 0
	}
};

function showSubMenu(value){
	
	if($(window).width() <= 575){
		if($( ".showSubmenu"+value ).is(":hidden")){
			$(".customHideXs").hide();
			
			/*for making arrow down*/
			for(var i = 1; i<=3;i++){
				$("#footer"+i+"Links").html($("#footer"+i+"Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
			}
			
	     	$( ".showSubmenu"+value ).show();
	     	//alert($("#footer"+value+"Links").text());
	     	$("#footer"+value+"Links").html($("#footer"+value+"Links").text()+'<i class="fa fa-angle-up" aria-hidden="true" style="float:right;"></i>');
	     } else {
	     	$( ".showSubmenu"+value ).hide();
	     	$("#footer"+value+"Links").html($("#footer"+value+"Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
	     }
	}
	 
}
$(document).ready(function(){
	if($(window).width() <= 575){
		$("#footer1Links").html($("#footer1Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
		$("#footer1Links").parent().addClass('pad-r30');
		$("#footer2Links").html($("#footer2Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
		$("#footer3Links").html($("#footer3Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
	}
})
function showJournals(value){
	if($(window).width() <= 639){
		if($( ".showJournalsClass").is(":hidden")){
	     	$( ".showJournalsClass" ).show();
	     	//alert($("#footer"+value+"Links").text());
	     	$("#journalMenuShow").html($("#journalMenuShow").text()+'<i class="fa fa-angle-up" aria-hidden="true" style="float:right; padding-right: 15px;"></i>');
	     } else {
	     	$( ".showJournalsClass" ).hide();
	     	$("#journalMenuShow").html($("#journalMenuShow").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right; padding-right: 15px;"></i>');
	     }
	}
	 
}

$(document).ready(function(){
	resizeFooterMenu(false);
	$(window).resize(function() {
		resizeFooterMenu(true);
	})
})
function resizeFooterMenu(obj){
	if($(window).width() <= 575){
		$("#footer1Links").html($("#footer1Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
		$("#footer1Links").parent().removeClass('pad-r30');
		$("#footer2Links").html($("#footer2Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
		$("#footer3Links").html($("#footer3Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
		$("#footer4Links").html($("#footer4Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
		$("#footer5Links").html($("#footer5Links").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right;"></i>');
		$("#journalMenuShow").html($("#journalMenuShow").text()+'<i class="fa fa-angle-down" aria-hidden="true" style="float:right; padding-right: 15px;"></i>');
	}else if(obj){
		$("#footer1Links").html($("#footer1Links").text());
		$("#footer1Links").parent().removeClass('pad-r30');
		$("#footer2Links").html($("#footer2Links").text());
		$("#footer3Links").html($("#footer3Links").text());
		$("#footer4Links").html($("#footer4Links").text());
		$("#footer5Links").html($("#footer5Links").text());
		$("#journalMenuShow").html($("#journalMenuShow").text());
	}
}
window.onload = function() {
	
	WcagFontSizeAdjust.Configuration.DefaultFont = $('body').css('fontSize');
};

function AdjustFont(action) {
	if (action === "+") {
		if (WcagFontSizeAdjust.Calculation.IncreaseAmount < (WcagFontSizeAdjust.Configuration.IncreaseLimit + WcagFontSizeAdjust.Calculation.DecreaseAmount)) {
			$('body').css('fontSize', parseInt($('body').css('fontSize').replace('px', '')) + WcagFontSizeAdjust.Configuration.AdjustmentValue + WcagFontSizeAdjust.Configuration.AdjustmentType);
			WcagFontSizeAdjust.Calculation.IncreaseAmount += 1;
		}
	} else if (action === 'reset') {
		$('body').css('fontSize', WcagFontSizeAdjust.Configuration.DefaultFont);
		WcagFontSizeAdjust.Calculation.IncreaseAmount = 0;
		WcagFontSizeAdjust.Calculation.DecreaseAmount = 0;
	} else {
		// Decrease.
		if (WcagFontSizeAdjust.Calculation.DecreaseAmount < (WcagFontSizeAdjust.Configuration.DecreaseLimit + WcagFontSizeAdjust.Calculation.IncreaseAmount)) {
			$('body').css('fontSize', parseInt($('body').css('fontSize').replace('px', '')) - WcagFontSizeAdjust.Configuration.AdjustmentValue + WcagFontSizeAdjust.Configuration.AdjustmentType);
			WcagFontSizeAdjust.Calculation.DecreaseAmount += 1;
		}
	}
}

$(document).ready(function() {
	/* Button which shows and hides div with a id of "post-details" */
	$(".toggle-visibility").click(function() {
		var target_selector = $(this).attr('data-target');
		var $target = $(target_selector);

		if ($target.is(':hidden')) {
			$target.show("swing");
		} else {
			$target.hide("slow");
		}

		console.log($target.is(':visible'));

	});

	/* button which creates a new paragraph <p>New row added</p> */
	$(".btn-add-new-line").click(function() {
		var target_selector = $(this).attr('data-target');
		var $target = $(target_selector);
		if ($target.is(':visible')) {
			var newRow = "New row added";
			$target.append("<p>" + newRow + "</p>");
			console.log("row added");
			var i = $target.text().length;
			console.log("There is " + i + " characters in div");
			var p = $target.html().length;
			console.log("String length of #post-details is: " + p + " ");
		}
	});
});

// this is function for reset contactUs form
function clearAll() {
	document.getElementById("contactForm").reset();
	document.getElementById('contactUs_name_error').innerHTML = "";
	document.getElementById('contactUs_email_error').innerHTML = "";
	document.getElementById('contactUs_phoneNumber_error').innerHTML = "";
	document.getElementById('contactUs_company_error').innerHTML = "";
	document.getElementById('contactUs_message_error').innerHTML = "";
	document.getElementById('responce_id').innerHTML = "";
}

// Order Reprints
$("#order_reprints").click(function() {
	var check=1;
	$.ajax({
		url : '/reprintEmail',
		type : 'post',
		data : $('form#reprintForm').serialize(),
		async : false,
		
		success : function(text) {
			var temp=text;
			if (text.search("::")) {
				text = text.split("::");
				$(".error-msg").html("");
				for (i = 0; i < text.length; i++) {
					var t = text[i].split("||");
					$( "#" + t[0].replace(".","_") + "_error").html(t[1]);
				}
			  }	
			if(temp.length==0)
			  {
				check=0;
			  }
		},
	});
	if(check==1){
		return false;
	}
	
});

//forgot password

$("#forgotButton").click(function() {
	var check=1;
	$.ajax({
		url : '/passwordHint',
		type : 'post',
		data : $('form#forgotPass').serialize(),
		async : false,
		
		success : function(text) {
			var temp=text;
			if (text.search("::")) {
				text = text.split("::");
				$(".error-msg").html("");
				for (i = 0; i < text.length; i++) {
					var t = text[i].split("||");
					$( "#" + t[0].replace(".","_") + "_error").html(t[1]);
				}
			  }	
			if(temp.length==0)
			  {
				check=0;
			  }
		},
	});
	if(check==1){
		return false;
	}
	else{
		 window.location.href = '/home';
		    return false;
	}
});

$("#manuscriptTrack").click(function() {
	var manuscriptId = $("#manuscriptId").val();
	var jCode = $("#jCode").val();
	if(manuscriptId != ""){
		$("#pageLoder").show();
		$("#mError").html("");
		$.ajax({
			url : '/manuscriptTrackDetail/'+ manuscriptId+'/'+jCode,
			success : function(data) {
				if(data.manuscriptDetail != null && data.manuscriptDetail.manuscript_id != null){
					var manu = data.manuscriptDetail;
					$("#mId").html(manu.manuscript_id);
					$("#mTitle").html(manu.manuscript_title);
					$("#mAuthor").html(manu.author);
					$("#mCD").html(manu.manuscript_createdDate);
					$("#mSD").html(manu.manuscript_submitedDate);
					$("#mStatus").html(manu.manuscript_status);
					$("#mStDesc").html(manu.manuscript_statusDescription);
					$("#issue").html(manu.issueName);
					$("#manu-res").css('display', 'block');
					$("#manu-err-res").css('display','none');
				}else{
					$("#manu-res").css('display', 'none');
					$("#manu-err-res").css('display','block');
				}
				$("#pageLoder").hide();
			},
		});
	} else {
		$("#manu-res").css('display', 'none');
		$("#manu-err-res").css('display','none');
		$("#mError").html("A manuscript id is required").css('color','red');
	}
});

$('#carouselExampleIndicators').on('slide.bs.carousel', function (e) {
    var $e = $(e.relatedTarget);
    var idx = $e.index();
    var itemsPerSlide = 4;
    var totalItems = $('.carousel-item').length;
    
    if (idx >= totalItems-(itemsPerSlide-1)) {
        var it = itemsPerSlide - (totalItems - idx);
        for (var i=0; i<it; i++) {
            // append slides to end
            if (e.direction=="left") {
                $('.carousel-item').eq(i).appendTo('.carousel-inner');
            }
            else {
                $('.carousel-item').eq(0).appendTo('.carousel-inner');
            }
        }
    }
});
function signInMsg(){
	$('#mySignInMsgModal').modal('show');
	$("#usernameErrorH").css('display', 'none');
	$("#usernameErrorH").html("Username is required").css('color', 'white');
	$('#usernameH').css('border', '1px solid #ced4da');

	$('#passwordH').css('border', '1px solid #ced4da');
	$("#passwordErrorH").css('display', 'none');
	$("#usernameH").val("");
	$("#passwordH").val("");
	$("#getAccessMsgH").css('display', 'none');
}		
$("#confirmmsg").click(function(e){
	//$('#mySignInMsgModal').modal('hide');
	var error = 0;
	if($("#usernameH").val() == ""){
		$("#usernameErrorH").css('display', 'block');
		$("#usernameErrorH").html("Username is required").css('color', 'red');
		error = 1;
		$('#usernameH').css('border', '1px solid red');
    }else{
		$('#usernameH').css('border', '1px solid #CCCCCC');
		$("#usernameErrorH").css('display', 'none');
    }
	
	if($("#passwordH").val() == ""){
		$("#passwordErrorH").css('display', 'block');
		$("#passwordErrorH").html("Password is required").css('color', 'red');
		error = 1;
		$('#passwordH').css('border', '1px solid red');
    }else{
		$('#passwordH').css('border', '1px solid #CCCCCC');
		$("#passwordErrorH").css('display', 'none');
    }
	if(error == 0){
		$("#dataAccess_loginH").css('disabled', 'disabled');
		$("#uname").val($("#usernameH").val());
		var formData = $("#loginFormH").serialize(); //get all data from form
		var uname=$("#usernameH").val();
		$("#pageLoder").show();
		var Isbn = "";//$("#isbn").val();
		$.ajax({
			type: "POST",
			//url: "/ciplaGetAccessLogin?isbn="+Isbn,
			url: "/ciplaCheckAccessLogin?isbn="+Isbn,
			cache: false,
			//async: false,
			data: formData,
			success: function(data){
				if(data.ajaxResponse == "successfull"){
				$("#pageLoder").hide();
				$("#loginFormH")[0].reset();	
				var username=data.cIplaUserApi.uname;
				var sessionId= data.cIplaUserApi.captureSession;
				var url ="/ciplaGetAccessLogin?username="+username+"&session="+sessionId+"&uname="+username+"&isbn="+Isbn+"&ajaxResponse="+data.cIplaUserApi.accessCheck;
				//document.getElementById('getAccesslbl').innerHTML = 'ACCESS Denied';
				//document.getElementById('getAccesslbl').innerHTML = 'ACCESS Denied';
				$('#getAcessModalH').modal('hide');
				$("a").removeAttr("data-target");
					var subURL;	
					var fileNamePrefix = $("#fileNamePrefix").val();						
					var bookIsbn = $("#isbnH").val();	
					var chapter = 'chapter';
					var dataAccess = 'N';
					if(data.cIplaUserApi.accessCheck=="Open"){
					//window.location.href = "/ciplaBooks/"+bookIsbn ;
						window.location.href =url;
					}else if(data.cIplaUserApi.accessCheck=="ciplaHome"){
						window.location.href =url; //"/ciplaMyPage";
						$('#mySignInMsgModal').modal('hide');
					}else{
						$('#mySignInMsgModal').modal('show');
					$("#confirm").click(function(e){
					window.location.href = "/book/"+bookIsbn + "/" + "chapter/" + fileNamePrefix ;
					$('#mySignInMsgModal').modal('hide');
					});
					//window.location.href = "/book/"+bookIsbn ;
					}
				 }else if(data.ajaxResponse == "FALSE"){
					$("#pageLoder").hide();
					$("#getAccessMsgH").html(data.cIplaUserApi.msg).addClass("btn-danger").css('display','block');
				 }else if(data.ajaxResponse == "UserNotExist"){
					$("#pageLoder").hide();
					$("#getAccessMsgH").html("User does not exist.").addClass("btn-danger").css('display','block');
				 }else if(data.ajaxResponse == "Exception"){
					$("#pageLoder").hide();
					$("#getAccessMsgH").html("User does not exist.").addClass("btn-danger").css('display','block');
				 }
			}
			//return false;
		});
		 e.stopImmediatePropagation();
		return false;
	} else {
		return false;
	}
	
});
function showRating() {
	setInterval(function() {
		$(".starRating").each(function() {
			var rating = $(this).data('rating');
			var star = '';
			for (var i = 1; i <= 5; i++) {
				if (i <= rating) {
					star += ' <i class="fa fa-star active"></i> ';
				} else {
					star += ' <i class="fa fa-star-o active"></i> ';
				}
			}
			$(this).html(star);
		});
	}, 500);
}

