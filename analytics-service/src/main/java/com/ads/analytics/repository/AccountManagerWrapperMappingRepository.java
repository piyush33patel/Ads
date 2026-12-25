package com.ads.analytics.repository;

import com.ads.analytics.entity.AccountManagerWrapperMapping;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface AccountManagerWrapperMappingRepository extends
    JpaRepository<AccountManagerWrapperMapping, Long> {

  @Transactional
  void deleteByEmailAndWrapperId(String email, String wrapperId);

  List<AccountManagerWrapperMapping> findByEmail(String email);

  Optional<AccountManagerWrapperMapping> findByEmailAndWrapperId(String email, String wrapperId);

  List<AccountManagerWrapperMapping> findByEmailAndWrapperIdIn(String email,
      List<String> wrapperIds);

  @Query("SELECT DISTINCT e.email FROM AccountManagerWrapperMapping e")
  List<String> findDistinctEmails();

  @Modifying
  @Transactional
  @Query("UPDATE AccountManagerWrapperMapping e SET e.wrapperId = :newWrapperId, e.updatedAt = CURRENT_TIMESTAMP WHERE e.wrapperId = :oldWrapperId")
  void updateWrapperId(@Param("oldWrapperId") String oldWrapperId,
      @Param("newWrapperId") String newWrapperId);
}