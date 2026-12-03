package com.shubham.forgeops.auth.application.port.in;

public interface ResetPasswordUseCase
{

    boolean execute(String email, String resetToken, String newPassword);

}
