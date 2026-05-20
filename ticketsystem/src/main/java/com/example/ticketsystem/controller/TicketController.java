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

        String description = ticket.getDescription().toLowerCase();

        // INFRA - critical / production / infrastructure
        if (description.contains("vpn")
                || description.contains("network")
                || description.contains("server")
                || description.contains("firewall")
                || description.contains("dns")
                || description.contains("security breach")
                || description.contains("cyber")
                || description.contains("internet")
                || description.contains("wifi")
                || description.contains("outage")
                || description.contains("production")
                || description.contains("prod")
                || description.contains("latency")
                || description.contains("connectivity")) {

            ticket.setTeam("Infra");
            ticket.setPriority("urgent");
        }

        // INTERNAL TEAM - company-owned business systems
        else if (description.contains("crm")
                || description.contains("report")
                || description.contains("hr")
                || description.contains("payroll")
                || description.contains("finance")
                || description.contains("leave")
                || description.contains("employee")
                || description.contains("claim")
                || description.contains("attendance")
                || description.contains("internal portal")
                || description.contains("approval")
                || description.contains("workflow")) {

            ticket.setTeam("Internal Team");

            if (description.contains("critical")
                    || description.contains("urgent")
                    || description.contains("cannot")
                    || description.contains("unable")) {
                ticket.setPriority("urgent");
            } else {
                ticket.setPriority("normal");
            }
        }

        // TS SUPPORT - technical troubleshooting
        else if (description.contains("login")
                || description.contains("password")
                || description.contains("access")
                || description.contains("error")
                || description.contains("bug")
                || description.contains("loading")
                || description.contains("slow")
                || description.contains("cannot open")
                || description.contains("unable to")
                || description.contains("browser")
                || description.contains("application")
                || description.contains("software")
                || description.contains("installation")
                || description.contains("ui")) {

            ticket.setTeam("TS Support");

            if (description.contains("critical")
                    || description.contains("urgent")
                    || description.contains("cannot")
                    || description.contains("unable")) {
                ticket.setPriority("urgent");
            } else {
                ticket.setPriority("normal");
            }
        }

        // AI fallback
        else {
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
        }

        ticket.setStatus("OPEN");

        return ticketRepository.save(ticket);
    }
    @GetMapping
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }
}