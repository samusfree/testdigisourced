package com.fulfilment.application.monolith.fulfillment.adapters.restapi;

import com.fulfilment.application.monolith.fulfillment.domain.exception.InvalidFulfillmentRequestException;
import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import com.fulfilment.application.monolith.fulfillment.domain.ports.CreateFulfillmentOperation;
import com.fulfilment.application.monolith.fulfillment.domain.ports.DeleteFulfillmentOperation;
import com.fulfilment.application.monolith.fulfillment.domain.usecases.GetFulfillmentUseCase;
import com.fulfilment.application.monolith.fulfillment.domain.usecases.ListFulfillmentUseCase;
import com.warehouse.api.FulfillmentResource;
import com.warehouse.api.beans.CreateFulfillmentRequest;
import com.warehouse.api.beans.FulfillmentResponse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

@RequestScoped
public class FulfillmentResourceImpl implements FulfillmentResource {

  @Inject CreateFulfillmentOperation createFulfillmentOperation;
  @Inject DeleteFulfillmentOperation deleteFulfillmentOperation;
  @Inject ListFulfillmentUseCase listFulfillmentUseCase;
  @Inject GetFulfillmentUseCase getFulfillmentUseCase;

  @Override
  @Transactional
  public FulfillmentResponse createANewFulfillmentAssociation(@NotNull CreateFulfillmentRequest data) {
    if (data == null
        || data.getStoreId() == null
        || data.getProductId() == null
        || data.getBusinessUnitCode() == null
        || data.getBusinessUnitCode().isBlank()) {
      throw new InvalidFulfillmentRequestException(
          "storeId, productId, and businessUnitCode must be provided");
    }

    Fulfillment created =
        createFulfillmentOperation.create(
            data.getStoreId(), data.getProductId(), data.getBusinessUnitCode());

    return toResponse(created);
  }

  @Override
  public List<FulfillmentResponse> listFulfillmentAssociations(
      Long storeId, String businessUnitCode) {
    List<Fulfillment> fulfillments =
        listFulfillmentUseCase.list(storeId, businessUnitCode);
    return fulfillments.stream().map(this::toResponse).collect(Collectors.toList());
  }

  @Override
  public FulfillmentResponse getFulfillmentAssociationByID(long id) {
    Fulfillment fulfillment = getFulfillmentUseCase.getById(id);
    return toResponse(fulfillment);
  }

  @Override
  @Transactional
  public void deleteFulfillmentAssociationByID(long id) {
    deleteFulfillmentOperation.delete(id);
  }

  private FulfillmentResponse toResponse(Fulfillment domain) {
    FulfillmentResponse response = new FulfillmentResponse();
    response.setId(domain.id);
    response.setStoreId(domain.storeId);
    response.setProductId(domain.productId);
    response.setWarehouseId(domain.warehouseId);
    response.setBusinessUnitCode(domain.businessUnitCode);
    response.setCreatedAt(domain.createdAt != null ? domain.createdAt.toString() : null);
    return response;
  }
}
