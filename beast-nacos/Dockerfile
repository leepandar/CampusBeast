FROM registry.cn-hangzhou.aliyuncs.com/dockerhub_mirror/java:21-anolis

MAINTAINER campusbeast <leepandar@163.com>

ENV TZ=Asia/Shanghai
ENV LANG C.UTF-8
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /beast-nacos

WORKDIR /beast-nacos

EXPOSE 8848

ADD ./target/beast-nacos.jar ./

CMD sleep 30;java $JAVA_OPTS -jar beast-nacos.jar
