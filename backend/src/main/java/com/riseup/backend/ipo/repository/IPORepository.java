package com.riseup.backend.ipo.repository;

import com.riseup.backend.core.constants.enums.IPOStatus;
import com.riseup.backend.ipo.domain.IPO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IPORepository extends JpaRepository<IPO, Long> {

    Optional<IPO> findBySymbol(String symbol);

    List<IPO> findByIpoStatus(IPOStatus ipoStatus);
}
