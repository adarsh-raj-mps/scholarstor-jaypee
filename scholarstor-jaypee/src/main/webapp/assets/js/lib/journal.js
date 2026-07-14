var code;

$(document).ready(function() {
	$("body").on("click",".downloadarticleModal",function() {
		var journal_code = $(this).data("journal_code");
		var article_id = $(this).data("article_id");
		var article_volume = $(this).data("volume_no");
		var article_issueNo = $(this).data("issue_no");
		var article_doi = $(this).data("article_doi");
		$("#article_number").val(article_issueNo);
		$("#article_id").val(article_id);
		$("#article_volume").val(article_volume);
		$("#article_doi").val(article_doi);
		$("#journal_code").val(journal_code);
		/*$("#captchaDiv #senderCaptchaError").css('display','none');*/
		$("#senderCaptchaError").css('display','none');
		$("#captchavalue").val("");
		createCaptcha();
		$("#downloadarticleModal").modal("toggle");
		//$('#downloadChapter').prop('disabled',false);
		/*$('#senderCaptchaError').hide();
		$('#downloadChapter').prop('disabled',false);*/
	});
	
	$("body").on("click", "#getAcessModalId", function() {
	$('#getAcessModal').on('hidden.bs.modal', function (e) {
	  $("#loginForm")[0].reset();	
	  $('#username').css('border', '1px solid #CCCC');
	  $("#usernameError").css('display', 'block');
	  $('#password').css('border', '1px solid #CCCC');
	  $("#passwordError").css('display', 'block');
	  $("#passwordError").html('');
	  $("#usernameError").html('');
	  $('#getAccessMsg').css('display', 'none');
	});
});

	$("body").on("click", "#downloadArticle", function() {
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
		var article_number = $("#article_number").val();
		var article_id = $("#article_id").val();
		var article_volume = $("#article_volume").val();
		var article_doi = $("#article_doi").val();
		var journal_code = $("#journal_code").val();
		var captchaValue = $("#captchavalue").val();
		if (document.getElementById("captchavalue").value == code) {
		$.ajax({ type : "POST", 
				url : '/validateCaptcha', 
				data : { 
					captchaValue:captchaValue,
					isbn:article_id,
					articleDoi:article_doi,
			}, 
			cache : false, 
			success : function(response) {
				console.log(response);
				console.log("Response...." + response.ajaxResponse);
			if(response.ajaxResponse == "PdfNoExist"){
					$("#pageLoder").hide();
					$('#senderCaptchaError').css('display','block');
					$('#senderCaptchaError').text("Currently PDF of this Article doesn't exist.");
					$("#captchavalue").val("");
					createCaptcha();
				}else if (response.ajaxResponse == "success") {
				$("#pageLoder").hide();
				$(".bkpdfclose").click();
				//$('#downloadChapter').prop('disabled',true);
				$("#captchavalue").val("");
				window.location = "/downloadChapterPdfWithName?articleDoi=" + article_doi + "&chapterFileName=" + article_doi +"&captchaValue="+captchaValue;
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
			window.location = "/downloadChapterPdfWithName?articleDoi=" + articleDoi + "&chapterFileName=" +journal_code + "_" + articleDoi+"&captchaValue="+captchaValue;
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
			}else{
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
}else {
	$('#senderCaptchaError').css('display','block');
	$('#senderCaptchaError').text("Invalid Captcha. try Again");
	$("#captchavalue").val("");
	createCaptcha();
	$("#pageLoder").hide();	
}
}
function refreshCaptcha() {
	$("#captchavalue").val("");
	$("#senderCaptchaError").empty();
	createCaptcha();
}


function getIssueBYVolumeId(obj) {
	
	var volumeId = obj;
	var journalId = $("#journalId").val();
	var isCipla = $("#isCiplaUser").val();
	var jCode = $("#jcode").val();
	var subURL = '/fetchIssueByJournalIdAndVolumeId?journalId=' + journalId + '&volumeId=' + volumeId + '&jCode=' + jCode;
	
	$("#issueMainDiv").hide();
	$("#issueChangeMainDiv").load(subURL + ' .issueContentDiv');
}

function getArticleBYVolumeId(obj) {
	var volumeId = obj;
	var journalId = $("#journalId").val();
	var isCipla = $("#isCiplaUser").val();
	var jCode = $("#jcode").val();
	var subURL = '/fetchArticleByJournalIdAndVolumeId?journalId=' + journalId + '&volumeId=' + volumeId + '&jCode=' + jCode;
	
	$("#articleMainDiv").hide();
	$("#articleAjaxDiv").load(subURL + ' .articleContentDiv');
}

function getVideoBYVolumeId(obj) {
	//$("#pageLoder").show();
	var volumeId = obj;
	var journalId = $("#journalId").val();
	var isCipla = $("#isCiplaUser").val();
	var jCode = $("#jcode").val();
	var subURL = '/fetchVideoByJournalIdAndVolumeId?journalId=' + journalId + '&volumeId=' + volumeId + '&jCode=' + jCode;
	
	$("#videoMainDiv").hide();
	$("#videoAjaxDiv").load(subURL + ' .videoContentDiv', function( response, status) {
				if ( status == "success" ) {
				var videoAvailable = $('body').find('.video_available').val();
					if(videoAvailable == undefined){
						$("body").find(".videos-tab").hide();
						$("body").find(".article-tab").click();
					}else{
						$("body").find(".videos-tab").show();
						$("body").find(".videos-tab").css("display","inline-block");
						//$("body").find(".videos-tab").click();
					}
				//$("#pageLoder").hide();
				}else{
					console.log('getVideoBYVolumeId fail ************* ');
				//$("#pageLoder").hide();
				}
			});
}	

function getArticleByIssueId(obj) {
	var IssueId = obj;
	var journalId = $("#journalId").val();
	var isCipla = $("#isCiplaUser").val();
	var jCode = $("#jcode").val();
	var volId = document.getElementById("journalVolumeId");
	var volumeId = '';
	if (volId != null) {
		volumeId = volId.options[volId.selectedIndex].value;
	}
	var subURL = '/fetchArticleByIssueNumber?journalId=' + journalId + '&volumeId=' + volumeId + '&IssueId=' + IssueId+ '&jCode=' + jCode;
	$("#articleMainDiv").hide();
	
	$("#articleAjaxDiv").load(subURL + ' .articleContentDiv', function( response, status) {
		if ( status == "success" ) {
			$('[data-toggle="tooltip"]').tooltip();
		}else{
		console.log('getArticleByIssueId result Fail *******************');
		}
	});
}

function getVideoByIssueId(obj) {
	var IssueId = obj;
	var journalId = $("#journalId").val();
	var isCipla = $("#isCiplaUser").val();
	var jCode = $("#jcode").val();
	var volId = document.getElementById("journalVolumeId");
	var volumeId = '';
	if (volId != null) {
		volumeId = volId.options[volId.selectedIndex].value;
	}
	var subURL = '/fetchVideoByIssueNumber?journalId=' + journalId + '&volumeId=' + volumeId + '&IssueId=' + IssueId+ '&jCode=' + jCode;
	
	$("#videoMainDiv").hide();
	$("#videoAjaxDiv").load(subURL + ' .videoContentDiv', function( response, status) {
				if ( status == "success" ) {
				var videoAvailable = $('body').find('.video_available').val();
					if(videoAvailable == undefined){
						$("body").find(".videos-tab").hide();
						$("body").find(".article-tab").click();
					}else{
						$("body").find(".videos-tab").show();
						$("body").find(".videos-tab").css("display","inline-block");
						//$("body").find(".videos-tab").click();
					}
				}else{
				console.log('Status Fail***********************');
				}
			});
}	
function checkArticleAvailability(obj,jcode) {
	$("#pageLoder").show();
	var articleDoi = obj;
	var journalCode=jcode;
	console.log("Journal Code: "+journalCode);
	var subURL = '/checkArticleAvailability?articleDoi=' +articleDoi;
	 $.ajax({url: subURL, success: function(result){
		 $("#pageLoder").hide();
		 if(result.ajaxResponse == "found"){
			 window.open("/doi/"+journalCode+"/pdf/"+articleDoi,'_blank');
		 }
		else{
			$('#myModal').modal('show');
			$("#confirm").click(function(e){
				$('#myModal').modal('hide');
			});
		}
		}});
	//alert(articleDoi);
}