# tora-backend-ms
Installation:
1. Install RMQ. instructions here: https://www.youtube.com/watch?v=x9wwZAuub1w
2. Install maven
3. Install jdk 1.8
4. Install git
5. Download the project (git clone)
6. Run mvn install
7. Make sure rabbitmq host and port are right in helm/tora-backend-ms/resources/configs/environment.yaml
8. Install postgres, run create_db.sql (tora-backend-ms\app\repositories\src\main\java\com\tora\backend\repositories\db\sqls\create_db.sql)
9. environment.yaml moved to root directory.
if you want to work with postgres use:
  app.db.type: sql
if you want to work with files:
  app.db.type: files

Other postgres properties should be configured here:
    postgres:
      name: localhost
      port: 5432
      user: postgres
      pass: admin


Execution:
> run.cmd


Postman example script can be found here: app\modules\tora-backend-ms-image-processing\src\test\resources\Maguri\


Important changes:
1. Support transactionId:
    There are 4 basic upload operations:
     a. Upload Image for train.
     b. Mass-Upload  for train.
     d. Upload Image for classify.
     e. Mass-Upload for classify.
     
    For each upload operation there will be "transactionId" that will returned in response body as a regular text.
    Use this transactionId in status API in order to get the operation status.
    in addition to X-User, add X-TransactionID with transactionId to get the relevant operation status.
    
    

Google Cloud Instructions:
**First install helm**
> gcloud container clusters get-credentials cluster-1 --zone europe-west6-a --project expanded-pride-244221

> kubectl create serviceaccount tiller --namespace kube-system
> kubectl create clusterrolebinding tiller-admin-binding --clusterrole=cluster-admin --serviceaccount=kube-system:tiller
> helm init --service-account=tiller

**Now Download project**
> git clone https://github.com/SegMash/tora-backend-ms.git

For Build purpose only:
    > cd tora-backend-ms
    > cp -r external-lib/com/nn ~/.m2/repository/com/
    > mvn install -DskipTests=true
    > /home/mashras77/tora-backend-ms/docker/target/docker-stage 
    edit Dockerfile (first line)
     FROM sgrio/java:jre_8_centos
    > docker build segmash/td:latest .
     (For the first time, Wait. It takes time... )
    > docker login
    > docker push segmash/td

> cd /home/mashras77/tora-backend-ms/helm/tora
edit charts/tora-backend-ms/templates/deployment.yaml (update image url)
        change replica to 4 (as num of nodes)
edit main values.yaml
    postgresFilesLocation: /mnt/stateful_partition/home/mashras77/tora
    
> helm install -n tora .
Resize nodes num: 
> gcloud container clusters resize cluster-tora --num-nodes=1 --zone=asia-south1-a

To shutdown the nodes:
> gcloud container clusters resize cluster-tora --num-nodes=0 --zone=asia-south1-a




