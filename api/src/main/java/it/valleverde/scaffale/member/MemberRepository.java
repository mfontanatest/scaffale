package it.valleverde.scaffale.member;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MemberRepository {

    private final JdbcClient jdbc;

    MemberRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Member> find(String cardNumber) {
        return jdbc.sql("""
                        select card_number, first_name, last_name, email, registered_on
                        from member where card_number = :card""")
                .param("card", cardNumber)
                .query(Member.class)
                .optional();
    }

    public void insert(Member member) {
        jdbc.sql("""
                        insert into member (card_number, first_name, last_name, email, registered_on)
                        values (:card, :firstName, :lastName, :email, :registeredOn)""")
                .param("card", member.cardNumber())
                .param("firstName", member.firstName())
                .param("lastName", member.lastName())
                .param("email", member.email())
                .param("registeredOn", member.registeredOn())
                .update();
    }
}
