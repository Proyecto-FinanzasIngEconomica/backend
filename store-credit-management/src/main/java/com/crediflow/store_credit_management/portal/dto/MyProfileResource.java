package com.crediflow.store_credit_management.portal.dto;

import com.crediflow.store_credit_management.clients.dto.ClientDtos.ClientResource;
import com.crediflow.store_credit_management.stores.domain.model.Store;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * My Profile Resource
 * @summary
 * Perfil del cliente autenticado: todos sus datos y la tienda a la que pertenece.
 * Los campos del cliente salen al mismo nivel que siempre; la tienda va en "store".
 *
 * @since 1.0.0
 */
public record MyProfileResource(
        @JsonUnwrapped ClientResource client,
        @Schema(description = "Tienda a la que pertenece el cliente") StoreSummary store
) {
    public static MyProfileResource from(ClientResource client, Store store) {
        return new MyProfileResource(client, StoreSummary.from(store));
    }

    public record StoreSummary(
            @Schema(example = "3") Long id,
            @Schema(example = "Bodega Doña Rosa") String name,
            String address,
            String phone
    ) {
        public static StoreSummary from(Store store) {
            return new StoreSummary(store.getId(), store.getName(), store.getAddress(), store.getPhone());
        }
    }
}
