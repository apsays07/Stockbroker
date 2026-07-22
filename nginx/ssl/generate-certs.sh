#!/bin/sh
SSL_DIR="$(cd "$(dirname "$0")" && pwd)"
echo "Generating self-signed SSL certificate for localhost at $SSL_DIR..."
openssl req -x509 -nodes -days 365 -newkey rsa:2048 -keyout "$SSL_DIR/nginx.key" -out "$SSL_DIR/nginx.crt" -subj "/CN=localhost"

if [ -f "$SSL_DIR/nginx.crt" ]; then
    echo "SSL certificates generated successfully!"
else
    echo "ERROR: Failed to generate SSL certificates. Please verify openssl is installed and in your PATH."
    exit 1
fi
