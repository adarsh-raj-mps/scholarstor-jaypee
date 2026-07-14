/** *VALIDATION FOR SIGNUP** */

$.validator.addMethod("passwd", function(value, element, regexp) {
	var re = new RegExp(regexp);
	return this.optional(element) || re.test(value);
}, "Invalid input");

$("#term").click(function() {
	$("#term").next().remove('span');
	if ($("#term").is(":checked")) {
		$("#term").next().remove('span');
		$(".alertmess").html("")
	} else {
		$(".alertmess").html("<div class='alert alert-error tp_mTop30px'> Please check Terms and Condition </div>")
	}
});

$('#saveSignup .validation').blur(function() {
	var parentGroup = $(this).parents('.control-group');
	var parenterrorClass = $(this).parents('.control-group').children().next().children();
	if (parenterrorClass.val() === "" && parenterrorClass.length == 1) {
		parentGroup.addClass("error").removeClass("success");
		parenterrorClass.after("<span class='help-inline'>Shouldn't be empty</span>");
	}
	if (parenterrorClass.val() != "" && parenterrorClass.length == 3) {
		parenterrorClass.last().remove('span');
	}
});

$("#saveSignup").validate({
	rules : {
		"user.username" : {
			required : true,
		},
		"user.password" : {
			required : true,
			passwd : "((?=(.*\\d.*){1,})(?=(.*[a-zA-Z].*){0,})(?=(.*[@#$(){}!~,.!^?/|+=-_%].*){1,}).{3,8})",
			minlength : 8,
		},
		"user.confirmPassword" : {
			required : true,
			equalTo : "#saveSignup_user_password",
		},
		"user.passwordHint" : {
			required : true,
		},
		"user.firstName" : {
			required : true,
		},

		"user.lastName" : {
			required : true,
		},
		"user.email" : {
			required : true,
			email : true
		},
	/*
	 * term:{ required:true, },
	 */
	},
	messages : {
		"user.username" : {
			required : "Shouldn't be empty",
		},
		"user.password" : {
			passwd : " Aphanumeric,Special Characters,Min. length 8",
			required : "Shouldn't be empty",
			minlength : "Password must be minimum 8 characters",

		},
		"user.confirmPassword" : {
			required : "Shouldn't be empty",
			equalTo : "Password and Confirm Password must match",
		},
		"user.passwordHint" : {
			required : "Shouldn't be empty",
		},
		"user.firstName" : {
			required : "Shouldn't be empty",
		},

		"user.lastName" : {
			required : "Shouldn't be empty",
		},

		"user.email" : {
			required : "Shouldn't be empty",
			email : "Enter valid email address"
		}
	},
	errorClass : "help-inline",
	errorElement : "span",
	highlight : function(element, errorClass, validClass) {
		$(element).parents('.control-group').removeClass('success').addClass('error');
		$("#term").next().remove('span');
	},
	unhighlight : function(element, errorClass, validClass) {
		$(element).parents('.control-group').children().next().children().last().remove('span');
		$(element).parents('.control-group').removeClass('error').addClass('success');
		$("#term").next().remove('span');
	}
});

$("#saveSignup_button_register").click(function(e) {
	$("#term").next().remove('span');
	var successOccurance = $(".success").length;
	if ($("#term").is(":checked")) {
		$("#term").next().remove('span');
		$(".alertmess").html("")
	} else {
		$(".alertmess").html("<div class='alert alert-error tp_mTop30px'> Please check Terms and Condition </div>")
	}
	// successOccurance >= 7 ?
	// $("#signupForm_button_register").Removeattr("disable") :
	// $("#signupForm_button_register").attr("disable","disable")
});

/** *VALIDATION FOR EDIT PROFILE** */
$('#myAccount_saveUser .validation').blur(function() {
	var parentGroup = $(this).parents('.control-group');
	var parenterrorClass = $(this).parents('.control-group')
			.children().next().children();
	if (parenterrorClass.val() === "" && parenterrorClass.length == 1) {
		parentGroup.addClass("error").removeClass("success");
		parenterrorClass.after("<span class='help-inline'>Shouldn't be empty</span>");
	}
	if (parenterrorClass.val() != "" && parenterrorClass.length == 3) {
		parenterrorClass.last().remove('span');
	}
});

$("#myAccount_saveUser").validate({
	rules : {
		"user.passwordHint" : {
			required : true,
		},
		"user.firstName" : {
			required : true,
		},

		"user.lastName" : {
			required : true,
		},
		"user.email" : {
			required : true,
			email : true
		},
	/*
	 * term:{ required:true, },
	 */
	},
	messages : {
		"user.passwordHint" : {
			required : "Shouldn't be empty",
		},
		"user.firstName" : {
			required : "Shouldn't be empty",
		},

		"user.lastName" : {
			required : "Shouldn't be empty",
		},

		"user.email" : {
			required : "Shouldn't be empty",
			email : "Enter valid email address"
		}
	},
	errorClass : "help-inline",
	errorElement : "span",
	highlight : function(element, errorClass, validClass) {
		$(element).parents('.control-group').removeClass('success').addClass('error');
		$("#term").next().remove('span');
	},
	unhighlight : function(element, errorClass, validClass) {
		$(element).parents('.control-group').children().next().children().last().remove('span');
		$(element).parents('.control-group').removeClass('error').addClass('success');
		$("#term").next().remove('span');
	}
});

/** *VALIDATION FOR CHANGE PASSWORD** */

$('#myAccount_changePasswordAction .validation').blur(function() {
	var parentGroup = $(this).parents('.control-group');
	var parenterrorClass = $(this).parents('.control-group').children().next().children();
	if (parenterrorClass.val() === "" && parenterrorClass.length == 1) {
		parentGroup.addClass("error").removeClass("success");
		parenterrorClass.after("<span class='help-inline'>Shouldn't be empty</span>");
	}
	if (parenterrorClass.val() != "" && parenterrorClass.length == 3) {
		parenterrorClass.last().remove('span');
	}
});

$("#myAccount_changePasswordAction").validate({
	rules : {
		"currentPassword" : {
			required : true
		},
		"newPassword" : {
			required : true,
			minlength : 8,
			passwd : "((?=(.*\\d.*){1,})(?=(.*[a-zA-Z].*){0,})(?=(.*[@#$(){}!~,.!^?/|+=-_%].*){1,}).{3,8})",
		},
		"confirmNewPassword" : {
			required : true,
			equalTo : "#myAccount_changePasswordAction_newPassword",
		},
	},
	messages : {
		"currentPassword" : {
			required : "Shouldn't be empty"
		},
		"newPassword" : {
			passwd : "Aphanumeric,Special Characters,Min. length 8",
			required : "Shouldn't be empty",
			minlength : "Password must be minimum 8 characters",

		},
		"confirmNewPassword" : {
			required : "Shouldn't be empty",
			equalTo : "Password and Confirm Password must match",
		},

	},
	errorClass : "help-inline",
	errorElement : "span",
	highlight : function(element, errorClass, validClass) {
		$(element).parents('.control-group').removeClass('success').addClass('error');
	},
	unhighlight : function(element, errorClass, validClass) {
		$(element).parents('.control-group').removeClass('error').addClass('success');

	}
});
