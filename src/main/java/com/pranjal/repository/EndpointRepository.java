package com.pranjal.repository;

import com.pranjal.entity.Endpoint;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EndpointRepository extends JpaRepository<Endpoint, String> {
    Optional<Endpoint> findByIdAndIsActiveIsTrue(String id);

    List<Endpoint> findAllByIsActiveIsTrue();
}
