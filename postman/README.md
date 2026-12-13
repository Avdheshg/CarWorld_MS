# Postman collection

Import `CarWorld-Catalog.postman_collection.json` into Postman. The collection has a `baseUrl` variable set to `http://localhost:8081`; update it if the service uses another port.

Start PostgreSQL and the Catalog Service from the `carworld-java` directory:

```sh
docker compose up -d postgres
mvn spring-boot:run
```

Then run the whole collection. It includes successful list/detail requests, each supported sort column, filters, pagination, empty results, validation failures, invalid conditions, and missing vehicles. The requests expect the sample catalog data loaded by `data.sql` at service startup.
