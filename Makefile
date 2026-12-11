
.PHONY: install building monitoring collector deploy uninstall

install: building monitoring collector deploy

building:
	docker build -t torin/guiservice:1.0 services/gui
	docker build -t torin/reactorservice:1.0 services/reactor
	docker build -t torin/managerservice:1.0 services/managerservice
	docker build -t torin/telegramservice:1.0 services/telegramservice
	docker build -t torin/writerservice:1.0 services/writerservice

monitoring:
	helm repo add prometheus-community https://prometheus-community.github.io/helm-charts --force-update
	helm repo add grafana https://grafana.github.io/helm-charts --force-update
	helm repo add grafana-community https://grafana-community.github.io/helm-charts --force-update
	helm repo update
	kubectl create namespace monitoring --dry-run=client -o yaml | kubectl apply -f -
	helm upgrade --install monitoring prometheus-community/kube-prometheus-stack \
		-n monitoring \
		-f k8s/overlays/local/monitoring/monitoring-values.yaml \
		--wait
	helm upgrade --install tempo grafana-community/tempo \
		-n monitoring \
		-f k8s/overlays/local/monitoring/tempo-values.yaml \
		--wait
	helm upgrade --install loki grafana-community/loki \
		-n monitoring \
		-f k8s/overlays/local/monitoring/loki-values.yaml \
		--wait
	helm upgrade --install alloy grafana/alloy \
		-n monitoring \
		-f k8s/overlays/local/monitoring/alloy-values.yaml \
		--wait

collector:
	helm repo add open-telemetry https://open-telemetry.github.io/opentelemetry-helm-charts --force-update
	helm repo update
	kubectl create namespace torin --dry-run=client -o yaml | kubectl apply -f -
	helm upgrade --install otel-collector open-telemetry/opentelemetry-collector \
		-n torin \
		-f k8s/overlays/local/monitoring/otel-collector-values.yaml \
		--wait

deploy:
	kubectl apply -k k8s/overlays/local/

uninstall:
	-helm uninstall otel-collector -n torin
	-helm uninstall monitoring -n monitoring
	-helm uninstall tempo -n monitoring
	-helm uninstall loki -n monitoring
	-helm uninstall alloy -n monitoring
	-kubectl delete -k k8s/overlays/local/ --ignore-not-found
	-docker rmi torin/guiservice:1.0 torin/managerservice:1.0 torin/telegramservice:1.0 torin/writerservice:1.0 torin/reactorservice:1.0