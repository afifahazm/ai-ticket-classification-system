package com.example.ticketsystem.controller;

import com.example.ticketsystem.model.Ticket;
import com.example.ticketsystem.repository.TicketRepository;
import com.example.ticketsystem.service.AIService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class WebController {

    private final TicketRepository ticketRepository;
    private final AIService aiService;

    public WebController(TicketRepository ticketRepository, AIService aiService) {
        this.ticketRepository = ticketRepository;
        this.aiService = aiService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("tickets", ticketRepository.findAll());

        model.addAttribute("totalTickets", ticketRepository.count());
        model.addAttribute("urgentTickets", ticketRepository.countByPriority("urgent"));
        model.addAttribute("infraTickets", ticketRepository.countByTeam("Infra"));
        model.addAttribute("tsTickets", ticketRepository.countByTeam("TS Support"));
        model.addAttribute("internalTickets", ticketRepository.countByTeam("Internal Team"));
        model.addAttribute("resolvedTickets", ticketRepository.countByStatus("RESOLVED"));

        return "index";
    }

    @PostMapping("/submit-ticket")
    public String submitTicket(@RequestParam String description) {

        Ticket ticket = new Ticket();
        ticket.setDescription(description);

        String desc = description.toLowerCase();

        if (desc.contains("vpn")
                || desc.contains("network")
                || desc.contains("server")
                || desc.contains("security")
                || desc.contains("breach")) {

            ticket.setTeam("Infra");
            ticket.setPriority("urgent");

        } else if (desc.contains("hr")
                || desc.contains("payroll")
                || desc.contains("finance")
                || desc.contains("leave")) {

            ticket.setTeam("Internal Team");
            ticket.setPriority("normal");

        } else if (desc.contains("login")
                || desc.contains("password")
                || desc.contains("access")) {

            ticket.setTeam("TS Support");
            ticket.setPriority("normal");

        } else {
            Map aiResponse = aiService.classifyTicket(description);
            String responseText = aiResponse.get("response").toString();

            if (responseText.contains("Infra")) {
                ticket.setTeam("Infra");
            } else if (responseText.contains("TS Support")) {
                ticket.setTeam("TS Support");
            } else {
                ticket.setTeam("Internal Team");
            }

            if (responseText.toLowerCase().contains("urgent")) {
                ticket.setPriority("urgent");
            } else {
                ticket.setPriority("normal");
            }
        }

        ticket.setStatus("OPEN");
        ticketRepository.save(ticket);

        return "redirect:/";
    }

    @PostMapping("/update-status/{id}")
    public String updateStatus(@PathVariable Long id, @RequestParam String status) {

        Ticket ticket = ticketRepository.findById(id).orElseThrow();

        ticket.setStatus(status);
        ticketRepository.save(ticket);

        if (ticket.getTeam().equals("TS Support")) {
            return "redirect:/ts";
        } else if (ticket.getTeam().equals("Infra")) {
            return "redirect:/infra";
        } else {
            return "redirect:/internal";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/ts")
    public String tsPortal(Model model) {
        model.addAttribute("tickets",
                ticketRepository.findByTeamAndStatusNot("TS Support", "RESOLVED"));

        model.addAttribute("portalTitle", "TS Support Portal");
        model.addAttribute("totalTickets", ticketRepository.countByTeam("TS Support"));
        model.addAttribute("openTickets", ticketRepository.countByTeamAndStatus("TS Support", "OPEN"));
        model.addAttribute("inProgressTickets", ticketRepository.countByTeamAndStatus("TS Support", "IN_PROGRESS"));
        model.addAttribute("resolvedTickets", ticketRepository.countByTeamAndStatus("TS Support", "RESOLVED"));
        model.addAttribute("urgentTickets", ticketRepository.countByTeamAndPriority("TS Support", "urgent"));

        return "team-portal";
    }

    @GetMapping("/infra")
    public String infraPortal(Model model) {
        model.addAttribute("tickets",
                ticketRepository.findByTeamAndStatusNot("Infra", "RESOLVED"));

        model.addAttribute("portalTitle", "Infrastructure Portal");
        model.addAttribute("totalTickets", ticketRepository.countByTeam("Infra"));
        model.addAttribute("openTickets", ticketRepository.countByTeamAndStatus("Infra", "OPEN"));
        model.addAttribute("inProgressTickets", ticketRepository.countByTeamAndStatus("Infra", "IN_PROGRESS"));
        model.addAttribute("resolvedTickets", ticketRepository.countByTeamAndStatus("Infra", "RESOLVED"));
        model.addAttribute("urgentTickets", ticketRepository.countByTeamAndPriority("Infra", "urgent"));

        return "team-portal";
    }

    @GetMapping("/internal")
    public String internalPortal(Model model) {
        model.addAttribute("tickets",
                ticketRepository.findByTeamAndStatusNot("Internal Team", "RESOLVED"));

        model.addAttribute("portalTitle", "Internal Team Portal");
        model.addAttribute("totalTickets", ticketRepository.countByTeam("Internal Team"));
        model.addAttribute("openTickets", ticketRepository.countByTeamAndStatus("Internal Team", "OPEN"));
        model.addAttribute("inProgressTickets", ticketRepository.countByTeamAndStatus("Internal Team", "IN_PROGRESS"));
        model.addAttribute("resolvedTickets", ticketRepository.countByTeamAndStatus("Internal Team", "RESOLVED"));
        model.addAttribute("urgentTickets", ticketRepository.countByTeamAndPriority("Internal Team", "urgent"));

        return "team-portal";
    }

    @GetMapping("/ts/resolved")
    public String tsResolved(Model model) {
        model.addAttribute("portalTitle", "TS Support - Resolved Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByTeamAndStatus("TS Support", "RESOLVED"));
        return "resolved-tickets";
    }

    @GetMapping("/infra/resolved")
    public String infraResolved(Model model) {
        model.addAttribute("portalTitle", "Infrastructure - Resolved Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByTeamAndStatus("Infra", "RESOLVED"));
        return "resolved-tickets";
    }

    @GetMapping("/internal/resolved")
    public String internalResolved(Model model) {
        model.addAttribute("portalTitle", "Internal Team - Resolved Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByTeamAndStatus("Internal Team", "RESOLVED"));
        return "resolved-tickets";
    }
}