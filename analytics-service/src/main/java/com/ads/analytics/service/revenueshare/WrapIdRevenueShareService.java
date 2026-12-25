package com.ads.analytics.service.revenueshare;

import com.ads.analytics.entity.WrapIdRevenueShare;
import com.ads.analytics.repository.WrapIdRevenueShareRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class WrapIdRevenueShareService {

  private final WrapIdRevenueShareRepository repository;
  private static final Float DEFAULT_REVENUE_SHARE = 0.0f;
  private static final Float DEFAULT_SAAS_FEE = 0.0f;

  public WrapIdRevenueShareService(WrapIdRevenueShareRepository repository) {
    this.repository = repository;
  }

  @Transactional(rollbackFor = Exception.class)
  public List<WrapIdRevenueShare> saveOrUpdate(List<WrapIdRevenueShare> shares) {
    log.debug("Entering saveOrUpdate with shares={}", shares);
    if (shares == null || shares.isEmpty()) {
      log.warn("No shares provided to saveOrUpdate.");
      return Collections.emptyList();
    }

    // extract wrapIds
    List<String> wrapIds = shares.stream()
        .map(WrapIdRevenueShare::getWrapId)
        .distinct()
        .toList();
    log.debug("Extracted wrapIds={}", wrapIds);

    // fetch existing records
    List<WrapIdRevenueShare> existingRecords = repository.findByWrapIdIn(wrapIds);
    log.debug("Fetched existing records={}", existingRecords);

    // map for quick lookup
    Map<String, WrapIdRevenueShare> existingMap = existingRecords.stream()
        .collect(Collectors.toMap(WrapIdRevenueShare::getWrapId, r -> r));

    // update existing or create new
    List<WrapIdRevenueShare> toSave = new ArrayList<>();
    for (WrapIdRevenueShare share : shares) {
      WrapIdRevenueShare record = existingMap.getOrDefault(share.getWrapId(),
          new WrapIdRevenueShare());
      record.setWrapId(share.getWrapId());
      record.setRevenueShare(share.getRevenueShare());
      if (share.getSaasFee() != null) {
        record.setSaasFee(share.getSaasFee());
      }
      toSave.add(record);
    }
    log.debug("Records to save or update={}", toSave);

    List<WrapIdRevenueShare> savedRecords = repository.saveAll(toSave);
    log.info("Saved or updated records={}", savedRecords);

    return savedRecords;
  }

  public List<WrapIdRevenueShare> getRevenueShares(List<String> wrapIds) {
    log.debug("Entering getRevenueShares with wrapIds={}", wrapIds);
    if (wrapIds == null || wrapIds.isEmpty()) {
      log.warn("No wrapIds provided to getRevenueShares.");
      return Collections.emptyList();
    }

    List<WrapIdRevenueShare> existing = repository.findByWrapIdIn(wrapIds);
    log.debug("Fetched existing revenue shares={}", existing);
    Map<String, WrapIdRevenueShare> existingMap = existing.stream()
        .collect(Collectors.toMap(WrapIdRevenueShare::getWrapId, r -> r));

    List<WrapIdRevenueShare> result = new ArrayList<>();
    for (String wrapId : wrapIds) {
      result.add(existingMap.getOrDefault(wrapId, createDefault(wrapId)));
    }
    log.info("Returning revenue shares={}", result);
    return result;
  }

  public void delete(List<String> wrapIds) {
    log.debug("Entering delete with wrapIds={}", wrapIds);
    if (wrapIds == null || wrapIds.isEmpty()) {
      log.warn("No wrapIds provided to delete.");
      return;
    }
    repository.deleteByWrapIdIn(wrapIds);
    log.info("Deleted revenue shares for wrapIds={}", wrapIds);
  }

  private WrapIdRevenueShare createDefault(String wrapId) {
    WrapIdRevenueShare def = new WrapIdRevenueShare();
    def.setWrapId(wrapId);
    def.setRevenueShare(DEFAULT_REVENUE_SHARE);
    def.setSaasFee(DEFAULT_SAAS_FEE);
    return def;
  }

}