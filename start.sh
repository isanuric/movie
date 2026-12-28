#!/bin/bash
set -e

# Start minikube
modus=$1
echo $modus
if [[ $modus != "minikube-active" ]]; then
  : "${DB_PW:?set DB_PW to the database password}"
  minikube start
  minikube addons enable ingress
fi

# Build the image inside minikube
minikube image build -t movie:0.0.1-SNAPSHOT .
minikube image build -t movie-fe:0.0.1-SNAPSHOT fe

# Build and apply manifests
if [[ $modus != "minikube-active" ]]; then
  kubectl create secret generic movie-secret --from-literal=spring.datasource.password="$DB_PW" \
    --dry-run=client -o yaml | kubectl apply -f -
fi
kubectl apply -f k8s/ingress/ingress.yaml
kubectl apply -k k8s/postgres
kubectl apply -k k8s/movie
kubectl apply -k k8s/fe
# the image tag does not change, so a running pod would keep the old build
kubectl rollout restart deployment/movie
kubectl rollout status deployment/movie --timeout=300s
kubectl rollout restart deployment/movie-fe
kubectl rollout status deployment/movie-fe --timeout=300s
echo "Frontend: kubectl port-forward service/movie-fe-service 3000:3000"

if [[ $modus != "minikube-active" ]]; then
  # Tunnel minikube
  minikube tunnel
else
  echo
  for i in {1..10}; do
    curl -X POST localhost/movie -H 'Content-Type: application/json' \
      -d "{\"name\":\"Movie $i\",\"author\":\"Author $i\",\"regisseur\":\"Regisseur $i\"}"
    echo
  done
fi
