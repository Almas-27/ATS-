package com.ats.entity;

import com.ats.entity.enums.ProficiencyLevel;
import jakarta.persistence.*;

@Entity
@Table(name = "candidate_skills")
public class CandidateSkill {

    @EmbeddedId
    private CandidateSkillId id = new CandidateSkillId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("candidateId")
    @JoinColumn(name = "candidate_id", foreignKey = @ForeignKey(name = "fk_cs_candidate"))
    private Candidate candidate;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", foreignKey = @ForeignKey(name = "fk_cs_skill"))
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "proficiency_level", nullable = false, length = 20)
    private ProficiencyLevel proficiencyLevel = ProficiencyLevel.INTERMEDIATE;

    public CandidateSkill() {}

    public CandidateSkill(Candidate candidate, Skill skill, ProficiencyLevel proficiencyLevel) {
        this.candidate = candidate;
        this.skill = skill;
        this.proficiencyLevel = proficiencyLevel == null ? ProficiencyLevel.INTERMEDIATE : proficiencyLevel;
        this.id = new CandidateSkillId(candidate.getId(), skill.getId());
    }

    public CandidateSkillId getId() { return id; }
    public void setId(CandidateSkillId id) { this.id = id; }

    public Candidate getCandidate() { return candidate; }
    public void setCandidate(Candidate candidate) { this.candidate = candidate; }

    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }

    public ProficiencyLevel getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(ProficiencyLevel proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }
}
