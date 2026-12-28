# BrokerX web client

Start the [local stack](../README.md) for the complete React demo with authentication and Mailpit. Docker supplies `VITE_API_URL` at build time.

To work on the client independently, use Node 22 and run `npm ci` in this directory. Set `VITE_API_URL` to `http://localhost:8080/api/v1` and run `npm run dev`. Verification emails use the frontend URL configured on the auth service. Use `npm run build` to check the production bundle.
