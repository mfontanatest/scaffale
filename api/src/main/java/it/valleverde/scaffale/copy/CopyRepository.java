package it.valleverde.scaffale.copy;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class CopyRepository {

    private final JdbcClient jdbc;

    CopyRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<BookCopy> findByBook(String isbn) {
        return jdbc.sql("""
                        select inventory_number, isbn, shelf, status from book_copy
                        where isbn = :isbn order by inventory_number""")
                .param("isbn", isbn)
                .query(BookCopy.class)
                .list();
    }

    public Optional<BookCopy> find(String inventoryNumber) {
        return jdbc.sql("select inventory_number, isbn, shelf, status from book_copy where inventory_number = :number")
                .param("number", inventoryNumber)
                .query(BookCopy.class)
                .optional();
    }

    public void insert(BookCopy copy) {
        jdbc.sql("""
                        insert into book_copy (inventory_number, isbn, shelf, status)
                        values (:number, :isbn, :shelf, :status)""")
                .param("number", copy.inventoryNumber())
                .param("isbn", copy.isbn())
                .param("shelf", copy.shelf())
                .param("status", copy.status().name())
                .update();
    }

    public void setStatus(String inventoryNumber, CopyStatus status) {
        jdbc.sql("update book_copy set status = :status where inventory_number = :number")
                .param("status", status.name())
                .param("number", inventoryNumber)
                .update();
    }
}
