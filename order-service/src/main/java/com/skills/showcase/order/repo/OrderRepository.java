package com.skills.showcase.order.repo;

import com.skills.showcase.order.domain.ShopOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<ShopOrder, Long> {}
