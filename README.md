# Food Delivery Calculator

CIS2232 Project

## Description

The Food Delivery Calculator is a web application designed to calculate the total cost of a food delivery order. The application will allow users to enter information about a food order, such as the customer name, restaurant name, food subtotal, delivery distance, and tip amount.

The application will calculate the delivery fee based on the delivery distance and then calculate the final cost of the order. The order information and calculated values will be stored in a database so that orders can be added, viewed, updated, and deleted.

## Color

Dark Red

## Required Fields

| Field | Type | Description |
|---|---|---|
| Order ID | Integer | A unique identifier automatically assigned to each order. |
| Customer Name | String | The name of the customer placing the order. |
| Restaurant Name | String | The name of the restaurant. |
| Food Subtotal | Double | The total price of the food before delivery fee and tip. |
| Delivery Distance | Double | The delivery distance in kilometers. |
| Delivery Fee | Double | The delivery charge calculated using the delivery distance. |
| Tip Amount | Double | The tip added by the customer. |
| Total Cost | Double | The final calculated cost of the order. |

## Calculation

The application will calculate the delivery fee based on the delivery distance.

Delivery Fee = Delivery Distance × $1.50

The final order cost will then be calculated as:

Total Cost = Food Subtotal + Delivery Fee + Tip Amount

For example, if the food subtotal is $25.00, the delivery distance is 4 km, and the tip is $3.00:

Delivery Fee = 4 × $1.50 = $6.00

Total Cost = $25.00 + $6.00 + $3.00 = $34.00

## Report Details

The application will generate an Order Summary Report.

The user will enter an Order ID to generate the report.

The report will display:
- Order ID
- Customer Name
- Restaurant Name
- Food Subtotal
- Delivery Distance
- Delivery Fee
- Tip Amount
- Total Cost

The report will also be written to a file.

## Sprint 4 – Web Service API (Issue #7)

Base address: `http://localhost:8080/api`

### REST services (`/api/FoodDeliveryOrderService/orders`)

| Service | Method and path | Response codes |
|---|---|---|
| Get all | `GET /api/FoodDeliveryOrderService/orders` | 200 list of orders, 404 if there are none |
| Get one | `GET /api/FoodDeliveryOrderService/orders/{id}` | 200 the order, 404 if not found |
| Add | `POST /api/FoodDeliveryOrderService/orders` (JSON body) | 201 the saved order, **400 Bad Request if a value is missing or invalid** |
| Update | `PUT /api/FoodDeliveryOrderService/orders/{id}` (JSON body) | 200 the updated order, **400 Bad Request if a value is missing or invalid**, 404 if not found |
| Delete (secured) | `DELETE /api/FoodDeliveryOrderService/orders/{id}` + header `Authorization: Bearer <token>` | 204 deleted, **401 if the token is missing/invalid/expired**, 404 if not found |
| Get all (secured) | `GET /api/FoodDeliveryOrderServiceSecure/orders` + header `Authorization: Bearer <token>` | 200 list of orders, **401 if the token is missing/invalid/expired**, 404 if there are none |

Example body for Add (delivery fee and total cost are calculated by the API):

```json
{"customerName":"Harry","restaurantName":"Pizza Delight","foodSubtotal":25.0,"deliveryDistance":4.0,"tipAmount":3.0}
```

### OAuth / JWT (`/api/OAuthService/token`)

The secured get all service and the delete service need an OAuth 2 (client credentials) JWT token.

- `POST /api/OAuthService/token` with form body `grant_type=client_credentials`, `client_id=food_delivery_client`, `client_secret=food_delivery_secret_2026`
- Returns `{"access_token":"...","token_type":"Bearer","expires_in":3600}`
- Send the token as `Authorization: Bearer <access_token>`. A missing, changed or expired token gets 401 Unauthorized.
- Settings are in `application.properties` (`oauth.client.id`, `oauth.client.secret`, `jwt.secret`, `jwt.expiry.seconds`).

### Swagger

`http://localhost:8080/swagger-ui.html` (menu **API > Swagger**). API description: `/api/openapi.json`.
Use **Authorize** to paste a token before trying the secured delete.

### GraphQL

`POST http://localhost:8080/api/graphql` (test page: menu **API > GraphQL**). Schema: `src/main/resources/graphql/schema.graphqls`.

- View all: `{ orders { orderId customerName restaurantName totalCost } }`
- View one: `{ order(orderId: 1) { orderId customerName totalCost } }`
- Add: `mutation { addOrder(customerName: "Harry", restaurantName: "Pizza Delight", foodSubtotal: 25.0, deliveryDistance: 4.0, tipAmount: 3.0) { orderId deliveryFee totalCost } }`

### Client application

Menu **API > Order API Client** (`/callapi/orders`) calls every REST service over HTTP and shows the status code and response (get all, get one, add, delete with or without a token).

### Postman

Import `project/Documentation/Sprint4_FoodDelivery_API.postman_collection.json` and run requests 1 to 15 in order. **1. Get token** saves the token used by the secured requests.

### Unit tests

- `FoodDeliveryOrderBOJUnitTest` – delivery fee for 4 km ($6.00); total cost for the example above ($34.00)
- `FoodDeliveryOrderServiceJUnitTest` (REST) – POST with invalid data returns 400; POST with a valid order returns 201 with total $34.00

## Sprint 5 – Project Finalization (Issue #8)

- **Search on the list page:** **Orders > View Orders** has Customer and Restaurant boxes. Uses the repository method `findByCustomerNameContainingAndRestaurantNameContaining` (part of a name is enough; an empty box matches every order).
- **Business rules** (`FoodDeliveryOrderValidationBO`, checked on the add/edit page and by the REST and GraphQL add/update services):
  - Food subtotal must be more than $0.00
  - Delivery distance can not be negative
  - Tip amount can not be negative
  - Tip amount can not be more than the food subtotal
- **Formatting:** the order list and the add/edit form were tidied up.
- **Standards:** `FoodDeliveryOrderController` has Javadoc on every method.
- **Unit tests:** 4 in total, 2 for the calculation (`FoodDeliveryOrderBOJUnitTest`) and 2 for the REST API (`FoodDeliveryOrderServiceJUnitTest`).

## Assignment 4 – External API

Menu **API > Meal Lookup (A4)** (`/meal`). The user types a meal name (example: pizza). The app calls the free meal API **TheMealDB** (`https://www.themealdb.com/api/json/v1/1/search.php?s=`; no API key needed) and shows every attribute of each meal found: meal ID, name, category, cuisine, tags, ingredients with amounts, instructions, picture, video link and recipe source.

Code: `ExternalApiController`, `MealApiProcessor` (calls the API and reads the JSON), `Meal` and `ExternalApiEntity`, page `templates/externalapi/meal.html`.


### Video Review ###
[Click here to view video review](https://1drv.ms/f/c/1572dd790749347f/IgAvCqd-sSNpQbKpBkGhgTBPAaQOv-4Ylt2Y67w6QEcAtY4?e=BfHlSr)

The video shows Sprint 4 (REST API, Postman, Swagger, GraphQL, OAuth, unit tests), Sprint 5 (business rules, search, Javadoc) and Assignment 4 (TheMealDB meal lookup).
