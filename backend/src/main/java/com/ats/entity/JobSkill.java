package com.ats.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "job_skills")
public class JobSkill {

    @EmbeddedId
    private JobSkillId id = new JobSkillId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("jobId")
    @JoinColumn(name = "job_id", foreignKey = @ForeignKey(name = "fk_js_job"))
    private Job job;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", foreignKey = @ForeignKey(name = "fk_js_skill"))
    private Skill skill;

    @Column(nullable = false)
    private boolean required = true;

    @Column(nullable = false)
    private int weight = 1;

    public JobSkill() {}

    public JobSkill(Job job, Skill skill, boolean required, int weight) {
        this.job = job;
        this.skill = skill;
        this.required = required;
        this.weight = Math.max(weight, 1);
        this.id = new JobSkillId(job.getId(), skill.getId());
    }

    public JobSkillId getId() { return id; }
    public void setId(JobSkillId id) { this.id = id; }

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }

    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }

    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }

    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = Math.max(weight, 1); }
}
