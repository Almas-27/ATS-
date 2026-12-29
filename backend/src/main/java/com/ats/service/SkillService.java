package com.ats.service;

import com.ats.entity.Skill;
import com.ats.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Transactional
    public Skill findOrCreate(String rawName) {
        String normalized = normalize(rawName);
        return skillRepository.findByNameIgnoreCase(normalized)
                .orElseGet(() -> skillRepository.save(new Skill(normalized)));
    }

    public String normalize(String rawName) {
        if (rawName == null) {
            return "";
        }
        return rawName.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
