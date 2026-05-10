#!/usr/bin/env python3

import subprocess
import sys
import os
import time
import platform

def run_command(command, env=None, shell=False, cwd=None, check=True):
    print(f"Running: {' '.join(command) if isinstance(command, list) else command}")
    try:
        result = subprocess.run(command, env=env, shell=shell, check=check, text=True, capture_output=True, cwd=cwd)
        return result.stdout, result.returncode
    except subprocess.CalledProcessError as e:
        print(f"Error executing command!")
        print(f"Stdout: {e.stdout}")
        print(f"Stderr: {e.stderr}")
        if check:
            sys.exit(1)
        return e.stdout, e.returncode

def check_docker():
    print("Checking if Docker is running...")
    _, returncode = run_command(["docker", "info"], check=False)
    if returncode != 0:
        print("Docker is not running. Attempting to start Docker...")
        os_name = platform.system()
        if os_name == "Darwin":
            run_command(["open", "-a", "Docker"])
        elif os_name == "Linux":
            print("Attempting to start docker via systemctl. You may be prompted for sudo password.")
            run_command(["sudo", "systemctl", "start", "docker"])
        else:
            print("Unsupported OS for automatic Docker start. Please start Docker manually.")
            sys.exit(1)

        while True:
            _, rc = run_command(["docker", "info"], check=False)
            if rc == 0:
                print("\nDocker is now running!")
                break
            time.sleep(2)
            print(".", end="", flush=True)
    else:
        print("Docker is running.")

def main():
    skip_tests = "--skip-tests" in sys.argv

    print("=============================================")
    print("Pre-flight checks for Minikube Deployment")
    print("=============================================")
    
    # 0. Check Docker
    check_docker()

    # 1. Run Tests First (JUnit, Wiremock, Testcontainers)
    services = ["microservice-three", "microservice-one", "microservice-two"]
    if not skip_tests:
        print("\n=============================================")
        print("Running Tests before Deployment...")
        print("=============================================")
        for service in services:
            print(f"\nTesting {service}...")
            stdout, rc = run_command(["./mvnw", "clean", "test"], cwd=service, check=False)
            if rc != 0:
                print(f"Tests failed for {service}!")
                print(stdout)
                sys.exit(1)
        print("\nAll tests passed successfully!")
    else:
        print("\nSkipping tests as requested.")

    print("\n=============================================")
    print("Starting Minikube deployment...")
    print("=============================================")
    
    # 2. Start Minikube with Docker driver
    run_command(["minikube", "start", "--driver=docker"])

    # 3. Get Minikube Docker environment variables
    print("\nSetting up Docker environment for Minikube...")
    env_output, _ = run_command(["minikube", "docker-env"])
    
    # Parse the output to get environment variables for the current script
    minikube_env = os.environ.copy()
    for line in env_output.splitlines():
        if line.startswith("export "):
            key_val = line[7:].strip()
            if "=" in key_val:
                key, val = key_val.split("=", 1)
                val = val.strip('"')
                minikube_env[key] = val

    # 4. Build Maven artifacts and Docker images
    for service in services:
        print(f"\n=============================================")
        print(f"Building Maven package for {service}...")
        print(f"=============================================")
        run_command(["./mvnw", "clean", "package", "-DskipTests"], cwd=service)
        
        print(f"\nBuilding Docker image for {service} in Minikube...")
        run_command(["docker", "build", "-t", f"f3nix/{service}:latest", "."], cwd=service, env=minikube_env)

    # 5. Apply Kubernetes Manifests
    print("\n=============================================")
    print("Applying Kubernetes manifests...")
    print("=============================================")
    run_command(["kubectl", "apply", "-f", "k8s/"])

    print("\nDeployment initiated successfully.")
    print("Fetching current pod status...")
    stdout, _ = run_command(["kubectl", "get", "pods"])
    print(stdout)
    print("\nRun 'kubectl get pods -w' to watch them become ready.")

if __name__ == "__main__":
    main()
