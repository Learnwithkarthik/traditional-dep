# traditional-dep

##docekr installation

sudo apt update

sudo apt remove -y \
docker.io \
docker-compose \
docker-compose-v2 \
docker-doc \
podman-docker \
containerd \
runc


sudo apt install -y ca-certificates curl

sudo install -m 0755 -d /etc/apt/keyrings

sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg \
-o /etc/apt/keyrings/docker.asc

sudo chmod a+r /etc/apt/keyrings/docker.asc

sudo tee /etc/apt/sources.list.d/docker.sources > /dev/null <<EOF
Types: deb
URIs: https://download.docker.com/linux/ubuntu
Suites: $(. /etc/os-release && echo "${UBUNTU_CODENAME:-$VERSION_CODENAME}")
Components: stable
Architectures: $(dpkg --print-architecture)
Signed-By: /etc/apt/keyrings/docker.asc
EOF

sudo apt update

sudo apt install -y \
docker-ce \
docker-ce-cli \
containerd.io \
docker-buildx-plugin

sudo systemctl status docker

##if not running:
sudo systemctl start docker

sudo systemctl enable docker

install docker
sudo gcloud auth configure-docker us-central1-docker.pkg.dev
sudo docker tag myapp:v1 \
  us-central1-docker.pkg.dev/learn-gcp-502008/docker-images/myapp:v1

sudo docker push \
  us-central1-docker.pkg.dev/learn-gcp-502008/docker-images/myapp:v1
