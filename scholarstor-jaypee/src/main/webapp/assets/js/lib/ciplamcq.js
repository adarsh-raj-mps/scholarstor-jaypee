var arr = [];
var arrs = [];
var arru = [];
var aarsk= [];
var commskandatt=[];
var allAns=[];
var allAttmp=[];
var attmph=[];
var allQues=[];
function showQuestion(seq){
	var divId = "questionDiv"+(seq);
	//console.log('divId-->'+divId);
	$(".questionDiv").each(function(){
		var idValue = $(this).attr('id');
		if(divId != idValue ) {
			$(this).css('display', 'none');
		} else {
			$(this).css('display', 'block');
		}
	});
}
function nextQuestion(seq){
	var answers = document.getElementsByName('answerRadio' + seq);
	var selectedAnswers = [];
	for(var i = 0; i < answers.length; i++){
		if(answers[i].checked){
			selectedAnswers.push(answers[i].id);
		}
	}
	
	var questionId = document.getElementById('questionId' + seq).value;
	var answerIds = [];
	if(!$.isEmptyObject(selectedAnswers)){
		for(var i = 0; i < selectedAnswers.length; i++){
			var answerNo = selectedAnswers[i].split("_")[1];
			var answerId = document.getElementById('answerId' + seq + '_' + answerNo).value;
			answerIds.push(answerId);
		}
	} 
	
	var updateElement = false;
	var elementToRemove;
	for(var j = 0; j < arr.length; j++){
		if(arr[j]["questionNo"] == seq) {
			elementToRemove = arr[j];
			updateElement = true;
			break;
		}
	}
	
	//console.log('seq...' + seq + ', updateElement...' + updateElement);
	if(updateElement) {
		//console.log('Element to remove...' + elementToRemove);
		arr.splice($.inArray(elementToRemove, arr),1);
	}
	var answerList = {questionNo:seq, questionId:questionId, myAnswer:answerIds};
	arr.push(answerList);
	totalSkippedQues(seq);// total skipped question Update
	totalUnattemptQues(seq);// total skipped question Update
	totalUnattemptedQuesCount(seq);// total unattempted question
	document.getElementById("questionDiv"+seq).style.display = "none";
	document.getElementById("questionDiv"+(seq + 1)).style.display = "block";
	showSkippedValue(seq);
	matchAllWithSkipped(arr,arrs,seq);
}

function previousQuestion(seq){
	var answers = document.getElementsByName('answerRadio' + seq);
	var selectedAnswers = [];
	for(var i = 0; i < answers.length; i++){
		if(answers[i].checked){
			selectedAnswers.push(answers[i].id);
		}
	}
	
	var questionId = document.getElementById('questionId' + seq).value;
	var answerIds = [];
	if(!$.isEmptyObject(selectedAnswers)){
		for(var i = 0; i < selectedAnswers.length; i++){
			var answerNo = selectedAnswers[i].split("_")[1];
			var answerId = document.getElementById('answerId' + seq + '_' + answerNo).value;
			answerIds.push(answerId);
		}
	} 
	
	var updateElement = false;
	var elementToRemove;
	for(var j = 0; j < arr.length; j++){
		if(arr[j]["questionNo"] == seq) {
			elementToRemove = arr[j];
			updateElement = true;
			break;
		}
	}
	
	//console.log('seq...' + seq + ', updateElement...' + updateElement);
	if(updateElement) {
		//console.log('Element to remove...' + elementToRemove);
		arr.splice($.inArray(elementToRemove, arr),1);
	}
	
	var answerList = {questionNo:seq, questionId:questionId, myAnswer:answerIds};
	arr.push(answerList);
	//console.log(arr);
	totalSkippedQues(seq);// total skipped question Update
	totalUnattemptQues(seq);// total skipped question Update
	totalUnattemptedQuesCount(seq);// total unattempted question
	showSkippedValue(seq);
	matchAllWithSkipped(arr,arrs,seq);
	document.getElementById("questionDiv"+seq).style.display = "none";
	document.getElementById("questionDiv"+(seq - 1)).style.display = "block";
	
}

function lastQuestion(seq, totalQuestions){
	timeOut();
}
// Added by Maheshwar Prasad
function totalSkippedQues(seq){
	var unattempted = 0;
	var attempted = 0;
	for(var k = 0; k < arr.length; k++){
		if($.isEmptyObject(arr[k]["myAnswer"])) {
			commskandatt.push(arr);
			unattempted++;
		} else {
			attempted++;
		}
	}
	//console.log("->>"+attempted);
	document.getElementById('nav-skipped-tab').innerHTML="Skipped <span class='badge badge-pill badge-danger'>"+unattempted+"</span>";
	
	totalSkippedList(seq);
}
function totalSkippedList(seq){
	var selectedAnswers1 = [];
	var selectedAnswers = [];
	var answers = document.getElementsByName('answerRadio' + seq);
	for(var i = 0; i < answers.length; i++){
		if(answers[i].checked){
			selectedAnswers.push(answers[i].id);
			for(var j = 0; j < arrs.length; j++){
				//console.log("arrs.length--->"+arrs.length+" : seq--->"+seq+"  : arrs[j][questionNo]--->"+arrs[j]["questionNo"]);
				if(arrs[j]["questionNo"] == seq) {
					var values= arrs[j];
					//console.log(values);
					arrs.splice(arrs.indexOf(values),1)
					break;
				}
			}
		}else{
			selectedAnswers1.push(answers[i].id);
			
		}
		if(selectedAnswers1.length==answers.length){
			var updateElement = false;
			var elementToRemove;
			for(var j = 0; j < arrs.length; j++){
				//console.log("arrs.length--->"+arrs.length+" : seq--->"+seq+"  : arrs[j][questionNo]--->"+arrs[j]["questionNo"]);
				if(arrs[j]["questionNo"] == seq) {
					elementToRemove = arrs[j];
					updateElement = true;
					break;
				}
			}
			if(updateElement) {
				//console.log(elementToRemove);
				//console.log(arrs);
				arrs.splice($.inArray(elementToRemove, arrs),1);
			}
			var allSkippedQuestionId = document.getElementById('questionId' + seq).value;
			var allSkippedList = {questionNo:seq, questionId:allSkippedQuestionId};
			arrs.push(allSkippedList);
			
		}
		
	}
	
}
function showSkippedValue(seq){
	$('#nav-skipped').empty();
	var skippedquestionms= [];
	for(var j = 0; j < arrs.length; j++){
	var divId = "questionDiv"+(arrs[j]["questionNo"]);
	var str = "<a href='javascript:;' onclick='showQuestion("+arrs[j]["questionNo"]+")' class='btn bg-red btn-xs1 custom' >"+arrs[j]["questionNo"]+"</a>";
	skippedquestionms.push(str);
	}
	 var html='';
	for (var skid = 0; skid < skippedquestionms.length; skid++) { 
	    html +=skippedquestionms[skid];
	}
	 $('#nav-skipped').append(html);
}

function totalUnattemptQues(seq){
	var allLeftQuestionArr = [];
	var tempSeq = seq;
	var totalQuestions = $('#numberOfQuestions').val();
	//console.log("Total Question: "+totalQuestions);
	for(var k = 1; k <= totalQuestions-seq; k++){
		tempSeq++;
		var allLeftQuestionId = document.getElementById('questionId' + tempSeq).value;
		var allLeftQuestionList = {questionNo:tempSeq, questionId:allLeftQuestionId};
		allLeftQuestionArr.push(allLeftQuestionList);
		arru.push(allLeftQuestionList);
	}
	showUnattemptValue(seq,allLeftQuestionArr);// Show all Unattempted Question List
}
function totalUnattemptedQuesCount(seq){
	var allLeftQuestionArr = [];
	var unattemptedQue=0; 
	var tempSeq = seq;
	var totalQuestions = $('#numberOfQuestions').val();
	//console.log("Total Question: "+totalQuestions);
	for(var k = 1; k <= totalQuestions-seq; k++){
		tempSeq++;
		//console.log("seq-->"+seq+" :tempSeq===> "+tempSeq);
		var allLeftQuestionId = document.getElementById('questionId' + tempSeq).value;
		var allLeftQuestionList = {questionNo:tempSeq, questionId:allLeftQuestionId};
		allLeftQuestionArr.push(allLeftQuestionList);
		
	}
	unattemptedQue = allLeftQuestionArr.length;
	document.getElementById('nav-unattampted-tab').innerHTML="Unattempted <span class='badge badge-pill badge-light'>"+ unattemptedQue +"</span>";
	totalUnattemptQues(seq);
}
function showUnattemptValue(seq,allLeftQuestionArr){
	$('#nav-unattampted').empty();
	var unattendedquestionms= [];
	for(var j = 0; j < allLeftQuestionArr.length; j++){
	var divId = "questionDiv"+(allLeftQuestionArr[j]["questionNo"]);
	var str = "<a href='javascript:;' onclick='showQuestion("+allLeftQuestionArr[j]["questionNo"]+")' class='btn bg-gray btn-xs1 custom' >"+allLeftQuestionArr[j]["questionNo"]+"</a>";
	unattendedquestionms.push(str);
	}
	 var html='';
	for (var skid = 0; skid < unattendedquestionms.length; skid++) { 
	    html +=unattendedquestionms[skid];
	}
	 $('#nav-unattampted').append(html);
}
function matchAllWithSkipped(arr,arrs, seq){
	$('#nav-all').empty();
	var a_i = 0;
	var b_i = 0;
	var common = [];
	var allQuestionArr =[];
	var tempSeq=0;
	var tempSeq1=seq;
	var totalQuestions = $('#numberOfQuestions').val();
	 var allHtml='';
	 var countAttmp=0;
		var atmquestions= [];
		var attm=[];
		for(var m = 0; m < arr.length; m++){
			if(!$.isEmptyObject(arr[m]["myAnswer"])) {
				attm.push(arr[m]);
				attmph.push(arr[m]);// for Unaatemp List
				var divId = "questionDiv"+(arr[m]["questionNo"]);
				 var str = "<a href='javascript:;' onclick='showQuestion("+arr[m]["questionNo"]+")' class='btn bg-green btn-xs1 custom' >"+arr[m]["questionNo"]+"</a>";
				 atmquestions.push(str);
			}
		}
    var allLeftQuestionArr = [];
	for(var k = 1; k <= totalQuestions; k++){
		tempSeq++;
		var allQuestionId = document.getElementById('questionId' + tempSeq).value;
		var allQuestionList = {questionNo:tempSeq, questionId:allQuestionId};
		allQuestionArr.push(allQuestionList);
	}
	for(var u = 1; u <= totalQuestions-seq; u++){
		tempSeq1++;
		var allLeftQuestionId = document.getElementById('questionId' + tempSeq1).value;
		var allLeftQuestionList = {questionNo:tempSeq1, questionId:allLeftQuestionId};
		allLeftQuestionArr.push(allLeftQuestionList);
		
	}
	var sorted_arr = allQuestionArr.concat().sort();
	var sorted_arrs = arrs.concat().sort(); 
	var sorted_arra= allLeftQuestionArr.concat().sort(); 
	var squestionms= [];
	var unquestionms= [];
	var attquestionms= [];
	//console.log(sorted_arr);
	allQues =[];
	sorted_arrLoop: for (var i = 0; i < sorted_arr.length; ++i) {
		
		allQues.push(sorted_arr[i]);
		sorted_arrsLoop: for (var j = 0; j < sorted_arrs.length; ++j) {
			 if (sorted_arr[i]["questionNo"] == sorted_arrs[j]["questionNo"]) {
				 common.push(sorted_arrs[i]);
				 attm.push(sorted_arrs[j]);
				 attmph.push(sorted_arrs[j]);// for Unattempted list
				 var divId = "questionDiv"+(sorted_arr[i]["questionNo"]);
				 var str = "<a href='javascript:;' onclick='showQuestion("+sorted_arr[i]["questionNo"]+")' class='btn bg-red btn-xs1 custom' >"+sorted_arr[i]["questionNo"]+"</a>";
				 squestionms.push(str);   
			 }
		}

	}
	var fullString = [];
	var newArr = [];
	var newArrr = [];
	var questionId = [];
	var associative = [];
	for(var int = 0; int < sorted_arr.length;int++){
		for(var count = 0; count < attm.length;count++){
			//console.log('-------All Question 12--------');
			if(attm[count]['myAnswer'] == undefined && sorted_arr[int]['questionId'] == attm[count]['questionId']){
				var aa = "<a href='javascript:;' onclick='showQuestion("+sorted_arr[int]["questionNo"]+")' class='btn bg-red btn-xs1 custom' >"+sorted_arr[int]["questionNo"]+"</a>";
					if($.inArray(aa,fullString != -1)){
						associative[sorted_arr[int]["questionNo"]] = aa;
					}
			}else if(attm[count]['myAnswer'] != undefined && sorted_arr[int]['questionId'] == attm[count]['questionId']){
				 var aa = "<a href='javascript:;' onclick='showQuestion("+sorted_arr[int]["questionNo"]+")' class='btn bg-green btn-xs1 custom' >"+sorted_arr[int]["questionNo"]+"</a>"; 
				 if($.inArray(aa,fullString != -1)){
						associative[sorted_arr[int]["questionNo"]] = aa;
					}
			}
		}
	}
	for(var int = 0; int < sorted_arr.length;int++){
		for(var count = 0; count < attm.length;count++){
			sorted_arr = jQuery.grep(sorted_arr, function(value) {
				 	 return value.questionId != attm[count]['questionId'];
			});
		}
	}
	var unattendedquestionms= [];
	for(var int = 0; int < sorted_arr.length;int++){
		countAttmp++;
		var aa = "<a href='javascript:;' onclick='showQuestion("+sorted_arr[int]["questionNo"]+")' class='btn bg-gray btn-xs1 custom' >"+sorted_arr[int]["questionNo"]+"</a>";
		if($.inArray(aa,fullString != -1)){
			associative[sorted_arr[int]["questionNo"]] = aa;
			unattendedquestionms.push(aa);// unAttempted 
		}
	}
	callAttmp(unattendedquestionms);
	document.getElementById('nav-unattampted-tab').innerHTML="Unattempted <span class='badge badge-pill badge-light'>"+ countAttmp +"</span>";
	$('#nav-all').append(associative);
	$('#sequenceNo').val(seq);
	if(attmph.length>0){
		attmph=[];
		attmph.push(sorted_arr);
	}
	
	allAnswerquestionList(seq);
	
	
}
function callAttmp(attmpValue){
	var html='';
	//console.log(attmpValue);
	$('#nav-unattampted').empty();
		for (var skid = 0; skid < attmpValue.length; skid++) { 
		    html +=attmpValue[skid];
		}
		 $('#nav-unattampted').append(html);
	
}
function timeOut(){
	var allQuestionArr = [];
	var tempSeq =0;
	var totalQuestions = $('#numberOfQuestions').val();
	allQues=[];
	for(var k = 1; k <= totalQuestions; k++){
	//	tempSeq++;
		var allQuestionId = document.getElementById('questionId' + k).value;
		var allQuestionList = {questionNo:k, questionId:allQuestionId};
		allQuestionArr.push(allQuestionList);
	}
	var sorted_arr = allQuestionArr.concat().sort();
	sorted_arrLoop: for (var i = 0; i < sorted_arr.length; ++i) {
		//console.log("********** All Answer value ****************");
		//console.log(sorted_arr[i]);
		allQues.push(sorted_arr[i]);
	}
	var specialityId = $('#specialityId').val();
	var totalQuestions = $('#numberOfQuestions').val();
	var unattempted = 0;
	var attempted = 0;
	
	for(var k = 0; k < allAns.length; k++){
		if($.isEmptyObject(allAns[k]["myAnswer"])) {
			unattempted++;
		} else {
			attempted++;
		}
	}
	var answersJsonMain = { "answerListInJson" : allAns };
	var answersJsonMainString = JSON.stringify(answersJsonMain);
	var allLeftQuestionArr = [];
	//var tempSeq=$('#sequenceNo').val();
	if(attmph[0] !=undefined){
		for(var ar=0; ar<attmph[0].length;ar++){
			var allLeftQuestionId =attmph[0][ar].questionId;//document.getElementById('questionId' + tempSeq).value;
			var allLeftQuestionNo= attmph[0][ar].questionNo;
			//console.log("=========>"+allLeftQuestionNo);
			var allLeftQuestionList = {questionNo:allLeftQuestionNo, questionId:allLeftQuestionId};
			allLeftQuestionArr.push(allLeftQuestionList);
		}	
	}else{
		for(var s=0; s<allQues.length; s++){
		var allQuestionId = allQues[s].questionId;//document.getElementById('questionId' + k).value;
		var allQuestionNo=allQues[s].questionNo; 
		var allQuestionList = {questionNo:allQuestionNo, questionId:allQuestionId};
		allLeftQuestionArr.push(allQuestionList);
		}
	}
	//console.log("allLeftQuestionArr===>"+allLeftQuestionArr);
	var allLeftQuestionArrJson = { "allLeftQuestionArr" : allLeftQuestionArr };
	var allLeftQuestionArrJsonString = JSON.stringify(allLeftQuestionArrJson);
	//console.log(allLeftQuestionArrJsonString);
	// for Going to Save
	//console.log("totalQuestions--->"+totalQuestions);
	$.ajax({
		  method: "POST",
		  url: "/saveMCQResult",
		  data: {
		        specialityId: specialityId,
		        totalQuestions: totalQuestions,
		        unattemptedQuestions: unattempted,
		        attemptedQuestions: attempted,
		        answersJsonMainString : answersJsonMainString,
		        allLeftQuestionArrJsonString : allLeftQuestionArrJsonString
		  }
	})
	.always(function(data) {
		if(data.saveSuccess == true) {
			//TODO Get ExamResultId
			var mcqExamResultId;
			mcqExamResultId = data.examResultId;
			window.location.href = '/ciplaMcqExamResult?examResultId=' + mcqExamResultId;
		} 
	});
	
	
}
function allAnswerquestionList(seq){
	var totalQuestions = $('#numberOfQuestions').val();
	var answers = document.getElementsByName('answerRadio' + seq);
	var selectedAnswers = [];
	var tempSeq =0;
	var tempSeq1=seq;
	var allQuestionArr =[];
	for(var i = 0; i < answers.length; i++){
		if(answers[i].checked){
			selectedAnswers.push(answers[i].id);
		}
	}
	
	var questionId = document.getElementById('questionId' + seq).value;
	var answerIds = [];
	if(!$.isEmptyObject(selectedAnswers)){
		for(var i = 0; i < selectedAnswers.length; i++){
			var answerNo = selectedAnswers[i].split("_")[1];
			var answerId = document.getElementById('answerId' + seq + '_' + answerNo).value;
			answerIds.push(answerId);
		}
	} 
	
	var updateElement = false;
	var elementToRemove;
	for(var j = 0; j < allAns.length; j++){
		if(allAns[j]["questionNo"] == seq) {
			elementToRemove = allAns[j];
			updateElement = true;
			break;
		}
	}
	if(updateElement) {
		allAns.splice($.inArray(elementToRemove, allAns),1);
	}
	var answerList = {questionNo:seq, questionId:questionId, myAnswer:answerIds};
	allAns.push(answerList);
}
function ValidateEmail(email) {
	var expr = /^([\w-\.]+)@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.)|(([\w-]+\.)+))([a-zA-Z]{2,4}|[0-9]{1,3})(\]?)$/;
	return expr.test(email);
};
$("#emailNewsletter").click(function(e) {

	var error=0;
	var email = $("#newsletterEmail").val();
	if ($("#newsletterEmail").val() == "" ) {
	
		$("#newsletterEmailError").html('email is required').css('color', 'red');
		$('#newsletterEmail').attr('style','border: 1px solid red;');
		error = 1;
	} 	
	else if( !ValidateEmail($("#newsletterEmail").val())){
		$("#newsletterEmailError").html('Enter valid email id').css('color', 'red');
		$('#newsletterEmail').attr('style','border: 1px solid red;');
		error = 1;
	}
	else
		{
		$("#newsletterEmailError").html('');
		$('#newsletterEmail').css('border', '1px solid #CCCCCC');
		}
	if(error == 0){
		
		e.preventDefault();
		$.ajax({
			url : "/newsletter?newsletterEmail=" + email,
			async : true,
			success : function(data) {
				$("#newslettercontent").html("" + data + "").css('opacity','1');
				//$("#newsletterEmail").val('');
			}
		});

		$("#register-newsletter-next")[0].reset();
		$("#newslettercontent").show();
		
		window.setTimeout(function() {
			$("#newslettercontent").fadeTo(500, 0).slideUp(500, function(){
				$("#newslettercontent").hide();
			});
		}, 3000);
		e.preventDefault();
	}

});
$(document).ready(function(){
	$("#newletter2").hide();
	$("#newslettercontent").hide();
	$("body").on("click","#endExam",function(){
		$(".custom-btn").attr('disabled',true);
		$(this).html('<i class="fa fa-spinner fa-spin"></i> Processing..').attr("disabled",true);
	});
});	