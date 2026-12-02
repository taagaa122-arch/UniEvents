# REST service

Authenticated student and staff accounts can retrieve activity data through these read-only endpoints.

| Method | URL | Response |
|---|---|---|
| GET | `/data/activities` | JSON list of upcoming activities |
| GET | `/data/activities?keyword=Java&type=COURSE` | Filtered upcoming activities |
| GET | `/data/activities/{id}` | One activity, or HTTP 404 |

The API uses the current login session. A missing or invalid type value returns the full list or HTTP 400 respectively. The activity response contains the ID, title, type, description, date, time and location. It does not include accounts, passwords or student registrations.
