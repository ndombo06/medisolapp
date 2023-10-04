/**
 * Licensed to the Apache Software Foundation (ASF) under one or more contributor license
 * agreements. See the NOTICE file distributed with this work for additional information regarding
 * copyright ownership. The ASF licenses this file to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance with the License. You may obtain a
 * copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package com.invenico.maas.members.dto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

public class LocalDateIntervalDTO {

  private final LocalDate startDate;
  private final LocalDate endDate;

  public static LocalDateIntervalDTO create(final LocalDate startDate, final LocalDate endDate) {
    return new LocalDateIntervalDTO(startDate, endDate);
  }

  public LocalDateIntervalDTO(final LocalDate startDate, final LocalDate endDate) {
    this.startDate = startDate;
    this.endDate = endDate;
  }

  public boolean containsPortionOf(final LocalDateIntervalDTO interval) {
    return contains(interval.startDate) || contains(interval.endDate);
  }

  public boolean contains(final LocalDate target) {
    return isBetweenInclusive(this.startDate, this.endDate, target);
  }

  private boolean isBetweenInclusive(final LocalDate start, final LocalDate end,
      final LocalDate target) {
    return !target.isBefore(start) && !target.isAfter(end);
  }

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}
