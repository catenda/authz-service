FROM 529219089249.dkr.ecr.eu-west-1.amazonaws.com/bimsync_runtime_base_multiarch:ubuntu24-jdk25

ENV SERVICE_NAME=authz-service
ENV EXECUTABLE_JAR=authz-service-service-0.0.1-SNAPSHOT-exec.jar
ENV IGNORE_CATENDA_JVM_DEFAULTS=true

ADD target/authz-service-service-0.0.1-SNAPSHOT-exec.jar /usr/share/java/authz-service-service-0.0.1-SNAPSHOT-exec.jar