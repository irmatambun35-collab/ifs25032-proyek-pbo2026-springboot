// Pipeline CI/CD Telvora (mengikuti template resmi Delcom CI/CD, disesuaikan untuk Java/Maven).
// Variabel dari "Prepare an environment for the run" (salin dari Konfigurasi Deploy di Detail Website):
//   URL_REDEPLOY, URL_PROGRESS, WEBSITE_ID, DEPLOY_TOKEN
pipeline {

    agent any

    options {
        timestamps()
        skipDefaultCheckout(true)
        // Hentikan stage berikutnya bila ada publisher yang menandai build UNSTABLE/FAILURE
        skipStagesAfterUnstable()
    }

    stages {

        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build & Test') {
            agent {
                docker {
                    image 'maven:3.9-eclipse-temurin-25'
                    reuseNode true
                    args '-e HOME=/tmp'
                }
            }
            steps {
                sh '''
                    set -e
                    echo "=== Build, Test, dan JaCoCo ==="
                    mvn -B -Dmaven.repo.local="$WORKSPACE/.m2repo" clean verify
                    echo "=== Build & Test selesai ==="
                '''
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
                }
            }
        }

        stage('Trivy Security Scan') {
            agent {
                docker {
                    image 'aquasec/trivy:0.74.0'
                    reuseNode true
                    args '''
                        --entrypoint=""
                        -e HOME=/tmp
                        -e XDG_CACHE_HOME=/tmp/.cache
                    '''
                }
            }
            steps {
                sh '''
                    set -e
                    mkdir -p .trivy-cache || true
                    # Trivy membaca ~/.m2/repository untuk resolusi pom.xml. Arahkan ke cache Maven hasil build
                    # agar tidak mengunduh ulang dari Maven Central (menghindari HTTP 429).
                    mkdir -p /tmp/.m2
                    ln -sfn "$WORKSPACE/.m2repo" /tmp/.m2/repository
                    echo "=== Trivy Scan ==="
                    trivy fs \\
                        --cache-dir .trivy-cache \\
                        --skip-dirs .m2repo,target,.trivy-cache \\
                        --skip-version-check \\
                        --offline-scan \\
                        --scanners vuln \\
                        --severity HIGH,CRITICAL \\
                        --format sarif \\
                        --output trivy-results.sarif \\
                        --exit-code 1 \\
                        .
                    ls -lh trivy-results.sarif
                '''
            }
            post {
                always {
                    // failOnError harus false: kegagalan karena HIGH/CRITICAL sudah dihasilkan oleh --exit-code 1
                    recordIssues(
                        enabledForFailure: true,
                        failOnError: false,
                        tools: [ sarif(id: 'trivy', name: 'Trivy Security', pattern: 'trivy-results.sarif') ]
                    )
                }
            }
        }

        stage('SonarQube Analysis') {
            agent {
                docker {
                    image 'sonarsource/sonar-scanner-cli:latest'
                    reuseNode true
                    args '--network cicd-network'
                }
            }
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        set -e
                        echo "=== SonarQube Analysis ==="
                        sonar-scanner
                        echo "=== SonarQube Analysis Completed ==="
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 30, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package Application') {
            agent {
                docker {
                    image 'alpine:3.20'
                    reuseNode true
                    args '-u root'
                }
            }
            steps {
                sh '''
                    set -e
                    apk add --no-cache zip unzip
                    rm -f latest-app.zip
                    zip -r latest-app.zip . \\
                        -x ".git/*" \\
                        -x "target/*" \\
                        -x ".m2repo/*" \\
                        -x ".trivy-cache/*" \\
                        -x "node_modules/*" \\
                        -x ".vaadin/*" \\
                        -x "uploads/*" \\
                        -x ".env" \\
                        -x ".env.*" \\
                        -x "latest-app.zip" \\
                        -x "trivy-results.sarif"
                    ls -lh latest-app.zip
                    unzip -l latest-app.zip | head -40
                '''
            }
        }

        stage('Publish Application') {
            steps {
                archiveArtifacts artifacts: 'latest-app.zip', fingerprint: true, allowEmptyArchive: false
                script {
                    def appName = env.JOB_NAME
                        .replaceAll('[^a-zA-Z0-9._-]', '-')
                        .replaceAll('-+', '-')
                        .replaceAll('^-|-$', '')
                    def buildId = env.BUILD_NUMBER
                    echo "Application Name: ${appName}"
                    echo "Build ID: ${buildId}"

                    sh """
                        set -e
                        docker exec cicd-jenkins \\
                            mkdir -p "/var/jenkins_home/userContent/applications/${appName}/${buildId}"
                        docker cp \\
                            latest-app.zip \\
                            "cicd-jenkins:/var/jenkins_home/userContent/applications/${appName}/${buildId}/latest-app.zip"
                        docker exec cicd-jenkins \\
                            ls -lh "/var/jenkins_home/userContent/applications/${appName}/${buildId}/latest-app.zip"
                    """

                    def jenkinsBaseUrl = env.BUILD_URL
                        .substring(0, env.BUILD_URL.indexOf('/job/'))
                        .replace('localhost', 'host.docker.internal')
                    env.ARTIFACT_URL =
                        "${jenkinsBaseUrl}/userContent/applications/${appName}/${buildId}/latest-app.zip"
                    echo "Artifact URL: ${env.ARTIFACT_URL}"
                }
            }
        }

        stage('Deploy Application') {
            agent {
                docker {
                    image 'curlimages/curl:8.15.0'
                    reuseNode true
                    args '--network cicd-network'
                }
            }
            steps {
                script {
                    echo "Artifact URL: ${env.ARTIFACT_URL}"

                    // 1. Minta redeploy
                    def redeployResponse = sh(
                        script: '''
                            set -e
                            BODY=$(printf '{"token_access":"%s","website_id":"%s","source_url":"%s","source_type":"jenkins"}' \\
                                "$DEPLOY_TOKEN" "$WEBSITE_ID" "$ARTIFACT_URL")
                            curl -sS --fail-with-body \\
                                -X POST "$URL_REDEPLOY" \\
                                -H "Content-Type: application/json" \\
                                -d "$BODY"
                        ''',
                        returnStdout: true
                    ).trim()
                    echo "Redeploy Response: ${redeployResponse}"

                    // 2. Polling progres deploy
                    def maxAttempts = 120
                    def attempt = 0
                    def deploymentStatus = 'IN_PROGRESS'

                    while (deploymentStatus == 'IN_PROGRESS') {
                        attempt++
                        if (attempt > maxAttempts) {
                            error("Deployment timeout. Status masih IN_PROGRESS setelah ${maxAttempts} attempts.")
                        }
                        sleep time: 5, unit: 'SECONDS'
                        echo "=== Checking Deployment Progress (${attempt}/${maxAttempts}) ==="

                        def progressResponse = sh(
                            script: '''
                                set -e
                                BODY=$(printf '{"token_access":"%s","website_id":"%s"}' "$DEPLOY_TOKEN" "$WEBSITE_ID")
                                curl -sS --fail-with-body \\
                                    -X POST "$URL_PROGRESS" \\
                                    -H "Content-Type: application/json" \\
                                    -d "$BODY"
                            ''',
                            returnStdout: true
                        ).trim()
                        echo "Progress Response: ${progressResponse}"

                        def json = readJSON text: progressResponse
                        deploymentStatus = json?.data?.status?.toString()?.toUpperCase()
                        if (!deploymentStatus) {
                            error("Response progress tidak memiliki data.status")
                        }
                        echo "Deployment Status: ${deploymentStatus}"

                        if (deploymentStatus == 'SUCCESS') {
                            echo "DEPLOYMENT SUCCESS"
                            break
                        }
                        if (deploymentStatus == 'FAIL') {
                            def deploymentLog = json?.data?.log ?: 'Deployment failed tanpa log.'
                            echo "========== DEPLOYMENT LOG =========="
                            echo deploymentLog
                            echo "===================================="
                            error("Deployment gagal untuk website ${WEBSITE_ID}")
                        }
                        echo "Deployment masih berjalan..."
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'trivy-results.sarif', allowEmptyArchive: true
        }
        success {
            echo "PIPELINE SUCCESS. Artifact: ${env.ARTIFACT_URL ?: '(not published)'}"
        }
        failure {
            echo "PIPELINE FAILED. Periksa log stage yang merah / Console Output."
        }
        unstable {
            echo "PIPELINE UNSTABLE. Result: ${currentBuild.currentResult}"
        }
    }
}
