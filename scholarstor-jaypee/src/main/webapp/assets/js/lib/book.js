var code;
$(document).ready(function() {
	$(".downloadChapterModal").click(function() {
		var chapter_number = $(this).data("chapter_number");
		var chapter_id = $(this).data("chapter_id");
		var chapterName = $(this).data("chapter_filename");
		$("#chapter_number").val(chapter_number);
		$("#chapter_id").val(chapter_id);
		$("#chapter_fileName").val(chapterName);
		/*$("#captchaDiv #senderCaptchaError").css('display','none');*/
		$("#senderCaptchaError").css('display','none');
		$("#captchavalue").val("");
		createCaptcha();
		$("#downloadChapterModal").modal("toggle");
		//$('#downloadChapter').prop('disabled',false);
		/*$('#senderCaptchaError').hide();
		$('#downloadChapter').prop('disabled',false);*/
	});

	$("body").on("click", "#downloadChapter", function() {
			validateCaptcha();
	});
	$("body").keypress(function (e) {
		var key = e.which;
		if (key == 13) // the enter key code
		{
			validateCaptcha();
		}
	});

	/*Submit Review Details in BookList*/
	$("#submitReview").click(function(event) {
		var error = 0;

		if ($("#reviewerName").val() == "") {
			$("#nameError").html("Name is required").css('color', 'red');
			$("#nameError").css('display', 'block');
			error = 1;
			$('#reviewerName').css('border', '1px solid red');
		} else {
			$('#reviewerName').css('border', '1px solid #CCCCCC');
			$("#nameError").css('display', 'none');
		}

		if ($("#reviewerEmail").val() == '') {
			$("#emailIdError").html('Email is required').css('color', 'red');
			$('#reviewerEmail').attr('style', 'border: 1px solid red;');
			error = 1;
		} else {
			if (!isValidEmailAddress($("#reviewerEmail").val())) {
				$("#emailIdError").html("Please enter valid email address").css('color', 'red');
				$('#reviewerEmail').css('border', '1px solid red');
				error = 1;
			} else {
				$('#reviewerEmail').css('border', '1px solid #CCCCCC');
				$("#emailIdError").html('');
			}
		}
		if ($('[name="inlineRadioOptions"]:checked').length == 0) {
			$("#ratingError").html("Rating is required").css('color', 'red');
			error = 1;
		} else {
			$("#ratingError").html('');
		}

		if (error == 0) {
			//$("#submitReview").css('disabled', 'disabled');
			var formData = $("#reviewForm").serialize(); //get all data from form
			var reviewerName = $("#reviewerName").val();
			var reviewerEmail = $("#reviewerEmail").val();
			var reviewerStar = $("input[name='inlineRadioOptions']:checked").val();
			var reviewStatus = 'Pending';
			var reviewerFeedback = $("#reviewerFeedback").val();
			var bookId = $("#bookId").val();
			var review_page = 'Book';
		/*	$("#submitReview").prop('disabled', true);*/
			  $("#pageLoder").show();
			$.ajax({ type : "POST", url : "/saveSubmitUserReview?reviewerName=" + reviewerName + "&reviewerEmail=" + reviewerEmail + "&reviewerFeedback=" + reviewerFeedback + "&reviewerStar=" + reviewerStar + "&review_page=" + review_page + "&reviewStatus=" + reviewStatus + "&bookId=" + bookId, cache : false, data : formData, success : function(data) {
				console.log(data);
				console.log(data.ajaxResponse);
				if (data.ajaxResponse == "successfull") {
					 $("#pageLoder").hide();
				/*	$("#submitReview").prop('disabled', false);*/
					$("body").find("#revMsg").html("" + data + "").css('opacity','1');
					$("#reviewForm")[0].reset();
					$("#submitReviewDiv").css('display', 'block');
					$("#revMsg").html('Your review Submitted successufully.').addClass("btn-success").css('display', 'block');
				} else {
					$("#revBtn").removeAttr('disabled');
					$("#revMsg").html('Please try again!!!').addClass("btn-danger").css('display', 'block');
				}
			}
		});
			window.setTimeout(function() {
				$("body").find("#revMsg").fadeTo(500, 0).slideUp(500, function(){
					$("body").find("#revMsg").hide()
				});
			}, 3000);
		} else {
			return false;
		}
	});

	/*Pagination Code For Rating Review */
	$("body").on("click", ".page-item", function() {

		var items = $("#pageSize").val();
		var startCount = $("#startCount").val();
		var bookId = $("#bookId").val();
		var pageNum = $(this).attr('value');
		var reviewType = 'Book';
		var subURL = "/fetchBookReviewRatingBrowse?items=" + items + "&startCount=" + startCount + "&page=" + pageNum + "&reviewType=" + reviewType + "&bookId=" + bookId;
		console.log(subURL);
		$("#mainContentBlock").hide();
		$("#showResult").load(subURL + '#content');
		$('html, body').animate({ scrollTop : $("#customerReviewMain").offset().top }, 1000);
		showRating();
	});
	
	createCaptcha();
	showRating();
});
function openModel(){
	$(".downloadChapterModal").click(function() {
		var chapter_number = $(this).data("chapter_number");
		var chapter_id = $(this).data("chapter_id");
		var chapterName = $(this).data("chapter_filename");
		$("#chapter_number").val(chapter_number);
		$("#chapter_id").val(chapter_id);
		$("#chapter_fileName").val(chapterName);
		$("#senderCaptchaError").css('display','none');
		$("#captchavalue").val("");
		createCaptcha();
		$("#downloadChapterModal").modal("toggle");
});

}
//****************************Download  Chapter Pdf File **************
/*function createCaptcha() {
	var imgElement = '<img id="itemPreview" src="/simpleCaptcha.servlet"/>';
	document.getElementById("captcha").innerHTML=imgElement;
}*/
function createCaptcha() {
	document.getElementById('captcha').innerHTML = "";
	var charsArray = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ@!#$%&*";
	console.log(charsArray.length);
	var lengthOtp = 6;
	var captcha = [];
	for (var i = 0; i < lengthOtp; i++) {
		var index = Math.floor(Math.random() * charsArray.length + 1);
		if (captcha.indexOf(charsArray[index]) == -1)
			captcha.push(charsArray[index]);
		else
			i--;
	}
	var canv = document.createElement("canvas");
	canv.id = "captcha";
	canv.width = 200;
	canv.height = 30;
	var ctx = canv.getContext("2d");
	ctx.font = "25px Georgia";
	ctx.strokeText(captcha.join(""), 0, 22);
	code = captcha.join("");
	document.getElementById("captcha").appendChild(canv);
}
function validateCaptcha() {
	event.preventDefault();
	$("#pageLoder").show();
		$("#senderCaptchaError").css('display', 'none');
		var chapterNo = $("#chapter_number").val();
		var chapterId = $("#chapter_id").val();
		var captchaValue = $("#captchavalue").val();
		var chapterFileName = $("#chapter_fileName").val();
		var bookISBN = $("#isbn").val();	
		// SCHOLARSTOR-1357
		if (document.getElementById("captchavalue").value == code) {
		$.ajax({ type : "POST", 
				url : '/validateCaptcha', 
				data : { 
					captchaValue:captchaValue,
					isbn:bookISBN,
					chapterId:chapterId,
			}, 
			cache : false, 
			success : function(response) {
				console.log(response);
				console.log("Response...." + response.ajaxResponse);
			if(response.ajaxResponse == "PdfNoExist"){
					$("#pageLoder").hide();
					$('#senderCaptchaError').css('display','block');
					$('#senderCaptchaError').text("Currently PDF of this chapter doesn't exist.");
					$("#captchavalue").val("");
					createCaptcha();
				}else if (response.ajaxResponse == "dLimitNoExist") {//SCHOLARSTOR-1195
					$("#pageLoder").hide();
					$('#senderCaptchaError').css('display','block');
					$('#senderCaptchaError').text("You are not authorize to download.");
					$("#captchavalue").val("");
					createCaptcha();
				}else if (response.ajaxResponse == "success") {
				$("#pageLoder").hide();
				$(".bkpdfclose").click();
				//$('#downloadChapter').prop('disabled',true);
				$("#captchavalue").val("");
				window.location = "/downloadChapterPdfWithName?chapterId=" + chapterId + "&chapterFileName=" + bookISBN + "_" + chapterFileName+"&captchaValue="+captchaValue;
			}else if(response.ajaxResponse == "DailyFail"){
				$("#pageLoder").hide();
				$('#senderCaptchaError').css('display','block');
				$('#senderCaptchaError').text("Daily download limit Exceed.");
				$("#captchavalue").val("");
				createCaptcha();
			} else if(response.ajaxResponse == "WeeklyFail"){
				$("#pageLoder").hide();
				$('#senderCaptchaError').css('display','block');
				$('#senderCaptchaError').text("Weekly download limit Exceed.");
				$("#captchavalue").val("");
				createCaptcha();
			} else if(response.ajaxResponse == "MonthlyFail"){
				$("#pageLoder").hide();
				$('#senderCaptchaError').css('display','block');
				$('#senderCaptchaError').text("Monthly download limit Exceed.");
				$("#captchavalue").val("");
				createCaptcha();
			}else if(response.ajaxResponse == "YearlyFail"){
				$('#senderCaptchaError').css('display','block');
				$('#senderCaptchaError').text("Yearly download limit Exceed.");
				$("#captchavalue").val("");
				createCaptcha();
				$("#pageLoder").hide();
			} else if(response.ajaxResponse == "fail"){
				$('#senderCaptchaError').css('display','block');
				$('#senderCaptchaError').text("Invalid Captcha. Try Again");
				$("#captchavalue").val("");
				createCaptcha();
				$("#pageLoder").hide();	
			} else {
				//alert("Some Error ,Please Contect to Dev Team.");
				$('#senderCaptchaError').css('display','block');
				$('#senderCaptchaError').text("Some error occurred. Please try again.");
				$("#captchavalue").val("");
				createCaptcha();
				$("#pageLoder").hide();
			}
		},
        error: function(XMLHttpRequest, textStatus, errorThrown) { 
            console.log("Status: " + textStatus);
            console.log("Error: " + errorThrown); 
        }   
		});
// SCHOLARSTOR-1357
		}
else {
	$('#senderCaptchaError').css('display','block');
	$('#senderCaptchaError').text("Invalid Captcha. try Again");
	$("#captchavalue").val("");
	createCaptcha();
	$("#pageLoder").hide();	
}
}
function refreshCaptcha() {
$("#downloadChapterModal").hide();
$("#captchavalue").val("");
$("#senderCaptchaError").empty();
$("#downloadChapterModal").show();
createCaptcha();

}
$(".referFriendModal").click(function() {
	$('#referFriendForm input').css("border", "");
	$("#senderNameError").html('');
	$("#senderEmailError").html('');
	$("#recipientNameError").html('');
	$("#recipientEmailError").html('');
	$("#subjectError").html('');
	$("#messageError").html('');
	$("#referBtnDiv").css('display', 'block');
	$("#referMsg").css('display', 'none');
	$('#referFriendModal').on('hidden.bs.modal', function () {
		$(this).find('form').trigger('reset');
	})
	$("#referFriendModal").modal("toggle");
});

$(".recommendModal").click(function() {
	$('#recommendForm input').css("border", "");  
	$("#recReasonError").html('');
	$("#libNameError").html('');
	$("#libEmailError").html('');
	$("#recipientNameError").html('');
	$("#pNameError").html('');
	$("#pEmailError").html('');
	$("#recBtnDiv").css('display', 'block');
	$("#recMsg").css('display', 'none');
	$('#recommendModal').on('hidden.bs.modal', function () {
		$(this).find('form').trigger('reset');
	})                                     
	$("#recommendModal").modal("toggle");
});

$("#referBtn").click(function() {
	var error = 0;

	if ($("#senderName").val() == "") {
		$("#senderNameError").html("A sender name is required").css('color', 'red');
		error = 1;
		$('#senderName').css('border', '1px solid red');
	} else {
		$('#senderName').css('border', '1px solid #CCCCCC');
		$("#senderNameError").css('display', 'none');
	}

	if ($("#senderEmail").val() == '') {
		$("#senderEmailError").html('A sender email is required').css('color', 'red');
		$('#senderEmail').attr('style', 'border: 1px solid red;');
		error = 1;
	} else {
		if (!isValidEmailAddress($("#senderEmail").val())) {
			$("#senderEmailError").html("Please enter valid email address").css('color', 'red');
			$('#senderEmail').css('border', '1px solid red');
			error = 1;
		} else {
			$('#senderEmail').css('border', '1px solid #CCCCCC');
			$("#senderEmailError").html('');
		}
	}

	if ($("#recipientName").val() == "") {
		$("#recipientNameError").html("A recipient name is required").css('color', 'red');
		error = 1;
		$('#recipientName').css('border', '1px solid red');
	} else {
		$('#recipientName').css('border', '1px solid #CCCCCC');
		$("#recipientNameError").css('display', 'none');
	}

	if ($("#recipientEmail").val() == '') {
		$("#recipientEmailError").html('A recipient email is required').css('color', 'red');
		$('#recipientEmail').attr('style', 'border: 1px solid red;');
		error = 1;
	} else {
		if (!isValidEmailAddress($("#recipientEmail").val())) {
			$("#recipientEmailError").html("Please enter valid email address").css('color', 'red');
			$('#recipientEmail').css('border', '1px solid red');
			error = 1;
		} else {
			$('#recipientEmail').css('border', '1px solid #CCCCCC');
			$("#recipientEmailError").html('');
		}
	}

	if ($("#subject").val() == "") {
		$("#subjectError").html("A subject is required").css('color', 'red');
		error = 1;
		$('#subject').css('border', '1px solid red');
	} else {
		$('#subject').css('border', '1px solid #CCCCCC');
		$("#subjectError").css('display', 'none');
	}

	if ($("#message").val() == "") {
		$("#messageError").html("A message name is required").css('color', 'red');
		error = 1;
		$('#message').css('border', '1px solid red');
	} else {
		$('#message').css('border', '1px solid #CCCCCC');
		$("#messageError").css('display', 'none');
	}

	if (error == 0) {
		$("#referBtn").css('disabled', 'disabled');
		var formData = $("#referFriendForm").serialize(); //get all data from form
		 $("#pageLoder").show();
		$.ajax({ type : "POST", url : "/referToFriend", cache : false, data : formData, success : function(data) {
			if (data.ajaxResponse == "successfull") {
				 $("#pageLoder").hide();
				$("#referFriendForm")[0].reset();
				$("#referBtnDiv").css('display', 'none');
				$("#referMsg").html('Mail Sent').addClass("btn-success").css('display', 'block');
			} else {
				$("#referBtn").removeAttr('disabled');
				$("#referMsg").html('Please try again!!!').addClass("btn-danger").css('display', 'block');
			}
		} });
	} else {
		return false;
	}
});

$("#recBtn").click(function() {
	var error = 0;

	if ($("#recReason").val() == "") {
		$("#recReasonError").html("A reason is required").css('color', 'red');
		error = 1;
		$('#recReason').css('border', '1px solid red');
	} else if ($("#recReason").val().length > 1000) {
		$("#recReasonError").html("Max. 1000 characters allowed").css('color', 'red');
		error = 1;
		$('#recReason').css('border', '1px solid red');
	}

	else {
		$('#recReason').css('border', '1px solid #CCCCCC');
		$("#recReasonError").css('display', 'none');
	}

	if ($("#libName").val() == "") {
		$("#libNameError").html("A librarian name is required").css('color', 'red');
		error = 1;
		$('#libName').css('border', '1px solid red');
	} else {
		$('#libName').css('border', '1px solid #CCCCCC');
		$("#libNameError").css('display', 'none');
	}

	if ($("#libEmail").val() == '') {
		$("#libEmailError").html('A librarian email is required').css('color', 'red');
		$('#libEmail').attr('style', 'border: 1px solid red;');
		error = 1;
	} else {
		if (!isValidEmailAddress($("#libEmail").val())) {
			$("#libEmailError").html("Please enter valid email address").css('color', 'red');
			$('#libEmail').css('border', '1px solid red');
			error = 1;
		} else {
			$('#libEmail').css('border', '1px solid #CCCCCC');
			$("#libEmailError").html('');
		}
	}

	if ($("#pName").val() == "") {
		$("#pNameError").html("A name is required").css('color', 'red');
		error = 1;
		$('#pName').css('border', '1px solid red');
	} else {
		$('#pName').css('border', '1px solid #CCCCCC');
		$("#pNameError").css('display', 'none');
	}

	if ($("#pEmail").val() == '') {
		$("#pEmailError").html('An email is required').css('color', 'red');
		$('#pEmail').attr('style', 'border: 1px solid red;');
		error = 1;
	} else {
		if (!isValidEmailAddress($("#pEmail").val())) {
			$("#pEmailError").html("Please enter valid email address").css('color', 'red');
			$('#pEmail').css('border', '1px solid red');
			error = 1;
		} else {
			$('#pEmail').css('border', '1px solid #CCCCCC');
			$("#pEmailError").html('');
		}
	}

	if (error == 0) {
		$("#recBtn").css('disabled', 'disabled');
		var formData = $("#recommendForm").serialize(); //get all data from form
		 $("#pageLoder").show();
		$.ajax({ type : "POST", url : "/recommendToLibrarian", cache : false, data : formData, success : function(data) {
			if (data.ajaxResponse == "successfull") {
				 $("#pageLoder").hide();
				$("#recommendForm")[0].reset();
				$("#recBtnDiv").css('display', 'none');
				$("#recMsg").html('Mail Sent').addClass("btn-success").css('display', 'block');
			} else {
				$("#recBtn").removeAttr('disabled');
				$("#recMsg").html('Please try again!!!').addClass("btn-danger").css('display', 'block');
			}
		} });
	} else {
		return false;
	}
});

$("#sectionIdList").on('change', function() {

	var selectionId = $(this).val();
	var bookId = $("#bookId").val();
	var bookIsbn = $("#bookIsbn").val();
	var vlmId = document.getElementById("bookVolumeId");
	var volumeId = '';
	if (vlmId != null) {
		volumeId = vlmId.options[vlmId.selectedIndex].value;
	}
	var subURL = '';
	var isCiplaUser=$("#isCiplaUser").val();
	if (selectionId != 0) {
	
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
	  subURL = '/ciplaBooksFetchChapterDetails?bookId=' + bookId + '&selectionId=' + selectionId + '&isbn=' + bookIsbn;
		}
		else
		{
		subURL = '/fetchChapterDetails?bookId=' + bookId + '&selectionId=' + selectionId + '&isbn=' + bookIsbn;
		}
	} else if (selectionId == 0 && vlmId == null) {
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
	  subURL = '/ciplaBooksFetchChapters?bookId=' + bookId + '&isbn=' + bookIsbn;
		}
		else
		{
		subURL = '/fetchChapters?bookId=' + bookId + '&isbn=' + bookIsbn;
		}
	} else {
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
		subURL = '/ciplaBooksFetchChapterByVolumeId?volumeId=' + volumeId + '&bookId=' + bookId + '&isbn=' + bookIsbn;
		}
		else{
			subURL = '/fetchChapterByVolumeId?volumeId=' + volumeId + '&bookId=' + bookId + '&isbn=' + bookIsbn;	
		}
	}
	$("#chapterMainDiv").hide();
	$("#chapterAjaxDiv").load(subURL + ' .chapterContent', function( response, status) {
		if ( status == "success" ) {
			$('[data-toggle="tooltip"]').tooltip();
		}else{
		//$("#pageLoder").hide();
		}
	});
});

function getSectionBYVolumeId(obj) {
	$("#pageLoder").show();
	var volumeId = obj;
	var bookId = $("#bookId").val();
	var contentType = $("#contentType").val();
	var isCipla = $("#isCiplaUser").val();
	if(isCipla!=null && "Y"==isCipla )
	{
	var subURL = '/ciplaBooksFetchSection?volumeId='+ volumeId + '&bookId=' + bookId + '&contentType=' + contentType;
	}
	else{
     var subURL = '/fetchSection?volumeId='+ volumeId + '&bookId=' + bookId + '&contentType=' + contentType;
     }
	$("#sectionMainDiv").hide();
	$("#sectionAjaxDiv").load(subURL + ' .sectionContentDiv', function( response, status) {
				if ( status == "success" ) {
				$("#pageLoder").hide();
				}else{
				//$("#pageLoder").hide();
				}
			});
}

function getChaptersVolumeId(obj) {
	var volumeId = obj;
	var bookId = $("#bookId").val();
	var isCipla=$("#isCiplaUser").val();
	var bookIsbn = $("#bookIsbn").val();
	if(isCipla!=null && "Y"==isCipla )
	{
	var subURL = '/ciplaBooksFetchChapterByVolumeId?volumeId='+ volumeId + '&bookId=' + bookId + '&isbn=' + bookIsbn;
	}
	else{
    var subURL = '/fetchChapterByVolumeId?volumeId='+ volumeId + '&bookId=' + bookId + '&isbn=' + bookIsbn;
     }
	$("#chapterMainDiv").hide();
	$("#chapterAjaxDiv").load(subURL + ' .chapterContent', function( response, status) {
		if ( status == "success" ) {
			$('[data-toggle="tooltip"]').tooltip();
		}else{
		//$("#pageLoder").hide();
		}
	});
}

$(".bkpdfclose").click(function() {
	$("#captchavalue").val("");
	createCaptcha();
});

function getChapterList(obj) {
	$("#pageLoder").show();
	var selectionId = obj;
	var bookId = $("#bookId").val();
	var isCiplaUser=$("#isCiplaUser").val();
	var bookIsbn = $("#bookIsbn").val();
	var vlmId = document.getElementById("bookVolumeId");
	if (vlmId != null) {
		volumeId = vlmId.options[vlmId.selectedIndex].value;
	}
	var subURL = '';
	if (selectionId != 0) {
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
		var subURL = '/ciplaBooksFetchChapterDetails?bookId='+ bookId +'&selectionId='+ selectionId + '&isbn=' + bookIsbn;
		}
		else{
			var subURL = '/fetchChapterDetails?bookId='+ bookId +'&selectionId='+ selectionId + '&isbn=' + bookIsbn;
			}
	}
	else if (selectionId == 0 && vlmId == null) {
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
	  subURL = '/ciplaBooksFetchChapters?bookId=' + bookId + '&isbn=' + bookIsbn;
		}
		else
		{
		subURL = '/fetchChapters?bookId=' + bookId + '&isbn=' + bookIsbn;
		}
	}
	else{
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
		var subURL = '/ciplaBooksFetchChapterByVolumeId?volumeId='+ volumeId + '&bookId=' + bookId + '&isbn=' + bookIsbn;

		}
		else{
        var subURL = '/fetchChapterByVolumeId?volumeId='+ volumeId + '&bookId=' + bookId + '&isbn=' + bookIsbn;
        }
	  }
	 $("#chapterMainDiv").hide();
	 $("#chapterAjaxDiv").load(subURL + ' .chapterContent', function( response, status) {
			if ( status == "success" ) {
				$("#pageLoder").hide();
				$('[data-toggle="tooltip"]').tooltip();
			}else{
			//$("#pageLoder").hide();
			}
		});
}


$("body").on("click", ".addToFav", function() {
	var bookId = $("#bookId").val();
	var isCiplaUser=$("#isCiplaUser").val();
	$("#pageLoder").show();
	$.ajax({ type : "POST", url : '/addBookToFavourite?favTypeId=' + bookId + '&favType=Book', cache : false, success : function(data) {
		if (data.ajaxResponse == "successfull") {
			$("#pageLoder").hide();
			$("#bid" + bookId).html('Show in favourites');
			$("#bid" + bookId).toggleClass('addToFav toFav');
			if(isCiplaUser!= null && "Y"==isCiplaUser ){
				$("#bid" + bookId).attr('href', '/ciplaUserAccount/favourites');
			}else{
			$("#bid" + bookId).attr('href', '/myAccount/favourites');
			}
		} else {
			$("#bid" + bookId).html('ADD TO FAVOURITES');
		}
	} });
});

$("#bookVolumeId").on('change', function() {
	var volumeId = $(this).val();
	var bookId = $("#bookId").val();
	var isCipla=$("#isCiplaUser").val();
	var bookIsbn = $("#bookIsbn").val();
	if(isCipla!=null && "Y"==isCipla )
	{
	var subURL = '/ciplaVideoAtlasFetchVideosByBookAndVolumeId?bookId=' + bookId + '&volumeId=' + volumeId + '&isbn=' + bookIsbn;
	}else{
	var subURL = '/fetchVideosByBookAndVolumeId?bookId=' + bookId + '&volumeId=' + volumeId + '&isbn=' + bookIsbn;
	}
	$("#videoMainDiv").hide();
	$("#videoAjaxDiv").load(subURL + ' .videoContentDiv');
	setTimeout(function(){
		$('[data-toggle="tooltip"]').tooltip();
		var videoAvailable = $('body').find('.video_available').val();
		if(videoAvailable == undefined){
			$("body").find(".videos-tab").hide();
			$("body").find(".chapter-tab").click();
		}else{
			$("body").find(".videos-tab").show();
			$("body").find(".videos-tab").css("display","inline-block");
			//$("body").find(".videos-tab").click();
		}
	},1000);
	
});

function getVideoList(obj) {
	$("#pageLoder").show();
	var sectionId = obj;
	var bookId = $("#bookId").val();
	var isCipla=$("#isCiplaUser").val();
	var bookIsbn = $("#bookIsbn").val();
	var vlmId = document.getElementById("bookVolumeId");
	if (vlmId != null) {
		volumeId = vlmId.options[vlmId.selectedIndex].value;
	}
	var subURL = '';
	if (sectionId != 0) {
		if(isCipla!=null && "Y"==isCipla )
		{
		var subURL = '/ciplaVideoAtlasFetchVideosBySectionId?bookId='+ bookId +'&sectionId='+ sectionId + '&isbn=' + bookIsbn; 
		}else{
		
		subURL = '/fetchVideosBySectionId?bookId=' + bookId + '&sectionId=' + sectionId + '&isbn=' + bookIsbn;
	}
	}
	else if(sectionId == 0 && vlmId == null  ){
		if(isCipla!=null && "Y"==isCipla )
		{
		var subURL = '/CiplaVideoAtlasFetchLatestVideoByBookId?bookId='+ bookId + '&isbn=' + bookIsbn;
		}else{
		subURL = '/fetchLatestVideoByBookId?bookId=' + bookId + '&isbn=' + bookIsbn;
	}
	}
	else {
		if(isCipla!=null && "Y"==isCipla )
		{
		var subURL = '/ciplaVideoAtlasFetchVideosByBookAndVolumeId?bookId='+ bookId +'&volumeId='+ volumeId + '&isbn=' + bookIsbn ;
		}else{
		subURL = '/fetchVideosByBookAndVolumeId?bookId=' + bookId + '&volumeId=' + volumeId + '&isbn=' + bookIsbn;
		}
	}
	$("#videoMainDiv").hide();
	$("#videoAjaxDiv").load(subURL + ' .videoContentDiv', function( response, status) {
			if ( status == "success" ) {
				$("#pageLoder").hide();
				var videoAvailable = $('body').find('.video_available').val();
				if(videoAvailable == undefined){
					$("body").find(".videos-tab").hide();
					$("body").find(".chapter-tab").click();
				}else{
					$("body").find(".videos-tab").show();
					$("body").find(".videos-tab").css("display","inline-block");
					//$("body").find(".videos-tab").click();
				}
			}else{
			//$("#pageLoder").hide();
			}
		});
	/*setTimeout(function(){
		var videoAvailable = $('body').find('.video_available').val();
		if(videoAvailable == undefined){
			$("body").find(".videos-tab").hide();
			$("body").find(".chapter-tab").click();
		}else{
			$("body").find(".videos-tab").show();
			$("body").find(".videos-tab").css("display","inline-block");
			//$("body").find(".videos-tab").click();
		}
	},1000);*/
}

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
