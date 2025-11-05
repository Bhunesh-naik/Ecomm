package com.naik.Ecomm.repo;

import com.naik.Ecomm.model.Orders;
import com.naik.Ecomm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Orders, Long> {
    @Query("select o from Orders o join FETCH  o.user")
    List<Orders> findAllOrdersWithUsers();

    List<Orders>findByUser(User user);
}
