package com.example.ticketsystem.controller;

import com.example.ticketsystem.model.Ticket;
import com.example.ticketsystem.repository.TicketRepository;
import com.example.ticketsystem.service.AIService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.ticketsystem.model.TicketComment;
import com.example.ticketsystem.repository.TicketCommentRepository;
import com.example.ticketsystem.repository.NotificationRepository;
import com.example.ticketsystem.model.Notification;

import java.util.Map;
import java.util.List;
import java.util.HashMap;

@Controller
public class WebController {

    private final TicketRepository ticketRepository;
    private final AIService aiService;
    private final TicketCommentRepository commentRepository;
    private final NotificationRepository notificationRepository;

    public WebController(
            TicketRepository ticketRepository,
            AIService aiService,
            TicketCommentRepository commentRepository,
            NotificationRepository notificationRepository){


        this.ticketRepository = ticketRepository;
        this.aiService = aiService;
        this.commentRepository = commentRepository;
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long ticketId,
            Model model) {

        List<Ticket> tickets;

        if (keyword != null && !keyword.isBlank()) {

            tickets =
                    ticketRepository
                            .findByTitleContainingIgnoreCaseOrSubmittedByContainingIgnoreCase(
                                    keyword,
                                    keyword
                            );

        } else {

            tickets = ticketRepository.findAll();
        }

        model.addAttribute("tickets", tickets);
        model.addAttribute(
                "unreadCount",
                notificationRepository.countByIsReadFalse()
        );
        Map<Long, List<TicketComment>> commentsByTicket = new HashMap<>();

        for (Ticket ticket : tickets) {

            commentsByTicket.put(
                    ticket.getId(),
                    commentRepository.findByTicketIdOrderByCreatedAtAsc(
                            ticket.getId()
                    )
            );
        }

        model.addAttribute(
                "commentsByTicket",
                commentsByTicket
        );

        model.addAttribute(
                "notifications",
                notificationRepository.findAll()
        );

        model.addAttribute(
                "unreadCount",
                notificationRepository.countByIsReadFalse()
        );

        model.addAttribute("totalTickets", ticketRepository.count());
        model.addAttribute("urgentTickets", ticketRepository.countByPriority("urgent"));
        model.addAttribute("infraTickets", ticketRepository.countByTeam("Infra"));
        model.addAttribute("tsTickets", ticketRepository.countByTeam("TS Support"));
        model.addAttribute("internalTickets", ticketRepository.countByTeam("Internal Team"));
        model.addAttribute("resolvedTickets", ticketRepository.countByStatus("RESOLVED"));
        model.addAttribute(
                "selectedTicketId",
                ticketId
        );
        return "index";
    }

    @PostMapping("/submit-ticket")
    public String submitTicket(
            @RequestParam String submittedBy,
            @RequestParam String title,
            @RequestParam String description) {
        Ticket ticket = new Ticket();

        ticket.setSubmittedBy(submittedBy);
        ticket.setTitle(title);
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
        Notification notification = new Notification();

        notification.setTicketId(ticket.getId());

        notification.setMessage(
                "New Ticket #"
                        + ticket.getId()
                        + " - "
                        + ticket.getTitle()
                        + " submitted by "
                        + ticket.getSubmittedBy()
        );


        notificationRepository.save(notification);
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

    @PostMapping("/comment/{ticketId}")
    public String addComment(
            @PathVariable Long ticketId,
            @RequestParam String sender,
            @RequestParam String message,
    @RequestParam String source) {

        TicketComment comment = new TicketComment();

        comment.setTicketId(ticketId);
        comment.setSender(sender);
        comment.setMessage(message);

        commentRepository.save(comment);


        if (source.equals("index")) {
            return "redirect:/";
        }

        Ticket ticket = ticketRepository
                .findById(ticketId)
                .orElseThrow();
        Notification notification = new Notification();

        notification.setTicketId(ticket.getId());

        notification.setMessage(
                "New Ticket #"
                        + ticket.getId()
                        + " - "
                        + ticket.getTitle()
                        + " submitted by "
                        + ticket.getSubmittedBy()
        );


        notificationRepository.save(notification);
        if (ticket.getTeam().equals("TS Support")) {
            return "redirect:/ts";
        }
        else if (ticket.getTeam().equals("Infra")) {
            return "redirect:/infra";
        }

        else {
            return "redirect:/internal";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/ts")
    public String tsPortal(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long ticketId,
            Model model) {

        List<Ticket> tickets;

        if (keyword != null && !keyword.isBlank()) {

            tickets = ticketRepository
                    .findByTeamAndStatusNotAndTitleContainingIgnoreCaseOrTeamAndStatusNotAndSubmittedByContainingIgnoreCase(
                            "TS Support",
                            "RESOLVED",
                            keyword,

                            "TS Support",
                            "RESOLVED",
                            keyword
                    );

        } else {

            tickets = ticketRepository.findByTeamAndStatusNot(
                    "TS Support",
                    "RESOLVED"
            );
        }

        model.addAttribute("tickets", tickets);
        model.addAttribute(
                "notifications",
                notificationRepository.findAll()
        );

        model.addAttribute(
                "unreadCount",
                notificationRepository.countByIsReadFalse()
        );
        Map<Long, List<TicketComment>> commentsByTicket = new HashMap<>();

        for (Ticket ticket : tickets) {

            commentsByTicket.put(
                    ticket.getId(),
                    commentRepository.findByTicketIdOrderByCreatedAtAsc(
                            ticket.getId()
                    )
            );
        }

        model.addAttribute(
                "commentsByTicket",
                commentsByTicket
        );
        model.addAttribute("portalTitle", "TS Support Portal");
        model.addAttribute("totalTickets", ticketRepository.countByTeam("TS Support"));
        model.addAttribute("openTickets", ticketRepository.countByTeamAndStatus("TS Support", "OPEN"));
        model.addAttribute("inProgressTickets", ticketRepository.countByTeamAndStatus("TS Support", "IN_PROGRESS"));
        model.addAttribute("resolvedTickets", ticketRepository.countByTeamAndStatus("TS Support", "RESOLVED"));
        model.addAttribute("urgentTickets", ticketRepository.countByTeamAndPriority("TS Support", "urgent"));
        model.addAttribute(
                "selectedTicketId",
                ticketId
        );
        model.addAttribute("portalUrl", "/ts");
        return "team-portal";
    }



    @GetMapping("/infra")
    public String infraPortal(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long ticketId,
            Model model) {

        List<Ticket> tickets;

        if (keyword != null && !keyword.isBlank()) {

            tickets = ticketRepository
                    .findByTeamAndStatusNotAndTitleContainingIgnoreCaseOrTeamAndStatusNotAndSubmittedByContainingIgnoreCase(
                            "Infra",
                            "RESOLVED",
                            keyword,

                            "Infra",
                            "RESOLVED",
                            keyword
                    );

        } else {

            tickets = ticketRepository.findByTeamAndStatusNot(
                    "Infra",
                    "RESOLVED"
            );
        }

        model.addAttribute("tickets", tickets);
        model.addAttribute(
                "notifications",
                notificationRepository.findAll()
        );

        model.addAttribute(
                "unreadCount",
                notificationRepository.countByIsReadFalse()
        );
        Map<Long, List<TicketComment>> commentsByTicket = new HashMap<>();

        for (Ticket ticket : tickets) {

            commentsByTicket.put(
                    ticket.getId(),
                    commentRepository.findByTicketIdOrderByCreatedAtAsc(
                            ticket.getId()
                    )
            );
        }

        model.addAttribute(
                "commentsByTicket",
                commentsByTicket
        );

        model.addAttribute("portalTitle", "Infrastructure Portal");
        model.addAttribute("totalTickets", ticketRepository.countByTeam("Infra"));
        model.addAttribute("openTickets", ticketRepository.countByTeamAndStatus("Infra", "OPEN"));
        model.addAttribute("inProgressTickets", ticketRepository.countByTeamAndStatus("Infra", "IN_PROGRESS"));
        model.addAttribute("resolvedTickets", ticketRepository.countByTeamAndStatus("Infra", "RESOLVED"));
        model.addAttribute("urgentTickets", ticketRepository.countByTeamAndPriority("Infra", "urgent"));
        model.addAttribute(
                "selectedTicketId",
                ticketId
        );
        model.addAttribute("portalUrl", "/infra");
        return "team-portal";
    }

    @GetMapping("/internal")
    public String internalPortal(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long ticketId,
            Model model) {

        List<Ticket> tickets;

        if (keyword != null && !keyword.isBlank()) {

            tickets = ticketRepository
                    .findByTeamAndStatusNotAndTitleContainingIgnoreCase(
                            "Internal Team",
                            "RESOLVED",
                            keyword
                    );

        } else {

            tickets = ticketRepository.findByTeamAndStatusNot(
                    "Internal Team",
                    "RESOLVED"
            );
        }

        model.addAttribute("tickets", tickets);
        model.addAttribute(
                "notifications",
                notificationRepository.findAll()
        );

        model.addAttribute(
                "unreadCount",
                notificationRepository.countByIsReadFalse()
        );
        Map<Long, List<TicketComment>> commentsByTicket = new HashMap<>();

        for (Ticket ticket : tickets) {

            commentsByTicket.put(
                    ticket.getId(),
                    commentRepository.findByTicketIdOrderByCreatedAtAsc(
                            ticket.getId()
                    )
            );
        }

        model.addAttribute(
                "commentsByTicket",
                commentsByTicket
        );

        model.addAttribute("portalTitle", "Internal Team Portal");
        model.addAttribute("totalTickets", ticketRepository.countByTeam("Internal Team"));
        model.addAttribute("openTickets", ticketRepository.countByTeamAndStatus("Internal Team", "OPEN"));
        model.addAttribute("inProgressTickets", ticketRepository.countByTeamAndStatus("Internal Team", "IN_PROGRESS"));
        model.addAttribute("resolvedTickets", ticketRepository.countByTeamAndStatus("Internal Team", "RESOLVED"));
        model.addAttribute("urgentTickets", ticketRepository.countByTeamAndPriority("Internal Team", "urgent"));
        model.addAttribute(
                "selectedTicketId",
                ticketId
        );
        model.addAttribute("portalUrl", "/internal");        return "team-portal";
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

        @GetMapping("/tickets/all")
        public String allTickets(Model model) {

            model.addAttribute("portalTitle", "All Tickets");
            model.addAttribute("tickets", ticketRepository.findAll());

            return "resolved-tickets";
        }

    @GetMapping("/tickets/urgent")
    public String urgentTickets(Model model) {

        model.addAttribute("portalTitle", "Urgent Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByPriority("urgent"));

        return "resolved-tickets";
    }

    @GetMapping("/tickets/infra")
    public String infraTickets(Model model) {

        model.addAttribute("portalTitle", "Infrastructure Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByTeam("Infra"));

        return "resolved-tickets";
    }

    @GetMapping("/tickets/ts")
    public String tsTickets(Model model) {

        model.addAttribute("portalTitle", "TS Support Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByTeam("TS Support"));

        return "resolved-tickets";
    }

    @GetMapping("/tickets/internal")
    public String internalTickets(Model model) {

        model.addAttribute("portalTitle", "Internal Team Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByTeam("Internal Team"));

        return "resolved-tickets";
    }

    @GetMapping("/tickets/resolved")
    public String resolvedTickets(Model model) {

        model.addAttribute("portalTitle", "Resolved Tickets");
        model.addAttribute("tickets",
                ticketRepository.findByStatus("RESOLVED"));

        return "resolved-tickets";
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {

        model.addAttribute(
                "notifications",
                notificationRepository.findAll()
        );

        return "notifications";
    }
}