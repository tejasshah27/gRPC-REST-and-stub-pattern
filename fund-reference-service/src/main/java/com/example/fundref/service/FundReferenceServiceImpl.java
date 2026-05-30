package com.example.fundref.service;

import com.example.fundref.repository.InMemoryFundRepository;
import com.example.grpc.fund.*;
import com.google.protobuf.FieldMask;
import com.google.protobuf.util.FieldMaskUtil;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

@GrpcService
public class FundReferenceServiceImpl extends FundServiceGrpc.FundServiceImplBase {

    @Autowired
    private InMemoryFundRepository repository;

    /**
     * Filters a source Fund message using the provided FieldMask.
     * If the FieldMask is empty, the source Fund is returned as-is.
     */
    private Fund filterFundWithMask(Fund source, FieldMask mask) {
        if (mask == null || mask.getPathsCount() == 0) {
            return source;
        }
        Fund.Builder builder = Fund.newBuilder();
        // FieldMaskUtil.merge copies only the specified fields from the source message to the builder.
        FieldMaskUtil.merge(mask, source, builder);
        return builder.build();
    }

    @Override
    public void createFund(CreateFundRequest request, StreamObserver<CreateFundResponse> responseObserver) {
        try {
            Fund fund = request.getFund();
            
            // Generate a unique ID if not provided
            if (fund.getFundId() == null || fund.getFundId().trim().isEmpty()) {
                fund = fund.toBuilder().setFundId("FUND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()).build();
            }

            // Save the new fund to in-memory store
            repository.saveFund(fund);

            // Filter response according to request's FieldMask
            Fund filtered = filterFundWithMask(fund, request.getFieldMask());

            CreateFundResponse response = CreateFundResponse.newBuilder()
                    .setFund(filtered)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Error creating fund: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getFund(GetFundRequest request, StreamObserver<GetFundResponse> responseObserver) {
        String fundId = request.getFundId();
        System.out.println("[Server] Received getFund request for ID: " + fundId + ", FieldMask: " + request.getFieldMask());
        
        repository.findById(fundId).ifPresentOrElse(
            fund -> {
                System.out.println("[Server] Fund found: " + fund.getName());
                // Filter response according to request's FieldMask
                Fund filtered = filterFundWithMask(fund, request.getFieldMask());
                System.out.println("[Server] Filtered fund: " + filtered);
                
                GetFundResponse response = GetFundResponse.newBuilder()
                        .setFund(filtered)
                        .build();
                
                responseObserver.onNext(response);
                responseObserver.onCompleted();
                System.out.println("[Server] Sent getFund response and completed.");
            },
            () -> {
                System.err.println("[Server] Fund NOT found: " + fundId);
                responseObserver.onError(Status.NOT_FOUND
                        .withDescription("Fund not found with ID: " + fundId)
                        .asRuntimeException());
            }
        );
    }

    @Override
    public void updateFund(UpdateFundRequest request, StreamObserver<UpdateFundResponse> responseObserver) {
        Fund requestFund = request.getFund();
        String fundId = requestFund.getFundId();

        if (fundId == null || fundId.trim().isEmpty()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Fund ID must be provided in request for update operation.")
                    .asRuntimeException());
            return;
        }

        repository.findById(fundId).ifPresentOrElse(
            existingFund -> {
                try {
                    Fund.Builder updatedBuilder = existingFund.toBuilder();
                    
                    FieldMask mask = request.getFieldMask();
                    if (mask != null && mask.getPathsCount() > 0) {
                        // Apply partial update: only merge the fields specified in the FieldMask
                        FieldMaskUtil.merge(mask, requestFund, updatedBuilder);
                    } else {
                        // Fallback: If no mask is specified, replace the entire resource (standard PUT semantics)
                        // Preserve the original FundID to prevent tampering
                        updatedBuilder.clear().mergeFrom(requestFund).setFundId(fundId);
                    }

                    Fund updatedFund = updatedBuilder.build();
                    repository.saveFund(updatedFund);

                    // Filter the returned response according to the request's FieldMask
                    Fund filtered = filterFundWithMask(updatedFund, mask);

                    UpdateFundResponse response = UpdateFundResponse.newBuilder()
                            .setFund(filtered)
                            .build();

                    responseObserver.onNext(response);
                    responseObserver.onCompleted();
                } catch (Exception e) {
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Error updating fund: " + e.getMessage())
                            .asRuntimeException());
                }
            },
            () -> responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Fund not found with ID: " + fundId)
                    .asRuntimeException())
        );
    }

    @Override
    public void deleteFund(DeleteFundRequest request, StreamObserver<DeleteFundResponse> responseObserver) {
        String fundId = request.getFundId();

        repository.deleteById(fundId).ifPresentOrElse(
            deletedFund -> {
                // Filter the returned deleted object representation according to FieldMask
                Fund filtered = filterFundWithMask(deletedFund, request.getFieldMask());

                DeleteFundResponse response = DeleteFundResponse.newBuilder()
                        .setFund(filtered)
                        .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
            },
            () -> responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Fund not found with ID: " + fundId)
                    .asRuntimeException())
        );
    }
}
