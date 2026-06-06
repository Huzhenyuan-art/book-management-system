# Build stage
FROM node:20-alpine AS builder
WORKDIR /app

# Set npm registry for better performance in China
RUN npm config set registry https://registry.npmmirror.com

# Copy package files - lock file ensures reproducible builds
COPY package*.json ./

# Use npm install to generate and install dependencies
RUN npm install

# Copy source
COPY . .

# Build
RUN npm run build

# Production stage
FROM nginx:alpine

# Install curl for health check
RUN apk add --no-cache curl

COPY --from=builder /app/dist /usr/share/nginx/html

# Add custom nginx config for SPA
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
    CMD curl -f http://localhost:80/ || exit 1

CMD ["nginx", "-g", "daemon off;"]
