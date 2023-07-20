package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.PlanHistory;
import java.time.LocalDate;
import java.util.List;

public interface PlanHistoryRepository extends BaseRepository<PlanHistory> {

  List<PlanHistory> findAllByStartDate(LocalDate localDate);
}
