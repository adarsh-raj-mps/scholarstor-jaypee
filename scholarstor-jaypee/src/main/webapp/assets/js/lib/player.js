var myPlayer = videojs('myPlay');

myPlayer.ready(function() {
 /* var bufferedTimeRange = myPlayer.buffered();

  // number of different ranges of time have been buffered.
  // Usually 1
  var numberOfRanges = bufferedTimeRange.length;

  // Time in seconds when the first range starts.
  // Usually 0
  var firstRangeStart = bufferedTimeRange.start(0);

  // Time in seconds when the first range ends
  var firstRangeEnd = bufferedTimeRange.end(0);

  // Length in seconds of the first time range
  var firstRangeLength = firstRangeEnd - firstRangeStart;*/
});



$(".referFriendModal").click(function(){
	$("#referFriendModal").modal("toggle");
});

$(".recommendModal").click(function(){
	$("#recommendModal").modal("toggle");
});

$("#referBtn").click(function(){

	var error = 0;

	if($("#senderName").val() == ""){
		$("#senderNameError").html("A sender name is required").css('color', 'red');
		error = 1;
		$('#senderName').css('border', '1px solid red');
    }else{
		$('#senderName').css('border', '1px solid #CCCCCC');
		$("#senderNameError").css('display', 'none');
    }
	
	if($("#senderEmail").val() == ''){
		$("#senderEmailError").html('A sender email is required').css('color', 'red');
		$('#senderEmail').attr('style','border: 1px solid red;');
		error = 1;
	} else {
		if(!isValidEmailAddress($("#senderEmail").val())){
			$("#senderEmailError").html("Please enter valid email address").css('color', 'red');
			$('#senderEmail').css('border', '1px solid red');
			error = 1;
		}else{
			$('#senderEmail').css('border', '1px solid #CCCCCC');
			$("#senderEmailError").html('');
		}
	}
	
	if($("#recipientName").val() == ""){
		$("#recipientNameError").html("A recipient name is required").css('color', 'red');
		error = 1;
		$('#recipientName').css('border', '1px solid red');
    }else{
		$('#recipientName').css('border', '1px solid #CCCCCC');
		$("#recipientNameError").css('display', 'none');
    }
	
	if($("#recipientEmail").val() == ''){
		$("#recipientEmailError").html('A recipient email is required').css('color', 'red');
		$('#recipientEmail').attr('style','border: 1px solid red;');
		error = 1;
	} else {
		if(!isValidEmailAddress($("#recipientEmail").val())){
			$("#recipientEmailError").html("Please enter valid email address").css('color', 'red');
			$('#recipientEmail').css('border', '1px solid red');
			error = 1;
		}else{
			$('#recipientEmail').css('border', '1px solid #CCCCCC');
			$("#recipientEmailError").html('');
		}
	}
	
	if($("#subject").val() == ""){
		$("#subjectError").html("A subject is required").css('color', 'red');
		error = 1;
		$('#subject').css('border', '1px solid red');
    }else{
		$('#subject').css('border', '1px solid #CCCCCC');
		$("#subjectError").css('display', 'none');
    }
	
	if($("#message").val() == ""){
		$("#messageError").html("A message name is required").css('color', 'red');
		error = 1;
		$('#message').css('border', '1px solid red');
    }else{
		$('#message').css('border', '1px solid #CCCCCC');
		$("#messageError").css('display', 'none');
    }
	
	if(error == 0){
		$("#referBtn").css('disabled', 'disabled');
		var formData = $("#referFriendForm").serialize(); //get all data from form
		$.ajax({
			type: "POST",
			url: "/referToFriend",
			cache: false,
			data: formData,
			success: function(data){
				console.log(data);
				console.log(data.ajaxResponse);
				if(data.ajaxResponse == "successfull"){
					$("#referFriendForm")[0].reset();
					$("#referBtnDiv").css('display','none');
					$("#referMsg").html('Mail Sent').addClass("btn-success").css('display','block');
				 }else{
					$("#referBtn").removeAttr('disabled');
					$("#referMsg").html('Please try again!!!').addClass("btn-danger").css('display','block');
				 }
			}
		});
	} else {
		return false;
	}
});

$("#recBtn").click(function(){
	var error = 0;

	if($("#recReason").val() == ""){
		$("#recReasonError").html("A reason is required").css('color', 'red');
		error = 1;
		$('#recReason').css('border', '1px solid red');
    }else{
		$('#recReason').css('border', '1px solid #CCCCCC');
		$("#recReasonError").css('display', 'none');
    }
	
	if($("#libName").val() == ""){
		$("#libNameError").html("A librarian name is required").css('color', 'red');
		error = 1;
		$('#libName').css('border', '1px solid red');
    }else{
		$('#libName').css('border', '1px solid #CCCCCC');
		$("#libNameError").css('display', 'none');
    }
	
	if($("#libEmail").val() == ''){
		$("#libEmailError").html('A librarian email is required').css('color', 'red');
		$('#libEmail').attr('style','border: 1px solid red;');
		error = 1;
	} else {
		if(!isValidEmailAddress($("#libEmail").val())){
			$("#libEmailError").html("Please enter valid email address").css('color', 'red');
			$('#libEmail').css('border', '1px solid red');
			error = 1;
		}else{
			$('#libEmail').css('border', '1px solid #CCCCCC');
			$("#libEmailError").html('');
		}
	}
	
	if($("#pName").val() == ""){
		$("#pNameError").html("A name is required").css('color', 'red');
		error = 1;
		$('#pName').css('border', '1px solid red');
    }else{
		$('#pName').css('border', '1px solid #CCCCCC');
		$("#pNameError").css('display', 'none');
    }
	
	if($("#pEmail").val() == ''){
		$("#pEmailError").html('An email is required').css('color', 'red');
		$('#pEmail').attr('style','border: 1px solid red;');
		error = 1;
	} else {
		if(!isValidEmailAddress($("#pEmail").val())){
			$("#pEmailError").html("Please enter valid email address").css('color', 'red');
			$('#pEmail').css('border', '1px solid red');
			error = 1;
		}else{
			$('#pEmail').css('border', '1px solid #CCCCCC');
			$("#pEmailError").html('');
		}
	}
	
	if(error == 0){
		$("#recBtn").css('disabled', 'disabled');
		var formData = $("#recommendForm").serialize(); //get all data from form
		$.ajax({
			type: "POST",
			url: "/recommendToLibrarian",
			cache: false,
			data: formData,
			success: function(data){
				console.log(data);
				console.log(data.ajaxResponse);
				if(data.ajaxResponse == "successfull"){
					$("#recommendForm")[0].reset();
					$("#recBtnDiv").css('display','none');
					$("#recMsg").html('Mail Sent').addClass("btn-success").css('display','block');
				 }else{
					$("#recBtn").removeAttr('disabled');
					$("#recMsg").html('Please try again!!!').addClass("btn-danger").css('display','block');
				 }
			}
		});
	} else {
		return false;
	}
});
$(".frndclose").click(function(){
	window.location.reload();
});
$(".lbrrclose").click(function(){
	window.location.reload();
});