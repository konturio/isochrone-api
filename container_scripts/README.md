Step 1: mvn clean install -Pdocker

### Build and deploy the app to docker/kubernetes

# 1_docker_build.sh
Build docker image and store it to local docker daemon

# 1_docker_build_minikube.sh
Build docker image and store it to minikube's docker daemon (use is when using minikube)

# 2_docker_recreate_and_run.sh
Create a docker container from previously built image, delete existing one with the same name and start (use if you're developing with local docker)

# 3_1_setup_kube.sh
Create deployment and service in kuber using docker image created in previous steps. Start

# 3_2_status_kube.sh
Show status in kuber

# 3_3_cleanup_kube.sh
Delete kuber's deployment and service created in steps above


### Test the app
"minikube service isochrone-api-entrypoint" - this opens the url of the running pod in the browser. note that the default root url is opened so you'll get a 404. append /isochrone/swagger-ui.html
"minikube dashboard" is a useful dashboard, you can find status, logs, etc there

"kubectl get po" - gives you the list of running pods
NAME                             READY   STATUS    RESTARTS   AGE
isochrone-api-565f4845b9-qjcx5   1/1     Running   0          10m"

"kubectl logs -f isochrone-api-565f4845b9-qjcx5" - (tail -f) pod's logs