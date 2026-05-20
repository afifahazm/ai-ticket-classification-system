package com.example.ticketsystem.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AIService {

    private final RestTemplate restTemplate = new RestTemplate();

    public Map classifyTicket(String description) {

        String prompt = """
        You are a STRICT enterprise support ticket classifier.

        Your job is to classify tickets based ONLY on these rules.

        TEAM RULES:

        TS Support:
        - login issue
        - password reset
        - user account issue
        - application access issue
        - software access problem

        Infra:
        - VPN issue
        - server issue
        - network issue
        - internet issue
        - connectivity issue
        - infrastructure outage
        - security incident
        - firewall issue
        - cyber attack
        - security breach

        Internal Team:
        - HR issue
        - CRM issue
        - finance issue
        - admin request
        - employee request
        - internal HR system
        - leave application issue
        - Report 

        STRICT CLASSIFICATION RULES:
        - If ticket mentions VPN → Infra
        - If ticket mentions network → Infra
        - If ticket mentions server → Infra
        - If ticket mentions security → Infra
        - If ticket mentions breach → Infra
        - If ticket mentions cyber → Infra
        - If ticket mentions HR → Internal Team
        - If ticket mentions payroll → Internal Team
        - If ticket mentions finance → Internal Team
        - If ticket mentions login → TS Support
        - If ticket mentions password → TS Support

        PRIORITY RULES:
        urgent:
        - security issue
        - security breach
        - cannot connect
        - service down
        - business blocked
        - critical outage

        normal:
        - everything else

        VERY IMPORTANT:
        DO NOT guess.
        FOLLOW rules exactly.

        Ticket:
        %s

        Return ONLY valid JSON:
        {"team":"Infra","priority":"urgent"}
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

        return response;
    }
}