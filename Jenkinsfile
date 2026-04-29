pipeline {
    agent any

    environment {
        MAVEN_HOME = 'C:\\tools\\maven'
        NODE_HOME = 'C:\\Program Files\\nodejs'
        DOCKER_REGISTRY = 'harbor.yskc.local'
        IMAGE_NAME_API = 'yskc/inquiry-system-api'
        IMAGE_NAME_WEB = 'yskc/inquiry-system-web'
    }

    stages {
        stage('Checkout') {
            steps {
                echo '拉取代码...'
                checkout scm
            }
        }

        stage('Build Backend') {
            steps {
                dir('inquiry-system-api') {
                    echo '后端 Maven 打包...'
                    bat '"%MAVEN_HOME%\\bin\\mvn.cmd" clean package -DskipTests'
                }
            }
        }

        stage('Build Frontend') {
            steps {
                dir('inquiry-system-web') {
                    echo '前端 npm 构建...'
                    bat '"%NODE_HOME%\\npm.cmd" install'
                    bat '"%NODE_HOME%\\npm.cmd" run build'
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Docker 镜像构建...'
                bat 'docker compose build --no-cache app'
            }
        }

        stage('Deploy') {
            steps {
                echo '部署到本地 Docker...'
                bat 'docker compose up -d app'
            }
        }
    }

    post {
        success {
            echo '构建部署成功！'
        }
        failure {
            echo '构建部署失败，请检查日志。'
        }
    }
}
