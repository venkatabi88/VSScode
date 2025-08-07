pipeline {
    agent any
    environment {
        Terraform_server = '192.168.1.1'
        Terraform_user = 'jenkins'
    }
    stages {
        stage('clone the code from git') {
            steps {
                git branch : 'main', url:'https://github.com/venkatabi88/Terraform.git'
            }

        }
        stage('copy code to terraform server') {
            steps {
                sh """
                ssh -o StrictHostKeyChecking=no ${Terraform_user}@${Terraform_server} 'mkdir -p /tmp/terracode'
                scp -o StrictHostKeyChecking=no *.tf ${Terraform_user}@${Terraform_server}:/tmp/terracode
                """
            }
        }
        stage('Run the terraformcode') {
            steps {
                script {
                    withCredentials ([
                        string(credentialsId: 'aws-access-key', variable: 'AWS_ACCESS_KEY_ID'),
                        string(credentialsId: 'aws-secret-key', variable: 'AWS_SECRET_ACCESS_KEY')
                    ]) {
                        sh """
                            ssh -o StrictHostKeyChecking=no ${Terraform_user}@${Terraform_server} '
                                export AWS_ACCESS_KEY_ID=\\${AWS_ACCESS_KEY_ID}
                                export AWS_SECRET_ACCESS_KEY=\\${AWS_SECRET_ACCESS_KEY}
                                export AWS_DEFAULT_REGION=ap-south-1
                                cd /tmp/terracode
                                terraform init
                                terraform apply -auto-approve
                            '
                        """
                    }
                }
            }
        }

        
    }
}