pipeline {

    agent any

    tools {
        jdk 'JDK17'
        maven 'maven'
    }

    environment {
        DOCKER_IMAGE = 'aleesshasaleem/playwright-test-image'
        KUBECONFIG = 'C:\\Users\\Aleesha\\.kube\\config'
        PATH+DOCKER = 'C:\\Users\\Aleesha\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin'
        //PATH_PLUS_DOCKER = 'C:\\Users\\Aleesha\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin;${env.PATH}'
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    stages {

        stage('Checkout Code') {
            steps {
                echo 'Checking out code from GitHub'

                git branch: 'main',
                    url: 'https://github.com/aleeshasaleem/kubernets.git'
            }
        }

        stage('Check Java and Maven') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'docker --version'
                bat 'kubectl version --client'
            }
        }
        stage('Check Docker') {
    		steps {
        		bat 'where.exe docker'
 
       			bat '"C:\\Users\\Aleesha\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe" --version'
 
        		bat 'docker ps'
    	}
	}
        stage('Check Kubernetes Configuration') {
		    steps {
		        bat 'kubectl config current-context'
		        bat 'kubectl config view --minify -o jsonpath="{.clusters[0].cluster.server}"'
		    }
		}

        stage('Build Docker Image') {
            steps {
                bat 'docker build -t %DOCKER_IMAGE%:latest .'
            }
        }

        stage('Push Image to Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKERHUB_USER',
                    passwordVariable: 'DOCKERHUB_TOKEN'
                )]) {
                    bat 'echo %DOCKERHUB_TOKEN%| docker login -u %DOCKERHUB_USER% --password-stdin'

                    bat 'docker push %DOCKER_IMAGE%:latest'

                    bat 'docker logout'
                }
            }
        }

        stage('Delete Previous Kubernetes Job') {
            steps {
                bat 'kubectl delete job playwright-test-job --ignore-not-found=true'
            }
        }

        stage('Deploy Tests in Kubernetes') {
            steps {
                bat 'kubectl apply -f playwright-job.yaml'
            }
        }

        stage('Check Kubernetes Pod') {
            steps {
                bat 'kubectl get pods'
            }
        }

        stage('Wait and Get Test Results') {
            steps {
                script {
                    def waitStatus = bat(
                        returnStatus: true,
                        script: 'kubectl wait --for=condition=complete job/playwright-test-job --timeout=300s'
                    )

                    bat 'kubectl logs job/playwright-test-job'

                    if (waitStatus != 0) {
                        error('Kubernetes Playwright test execution failed!')
                    }
                }
            }
        }
    }

    post {
        always {
            echo 'Playwright Kubernetes execution completed'
        }

        success {
            echo 'All Playwright tests executed successfully in Kubernetes!'
        }

        failure {
            echo 'Playwright Kubernetes test execution failed!'
        }
    }
}