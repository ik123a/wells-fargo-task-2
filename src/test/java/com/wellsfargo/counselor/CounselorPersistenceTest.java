package com.wellsfargo.counselor;

import java.time.LocalDate;

import com.wellsfargo.counselor.entity.Advisor;
import com.wellsfargo.counselor.entity.Client;
import com.wellsfargo.counselor.entity.Portfolio;
import com.wellsfargo.counselor.entity.Security;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "spring.datasource.url=jdbc:h2:mem:counselor-public-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class CounselorPersistenceTest {
    @Autowired
    private EntityManager entityManager;

    @Test
    void generatesIdentifiersAndReloadsTheOwningRelationships() {
        LocalDate date = LocalDate.of(2026, 1, 10);
        Advisor advisor = new Advisor("Sample", "Advisor", "Example Street", "0000000000",
                "advisor@example.invalid");
        entityManager.persist(advisor);
        Client client = new Client("Sample", "Client", "Example Street", "0000000001",
                "client@example.invalid", advisor);
        entityManager.persist(client);
        Portfolio portfolio = new Portfolio(date, client);
        entityManager.persist(portfolio);
        Security security = new Security("Sample holding", "Equity", date, 125.25, 4, portfolio);
        entityManager.persist(security);
        entityManager.flush();

        assertThat(advisor.getAdvisorId()).isPositive();
        assertThat(client.getClientId()).isPositive();
        assertThat(portfolio.getPortfolioId()).isPositive();
        assertThat(security.getSecurityId()).isPositive();
        entityManager.clear();

        Security restored = entityManager.find(Security.class, security.getSecurityId());
        assertThat(restored).isNotNull();
        assertThat(restored.getPurchasePrice()).isEqualTo(125.25);
        assertThat(restored.getQuantity()).isEqualTo(4);
        assertThat(restored.getPortfolio().getCreationDate()).isEqualTo(date);
        assertThat(restored.getPortfolio().getClient().getClientId()).isEqualTo(client.getClientId());
        assertThat(restored.getPortfolio().getClient().getAdvisor().getAdvisorId()).isEqualTo(advisor.getAdvisorId());
    }
}
