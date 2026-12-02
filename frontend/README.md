# BankEase frontend

React and Vite frontend for the Spring Boot banking API.

## Requirements

- Java 21
- Node.js 20.19+ or 22.12+
- MySQL with the `banking_db` database and tables expected by the backend

The backend uses `spring.jpa.hibernate.ddl-auto=none`, so it will not create the
database tables automatically. The schema is provided at
`src/main/resources/sql/schema.sql`.

## Run locally (Windows PowerShell)

1. Start MySQL and create the database and tables:

   ```powershell
   Get-Content src/main/resources/sql/schema.sql | mysql -u root -p
   ```

   Optionally add sample customers and accounts:

   ```powershell
   Get-Content src/main/resources/sql/seed_data.sql | mysql -u root -p
   ```

   In `src/main/resources/application.properties`, set
   `spring.datasource.username` and `spring.datasource.password` to your MySQL
   credentials. The checked-in local password value is `root`.
2. In a PowerShell terminal at the repository root, configure the initial admin
   account and start the API:

   ```powershell
   $env:BANK_ADMIN_USERNAME = "admin"
   $env:BANK_ADMIN_PASSWORD = "Choose-a-strong-password"
   .\mvnw.cmd spring-boot:run
   ```

   The backend listens on `http://localhost:8080`. The admin is created only
   when these environment variables are present and that username does not
   already exist.
3. In a second PowerShell terminal, install frontend dependencies and start
   Vite:

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

4. Open the Vite URL shown in the terminal (normally
   `http://localhost:5173`) and sign in with the admin credentials above.

The frontend sends REST requests to `http://localhost:8080`. Set
`VITE_API_BASE_URL` before `npm run dev` if the API is hosted elsewhere. To
verify the frontend without starting the servers, run `npm run lint` and
`npm run build` from the `frontend` directory.
