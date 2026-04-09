#!/bin/bash

# Database configuration
DB_HOST="localhost"
DB_PORT="5432"
DB_NAME="tq"
DB_USER="postgres"
DB_PASSWORD="Passwd233."

echo "Setting up database schema..."

# Execute schema creation
PGPASSWORD=$DB_PASSWORD psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -f ../src/main/resources/db/schema.sql

if [ $? -eq 0 ]; then
    echo "Schema created successfully!"

    echo "Inserting initial data..."
    PGPASSWORD=$DB_PASSWORD psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -f ../src/main/resources/db/init-data.sql

    if [ $? -eq 0 ]; then
        echo "Initial data inserted successfully!"
    else
        echo "Failed to insert initial data"
        exit 1
    fi
else
    echo "Failed to create schema"
    exit 1
fi

echo "Database setup completed!"
