# Multi-stage build para ms-tickets
FROM node:18-alpine AS builder

WORKDIR /app

COPY package*.json ./

RUN npm ci

COPY . .

RUN npm run build

# Imagen final
FROM node:18-alpine

WORKDIR /app

COPY --from=builder /app/dist dist
COPY --from=builder /app/node_modules node_modules
COPY package*.json ./

EXPOSE 4000

CMD ["npm", "start"]
