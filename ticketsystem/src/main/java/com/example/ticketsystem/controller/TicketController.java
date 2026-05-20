package com.example.ticketsystem.controller;

import com.example.ticketsystem.model.Ticket;
import com.example.ticketsystem.repository.TicketRepository;
import com.example.ticketsystem.service.AIService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

        Map aiResponse = aiService.classifyTicket(ticket.getDescription());

        String responseText = aiResponse.get("response").toString().toLowerCase();

        if (responseText.contains("infra")) {
            ticket.setTeam("Infra");

        } else if (responseText.contains("ts support")) {
            ticket.setTeam("TS Support");

        } else {
            ticket.setTeam("Internal Team");
        }

        if (responseText.contains("urgent")) {
            ticket.setPriority("urgent");
        } else {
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