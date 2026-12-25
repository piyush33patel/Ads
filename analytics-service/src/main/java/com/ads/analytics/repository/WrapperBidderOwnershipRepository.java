package com.ads.analytics.repository;

import com.ads.analytics.entity.WrapperBidderOwnership;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface WrapperBidderOwnershipRepository
    extends JpaRepository<WrapperBidderOwnership, Long> {

  Optional<WrapperBidderOwnership> findByWrapIdAndBidderCode(String wrapId, String bidderCode);

  List<WrapperBidderOwnership> findByWrapId(String wrapId);

  List<WrapperBidderOwnership> findByBidderCode(String bidderCode);

  @Modifying
  @Transactional
  @Query("UPDATE WrapperBidderOwnership w SET w.wrapId = :newWrapId, w.updatedAt = CURRENT_TIMESTAMP WHERE w.wrapId = :oldWrapId")
  void updateWrapId(@Param("oldWrapId") String oldWrapId, @Param("newWrapId") String newWrapId);
}