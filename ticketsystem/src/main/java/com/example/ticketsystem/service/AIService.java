package com.example.ticketsystem.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AIService {

    private final RestTemplate restTemplate = new RestTemplate();

    public Map classifyTicket(String description) {

        String prompt = """
        You are an enterprise IT support ticket classifier.

        Your task is to classify support tickets into EXACTLY one team and one priority.

        TEAM DEFINITIONS:

        Infra:
        - VPN issues
        - network issues
        - internet issues
        - wifi issues
        - server issues
        - firewall issues
        - DNS issues
        - connectivity issues
        - infrastructure outages
        - production incidents
        - security incidents
        - cyber attacks
        - security breaches

        TS Support:
        - login issues
        - password reset
        - access problems
        - user account issues
        - application errors
        - software issues
        - browser issues
        - installation issues
        - UI bugs
        - technical troubleshooting

        Internal Team:
        - CRM issues
        - report issues
        - HR issues
        - payroll issues
        - finance issues
        - employee requests
        - leave applications
        - claims
        - attendance
        - approvals
        - workflows
        - internal business systems
        - request report

        PRIORITY RULES:

        urgent:
        - production down
        - service unavailable
        - business blocked
        - critical issue
        - outage
        - security incident
        - cannot work

        normal:
        - reports
        - requests
        - general support
        - minor issues

        IMPORTANT:
        Return ONLY valid JSON.
        No explanation.
        No markdown.
        No extra text.

        Return ONLY valid JSON.
                
        Example:
        {"team":"Infra","priority":"urgent"}

        Ticket:
        %s
        """.formatted(description);

        Map<String, Object> request = Map.of(
                "model", "llama3.2",
                "prompt", prompt,
                "stream", false
        );

        Map response = restTemplate.postForObject(
                "http://localhost:11434/api/generate",
                request,
                Map.class
        );

        System.out.println("AI RESPONSE = " + response.get("response"));

        return response;
    }
}