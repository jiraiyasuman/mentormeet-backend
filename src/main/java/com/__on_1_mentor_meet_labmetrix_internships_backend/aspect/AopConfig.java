package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
@Configuration
@EnableAspectJAutoProxy(proxyTargetClass=true)
public class AopConfig {}