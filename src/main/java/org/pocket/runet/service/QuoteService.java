package org.pocket.runet.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.pocket.runet.entity.Quote;
import org.pocket.runet.mapper.QuoteMapper;
import org.pocket.runet.parser.IbashParser;
import org.pocket.runet.repository.QuoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QuoteService {

    private final IbashParser ibashParser;
    private final QuoteRepository quoteRepository;

    @Transactional
    public List<Quote> fetchAndSavePage(int page) {
        try {
            var parsedPage = ibashParser.parsePage(page)
                    .stream()
                    .filter(p -> !quoteRepository.existsByExternalId(p.externalId()))
                    .map(QuoteMapper::toEntity)
                    .toList();
            quoteRepository.saveAll(parsedPage);
            var externalIds = parsedPage.stream()
                    .map(Quote::getExternalId)
                    .toList();
            return quoteRepository.findByExternalIdInOrderByExternalIdDesc(externalIds);
        } catch (IOException ex) {
            throw new RuntimeException("Не удалось загрузить страницу цитат №" + page, ex);
        }
    }

    @Transactional
    public Optional<Quote> getByExternalId(Long id) {
        var quoteFromDb = quoteRepository.findByExternalId(id);
        if (quoteFromDb.isPresent()) {
            return quoteFromDb;
        }
        try {
            return ibashParser.parseById(id)
                    .map(QuoteMapper::toEntity)
                    .map(quoteRepository::save);
        } catch (IOException exception) {
            throw new RuntimeException("Не удалось получить цитату по id: " + id);
        }
    }

    @Transactional(readOnly = true)
    public Page<Quote> getQuotesPage(int page, int size) {
        return quoteRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "externalId")));
    }
}
