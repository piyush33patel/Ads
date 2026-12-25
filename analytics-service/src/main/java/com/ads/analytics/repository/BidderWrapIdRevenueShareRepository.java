package com.ads.analytics.repository;

import com.ads.analytics.entity.BidderWrapIdRevenueShare;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface BidderWrapIdRevenueShareRepository extends
    JpaRepository<BidderWrapIdRevenueShare, Long> {

  List<BidderWrapIdRevenueShare> findByWrapIdIn(List<String> wrapIds);

  List<BidderWrapIdRevenueShare> findByWrapIdAndBidderCodeIn(String wrapId, List<String> bidders);

  void deleteByWrapIdAndBidderCodeIn(String wrapId, List<String> bidderCodes);

  @Modifying
  @Transactional
  @Query("UPDATE BidderWrapIdRevenueShare b SET b.wrapId = :newWrapId, b.updatedAt = CURRENT_TIMESTAMP WHERE b.wrapId = :oldWrapId")
  void updateWrapId(@Param("oldWrapId") String oldWrapId, @Param("newWrapId") String newWrapId);

}