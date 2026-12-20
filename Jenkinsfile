
pipeline {
    agent any

    tools {
        jdk 'jdk11'
        maven 'maven3'
    }

    environment {
        DOCKER_IMAGE = 'srinithi004/ekart-shopping-cart'
    }

    stages {

        stage('Git Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/Srinithivenkatachalam/ekart_java_devops.git'
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn clean compile -DskipTests=true'
            }
        }

        stage('OWASP Scan') {
            steps {
                dependencyCheck additionalArguments: '--scan ./', odcInstallation: 'DP'
                dependencyCheckPublisher pattern: '**/dependency-check-report.xml'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('sonar-server') {
                    sh 'mvn sonar:sonar -Dsonar.projectKey=ekart-java-devops -Dsonar.projectName=ekart-java-devops'
                }
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests=true'
            }
        }

        stage('Docker Build & Push') {
            steps {
                script {
                    withDockerRegistry(
                        credentialsId: 'dockerhub-credentials',
                        toolName: 'docker'
                    ) {
                        sh '''
                            docker build -t $DOCKER_IMAGE:$BUILD_NUMBER -f docker/Dockerfile .
                            docker push $DOCKER_IMAGE:$BUILD_NUMBER
                        '''
                    }
                }
            }
        }

        stage('Deploy to EC2') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'ekart-admin-credentials',
                        usernameVariable: 'EKART_ADMIN_USER',
                        passwordVariable: 'EKART_ADMIN_PASS'
                    )
                ]) {
                    sh '''
                        docker stop ekart-container || true
                        docker rm ekart-container || true

                        docker run -d \
                            --name ekart-container \
                            --restart unless-stopped \
                            -p 8070:8070 \
                            -e ADMIN_USERNAME="$EKART_ADMIN_USER" \
                            -e ADMIN_PASSWORD="$EKART_ADMIN_PASS" \
                            "$DOCKER_IMAGE:$BUILD_NUMBER"
                    '''
                }
            }
        }
    }
}
