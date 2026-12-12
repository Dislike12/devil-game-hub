import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Absolute base so deep links such as /library load their assets correctly.
// The Android WebView wrapper loads the deployed https URL, not a file:// path.
export default defineConfig({
  base: '/',
  plugins: [react()],
  server: {
    host: '127.0.0.1',
    port: 5173,
  },
  build: {
    outDir: 'dist',
    sourcemap: false,
    chunkSizeWarningLimit: 900,
  },
});
