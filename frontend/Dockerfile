# Stage 1: Build the application
FROM node:18-alpine AS builder

WORKDIR /app

COPY package*.json ./
RUN npm install --legacy-peer-deps || yarn install --legacy-peer-deps

COPY . .

RUN npm run build || yarn build

# Stage 2: Serve the built application directly with Node.js
FROM node:18-alpine

WORKDIR /app

COPY --from=builder /app/dist ./dist

# Install a simple static file server (e.g., serve)
RUN npm install -g serve

EXPOSE 3000

CMD ["serve", "-s", "dist", "-p", "3000"]