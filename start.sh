#!/bin/bash

# Quick start script for Chat History Service

echo "Starting Chat History Service with Docker Compose..."

# Check if .env exists
if [ ! -f .env ]; then
    echo "Creating .env file from .env.example..."
    cp .env.example .env
    echo "Please edit .env file and set your API_KEY and DB_PASSWORD"
    exit 1
fi

# Start services
docker-compose up --build

