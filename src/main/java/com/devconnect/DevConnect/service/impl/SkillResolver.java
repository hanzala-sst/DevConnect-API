package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves skill names into persisted {@link Skill} entities, creating any
 * missing skills on demand and deduplicating case-insensitively.
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName == null) {
                continue;
            }
            String trimmed = rawName.trim();
            if (!trimmed.isEmpty()) {
                uniqueNames.putIfAbsent(trimmed.toLowerCase(), trimmed);
            }
        }

        List<Skill> resolved = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            resolved.add(skill);
        }
        return resolved;
    }
}
