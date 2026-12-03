package com.shubham.forgeops.auth.application.port.in;

import com.shubham.forgeops.auth.application.dto.OtpVerificationResult;

public interface VerifyPasswordRecoveryOtpUseCase
{

    OtpVerificationResult execute(String email, String otp);

}
