package com.__on_1_mentor_meet_labmetrix_internships_backend.util;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.MentorRegistrationDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.MessageRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ResetPasswordRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.StudentRegistrationDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.UserLoginDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.exception.DuplicateInputException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.exception.IllegalInputException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.exception.PatternMismatchException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.MentorUserRepository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.StudentUserRepository;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class Validation {
	private MentorUserRepository mentorUserRepository;
	private StudentUserRepository studentUserRepository;
	@Autowired
	public Validation(MentorUserRepository mentorUserRepository, StudentUserRepository studentUserRepository) {
		super();
		this.mentorUserRepository = mentorUserRepository;
		this.studentUserRepository = studentUserRepository;
	}
	private Map<String, Object> error = new LinkedHashMap<>();
	private Logger log = LoggerFactory.getLogger(Validation.class);
	// validating register of mentor
	public void registerMentor(MentorRegistrationDto mentorRegistrationDto)throws Exception{
		if(ObjectUtils.isEmpty(mentorRegistrationDto)) {
	          log.error("Validation{} : register{} : errorMessage : 'category Object/JSON shouldn't be null or empty'");		
		      error.put("MentorRegistrationDto", "category Object/JSON shouldn't be null or empty");
		      throw new IllegalArgumentException("category Object/JSON shouldn't be null or empty");
		}else {
			// validating email
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getEmail())) {
			log.error("Validation{} : register{} : errorMessage : 'Email cannot be null or empty or white space'");
			error.put("Email", "Email cannot be null or empty or white space");
			throw new IllegalInputException("Email cannot be null or empty or white space");
		}else {
			if(!Constants.EMAIL_REGEX.matches(mentorRegistrationDto.getEmail())) {
				log.error("Validation{}: userLoginValidation{} : errorMessage: 'Email pattern is not correct.'");
				error.put("email", "Email pattern is not correct");
				throw new PatternMismatchException("Email pattern is not correct");
			}
		}
		// validating full name
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getFullName())) {
			error.put("name", "name field is empty or null");
			log.error("Validation{} : registerMentor{} : errorMessage : 'Name field is empty or null' ");
			throw new IllegalArgumentException("name field is empty or null");
		}else {
			if(mentorRegistrationDto.getFullName().length() <3) {
				log.error("Validation{} : registerMentor{} : errorMessage : 'Name cannot be less than 3 alphabets'");
				error.put("name","name length min 3");
				throw new IllegalArgumentException("Name cannot be less than 3 characters");
			}
			if(mentorRegistrationDto.getFullName().length()>100) {
				error.put("name", "name length max 100");
				log.error("Validation{} : registerMentor{}: errorMessage: 'Name field cannot be more than 100 alphabets'");
				throw new IllegalArgumentException("Name cannot be more than 100 alphabets");
			}
		}
		// validating username
		
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getUsername())) {
			error.put("Username", "Username field is empty or null");
			log.error("Validation{} : registerMentor{} : errorMessage : 'Username field is empty or null' ");
			throw new IllegalArgumentException("Username field is empty or null");
		}else {
			if(!Constants.USERNAME_REGEX.matches(mentorRegistrationDto.getUsername())) {
				error.put("Username", "Username field length cannot be less than 4 character and more than 30 character");
				log.error("Validation{} : registerMentor{} : errorMessage : 'Username field length cannot be less than 4 character and more than 30 character'");
				throw new PatternMismatchException("Username field length cannot be less than 4 character and more than 30 character");
			}else {
				if(mentorUserRepository.existsByUsername(mentorRegistrationDto.getUsername())) {
					error.put("Username", "Username already exists");
					log.error("Validation{} : registerMentor{} : errorMessage : 'Username already exists'");
					throw new DuplicateInputException("Username already exists");
				}
			}
		}
		// validating password
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getPassword())) {
			log.error("Validation{}: registerMentor{} : errorMessage : 'Password cannot be null/empty/white-space'");
			error.put("Password", "Password cannot be null/empty/white-space");
			throw new IllegalArgumentException("Password cannot be null/empty/white-space");
		}else {
			if(!Constants.PASSWORD_REGEX.matches(mentorRegistrationDto.getPassword())) {
				log.error("Validation{} : registerMentor{} : errorMessage : 'password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.'");
				error.put("password", "password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
				throw new PatternMismatchException("password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
			}
		}
		
		// validating specialization
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getSpecialization())) {
			log.error("Validation{}: registerMentor{} : errorMessage : 'Specialization cannot be null/empty/white-space'");
			error.put("Password", "Specialization cannot be null/empty/white-space");
			throw new IllegalArgumentException("Specialization cannot be null/empty/white-space");
		}
		
		// validating qualifications
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getQualification())) {
			log.error("Validation{}: registerMentor{} : errorMessage : 'Qualifications cannot be null/empty/white-space'");
			error.put("Password", "Qualifications cannot be null/empty/white-space");
			throw new IllegalArgumentException("Qualifications cannot be null/empty/white-space");
		}
		// validating years of experience
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getYearsOfExperience())) {
			log.error("Validation{}: registerMentor{} : errorMessage : 'YearsOfExperience cannot be null/empty/white-space'");
			error.put("Password", "YearsOfExperience cannot be null/empty/white-space");
			throw new IllegalArgumentException("YearsOfExperience cannot be null/empty/white-space");
		}
	}
}
	// validating student registration
	
	public void validateRegisterStudent(StudentRegistrationDto mentorRegistrationDto) {
		if(ObjectUtils.isEmpty(mentorRegistrationDto)) {
	          log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'category Object/JSON shouldn't be null or empty'");		
		      error.put("MentorRegistrationDto", "category Object/JSON shouldn't be null or empty");
		      throw new IllegalArgumentException("category Object/JSON shouldn't be null or empty");
		}else {
			// validating email
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getEmail())) {
			log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'Email cannot be null or empty or white space'");
			error.put("Email", "Email cannot be null or empty or white space");
			throw new IllegalInputException("Email cannot be null or empty or white space");
		}else {
			if(!Constants.EMAIL_REGEX.matches(mentorRegistrationDto.getEmail())) {
				log.error("Validation{}: validateRegisterStudent{} : errorMessage: 'Email pattern is not correct.'");
				error.put("email", "Email pattern is not correct");
				throw new PatternMismatchException("Email pattern is not correct");
			}
		}
		// validating full name
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getFullName())) {
			error.put("name", "name field is empty or null");
			log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'Name field is empty or null' ");
			throw new IllegalArgumentException("name field is empty or null");
		}else {
			if(mentorRegistrationDto.getFullName().length() <3) {
				log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'Name cannot be less than 3 alphabets'");
				error.put("name","name length min 3");
				throw new IllegalArgumentException("Name cannot be less than 3 characters");
			}
			if(mentorRegistrationDto.getFullName().length()>100) {
				error.put("name", "name length max 100");
				log.error("Validation{} : validateRegisterStudent{}: errorMessage: 'Name field cannot be more than 100 alphabets'");
				throw new IllegalArgumentException("Name cannot be more than 100 alphabets");
			}
		}
		// validating username
		
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getUsername())) {
			error.put("Username", "Username field is empty or null");
			log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'Username field is empty or null' ");
			throw new IllegalArgumentException("Username field is empty or null");
		}else {
			if(!Constants.USERNAME_REGEX.matches(mentorRegistrationDto.getUsername())) {
				error.put("Username", "Username field length cannot be less than 4 character and more than 30 character");
				log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'Username field length cannot be less than 4 character and more than 30 character'");
				throw new PatternMismatchException("Username field length cannot be less than 4 character and more than 30 character");
			}else {
				if(studentUserRepository.existsByUsername(mentorRegistrationDto.getUsername())) {
					error.put("Username", "Username already exists");
					log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'Username already exists'");
					throw new DuplicateInputException("Username already exists");
				}
			}
		}
		// validating password
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getPassword())) {
			log.error("Validation{}: validateRegisterStudent{} : errorMessage : 'Password cannot be null/empty/white-space'");
			error.put("Password", "Password cannot be null/empty/white-space");
			throw new IllegalArgumentException("Password cannot be null/empty/white-space");
		}else {
			if(!Constants.PASSWORD_REGEX.matches(mentorRegistrationDto.getPassword())) {
				log.error("Validation{} : validateRegisterStudent{} : errorMessage : 'password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.'");
				error.put("password", "password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
				throw new PatternMismatchException("password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
			}
		}
		
		// validating specialization
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getSpecialization())) {
			log.error("Validation{}: validateRegisterStudent{} : errorMessage : 'Specialization cannot be null/empty/white-space'");
			error.put("Specialization", "Specialization cannot be null/empty/white-space");
			throw new IllegalArgumentException("Specialization cannot be null/empty/white-space");
		}
		
		// validating institution
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getInstitution())) {
			log.error("Validation{}: validateRegisterStudent{} : errorMessage : 'institution cannot be null/empty/white-space'");
			error.put("Institution", "institution cannot be null/empty/white-space");
			throw new IllegalArgumentException("institution cannot be null/empty/white-space");
		}
		// validating course
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getCourse())) {
			log.error("Validation{}: validateRegisterStudent{} : errorMessage : 'course cannot be null/empty/white-space'");
			error.put("Institution", "course cannot be null/empty/white-space");
			throw new IllegalArgumentException("course cannot be null/empty/white-space");
		}
		// validating LearningGoal
		if(ObjectUtils.isEmpty(mentorRegistrationDto.getLearningGoal())) {
			log.error("Validation{}: validateRegisterStudent{} : errorMessage : 'LearningGoal cannot be null/empty/white-space'");
			error.put("LearningGoal", "LearningGoal cannot be null/empty/white-space");
			throw new IllegalArgumentException("LearningGoal cannot be null/empty/white-space");
		}
	}	
	}
	// validating login 
	public void validateLogin(UserLoginDto loginDto) {
		if(ObjectUtils.isEmpty(loginDto)) {
			log.error("Validation{} : validateLogin{} : errorMessage : 'Category Object/JSON data cannot be null/empty/blank'");
			error.put("loginDto", "Category Object/JSON data cannot be null/empty/blank");
			throw new IllegalArgumentException("Category Object/JSON data cannot be null/empty/blank");
		}else {
			// validating email
			if(ObjectUtils.isEmpty(loginDto.getEmail())) {
				log.error("Validation{} : validateLogin{} : errorMessage : 'Email cannot be null or empty or white space'");
				error.put("Email", "Email cannot be null or empty or white space");
				throw new IllegalInputException("Email cannot be null or empty or white space");
			}else {
				if(!Constants.EMAIL_REGEX.matches(loginDto.getEmail())) {
					log.error("Validation{}: validateLogin{} : errorMessage: 'Email pattern is not correct.'");
					error.put("email", "Email pattern is not correct");
					throw new PatternMismatchException("Email pattern is not correct");
				}
			}	
			// validating password
			if(ObjectUtils.isEmpty(loginDto.getPassword())) {
				log.error("Validation{}: validateLogin{} : errorMessage : 'Password cannot be null/empty/white-space'");
				error.put("Password", "Password cannot be null/empty/white-space");
				throw new IllegalArgumentException("Password cannot be null/empty/white-space");
			}else {
				if(!Constants.PASSWORD_REGEX.matches(loginDto.getPassword())) {
					log.error("Validation{} : validateLogin{} : errorMessage : 'password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.'");
					error.put("password", "password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
					throw new PatternMismatchException("password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
				}
			}
		}
	}
	// reset password validation
	public void resetPasswordDto(ResetPasswordRequestDto resetPasswordRequestDto) {
		if(ObjectUtils.isEmpty(resetPasswordRequestDto)) {
			log.error("Validation{} : resetPasswordDto{} : errorMessage : 'Category Object/JSON data cannot be null/empty/blank'");
			error.put("resetPasswordDto", "Category Object/JSON data cannot be null/empty/blank");
			throw new IllegalArgumentException("Category Object/JSON data cannot be null/empty/blank");
		}else {
			// validating token
			if(ObjectUtils.isEmpty(resetPasswordRequestDto.getToken())) {
				log.error("Validation{} : resetPasswordDto{} : errorMessage : 'Token cannot be null/empty/blank'");
				error.put("token", "Token  cannot be null/empty/blank");
				throw new IllegalArgumentException("Token cannot be null/empty/blank");
			}else {
				if(resetPasswordRequestDto.getToken().length()>512) {
					log.error("Validation{} : resetPasswordDto{} : errorMessage : 'Token length cannot be more than 512 characters'");
					error.put("token", "Token length cannot be more than 512 characters");
					throw new PatternMismatchException("Token length cannot be more than 512 characters");
				}
			}
			// validating password
			if(ObjectUtils.isEmpty(resetPasswordRequestDto.getNewPassword())) {
				log.error("Validation{}: resetPasswordDto{} : errorMessage : 'Password cannot be null/empty/white-space'");
				error.put("Password", "Password cannot be null/empty/white-space");
				throw new IllegalArgumentException("Password cannot be null/empty/white-space");
			}else {
				if(!Constants.PASSWORD_REGEX.matches(resetPasswordRequestDto.getNewPassword())) {
					log.error("Validation{} : resetPasswordDto{} : errorMessage : 'password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.'");
					error.put("password", "password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
					throw new PatternMismatchException("password should be 8-15 characters long. It should have atleast one uppercase,one lowercase,one digit and one special character.");
				}
			}
		}
	}
	// validating message requestdto
	public void validateMessage(MessageRequestDto messageRequestDto) {
		
		if(ObjectUtils.isEmpty(messageRequestDto)) {
			log.error("Validation{} : validateMessage{} : errorMessage : 'Category Object/JSON data cannot be null/empty/blank'");
			error.put("messageRequestDto", "Category Object/JSON data cannot be null/empty/blank");
			throw new IllegalArgumentException("Category Object/JSON data cannot be null/empty/blank");
		}else {
		if(ObjectUtils.isEmpty(messageRequestDto.getSessionId())) {
			log.error("Validation{} : validateMessage{} : errorMessage : 'session Id cannot be null/empty/blank'");
			error.put("session Id","session Id cannot be null/empty/blank");
			throw new IllegalArgumentException("session Id cannot be null/empty/blank");
		}
		if(ObjectUtils.isEmpty(messageRequestDto.getClientMsgId())) {
			log.error("Validation{} : validateMessage{} : errorMessage : 'ClientMsgId cannot be null/empty/blank'");
			error.put("ClientMsgId","ClientMsgId cannot be null/empty/blank");
			throw new IllegalArgumentException("ClientMsgId cannot be null/empty/blank");
		}if(ObjectUtils.isEmpty(messageRequestDto.getContent())) {
			log.error("Validation{} : validateMessage{} : errorMessage : 'Content cannot be null/empty/blank'");
			error.put("Content","Content cannot be null/empty/blank");
			throw new IllegalArgumentException("Content cannot be null/empty/blank");
		}if(ObjectUtils.isEmpty(messageRequestDto.getLanguage())) {
			log.error("Validation{} : validateMessage{} : errorMessage : 'Language cannot be null/empty/blank'");
			error.put("Language","Language cannot be null/empty/blank");
			throw new IllegalArgumentException("Language cannot be null/empty/blank");
		}if(ObjectUtils.isEmpty(messageRequestDto.getType())) {
			log.error("Validation{} : validateMessage{} : errorMessage : 'Type cannot be null/empty/blank'");
			error.put("Type","Type cannot be null/empty/blank");
			throw new IllegalArgumentException("Type cannot be null/empty/blank");
		}
		}
	}
}