package com.tushar.queuemanagementsystem.controller;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.tushar.queuemanagementsystem.dtos.admin.AdminUserResponse;
import com.tushar.queuemanagementsystem.dtos.admin.CreateAdminRequest;
import com.tushar.queuemanagementsystem.model.enums.UserRole;
import com.tushar.queuemanagementsystem.service.AdminService;
import com.tushar.queuemanagementsystem.service.QueueService;

class AdminControllerTest {

    @Test
    void createAdminUserReturnsCreatedResponseWithLocationHeader() {
        AdminService adminService = mock(AdminService.class);
        QueueService queueService = mock(QueueService.class);
        AdminController controller = new AdminController(adminService, queueService);

        when(adminService.createAdminUser(new CreateAdminRequest(
                "Admin User",
                "admin@example.com",
                7L,
                "password123",
                "1234567890"
        ))).thenReturn(new AdminUserResponse(
                99L,
                "Admin User",
                "admin@example.com",
                "1234567890",
                7L,
                UserRole.ADMIN,
                true
        ));

        ResponseEntity<AdminUserResponse> response = controller.createAdminUser(new CreateAdminRequest(
                "Admin User",
                "admin@example.com",
                7L,
                "password123",
                "1234567890"
        ));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getHeaders().getLocation()).hasPath("/api/v1/admin/users/99");
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(99L);
    }
}