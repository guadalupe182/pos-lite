pipeline {
    agent any
    options { timeout(time: 15, unit: 'MINUTES') }
    stages {
        stage('📥 Checkout') { steps { checkout scm } }
        stage('☕ Build y Pruebas') {
            steps { sh './mvnw clean compile test' }
        }
    }
    post {
        success { echo '✅ pos-lite-backend — TODO BIEN!' }
        failure { echo '❌ Falló pos-lite-backend' }
    }
}
