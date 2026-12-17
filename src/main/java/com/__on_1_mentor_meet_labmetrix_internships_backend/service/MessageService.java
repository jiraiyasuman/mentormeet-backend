package com.__on_1_mentor_meet_labmetrix_internships_backend.service;
import java.util.*;
import org.springframework.security.oauth2.jwt.Jwt;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.MessageRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Chat;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.Message;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;

public interface MessageService {
    Chat send(UUID session, UUID clientId, MessageType type, CodeLanguage language, String content, Jwt jwt);
    Message sendMessage(MessageRequestDto request, Jwt jwt);
    List<Chat> history(UUID session, long before, int limit, Jwt jwt);
    List<Chat> after(UUID session, long after, int limit, Jwt jwt);
}
