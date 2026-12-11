package com.acme.claims;

import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.springframework.stereotype.Component;

@Component
public class ClaimEventsPublisher {
    private final ServiceBusSenderClient sender;

    public ClaimEventsPublisher(ServiceBusSenderClient sender) {
        this.sender = sender;
    }

    public void claimSubmitted(String claimId) {
        sender.sendMessage(new ServiceBusMessage(claimId));
    }
}
