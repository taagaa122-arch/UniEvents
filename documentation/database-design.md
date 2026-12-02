# Database design

The conceptual ER diagram uses Chen notation. An account can have zero or many bookings; an activity can have zero or many bookings. Each booking belongs to exactly one account and one activity. Only student accounts may make bookings; this is enforced by the application. The diagram represents foreign keys through relationships rather than additional attribute ovals.

The relational schema is defined in `database/01_schema.sql`. Email is unique. The pair (account_id, activity_id) is unique in bookings. All columns are mandatory. The application deletes an activity's bookings in the same transaction before deleting the activity. Role and type are limited to the values shown in the SQL script.

Run `01_schema.sql` followed by `02_demo_data.sql` in MySQL Workbench. The second script contains fictional local demo records. It will not reset existing rows. Add new future activities through the staff interface if sample dates have passed.
