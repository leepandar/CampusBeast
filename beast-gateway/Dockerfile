FROM registry.cn-hangzhou.aliyuncs.com/dockerhub_mirror/java:21-anolis

MAINTAINER campusbeast <leepandar@163.com>

ENV TZ=Asia/Shanghai
ENV LANG C.UTF-8
ENV JAVA_OPTS="-Xms256m -Xmx512m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /beast-gateway

WORKDIR /beast-gateway

EXPOSE 8080

ADD ./target/beast-gateway.jar ./

CMD sleep 30;java $JAVA_OPTS -jar beast-gateway.jar
