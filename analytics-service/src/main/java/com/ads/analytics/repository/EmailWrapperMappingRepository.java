package com.ads.analytics.repository;

import com.ads.analytics.entity.EmailWrapperMapping;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface EmailWrapperMappingRepository extends JpaRepository<EmailWrapperMapping, Long> {

  @Transactional
  void deleteByEmailAndWrapperId(String email, String wrapperId);

  List<EmailWrapperMapping> findByEmail(String email);

  Optional<EmailWrapperMapping> findByEmailAndWrapperId(String email, String wrapperId);

  List<EmailWrapperMapping> findByEmailAndWrapperIdIn(String email, List<String> wrapperIds);

  @Query("SELECT DISTINCT e.email FROM EmailWrapperMapping e")
  List<String> findDistinctEmails();

  @Modifying
  @Transactional
  @Query("UPDATE EmailWrapperMapping e SET e.wrapperId = :newWrapperId, e.updatedAt = CURRENT_TIMESTAMP WHERE e.wrapperId = :oldWrapperId")
  void updateWrapperId(@Param("oldWrapperId") String oldWrapperId,
      @Param("newWrapperId") String newWrapperId);
}