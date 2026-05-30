# gRPC and OpenShift: Cross-Cluster Communication Nuances

When designing backend-to-backend communication across different regions (e.g., a service in a NAM cluster calling a service in an APAC cluster), choosing between gRPC and REST involves specific infrastructure and performance considerations. 

This document outlines the performance characteristics, OpenShift networking gotchas, and load balancing nuances of this architecture.

---

## 1. Performance: gRPC vs REST in Cross-Region Scenarios

For cross-region communication where latency is inherently higher (e.g., 150-250ms round-trip), gRPC provides substantial performance advantages over standard REST/JSON, even before factoring in serialization CPU.

### A. Payload Size on the Wire
* **Protobuf (binary)** is highly compact, often **2-3x smaller** than the equivalent JSON representation because it drops field names, whitespace, and structural characters in favor of tags and length prefixes.
* While negligible on a local network, transmitting smaller payloads across throttled or shared SD-WAN/VPN inter-region links yields meaningful bandwidth savings at scale.

### B. Connection Efficiency (HTTP/2 vs HTTP/1.1)
* **REST (HTTP/1.1)**: Typically opens new connections (or utilizes limited connection pooling). Across regions, a new TLS 1.3 handshake costs approximately 2 round trips. Adding 300-500ms of TCP/TLS handshake time *before* the first byte of data is sent heavily penalizes high-frequency REST calls.
* **gRPC (HTTP/2)**: Uses **multiplexed streams over persistent connections**. The TCP and TLS handshake penalty is paid exactly once. Thousands of concurrent RPC calls share that single connection without head-of-line blocking, neutralizing the cross-region connection penalty.

### C. Serialization CPU
If both the producer and consumer are backend services that do not inherently require human-readable text (e.g., neither is a UI), staying in binary Protobuf end-to-end eliminates the CPU overhead of string parsing and character encoding on both sides.

---

## 2. OpenShift Networking: Routes vs Service URLs

How traffic enters the OpenShift cluster dictates how difficult gRPC is to configure.

### Scenario A: Communicating via OpenShift Routes (Ingress)
By default, OpenShift exposes external endpoints using HAProxy.
* **The Limitation**: Standard OpenShift Routes operate at Layer 7 (HTTP/1.1). They terminate TLS at the router and do not natively support the end-to-end HTTP/2 required by gRPC.
* **The Solution**: You must configure **Passthrough Routes** (`tls.termination: passthrough`), which passes the raw TLS stream directly to the Pod, bypassing HAProxy's Layer 7 features. Alternatively, you must use **OpenShift Service Mesh (Istio)**, which natively supports gRPC via Envoy proxies.

### Scenario B: Communicating via Service URLs (The "Easy" Path)
If the enterprise network bridges the clusters (e.g., via Submariner, VPN, or a flat VPC), services often communicate using internal Kubernetes `Service` URLs (e.g., `http://my-service.namespace.svc.cluster.local:9090`).
* **Why it just works**: Traffic directed at a `Service` URL completely bypasses the HAProxy Ingress Router. Instead, it is handled by `kube-proxy` (or OVN-Kubernetes), which operates strictly at **Layer 4 (TCP)**.
* Because it forwards raw TCP packets and does not inspect HTTP headers, **it fully supports gRPC and HTTP/2 out of the box with zero configuration.** You simply point your gRPC stub to the remote Service URL.

---

## 3. The gRPC Load Balancing "Gotcha"

When using Kubernetes Service URLs, there is a critical behavioral difference between REST and gRPC regarding load distribution.

### The Problem: Sticky Connections
* Kubernetes Services distribute traffic at Layer 4 (TCP connection level).
* Because gRPC uses a single, long-lived HTTP/2 connection, Kubernetes routes that connection to **one specific Pod**.
* All subsequent RPC calls over that multiplexed connection will hit that exact same Pod. If you have 5 backend Pods in APAC, but only 1 client application in NAM, 1 Pod will receive 100% of the traffic while the other 4 sit idle. (REST doesn't suffer from this because its short-lived connections naturally round-robin at L4).

### The Solution: Client-Side Load Balancing
To achieve even load distribution with gRPC, you must implement **Client-Side Load Balancing**.

1. **Use a Headless Service**: Instead of a standard ClusterIP Service, deploy the target as a Headless Service (`clusterIP: None`).
2. **Client Configuration**: Configure the gRPC client (e.g., in Spring Boot / gRPC Java) to use a DNS-based `NameResolver` and a load balancing policy like `round_robin`.
3. **Execution**: The client will resolve the Headless Service URL, receive the IP addresses of *all* backend Pods, and maintain persistent connections to each, seamlessly round-robining individual RPC calls across the cluster.

---

## Summary Recommendation

For cross-region, backend-to-backend communication on OpenShift:

1. **Use gRPC directly on stubs**, especially if the consumer intends to process binary data or perform its own text conversions later.
2. If the network topology permits, use **internal Service URLs** rather than OpenShift Routes to avoid Ingress HTTP/2 complexities.
3. Ensure you utilize **Headless Services combined with client-side load balancing** to prevent gRPC's persistent connections from overloading a single pod.
