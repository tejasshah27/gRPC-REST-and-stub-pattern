package com.example.client.runner;

import com.example.grpc.fund.*;
import com.google.protobuf.FieldMask;
import com.google.protobuf.util.FieldMaskUtil;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class FundClientRunner implements CommandLineRunner {

    @GrpcClient("fund-service")
    private FundServiceGrpc.FundServiceBlockingStub stub;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n==================================================================");
        System.out.println("   STARTING PURE gRPC CLIENT DEMO (DIRECT RPC STUB CALLS)");
        System.out.println("==================================================================\n");

        try {
            // 1. Direct RPC: CREATE a new fund with a FieldMask (only request fund_id, name, manager)
            System.out.println("[RPC Client] --- Executing CreateFund RPC ---");
            Fund newFund = Fund.newBuilder()
                    .setFundId("FUND-RPC-99")
                    .setName("Direct RPC Growth Fund")
                    .setTicker("DRGF")
                    .setAssetClass("Multi-Asset")
                    .setNetAssetValue(210.50)
                    .setCurrency("EUR")
                    .setManager("RPC Asset Management")
                    .setExpenseRatio(0.65)
                    .build();

            FieldMask createMask = FieldMaskUtil.fromString("fund_id,name,manager");
            CreateFundRequest createRequest = CreateFundRequest.newBuilder()
                    .setFund(newFund)
                    .setFieldMask(createMask)
                    .build();

            CreateFundResponse createResponse = stub.createFund(createRequest);
            System.out.println("[RPC Client] CreateFund Response (Filtered by FieldMask):");
            System.out.println(createResponse.getFund());

            // 2. Direct RPC: GET the created fund with a different FieldMask (request fund_id, ticker, net_asset_value)
            System.out.println("[RPC Client] --- Executing GetFund RPC ---");
            FieldMask getMask = FieldMaskUtil.fromString("fund_id,ticker,net_asset_value");
            GetFundRequest getRequest = GetFundRequest.newBuilder()
                    .setFundId("FUND-RPC-99")
                    .setFieldMask(getMask)
                    .build();

            GetFundResponse getResponse = stub.getFund(getRequest);
            System.out.println("[RPC Client] GetFund Response (Filtered by FieldMask):");
            System.out.println(getResponse.getFund());

            // 3. Direct RPC: UPDATE the fund's name and net_asset_value partially
            System.out.println("[RPC Client] --- Executing UpdateFund RPC ---");
            Fund updateFundPayload = Fund.newBuilder()
                    .setFundId("FUND-RPC-99")
                    .setName("Direct RPC Growth Fund V2")
                    .setNetAssetValue(225.75)
                    .setTicker("IGNORED_TICKER") // Not in FieldMask, should be ignored by server
                    .build();

            FieldMask updateMask = FieldMaskUtil.fromString("name,net_asset_value");
            UpdateFundRequest updateRequest = UpdateFundRequest.newBuilder()
                    .setFund(updateFundPayload)
                    .setFieldMask(updateMask)
                    .build();

            UpdateFundResponse updateResponse = stub.updateFund(updateRequest);
            System.out.println("[RPC Client] UpdateFund Response (Filtered by FieldMask):");
            System.out.println(updateResponse.getFund());

            // Verify full state in-memory to prove partial update succeeded
            System.out.println("[RPC Client] --- Executing GetFund RPC (Full Object Verification) ---");
            GetFundRequest verifyRequest = GetFundRequest.newBuilder()
                    .setFundId("FUND-RPC-99")
                    .setFieldMask(FieldMask.getDefaultInstance()) // Empty FieldMask returns all fields
                    .build();
            GetFundResponse verifyResponse = stub.getFund(verifyRequest);
            System.out.println("[RPC Client] Verify Full State (Ticker remains DRGF, not IGNORED_TICKER):");
            System.out.println(verifyResponse.getFund());

            // 4. Direct RPC: DELETE the fund with a FieldMask response filter (request fund_id, name)
            System.out.println("[RPC Client] --- Executing DeleteFund RPC ---");
            FieldMask deleteMask = FieldMaskUtil.fromString("fund_id,name");
            DeleteFundRequest deleteRequest = DeleteFundRequest.newBuilder()
                    .setFundId("FUND-RPC-99")
                    .setFieldMask(deleteMask)
                    .build();

            DeleteFundResponse deleteResponse = stub.deleteFund(deleteRequest);
            System.out.println("[RPC Client] DeleteFund Response (Filtered by FieldMask):");
            System.out.println(deleteResponse.getFund());

        } catch (StatusRuntimeException e) {
            System.err.println("[RPC Client] RPC failed: " + e.getStatus());
        } catch (Exception e) {
            System.err.println("[RPC Client] Error occurred: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("==================================================================");
        System.out.println("   PURE gRPC CLIENT DEMO COMPLETED");
        System.out.println("==================================================================\n");
    }
}
