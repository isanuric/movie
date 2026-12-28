#!/bin/bash

modus=$1
if [[ $modus != "minikube-active" ]]; then
  : "${DB_PW:?set DB_PW to the database password}"
fi

# Start minikube
echo $modus
if [[ $modus != "minikube-active" ]]; then
  minikube start
fi

# Set docker to point to minikube
eval $(minikube docker-env)

# Docker
./gradlew clean build
docker build --tag=movie:0.0.1-SNAPSHOT .

# Build and apply manifests
if [[ $modus != "minikube-active" ]]; then
  kubectl create secret generic movie-secret --from-literal=spring.datasource.password="$DB_PW" \
    --dry-run=client -o yaml | kubectl apply -f -
fi
kubectl apply -f k8s/ingress/ingress.yaml
kustomize build k8s/postgres | kubectl apply -f -
kustomize build k8s/movie | kubectl apply -f -
# the image tag does not change, so a running pod would keep the old build
kubectl rollout restart deployment/movie

# Enable ingress addon for minikube
if [[ $modus != "minikube-active" ]]; then
  minikube addons enable ingress
  # Tunnel minikube
  minikube tunnel
else
  echo
  sleep 15
  for i in {1..10}; do
    curl -X POST localhost/movie -H 'Content-Type: application/json' \
      -d "{\"name\":\"Movie $i\",\"author\":\"Author $i\",\"regisseur\":\"Regisseur $i\"}"
    echo
  done
fi
