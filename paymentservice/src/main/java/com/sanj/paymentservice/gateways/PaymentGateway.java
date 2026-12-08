package com.sanj.paymentservice.gateways;

import com.sanj.paymentservice.models.Payment;

public interface PaymentGateway {


    String name();

    GatewayLink createLink(Payment payment);

    GatewayState fetchState(Payment payment);

}
