package com.edutarget.service.impl;

import com.edutarget.entity.SeqGeneratorEntity;
import com.edutarget.repository.SeqGeneratorRepository;
import com.edutarget.service.contract.SequenceGeneratorService;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SequenceGeneratorServiceImpl implements SequenceGeneratorService {
    private static final Logger log = LoggerFactory.getLogger(SequenceGeneratorServiceImpl.class);

    private final SeqGeneratorRepository seqRepo;

    @Override
    @Transactional
    public long nextVal(String seqName) {
        // Use repository to find & lock via pessimistic write native query or JPA.
        // Simpler approach: try findById then update. For concurrency, we can use @Lock in a custom repo method.
        SeqGeneratorEntity row = seqRepo.findById(seqName).orElseGet(() -> {
            SeqGeneratorEntity e = new SeqGeneratorEntity();
            e.setSeqName(seqName);
            e.setLastvalue(0L);
            return seqRepo.save(e);
        });

        long next = row.getLastvalue() + 1;
        row.setLastvalue(next);
        seqRepo.save(row);
        log.debug("Sequence {} incremented to {}", seqName, next);
        return next;
    }
}
