#!/bin/bash

# Default environment is 'local'
ENV=${1:-local}
SKIP_TESTS=false

# Check for --skip-tests flag
for arg in "$@"; do
    if [ "$arg" == "--skip-tests" ]; then
        SKIP_TESTS=true
    fi
done

echo "============================================="
echo "Pre-flight checks for profile: $ENV"
echo "============================================="

# 1. Check if Docker is running (Mac/Linux compatible)
if ! docker info > /dev/null 2>&1; then
    echo "Docker is not running. Attempting to start Docker..."
    OS=$(uname)
    if [ "$OS" == "Darwin" ]; then
        open -a Docker
    elif [ "$OS" == "Linux" ]; then
        echo "Attempting to start docker service. You may be prompted for sudo password."
        sudo systemctl start docker
    else
        echo "Unsupported OS for automatic Docker start. Please start Docker manually."
        exit 1
    fi
    
    echo "Waiting for Docker to start..."
    while ! docker info > /dev/null 2>&1; do
        sleep 2
        echo -n "."
    done
    echo " Docker is now running!"
else
    echo "Docker is running."
fi

# 2. Check if ports are free using nc (more portable than lsof)
PORTS=(8081 8082 8083)
if [ "$ENV" == "local" ]; then
    PORTS+=("3306")
fi

for PORT in "${PORTS[@]}"; do
    if nc -z localhost $PORT 2>/dev/null; then
        echo "Error: Port $PORT is already in use. Please free the port before running."
        exit 1
    fi
done
echo "All required ports are free."

# 3. Run Tests (WireMock, JUnit, Testcontainers)
if [ "$SKIP_TESTS" = false ]; then
    echo "============================================="
    echo "Running Unit & Integration Tests..."
    echo "============================================="
    for ms in microservice-three microservice-one microservice-two; do
        echo "Testing $ms..."
        cd $ms
        if ! ./mvnw clean test; then
            echo "Error: Tests failed in $ms. Aborting startup."
            exit 1
        fi
        cd ..
    done
    echo "All tests passed successfully!"
else
    echo "Skipping tests as requested."
fi

echo "============================================="
echo "Starting microservices with profile: $ENV"
echo "============================================="

# Start the database if we are running in local profile
if [ "$ENV" == "local" ]; then
    echo "Starting MySQL database via docker-compose..."
    docker-compose up -d mysql
    echo "Waiting for MySQL to be ready..."
    sleep 15
fi

# Run microservice-three in the background
echo "Starting microservice-three..."
cd microservice-three
./mvnw spring-boot:run -Dspring-boot.run.profiles=$ENV -DskipTests &
PID3=$!
cd ..

# Wait a bit to let the data service boot
sleep 5

# Run microservice-one in the background
echo "Starting microservice-one..."
cd microservice-one
./mvnw spring-boot:run -Dspring-boot.run.profiles=$ENV -DskipTests &
PID1=$!
cd ..

# Run microservice-two in the background
echo "Starting microservice-two..."
cd microservice-two
./mvnw spring-boot:run -Dspring-boot.run.profiles=$ENV -DskipTests &
PID2=$!
cd ..

echo "============================================="
echo "All microservices started."
echo "microservice-three PID: $PID3"
echo "microservice-one PID: $PID1"
echo "microservice-two PID: $PID2"
echo "Press Ctrl+C to stop all services."
echo "============================================="

# Trap Ctrl+C to kill the background processes
trap "echo 'Stopping all microservices...'; kill $PID1 $PID2 $PID3; if [ \"$ENV\" == \"local\" ]; then docker-compose stop mysql; fi; exit" INT

# Keep script running
wait $PID1 $PID2 $PID3
