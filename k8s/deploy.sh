#!/bin/bash
# Aplicar manifiestos de Kubernetes

echo "📁 Creando namespace..."
kubectl apply -f 1-namespace.yaml

echo "⏳ Esperando 5 segundos..."
sleep 5

echo "🗄️ Desplegando PostgreSQL..."
kubectl apply -f 2-postgres.yaml

echo "🐰 Desplegando RabbitMQ..."
kubectl apply -f 3-rabbitmq.yaml

echo "⏳ Esperando a que PostgreSQL y RabbitMQ estén listos (30 segundos)..."
sleep 30

echo "👥 Desplegando ms-clientes..."
kubectl apply -f 4-ms-clientes.yaml

echo "📍 Desplegando zone-core..."
kubectl apply -f 5-zone-core.yaml

echo "🎫 Desplegando ms-tickets..."
kubectl apply -f 6-ms-tickets.yaml

echo "🔔 Desplegando notificacion-service..."
kubectl apply -f 7-notificacion-service.yaml

echo "🌐 Desplegando Ingress..."
kubectl apply -f 8-ingress.yaml

echo ""
echo "✅ Todos los manifiestos aplicados exitosamente!"
echo ""
echo "Verificando pods..."
kubectl get pods -n parking-ns -w
