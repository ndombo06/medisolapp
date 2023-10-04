package com.invenico.maas.members.validators;

import static org.apache.commons.collections.CollectionUtils.isEmpty;

import com.invenico.maas.members.model.PreviousMembershipScheme;
import java.util.List;
import java.util.Set;

public class PreviousSchemeValidator {

  public static void validate(Set<PreviousMembershipScheme> schemes) {
    if (isEmpty(schemes)) {
      return;
    }

    List<PreviousMembershipScheme> schemeList = schemes.stream()
        .toList();

    for (int i = 0; i < schemes.size(); i++) {
      PreviousMembershipScheme scheme = schemeList.get(i);

      scheme.validateNullValues();

      if (i + 1 < schemes.size()) {
        PreviousMembershipScheme nextScheme = schemeList.get(i + 1);
        scheme.isOverlapping(nextScheme);
      }
    }
  }

}
