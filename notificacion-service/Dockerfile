# Multi-stage build para notificacion-service
FROM node:18-alpine AS builder
FROM node:18-slim AS builder

WORKDIR /app

COPY package*.json ./

RUN npm ci

COPY . .

RUN npm run build

# Imagen final
FROM node:18-alpine
FROM node:18-slim

WORKDIR /app

COPY --from=builder /app/dist dist
COPY --from=builder /app/node_modules node_modules
COPY package*.json ./

EXPOSE 3001

CMD ["npm", "run", "start:prod"]
