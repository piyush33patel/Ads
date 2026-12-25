package com.ads.analytics.repository;

import com.ads.analytics.entity.GamCredential;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface GamCredentialRepository extends JpaRepository<GamCredential, Long> {

  Optional<GamCredential> findByUserEmail(String userEmail);

  Optional<GamCredential> findByUserEmailAndNetworkCode(String userEmail, String networkCode);

  Optional<GamCredential> findByNetworkCode(String networkCode);

  List<GamCredential> findAllByNetworkCode(String networkCode);

  @Query("SELECT gc FROM GamCredential gc")
  List<GamCredential> findAllGamCredentials();
}