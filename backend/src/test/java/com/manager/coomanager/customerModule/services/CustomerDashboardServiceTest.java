package com.manager.coomanager.customerModule.services;

import com.manager.coomanager.customerModule.dto.dashboard.CustomerDashboardDto;
import com.manager.coomanager.customerModule.repositories.PersonRepository;
import com.manager.coomanager.customerModule.services.impl.CustomerDashboardServiceImpl;
import com.manager.coomanager.purchaseModule.repositories.InputPurchaseRepository;
import com.manager.coomanager.purchaseModule.repositories.projections.ClientPurchaseSummaryProjection;
import com.manager.coomanager.shared.domain.enums.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerDashboardServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private InputPurchaseRepository purchaseRepository;

    @InjectMocks
    private CustomerDashboardServiceImpl customerDashboardService;

    @Test
    @DisplayName("Deve calcular indicadores de CRM e segmentação RFV corretamente")
    void shouldCalculateCustomerDashboardMetricsCorrectly() {
        when(personRepository.countByCooperativeId(any())).thenReturn(10L);
        when(personRepository.countByCooperativeIdAndStatus(any(), any())).thenReturn(8L);

        com.manager.coomanager.shared.domain.person.Person p1 = mock(com.manager.coomanager.shared.domain.person.Person.class);
        when(p1.getId()).thenReturn(1L);
        when(p1.getLegalName()).thenReturn("Produtor João");
        when(p1.getStatus()).thenReturn(Status.ACTIVE);

        com.manager.coomanager.shared.domain.person.Person p2 = mock(com.manager.coomanager.shared.domain.person.Person.class);
        when(p2.getId()).thenReturn(2L);
        when(p2.getLegalName()).thenReturn("Produtor Maria");
        when(p2.getStatus()).thenReturn(Status.ACTIVE);

        when(personRepository.findAllByCooperativeId(any())).thenReturn(List.of(p1, p2));

        ClientPurchaseSummaryProjection s1 = mock(ClientPurchaseSummaryProjection.class);
        when(s1.getClientId()).thenReturn(1L);
        when(s1.getLastPurchaseDate()).thenReturn(LocalDateTime.now().minusDays(10));
        when(s1.getPurchaseCount()).thenReturn(6L);
        when(s1.getTotalSpent()).thenReturn(5000.0);

        ClientPurchaseSummaryProjection s2 = mock(ClientPurchaseSummaryProjection.class);
        when(s2.getClientId()).thenReturn(2L);
        when(s2.getLastPurchaseDate()).thenReturn(LocalDateTime.now().minusDays(120));
        when(s2.getPurchaseCount()).thenReturn(2L);
        when(s2.getTotalSpent()).thenReturn(1500.0);

        when(purchaseRepository.findClientPurchaseSummaries(any(), any())).thenReturn(List.of(s1, s2));

        CustomerDashboardDto dto = customerDashboardService.getDashboard(null, null);

        assertThat(dto).isNotNull();
        assertThat(dto.totalClients()).isEqualTo(10L);
        assertThat(dto.activeClients()).isEqualTo(8L);
        assertThat(dto.retentionRate()).isEqualTo(10.0);
        assertThat(dto.repurchaseRate()).isEqualTo(100.0);
        assertThat(dto.churnRiskCount()).isEqualTo(1L);
        assertThat(dto.rfvClusters()).hasSize(5);
        assertThat(dto.clients()).hasSize(2);
    }
}
