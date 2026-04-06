package com.tushar.queuemanagementsystem.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.tushar.queuemanagementsystem.dtos.admin.AdminUserResponse;
import com.tushar.queuemanagementsystem.dtos.admin.CenterQueueEntryResponse;
import com.tushar.queuemanagementsystem.dtos.admin.CreateAdminRequest;
import com.tushar.queuemanagementsystem.dtos.admin.CreateCenterRequest;
import com.tushar.queuemanagementsystem.dtos.admin.CreateServiceRequest;
import com.tushar.queuemanagementsystem.dtos.admin.CreateSlotRequest;
import com.tushar.queuemanagementsystem.dtos.admin.QueueControlRequest;
import com.tushar.queuemanagementsystem.dtos.queue.QueueStatusResponse;
import com.tushar.queuemanagementsystem.model.ServiceCenter;
import com.tushar.queuemanagementsystem.model.ServiceDefinition;
import com.tushar.queuemanagementsystem.model.Slot;
import com.tushar.queuemanagementsystem.service.AdminService;
import com.tushar.queuemanagementsystem.service.QueueService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final QueueService queueService;

    public AdminController(AdminService adminService, QueueService queueService) {
        this.adminService = adminService;
        this.queueService = queueService;
    }

    @PostMapping("/users/admin")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AdminUserResponse createAdminUser(@Valid @RequestBody CreateAdminRequest request) {
        return adminService.createAdminUser(request);
    }

    @PostMapping("/centers")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ServiceCenter createCenter(@Valid @RequestBody CreateCenterRequest request) {
        return adminService.createCenter(request);
    }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ServiceDefinition createService(@Valid @RequestBody CreateServiceRequest request) {
        return adminService.createService(request);
    }

    @PostMapping("/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public Slot createSlot(@Valid @RequestBody CreateSlotRequest request) {
        return adminService.createSlot(request);
    }

    @PostMapping("/queue/next")
    public QueueStatusResponse callNext(@Valid @RequestBody QueueControlRequest request) {
        return queueService.callNext(request.queueKey(), request.counterName());
    }

    @PostMapping("/call-next")
    public QueueStatusResponse callNextAlias(@Valid @RequestBody QueueControlRequest request) {
        return queueService.callNext(request.queueKey(), request.counterName());
    }

    @PostMapping("/queue/pause")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pause(@Valid @RequestBody QueueControlRequest request) {
        queueService.pauseQueue(request.queueKey());
    }

    @PostMapping("/queue/resume")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resume(@Valid @RequestBody QueueControlRequest request) {
        queueService.resumeQueue(request.queueKey());
    }

    @PostMapping("/queue/{queueEntryId}/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void complete(@PathVariable Long queueEntryId) {
        queueService.markCompleted(queueEntryId);
    }

    @GetMapping("/centers/{centerId}/queue")
    public List<CenterQueueEntryResponse> centerQueue(
            @PathVariable Long centerId,
            @RequestParam(required = false) LocalDate date
    ) {
        return adminService.getCenterQueue(centerId, date == null ? LocalDate.now() : date);
    }
}


