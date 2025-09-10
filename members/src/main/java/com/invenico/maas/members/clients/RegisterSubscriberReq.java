package com.invenico.maas.members.clients;

import com.invenico.maas.members.enums.Gender;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegisterSubscriberReq {
    private String firstName;
    private String lastName;
    private String mobile;
    @PastOrPresent(message = "Invalid date of birth")
    private LocalDate dateOfBirth;
    private String idNumber;
    private Gender gender;
    private String source;
}
