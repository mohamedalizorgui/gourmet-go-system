package com.gourmet.order.grpc.impl;

import com.gourmet.order.entity.OrderEntity;
import com.gourmet.order.repo.OrderRepository;
import com.gourmet.order.grpc.OrderServiceGrpc;
import com.gourmet.order.grpc.UpdateStatusRequest;
import com.gourmet.order.grpc.UpdateStatusResponse;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class OrderServiceImpl extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void updateStatus(UpdateStatusRequest request, StreamObserver<UpdateStatusResponse> responseObserver) {
        String id = request.getOrderId();
        String status = request.getStatus();

        OrderEntity order = orderRepository.findById(id).orElse(new OrderEntity(id, status));
        order.setStatus(status);
        orderRepository.save(order);

        UpdateStatusResponse response = UpdateStatusResponse.newBuilder().setAcknowledged(true).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
