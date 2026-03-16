package com.srisaravana.marketing.service;

import com.srisaravana.marketing.dto.RegistrationForm;
import com.srisaravana.marketing.model.Role;
import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.repository.UserRepository;
import java.security.Principal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegistrationForm form) {
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        String phone = form.getPhoneNumber().trim();
        String gst = StringUtils.hasText(form.getGstNumber()) ? form.getGstNumber().trim().toUpperCase(Locale.ROOT) : null;
        boolean shopOwner = "SHOP_OWNER".equalsIgnoreCase(form.getAccountType());

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }
        if (userRepository.existsByPhoneNumber(phone)) {
            throw new IllegalArgumentException("Phone number is already registered");
        }
        if (shopOwner && !StringUtils.hasText(gst)) {
            throw new IllegalArgumentException("GST number is required for shop owners");
        }
        if (StringUtils.hasText(gst) && userRepository.existsByGstNumber(gst)) {
            throw new IllegalArgumentException("GST number is already registered");
        }

        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPhoneNumber(phone);
        user.setGstNumber(gst);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRoles(resolveRoles(form.getAccountType()));
        user.setDealerApproved(!shopOwner);
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getRequiredUser(Principal principal) {
        if (principal == null) {
            throw new IllegalArgumentException("Login required");
        }
        return findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public boolean hasDealerAccess(User user) {
        return user != null && user.hasDealerAccess();
    }

    public List<User> findShopOwners() {
        return userRepository.findAll().stream()
                .filter(User::isShopOwner)
                .toList();
    }

    @Transactional
    public void approveDealer(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Dealer not found"));
        user.setDealerApproved(true);
        userRepository.save(user);
    }

    private Set<Role> resolveRoles(String accountType) {
        Set<Role> roles = new HashSet<>();
        roles.add(Role.CUSTOMER);
        if ("SHOP_OWNER".equalsIgnoreCase(accountType)) {
            roles.add(Role.SHOP_OWNER);
        }
        return roles;
    }
}
