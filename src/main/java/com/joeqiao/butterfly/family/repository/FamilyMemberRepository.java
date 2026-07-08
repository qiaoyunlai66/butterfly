package com.joeqiao.butterfly.family.repository;

import com.joeqiao.butterfly.family.entity.FamilyMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Long> {
}
