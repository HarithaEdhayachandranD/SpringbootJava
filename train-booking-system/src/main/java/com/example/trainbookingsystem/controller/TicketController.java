package com.example.trainbookingsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.trainbookingsystem.entity.Ticket;
import com.example.trainbookingsystem.entity.Train;
import com.example.trainbookingsystem.entity.User;
import com.example.trainbookingsystem.service.TicketService;
import com.example.trainbookingsystem.service.TrainService;
import com.example.trainbookingsystem.service.UserService;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    private static final Logger logger = LoggerFactory.getLogger(TicketController.class);

    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserService userService;

    @Autowired
    private TrainService trainService;

    @GetMapping
    public String getAllTickets(Model model) {
        model.addAttribute("tickets", ticketService.getAllTickets());
        return "tickets/list";
    }

    @GetMapping("/new")
    public String createTicketForm(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("trains", trainService.getAllTrains());
        return "tickets/form";
    }

    @PostMapping
    public String createTicket(@RequestParam(required = false) String userId,
            @RequestParam(required = false) String trainId, Model model) {
        Long uId = null;
        Long tId = null;

        try {
            if (userId != null && !userId.isBlank()) {
                uId = Long.parseLong(userId);
            }
        } catch (NumberFormatException nfe) {
            model.addAttribute("error", "Invalid user selection.");
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }

        try {
            if (trainId != null && !trainId.isBlank()) {
                tId = Long.parseLong(trainId);
            }
        } catch (NumberFormatException nfe) {
            model.addAttribute("error", "Invalid train selection.");
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }

        // basic validation
        if (uId == null || tId == null) {
            model.addAttribute("error", "Please select both a user and a train.");
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }

        try {
            ticketService.createTicket(uId, tId);
            return "redirect:/tickets";
        } catch (Exception ex) {
            logger.error("Failed to create ticket", ex);
            model.addAttribute("error", "Failed to create ticket: " + ex.getMessage());
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editTicketForm(@PathVariable Long id, Model model) {
        model.addAttribute("ticket", ticketService.getTicketById(id).orElseThrow());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("trains", trainService.getAllTrains());
        return "tickets/form";
    }

    @PostMapping("/update/{id}")
    public String updateTicket(@PathVariable Long id, @RequestParam(required = false) String userId,
            @RequestParam(required = false) String trainId, Model model) {
        Long uId = null;
        Long tId = null;

        try {
            if (userId != null && !userId.isBlank()) {
                uId = Long.parseLong(userId);
            }
        } catch (NumberFormatException nfe) {
            model.addAttribute("error", "Invalid user selection.");
            model.addAttribute("ticket", ticketService.getTicketById(id).orElseThrow());
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }

        try {
            if (trainId != null && !trainId.isBlank()) {
                tId = Long.parseLong(trainId);
            }
        } catch (NumberFormatException nfe) {
            model.addAttribute("error", "Invalid train selection.");
            model.addAttribute("ticket", ticketService.getTicketById(id).orElseThrow());
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }

        if (uId == null || tId == null) {
            model.addAttribute("error", "Please select both a user and a train.");
            model.addAttribute("ticket", ticketService.getTicketById(id).orElseThrow());
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }

        try {
            Ticket ticket = ticketService.getTicketById(id).orElseThrow();
            User user = userService.getUserById(uId).orElseThrow();
            Train train = trainService.getTrainById(tId).orElseThrow();
            ticket.setUser(user);
            ticket.setTrain(train);
            ticketService.updateTicket(id, ticket);
            return "redirect:/tickets";
        } catch (Exception ex) {
            logger.error("Failed to update ticket id={}", id, ex);
            model.addAttribute("error", "Failed to update ticket: " + ex.getMessage());
            model.addAttribute("ticket", ticketService.getTicketById(id).orElseThrow());
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("trains", trainService.getAllTrains());
            return "tickets/form";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return "redirect:/tickets";
    }
}