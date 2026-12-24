package com.example.cxfevserver.config;

import com.example.cxfevserver.endpoint.SetVariables_endpoint;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SetVariables_config {
    @Autowired
    private Bus bus;
    @Bean
    public Endpoint endpoint(SetVariables_endpoint setVariables_endpoint) {
        EndpointImpl endpoint = new EndpointImpl(bus, setVariables_endpoint);
        endpoint.publish("/setvariables");

        return endpoint;
    }
}
