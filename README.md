# Quarkus REST JSON Schema

[![JitPack](https://jitpack.io/v/hrytsenko/quarkus-rest-json-schema.svg)](https://jitpack.io/#hrytsenko/quarkus-rest-json-schema)

A Quarkus extension that validates Quarkus REST requests and responses against [JSON Schema](https://json-schema.org/) written in YAML.

It helps mitigate the following well-known vulnerabilities:

* [API3:2023 Broken Object Property Level Authorization](https://owasp.org/API-Security/editions/2023/en/0xa3-broken-object-property-level-authorization/)
* [CWE-20: Improper Input Validation](https://cwe.mitre.org/data/definitions/20.html)
* [CWE-200: Exposure of Sensitive Information to an Unauthorized Actor](https://cwe.mitre.org/data/definitions/200.html)

## Installation

Requires Quarkus 4.0+ and Java 21+.

The extension is published with [JitPack](https://jitpack.io/#hrytsenko/quarkus-rest-json-schema).
Add the repository and the dependency to your `pom.xml`
(see [releases](https://github.com/hrytsenko/quarkus-rest-json-schema/tags) for other versions):

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>
```

```xml
<dependency>
  <groupId>com.github.hrytsenko.quarkus-rest-json-schema</groupId>
  <artifactId>quarkus-rest-json-schema</artifactId>
  <version>1.1.0</version>
</dependency>
```

Quarkus resolves the matching `quarkus-rest-json-schema-deployment` artifact from the same repository at build time.

## Usage

Both annotations are in the `hrytsenko.rest.jsonschema` package and go on resource methods.

Use `@ValidateRequest` to enforce a request schema:

```java
@PUT
@Consumes(MediaType.APPLICATION_JSON)
@ValidateRequest(
    schema = """
        type: object
        properties:
          foo:
            type: string
        required:
          - foo
        additionalProperties: false
        """)
public void update(Payload payload) {}
```

Use `@ValidateResponse` to enforce a response schema:

```java
@GET
@Produces(MediaType.APPLICATION_JSON)
@ValidateResponse(
    schema = """
        type: object
        properties:
          foo:
            type: string
        required:
          - foo
        additionalProperties: false
        """)
public Payload get() {}
```

When a body violates the schema, the extension logs the violations at `ERROR` level and rejects the call.
An invalid request is rejected with `400 Bad Request` before the resource method is called.
An invalid response is replaced with `500 Internal Server Error`, so the invalid payload never reaches the client.

Only successful (`2xx`) responses are validated against the response schema.
Error responses, such as those built by exception mappers, are sent as they are.

The annotations are checked at build time.
The build fails with a `DeploymentException` if an annotation is placed on a class instead of a resource method,
or if its schema is missing, blank, not valid YAML, not a YAML mapping, or not a valid JSON Schema.
All problems are reported together, each naming the annotation and the class or method it is placed on.
