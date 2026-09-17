package com.tushar.queuemanagementsystem.controller;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.tushar.queuemanagementsystem.dtos.queue.BookTokenRequest;
import com.tushar.queuemanagementsystem.dtos.queue.TokenResponse;
import com.tushar.queuemanagementsystem.model.UserAccount;
import com.tushar.queuemanagementsystem.model.enums.QueueStatus;
import com.tushar.queuemanagementsystem.security.CurrentUserService;
import com.tushar.queuemanagementsystem.service.QueueService;

class QueueControllerTest {

    @Test
    void bookReturnsCreatedResponseWithLocationHeader() {
        QueueService queueService = mock(QueueService.class);
        CurrentUserService currentUserService = mock(CurrentUserService.class);
        QueueController controller = new QueueController(queueService, currentUserService);

        UserAccount user = new UserAccount();
        when(currentUserService.currentUser()).thenReturn(user);
        when(queueService.bookToken(any(), any())).thenReturn(new TokenResponse(
                42L,
                "SVC-001",
                "CENTER:1:SERVICE:2:2026-07-03",
                "booking-key",
                QueueStatus.WAITING,
                1,
                15,
                Instant.parse("2026-07-03T10:15:30Z")
        ));

        ResponseEntity<TokenResponse> response = controller.book(new BookTokenRequest(1L, 2L, null, null));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getHeaders().getLocation()).hasPath("/api/v1/queue/status/42");
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().queueEntryId()).isEqualTo(42L);
    }
}