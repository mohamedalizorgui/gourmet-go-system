package com.gourmet.accounting.grpc.impl;

import com.gourmet.accounting.entity.PaymentEntity;
import com.gourmet.accounting.repo.PaymentRepository;
import com.gourmet.accounting.grpc.AccountingServiceGrpc;
import com.gourmet.accounting.grpc.AuthorizeRequest;
import com.gourmet.accounting.grpc.AuthorizeResponse;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class AccountingServiceImpl extends AccountingServiceGrpc.AccountingServiceImplBase {

    private final PaymentRepository paymentRepository;

    public AccountingServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public void authorizeCard(AuthorizeRequest request, StreamObserver<AuthorizeResponse> responseObserver) {
        String orderId = request.getOrderId();
        double amount = request.getAmount();
        
        boolean authorized = amount < 100.0;
        String status = authorized ? "AUTHORIZED" : "DECLINED";

        PaymentEntity payment = new PaymentEntity(orderId, amount, status);
        paymentRepository.save(payment);

        AuthorizeResponse response = AuthorizeResponse.newBuilder().setAuthorized(authorized).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
