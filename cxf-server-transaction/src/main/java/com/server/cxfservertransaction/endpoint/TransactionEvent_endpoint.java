package com.server.cxfservertransaction.endpoint;

import ch.iec.tc57._2021.schema.message.*;
import ch.iec.tc57._2021.wsdl.iec61968_100_ed2_generic.IEC61968100Ed2GenericPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class TransactionEvent_endpoint implements IEC61968100Ed2GenericPort {
    @Override
    public CreateResponseMessage create(CreateRequestMessage requestMessage) {
        CreateResponseMessage createResponseMessage = new CreateResponseMessage();
        createResponseMessage.setHeader(buildHeader(requestMessage));
        createResponseMessage.setReply(buildReply());
        createResponseMessage.setPayload(buildPayload(requestMessage));

        return createResponseMessage;
    }

    private String ResponseMessage(CreateResponseMessage.Payload value) {
        String Payload = "";
        String start_str = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
        Payload = Payload.concat(start_str);

        String str = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:mes=\"http://iec.ch/TC57/2021/schema/message\">";
        Payload = Payload.concat(str);
        str = "<soapenv:Header/><soapenv:Body>";
        Payload = Payload.concat(str);
        str = "<mes:CreateRequestMessage>";
        Payload = Payload.concat(str);
        str = "<mes:Header>";
        Payload = Payload.concat(str);
        str = "<mes:Verb>create</mes:Verb>";
        Payload = Payload.concat(str);
        str = "<mes:Noun>SetVariablesResponse</mes:Noun>";
        Payload = Payload.concat(str);
        str = "<mes:Timestamp>1111-11-11T11:11:11-11:11</mes:Timestamp>";
        Payload = Payload.concat(str);
        str = "<mes:MessageID>c193e6a5-0ee9-449b-b354-1e99ab4b61e7</mes:MessageID>";
        Payload = Payload.concat(str);
        str = "<mes:CorrelationID>346a7060-3aa8-49da-9384-bcfc38bf3d82</mes:CorrelationID>";
        Payload = Payload.concat(str);
        str = "</mes:Header>";
        Payload = Payload.concat(str);



        str = "<mes:Payload>";
        Payload = Payload.concat(str);
        // Payload는 비어 있음.
        str = "</mes:Payload>";
        Payload = Payload.concat(str);


        str = "</mes:CreateRequestMessage>";
        Payload = Payload.concat(str);
        str = "</soapenv:Body>";
        Payload = Payload.concat(str);
        str = "</soapenv:Envelope>";
        Payload = Payload.concat(str);

        return Payload;
    }

    private ResponseHeaderType buildHeader(CreateRequestMessage createRequestMessage) {
        ResponseHeaderType responseHeaderType = new ResponseHeaderType();
        responseHeaderType.setVerb(ResponseVerbType.REPLY);
        responseHeaderType.setNoun(createRequestMessage.getHeader().getNoun());
        responseHeaderType.setTimestamp(buildXmlGregorianCalendar());
        responseHeaderType.setMessageID(UUID.randomUUID().toString());
        responseHeaderType.setCorrelationID(createRequestMessage.getHeader().getCorrelationID());
        responseHeaderType.setUser(buildUser());

        return responseHeaderType;
    }

    private ReplyType buildReply() {
        ReplyType replyType = new ReplyType();

        return replyType;
    }

    private UserType buildUser() {
        UserType userType = new UserType();
        userType.setUserID("EVSE1");
        userType.setOrganization("NGN");

        return userType;
    }

    private ReplyType.Status buildStatus() {
        ReplyType.Status status = new ReplyType.Status();
        status.setLevel("OK");
        status.setCode("0.0");

        return status;
    }

    public XMLGregorianCalendar buildXmlGregorianCalendar() {
        try {
            XMLGregorianCalendar xmlGregorianCalendar = DatatypeFactory.newInstance().newXMLGregorianCalendar(
                    LocalDateTime.now().getYear(), LocalDateTime.now().getMonthValue(), LocalDateTime.now().getDayOfMonth(),
                    LocalDateTime.now().getHour(), LocalDateTime.now().getMinute(), LocalDateTime.now().getSecond(), 0, 0);
            return xmlGregorianCalendar;
        } catch (DatatypeConfigurationException e) {
            throw new IllegalStateException("Failed to create XMLGregorianCalendar", e);
        }

    }

    private CreateResponseMessage.Payload buildPayload(CreateRequestMessage createRequestMessage) {
        CreateResponseMessage.Payload payload = new CreateResponseMessage.Payload();
        return payload;
    }
}
