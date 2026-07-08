package com.joeqiao.butterfly.family.service;

import com.joeqiao.butterfly.family.entity.FamilyMember;
import com.joeqiao.butterfly.family.repository.FamilyMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FamilyService {

    private final FamilyMemberRepository memberRepo;

    public FamilyService(FamilyMemberRepository memberRepo) {
        this.memberRepo = memberRepo;
    }

    public List<FamilyMember> findAll() {
        return memberRepo.findAll();
    }

    public Optional<FamilyMember> findById(Long id) {
        return memberRepo.findById(id);
    }

    @Transactional
    public FamilyMember save(FamilyMember m) {
        return memberRepo.save(m);
    }

    @Transactional
    public void delete(Long id) {
        memberRepo.deleteById(id);
    }

    /** 返回 id -> name 映射,用于界面展示亲属关系。 */
    public Map<Long, String> memberIdNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (FamilyMember m : memberRepo.findAll()) {
            map.put(m.getId(), m.getName());
        }
        return map;
    }
}
