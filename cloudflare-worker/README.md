# relics-rpc (Cloudflare Workers)
Replacement for the Firebase Function `relicsRpc` (no Blaze plan needed).

    cd cloudflare-worker
    npx wrangler login
    npx wrangler deploy
    npx wrangler secret put SA_JSON      # paste the service-account JSON when asked; never commit it

Check: `curl https://relics-rpc.<subdomain>.workers.dev` -> `"configured":true`.
Then set `PROD_RPC_URL` in `FunctionsClient.kt` to that URL.
