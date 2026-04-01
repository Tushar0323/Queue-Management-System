package com.tushar.queuemanagementsystem.admin;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tushar.queuemanagementsystem.admin.dto.AdminUserResponse;
import com.tushar.queuemanagementsystem.admin.dto.CenterQueueEntryResponse;
import com.tushar.queuemanagementsystem.admin.dto.CreateAdminRequest;
import com.tushar.queuemanagementsystem.admin.dto.CreateCenterRequest;
import com.tushar.queuemanagementsystem.admin.dto.CreateServiceRequest;
import com.tushar.queuemanagementsystem.admin.dto.CreateSlotRequest;
import com.tushar.queuemanagementsystem.common.ApiException;
import com.tushar.queuemanagementsystem.domain.entity.AdminAssignment;
import com.tushar.queuemanagementsystem.domain.entity.QueueEntry;
import com.tushar.queuemanagementsystem.domain.entity.ServiceCenter;
import com.tushar.queuemanagementsystem.domain.entity.ServiceDefinition;
import com.tushar.queuemanagementsystem.domain.entity.Slot;
import com.tushar.queuemanagementsystem.domain.entity.UserAccount;
import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;
import com.tushar.queuemanagementsystem.domain.enums.SlotStatus;
import com.tushar.queuemanagementsystem.domain.enums.UserRole;
import com.tushar.queuemanagementsystem.domain.repository.AdminAssignmentRepository;
import com.tushar.queuemanagementsystem.domain.repository.QueueEntryRepository;
import com.tushar.queuemanagementsystem.domain.repository.ServiceCenterRepository;
import com.tushar.queuemanagementsystem.domain.repository.ServiceDefinitionRepository;
import com.tushar.queuemanagementsystem.domain.repository.SlotRepository;
import com.tushar.queuemanagementsystem.domain.repository.UserAccountRepository;
import com.tushar.queuemanagementsystem.queue.RedisQueueStore;

@Service
public class AdminService {

    private final ServiceCenterRepository serviceCenterRepository;
    private final ServiceDefinitionRepository serviceDefinitionRepository;
    private final SlotRepository slotRepository;
    private final UserAccountRepository userAccountRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final AdminAssignmentRepository adminAssignmentRepository;
    private final RedisQueueStore redisQueueStore;
    private final PasswordEncoder passwordEncoder;

    public AdminService(ServiceCenterRepository serviceCenterRepository,
                        ServiceDefinitionRepository serviceDefinitionRepository,
                        SlotRepository slotRepository,
                        UserAccountRepository userAccountRepository,
                        QueueEntryRepository queueEntryRepository,
                        AdminAssignmentRepository adminAssignmentRepository,
                        RedisQueueStore redisQueueStore,
                        PasswordEncoder passwordEncoder) {
        this.serviceCenterRepository = serviceCenterRepository;
        this.serviceDefinitionRepository = serviceDefinitionRepository;
        this.slotRepository = slotRepository;
        this.userAccountRepository = userAccountRepository;
        this.queueEntryRepository = queueEntryRepository;
        this.adminAssignmentRepository = adminAssignmentRepository;
        this.redisQueueStore = redisQueueStore;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AdminUserResponse createAdminUser(CreateAdminRequest request) {
        if (userAccountRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException("Email already registered");
        }

        UserAccount admin = new UserAccount();
        admin.setFullName(request.fullName());
        admin.setEmail(request.email().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setPhone(request.phone());
        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);

        admin = userAccountRepository.save(admin);
    ServiceCenter center = serviceCenterRepository.findById(request.centerId())
        .orElseThrow(() -> new ApiException("Center not found"));

    AdminAssignment assignment = new AdminAssignment();
    assignment.setAdmin(admin);
    assignment.setCenter(center);
    adminAssignmentRepository.save(assignment);

        return new AdminUserResponse(
                admin.getId(),
                admin.getFullName(),
                admin.getEmail(),
                admin.getPhone(),
        center.getId(),
                admin.getRole(),
                admin.isEnabled()
        );
    }

    @Transactional
    public ServiceCenter createCenter(CreateCenterRequest request) {
        ServiceCenter center = new ServiceCenter();
        center.setName(request.name());
        center.setType(request.type());
        center.setAddress(request.address());
        ServiceCenter savedCenter = serviceCenterRepository.save(center);
        replicateDomainServicesToNewCenter(savedCenter);
        return savedCenter;
    }

    @Transactional
    public ServiceDefinition createService(CreateServiceRequest request) {
        String normalizedCode = request.code().trim().toUpperCase(Locale.ROOT);
        List<ServiceCenter> domainCenters = serviceCenterRepository.findByType(request.centerType());
        if (domainCenters.isEmpty()) {
            throw new ApiException("No centers found for selected domain");
        }

        ServiceDefinition result = null;
        for (ServiceCenter center : domainCenters) {
            ServiceDefinition upserted = upsertServiceForCenter(
                    center,
                    request.name(),
                    normalizedCode,
                    request.averageServiceMinutes(),
                    request.counters()
            );
            if (result == null) {
                result = upserted;
            }
        }

        return result;
    }

    private void replicateDomainServicesToNewCenter(ServiceCenter newCenter) {
        List<ServiceDefinition> domainServices = serviceDefinitionRepository.findByCenter_TypeAndActiveTrue(newCenter.getType());
        Map<String, ServiceDefinition> templatesByCode = new LinkedHashMap<>();

        for (ServiceDefinition service : domainServices) {
            if (service.getCenter().getId().equals(newCenter.getId())) {
                continue;
            }
            templatesByCode.putIfAbsent(service.getCode().toUpperCase(Locale.ROOT), service);
        }

        for (ServiceDefinition template : templatesByCode.values()) {
            upsertServiceForCenter(
                    newCenter,
                    template.getName(),
                    template.getCode().toUpperCase(Locale.ROOT),
                    template.getAverageServiceMinutes(),
                    template.getCounters()
            );
        }
    }

    private ServiceDefinition upsertServiceForCenter(ServiceCenter center,
                                                     String name,
                                                     String code,
                                                     int averageServiceMinutes,
                                                     int counters) {
        List<ServiceDefinition> centerServices = serviceDefinitionRepository.findByCenterIdAndActiveTrue(center.getId());
        for (ServiceDefinition existing : centerServices) {
            if (existing.getCode().equalsIgnoreCase(code)) {
                existing.setName(name);
                existing.setCode(code);
                existing.setAverageServiceMinutes(averageServiceMinutes);
                existing.setCounters(counters);
                existing.setActive(true);
                return serviceDefinitionRepository.save(existing);
            }
        }

        ServiceDefinition service = new ServiceDefinition();
        service.setCenter(center);
        service.setName(name);
        service.setCode(code);
        service.setAverageServiceMinutes(averageServiceMinutes);
        service.setCounters(counters);
        service.setActive(true);
        return serviceDefinitionRepository.save(service);
    }

    @Transactional
    public Slot createSlot(CreateSlotRequest request) {
        if (request.endTime().isBefore(request.startTime()) || request.endTime().equals(request.startTime())) {
            throw new ApiException("End time should be after start time");
        }

        ServiceDefinition service = serviceDefinitionRepository.findById(request.serviceId())
                .orElseThrow(() -> new ApiException("Service not found"));

        Slot slot = new Slot();
        slot.setService(service);
        slot.setSlotDate(request.slotDate());
        slot.setStartTime(request.startTime());
        slot.setEndTime(request.endTime());
        slot.setCapacity(request.capacity());
        slot.setStatus(SlotStatus.OPEN);
        return slotRepository.save(slot);
    }

    @Transactional(readOnly = true)
    public List<CenterQueueEntryResponse> getCenterQueue(Long centerId, LocalDate queueDate) {
        ServiceCenter center = serviceCenterRepository.findById(centerId)
                .orElseThrow(() -> new ApiException("Center not found"));

        return queueEntryRepository.findByCenterIdAndQueueDateOrderByEnqueuedAtAsc(centerId, queueDate)
                .stream()
                .map(entry -> mapQueueEntry(center, entry))
                .toList();
    }

    private CenterQueueEntryResponse mapQueueEntry(ServiceCenter center, QueueEntry entry) {
        int position = entry.getStatus() == QueueStatus.WAITING
                ? Math.max(redisQueueStore.getPosition(entry.getQueueKey(), entry.getId()), 0)
                : 0;

        return new CenterQueueEntryResponse(
                entry.getId(),
                entry.getTokenNumber(),
                center.getId(),
                center.getName(),
                entry.getService().getId(),
                entry.getService().getName(),
                entry.getUser().getId(),
                entry.getUser().getFullName(),
                entry.getUser().getEmail(),
                entry.getQueueKey(),
                entry.getQueueDate(),
                entry.getStatus(),
                entry.getPriority(),
                position,
                entry.getEstimatedWaitMinutes(),
                entry.getEnqueuedAt(),
                entry.getCalledAt(),
                entry.getCompletedAt()
        );
    }
}
