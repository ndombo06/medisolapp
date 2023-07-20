package com.invenico.maas.members.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "plan_history")
public class PlanHistory extends AbstractAuditingEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "old_plan_id")
  private Plan oldPlan;

  @ManyToOne
  @JoinColumn(name = "member_id")
  private Member member;

  @ManyToOne
  @JoinColumn(name = "dependent_id")
  public Dependent dependent;

  @Column(name = "termination_date", nullable = false)
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate terminationDate;

  @ManyToOne(optional = false)
  @JoinColumn(name = "new_plan_id")
  private Plan newPlan;

  @Column(name = "start_date", nullable = false)
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate startDate;

  public PlanHistory(Plan oldPlan, Member member, Dependent dependent, LocalDate terminationDate,
      Plan newPlan, LocalDate startDate) {
    this.oldPlan = oldPlan;
    this.member = member;
    this.dependent = dependent;
    this.terminationDate = terminationDate;
    this.newPlan = newPlan;
    this.startDate = startDate;
  }

  public PlanHistory() {
  }

  public static PlanHistory of(Plan oldPlan, Member member, Dependent dependent, LocalDate terminationDate,
      Plan newPlan, LocalDate startDate) {
    return new PlanHistory(oldPlan, member, dependent, terminationDate, newPlan, startDate);
  }
}
