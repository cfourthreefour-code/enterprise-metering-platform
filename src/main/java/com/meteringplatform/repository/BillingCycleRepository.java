package com.meteringplatform.repository;

import com.meteringplatform.model.BillingCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillingCycleRepository extends JpaRepository<BillingCycle,Integer> {

}
