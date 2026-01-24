pipeline {
    agent { label 'ubuntu' }

    triggers {
        // Этот блок активирует Generic Webhook Trigger
        GenericTrigger(
            genericVariables: [
                [key: 'ref', value: '$.ref']
            ],
            token: 'gitea-webhook', // ПРИДУМАЙ СВОЙ ТОКЕН ТУТ
            causeString: 'Triggered by Gitea Push',
            printPostContent: true,
            silentResponse: false
        )
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        // Указываем URL хаба.
        // Если агент в WSL, то localhost:4444 проброшен из докера.
        HUB_URL = "http://localhost:4444/wd/hub"
    }

    stages {
        stage('Checkout') {
            steps {
                cleanWs()
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Run UI Tests') {
            steps {
                sh "mvn test -DsuiteXmlFile=src/test/resources/testng.xml -Dselenium.hub.url=${env.HUB_URL}"
            }
        }
    }
}