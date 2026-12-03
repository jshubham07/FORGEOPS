package com.shubham.forgeops.maintenance.application.port.out;

public interface ChatModelPort
{
    String generate(String systemPrompt, String userMessage);
}
