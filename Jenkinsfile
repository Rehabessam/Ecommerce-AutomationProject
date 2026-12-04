
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    environment {
        MAVEN_HOME = 'C:/Users/Rehab Elashri/AppData/Local/apache-maven-3.10.0'
        BROWSER = 'Edge'
        EXECUTION_TYPE = "${params.EXECUTION_TYPE}"
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out Automation Exercise project from GitHub...'
                checkout scm
            }
        }

        stage('Verify Environment') {
            steps {
                echo 'Verifying Maven installation...'

                bat '''
                    "%MAVEN_HOME%/bin/mvn.cmd" -version
                '''

                echo 'Verifying Git installation...'

                bat '''
                    "C:/Program Files/Git/cmd/git.exe" --version
                '''
            }
        }

        stage('Run Full Regression Tests') {
            steps {
                echo 'Running Parallel Full Regression Suite using Edge...'

                bat '''
                    call "%MAVEN_HOME%/bin/mvn.cmd" "-DsuiteXmlFile=Test Runner/ParallelAllTests.xml" -DbrowserType=%BROWSER% -DexecutionType=%EXECUTION_TYPE% -DrecordTests=false test
                '''
            }
        }
    }

    post {
        always {
            echo 'Archiving test reports and Allure results...'

            archiveArtifacts(
                artifacts: 'test-output/allure-results/**, test-output/full-report/**, test-output/reports/**, test-output/target/surefire-reports/**',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'Automation Exercise Full Regression Suite completed successfully!'
        }

        failure {
            echo 'Automation Exercise tests failed. Please check the console output and test reports.'
        }
    }
}
