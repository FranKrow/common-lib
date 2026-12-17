pipeline {
    agent any
    options {
        timeout(time: 45, unit: 'MINUTES')
        disableConcurrentBuilds()
    }
    stages {
        stage('Checkout') {
            steps {
                sh 'chmod +x gradlew'
            }
        }
        stage('OpenAPI validate') {
            steps {
                sh './gradlew openApiValidate --no-daemon'
            }
        }
        stage('Build y test') {
            steps {
                sh './gradlew clean build --no-daemon'
            }
        }
        stage('Sonar') {
            steps {
                withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                    sh './gradlew sonar --no-daemon -Dsonar.token=$SONAR_TOKEN -Dsonar.qualitygate.wait=true'
                }
            }
        }
        stage('Publish snapshot') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'nexus-creds',
                        usernameVariable: 'ORG_GRADLE_PROJECT_nexusUsername',
                        passwordVariable: 'ORG_GRADLE_PROJECT_nexusPassword'
                    )
                ]) {
                    sh './gradlew publish --no-daemon -PciVersion=1.0-SNAPSHOT'
                }
            }
        }
    }
    post {
        always {
            sh './gradlew --stop || true'
            deleteDir()
        }
    }
}