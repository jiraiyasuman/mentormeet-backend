pipeline {
  agent { label 'linux-docker' }
  options { timestamps(); disableConcurrentBuilds(); timeout(time: 60, unit: 'MINUTES'); skipDefaultCheckout(true) }
  environment {
    REGISTRY = 'registry.example.com'
    IMAGE_REPO = 'registry.example.com/mentor/mentor-meet'
    DOCKER_CONFIG = "${WORKSPACE}/.docker-ci"
  }
  stages {
    stage('Checkout') { steps { deleteDir(); checkout scm } }
    stage('Secret scan') { steps { sh 'gitleaks git --redact --exit-code 1 .' } }
    stage('Verify') {
      steps { sh 'bash ci/verify.sh' }
      post { always { junit allowEmptyResults: false, testResults: 'target/surefire-reports/*.xml' } }
    }
    stage('Build and scan') {
      steps {
        sh '''docker build --pull -t "$IMAGE_REPO:$GIT_COMMIT" .
trivy image --exit-code 1 --severity HIGH,CRITICAL "$IMAGE_REPO:$GIT_COMMIT"
trivy image --format cyclonedx --output sbom.json "$IMAGE_REPO:$GIT_COMMIT"'''
        archiveArtifacts artifacts: 'sbom.json', fingerprint: true
      }
    }
    stage('Publish') {
      when { branch 'main' }
      steps {
        withCredentials([usernamePassword(credentialsId: 'registry-push', usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
          sh '''set +x
mkdir -p "$DOCKER_CONFIG"; chmod 700 "$DOCKER_CONFIG"
printf '%s' "$REG_PASS" | docker login "$REGISTRY" -u "$REG_USER" --password-stdin
docker push "$IMAGE_REPO:$GIT_COMMIT"
docker image inspect --format '{{range .RepoDigests}}{{println .}}{{end}}' "$IMAGE_REPO:$GIT_COMMIT" | grep -F "$IMAGE_REPO@sha256:" | head -1 > image-ref.txt
test -s image-ref.txt'''
        }
        script { env.RELEASE_IMAGE = readFile('image-ref.txt').trim() }
        archiveArtifacts artifacts: 'image-ref.txt', fingerprint: true
      }
    }
    stage('Staging') {
      when { branch 'main' }
      steps { sshagent(credentials: ['staging-ssh']) { sh 'ssh -o BatchMode=yes deploy@staging.example.com /opt/mentor-meet/release.sh "$RELEASE_IMAGE"' } }
    }
    stage('Production approval') {
      when { beforeInput true; branch 'main' }
      input { message 'Promote the verified staging image to production?'; submitter 'release-managers' }
      steps { echo 'Release approved' }
    }
    stage('Production') {
      when { branch 'main' }
      steps { sshagent(credentials: ['production-ssh']) { sh 'ssh -o BatchMode=yes deploy@production.example.com /opt/mentor-meet/release.sh "$RELEASE_IMAGE"' } }
    }
  }
  post { always { sh 'docker logout "$REGISTRY" >/dev/null 2>&1 || true; rm -rf "$DOCKER_CONFIG"' } }
}
