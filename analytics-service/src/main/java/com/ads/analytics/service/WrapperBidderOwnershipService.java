package com.ads.analytics.service;

import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.dto.WrapperBidderOwnershipCsvDto;
import com.ads.analytics.dto.WrapperBidderOwnershipResponse;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.WrapperBidderOwnership;
import com.ads.analytics.repository.WrapperBidderOwnershipRepository;
import com.ads.analytics.service.revenueshare.BidderS3Service;
import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class WrapperBidderOwnershipService {

  private final WrapperBidderOwnershipRepository repository;
  private final WrapperService wrapperService;
  private final BidderS3Service bidderS3Service;
  private final WrapperBidderOwnershipS3Service ownershipS3Service;

  public WrapperBidderOwnershipService(
      WrapperBidderOwnershipRepository repository,
      WrapperService wrapperService,
      BidderS3Service bidderS3Service,
      WrapperBidderOwnershipS3Service ownershipS3Service) {
    this.repository = repository;
    this.wrapperService = wrapperService;
    this.bidderS3Service = bidderS3Service;
    this.ownershipS3Service = ownershipS3Service;
  }

  @Transactional
  public WrapperBidderOwnership create(WrapperBidderOwnership ownership) {
    return repository.save(ownership);
  }

  @Transactional(readOnly = true)
  public WrapperBidderOwnership getById(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Ownership not found for id: " + id));
  }

  @Transactional(readOnly = true)
  public List<WrapperBidderOwnership> getAll() {
    return repository.findAll();
  }

  @Transactional(readOnly = true)
  public List<WrapperBidderOwnership> getByWrapId(String wrapId) {
    return repository.findByWrapId(wrapId);
  }

  @Transactional(readOnly = true)
  public List<WrapperBidderOwnership> getByBidderCode(String bidderCode) {
    return repository.findByBidderCode(bidderCode);
  }

  @Transactional(readOnly = true)
  public List<WrapperBidderOwnershipResponse> getByDomainDisplayName(String displayName) {
    String wrapId = resolveWrapId(displayName);
    if (wrapId == null) {
      return Collections.emptyList();
    }
    List<String> bidders = bidderS3Service.getBidders();
    if (bidders == null || bidders.isEmpty()) {
      return Collections.emptyList();
    }
    List<WrapperBidderOwnership> existingOwnerships = repository.findByWrapId(wrapId);
    Set<String> bidderSet = new HashSet<>(bidders);
    Map<String, WrapperBidderOwnership> ownershipByBidder = existingOwnerships.stream().collect(
        Collectors.toMap(WrapperBidderOwnership::getBidderCode, ownership -> ownership,
            (a, b) -> a));
    List<WrapperBidderOwnershipResponse> response = new ArrayList<>();
    for (String bidderCode : bidders) {
      WrapperBidderOwnership ownership = ownershipByBidder.get(bidderCode);
      Boolean isOwner =
          ownership != null ? Boolean.TRUE.equals(ownership.getIsPlatformOwner()) : Boolean.TRUE;
      response.add(buildResponse(wrapId, displayName, bidderCode, isOwner));
    }
    // Include any extra ownerships that might exist in DB but are missing from S3 list.
    for (WrapperBidderOwnership ownership : existingOwnerships) {
      if (!bidderSet.contains(ownership.getBidderCode())) {
        response.add(buildResponse(wrapId, displayName, ownership.getBidderCode(),
            Boolean.TRUE.equals(ownership.getIsPlatformOwner())));
      }
    }
    return response;
  }

  @Transactional(readOnly = true)
  public WrapperBidderOwnership getByDomainDisplayNameAndBidderCode(
      String displayName, String bidderCode) {
    String wrapId = resolveWrapId(displayName);
    if (wrapId == null) {
      throw new EntityNotFoundException("Wrapper not found for displayName: " + displayName);
    }
    return repository.findByWrapIdAndBidderCode(wrapId, bidderCode).orElseThrow(
        () -> new EntityNotFoundException(
            "Ownership not found for displayName: " + displayName + " and bidder: " + bidderCode));
  }

  @Transactional
  public WrapperBidderOwnership update(Long id, WrapperBidderOwnership updatedOwnership) {
    WrapperBidderOwnership existing = getById(id);
    existing.setWrapId(updatedOwnership.getWrapId());
    existing.setBidderCode(updatedOwnership.getBidderCode());
    existing.setIsPlatformOwner(updatedOwnership.getIsPlatformOwner());
    return repository.save(existing);
  }

  @Transactional
  public WrapperBidderOwnership updateByDomainDisplayName(
      String displayName, WrapperBidderOwnership updatedOwnership) {
    String bidderCode = updatedOwnership.getBidderCode();
    if (bidderCode == null) {
      throw new IllegalArgumentException("Bidder code is required for ownership update.");
    }
    return updateByDomainDisplayNameAndBidderCode(displayName, bidderCode, updatedOwnership);
  }

  @Transactional
  public WrapperBidderOwnership updateByDomainDisplayNameAndBidderCode(
      String displayName, String bidderCode, WrapperBidderOwnership updatedOwnership) {
    String wrapId = resolveWrapId(displayName);
    if (wrapId == null) {
      throw new EntityNotFoundException("Wrapper not found for displayName: " + displayName);
    }
    WrapperBidderOwnership existing = repository.findByWrapIdAndBidderCode(wrapId, bidderCode)
        .orElseThrow(() -> new EntityNotFoundException(
            "Ownership not found for displayName: " + displayName + " and bidder: " + bidderCode));
    existing.setWrapId(wrapId);
    existing.setBidderCode(updatedOwnership.getBidderCode());
    existing.setIsPlatformOwner(updatedOwnership.getIsPlatformOwner());
    return repository.save(existing);
  }

  @Transactional
  public List<WrapperBidderOwnership> replaceOwnershipsForDomainDisplayName(
      String displayName, List<WrapperBidderOwnership> ownerships) {
    String wrapId = resolveWrapId(displayName);
    if (wrapId == null) {
      throw new EntityNotFoundException("Wrapper not found for displayName: " + displayName);
    }
    if (ownerships == null || ownerships.isEmpty()) {
      throw new IllegalArgumentException("Ownership list cannot be empty.");
    }
    List<WrapperBidderOwnership> existing = repository.findByWrapId(wrapId);
    Map<String, WrapperBidderOwnership> existingByBidder = existing.stream()
        .collect(Collectors.toMap(WrapperBidderOwnership::getBidderCode, Function.identity()));

    Map<String, WrapperBidderOwnership> requestedByBidder = ownerships.stream()
        .filter(Objects::nonNull)
        .peek(ownership -> {
          ownership.setId(null);
          ownership.setWrapId(wrapId);
        })
        .collect(Collectors.toMap(
            WrapperBidderOwnership::getBidderCode,
            Function.identity(),
            (first, duplicate) -> {
              throw new IllegalArgumentException(
                  "Duplicate bidder code in payload: " + duplicate.getBidderCode());
            },
            LinkedHashMap::new));

    List<WrapperBidderOwnership> toInsert = new ArrayList<>();
    List<WrapperBidderOwnership> toUpdate = new ArrayList<>();

    for (Map.Entry<String, WrapperBidderOwnership> entry : requestedByBidder.entrySet()) {
      String bidderCode = entry.getKey();
      WrapperBidderOwnership requestedOwnership = entry.getValue();
      WrapperBidderOwnership existingOwnership = existingByBidder.remove(bidderCode);
      if (existingOwnership == null) {
        toInsert.add(requestedOwnership);
        continue;
      }
      if (!Objects.equals(existingOwnership.getIsPlatformOwner(),
          requestedOwnership.getIsPlatformOwner())) {
        requestedOwnership.setId(existingOwnership.getId());
        toUpdate.add(requestedOwnership);
      }
    }

    if (!existingByBidder.isEmpty()) {
      repository.deleteAll(existingByBidder.values());
    }
    if (!toUpdate.isEmpty()) {
      repository.saveAll(toUpdate);
    }
    if (!toInsert.isEmpty()) {
      repository.saveAll(toInsert);
    }

    List<WrapperBidderOwnership> result = repository.findByWrapId(wrapId);
    synchronizeOwnershipToS3();
    return result;
  }

  public void synchronizeOwnershipToS3() {
    log.debug("Synchronizing bidder ownership to S3.");

    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    Map<String, WrapperDto> wrapperMap = wrappers.stream()
        .collect(Collectors.toMap(WrapperDto::getWrapperId, Function.identity()));

    List<String> allWrapIds = wrappers.stream().map(WrapperDto::getWrapperId).toList();
    List<String> bidders = bidderS3Service.getBidders();
    List<WrapperBidderOwnership> allOwnerships = repository.findAll();

    Map<String, Map<String, Boolean>> ownershipMap = new HashMap<>();
    for (WrapperBidderOwnership ownership : allOwnerships) {
      ownershipMap
          .computeIfAbsent(ownership.getWrapId(), k -> new HashMap<>())
          .put(ownership.getBidderCode(), Boolean.TRUE.equals(ownership.getIsPlatformOwner()));
    }

    List<WrapperBidderOwnershipCsvDto> csvRows = new ArrayList<>();

    for (String wrapId : allWrapIds) {
      WrapperDto wrapper = wrapperMap.get(wrapId);
      if (wrapper == null || wrapper.getUrls() == null) {
        continue;
      }
      Map<String, Boolean> bidderOwnership = ownershipMap.getOrDefault(wrapId, Map.of());
      Set<String> allBidderCodes = new HashSet<>(bidders);
      allBidderCodes.addAll(bidderOwnership.keySet());

      for (String bidderCode : allBidderCodes) {
        boolean isPlatformOwner = bidderOwnership.getOrDefault(bidderCode, Boolean.TRUE);
        for (UrlConfig url : wrapper.getUrls()) {
          csvRows.add(WrapperBidderOwnershipCsvDto.builder()
              .wrapId(wrapId)
              .bidderCode(bidderCode)
              .domain(url.getHost())
              .isPlatformOwner(isPlatformOwner)
              .build());
        }
      }
    }

    ownershipS3Service.bulkUpsertOwnerships(csvRows);
    log.info("Successfully synchronized {} ownership records to S3.", csvRows.size());
  }

  @Transactional
  public void delete(Long id) {
    if (!repository.existsById(id)) {
      throw new EntityNotFoundException("Ownership not found for id: " + id);
    }
    repository.deleteById(id);
  }

  private String resolveWrapId(String displayName) {
    return wrapperService.getWrapperIdByDomainDisplayName(displayName);
  }

  private WrapperBidderOwnershipResponse buildResponse(
      String wrapId, String displayName, String bidderCode, Boolean isPlatformOwner) {
    return WrapperBidderOwnershipResponse.builder()
        .wrapId(wrapId)
        .displayName(displayName)
        .bidderCode(bidderCode)
        .isPlatformOwner(Boolean.TRUE.equals(isPlatformOwner))
        .build();
  }
}

