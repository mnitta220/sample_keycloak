# demo

## Keycloak Setting

```
cd /mnt/d/dev/keycloak/keycloak-26.3.2
./bin/kc.sh start-dev

docker run -p 8080:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:24.0.4 start-dev
```

- http://localhost:8080

temp-admin / password

- Create Realm
  - Realm name : sample
- Create Client
  - Client ID : sample_client
  - Client authentication : off
  - Authorization : off
  - Authentication flow : Direct access grants
  - Roles
    - Role name : basic_access
    - Role name : staff_access
- Create Users
  - basic_user
    - Username : basic_user
    - Email : basic_user@example.com
    - First name : basic
    - Last name : user
    - Role mapping : basic_access
    - password : basic_user
  - staff_user
    - Username : staff_user
    - Email : staff_user@example.com
    - First name : staff
    - Last name : user
    - Role mapping : staff_access
    - password : staff_user

- http://localhost:8080/realms/sample/.well-known/openid-configuration

## demo (Spring Boot)

```
./mvnw spring-boot:run
```

## frontend (React)

```
npm run dev
```