FROM nginx:alpine

# Remove default nginx config
RUN rm /etc/nginx/conf.d/default.conf

# Install OpenSSL (for dynamic fallback cert generation)
RUN apk add --no-cache openssl

# Copy configurations
COPY nginx/nginx.conf /etc/nginx/nginx.conf
COPY nginx/conf.d/ /etc/nginx/conf.d/
COPY nginx/upstreams/ /etc/nginx/upstreams/

# Set dev upstream as the default
RUN cp /etc/nginx/upstreams/dev.conf /etc/nginx/upstreams/backend.conf

# Copy SSL certificates directory (contains helper scripts and certs if generated)
COPY nginx/ssl/ /etc/nginx/ssl/

# Fallback: if the host build didn't generate certs, generate them inside the build environment
RUN if [ ! -f /etc/nginx/ssl/nginx.crt ] || [ ! -f /etc/nginx/ssl/nginx.key ]; then \
        echo "SSL certs missing on host build, generating fallback self-signed certificate inside container..." && \
        mkdir -p /etc/nginx/ssl && \
        openssl req -x509 -nodes -days 365 -newkey rsa:2048 -keyout /etc/nginx/ssl/nginx.key -out /etc/nginx/ssl/nginx.crt -subj "/CN=localhost"; \
    fi

# Copy pre-built React static files
COPY stockproj/dist/ /usr/share/nginx/html/

EXPOSE 80 443

CMD ["nginx", "-g", "daemon off;"]
