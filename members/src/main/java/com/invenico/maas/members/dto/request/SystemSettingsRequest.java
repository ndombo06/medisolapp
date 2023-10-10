package com.invenico.maas.members.dto.request;

import lombok.Data;

@Data
public class SystemSettingsRequest {

  private int minimumEmployerPrincipalMembersForWaivingWaitingPeriod = 20;

}
