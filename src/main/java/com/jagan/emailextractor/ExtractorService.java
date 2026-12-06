package com.jagan.emailextractor;

import com.jagan.emailextractor.*;
import com.jagan.emailextractor.*;
import com.jagan.emailextractor.ExtractionRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.*;

@Service
public class ExtractorService {
    private static final Pattern EMAIL =
        Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private final ExtractionRequestRepository repo;

    public ExtractorService(ExtractionRequestRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public ExtractResult extract(ExtractInput input) {
        Set<String> found = new LinkedHashSet<>();   // Set removes duplicates
        Matcher m = EMAIL.matcher(input.text());
        while (m.find()) found.add(m.group().toLowerCase());

        ExtractionRequest req = new ExtractionRequest();
        req.setSourceName(input.sourceName());
        for (String addr : found) {
            ExtractedEmail e = new ExtractedEmail();
            e.setAddress(addr);
            e.setRequest(req);
            req.getEmails().add(e);
        }
        return toResult(repo.save(req));
    }

    @Transactional(readOnly = true)
    public ExtractResult get(Long id) {
        return toResult(repo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Not found: " + id)));
    }

    private ExtractResult toResult(ExtractionRequest r) {
        return new ExtractResult(r.getId(), r.getSourceName(), r.getCreatedAt(),
            r.getEmails().stream().map(ExtractedEmail::getAddress).toList());
    }
}
