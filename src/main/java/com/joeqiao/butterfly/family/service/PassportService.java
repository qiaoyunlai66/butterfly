package com.joeqiao.butterfly.family.service;

import com.joeqiao.butterfly.family.entity.Passport;
import com.joeqiao.butterfly.family.repository.PassportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PassportService {

    private final PassportRepository repo;

    public PassportService(PassportRepository repo) { this.repo = repo; }

    public List<Passport> findByMember(Long memberId) { return repo.findByMemberId(memberId); }

    @Transactional
    public Passport save(Passport p) { return repo.save(p); }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
