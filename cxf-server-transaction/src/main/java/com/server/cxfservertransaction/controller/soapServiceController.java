package com.server.cxfservertransaction.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.cxf.Bus;
import org.apache.cxf.endpoint.ServerRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "http://localhost:8080")
public class soapServiceController {
    @Autowired
    private Bus bus;

    @Value("${cxf.path}")
    private String cxfBasePath;

    @GetMapping("/api/services")
    public Object list(HttpServletRequest request) {
        String serverBasepath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
        ServerRegistry serverRegistry = bus.getExtension(ServerRegistry.class);
        if (serverRegistry == null) return java.util.List.of();

        return serverRegistry.getServers().stream()
                .map(s-> {
                    var ep = s.getEndpoint();
                    var ei = ep.getEndpointInfo();

                    String endpointAddress = serverBasepath + cxfBasePath + ei.getAddress();
                    String wsdlAddress = endpointAddress + (endpointAddress.contains("?") ? "&wsdl" : "?wsdl");

                    // Endpoint QName
                    var epName = ei.getName();
                    String portName = (epName != null) ? epName.getLocalPart() : "";
                    String targetNamespace = (epName != null) ? epName.getNamespaceURI() : "";

                    // Service QName
                    var service = ei.getService();
                    String serviceName = (service != null && service.getName() != null)
                            ? service.getName().getLocalPart()
                            : "";

                    return Map.of(
                            "portName", portName,
                            "serviceName", serviceName,
                            "endpointAddress", endpointAddress,
                            "wsdlAddress", wsdlAddress,
                            "targetNamespace", targetNamespace
                    );
                }).toList();
    }
}