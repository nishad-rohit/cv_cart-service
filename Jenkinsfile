pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'canivora-cart-server:latest'
        CONTAINER_NAME = 'canivora-cart-server-container'
        NETWORK_NAME = 'canivora-network'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build Docker Image') {
            steps {
                script {
                    // Build the Docker image with specified build argument
                    sh """
                    docker build --build-arg skipRepositoryCheck=false -t ${DOCKER_IMAGE} -f Dockerfile .
                    """
                }
            }
        }
        stage('Run Docker Image') {
            steps {
                script {
                    // Stop and remove any existing container if it exists
                    def containerExists = sh(script: "docker ps -a --filter 'name=${CONTAINER_NAME}' -q", returnStdout: true).trim()
                    if (containerExists) {
                        sh "docker stop ${CONTAINER_NAME} || true"
                        sh "docker rm ${CONTAINER_NAME} || true"
                    }

                    // Run the Docker container with specified network and environment variables
                    sh """
                    docker run -d \
                        -e SPRING_CONFIG_IMPORT=optional:configserver:http://40.172.74.112:8086 \
                        -e SPRING_DATASOURCE_URL=jdbc:postgresql://40.172.74.112:5432/canivoradb?currentSchema=cv_cart_service \
                        -e SPRING_DATASOURCE_USERNAME=canivora \
                        -e SPRING_DATASOURCE_PASSWORD=Canivora@2024 \
                        -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://40.172.74.112:8761/eureka/ \
                        -e REDIS_HOST=40.172.74.112 \
                        --network ${NETWORK_NAME} \
                        -e SPRING_ZIPKIN_BASE-URL=http://40.172.74.112:9411 \
                        -p 8084:8084 \
                        --name ${CONTAINER_NAME} \
                        ${DOCKER_IMAGE}
                    """
                }
            }
        }
    }

    post {
        always {
            // Check container logs
            script {
                def containerRunning = sh(script: "docker inspect -f '{{.State.Running}}' ${CONTAINER_NAME} || true", returnStdout: true).trim()
                if (containerRunning == 'true') {
                    sh "docker logs ${CONTAINER_NAME}"
                } else {
                    echo "Container ${CONTAINER_NAME} is not running."
                }
            }
        }

        cleanup {
            // Clean up Docker containers if not running
            script {
                def containerRunning = sh(script: "docker inspect -f '{{.State.Running}}' ${CONTAINER_NAME} || true", returnStdout: true).trim()
                if (containerRunning != 'true') {
                    sh "docker rm -f ${CONTAINER_NAME} || true"
                }
            }

            // Clean up Docker images
            script {
                sh 'docker image prune -f --filter "label!=keep=true"'
            }
        }

        success {
            echo 'Pipeline completed successfully. Application is running.'
        }

        failure {
            echo 'Pipeline failed.'
            // Optional: Add notification or alert here
        }
    }
}
