import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react({
    include: "**/*.{jsx,tsx,js,ts}",
  })],
  server: {
    port: 3001,
    host: true
  },
  resolve: {
    alias: {
      components: path.resolve(__dirname, './src/components'),
      examples: path.resolve(__dirname, './src/examples'),
      assets: path.resolve(__dirname, './src/assets'),
      layouts: path.resolve(__dirname, './src/layouts'),
      context: path.resolve(__dirname, './src/context/index.jsx'),
      routes: path.resolve(__dirname, './src/routes.jsx')
    }
  }
})
