GET /items
Provide a read-only endpoint that returns the current catalog of items.
Each item in the response must include:
- id (unique identifier)
- name
- unitPrice

POST /items
Provide an endpoint to create a new item.
The response format must match the item shape used by GET /items.
The created item must be stored so it appears in subsequent GET /items responses.

PUT /items/{id}
Provide an endpoint to update an existing item by id.
The request body must carry a version value for optimistic locking.
If the provided version does not equal the current version, the update must be rejected.

POST /purchases
Provide an endpoint to place a purchase order with an optional overall discount.
Purchase request must include:
- lineItems: list of items with quantity
- discount: optional total discount for the whole purchase
Purchase response must include:
- all fields from the request
- per-line subtotal
- total purchase cost
If a discount is supplied, allocate it proportionally across line items.
Each returned line item must contain a discount field reflecting its share.
