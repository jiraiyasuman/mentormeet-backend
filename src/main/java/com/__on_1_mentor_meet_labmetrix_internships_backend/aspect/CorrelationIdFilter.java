package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;

import java.io.IOException;
import java.util.UUID;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component @Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
        String previous=MDC.get("correlationId");
        String id=UUID.randomUUID().toString();
        try { MDC.put("correlationId",id); response.setHeader("X-Correlation-ID",id); chain.doFilter(request,response); }
        finally { if(previous==null) MDC.remove("correlationId"); else MDC.put("correlationId",previous); }
    }
}
