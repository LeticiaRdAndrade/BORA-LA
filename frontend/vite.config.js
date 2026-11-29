import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// no npm run dev, /api vai para o Spring
export default defineConfig({
  plugins: [react()],
  server: { proxy: { "/api": "http://localhost:8080" } },
});
