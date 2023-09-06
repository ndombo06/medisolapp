package com.invenico.maas.members.model;

import com.invenico.maas.members.enums.Relationship;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class NextOfKin {

  @Column(name = "nk_first_name")
  private String firstName;

  @Column(name = "nk_last_name")
  private String lastName;

  @Column(name = "nk_phone_number")
  private String phoneNumber;

  @Column(name = "nk_relationship")
  private Relationship relationship;

  @Column(name = "nk_title")
  private String title;

}
