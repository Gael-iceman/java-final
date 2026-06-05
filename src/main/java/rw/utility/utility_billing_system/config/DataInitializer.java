package rw.utility.utility_billing_system.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rw.utility.utility_billing_system.common.Status;
import rw.utility.utility_billing_system.model.AppUser;
import rw.utility.utility_billing_system.model.Customer;
import rw.utility.utility_billing_system.model.Role;
import rw.utility.utility_billing_system.repository.CustomerRepository;
import rw.utility.utility_billing_system.repository.RoleRepository;
import rw.utility.utility_billing_system.repository.UserRepository;
import rw.utility.utility_billing_system.security.RoleName;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String ADMIN_FULL_NAMES = "System Admin";
    private static final String ADMIN_EMAIL = "admin@utility.rw";
    private static final String ADMIN_PHONE = "+250788123456";
    private static final String DEMO_PASSWORD = "ICEman123";
    private static final String DEMO_PASSWORD_HASH = "$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository,
                           CustomerRepository customerRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByName(roleName).orElseGet(() -> {
                Role role = new Role();
                role.setName(roleName);
                return roleRepository.save(role);
            });
        }

        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN was not initialized"));
        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("ROLE_CUSTOMER was not initialized"));

        AppUser admin = userRepository.findByEmail(ADMIN_EMAIL).orElseGet(AppUser::new);
        admin.setFullNames(ADMIN_FULL_NAMES);
        admin.setEmail(ADMIN_EMAIL);
        admin.setPhoneNumber(ADMIN_PHONE);
        admin.setPassword(DEMO_PASSWORD_HASH);
        admin.setStatus(Status.ACTIVE);
        admin.setRole(adminRole);
        userRepository.save(admin);

        syncCustomerLoginAccounts(customerRole);

        log.info("============================================================");
        log.info("SEEDED PERMANENT ADMIN ACCOUNT");
        log.info("Admin email: {}", ADMIN_EMAIL);
        log.info("Admin password: {}", DEMO_PASSWORD);
        log.info("Use these credentials in Swagger /api/auth/login, then Authorize with Bearer token.");
        log.info("============================================================");
    }

    private void syncCustomerLoginAccounts(Role customerRole) {
        customerRepository.findAll().forEach(customer -> syncCustomerLoginAccount(customer, customerRole));
    }

    private void syncCustomerLoginAccount(Customer customer, Role customerRole) {
        userRepository.findByEmail(customer.getEmail()).ifPresentOrElse(user -> {
            if (user.getRole() != null && user.getRole().getName() != RoleName.ROLE_CUSTOMER) {
                log.warn("Customer profile email {} belonged to non-customer role {}. Converting it to ROLE_CUSTOMER to keep customer/login data consistent.",
                        customer.getEmail(), user.getRole().getName());
            }

            user.setFullNames(customer.getFullNames());
            setUserPhoneIfAvailable(user, customer.getPhoneNumber());
            user.setStatus(customer.getStatus());
            user.setRole(customerRole);
            userRepository.save(user);
        }, () -> createMissingCustomerUser(customer, customerRole));
    }

    private void createMissingCustomerUser(Customer customer, Role customerRole) {
        if (userRepository.findByPhoneNumber(customer.getPhoneNumber()).isPresent()) {
            log.warn("Could not create missing customer login for {} because phone {} already belongs to another user.",
                    customer.getEmail(), customer.getPhoneNumber());
            return;
        }

        AppUser user = new AppUser();
        user.setFullNames(customer.getFullNames());
        user.setEmail(customer.getEmail());
        user.setPhoneNumber(customer.getPhoneNumber());
        user.setPassword(DEMO_PASSWORD_HASH);
        user.setStatus(customer.getStatus());
        user.setRole(customerRole);
        userRepository.save(user);
        log.warn("Created missing ROLE_CUSTOMER login for {} with the default repair password.",
                customer.getEmail());
    }

    private void setUserPhoneIfAvailable(AppUser user, String phoneNumber) {
        userRepository.findByPhoneNumber(phoneNumber)
                .filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresentOrElse(existing -> log.warn(
                                "Could not sync phone {} to user {} because it already belongs to user id {}.",
                                phoneNumber, user.getEmail(), existing.getId()),
                        () -> user.setPhoneNumber(phoneNumber));
    }
}
