package com.example.client.controller;

import com.example.grpc.fund.*;
import com.google.protobuf.FieldMask;
import com.google.protobuf.util.FieldMaskUtil;
import com.google.protobuf.util.JsonFormat;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/funds")
public class FundClientController {

    @GrpcClient("fund-service")
    private FundServiceGrpc.FundServiceBlockingStub stub;

    /**
     * Converts a comma-separated list of field names into a FieldMask.
     * Returns an empty FieldMask if fields is null/empty.
     */
    private FieldMask getFieldMask(String fields) {
        if (fields == null || fields.trim().isEmpty()) {
            return FieldMask.getDefaultInstance();
        }
        return FieldMaskUtil.fromString(fields.trim());
    }

    /**
     * Translates a gRPC StatusRuntimeException into a Spring REST ResponseEntity.
     */
    private ResponseEntity<String> handleGrpcException(StatusRuntimeException e) {
        HttpStatus status;
        switch (e.getStatus().getCode()) {
            case NOT_FOUND:
                status = HttpStatus.NOT_FOUND;
                break;
            case INVALID_ARGUMENT:
                status = HttpStatus.BAD_REQUEST;
                break;
            case ALREADY_EXISTS:
                status = HttpStatus.CONFLICT;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
        }
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"error\": \"" + e.getStatus().getDescription() + "\"}");
    }

    // 1. GET /api/funds/{id}
    @GetMapping("/{id}")
    public ResponseEntity<String> getFund(
            @PathVariable String id,
            @RequestParam(required = false) String fields) {
        try {
            System.out.println("[Client] Received request to GET fund ID: " + id + ", fields: " + fields);
            GetFundRequest request = GetFundRequest.newBuilder()
                    .setFundId(id)
                    .setFieldMask(getFieldMask(fields))
                    .build();

            System.out.println("[Client] Calling gRPC stub.getFund...");
            GetFundResponse response = stub.getFund(request);
            System.out.println("[Client] gRPC stub.getFund returned successfully!");
            String json = JsonFormat.printer().print(response.getFund());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(json);
        } catch (StatusRuntimeException e) {
            System.err.println("[Client] StatusRuntimeException: " + e.getMessage());
            return handleGrpcException(e);
        } catch (Exception e) {
            System.err.println("[Client] Exception: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    // 2. POST /api/funds
    @PostMapping
    public ResponseEntity<String> createFund(
            @RequestBody String jsonBody,
            @RequestParam(required = false) String fields) {
        try {
            Fund.Builder fundBuilder = Fund.newBuilder();
            // Parse incoming JSON request body into a Protobuf builder
            JsonFormat.parser().ignoringUnknownFields().merge(jsonBody, fundBuilder);

            CreateFundRequest request = CreateFundRequest.newBuilder()
                    .setFund(fundBuilder.build())
                    .setFieldMask(getFieldMask(fields))
                    .build();

            CreateFundResponse response = stub.createFund(request);
            String jsonResponse = JsonFormat.printer().print(response.getFund());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonResponse);
        } catch (StatusRuntimeException e) {
            return handleGrpcException(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"Invalid JSON or payload: " + e.getMessage() + "\"}");
        }
    }

    // 3. PUT /api/funds/{id}
    @PutMapping("/{id}")
    public ResponseEntity<String> updateFund(
            @PathVariable String id,
            @RequestBody String jsonBody,
            @RequestParam(required = false) String fields) {
        try {
            Fund.Builder fundBuilder = Fund.newBuilder();
            JsonFormat.parser().ignoringUnknownFields().merge(jsonBody, fundBuilder);
            
            // Ensure the fund ID matches the path variable
            fundBuilder.setFundId(id);

            UpdateFundRequest request = UpdateFundRequest.newBuilder()
                    .setFund(fundBuilder.build())
                    .setFieldMask(getFieldMask(fields))
                    .build();

            UpdateFundResponse response = stub.updateFund(request);
            String jsonResponse = JsonFormat.printer().print(response.getFund());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonResponse);
        } catch (StatusRuntimeException e) {
            return handleGrpcException(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"Invalid JSON or payload: " + e.getMessage() + "\"}");
        }
    }

    // 4. DELETE /api/funds/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFund(
            @PathVariable String id,
            @RequestParam(required = false) String fields) {
        try {
            DeleteFundRequest request = DeleteFundRequest.newBuilder()
                    .setFundId(id)
                    .setFieldMask(getFieldMask(fields))
                    .build();

            DeleteFundResponse response = stub.deleteFund(request);
            String json = JsonFormat.printer().print(response.getFund());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(json);
        } catch (StatusRuntimeException e) {
            return handleGrpcException(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
