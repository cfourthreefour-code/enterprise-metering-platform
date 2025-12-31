package com.meteringplatform.repository;

import com.meteringplatform.model.QuotaLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuotaLimitRepository extends JpaRepository<QuotaLimit, Integer> {

    Optional<QuotaLimit> findByTenantIdAndServiceName(String tenantId,String serviceName);

    List<QuotaLimit> findByTenantId(String tenantId);
}
