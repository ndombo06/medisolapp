package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.PayoutTransaction;
import com.invenico.maas.commons.jpa.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PayoutTransactionRepository extends BaseRepository<PayoutTransaction> {
    @Query(value = "select * from payout_transaction p where p.agent_id = (select a.id from agent a where a.user_id =(select id from user u where username =:username))",
            nativeQuery = true)
    Page<PayoutTransaction> findAllByAgentUsername(@Param("param") String username, Pageable pageable);

    Page<PayoutTransaction> findAllByAgentId(String agentId, Pageable pageable);
}
