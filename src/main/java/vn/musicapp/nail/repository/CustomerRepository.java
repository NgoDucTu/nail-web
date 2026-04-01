package vn.musicapp.nail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.musicapp.nail.entity.Customer;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    // Tìm kiếm theo tên / số điện thoại / email
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.name)  LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Customer> search(@Param("search") String search);
}
