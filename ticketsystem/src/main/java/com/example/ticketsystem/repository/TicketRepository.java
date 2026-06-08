package com.example.ticketsystem.repository;

import com.example.ticketsystem.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    long countByPriority(String priority);

    long countByTeam(String team);

    long countByStatus(String status);

    long countByPriorityAndStatusNot(String priority, String status);

    long countByTeamAndStatus(String team, String status);

    long countByTeamAndPriority(String team, String priority);

    List<Ticket> findByTeam(String team);

    List<Ticket> findByTeamAndStatusNot(String team, String status);

    List<Ticket> findByTeamAndStatus(String team, String status);

    List<Ticket>
    findByTitleContainingIgnoreCaseOrSubmittedByContainingIgnoreCase(
            String title,
            String submittedBy
    );

    List<Ticket>
    findByTeamAndStatusNotAndTitleContainingIgnoreCase(
            String team,
            String status,
            String keyword
    );

    List<Ticket> findByStatus(String status);

    List<Ticket> findByPriority(String priority);

    List<Ticket>
    findByTeamAndStatusNotAndSubmittedByContainingIgnoreCase(
            String team,
            String status,
            String keyword
    );

    List<Ticket>
    findByTeamAndStatusNotAndTitleContainingIgnoreCaseOrTeamAndStatusNotAndSubmittedByContainingIgnoreCase(
            String team1,
            String status1,
            String title,

            String team2,
            String status2,
            String submittedBy
    );
}