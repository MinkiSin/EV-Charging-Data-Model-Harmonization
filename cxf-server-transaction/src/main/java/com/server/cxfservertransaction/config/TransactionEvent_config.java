package com.server.cxfservertransaction.config;

import com.server.cxfservertransaction.endpoint.TransactionEvent_endpoint;
import org.apache.cxf.Bus;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionEvent_config {
    @Autowired
    private Bus bus;
    @Bean
    public Endpoint endpoint(TransactionEvent_endpoint transactionEvent_endpoint) {
        EndpointImpl endpoint = new EndpointImpl(bus, transactionEvent_endpoint);
        endpoint.publish("/transactionEvent");

        return endpoint;
    }
}
