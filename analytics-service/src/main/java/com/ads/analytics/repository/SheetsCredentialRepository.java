package com.ads.analytics.repository;

import com.ads.analytics.entity.SheetsCredential;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SheetsCredentialRepository extends JpaRepository<SheetsCredential, Long> {

  Optional<SheetsCredential> findByRequestEmail(String requestEmail);

  void deleteByRequestEmail(String requestEmail);
}
