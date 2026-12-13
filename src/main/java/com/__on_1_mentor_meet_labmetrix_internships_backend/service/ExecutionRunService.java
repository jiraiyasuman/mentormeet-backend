package com.__on_1_mentor_meet_labmetrix_internships_backend.service;
import java.util.*; import java.time.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.http.HttpStatus; import org.springframework.web.server.ResponseStatusException; import org.springframework.data.domain.*; import org.springframework.security.oauth2.jwt.Jwt; import lombok.RequiredArgsConstructor; import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Run;
public interface ExecutionRunService {
Run queue(UUID session,CodeLanguage language,Jwt jwt); Run get(UUID id,Jwt jwt);
}
