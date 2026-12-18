package com.__on_1_mentor_meet_labmetrix_internships_backend.recovery;

import java.util.*;
import java.util.concurrent.Executor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.controller.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;

public class PasswordRecoverySmoke {
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); }
    static void reject(Runnable r) {
        try { r.run(); throw new AssertionError("Request unexpectedly succeeded"); }
        catch (ResponseStatusException e) { check(e.getStatusCode().value()==400, "expected 400"); }
    }
    // Simulate existing PostgreSQL rows, recording the SQL and arguments. This
    // verifies contract/branch behavior, not PostgreSQL execution or locking.
    static final class FakeDb extends JdbcTemplate {
        UUID owner=UUID.randomUUID();
        String hash; boolean expired=false; boolean changed=false; boolean revoked=false;
        Role role=Role.MENTOR;
        String table(){return role==Role.MENTOR?"mentor_user":"student_user";}
        String reset(){return role==Role.MENTOR?"mentor_password_reset_token":"student_password_reset_token";}
        @SuppressWarnings("unchecked")
        @Override public <T> List<T> query(String sql, RowMapper<T> mapper, Object... args) {
            try {
                if(sql.contains("where email=?")) {
                    if(!args[0].equals("example@example.test")) return List.of();
                    check(sql.contains("from "+table()),"role-specific account table");
                    // Supply ResultSet using the standard JDBC proxy API.
                    java.sql.ResultSet rs=(java.sql.ResultSet)java.lang.reflect.Proxy.newProxyInstance(
                        getClass().getClassLoader(),new Class[]{java.sql.ResultSet.class},(p,m,a)->{
                            if(m.getName().equals("getObject")) return owner;
                            if(m.getName().equals("getString")) return "example@example.test";
                            return null;
                        });
                    return List.of(mapper.mapRow(rs,0));
                }
                if(sql.contains("where token=?")) {
                    check(sql.contains("from "+reset()),"role-specific reset table");
                    return hash!=null&&hash.equals(args[0])? List.of((T)owner):List.of();
                }
                if(sql.contains("where id=?")&&sql.contains("for update")) return List.of((T)owner);
                throw new AssertionError("Unexpected SQL: "+sql);
            } catch(java.sql.SQLException e){throw new AssertionError(e);}
        }
        @Override public int update(String sql,Object... args) {
            if(sql.startsWith("insert into")) {
                check(sql.contains(reset()),"reset target");
                check(sql.contains("on conflict ("+table()+")"),"unique owner rotation");
                check(((String)args[0]).matches("[0-9a-f]{64}"),"stored value hash");
                check(args[1].equals(900L),"15 minute expiry");
                hash=(String)args[0];expired=false;return 1;
            }
            if(sql.startsWith("delete from")) {
                if(expired||hash==null||!hash.equals(args[0]))return 0;
                hash=null;return 1;
            }
            if(sql.startsWith("update "+table())) {
                check(sql.contains(role==Role.MENTOR?"set password=?":"set password_hash=?"),"correct column");
                check(new BCryptPasswordEncoder().matches("NewPassword#2026",(String)args[0]),"Bcrypt value");
                changed=true;return 1;
            }
            if(sql.startsWith("update refresh_tokens")) {
                check(sql.contains(role==Role.MENTOR?"mentor_id=?":"student_id=?"),"scope refresh revoke");
                revoked=true;return 1;
            }
            throw new AssertionError("Unexpected SQL");
        }
    }
    static class FakeLimiter extends PasswordRecoveryRateLimiter {
        boolean allow=true;
        FakeLimiter(){super(null);}
        @Override public void checkIp(String ip,boolean consume){}
        @Override public boolean claimEmail(Role role,String email){return allow;}
    }
    public static void main(String[] args) {
        FakeDb db=new FakeDb();
        var store=new PasswordRecoveryStore(db,new BCryptPasswordEncoder(4),"15m");
        for (Role role:List.of(Role.MENTOR,Role.STUDENT)) {
            db.role=role;db.changed=false;db.revoked=false;
            check(store.issue(role,"missing@example.test").isEmpty(),"unknown email");
            var one=store.issue(role,"example@example.test").orElseThrow();
            check(!one.toString().contains(one.rawToken()),"redacted token");
            check(db.hash.equals(PasswordRecoveryTokens.hashToken(one.rawToken())),"hash only");
            var two=store.issue(role,"example@example.test").orElseThrow();
            reject(()->store.consume(role,one.rawToken(),"NewPassword#2026"));
            db.expired=true;
            reject(()->store.consume(role,two.rawToken(),"NewPassword#2026"));
            var three=store.issue(role,"example@example.test").orElseThrow();
            reject(()->store.consume(role,three.rawToken(),"short"));
            store.consume(role,three.rawToken(),"NewPassword#2026");
            check(db.changed&&db.revoked,"password changed and refresh tokens revoked");
            reject(()->store.consume(role,three.rawToken(),"NewPassword#2026"));
        }
        reject(()->PasswordRecoveryTokens.validatePassword("😀".repeat(20)));
        FakeLimiter limit=new FakeLimiter();
        Queue<Runnable> jobs=new ArrayDeque<>();
        Executor executor=jobs::add;
        List<String> sent=new ArrayList<>();
        List<String> recipients=new ArrayList<>();
        GmailPasswordRecoverySender gmail = new GmailPasswordRecoverySender(
                new com.fasterxml.jackson.databind.ObjectMapper(),"","","","") {
            @Override public boolean isConfigured(){return true;}
            @Override public void send(String recipient,String subject,String text){
                recipients.add(recipient); sent.add(text);
            }
        };
        PasswordRecoveryService recovery=new PasswordRecoveryService(store,limit,gmail,executor,
                "https://example.test");
        db.role=Role.MENTOR;
        recovery.request(Role.MENTOR,"missing@example.test","127.0.0.1");
        recovery.request(Role.MENTOR,"Example@Example.Test","127.0.0.1");
        check(sent.isEmpty()&&jobs.size()==2,"email processing after generic return");
        jobs.remove().run();jobs.remove().run();
        check(sent.size()==1,"one delivery only for existing account");
        check(sent.get(0).contains("/template/mentor-reset-password.html#token="),"mentor fragment URL");
        check(recipients.get(0).equals("example@example.test"),"mail to registered address");
        db.role=Role.STUDENT;
        recovery.request(Role.STUDENT,"example@example.test","127.0.0.1");
        jobs.remove().run();
        check(sent.get(1).contains("/template/student-reset-password.html#token="),"student fragment URL");
        limit.allow=false;
        recovery.request(Role.MENTOR,"example@example.test","127.0.0.1");
        check(jobs.isEmpty(),"cooldown suppresses duplicate");
        check(!new ResetPasswordRequestDto("secret","NewPassword#2026").toString().contains("secret"),"DTO redacted");
        check(!new ForgotPasswordRequestDto("secret@example.test").toString().contains("secret"),"request DTO redacted");
        var unconfigured = new GmailPasswordRecoverySender(new com.fasterxml.jackson.databind.ObjectMapper(),"","","","");
        try {
            new PasswordRecoveryService(store,limit,unconfigured,executor,"https://example.test")
                .request(Role.MENTOR,"missing@example.test","127.0.0.1");
            throw new AssertionError("missing Gmail settings should fail");
        } catch(ResponseStatusException e) {
            check(e.getStatusCode().value()==503,"missing Gmail config 503");
        }

        jakarta.servlet.http.HttpServletRequest http = (jakarta.servlet.http.HttpServletRequest)
            java.lang.reflect.Proxy.newProxyInstance(PasswordRecoverySmoke.class.getClassLoader(),
                new Class[]{jakarta.servlet.http.HttpServletRequest.class}, (object, method, params) ->
                    method.getName().equals("getRemoteAddr") ? "127.0.0.1" : null);
        var mentorController = new MentorPasswordResetController((t,p)->{}, recovery);
        var studentController = new StudentPasswordResetController((t,p)->{}, recovery);
        var a = mentorController.forgot(new ForgotPasswordRequestDto("example@example.test"),http);
        var b = studentController.forgot(new ForgotPasswordRequestDto("unknown@example.test"),http);
        check(a.getStatusCode().value()==202 && b.getStatusCode().value()==202,"both forgot routes return 202");
        check(a.getBody().equals(b.getBody()),"identical existing/missing responses");
        try {
            for (Class<?> controller : List.of(MentorPasswordResetController.class,StudentPasswordResetController.class)) {
                var mapping=controller.getDeclaredMethod("forgot",ForgotPasswordRequestDto.class,jakarta.servlet.http.HttpServletRequest.class)
                    .getAnnotation(org.springframework.web.bind.annotation.PostMapping.class);
                check(Arrays.asList(mapping.value()).contains("/forgot-password"),"POST mapping");
            }
        } catch(ReflectiveOperationException exception){throw new AssertionError(exception);}

        System.out.println("PASS: both roles, hash storage, rotation, expiry, one-time use, password validation, BCrypt, refresh revocation SQL, asynchronous mail, generic unknown-account handling, cooldown, fragment URL, DTO redaction (mock JDBC/Gmail/Redis).");
    }
}
