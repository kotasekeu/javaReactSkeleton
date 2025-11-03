# Asset Sphere Admin Frontend Dockerfile
FROM node:20-alpine

WORKDIR /app

# Copy package files
COPY package*.json ./
COPY vite.config.ts ./
COPY tsconfig*.json ./

# Install dependencies
RUN npm install --legacy-peer-deps

# Copy source code
COPY src/ ./src/
COPY public/ ./public/
COPY index.html ./

# Expose port 3001
EXPOSE 3001

# Start development server
CMD ["npm", "run", "dev"]