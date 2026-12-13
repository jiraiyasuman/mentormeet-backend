package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.StudentUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.UserStatus;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.StudentUserRepository;

import java.util.Locale;

@Service
public class StudentUserDetailsService
        implements UserDetailsService {

    private final StudentUserRepository studentRepository;
    

    @Autowired
    public StudentUserDetailsService(StudentUserRepository studentRepository) {
		super();
		this.studentRepository = studentRepository;
	}


	@Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        String normalizedUsername = username
                .trim()
                .toLowerCase(Locale.ROOT);

        StudentUser student = studentRepository
                .findByUsername(normalizedUsername)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Invalid credentials"
                    )
                );

        return User.builder()

                .username(student.getUsername())

                .password(student.getPasswordHash())

                .roles("STUDENT")

                .disabled(
                    student.getStatus() != UserStatus.ACTIVE
                )

                .accountLocked(
                    student.getStatus() == UserStatus.LOCKED
                )

                .build();
    }
}
