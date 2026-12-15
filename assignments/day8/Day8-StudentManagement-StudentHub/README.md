# StudentHub — Day 8 Student Management API

Java 21, Maven, Spring Boot 3.5, Spring Data JPA/Hibernate and MySQL. Includes Student, Department and Course entities; CRUD; enrollment; filtering; pagination/sorting; JOIN FETCH details; and a browser dashboard.

## Run on Windows PowerShell

1. Install Java 21, Maven 3.9+ and MySQL 8+.
2. Run `mysql -u root -p < schema.sql` (or let the JDBC URL create the database).
3. Set credentials for the current terminal: `$env:DB_USERNAME='root'; $env:DB_PASSWORD=Read-Host 'MySQL password'`.
4. Build: `mvn clean package`.
5. Start: `mvn spring-boot:run`.
6. Open http://localhost:8081/ and API health at http://localhost:8081/health.

## API examples

`GET /students?search=ann&dept=1&page=0&size=10&sort=cgpa&direction=desc`

`POST /students` body: `{"name":"Aarav Shah","cgpa":8.7,"departmentId":1}`

`POST /students/1/courses/1` enrolls; `DELETE` on the same URL removes enrollment. `GET /students/details` demonstrates JOIN FETCH.

## Verification limitation

The source was assembled and statically reviewed here. A Maven build may require internet access to download dependencies, and runtime verification requires a local MySQL server and credentials; those external prerequisites were not assumed.
