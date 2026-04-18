# ---- Build Stage ----
FROM node:22-alpine AS builder

WORKDIR /app

COPY fs-web/package.json fs-web/package-lock.json ./
RUN npm ci

ARG VITE_API_BASE_URL

COPY fs-web/ .
RUN npm run build

# ---- Production Stage ----
FROM nginx:stable-alpine

COPY --from=builder /app/dist /usr/share/nginx/html/fs
COPY fs-web/docker/nginx.conf /etc/nginx/nginx.conf.template

ENV API_BASE_URL=

EXPOSE 80

CMD ["/bin/sh", "-c", "envsubst '${API_BASE_URL}' < /etc/nginx/nginx.conf.template > /etc/nginx/conf.d/default.conf && nginx -g 'daemon off;'"]
