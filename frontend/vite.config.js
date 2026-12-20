import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// In development, send API and photo requests to the Spring Boot server.
// Set API_TARGET if your backend runs somewhere other than http://localhost:8080.
const target = process.env.API_TARGET || 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': target,
      '/uploads': target,
    },
  },
});
