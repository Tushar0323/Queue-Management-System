package com.tushar.queuemanagementsystem.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tushar.queuemanagementsystem.dtos.queue.BookTokenRequest;
import com.tushar.queuemanagementsystem.dtos.queue.QueueStatusResponse;
import com.tushar.queuemanagementsystem.dtos.queue.RecentTicketResponse;
import com.tushar.queuemanagementsystem.dtos.queue.TokenResponse;
import com.tushar.queuemanagementsystem.dtos.queue.WaitEstimateResponse;
import com.tushar.queuemanagementsystem.security.CurrentUserService;
import com.tushar.queuemanagementsystem.service.QueueService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/queue")
public class QueueController {

    private final QueueService queueService;
    private final CurrentUserService currentUserService;

    public QueueController(QueueService queueService, CurrentUserService currentUserService) {
        this.queueService = queueService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/book")
    public ResponseEntity<TokenResponse> book(@Valid @RequestBody BookTokenRequest request) {
        TokenResponse response = queueService.bookToken(currentUserService.currentUser(), request);
        return ResponseEntity
                .created(URI.create("/api/v1/queue/status/" + response.queueEntryId()))
                .body(response);
    }

    @PostMapping("/token")
    public ResponseEntity<TokenResponse> bookToken(@Valid @RequestBody BookTokenRequest request) {
        TokenResponse response = queueService.bookToken(currentUserService.currentUser(), request);
        return ResponseEntity
                .created(URI.create("/api/v1/queue/status/" + response.queueEntryId()))
                .body(response);
    }

    @GetMapping("/status/{queueEntryId}")
    public QueueStatusResponse status(@PathVariable Long queueEntryId) {
        // Get queue status - verify ownership via service layer if needed
        return queueService.getQueueStatus(queueEntryId);
    }

    @GetMapping("/{queueKey}/estimate")
    public WaitEstimateResponse estimate(@PathVariable String queueKey) {
        // Estimate is public - users can check queue wait times without authentication
        return queueService.estimate(queueKey);
    }

    @GetMapping("/my-tickets")
    public List<RecentTicketResponse> myTickets(
            @RequestParam(defaultValue = "2") int days,
            @RequestParam(defaultValue = "5") int limit
    ) {
        return queueService.recentTickets(currentUserService.currentUser(), days, limit);
    }
}


