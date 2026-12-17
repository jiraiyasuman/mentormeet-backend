package com.__on_1_mentor_meet_labmetrix_internships_backend.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.StudentPasswordResetToken;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.StudentUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.StudentTokenRepository;

import lombok.extern.slf4j.Slf4j;
@Slf4j
public class StudentCommonUtil {

	private Logger log = LoggerFactory.getLogger(MentorCommonUtil.class);
	private JavaMailSender javaMailSender;
	private StudentTokenRepository studentTokenRepository;
	@Autowired
	public StudentCommonUtil( JavaMailSender javaMailSender, StudentTokenRepository studentTokenRepository) {
		super();
		this.javaMailSender = javaMailSender;
		this.studentTokenRepository = studentTokenRepository;
	}
	public String sendPasswordResetEmail(StudentUser mentorUser) {
		try {
			String resetLink = generateResetToken(mentorUser);
			SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
			simpleMailMessage.setFrom("");
			simpleMailMessage.setTo(mentorUser.getEmail());
			simpleMailMessage.setSubject("Welcome to Labmetrix 1:1 Mentor Student Meet");
			simpleMailMessage.setText("Hello \n\n"+"Please click on this link to reset your Password:"+resetLink+". \n\n "+"Regards \n"+"Team Labmetrix");
			javaMailSender.send(simpleMailMessage);
			log.info("MentorCommonUtil{} : sendPasswordResetEmail{} : successMessage : 'Password reset mail sent to the mentor successfully'");
			return "Success";
		} catch (Exception e) {
			e.printStackTrace();
			log.error("MentorCommonUtil{} : sendPasswordResetEmail{} : errorMessage : 'Password reset mail could not be sent to the mentor successfully'",e);
			return "Error";
			// TODO: handle exception
		}
	}


	private String generateResetToken(StudentUser mentorUser) {
		// TODO Auto-generated method stub
		UUID uuid = UUID.randomUUID();
		LocalDateTime currentDateTime = LocalDateTime.now();
		LocalDateTime expiryDateTime = currentDateTime.plusMinutes(5);
		StudentPasswordResetToken mentorPasswordResetToken = new StudentPasswordResetToken();
		mentorPasswordResetToken.setStudentUser(mentorUser);
		mentorPasswordResetToken.setToken(uuid.toString());
		mentorPasswordResetToken.setExpiryDateTime(expiryDateTime);
		mentorPasswordResetToken.setCreatedAt(Instant.now());
		mentorPasswordResetToken.setCreatedBy(mentorUser.getEmail());
		mentorPasswordResetToken.setUpdatedAt(null);
		mentorPasswordResetToken.setUpdatedBy(null);
		
		StudentPasswordResetToken token = studentTokenRepository.save(mentorPasswordResetToken);
		if(token != null) {
			String endPointUrl = "https://mentormeet-frontend-three.vercel.app/template/student-forgot-password.html";
			log.info("MentorCommonUtil{} : generateResetToken{} :  successMessage : 'reset Token generated successfully'");
			return endPointUrl + "/"+ mentorPasswordResetToken.getToken();
		}
		log.error("MentorCommonUtil{} : generateResetToken{} : errorMessage : 'reset Token could not be generated successfully'");
		return null;
	}
	
	private boolean hasExpired(LocalDateTime expiryDateTime) {
		LocalDateTime currentDateTime = LocalDateTime.now();
		log.info("MentorCommonUtil{} : expiryDateTime{}: successMessage : 'expiry date time of token has been successfully generated'");
		return expiryDateTime.isAfter(currentDateTime);
	}
	
}
