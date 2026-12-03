package com.shubham.forgeops.auth.application.dto;

public record OtpVerificationResult(boolean verified, String resetToken)
{

    public static OtpVerificationResult rejected()
    {
        return new OtpVerificationResult(false, null);
    }

}
