package com.joeqiao.butterfly.family.repository;

import com.joeqiao.butterfly.family.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findByMemberId(Long memberId);
    void deleteByMemberId(Long memberId);
}
