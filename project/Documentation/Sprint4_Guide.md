# Sprint 4 – Web Service API (Issue #7): Run and Test Guide

*Updated December 11, 2026: update (PUT) service and secured get all added.*

Harry Abraham – CIS2232 Food Delivery Calculator

## 1. Run the app

1. Start XAMPP, then start **MySQL**.
2. Open `project/food_delivery` in IntelliJ, click **Load Maven Changes**, then run `TheApplication`.
3. Open `http://localhost:8080`, choose an organization, then use the **API** menu.

## 2. Sprint 4 requirements and where to test them

| Requirement | Where | Expected |
|---|---|---|
| Get all | `GET /api/FoodDeliveryOrderService/orders` (Postman request 2) | 200 and a list of orders |
| Get one | `GET /api/FoodDeliveryOrderService/orders/{id}` (Postman request 4) | 200 and one order (404 if not found) |
| Add (POST) | `POST /api/FoodDeliveryOrderService/orders` (Postman request 3) | 201, with `deliveryFee` and `totalCost` calculated |
| Invalid POST data gets an error code | Postman request 5 | **400 Bad Request** and a message listing what's wrong |
| Update (PUT) | `PUT /api/FoodDeliveryOrderService/orders/{id}` (Postman requests 6 and 7) | 200 with the total cost calculated again; 400 for invalid data |
| Delete | `DELETE /api/FoodDeliveryOrderService/orders/{id}` (Postman request 12) | 204 No Content |
| OAuth / JWT secured get all | `GET /api/FoodDeliveryOrderServiceSecure/orders` with no token (Postman 8), then with the token from `POST /api/OAuthService/token` (Postman 1, then 9) | **401 Unauthorized** without a valid token, 200 with one |
| OAuth / JWT secured delete | Delete with no token or a fake token (Postman 10, 11), then with the token (Postman 12) | **401 Unauthorized** without a valid token, 204 with one |
| Swagger | **API > Swagger** (`/swagger-ui.html`) | Every service listed, with Try it out and an Authorize button for the token |
| GraphQL view / add | **API > GraphQL** (`POST /api/graphql`) | View all, view one, and add an order |
| Client application | **API > Order API Client** (`/callapi/orders`) | Calls every service and shows its status code |
| 4 unit tests (2 for REST) | Right-click `src/test/java`, then **Run 'All Tests'** | All 4 pass |
| Postman | Import `project/Documentation/Sprint4_FoodDelivery_API.postman_collection.json` | Run requests 1 to 15 from top to bottom; every test passes |

## 3. Demo walkthrough

1. **Postman.** Run requests 1 to 13 in order. The status codes are 200, 200, 201, 200, 400, 200, 400, 401, 200, 401, 401, 204, 404.
2. **JWT success and fail.** With no token, the secured get all returns 401; with the token from the OAuth token service it returns 200. The delete works the same way (401 without a valid token, 204 with one).
3. **Swagger.** Open **API > Swagger** and use **Try it out** on GET all.
   - Run the secured DELETE without authorizing: you get 401.
   - Run POST `/OAuthService/token` with `client_credentials`, `food_delivery_client` and `food_delivery_secret_2026`, and copy the `access_token`.
   - Click **Authorize**, paste the token, and run DELETE again: you get 204.
4. **GraphQL.** On **API > GraphQL**, run "view all orders", then "add an order".
5. **Client app.** On **API > Order API Client**:
   - Run Get all.
   - Run Add with a blank name: you get 400.
   - Run Delete with the box unticked (401), then with it ticked (204).
6. **Unit tests.** Run all tests: you get four green ticks.

## Notes

- The REST path follows the class example `SkillsAssessmentService`: `/api/[Entity]Service/[entities]`.
- The OAuth client id, client secret and JWT signing key are in `application.properties` (`oauth.client.id`, `oauth.client.secret`, `jwt.secret`, `jwt.expiry.seconds`).
- Full list of services and examples: see the **Sprint 4** section of `README.md`.
