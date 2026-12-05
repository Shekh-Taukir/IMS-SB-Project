package com.tsTech.practice.IMS_v2.security.service;

import com.tsTech.practice.IMS_v2.common.exception.DuplicateResourceException;
import com.tsTech.practice.IMS_v2.common.exception.ResourceNotFoundException;
import com.tsTech.practice.IMS_v2.security.dto.request.SignupRequest;
import com.tsTech.practice.IMS_v2.security.dto.response.UserMstResponse;
import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import com.tsTech.practice.IMS_v2.security.mapper.UserMstMapper;
import com.tsTech.practice.IMS_v2.security.repository.UserMstRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/// /////////////////////////////////////////////
//
// Name: User Mst Service
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)
// v1.1 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// /////////////////////////////////////////////

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserMstService implements UserDetailsService {

    private final UserMstRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMstMapper userMstMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("loadUserByUsername | fetching employee based on user email: {}", username);
        return userRepository.findByEmail(username)
                             .orElseThrow(() -> new ResourceNotFoundException("User", username));
    }

    public UserMst loadUserById(Long userId) {
        log.debug("loadUserById | fetching employee based on user id: {}", userId);
        return userRepository.findById(userId)
                             .orElseThrow(() -> new ResourceNotFoundException("UserRecord", userId));
    }

    @Transactional
    public UserMstResponse signupUser(SignupRequest request) {
        log.debug("signupUser | signing up new user for email: {}", request.email());

        //Checks that if new user's email is already present or not, if present then raise an duplicate exception
        if (userRepository.existsByEmail(request.email())) {
            log.error("signupUser | User with ths email already exists in system: {}", request.email());
            throw new DuplicateResourceException("User with this email already exists", "DUPLICATE_USER_EMAIL");
        }

        //Creates a new user obj with password encoding
        UserMst user = UserMst
                .builder()
                .email(request.email())
                .name(request.name())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
//                .isActive(true) //this needs to be commented because have used @Builder.Default in isActive field
                .build();

        UserMst savedUser = userRepository.save(user);
        log.trace("signupUser | User signed up of email: {}", request.email());

        //turns into UserMstResponse, and return it.
        return new UserMstResponse(
                savedUser.getId(), savedUser.getEmail(), savedUser.getName(),
                savedUser.getRole(), savedUser.getIsActive()
        );
    }

    //Start Dec 04, 2026 TaukirS (ER 1026 - role based authentication setup)
    public List<UserMstResponse> getUsersList() {
        log.debug("getUsersList  | fetching users");
        return userMstMapper.toResponseList(
                userRepository.findAll()
        );
    }
    //End Dec 04, 2026 TaukirS (ER 1026 - role based authentication setup)
}
