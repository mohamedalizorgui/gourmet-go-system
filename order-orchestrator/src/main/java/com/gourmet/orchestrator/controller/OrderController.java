package com.gourmet.orchestrator.controller;

import com.gourmet.accounting.grpc.AccountingServiceGrpc;
import com.gourmet.accounting.grpc.AuthorizeRequest;
import com.gourmet.accounting.grpc.AuthorizeResponse;
import com.gourmet.kitchen.grpc.KitchenServiceGrpc;
import com.gourmet.kitchen.grpc.RejectRequest;
import com.gourmet.kitchen.grpc.TicketRequest;
import com.gourmet.kitchen.grpc.TicketResponse;
import com.gourmet.order.grpc.OrderServiceGrpc;
import com.gourmet.order.grpc.UpdateStatusRequest;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @GrpcClient("order-service")
    private OrderServiceGrpc.OrderServiceBlockingStub orderClient;

    @GrpcClient("kitchen-service")
    private KitchenServiceGrpc.KitchenServiceBlockingStub kitchenClient;

    @GrpcClient("accounting-service")
    private AccountingServiceGrpc.AccountingServiceBlockingStub accountingClient;

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> request) {
        String orderId = (String) request.getOrDefault("orderId", UUID.randomUUID().toString());
        double amount = Double.parseDouble(request.getOrDefault("amount", "0").toString());

        try {
            // STEP 1: Update order -> APPROVAL_PENDING
            orderClient.updateStatus(UpdateStatusRequest.newBuilder()
                    .setOrderId(orderId)
                    .setStatus("APPROVAL_PENDING")
                    .build());

            // STEP 2: Create kitchen ticket
            TicketResponse ticketResponse = kitchenClient.createTicket(TicketRequest.newBuilder()
                    .setOrderId(orderId)
                    .build());

            if (!ticketResponse.getSuccess()) {
                throw new RuntimeException("Kitchen rejected creating ticket");
            }

            // STEP 3: Authorize payment
            AuthorizeResponse authResponse = accountingClient.authorizeCard(AuthorizeRequest.newBuilder()
                    .setOrderId(orderId)
                    .setAmount(amount)
                    .build());

            if (authResponse.getAuthorized()) {
                // SUCCESS
                orderClient.updateStatus(UpdateStatusRequest.newBuilder()
                        .setOrderId(orderId)
                        .setStatus("APPROVED")
                        .build());
                return ResponseEntity.ok(Map.of("orderId", orderId, "status", "APPROVED", "message", "Order placed successfully!"));
            } else {
                // COMPENSATION
                kitchenClient.rejectTicket(RejectRequest.newBuilder().setOrderId(orderId).build());
                orderClient.updateStatus(UpdateStatusRequest.newBuilder().setOrderId(orderId).setStatus("REJECTED").build());
                return ResponseEntity.ok(Map.of("orderId", orderId, "status", "REJECTED", "message", "Payment failed. Order rejected."));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
