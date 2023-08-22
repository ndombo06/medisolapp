package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.ServiceProviderType;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.BankingDetail;
import com.invenico.maas.usermanager.dto.CreateClientUserCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import javax.crypto.Mac;
import lombok.Data;

@Data
public class CreateServiceProviderRequest {

  @JsonIgnore
  private Long id;

  @NotBlank(message = "Id number should be provided")
  private String idNumber;

  @NotBlank(message = "Name should be provided")
  private String name;

  @NotBlank(message = "Speciality should be provided")
  private String speciality;

  private BankingDetail bankingDetail;

  private Address physicalAddress;

  private Address postalAddress;

  @NotBlank(message = "Email should be provided")
  @Email(message = "Invalid email format")
  private String email;

  @NotBlank(message = "Mobile number should be provided")
  private String mobileNumber;

  @NotBlank(message = "Telephone number should be provided")
  private String telephoneNumber;

  @NotBlank(message = "AHFoz number should be provided")
  private String aHFozNumber;

  @NotNull(message = "Type should be provided")
  private ServiceProviderType serviceProviderType;

  private CreateClientUserCommand adminUser;
}
