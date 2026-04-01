package com.tushar.queuemanagementsystem.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.tushar.queuemanagementsystem.common.ApiException;
import com.tushar.queuemanagementsystem.domain.entity.UserAccount;
import com.tushar.queuemanagementsystem.domain.repository.UserAccountRepository;

@Service
public class CurrentUserService {

    private final UserAccountRepository userAccountRepository;

    public CurrentUserService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new ApiException("User context not found");
        }
        return userAccountRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new ApiException("User not found"));
    }
}
