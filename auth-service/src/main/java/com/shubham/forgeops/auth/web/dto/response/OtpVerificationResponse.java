package com.shubham.forgeops.auth.web.dto.response;

public record OtpVerificationResponse(boolean verified, String resetToken)
{

}
