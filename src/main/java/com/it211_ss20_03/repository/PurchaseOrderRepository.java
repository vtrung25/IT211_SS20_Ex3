package com.it211_ss20_03.repository;

import com.it211_ss20_03.entity.AppUser;
import com.it211_ss20_03.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    List<PurchaseOrder> findAllByUser(AppUser user);
}