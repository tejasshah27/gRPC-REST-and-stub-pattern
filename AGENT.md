Check attached conversaiton from @reference:article.md and understand about gRPC FieldMask implementation. Idea is to exemplify the thought with actual Spring framework based solution.

Technical Tasks -

1. Create two spring boot services FundReferenceService and ClientService. ClientService will be client of FundReferenceService. Both services will have one proto file with common proto objects.
2. Use grpc-spring-boot-starter for service implementation
3. Use grpc-spring-boot-starter for client implementation
4. They will communicate over gRPC protocol to get subset of Fund data model.
5. Fund model has arbitary 20 fields out of which FundID is unique key.
6. ClientService will request Fund data basis FundID and FieldMask which could ask for 5 out of those 20 fields.
7. Do not use any db. Use static in-memory data to represent Fund data. Create around 10 static funds.
8. It is very important to showcase client calling FundReferenceService and receiving response with fieldmask only. FundReferenceService also needs to have CRUD apis and all CRUD operations needs to support FieldMask.
9. Show how to use FieldMask with proto objects.

For CRUD Operations ensure following -

1. In FundReferenceService, there should be following CRUD operations -
   - CRUD method should accept FieldMask for response.
   - For CREATE and UPDATE operations, it should accept fields in FieldMask and only those many fields should be set in response.
   - For DELETE, it should accept FieldMask and only those many fields should be set in response.
   - For GET, it should accept FieldMask and only those many fields should be set in response.
2. Show one rest endpoint in ClientService that calls FundReferenceService and demonstrates FieldMask in action.

Project Setup -

1. Create one maven project and add grpc-spring-boot-starter, grpc-spring-boot-starter-proto, grpc-spring-boot-starter-web, grpc-stub, grpc-protobuf and grpc-protobuf-nano as dependencies.
2. Create proto file with Fund model with arbitary 20 fields and FundID as unique key. Create one service definition with 4 methods for CRUD operations. For each operation method, create a FieldMask as part of request or response as the case may be.
3. Generate the proto code and add it as a dependency to both FundReferenceService and ClientService.
4. Create FundReferenceService and implement the CRUD operations.
5. Create ClientService and implement the CRUD operations.
6. Create one rest endpoint in ClientService that calls FundReferenceService and demonstrates FieldMask in action.
7. Add comments and explanations wherever required.
8. The ClientService should be able to invoke remote methods of FundReferenceService using synchronous gRPC calls. During this process, ClientService will query data with FundID and FieldMask and only those many fields should be set in response.
