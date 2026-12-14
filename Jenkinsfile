// Pipeline CI/CD Telvora. Variabel lingkungan (URL_REDEPLOY, URL_PROGRESS, DEPLOY_TOKEN, ARTIFACT_BASE_URL)
// diisi dari "Prepare an environment for the run" / credentials Jenkins. Sesuaikan format request deploy
// dengan Detail Website di Delcom bila berbeda.
pipeline {
    agent any
    options { timestamps() }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build & Test') {
            steps { sh './mvnw -B clean verify -Pproduction' }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'target/site/jacoco/**'
                }
            }
        }
        stage('Trivy Scan') {
            steps { sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 .' }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv() { // memakai server SonarQube default yang terkonfigurasi di Jenkins
                    sh 'sonar-scanner'
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') { waitForQualityGate abortPipeline: true }
            }
        }
        stage('Package') {
            steps {
                sh '''
                    rm -rf dist && mkdir -p dist
                    cp target/*.jar dist/app.jar
                    (cd dist && zip -q ../latest-app.zip app.jar)
                '''
            }
        }
        stage('Publish Artifact') {
            steps {
                archiveArtifacts artifacts: 'latest-app.zip', fingerprint: true
                script { env.ARTIFACT_URL = "${env.BUILD_URL}artifact/latest-app.zip" }
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                    curl -fsS -X POST "$URL_REDEPLOY" \
                         -H "Authorization: Bearer $DEPLOY_TOKEN" \
                         -d "artifact_url=$ARTIFACT_URL"
                    for i in $(seq 1 60); do
                        out=$(curl -fsS -H "Authorization: Bearer $DEPLOY_TOKEN" "$URL_PROGRESS")
                        echo "$out"
                        case "$out" in
                            *SUCCESS*|*success*) exit 0 ;;
                            *FAILED*|*failed*)   exit 1 ;;
                        esac
                        sleep 10
                    done
                    echo "Deploy timeout"; exit 1
                '''
            }
        }
    }
}
