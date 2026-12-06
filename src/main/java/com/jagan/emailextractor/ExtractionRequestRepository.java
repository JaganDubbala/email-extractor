package com.jagan.emailextractor;

import com.jagan.emailextractor.ExtractionRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtractionRequestRepository extends JpaRepository<ExtractionRequest, Long> {
}