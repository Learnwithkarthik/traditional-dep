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


Docker volumes types:


| Docker storage type          | What it is                                                 | When to use                                                                 | Mount syntax                     | Example command                                        | Data after container deletion |
| ---------------------------- | ---------------------------------------------------------- | --------------------------------------------------------------------------- | -------------------------------- | ------------------------------------------------------ | ----------------------------- |
| **Container writable layer** | Storage inside the container filesystem                    | Temporary files and disposable test data                                    | No mount required                | `docker run IMAGE`                                     | **Deleted**                   |
| **Named volume**             | Docker-managed storage with a readable name                | Databases, uploads and persistent application data                          | `-v VOLUME_NAME:CONTAINER_PATH`  | `docker run -v portal-data:/app/data IMAGE`            | **Remains**                   |
| **Anonymous volume**         | Docker-managed volume with an automatically generated name | Temporary testing or image-declared storage                                 | `-v CONTAINER_PATH`              | `docker run -v /app/data IMAGE`                        | Usually remains               |
| **Bind mount**               | Maps a specific host directory into the container          | Source code, configuration, logs and files that must be visible on the host | `-v HOST_PATH:CONTAINER_PATH`    | `docker run -v /home/user/data:/app/data IMAGE`        | **Remains on host**           |
| **Read-only bind mount**     | Host directory mounted so the container cannot modify it   | Configuration files, certificates and static content                        | `-v HOST_PATH:CONTAINER_PATH:ro` | `docker run -v /home/user/config:/app/config:ro IMAGE` | Remains on host               |
| **tmpfs mount**              | Stores data in host memory instead of disk                 | Temporary cache, runtime secrets and session data                           | `--tmpfs CONTAINER_PATH`         | `docker run --tmpfs /app/temp IMAGE`                   | **Deleted**                   |


| Volume type          | Provision command                       | Run container command                                                                |
| -------------------- | --------------------------------------- | ------------------------------------------------------------------------------------ |
| Named volume         | `sudo docker volume create portal-data` | `sudo docker run -d --name portal-app -v portal-data:/app/data IMAGE`                |
| Anonymous volume     | No separate provisioning needed         | `sudo docker run -d --name portal-app -v /app/data IMAGE`                            |
| Bind mount           | `mkdir -p "$HOME/portal-data"`          | `sudo docker run -d --name portal-app -v "$HOME/portal-data:/app/data" IMAGE`        |
| Read-only bind mount | `mkdir -p "$HOME/portal-config"`        | `sudo docker run -d --name portal-app -v "$HOME/portal-config:/app/config:ro" IMAGE` |
| tmpfs                | No separate provisioning needed         | `sudo docker run -d --name portal-app --tmpfs /app/temp IMAGE`                       |




Docker Networking:


| Network type            | When to use                                                   | Isolation |          Container DNS | Create command                             | Run container                            |
| ----------------------- | ------------------------------------------------------------- | --------: | ---------------------: | ------------------------------------------ | ---------------------------------------- |
| **Default bridge**      | Quick testing of standalone containers                        |       Yes |                Limited | Created automatically                      | `docker run --network bridge IMAGE`      |
| **User-defined bridge** | Multiple containers on one Docker host                        |       Yes | Yes, by container name | `docker network create app-network`        | `docker run --network app-network IMAGE` |
| **Host**                | Container must directly use the VM network                    |       Low |      Uses host network | No creation needed                         | `docker run --network host IMAGE`        |
| **None**                | Container must have no external networking                    |   Highest |                     No | No creation needed                         | `docker run --network none IMAGE`        |
| **Overlay**             | Containers/services across multiple Docker hosts              |       Yes |                    Yes | `docker network create -d overlay NETWORK` | Mainly used with Docker Swarm services   |
| **Macvlan**             | Container needs its own IP on the physical LAN                |       Yes |                    Yes | `docker network create -d macvlan ...`     | `docker run --network macvlan-net IMAGE` |
| **IPvlan**              | Similar to Macvlan, but containers share the host MAC address |       Yes |                    Yes | `docker network create -d ipvlan ...`      | `docker run --network ipvlan-net IMAGE`  |

