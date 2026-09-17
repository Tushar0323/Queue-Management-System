package com.tushar.queuemanagementsystem.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.tushar.queuemanagementsystem.model.ServiceCenter;
import com.tushar.queuemanagementsystem.model.ServiceDefinition;
import com.tushar.queuemanagementsystem.model.UserAccount;
import com.tushar.queuemanagementsystem.model.enums.CenterType;
import com.tushar.queuemanagementsystem.model.enums.UserRole;
import com.tushar.queuemanagementsystem.repository.ServiceCenterRepository;
import com.tushar.queuemanagementsystem.repository.ServiceDefinitionRepository;
import com.tushar.queuemanagementsystem.repository.UserAccountRepository;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    CommandLineRunner seedServiceCenters(ServiceCenterRepository serviceCenterRepository,
                                         ServiceDefinitionRepository serviceDefinitionRepository,
                                         UserAccountRepository userAccountRepository,
                                         PasswordEncoder passwordEncoder,
                                         JdbcTemplate jdbcTemplate) {
        return args -> {
            refreshCenterTypeCheckConstraint(jdbcTemplate);
            
            // Only seed admin users if explicitly enabled via environment variable
            if ("true".equalsIgnoreCase(System.getenv("SEED_ADMIN_USERS"))) {
                ensureAdminUser(userAccountRepository, passwordEncoder);
                ensureSuperAdminUser(userAccountRepository, passwordEncoder);
                log.info("Admin users seeded from DataSeeder");
            } else {
                log.info("Admin user seeding disabled (set SEED_ADMIN_USERS=true to enable)");
            }

            ServiceCenter delhiRto = ensureCenter(serviceCenterRepository, "Delhi - Sarai Kale Khan RTO Office", CenterType.RTO, "Delhi - Sarai Kale Khan RTO Office");
            ServiceCenter mumbaiRto = ensureCenter(serviceCenterRepository, "Mumbai - Andheri RTO Office", CenterType.RTO, "Mumbai - Andheri RTO Office");

            ServiceCenter delhiSbi = ensureCenter(serviceCenterRepository, "Delhi - SBI Connaught Place Branch", CenterType.BANKING, "Delhi - SBI Connaught Place Branch");
            ServiceCenter blrHdfc = ensureCenter(serviceCenterRepository, "Bangalore - HDFC Indiranagar Branch", CenterType.BANKING, "Bangalore - HDFC Indiranagar Branch");

            ServiceCenter delhiAiims = ensureCenter(serviceCenterRepository, "Delhi - AIIMS Hospital", CenterType.HOSPITAL, "Delhi - AIIMS Hospital");
            ServiceCenter chennaiApollo = ensureCenter(serviceCenterRepository, "Chennai - Apollo Hospital", CenterType.HOSPITAL, "Chennai - Apollo Hospital");

            ServiceCenter kashmereGateDtc = ensureCenter(serviceCenterRepository, "Delhi - Kashmere Gate ISBT Pass Center", CenterType.DTC_BUS_PASS, "Delhi - Kashmere Gate ISBT Pass Center");
            ServiceCenter nehruPlaceDtc = ensureCenter(serviceCenterRepository, "Delhi - Nehru Place DTC Office", CenterType.DTC_BUS_PASS, "Delhi - Nehru Place DTC Office");

            ServiceCenter hauzKhasSdm = ensureCenter(serviceCenterRepository, "Delhi - Hauz Khas SDM Office", CenterType.SDM_OFFICE, "Delhi - Hauz Khas SDM Office");
            ServiceCenter gomtiNagarSdm = ensureCenter(serviceCenterRepository, "Lucknow - Gomti Nagar SDM Office", CenterType.SDM_OFFICE, "Lucknow - Gomti Nagar SDM Office");

            ensureService(serviceDefinitionRepository, delhiRto, "Driving License Application", "DLA", 12, 2);
            ensureService(serviceDefinitionRepository, delhiRto, "Vehicle Registration", "VR", 15, 2);
            ensureService(serviceDefinitionRepository, delhiRto, "Driving Test Slot Booking", "DTSB", 10, 2);
            ensureService(serviceDefinitionRepository, delhiRto, "RC Transfer", "RCT", 12, 2);

            ensureService(serviceDefinitionRepository, mumbaiRto, "Learner License", "LL", 10, 2);
            ensureService(serviceDefinitionRepository, mumbaiRto, "Permanent License Renewal", "PLR", 12, 2);
            ensureService(serviceDefinitionRepository, mumbaiRto, "Vehicle Fitness Certificate", "VFC", 15, 2);
            ensureService(serviceDefinitionRepository, mumbaiRto, "Duplicate RC", "DRC", 10, 2);

            ensureService(serviceDefinitionRepository, delhiSbi, "Account Opening", "AO", 12, 3);
            ensureService(serviceDefinitionRepository, delhiSbi, "Cash Deposit/Withdrawal", "CDW", 8, 4);
            ensureService(serviceDefinitionRepository, delhiSbi, "KYC Update", "KYC", 10, 2);
            ensureService(serviceDefinitionRepository, delhiSbi, "Loan Inquiry", "LI", 15, 2);

            ensureService(serviceDefinitionRepository, blrHdfc, "Net Banking Support", "NBS", 8, 2);
            ensureService(serviceDefinitionRepository, blrHdfc, "Debit/Credit Card Services", "DCCS", 10, 2);
            ensureService(serviceDefinitionRepository, blrHdfc, "FD/RD Opening", "FDRD", 12, 2);
            ensureService(serviceDefinitionRepository, blrHdfc, "Home Loan Consultation", "HLC", 15, 2);

            ensureService(serviceDefinitionRepository, delhiAiims, "OPD Registration", "OPDR", 8, 5);
            ensureService(serviceDefinitionRepository, delhiAiims, "Doctor Consultation", "DOC", 12, 6);
            ensureService(serviceDefinitionRepository, delhiAiims, "Lab Test Booking", "LTB", 10, 3);
            ensureService(serviceDefinitionRepository, delhiAiims, "Emergency Services", "ER", 5, 2);

            ensureService(serviceDefinitionRepository, chennaiApollo, "Specialist Consultation", "SC", 15, 4);
            ensureService(serviceDefinitionRepository, chennaiApollo, "Health Checkup Packages", "HCP", 20, 3);
            ensureService(serviceDefinitionRepository, chennaiApollo, "Pharmacy Services", "PS", 7, 2);
            ensureService(serviceDefinitionRepository, chennaiApollo, "Admission/Discharge", "AD", 12, 2);

            ensureService(serviceDefinitionRepository, kashmereGateDtc, "New Bus Pass Issuance", "NBPI", 10, 2);
            ensureService(serviceDefinitionRepository, kashmereGateDtc, "Student Pass", "SP", 8, 2);
            ensureService(serviceDefinitionRepository, kashmereGateDtc, "Senior Citizen Pass", "SCP", 8, 2);
            ensureService(serviceDefinitionRepository, kashmereGateDtc, "Pass Renewal", "PR", 8, 2);

            ensureService(serviceDefinitionRepository, nehruPlaceDtc, "General Bus Pass", "GBP", 8, 2);
            ensureService(serviceDefinitionRepository, nehruPlaceDtc, "Monthly Pass Renewal", "MPR", 8, 2);
            ensureService(serviceDefinitionRepository, nehruPlaceDtc, "Lost Pass Reissue", "LPR", 10, 2);
            ensureService(serviceDefinitionRepository, nehruPlaceDtc, "Pass Inquiry", "PI", 6, 2);

            ensureService(serviceDefinitionRepository, hauzKhasSdm, "Income Certificate", "INC", 12, 2);
            ensureService(serviceDefinitionRepository, hauzKhasSdm, "Caste Certificate", "CC", 12, 2);
            ensureService(serviceDefinitionRepository, hauzKhasSdm, "Domicile Certificate", "DC", 12, 2);
            ensureService(serviceDefinitionRepository, hauzKhasSdm, "Marriage Registration", "MR", 15, 2);

            ensureService(serviceDefinitionRepository, gomtiNagarSdm, "Birth Certificate", "BC", 10, 2);
            ensureService(serviceDefinitionRepository, gomtiNagarSdm, "Death Certificate", "DTC", 10, 2);
            ensureService(serviceDefinitionRepository, gomtiNagarSdm, "Arms License Application", "ALA", 18, 2);
            ensureService(serviceDefinitionRepository, gomtiNagarSdm, "Land Record Verification", "LRV", 15, 2);

            syncDomainServicesAcrossCenters(serviceCenterRepository, serviceDefinitionRepository);
        };
    }

    private void ensureAdminUser(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        String email = "admin01@gmail.com";
        UserAccount admin = userAccountRepository.findByEmailIgnoreCase(email).orElseGet(UserAccount::new);
        admin.setFullName("Admin");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setPhone("9876543210");
        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);
        userAccountRepository.save(admin);
    }

    private void ensureSuperAdminUser(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        String email = "superadmin01@gmail.com";
        UserAccount superAdmin = userAccountRepository.findByEmailIgnoreCase(email).orElseGet(UserAccount::new);
        superAdmin.setFullName("Super Admin");
        superAdmin.setEmail(email);
        superAdmin.setPasswordHash(passwordEncoder.encode("superadmin123"));
        superAdmin.setPhone("9123456789");
        superAdmin.setRole(UserRole.SUPER_ADMIN);
        superAdmin.setEnabled(true);
        userAccountRepository.save(superAdmin);
    }

    private ServiceCenter ensureCenter(ServiceCenterRepository serviceCenterRepository,
                                       String name,
                                       CenterType type,
                                       String address) {
        return serviceCenterRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            ServiceCenter center = new ServiceCenter();
            center.setName(name);
            center.setType(type);
            center.setAddress(address);
            center.setActive(true);
            return serviceCenterRepository.save(center);
        });
    }

    private void ensureService(ServiceDefinitionRepository serviceDefinitionRepository,
                               ServiceCenter center,
                               String name,
                               String code,
                               int averageMinutes,
                               int counters) {
        if (serviceDefinitionRepository.existsByCenterIdAndCodeIgnoreCase(center.getId(), code)) {
            return;
        }

        ServiceDefinition service = new ServiceDefinition();
        service.setCenter(center);
        service.setName(name);
        service.setCode(code);
        service.setAverageServiceMinutes(averageMinutes);
        service.setCounters(counters);
        service.setActive(true);
        serviceDefinitionRepository.save(service);
    }

    private void refreshCenterTypeCheckConstraint(JdbcTemplate jdbcTemplate) {
        String sql = """
                DO $$
                BEGIN
                    IF EXISTS (
                        SELECT 1
                        FROM pg_constraint c
                        JOIN pg_class t ON c.conrelid = t.oid
                        WHERE t.relname = 'service_centers'
                          AND c.conname = 'service_centers_type_check'
                    ) THEN
                        ALTER TABLE service_centers DROP CONSTRAINT service_centers_type_check;
                    END IF;

                    ALTER TABLE service_centers
                    ADD CONSTRAINT service_centers_type_check
                    CHECK (type IN ('HOSPITAL', 'RTO', 'PASSPORT_OFFICE', 'SDM_OFFICE', 'BANKING', 'DTC_BUS_PASS'));
                END $$;
                """;

        try {
            jdbcTemplate.execute(sql);
        } catch (Exception ex) {
            log.warn("Could not refresh service_centers type check constraint: {}", ex.getMessage());
        }
    }

    private void syncDomainServicesAcrossCenters(ServiceCenterRepository serviceCenterRepository,
                                                 ServiceDefinitionRepository serviceDefinitionRepository) {
        for (CenterType type : CenterType.values()) {
            List<ServiceCenter> centers = serviceCenterRepository.findByType(type);
            if (centers.isEmpty()) {
                continue;
            }

            Map<String, DomainServiceTemplate> templates = new LinkedHashMap<>();
            List<ServiceDefinition> domainServices = serviceDefinitionRepository.findByCenter_TypeAndActiveTrue(type);
            for (ServiceDefinition service : domainServices) {
                String code = service.getCode().toUpperCase(Locale.ROOT);
                templates.putIfAbsent(code, new DomainServiceTemplate(
                        service.getName(),
                        code,
                        service.getAverageServiceMinutes(),
                        service.getCounters()
                ));
            }

            if (templates.isEmpty()) {
                continue;
            }

            for (ServiceCenter center : centers) {
                for (DomainServiceTemplate template : templates.values()) {
                    if (!serviceDefinitionRepository.existsByCenterIdAndCodeIgnoreCase(center.getId(), template.code())) {
                        ServiceDefinition service = new ServiceDefinition();
                        service.setCenter(center);
                        service.setName(template.name());
                        service.setCode(template.code());
                        service.setAverageServiceMinutes(template.averageServiceMinutes());
                        service.setCounters(template.counters());
                        service.setActive(true);
                        serviceDefinitionRepository.save(service);
                    }
                }
            }
        }
    }

    private record DomainServiceTemplate(String name, String code, int averageServiceMinutes, int counters) {
    }
}


