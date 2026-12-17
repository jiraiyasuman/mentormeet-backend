package com.__on_1_mentor_meet_labmetrix_internships_backend.check;
import java.lang.reflect.Method;

import org.antlr.v4.runtime.*;
import org.hibernate.grammars.hql.HqlLexer;
import org.hibernate.grammars.hql.HqlParser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.parser.PartTree;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.SessionFeedbackRepository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.SessionFeedback;
public class FeedbackQueryCheck {
 public static void main(String... args) {
   for(Method m:SessionFeedbackRepository.class.getDeclaredMethods()) {
     Query q=m.getAnnotation(Query.class);
     if(q==null) {new PartTree(m.getName(),SessionFeedback.class);continue;}
     var lexer=new HqlLexer(CharStreams.fromString(q.value()));
     var parser=new HqlParser(new CommonTokenStream(lexer));
     parser.setErrorHandler(new BailErrorStrategy());
     parser.statement();
     if(parser.getNumberOfSyntaxErrors()!=0)throw new AssertionError(q.value());
   }
   System.out.println("PASS: JPQL grammar and derived repository property paths.");
 }
}
