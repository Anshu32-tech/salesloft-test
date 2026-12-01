# Default image used by CI-Observability when scanning this monorepo.
# Service-specific deployments continue to use Salesloft-POC-dev/docker-compose.yml.
FROM node:24-alpine AS build
WORKDIR /app
COPY Salesloft-POC-dev/frontend/package.json Salesloft-POC-dev/frontend/package-lock.json ./
RUN npm ci
COPY Salesloft-POC-dev/frontend/ ./
RUN npm run build

FROM nginxinc/nginx-unprivileged:alpine
USER root
RUN apk upgrade --no-cache
COPY --from=build /app/dist /usr/share/nginx/html
COPY Salesloft-POC-dev/frontend/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 3000
USER nginx
CMD ["nginx", "-g", "daemon off;"]
