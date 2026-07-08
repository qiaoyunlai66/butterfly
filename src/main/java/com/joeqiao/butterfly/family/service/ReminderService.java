package com.joeqiao.butterfly.family.service;

import com.joeqiao.butterfly.family.entity.Reminder;
import com.joeqiao.butterfly.family.repository.ReminderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReminderService {

    private final ReminderRepository repo;

    public ReminderService(ReminderRepository repo) { this.repo = repo; }

    public List<Reminder> findByMember(Long memberId) { return repo.findByMemberId(memberId); }

    @Transactional
    public Reminder save(Reminder r) { return repo.save(r); }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
