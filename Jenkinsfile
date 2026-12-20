pipeline {
    agent any
    tools{
        jdk  'jdk11'
        maven  'maven3'
    }
    
    
    stages {
        stage('Git Checkout') {
    steps {
        git branch: 'main', changelog: false, poll: false, url: 'https://github.com/maneshmohan124/project1-ekart.git'
    }
}
        
        stage('COMPILE') {
            steps {
                sh "mvn clean compile -DskipTests=true"
            }
        }
        
        stage('OWASP Scan') {
            steps {
                dependencyCheck additionalArguments: '--scan ./ ', odcInstallation: 'DP'
                dependencyCheckPublisher pattern: '**/dependency-check-report.xml'
            }
        }
        
        stage('Sonarqube') {
    steps {
        withSonarQubeEnv('sonar-server') {
            sh 'mvn sonar:sonar -Dsonar.projectKey=Shopping-Cart -Dsonar.projectName=Shopping-Cart'
        }
    }
}
        
        stage('Build') {
            steps {
                sh "mvn clean package -DskipTests=true"
            }
        }
        
        stage('Docker Build & Push') {
            steps {
                script{
                   withDockerRegistry(credentialsId: 'dockerhub-credentials', toolName: 'docker') { 
                        
                        sh "docker build -t shopping-cart -f docker/Dockerfile ."
                        sh "docker tag shopping-cart srinithi004/ekart-shopping-cart:latest"
sh "docker push srinithi004/ekart-shopping-cart:latest"
                    }
                }
            }
        }
        
        
    }
}
