package com.__on_1_mentor_meet_labmetrix_internships_backend;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

/** Optional real PostgreSQL schema test; never connects to the user's database. */
@Testcontainers(disabledWithoutDocker=true)
class SessionChatSchemaTest {
    @Container static final PostgreSQLContainer<?> db=new PostgreSQLContainer<>("postgres:16-alpine");
    @Test void constraintsAndPersistence() throws Exception {
        UUID session=UUID.randomUUID(),mentor=UUID.randomUUID(),student=UUID.randomUUID(),client=UUID.randomUUID();
        try(Connection c=DriverManager.getConnection(db.getJdbcUrl(),db.getUsername(),db.getPassword())){
            try(Statement st=c.createStatement()){
                st.execute("CREATE TABLE public.sessions(id uuid PRIMARY KEY,mentor_id uuid NOT NULL,student_id uuid NOT NULL)");
                try(InputStream in=getClass().getResourceAsStream("/db/migration/V4__create_session_messages.sql")){
                    assertNotNull(in);
                    st.execute(new String(in.readAllBytes(),StandardCharsets.UTF_8));
                }
            }
            try(PreparedStatement p=c.prepareStatement("INSERT INTO public.sessions VALUES(?,?,?)")){
                p.setObject(1,session);p.setObject(2,mentor);p.setObject(3,student);p.executeUpdate();
            }
            insert(c,"m1",session,mentor,"MENTOR",client,1);
            insert(c,"m2",session,student,"STUDENT",client,2);
            assertEquals("23505",assertThrows(SQLException.class,()->insert(c,"retry",session,mentor,"MENTOR",client,3)).getSQLState());
            assertEquals("23505",assertThrows(SQLException.class,()->insert(c,"seq",session,mentor,"MENTOR",UUID.randomUUID(),2)).getSQLState());
            assertEquals("23514",assertThrows(SQLException.class,()->insert(c,"bad",session,student,"MENTOR",UUID.randomUUID(),4)).getSQLState());
            try(Statement st=c.createStatement();ResultSet rs=st.executeQuery("SELECT relrowsecurity FROM pg_class WHERE oid='public.session_messages'::regclass")){
                assertTrue(rs.next());assertTrue(rs.getBoolean(1));
            }
        }
        try(Connection c=DriverManager.getConnection(db.getJdbcUrl(),db.getUsername(),db.getPassword());
            PreparedStatement p=c.prepareStatement("SELECT sequence,sender_role FROM public.session_messages WHERE session_id=? AND sequence>? ORDER BY sequence ASC")){
            p.setObject(1,session);p.setLong(2,0);
            try(ResultSet rs=p.executeQuery()){
                assertTrue(rs.next());assertEquals(1L,rs.getLong(1));assertEquals("MENTOR",rs.getString(2));
                assertTrue(rs.next());assertEquals(2L,rs.getLong(1));assertEquals("STUDENT",rs.getString(2));assertFalse(rs.next());
            }
        }
    }
    private static void insert(Connection c,String id,UUID session,UUID sender,String role,UUID client,long seq)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("INSERT INTO public.session_messages(id,session_id,sender_id,sender_role,client_msg_id,sequence,type,content) VALUES(?,?,?,?,?,?,'TEXT','test')")){
            p.setString(1,id);p.setObject(2,session);p.setObject(3,sender);p.setString(4,role);p.setObject(5,client);p.setLong(6,seq);p.executeUpdate();
        }
    }
}
