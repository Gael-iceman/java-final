package rw.utility.utility_billing_system.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.utility.utility_billing_system.common.ApiException;
import rw.utility.utility_billing_system.common.Status;
import rw.utility.utility_billing_system.dto.AuthDtos.AuthResponse;
import rw.utility.utility_billing_system.dto.AuthDtos.CreateUserRequest;
import rw.utility.utility_billing_system.dto.AuthDtos.LoginRequest;
import rw.utility.utility_billing_system.dto.AuthDtos.SignupRequest;
import rw.utility.utility_billing_system.dto.AuthDtos.UserResponse;
import rw.utility.utility_billing_system.dto.AuthDtos.UserStatusUpdateRequest;
import rw.utility.utility_billing_system.model.AppUser;
import rw.utility.utility_billing_system.model.Customer;
import rw.utility.utility_billing_system.repository.CustomerRepository;
import rw.utility.utility_billing_system.repository.RoleRepository;
import rw.utility.utility_billing_system.repository.UserRepository;
import rw.utility.utility_billing_system.security.CustomUserDetailsService;
import rw.utility.utility_billing_system.security.JwtService;
import rw.utility.utility_billing_system.security.RoleName;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, CustomerRepository customerRepository,
                       RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException("Email already registered");
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new ApiException("Phone number already registered");
        }
        if (customerRepository.existsByNationalId(request.nationalId())) {
            throw new ApiException("National ID already exists");
        }
        if (customerRepository.existsByEmail(request.email())) {
            throw new ApiException("Customer email already exists");
        }
        if (customerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new ApiException("Customer phone already exists");
        }

        AppUser user = new AppUser();
        user.setFullNames(request.fullNames());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setStatus(Status.INACTIVE);
        user.setRole(roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new ApiException("Role not found")));
        userRepository.save(user);

        Customer customer = new Customer();
        customer.setFullNames(request.fullNames());
        customer.setNationalId(request.nationalId());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setAddress(request.address());
        customer.setStatus(Status.INACTIVE);
        customerRepository.save(customer);

        return new AuthResponse(
                null,
                user.getEmail(),
                user.getRole().getName().name(),
                user.getStatus(),
                "Registration submitted. Wait for an admin to approve and activate your customer account before login.");
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (request.role() == RoleName.ROLE_CUSTOMER) {
            throw new ApiException("Customer accounts must be created through public signup");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException("Email already registered");
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new ApiException("Phone number already registered");
        }
        if (customerRepository.existsByEmail(request.email())) {
            throw new ApiException("Email already belongs to a customer profile");
        }
        if (customerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new ApiException("Phone number already belongs to a customer profile");
        }

        AppUser user = new AppUser();
        user.setFullNames(request.fullNames());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setStatus(Status.ACTIVE);
        user.setRole(roleRepository.findByName(request.role())
                .orElseThrow(() -> new ApiException("Role not found")));
        return toUserResponse(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        userRepository.findByEmail(request.email())
                .filter(user -> user.getStatus() == Status.INACTIVE)
                .ifPresent(user -> {
                    if (user.getRole().getName() == RoleName.ROLE_CUSTOMER) {
                        throw new DisabledException("Your customer account has not yet been activated. Please wait patiently for the admin to approve you.");
                    }
                    throw new DisabledException("Your account is inactive. Please contact the admin to reactivate your access.");
                });
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        var userDetails = userDetailsService.loadUserByUsername(request.email());
        var user = userRepository.findByEmail(request.email()).orElseThrow();
        return new AuthResponse(
                jwtService.generateToken(userDetails),
                request.email(),
                user.getRole().getName().name(),
                user.getStatus(),
                "Login successful");
    }

    public java.util.List<UserResponse> getUsers() {
        return userRepository.findAllByOrderByIdAsc().stream()
                .map(this::toUserResponse)
                .toList();
    }

    public UserResponse getUser(Long userId) {
        return userRepository.findById(userId)
                .map(this::toUserResponse)
                .orElseThrow(() -> new ApiException("User not found"));
    }

    @Transactional
    public UserResponse updateUserStatus(Long userId, UserStatusUpdateRequest request) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found"));
        user.setStatus(request.status());
        AppUser savedUser = userRepository.save(user);
        if (savedUser.getRole().getName() == RoleName.ROLE_CUSTOMER) {
            customerRepository.findByEmail(savedUser.getEmail()).ifPresent(customer -> {
                customer.setStatus(request.status());
                customerRepository.save(customer);
            });
        }
        return toUserResponse(savedUser);
    }

    private UserResponse toUserResponse(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getFullNames(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getStatus(),
                user.getRole().getName()
        );
    }
}
