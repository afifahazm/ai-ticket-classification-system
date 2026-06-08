package com.example.ticketsystem.controller;

import com.example.ticketsystem.model.Ticket;
import com.example.ticketsystem.repository.TicketRepository;
import com.example.ticketsystem.service.AIService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final AIService aiService;

    public TicketController(TicketRepository ticketRepository, AIService aiService) {
        this.ticketRepository = ticketRepository;
        this.aiService = aiService;
    }

    @PostMapping
    public Ticket createTicket(@RequestBody Ticket ticket) {

        try {

            Map aiResponse = aiService.classifyTicket(ticket.getDescription());

            String responseText = aiResponse.get("response").toString();

            System.out.println("AI RESPONSE: " + responseText);

            ObjectMapper mapper = new ObjectMapper();

            Map<String, String> result =
                    mapper.readValue(responseText, HashMap.class);

            ticket.setTeam(result.get("team"));
            ticket.setPriority(result.get("priority"));

        } catch (Exception e) {

            System.out.println("AI ERROR: " + e.getMessage());

            ticket.setTeam("Internal Team");
            ticket.setPriority("normal");
        }

        ticket.setStatus("OPEN");

        return ticketRepository.save(ticket);
    }

    @GetMapping
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }
}

