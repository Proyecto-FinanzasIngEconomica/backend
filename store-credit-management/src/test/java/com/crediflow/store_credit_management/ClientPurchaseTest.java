package com.crediflow.store_credit_management;

import com.crediflow.store_credit_management.catalog.dto.ProductDtos.ProductRequest;
import com.crediflow.store_credit_management.catalog.service.ProductService;
import com.crediflow.store_credit_management.clients.domain.model.DocumentType;
import com.crediflow.store_credit_management.clients.dto.ClientDtos.*;
import com.crediflow.store_credit_management.clients.service.ClientService;
import com.crediflow.store_credit_management.clients.service.CreditConditionService;
import com.crediflow.store_credit_management.credit.domain.model.PurchaseModality;
import com.crediflow.store_credit_management.credit.dto.PurchaseDtos.*;
import com.crediflow.store_credit_management.portal.controller.ClientPortalController;
import com.crediflow.store_credit_management.shared.domain.model.valueobjetcs.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ClientPurchaseTest {
    @Autowired private ClientService clients;
    @Autowired private ProductService products;
    @Autowired private CreditConditionService conditions;
    @Autowired private ClientPortalController portal;

    @Test
    void purchaseUsesOwnLineAndRejectsInsufficientCredit() {
        long store = 10L;
        var client = clients.register(store, new CreateClientRequest(DocumentType.DNI, "12345678",
                "Cliente", null, null, null, null));
        var rate = new InterestRateRequest(RateType.EFFECTIVE, BigDecimal.ZERO, RatePeriod.ANNUAL, null);
        conditions.register(store, client.getId(), new CreateCreditConditionRequest(new BigDecimal("35"),
                Currency.PEN, rate, rate, 3, 20, LocalTime.NOON, 26));
        var product = products.register(store, new ProductRequest("Prueba", null, null, null, "unidad",
                null, BigDecimal.TEN, BigDecimal.TEN, Currency.PEN, true, true));
        Jwt jwt = Jwt.withTokenValue("test").header("alg", "HS256").subject("7").claim("role", "CLIENT")
                .claim("storeId", store).claim("clientId", client.getId()).build();
        var request = new ClientPurchaseRequest(PurchaseModality.END_OF_MONTH, null,
                List.of(new PurchaseItemRequest(product.getId(), new BigDecimal("2"))));

        var purchase = portal.buy(jwt, request);
        assertThat(portal.purchase(jwt, purchase.id()).clientId()).isEqualTo(client.getId());
        assertThat(portal.creditLine(jwt).availableCredit()).isEqualByComparingTo("15");
        assertThatThrownBy(() -> portal.buy(jwt, request)).hasMessageContaining("insuficiente");
        assertThat(portal.creditLine(jwt).availableCredit()).isEqualByComparingTo("15");
    }
}
