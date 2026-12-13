package com.__on_1_mentor_meet_labmetrix_internships_backend.util;

public class Constants {

	
	public static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\\\.[a-zA-Z]{2,6}$";
	public static final String MOBILE_NUMBER_REGEX = "^[7-9][0-9]{9}$";
	public static final String USERNAME_REGEX= "^[a-zA-Z0-9_]{4,30}$";	
	public static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\\\d)(?=.*[^a-zA-Z0-9\\\\s])\\\\S{8,15}$";
	public static final String DEFAULT_PAGE_NO="0";
	public static final String DEFAULT_PAGE_SIZE="50";
}
