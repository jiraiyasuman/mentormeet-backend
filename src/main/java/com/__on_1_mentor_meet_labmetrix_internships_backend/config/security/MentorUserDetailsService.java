package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;


import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.UserStatus;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.MentorUserRepository;

import java.util.Locale;

@Service
public class MentorUserDetailsService
        implements UserDetailsService {

    private final MentorUserRepository mentorRepository;
    

    @Autowired
    public MentorUserDetailsService(MentorUserRepository mentorRepository) {
		super();
		this.mentorRepository = mentorRepository;
	}


	@Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        MentorUser mentor = mentorRepository
                .findByUsername(
                    username.trim().toLowerCase(Locale.ROOT)
                )
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Invalid credentials"
                    )
                );

        return User.builder()

                .username(mentor.getUsername())

                .password(mentor.getPasswordHash())

                .roles("MENTOR")

                .disabled(
                    mentor.getStatus() != UserStatus.ACTIVE
                )

                .accountLocked(
                    mentor.getStatus() == UserStatus.LOCKED
                )

                .build();
    }
}
