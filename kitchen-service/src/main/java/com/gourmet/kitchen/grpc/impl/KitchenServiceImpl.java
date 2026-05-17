package com.gourmet.kitchen.grpc.impl;

import com.gourmet.kitchen.entity.TicketEntity;
import com.gourmet.kitchen.repo.TicketRepository;
import com.gourmet.kitchen.grpc.KitchenServiceGrpc;
import com.gourmet.kitchen.grpc.TicketRequest;
import com.gourmet.kitchen.grpc.TicketResponse;
import com.gourmet.kitchen.grpc.RejectRequest;
import com.gourmet.kitchen.grpc.RejectResponse;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class KitchenServiceImpl extends KitchenServiceGrpc.KitchenServiceImplBase {

    private final TicketRepository ticketRepository;

    public KitchenServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void createTicket(TicketRequest request, StreamObserver<TicketResponse> responseObserver) {
        TicketEntity ticket = new TicketEntity(request.getOrderId(), "CREATE_PENDING");
        ticketRepository.save(ticket);

        TicketResponse response = TicketResponse.newBuilder().setSuccess(true).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void rejectTicket(RejectRequest request, StreamObserver<RejectResponse> responseObserver) {
        ticketRepository.findById(request.getOrderId()).ifPresent(ticket -> {
            ticket.setStatus("REJECTED");
            ticketRepository.save(ticket);
        });

        RejectResponse response = RejectResponse.newBuilder().setAcknowledged(true).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
