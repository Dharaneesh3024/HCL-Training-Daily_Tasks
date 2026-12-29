package com.dharan.rentalservice;

import static org.assertj.core.api.Assertions.assertThat;

import com.dharan.rentalservice.repository.BranchRepository;
import com.dharan.rentalservice.service.BranchService;
import com.dharan.rentalservice.service.VehicleService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles({"dev", "test"})
@Transactional
class NPlusOneTest {

    @Autowired
    private EntityManager em;

    @Autowired
    private EntityManagerFactory emf;

    @Autowired
    private BranchRepository branches;

    @Autowired
    private BranchService branchService;

    @Autowired
    private VehicleService vehicleService;

    private Statistics statistics;

    @BeforeEach
    void resetStatistics() {
        statistics = emf.unwrap(SessionFactory.class).getStatistics();
        em.clear();
        statistics.clear();
    }

    @Test
    void lazyLoopRunsOneQueryPerBranch() {
        int branchCount = branches.findAll().size();
        branches.findAll().forEach(b -> b.getVehicles().size());
        assertThat(statistics.getPrepareStatementCount()).isGreaterThan(branchCount);
    }

    @Test
    void fetchJoinLoadsBranchesWithVehiclesInOneQuery() {
        assertThat(branchService.list()).hasSize(5);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void vehiclePageNeedsOnlyContentAndCountQueries() {
        assertThat(vehicleService.list(null, null, 0, 5, "model", "asc").content()).hasSize(5);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }
}
