# Bank Management System frontend

React and Vite frontend for the Spring Boot banking API.

For database setup, backend configuration, admin initialization, and complete
run instructions, see the [project README](../README.md).

## Requirements

- Node.js 20.19+ or 22.12+

## Run the frontend (PowerShell)

From the repository root:

```powershell
Set-Location .\frontend
npm ci
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`).
The frontend uses `http://localhost:8080` for the API by default. Set
`VITE_API_BASE_URL` before starting Vite if the API is hosted elsewhere.

## Other frontend commands

```powershell
npm run lint
npm run build
npm run preview
```
