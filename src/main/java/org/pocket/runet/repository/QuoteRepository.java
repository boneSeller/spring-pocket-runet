package org.pocket.runet.repository;

import java.util.List;
import java.util.Optional;

import org.pocket.runet.entity.Quote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteRepository extends JpaRepository<Quote, Long> {


    public List<Quote> findByExternalIdInOrderByExternalIdDesc(List<Long> externalIds);
    
    public Optional<Quote> findByExternalId(Long externalId);
    
    public Boolean existsByExternalId(Long id); 

    public Optional<Quote> findFirstByExternalIdLessThanOrderByExternalIdDesc(Long externalId);

    public Optional<Quote> findFirstByExternalIdGreaterThanOrderByExternalIdAsc(Long externalId);

    public Optional<Quote> findFirstByOrderByExternalIdDesc();
}
