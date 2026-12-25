package com.ads.analytics.repository;

import com.ads.analytics.entity.WrapIdRevenueShare;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface WrapIdRevenueShareRepository extends JpaRepository<WrapIdRevenueShare, Long> {

  List<WrapIdRevenueShare> findByWrapIdIn(List<String> wrapIds);

  void deleteByWrapIdIn(List<String> wrapIds);

  @Modifying
  @Transactional
  @Query("UPDATE WrapIdRevenueShare w SET w.wrapId = :newWrapId, w.updatedAt = CURRENT_TIMESTAMP WHERE w.wrapId = :oldWrapId")
  void updateWrapId(@Param("oldWrapId") String oldWrapId, @Param("newWrapId") String newWrapId);
}