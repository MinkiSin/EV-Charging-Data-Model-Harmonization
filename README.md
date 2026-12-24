# EV Charging Data Model Harmonization

Reference SOAP servers that exchange EV charging data as **IEC 61968-100** messages
carrying **CIM**-based (IEC 61968/61970) payloads in RDF/XML.

Two message types are implemented, each in its own Spring Boot + Apache CXF server:

| Server | Message | Purpose |
|---|---|---|
| `cxf-EV-server` | **SetVariables** | Configuration of metering for a charging station (Meter, MeterReadSchedule, ReadingType, TimeSchedule) |
| `cxf-server-transaction` | **TransactionEvent** | Charging transaction events with meter readings (ChargingTransaction, ChargingTransactionEvent, Meter, MeterReading, Reading, ReadingType) |

## Repository layout

```
.
├── cxf-EV-server/              SetVariables SOAP server (port 8080)
├── cxf-server-transaction/     TransactionEvent SOAP server (port 8081)
├── Message Scheme/             CIM profiles (XSD) used by the payloads
│   ├── SetVariables.ea.xsd
│   └── TransactionEvent.ea.xsd
├── Message Payloads/           Example payloads and full SOAP envelopes
└── wireshark_EV_SOAP_capture.pcapng   Packet capture of a message exchange
```

Each server project:

```
src/main/java/.../config/       Publishes the CXF endpoint
src/main/java/.../endpoint/     Implements the IEC 61968-100 "Create" operation
src/main/java/.../controller/   GET /api/services: lists the published SOAP services
src/main/resources/wsdl/        WSDL template, Message.xsd, CIM profile (.ea.xsd)
```

## Requirements

- Java 17 or later
- No local Maven install needed: the Maven Wrapper (`mvnw`) downloads Maven 3.9.11
- **IEC 61968-100:2021** machine-readable files (see below)

## Before you build: add the IEC 61968-100 files

The generic WSDL template and `Message.xsd` are part of the IEC 61968-100:2021
standard and are **not redistributed** in this repository for copyright reasons.
In both projects, `src/main/resources/wsdl/` contains placeholder files with the
same names that explain what to put there.

For **each** server project:

1. Obtain IEC 61968-100:2021 from the IEC webstore (https://webstore.iec.ch).
2. Replace the placeholders in `src/main/resources/wsdl/` with the standard's files:
   - `ServiceGenericMessageWsdlTemplate.wsdl`: the generic WSDL template
     (fill in its variables as the standard describes; the schema path is the same folder)
   - `Message.xsd`: the message schema
3. In `Message.xsd`, add one import line right after its `<xs:annotation>` block,
   so the project's CIM profile is imported:

   `cxf-EV-server`
   ```xml
   <xs:import namespace="http://www.desktop-t0gj93f.net/2024/cim" schemaLocation="SetVariables.ea.xsd"/>
   ```

   `cxf-server-transaction`
   ```xml
   <xs:import namespace="http://www.desktop-t0gj93f.net/2024/cim" schemaLocation="TransactionEvent.ea.xsd"/>
   ```

Until these files are in place, the build stops at the `wsdl2java` step.

## Build and run

The Java classes for the message schema and the CIM profile are generated at build time
(`cxf-codegen-plugin`, output in `target/generated-sources/cxf`), so always build from clean
after changing any file in `src/main/resources/wsdl/`.

```bash
cd cxf-EV-server
./mvnw clean package
java -jar target/cxf-server-0.0.1-SNAPSHOT.jar
```

```bash
cd cxf-server-transaction
./mvnw clean package
java -jar target/cxf-server-transaction-0.0.1-SNAPSHOT.jar
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

## Endpoints

| | cxf-EV-server | cxf-server-transaction |
|---|---|---|
| SOAP endpoint | `http://localhost:8080/soap/api/setvariables` | `http://localhost:8081/soap/api/transactionEvent` |
| WSDL | `http://localhost:8080/soap/api/setvariables?wsdl` | `http://localhost:8081/soap/api/transactionEvent?wsdl` |
| Service list (JSON) | `http://localhost:8080/api/services` | `http://localhost:8081/api/services` |
| Service list (web page) | `http://localhost:8080/soap/services` | none |

The web page on the EV server lists the services of **both** servers. It reaches the
transaction server on port 8081 of the same host it was opened from, so run both servers
on the same machine.

## Sending a test message (SoapUI)

`Message Payloads/` contains, for each message:

- `*_payload.xml`: the IEC 61968-100 message (header and RDF payload) on its own
- `*_full_SOAP_envelope.xml`: a **SoapUI project** with the complete request

Either import the SoapUI project (**File → Import Project**) and change the request's
endpoint to your server (the projects point to a LAN address), or:

1. Create a new SOAP project from one of the WSDL URLs above.
2. Open `Create → Request 1`, replace the body with a SOAP envelope that wraps the
   payload file, and send it to the matching SOAP endpoint.

A request looks like this (payload shortened):

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
  <soapenv:Header/>
  <soapenv:Body>
    <CreateRequestMessage xmlns="http://iec.ch/TC57/2021/schema/message">
      <Header>
        <Verb>create</Verb>
        <Noun>SetVariablesRequest</Noun>
        <Timestamp>2025-05-15T17:50:32+09:00</Timestamp>
        <MessageID>fbb1c893-83c9-47b2-8cca-b8f8859315e6</MessageID>
        <CorrelationID>f71ca7f6-ea63-435c-a169-ce38fba5d40f</CorrelationID>
      </Header>
      <Payload>
        <rdf:RDF ...>
          <cim:Meter rdf:ID="10002"> ... </cim:Meter>
          ...
        </rdf:RDF>
      </Payload>
    </CreateRequestMessage>
  </soapenv:Body>
</soapenv:Envelope>
```

`CreateRequestMessage` must be in the IEC message namespace
(`http://iec.ch/TC57/2021/schema/message`); otherwise the server returns a SOAP fault.

The server answers with a `CreateResponseMessage` whose header has `Verb` = `reply`,
the request's `Noun` and `CorrelationID`, and a new `MessageID`.

## Current limitations

- The endpoints do **not** process the payload yet: they acknowledge the message and return
  an empty `Reply` and `Payload`.
- Schema validation of incoming messages is not enabled.
- The response `Timestamp` is the server's local time but is labelled as UTC (`Z`).

## License

<!-- TODO: choose a license (e.g. MIT, Apache-2.0) and add a LICENSE file. -->
The IEC 61968-100 files are not included and remain subject to IEC's terms.
