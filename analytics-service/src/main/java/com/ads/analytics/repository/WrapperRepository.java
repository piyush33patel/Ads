package com.ads.analytics.repository;

import com.ads.analytics.entity.Wrapper;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WrapperRepository extends JpaRepository<Wrapper, Long> {

  Optional<Wrapper> findByWrapperId(String wrapperId);

  Optional<Wrapper> findByDisplayName(String displayName);

  Optional<Wrapper> findByNetworkCode(String networkCode);

  void deleteByWrapperId(String wrapperId);
}