# Postman collection

Import `CarWorld-Catalog.postman_collection.json` into Postman. The collection has `baseUrl` (`http://localhost:8081`) and `identityBaseUrl` (`http://localhost:8082`) variables; update them if the services use other ports.

Create a user or log in with the Identity Service first. Set `identityEmail` and `identityPassword` in the selected Postman environment, then run **Identity: Login and save access token**. It saves the response JWT into `accessToken`; the rest of the collection uses that bearer token. The collection also includes requests that verify unauthenticated and invalid-token calls receive `401`.

Start PostgreSQL and the Catalog Service from the `carworld-java` directory:

```sh
docker compose up -d postgres
mvn spring-boot:run
```

Then run the whole collection. It includes successful list/detail requests, each supported sort column, filters, pagination, empty results, validation failures, invalid conditions, and missing vehicles. The requests expect the sample catalog data loaded by `data.sql` at service startup.
